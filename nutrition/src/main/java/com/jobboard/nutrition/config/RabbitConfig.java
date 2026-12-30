package com.jobboard.nutrition.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    @Bean
    Queue objectifAtteintQueue(@Value("${app.messaging.objectif-atteint-queue:objectif.atteint}") String name) {
        return new Queue(name, true);
    }

    /** Echange publie par performance-service : on y lie la file objectif.atteint. */
    @Bean
    TopicExchange performancesExchange(@Value("${app.messaging.performances-exchange:gymflow.performances}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    Binding objectifAtteintBinding(Queue objectifAtteintQueue, TopicExchange performancesExchange) {
        return BindingBuilder.bind(objectifAtteintQueue).to(performancesExchange).with("objectif.atteint");
    }

    @Bean
    Queue userSupprimeQueue(@Value("${app.messaging.user-supprime-queue:user.supprime}") String name) {
        return new Queue(name, true);
    }

    @Bean
    MessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
