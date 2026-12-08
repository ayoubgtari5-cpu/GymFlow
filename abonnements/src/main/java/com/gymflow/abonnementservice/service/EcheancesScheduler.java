package com.gymflow.abonnementservice.service;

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

    @Scheduled(cron = "${gymflow.abonnements.expiration-cron}")
    public void executer() {
        echeanceService.traiterEcheances();
        rappelService.envoyerRappels();
    }
}
