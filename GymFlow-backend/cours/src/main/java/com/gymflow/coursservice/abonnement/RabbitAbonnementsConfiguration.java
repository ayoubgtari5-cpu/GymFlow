package com.gymflow.coursservice.abonnement;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "gymflow.rabbitmq.enabled", havingValue = "true")
class RabbitAbonnementsConfiguration {

    @Bean
    Declarables evenementsAbonnement(@Value("${gymflow.rabbitmq.exchange}") String exchangeName,
                                    @Value("${gymflow.rabbitmq.queue}") String queueName) {
        TopicExchange exchange = new TopicExchange(exchangeName);
        Queue echecs = QueueBuilder.durable(queueName + ".echecs").build();
        Queue inscriptions = QueueBuilder.durable(queueName)
                .deadLetterExchange("")
                .deadLetterRoutingKey(echecs.getName())
                .build();
        return new Declarables(exchange, inscriptions, echecs,
                BindingBuilder.bind(inscriptions).to(exchange).with("abonnement.expire"),
                BindingBuilder.bind(inscriptions).to(exchange).with("abonnement.resilie"));
    }
}
