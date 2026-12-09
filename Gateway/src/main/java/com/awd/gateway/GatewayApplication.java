package com.awd.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    /**
     * Point d'entree unique GymFlow (port 8087).
     * lb://NOM = nom enregistre dans Eureka : la Gateway trouve l'adresse et repartit la charge.
     */
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("abonnement-service", r -> r.path("/api/abonnements/**", "/api/formules/**")
                        .uri("lb://ABONNEMENT-SERVICE"))
                .route("equipement-service", r -> r.path("/api/equipements/**", "/api/maintenances/**")
                        .uri("lb://EQUIPEMENT-SERVICE"))
                .route("cours-service", r -> r.path("/api/cours/**", "/api/inscriptions/**")
                        .uri("lb://COURS-SERVICE"))
                .route("programme-service", r -> r.path("/api/programmes/**", "/api/exercices/**")
                        .uri("lb://PROGRAMME-SERVICE"))
                .route("performance-service", r -> r.path("/api/mesures/**", "/api/objectifs/**", "/api/badges/**")
                        .uri("lb://PERFORMANCE-SERVICE"))
                .route("nutrition-service", r -> r.path("/api/plans/**", "/api/repas/**")
                        .uri("lb://NUTRITION-SERVICE"))
                .build();
    }
}
