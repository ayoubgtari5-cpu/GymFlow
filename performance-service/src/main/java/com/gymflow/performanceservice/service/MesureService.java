package com.gymflow.performanceservice.service;

import com.gymflow.performanceservice.document.Mesure;
import com.gymflow.performanceservice.dto.MesureRequest;
import com.gymflow.performanceservice.dto.MesureResponse;
import com.gymflow.performanceservice.exception.ResourceNotFoundException;
import com.gymflow.performanceservice.mapper.PerformanceMapper;
import com.gymflow.performanceservice.repository.MesureRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Mesures corporelles : l'IMC est calcule a chaque ajout ou modification. */
@Service
public class MesureService {

    private final MesureRepository mesureRepository;
    private final ObjectifService objectifService;

    public MesureService(MesureRepository mesureRepository, ObjectifService objectifService) {
        this.mesureRepository = mesureRepository;
        this.objectifService = objectifService;
    }

    /** Courbe d'evolution d'un membre (triee par date), ou toutes les mesures si membreId est absent. */
    public List<MesureResponse> search(Long membreId) {
        List<Mesure> mesures = membreId != null
                ? mesureRepository.findByMembreIdOrderByDateAscIdAsc(membreId)
                : mesureRepository.findAll(Sort.by("membreId", "date"));
        return mesures.stream().map(PerformanceMapper::toResponse).toList();
    }

    public MesureResponse findById(String id) {
        return PerformanceMapper.toResponse(getMesure(id));
    }

    public MesureResponse create(MesureRequest request) {
        Mesure mesure = new Mesure();
        apply(mesure, request);
        Mesure saved = mesureRepository.save(mesure);
        objectifService.verifierObjectifs(saved.getMembreId());
        return PerformanceMapper.toResponse(saved);
    }

    public MesureResponse update(String id, MesureRequest request) {
        Mesure mesure = getMesure(id);
        apply(mesure, request);
        Mesure saved = mesureRepository.save(mesure);
        objectifService.verifierObjectifs(saved.getMembreId());
        return PerformanceMapper.toResponse(saved);
    }

    public void delete(String id) {
        mesureRepository.delete(getMesure(id));
    }

    /** IMC = poids (kg) / taille (m) au carre, arrondi a une decimale. */
    static double imc(double poidsKg, double tailleCm) {
        double m = tailleCm / 100.0;
        return Math.round(poidsKg / (m * m) * 10) / 10.0;
    }

    private void apply(Mesure mesure, MesureRequest r) {
        mesure.setMembreId(r.membreId());
        mesure.setDate(r.date() != null ? r.date() : (mesure.getDate() != null ? mesure.getDate() : LocalDate.now()));
        mesure.setPoids(r.poids());
        mesure.setTaille(r.taille());
        mesure.setTourDeTaille(r.tourDeTaille());
        mesure.setCommentaireCoach(r.commentaireCoach());
        mesure.setImc(imc(r.poids(), r.taille()));
    }

    private Mesure getMesure(String id) {
        return mesureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesure", id));
    }
}
