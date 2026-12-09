package com.gymflow.coursservice.abonnement;

import com.gymflow.coursservice.dto.CoursRequest;
import com.gymflow.coursservice.dto.InscriptionRequest;
import com.gymflow.coursservice.entity.StatutInscription;
import com.gymflow.coursservice.service.CoursService;
import com.gymflow.coursservice.service.InscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cours-rabbit",
        "gymflow.rabbitmq.enabled=true",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.dynamic=false"
})
@ActiveProfiles({"test", "demo"})
class AbonnementsListenerTest {

    @Autowired
    private AbonnementsListener listener;

    @Autowired
    private CoursService cours;

    @Autowired
    private InscriptionService inscriptions;

    @Autowired
    private ObjectMapper json;

    @Test
    void annuleUneInscriptionAVenirEtLibereLaPlaceUneSeuleFois() {
        Long coursId = cours.creer(coursAVenir()).id();
        var confirmee = inscriptions.creer(new InscriptionRequest(coursId, "membre-expire"));
        var suivante = inscriptions.creer(new InscriptionRequest(coursId, "membre-suivant"));
        var derniere = inscriptions.creer(new InscriptionRequest(coursId, "membre-dernier"));
        Message evenement = message("membre-expire", confirmee.dateInscription().plusSeconds(1));

        listener.recevoir(evenement);
        listener.recevoir(evenement);

        assertThatThrownBy(() -> inscriptions.lire(confirmee.id())).isInstanceOf(ResponseStatusException.class);
        assertThat(inscriptions.lire(suivante.id()).statut()).isEqualTo(StatutInscription.CONFIRMEE);
        assertThat(inscriptions.lire(derniere.id()).statut()).isEqualTo(StatutInscription.LISTE_ATTENTE);
    }

    @Test
    void conserveLesInscriptionsPasseesEtCellesCreeesApresLEvenement() {
        Long passeId = cours.creer(coursAVenir()).id();
        var passee = inscriptions.creer(new InscriptionRequest(passeId, "membre-resilie"));
        cours.modifier(passeId, new CoursRequest("Yoga", "Yoga", "coach-demo", "Studio",
                LocalDateTime.now().minusDays(1), 45, 1));
        Long futurId = cours.creer(coursAVenir()).id();
        var nouvelle = inscriptions.creer(new InscriptionRequest(futurId, "membre-resilie"));

        listener.recevoir(message("membre-resilie", nouvelle.dateInscription().minusSeconds(1)));

        assertThat(inscriptions.lire(passee.id()).statut()).isEqualTo(StatutInscription.CONFIRMEE);
        assertThat(inscriptions.lire(nouvelle.id()).statut()).isEqualTo(StatutInscription.CONFIRMEE);
    }

    @Test
    void rejetteUnMessageIncomplet() {
        Message message = new Message("{\"membreId\":\" \"}".getBytes(StandardCharsets.UTF_8));
        assertThatThrownBy(() -> listener.recevoir(message)).isInstanceOf(AmqpRejectAndDontRequeueException.class);
    }

    private Message message(String membreId, Instant survenuLe) {
        return new Message(json.writeValueAsBytes(new AbonnementTermine(membreId, survenuLe)));
    }

    private CoursRequest coursAVenir() {
        return new CoursRequest("Yoga", "Yoga", "coach-demo", "Studio",
                LocalDateTime.now().plusDays(1), 45, 1);
    }
}
