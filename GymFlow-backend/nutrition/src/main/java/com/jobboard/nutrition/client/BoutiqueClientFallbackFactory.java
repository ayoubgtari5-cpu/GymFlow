package com.jobboard.nutrition.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/** Boutique indisponible : le plan s'affiche sans suggestions de produits (Resilience4j). */
@Component
public class BoutiqueClientFallbackFactory implements FallbackFactory<BoutiqueClient> {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoutiqueClientFallbackFactory.class);

    @Override
    public BoutiqueClient create(Throwable cause) {
        return categorie -> {
            LOGGER.warn("boutique-service indisponible ({}) : plan sans suggestions", cause.toString());
            return List.of();
        };
    }
}
