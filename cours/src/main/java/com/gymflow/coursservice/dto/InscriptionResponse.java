package com.gymflow.coursservice.dto;

import com.gymflow.coursservice.entity.StatutInscription;

import java.time.Instant;

public record InscriptionResponse(Long id, Long coursId, String membreId, Instant dateInscription,
                                  StatutInscription statut, boolean presence) {
}
