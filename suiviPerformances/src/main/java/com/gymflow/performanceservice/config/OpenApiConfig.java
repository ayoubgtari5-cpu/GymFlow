package com.gymflow.performanceservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI performanceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("GymFlow - Microservice Performances")
                .version("1.0")
                .description("Objectifs, mesures, IMC, courbe d'evolution et badges (MongoDB)"));
    }
}
