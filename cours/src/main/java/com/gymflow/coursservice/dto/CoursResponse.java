package com.gymflow.coursservice.dto;

import java.time.LocalDateTime;

public record CoursResponse(Long id, String titre, String discipline, String coachId,
                            String salle, LocalDateTime dateHeureDebut, int dureeMinutes,
                            int capaciteMax) {
}
