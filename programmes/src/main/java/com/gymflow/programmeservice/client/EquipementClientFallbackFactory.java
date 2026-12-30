package com.gymflow.programmeservice.client;

import com.gymflow.programmeservice.exception.ResourceNotFoundException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Appele quand equipement-service repond en erreur ou ne repond pas.
 * - 404 : l'equipement n'existe pas -> on le signale au client (404).
 * - autre panne : on renvoie null -> l'exercice est enregistre avec l'etat A_VERIFIER.
 */
@Component
public class EquipementClientFallbackFactory implements FallbackFactory<EquipementClient> {

    private static final Logger log = LoggerFactory.getLogger(EquipementClientFallbackFactory.class);

    @Override
    public EquipementClient create(Throwable cause) {
        return new EquipementClient() {
            @Override
            public List<EquipementDto> getEquipements() {
                log.warn("equipement-service indisponible (liste) : {}", cause.toString());
                return List.of();
            }

            @Override
            public EquipementDto getEquipement(Long id) {
                if (cause instanceof FeignException.NotFound) {
                    throw new ResourceNotFoundException("Equipement", id);
                }
                log.warn("equipement-service indisponible pour l'equipement {} : {}", id, cause.toString());
                return null;
            }
        };
    }
}
