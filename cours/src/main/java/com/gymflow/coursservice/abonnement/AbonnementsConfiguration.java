package com.gymflow.coursservice.abonnement;

import feign.FeignException;
import feign.Response;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Configuration(proxyBeanMethods = false)
class AbonnementsConfiguration {

    @Bean
    @Profile("demo")
    VerificationAbonnement verificationDemo() {
        return membreId -> {};
    }

    @Configuration(proxyBeanMethods = false)
    @EnableFeignClients(clients = AbonnementsClient.class)
    @Profile("!demo")
    static class Integration {

        @Bean
        VerificationAbonnement verificationAbonnements(AbonnementsClient client) {
            return membreId -> {
                try (Response reponse = client.chercherActif(membreId)) {
                    if (reponse.status() == HttpStatus.NOT_FOUND.value()) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Aucun abonnement actif pour ce membre");
                    }
                    if (reponse.status() != HttpStatus.OK.value()) {
                        throw indisponible();
                    }
                } catch (FeignException exception) {
                    throw indisponible();
                }
            };
        }

        private static ResponseStatusException indisponible() {
            return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La vérification de l’abonnement est momentanément indisponible");
        }
    }
}
