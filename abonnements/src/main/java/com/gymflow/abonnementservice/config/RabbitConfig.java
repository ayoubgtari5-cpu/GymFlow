package com.gymflow.abonnementservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declare l'echange topic durable gymflow.abonnements. Chaque abonne (Cours, ...)
 * declare et lie sa propre file : Abonnements ne connait pas ses consommateurs.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "gymflow.rabbitmq.enabled", havingValue = "true")
public class RabbitConfig {

    @Bean
    public TopicExchange abonnementsExchange(@Value("${gymflow.rabbitmq.exchange}") String nom) {
        return new TopicExchange(nom, true, false);
    }
}
