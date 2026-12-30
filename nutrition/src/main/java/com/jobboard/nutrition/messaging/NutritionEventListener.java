package com.jobboard.nutrition.messaging;

import com.jobboard.nutrition.dto.EvenementObjectifAtteint;
import com.jobboard.nutrition.dto.EvenementUtilisateurSupprime;
import com.jobboard.nutrition.service.PlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NutritionEventListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(NutritionEventListener.class);
    private final PlanService planService;

    public NutritionEventListener(PlanService planService) {
        this.planService = planService;
    }

    @RabbitListener(queues = "#{@objectifAtteintQueue.name}")
    public void onObjectifAtteint(EvenementObjectifAtteint evenement) {
        System.out.println("===========================");
        System.out.println("   NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println("Objectif atteint : le membre " + evenement.membreId() + " a atteint \"" + evenement.objectif()
                + "\". Pensez a revoir son plan alimentaire.");
        System.out.println("===========================");
        LOGGER.info("objectif.atteint recu : le membre {} a atteint \"{}\". Invitation a revoir son plan alimentaire.",
                evenement.membreId(), evenement.objectif());
    }

    @RabbitListener(queues = "#{@userSupprimeQueue.name}")
    public void onUtilisateurSupprime(EvenementUtilisateurSupprime evenement) {
        if (evenement.utilisateurId() == null || evenement.utilisateurId().isBlank()) {
            LOGGER.warn("Événement user.supprime ignoré : utilisateurId absent.");
            return;
        }
        planService.anonymiserUtilisateur(evenement.utilisateurId());
        LOGGER.info("Plans anonymisés pour l'utilisateur {}.", evenement.utilisateurId());
    }
}
