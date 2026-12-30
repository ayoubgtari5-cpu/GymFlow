package com.gymflow.programmeservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI programmeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("GymFlow - Microservice Programmes")
                .version("1.0")
                .description("Programmes d'entrainement, exercices, seances, avancement et export PDF (Ayoub Gtari)"));
    }
}
