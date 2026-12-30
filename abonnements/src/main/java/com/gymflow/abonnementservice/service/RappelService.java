package com.gymflow.abonnementservice.service;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Envoie un rappel par e-mail quelques jours avant la fin d'un abonnement sans renouvellement automatique. */
@Service
public class RappelService {

    private static final Logger log = LoggerFactory.getLogger(RappelService.class);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AbonnementRepository abonnementRepository;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final Clock clock;
    private final int joursAvant;
    private final String expediteur;

    public RappelService(AbonnementRepository abonnementRepository, ObjectProvider<JavaMailSender> mailSender, Clock clock,
                         @Value("${gymflow.abonnements.rappel-jours-avant:7}") int joursAvant,
                         @Value("${gymflow.mail.from:no-reply@gymflow.local}") String expediteur) {
        this.abonnementRepository = abonnementRepository;
        this.mailSender = mailSender;
        this.clock = clock;
        this.joursAvant = joursAvant;
        this.expediteur = expediteur;
    }

    /** @return le nombre de rappels envoyes (ou journalises si aucun serveur SMTP n'est configure). */
    @Transactional
    public int envoyerRappels() {
        LocalDate aujourdhui = LocalDate.now(clock);
        List<Abonnement> concernes = abonnementRepository
                .findByStatutAndRappelEnvoyeFalseAndMembreEmailIsNotNullAndDateFinBetween(
                        StatutAbonnement.ACTIF, aujourdhui, aujourdhui.plusDays(joursAvant));
        int envoyes = 0;
        for (Abonnement abonnement : concernes) {
            if (abonnement.isRenouvellementAutomatique()) {
                continue;   // il sera renouvele : pas besoin de prevenir
            }
            if (envoyer(abonnement)) {
                abonnement.setRappelEnvoye(true);
                envoyes++;
            }
        }
        return envoyes;
    }

    private boolean envoyer(Abonnement abonnement) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(expediteur);
        mail.setTo(abonnement.getMembreEmail());
        mail.setSubject("GymFlow : votre abonnement se termine bientot");
        mail.setText("Bonjour,\n\nVotre abonnement " + abonnement.getFormule().getNom()
                + " se termine le " + abonnement.getDateFin().format(FORMAT)
                + ". Pensez a le renouveler a l'accueil pour continuer a profiter de la salle.\n\nL'equipe GymFlow");
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("SMTP non configure : rappel simule pour {} (fin le {})",
                    abonnement.getMembreEmail(), abonnement.getDateFin());
            return true;
        }
        try {
            sender.send(mail);
            return true;
        } catch (MailException exception) {
            log.warn("Rappel non envoye a {} : {}", abonnement.getMembreEmail(), exception.getMessage());
            return false;
        }
    }
}
