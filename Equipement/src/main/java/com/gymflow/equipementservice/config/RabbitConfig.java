package com.gymflow.equipementservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declare l'echange topic durable gymflow.equipements.
 * Chaque consommateur (Programmes, ...) declare et lie sa propre file.
 */
@Configuration(proxyBeanMethods = false)
public class RabbitConfig {

    @Bean
    public TopicExchange equipementsExchange(@Value("${gymflow.rabbitmq.exchange:gymflow.equipements}") String nom) {
        return new TopicExchange(nom, true, false);
    }
}
