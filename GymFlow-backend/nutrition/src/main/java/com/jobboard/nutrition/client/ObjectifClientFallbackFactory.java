package com.jobboard.nutrition.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/** Performances indisponible : aucun objectif, le coach garde l'objectif saisi a la main. */
@Component
public class ObjectifClientFallbackFactory implements FallbackFactory<ObjectifClient> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ObjectifClientFallbackFactory.class);

    @Override
    public ObjectifClient create(Throwable cause) {
        return (membreId, statut) -> {
            LOGGER.warn("performance-service indisponible pour le membre {} : {}", membreId, cause.toString());
            return List.of();
        };
    }
}
