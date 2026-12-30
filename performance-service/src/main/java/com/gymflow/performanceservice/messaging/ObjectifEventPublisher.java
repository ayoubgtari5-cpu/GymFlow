package com.gymflow.performanceservice.messaging;

import com.gymflow.performanceservice.document.Objectif;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

/**
 * Communication asynchrone Performance -> Nutrition.
 * Publie "objectif.atteint" sur l'echange topic gymflow.performances.
 * Une panne de RabbitMQ ne bloque pas l'enregistrement de la mesure : on journalise seulement.
 */
@Component
public class ObjectifEventPublisher {

    public static final String OBJECTIF_ATTEINT = "objectif.atteint";

    private static final Logger log = LoggerFactory.getLogger(ObjectifEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper json;
    private final String exchange;

    public ObjectifEventPublisher(RabbitTemplate rabbitTemplate, ObjectMapper json,
                                  @Value("${gymflow.rabbitmq.exchange:gymflow.performances}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.json = json;
        this.exchange = exchange;
    }

    public void objectifAtteint(Objectif objectif) {
        ObjectifAtteintEvent evenement = new ObjectifAtteintEvent(String.valueOf(objectif.getMembreId()),
                objectif.getId(), objectif.getTitre(), objectif.getType().name(), objectif.getValeurCible(),
                LocalDate.now());
        try {
            rabbitTemplate.send(exchange, OBJECTIF_ATTEINT, MessageBuilder.withBody(json.writeValueAsBytes(evenement))
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .setContentEncoding("UTF-8")
                    .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                    .build());
            log.info("objectif.atteint publie pour le membre {} ({})", evenement.membreId(), evenement.objectif());
            System.out.println("Notification envoyée à RabbitMQ : objectif.atteint - membre " + evenement.membreId()
                    + " a atteint \"" + evenement.objectif() + "\"");
        } catch (AmqpException exception) {
            log.error("Echec de publication de objectif.atteint pour le membre {}", evenement.membreId(), exception);
        }
    }
}
