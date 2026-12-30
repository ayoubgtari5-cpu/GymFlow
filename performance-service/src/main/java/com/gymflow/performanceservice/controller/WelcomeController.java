package com.gymflow.performanceservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Atelier Config Server : welcome.message vient du serveur de configuration
 * (config/performance-service.properties). @RefreshScope : POST /actuator/refresh recharge la valeur sans redemarrer.
 */
@RestController
@RefreshScope
public class WelcomeController {

    @Value("${welcome.message:Welcome to GymFlow}")
    private String welcomeMessage;

    @GetMapping("/welcome")
    public String welcome() {
        return welcomeMessage;
    }
}
