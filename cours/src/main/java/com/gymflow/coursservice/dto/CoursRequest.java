package com.gymflow.coursservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CoursRequest(
        @NotBlank @Size(max = 120) String titre,
        @NotBlank @Size(max = 80) String discipline,
        @NotBlank @Size(max = 100) String coachId,
        @NotBlank @Size(max = 80) String salle,
        @NotNull LocalDateTime dateHeureDebut,
        @Positive int dureeMinutes,
        @Positive int capaciteMax
) {
}
