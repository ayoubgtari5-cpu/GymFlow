package com.gymflow.programmeservice.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Relais du jeton pour OpenFeign : le service appele est lui aussi protege par Keycloak.
 * On recopie l'en-tete "Authorization: Bearer ..." de la requete recue dans l'appel Feign.
 */
@Configuration
public class FeignTokenRelayConfig {

    @Bean
    RequestInterceptor relaiJetonKeycloak() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs) {
                String jeton = attributs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (jeton != null && !template.headers().containsKey(HttpHeaders.AUTHORIZATION)) {
                    template.header(HttpHeaders.AUTHORIZATION, jeton);
                }
            }
        };
    }
}
