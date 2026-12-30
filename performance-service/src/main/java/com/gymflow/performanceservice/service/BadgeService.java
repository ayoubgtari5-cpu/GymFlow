package com.gymflow.performanceservice.service;

import com.gymflow.performanceservice.document.Mesure;
import com.gymflow.performanceservice.document.StatutObjectif;
import com.gymflow.performanceservice.dto.BadgeResponse;
import com.gymflow.performanceservice.repository.MesureRepository;
import com.gymflow.performanceservice.repository.ObjectifRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Badges calcules a la demande a partir des mesures et des objectifs (jamais stockes). */
@Service
public class BadgeService {

    private final MesureRepository mesureRepository;
    private final ObjectifRepository objectifRepository;

    public BadgeService(MesureRepository mesureRepository, ObjectifRepository objectifRepository) {
        this.mesureRepository = mesureRepository;
        this.objectifRepository = objectifRepository;
    }

    public List<BadgeResponse> getBadges(Long membreId) {
        long nbMesures = mesureRepository.countByMembreId(membreId);
        Optional<Mesure> premiere = mesureRepository.findFirstByMembreIdOrderByDateAscIdAsc(membreId);
        Optional<Mesure> derniere = mesureRepository.findFirstByMembreIdOrderByDateDescIdDesc(membreId);

        boolean moins5kg = premiere.isPresent() && derniere.isPresent()
                && premiere.get().getPoids() - derniere.get().getPoids() >= 5.0;
        boolean objectifAtteint = objectifRepository.existsByMembreIdAndStatut(membreId, StatutObjectif.ATTEINT);
        boolean imcNormal = derniere.map(Mesure::getImc)
                .map(imc -> imc >= 18.5 && imc < 25.0)
                .orElse(false);

        return List.of(
                new BadgeResponse("PREMIERE_MESURE", "Premiere mesure", "Au moins une mesure enregistree", nbMesures >= 1),
                new BadgeResponse("REGULIER", "Regulier", "Au moins 10 mesures enregistrees", nbMesures >= 10),
                new BadgeResponse("MOINS_5_KG", "Moins 5 kg", "Poids en baisse d'au moins 5 kg depuis la premiere mesure", moins5kg),
                new BadgeResponse("OBJECTIF_ATTEINT", "Objectif atteint", "Au moins un objectif atteint", objectifAtteint),
                new BadgeResponse("IMC_NORMAL", "IMC normal", "Dernier IMC entre 18,5 et 25", imcNormal));
    }
}
