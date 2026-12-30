package com.gymflow.coursservice.abonnement;

import com.gymflow.coursservice.service.InscriptionService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "gymflow.rabbitmq.enabled", havingValue = "true")
class AbonnementsListener {

    private final ObjectMapper json;
    private final InscriptionService inscriptions;

    AbonnementsListener(ObjectMapper json, InscriptionService inscriptions) {
        this.json = json;
        this.inscriptions = inscriptions;
    }

    @RabbitListener(queues = "${gymflow.rabbitmq.queue}")
    public void recevoir(Message message) {
        AbonnementTermine evenement;
        try {
            evenement = json.readValue(message.getBody(), AbonnementTermine.class);
        } catch (JacksonException exception) {
            throw new AmqpRejectAndDontRequeueException("Événement abonnement illisible", exception);
        }
        if (evenement == null || evenement.membreId() == null || evenement.membreId().isBlank()
                || evenement.membreId().length() > 100 || evenement.survenuLe() == null) {
            throw new AmqpRejectAndDontRequeueException("membreId et survenuLe sont requis");
        }
        inscriptions.annulerInscriptionsAVenir(evenement.membreId(), evenement.survenuLe());
        System.out.println("===========================");
        System.out.println("   NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println("Abonnement termine (" + message.getMessageProperties().getReceivedRoutingKey()
                + ") : inscriptions a venir du membre " + evenement.membreId() + " annulees");
        System.out.println("===========================");

    }
}
