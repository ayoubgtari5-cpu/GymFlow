package com.gymflow.abonnementservice.service;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.messaging.AbonnementTermine;
import com.gymflow.abonnementservice.messaging.TypeEvenement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Traite les abonnements actifs arrives a echeance :
 * renouvellement automatique si demande et si la formule est encore proposee,
 * sinon passage a EXPIRE et publication de abonnement.expire.
 */
@Service
public class EcheanceService {

    private static final Logger log = LoggerFactory.getLogger(EcheanceService.class);

    private final AbonnementRepository abonnementRepository;
    private final ApplicationEventPublisher evenements;
    private final Clock clock;

    public EcheanceService(AbonnementRepository abonnementRepository, ApplicationEventPublisher evenements, Clock clock) {
        this.abonnementRepository = abonnementRepository;
        this.evenements = evenements;
        this.clock = clock;
    }

    /** @return le nombre d'abonnements expires. */
    @Transactional
    public int traiterEcheances() {
        LocalDate aujourdhui = LocalDate.now(clock);
        List<Abonnement> echus = abonnementRepository.findByStatutAndDateFinBefore(StatutAbonnement.ACTIF, aujourdhui);
        int expires = 0;
        for (Abonnement abonnement : echus) {
            if (abonnement.isRenouvellementAutomatique() && abonnement.getFormule().isActive()) {
                renouveler(abonnement, aujourdhui);
            } else {
                abonnement.setStatut(StatutAbonnement.EXPIRE);
                evenements.publishEvent(new AbonnementTermine(TypeEvenement.EXPIRE,
                        abonnement.getMembreId(), clock.instant()));
                expires++;
            }
        }
        if (!echus.isEmpty()) {
            log.info("Echeances : {} abonnement(s) expire(s), {} renouvele(s)", expires, echus.size() - expires);
        }
        return expires;
    }

    /** Enchaine les periodes jusqu'a couvrir aujourd'hui (utile si le service etait arrete). */
    private void renouveler(Abonnement abonnement, LocalDate aujourdhui) {
        int duree = abonnement.getFormule().getDureeMois();
        while (abonnement.getDateFin().isBefore(aujourdhui)) {
            LocalDate debut = abonnement.getDateFin().plusDays(1);
            abonnement.setDateDebut(debut);
            abonnement.setDateFin(AbonnementService.calculerDateFin(debut, duree));
        }
        abonnement.setRappelEnvoye(false);
    }
}
