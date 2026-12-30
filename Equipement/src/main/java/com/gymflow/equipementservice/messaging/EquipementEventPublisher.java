package com.gymflow.equipementservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

/**
 * Communication asynchrone Equipement -> (Programmes, ...).
 * Publie sur l'echange topic gymflow.equipements, apres le commit de la transaction :
 * on n'annonce jamais un changement d'etat annule en base.
 */
@Component
public class EquipementEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EquipementEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper json;
    private final String exchange;

    public EquipementEventPublisher(RabbitTemplate rabbitTemplate, ObjectMapper json,
                                    @Value("${gymflow.rabbitmq.exchange:gymflow.equipements}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.json = json;
        this.exchange = exchange;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void publier(EquipementEvenement evenement) {
        try {
            rabbitTemplate.send(exchange, evenement.cleRoutage(), versMessage(evenement));
            log.info("{} publie pour l'equipement {} ({})", evenement.cleRoutage(),
                    evenement.equipementId(), evenement.nom());
            System.out.println("Notification envoyée à RabbitMQ : " + evenement.cleRoutage() + " - " + evenement.nom());
        } catch (AmqpException exception) {
            // La base est deja a jour : on journalise l'echec (RabbitMQ arrete ?)
            log.error("Echec de publication de {} pour l'equipement {}", evenement.cleRoutage(),
                    evenement.equipementId(), exception);
        }
    }

    Message versMessage(EquipementEvenement evenement) {
        return MessageBuilder.withBody(json.writeValueAsBytes(evenement.message()))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding("UTF-8")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();
    }
}
