package com.jobboard.nutrition.client;

import com.jobboard.nutrition.dto.ObjectifPerformance;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Appel synchrone vers le microservice Performances (nom Eureka : performance-service). */
@FeignClient(name = "performance-service", fallbackFactory = ObjectifClientFallbackFactory.class)
public interface ObjectifClient {
    @GetMapping("/api/objectifs")
    List<ObjectifPerformance> getObjectifs(@RequestParam("membreId") String membreId,
                                           @RequestParam(value = "statut", required = false) String statut);
}
