package com.gymflow.abonnementservice.service;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Tache quotidienne : expirations / renouvellements, puis rappels avant expiration. */
@Component
public class EcheancesScheduler {

    private final EcheanceService echeanceService;
    private final RappelService rappelService;

    public EcheancesScheduler(EcheanceService echeanceService, RappelService rappelService) {
        this.echeanceService = echeanceService;
        this.rappelService = rappelService;
    }

    // Une seule instance execute la tache ; lockAtLeastFor evite qu'une instance
    // a l'horloge legerement decalee relance la meme execution juste apres.
    @Scheduled(cron = "${gymflow.abonnements.expiration-cron}")
    @SchedulerLock(name = "abonnements-echeances", lockAtLeastFor = "5s", lockAtMostFor = "10m")
    public void executer() {
        echeanceService.traiterEcheances();
        rappelService.envoyerRappels();
    }
}
