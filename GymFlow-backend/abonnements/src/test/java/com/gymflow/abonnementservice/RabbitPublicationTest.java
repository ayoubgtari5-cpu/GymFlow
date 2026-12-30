package com.gymflow.abonnementservice;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.Formule;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import com.gymflow.abonnementservice.repository.FormuleRepository;
import com.gymflow.abonnementservice.service.AbonnementService;
import com.gymflow.abonnementservice.service.EcheanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Verifie le message envoye a RabbitMQ : echange, cle de routage et JSON attendu par Cours. */
@SpringBootTest(properties = "gymflow.rabbitmq.enabled=true")
@ActiveProfiles("test")
@Import(HorlogeTest.Config.class)
class RabbitPublicationTest {

    /** Meme forme que le record AbonnementTermine du microservice Cours. */
    record MessageLuParCours(String membreId, Instant survenuLe) {
    }

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AbonnementService abonnementService;

    @Autowired
    private EcheanceService echeanceService;

    @Autowired
    private AbonnementRepository abonnements;

    @Autowired
    private FormuleRepository formules;

    @Autowired
    private HorlogeTest horloge;

    @Autowired
    private ObjectMapper json;

    private Formule mensuelle;

    @BeforeEach
    void preparer() {
        horloge.reinitialiser();
        abonnements.deleteAll();
        formules.deleteAll();
        Formule f = new Formule();
        f.setNom("Mensuelle");
        f.setPrix(new BigDecimal("50.00"));
        f.setDureeMois(1);
        mensuelle = formules.save(f);
    }

    @Test
    void publieAbonnementResilieAuFormatAttenduParCours() {
        Long id = abonnement("membre-demo-1", HorlogeTest.AUJOURDHUI).getId();

        abonnementService.changerStatut(id, StatutAbonnement.RESILIE);

        ArgumentCaptor<Message> message = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate).send(eq("gymflow.abonnements"), eq("abonnement.resilie"), message.capture());
        assertThat(message.getValue().getMessageProperties().getContentType()).isEqualTo("application/json");

        JsonNode corps = json.readTree(message.getValue().getBody());
        assertThat(corps.get("membreId").asString()).isEqualTo("membre-demo-1");
        assertThat(corps.get("survenuLe").asString()).isEqualTo("2026-12-08T09:00:00Z");

        MessageLuParCours lu = json.readValue(message.getValue().getBody(), MessageLuParCours.class);
        assertThat(lu).isEqualTo(new MessageLuParCours("membre-demo-1", horloge.instant()));
    }

    @Test
    void publieAbonnementExpireApresLEcheance() {
        abonnement("membre-demo-2", LocalDate.of(2026, 11, 1));

        echeanceService.traiterEcheances();

        verify(rabbitTemplate).send(eq("gymflow.abonnements"), eq("abonnement.expire"), any(Message.class));
    }

    @Test
    void neRienPublierPourUneSimpleSuspension() {
        Long id = abonnement("membre-demo-3", HorlogeTest.AUJOURDHUI).getId();
        abonnementService.changerStatut(id, StatutAbonnement.SUSPENDU);

        verify(rabbitTemplate, never()).send(any(String.class), any(String.class), any(Message.class));
    }

    private Abonnement abonnement(String membreId, LocalDate debut) {
        Abonnement a = new Abonnement();
        a.setMembreId(membreId);
        a.setFormule(mensuelle);
        a.setDateDebut(debut);
        a.setDateFin(debut.plusMonths(1).minusDays(1));
        return abonnements.save(a);
    }
}
