package com.gymflow.performanceservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Declare l'echange topic durable gymflow.performances ; Nutrition y lie sa file. */
@Configuration(proxyBeanMethods = false)
public class RabbitConfig {

    @Bean
    public TopicExchange performancesExchange(@Value("${gymflow.rabbitmq.exchange:gymflow.performances}") String nom) {
        return new TopicExchange(nom, true, false);
    }
}
