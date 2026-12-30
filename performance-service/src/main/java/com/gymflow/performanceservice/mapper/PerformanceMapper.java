package com.gymflow.performanceservice.mapper;

import com.gymflow.performanceservice.document.Mesure;
import com.gymflow.performanceservice.dto.MesureResponse;

/** Conversions document -> DTO (l'ObjectifResponse est construit par ObjectifService, qui calcule l'atteinte). */
public final class PerformanceMapper {

    private PerformanceMapper() {
    }

    public static MesureResponse toResponse(Mesure m) {
        return new MesureResponse(m.getId(), m.getMembreId(), m.getDate(), m.getPoids(), m.getTaille(),
                m.getTourDeTaille(), m.getImc(), m.getCommentaireCoach());
    }
}
