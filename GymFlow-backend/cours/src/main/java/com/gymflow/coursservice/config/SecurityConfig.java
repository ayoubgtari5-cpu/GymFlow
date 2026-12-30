package com.gymflow.coursservice.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 2e controle de securite (atelier "Securite de MS avec Keycloak") :
 * Cours verifie lui-meme le jeton JWT emis par Keycloak, meme si on l'appelle sans passer par la Gateway.
 * Les regles fines sont sur les methodes du controleur (@PreAuthorize).
 */
@Configuration
public class SecurityConfig {

    static final String CLIENT_ID = "apiGateway";

    @Configuration
    @EnableMethodSecurity
    @ConditionalOnProperty(name = "gymflow.security.enabled", havingValue = "true", matchIfMissing = true)
    static class Active {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            return http
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth
                            // Swagger (lu par la Gateway) et Actuator restent ouverts
                            .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                    "/actuator/**", "/welcome").permitAll()
                            // Tout le reste exige un jeton valide
                            .anyRequest().authenticated())
                    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                            jwt.jwtAuthenticationConverter(jwtConverter())))
                    .build();
        }

        /** Meme logique que la Gateway : roles du realm et du client apiGateway -> ROLE_xxx. */
        private JwtAuthenticationConverter jwtConverter() {
            JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
            conv.setJwtGrantedAuthoritiesConverter(jwt -> {
                List<GrantedAuthority> roles = new ArrayList<>();
                Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
                if (resourceAccess != null && resourceAccess.get(CLIENT_ID) instanceof Map<?, ?> client
                        && client.get("roles") instanceof Collection<?> clientRoles) {
                    clientRoles.forEach(r -> roles.add(new SimpleGrantedAuthority("ROLE_" + r)));
                }
                Map<String, Object> realmAccess = jwt.getClaim("realm_access");
                if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> realmRoles) {
                    realmRoles.forEach(r -> roles.add(new SimpleGrantedAuthority("ROLE_" + r)));
                }
                return roles;
            });
            return conv;
        }
    }

    /** Securite coupee (tests automatiques) : tout est autorise. */
    @Configuration
    @ConditionalOnProperty(name = "gymflow.security.enabled", havingValue = "false")
    static class Desactivee {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            return http.csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                    .build();
        }
    }
}
