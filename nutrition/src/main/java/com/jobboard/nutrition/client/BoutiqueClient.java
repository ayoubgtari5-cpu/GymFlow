package com.jobboard.nutrition.client;

import com.jobboard.nutrition.dto.ProduitBoutique;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Appel synchrone vers le microservice Boutique (NestJS, nom Eureka : boutique-service).
 * Le jeton de l'utilisateur est relaye par FeignTokenRelayConfig.
 */
@FeignClient(name = "boutique-service", fallbackFactory = BoutiqueClientFallbackFactory.class)
public interface BoutiqueClient {

    @GetMapping("/api/produits")
    List<ProduitBoutique> getProduits(@RequestParam("categorie") String categorie);
}
