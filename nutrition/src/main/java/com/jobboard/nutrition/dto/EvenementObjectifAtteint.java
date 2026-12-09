package com.jobboard.nutrition.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Message "objectif.atteint" publie par performance-service (champs en trop ignores). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EvenementObjectifAtteint(String membreId, String objectifId, String objectif) {
}
