package com.awd.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * La Gateway joue le role d'OAuth2 Resource Server : elle valide le jeton JWT de Keycloak
 * (signature, emetteur, expiration) puis applique les regles par role avant le routage.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String CLIENT_ID = "apiGateway";

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                // CORS : autorise le frontend Angular (http://localhost:4200), voir corsConfigurationSource()
                .cors(Customizer.withDefaults())
                .authorizeExchange(ex -> ex
                        // Requetes "preflight" CORS du navigateur
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Ouvert : Eureka et Swagger
                        .pathMatchers("/eureka/**", "/swagger-ui.html", "/swagger-ui/**",
                                "/webjars/**", "/v3/api-docs/**").permitAll()
                        // Lecture : tout utilisateur connecte
                        .pathMatchers(HttpMethod.GET, "/api/**").hasAnyRole("membre", "coach", "admin")
                        // Le membre gere ses inscriptions, mesures et objectifs, et commande a la boutique
                        // (valider / annuler une commande reste reserve a l'admin, controle dans la Boutique)
                        .pathMatchers("/api/inscriptions/**", "/api/mesures/**", "/api/objectifs/**", "/api/commandes/**")
                        .hasAnyRole("membre", "coach", "admin")
                        // Le coach gere cours, programmes, exercices, nutrition, et signale les pannes
                        .pathMatchers("/api/cours/**", "/api/programmes/**", "/api/exercices/**",
                                "/api/plans/**", "/api/repas/**", "/api/maintenances/**")
                        .hasAnyRole("coach", "admin")
                        // Le reste (abonnements, formules, equipements, produits de la boutique) : admin seulement
                        .anyExchange().hasRole("admin"))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(jwtConverter())))
                .build();
    }

    /**
     * Transforme les roles du jeton en autorites Spring : admin -> ROLE_admin.
     * Lit les roles du client (resource_access.apiGateway.roles, comme dans le TP)
     * ET les roles du realm (realm_access.roles), pour accepter les deux facons de les creer.
     */
    @Bean
    ReactiveJwtAuthenticationConverter jwtConverter() {
        ReactiveJwtAuthenticationConverter conv = new ReactiveJwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<String> roles = new ArrayList<>();

            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            if (resourceAccess != null && resourceAccess.get(CLIENT_ID) instanceof Map<?, ?> client
                    && client.get("roles") instanceof Collection<?> clientRoles) {
                clientRoles.forEach(r -> roles.add(String.valueOf(r)));
            }

            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> realmRoles) {
                realmRoles.forEach(r -> roles.add(String.valueOf(r)));
            }

            return Flux.fromIterable(roles)
                    .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r));
        });
        return conv;
    }

    /**
     * CORS : le navigateur bloque les appels d'une origine (localhost:4200) vers une autre (localhost:8087)
     * sauf si la Gateway l'autorise explicitement. Le frontend envoie le jeton dans l'en-tete Authorization.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setExposedHeaders(List.of("Location", "Content-Disposition"));
        cors.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }
}
