package com.gymflow.coursservice.abonnement;

import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "${gymflow.abonnements.service-id}", contextId = "abonnements",
        url = "${gymflow.abonnements.url}")
public interface AbonnementsClient {

    @GetMapping("/api/abonnements/membre/{id}/actif")
    Response chercherActif(@PathVariable("id") String membreId);
}
