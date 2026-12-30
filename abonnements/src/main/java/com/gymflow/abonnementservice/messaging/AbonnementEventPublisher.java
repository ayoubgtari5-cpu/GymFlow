package com.gymflow.abonnementservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

/**
 * Publie les fins d'abonnement sur RabbitMQ, une fois la transaction validee :
 * on n'annonce jamais un changement qui aurait ete annule en base.
 * Si RabbitMQ est desactive (developpement), l'evenement est seulement journalise.
 */
@Component
public class AbonnementEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AbonnementEventPublisher.class);

    private final ObjectProvider<RabbitTemplate> rabbitTemplate;
    private final ObjectMapper json;
    private final boolean actif;
    private final String exchange;

    public AbonnementEventPublisher(ObjectProvider<RabbitTemplate> rabbitTemplate, ObjectMapper json,
                                    @Value("${gymflow.rabbitmq.enabled:false}") boolean actif,
                                    @Value("${gymflow.rabbitmq.exchange:gymflow.abonnements}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.json = json;
        this.actif = actif;
        this.exchange = exchange;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void publier(AbonnementTermine evenement) {
        String cle = evenement.type().cleRoutage();
        if (!actif) {
            log.info("RabbitMQ desactive : {} non publie pour le membre {}", cle, evenement.membreId());
            return;
        }
        try {
            rabbitTemplate.getObject().send(exchange, cle, versMessage(evenement));
            log.info("{} publie pour le membre {}", cle, evenement.membreId());
            System.out.println("Notification envoyée à RabbitMQ : " + cle + " (membre " + evenement.membreId() + ")");
        } catch (AmqpException exception) {
            // La base est deja a jour : on journalise pour pouvoir republier (piste : pattern outbox)
            log.error("Echec de publication de {} pour le membre {}", cle, evenement.membreId(), exception);
        }
    }

    Message versMessage(AbonnementTermine evenement) {
        return MessageBuilder.withBody(json.writeValueAsBytes(evenement.message()))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding("UTF-8")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();
    }
}
