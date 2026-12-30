package com.gymflow.abonnementservice;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.Formule;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.messaging.AbonnementTermine;
import com.gymflow.abonnementservice.messaging.TypeEvenement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import com.gymflow.abonnementservice.repository.FormuleRepository;
import com.gymflow.abonnementservice.service.EcheanceService;
import com.gymflow.abonnementservice.service.RappelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@RecordApplicationEvents
@Import(HorlogeTest.Config.class)
class EcheancesTest {

    @Autowired
    private EcheanceService echeances;

    @Autowired
    private RappelService rappels;

    @Autowired
    private AbonnementRepository abonnements;

    @Autowired
    private FormuleRepository formules;

    @Autowired
    private HorlogeTest horloge;

    @Autowired
    private ApplicationEvents evenements;

    @MockitoBean
    private JavaMailSender mailSender;

    private Formule mensuelle;

    @BeforeEach
    void preparer() {
        horloge.reinitialiser();
        abonnements.deleteAll();
        formules.deleteAll();
        mensuelle = formule("Mensuelle", true);
    }

    @Test
    void expireUnAbonnementTermineEtPublieLEvenement() {
        Long id = abonnement("membre-1", mensuelle, LocalDate.of(2026, 11, 1), false, null).getId();

        assertThat(echeances.traiterEcheances()).isEqualTo(1);

        assertThat(abonnements.findById(id).orElseThrow().getStatut()).isEqualTo(StatutAbonnement.EXPIRE);
        assertThat(evenements.stream(AbonnementTermine.class)).singleElement().satisfies(e -> {
            assertThat(e.type()).isEqualTo(TypeEvenement.EXPIRE);
            assertThat(e.membreId()).isEqualTo("membre-1");
        });
    }

    @Test
    void neToucheNiAuxAbonnementsEnCoursNiAuxSuspendus() {
        abonnement("membre-1", mensuelle, LocalDate.of(2026, 12, 1), false, null);
        Abonnement suspendu = abonnement("membre-2", mensuelle, LocalDate.of(2026, 10, 1), false, null);
        suspendu.setStatut(StatutAbonnement.SUSPENDU);
        suspendu.setDateSuspension(LocalDate.of(2026, 10, 15));
        abonnements.save(suspendu);

        assertThat(echeances.traiterEcheances()).isZero();
        assertThat(evenements.stream(AbonnementTermine.class)).isEmpty();
    }

    @Test
    void renouvelleAutomatiquementSiDemande() {
        Long id = abonnement("membre-1", mensuelle, LocalDate.of(2026, 11, 1), true, null).getId();

        assertThat(echeances.traiterEcheances()).isZero();

        Abonnement renouvele = abonnements.findById(id).orElseThrow();
        assertThat(renouvele.getStatut()).isEqualTo(StatutAbonnement.ACTIF);
        assertThat(renouvele.getDateDebut()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(renouvele.getDateFin()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(evenements.stream(AbonnementTermine.class)).isEmpty();
    }

    @Test
    void expireMalgreLeRenouvellementSiLaFormuleNestPlusProposee() {
        Formule ancienne = formule("Ancienne", false);
        abonnement("membre-1", ancienne, LocalDate.of(2026, 11, 1), true, null);

        assertThat(echeances.traiterEcheances()).isEqualTo(1);
    }

    @Test
    void envoieUnRappelUneSeuleFoisAvantLaFin() {
        // fin le 13/12, soit dans 5 jours : dans la fenetre de 7 jours
        abonnement("membre-1", mensuelle, LocalDate.of(2026, 11, 14), false, "membre1@gymflow.tn");
        // fin le 31/12 : trop loin
        abonnement("membre-2", mensuelle, LocalDate.of(2026, 12, 1), false, "membre2@gymflow.tn");
        // renouvellement automatique : pas de rappel
        abonnement("membre-3", mensuelle, LocalDate.of(2026, 11, 14), true, "membre3@gymflow.tn");

        assertThat(rappels.envoyerRappels()).isEqualTo(1);
        ArgumentCaptor<SimpleMailMessage> mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mail.capture());
        assertThat(mail.getValue().getTo()).containsExactly("membre1@gymflow.tn");
        assertThat(mail.getValue().getText()).contains("13/12/2026");

        assertThat(rappels.envoyerRappels()).isZero();
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    private Formule formule(String nom, boolean active) {
        Formule f = new Formule();
        f.setNom(nom);
        f.setPrix(new BigDecimal("50.00"));
        f.setDureeMois(1);
        f.setActive(active);
        return formules.save(f);
    }

    private Abonnement abonnement(String membreId, Formule formule, LocalDate debut, boolean renouvellement, String email) {
        Abonnement a = new Abonnement();
        a.setMembreId(membreId);
        a.setMembreEmail(email);
        a.setFormule(formule);
        a.setDateDebut(debut);
        a.setDateFin(debut.plusMonths(1).minusDays(1));
        a.setRenouvellementAutomatique(renouvellement);
        return abonnements.save(a);
    }
}
