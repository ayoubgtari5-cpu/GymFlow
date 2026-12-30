package com.gymflow.programmeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Communication synchrone Programmes -> Equipement.
 * "equipement-service" est le nom enregistre dans Eureka : pas d'URL en dur.
 */
@FeignClient(name = "equipement-service", fallbackFactory = EquipementClientFallbackFactory.class)
public interface EquipementClient {

    @GetMapping("/api/equipements")
    List<EquipementDto> getEquipements();

    @GetMapping("/api/equipements/{id}")
    EquipementDto getEquipement(@PathVariable("id") Long id);
}
