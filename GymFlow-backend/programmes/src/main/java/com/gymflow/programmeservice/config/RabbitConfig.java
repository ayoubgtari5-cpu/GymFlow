package com.gymflow.programmeservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Programmes declare sa propre file et la lie a l'echange gymflow.equipements.
 * Les messages illisibles partent dans la file ".echecs" (dead letter) au lieu de boucler.
 */
@Configuration(proxyBeanMethods = false)
public class RabbitConfig {

    @Bean
    Declarables evenementsEquipement(@Value("${gymflow.rabbitmq.equipements-exchange}") String exchangeName,
                                     @Value("${gymflow.rabbitmq.equipements-queue}") String queueName) {
        TopicExchange exchange = new TopicExchange(exchangeName, true, false);
        Queue echecs = QueueBuilder.durable(queueName + ".echecs").build();
        Queue file = QueueBuilder.durable(queueName)
                .deadLetterExchange("")
                .deadLetterRoutingKey(echecs.getName())
                .build();
        Binding horsService = BindingBuilder.bind(file).to(exchange).with("equipement.hors-service");
        Binding repare = BindingBuilder.bind(file).to(exchange).with("equipement.repare");
        return new Declarables(exchange, file, echecs, horsService, repare);
    }
}
