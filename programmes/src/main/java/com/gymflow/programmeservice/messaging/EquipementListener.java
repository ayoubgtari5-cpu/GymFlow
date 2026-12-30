package com.gymflow.programmeservice.messaging;

import com.gymflow.programmeservice.entity.EtatEquipement;
import com.gymflow.programmeservice.entity.Exercice;
import com.gymflow.programmeservice.repository.ExerciceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Communication asynchrone Equipement -> Programmes.
 * equipement.hors-service : les exercices qui utilisent l'equipement passent HORS_SERVICE.
 * equipement.repare      : ils redeviennent DISPONIBLE.
 */
@Component
public class EquipementListener {

    private static final Logger log = LoggerFactory.getLogger(EquipementListener.class);

    private final ObjectMapper json;
    private final ExerciceRepository exerciceRepository;

    public EquipementListener(ObjectMapper json, ExerciceRepository exerciceRepository) {
        this.json = json;
        this.exerciceRepository = exerciceRepository;
    }

    @RabbitListener(queues = "${gymflow.rabbitmq.equipements-queue}")
    @Transactional
    public void recevoir(Message message) {
        String cle = message.getMessageProperties().getReceivedRoutingKey();
        EquipementEvenement evenement;
        try {
            evenement = json.readValue(message.getBody(), EquipementEvenement.class);
        } catch (JacksonException exception) {
            throw new AmqpRejectAndDontRequeueException("Evenement equipement illisible", exception);
        }
        if (evenement == null || evenement.equipementId() == null) {
            throw new AmqpRejectAndDontRequeueException("equipementId est requis");
        }
        EtatEquipement nouvelEtat = switch (cle) {
            case "equipement.hors-service" -> EtatEquipement.HORS_SERVICE;
            case "equipement.repare" -> EtatEquipement.DISPONIBLE;
            default -> throw new AmqpRejectAndDontRequeueException("Cle de routage inconnue : " + cle);
        };
        List<Exercice> exercices = exerciceRepository.findByEquipementId(evenement.equipementId());
        exercices.forEach(e -> e.setEtatEquipement(nouvelEtat));
        exerciceRepository.saveAll(exercices);
        System.out.println("===========================");
        System.out.println("   NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println("Equipement " + evenement.nom() + " (" + cle + ") : " + exercices.size()
                + " exercice(s) passe(s) a " + nouvelEtat);
        System.out.println("===========================");
        log.info("{} recu pour l'equipement {} ({}) : {} exercice(s) passe(s) a {}", cle,
                evenement.equipementId(), evenement.nom(), exercices.size(), nouvelEtat);
    }
}
