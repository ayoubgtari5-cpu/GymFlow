package com.jobboard.nutrition.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI nutritionOpenApi() {
        return new OpenAPI()
                .info(new Info().title("GymFlow - Nutrition API")
                        .version("1.0.0")
                        .description("Gestion des plans alimentaires et des repas."));
    }
}
