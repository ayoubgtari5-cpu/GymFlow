package com.gymflow.coursservice.service;

import com.gymflow.coursservice.dto.CoursRequest;
import com.gymflow.coursservice.dto.CoursResponse;
import com.gymflow.coursservice.entity.Cours;
import com.gymflow.coursservice.repository.CoursRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CoursService {

    private final CoursRepository coursRepository;
    private final InscriptionService inscriptionService;

    public CoursService(CoursRepository coursRepository, InscriptionService inscriptionService) {
        this.coursRepository = coursRepository;
        this.inscriptionService = inscriptionService;
    }

    public List<CoursResponse> lister(LocalDate semaine) {
        if (semaine == null) {
            return coursRepository.findAll(Sort.by("dateHeureDebut", "id"))
                    .stream().map(CoursService::versReponse).toList();
        }
        LocalDateTime lundi = semaine.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        return coursRepository
                .findByDateHeureDebutGreaterThanEqualAndDateHeureDebutLessThanOrderByDateHeureDebutAscIdAsc(
                        lundi, lundi.plusWeeks(1))
                .stream().map(CoursService::versReponse).toList();
    }

    public CoursResponse lire(Long id) {
        return versReponse(rechercher(id));
    }

    @Transactional
    public CoursResponse creer(CoursRequest request) {
        Cours cours = new Cours(request.titre(), request.discipline(), request.coachId(), request.salle(),
                request.dateHeureDebut(), request.dureeMinutes(), request.capaciteMax());
        return versReponse(coursRepository.save(cours));
    }

    @Transactional
    public CoursResponse modifier(Long id, CoursRequest request) {
        Cours cours = verrouiller(id);
        long confirmes = inscriptionService.compterConfirmations(id);
        if (request.capaciteMax() < confirmes) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La capacité est inférieure aux places confirmées");
        }
        cours.modifier(request.titre(), request.discipline(), request.coachId(), request.salle(),
                request.dateHeureDebut(), request.dureeMinutes(), request.capaciteMax());
        inscriptionService.promouvoirListeAttente(cours, (int) (cours.getCapaciteMax() - confirmes));
        return versReponse(cours);
    }

    @Transactional
    public void supprimer(Long id) {
        Cours cours = verrouiller(id);
        if (inscriptionService.aDesInscriptions(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le cours a encore des inscriptions");
        }
        coursRepository.delete(cours);
    }

    private Cours verrouiller(Long id) {
        return coursRepository.verrouiller(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable"));
    }

    private Cours rechercher(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable"));
    }

    private static CoursResponse versReponse(Cours cours) {
        return new CoursResponse(cours.getId(), cours.getTitre(), cours.getDiscipline(), cours.getCoachId(),
                cours.getSalle(), cours.getDateHeureDebut(), cours.getDureeMinutes(), cours.getCapaciteMax());
    }
}
