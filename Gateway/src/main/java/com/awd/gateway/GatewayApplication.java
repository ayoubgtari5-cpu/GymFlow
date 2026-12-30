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
                // Microservice 7 (NestJS) : enregistre dans Eureka comme les services Spring
                .route("boutique-service", r -> r.path("/api/produits/**", "/api/commandes/**")
                        .uri("lb://BOUTIQUE-SERVICE"))

                // Documentation Swagger : /v3/api-docs/<service> -> /v3/api-docs du microservice.
                // preserveHostHeader : le service voit "localhost:8087", donc "Try it out" passe par la Gateway.
                .route("docs-abonnements", r -> r.path("/v3/api-docs/abonnements")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/abonnements", "/v3/api-docs"))
                        .uri("lb://ABONNEMENT-SERVICE"))
                .route("docs-equipements", r -> r.path("/v3/api-docs/equipements")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/equipements", "/v3/api-docs"))
                        .uri("lb://EQUIPEMENT-SERVICE"))
                .route("docs-cours", r -> r.path("/v3/api-docs/cours")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/cours", "/v3/api-docs"))
                        .uri("lb://COURS-SERVICE"))
                .route("docs-programmes", r -> r.path("/v3/api-docs/programmes")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/programmes", "/v3/api-docs"))
                        .uri("lb://PROGRAMME-SERVICE"))
                .route("docs-performances", r -> r.path("/v3/api-docs/performances")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/performances", "/v3/api-docs"))
                        .uri("lb://PERFORMANCE-SERVICE"))
                .route("docs-nutrition", r -> r.path("/v3/api-docs/nutrition")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/nutrition", "/v3/api-docs"))
                        .uri("lb://NUTRITION-SERVICE"))
                .route("docs-boutique", r -> r.path("/v3/api-docs/boutique")
                        .filters(f -> f.preserveHostHeader().rewritePath("/v3/api-docs/boutique", "/v3/api-docs"))
                        .uri("lb://BOUTIQUE-SERVICE"))
                .build();
    }
}
