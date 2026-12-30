package com.jobboard.nutrition.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Produit renvoye par le microservice Boutique (GET /api/produits?categorie=complement).
 * Seuls les champs utiles a Nutrition sont lus ; les autres sont ignores.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProduitBoutique(Long id, String nom, String categorie, String description, BigDecimal prix,
                              Integer quantiteStock) {
}
