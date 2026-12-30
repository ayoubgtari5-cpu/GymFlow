package com.gymflow.programmeservice.service;

import com.gymflow.programmeservice.client.EquipementClient;
import com.gymflow.programmeservice.client.EquipementDto;
import com.gymflow.programmeservice.entity.EtatEquipement;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.gymflow.programmeservice.dto.ExerciceRequest;
import com.gymflow.programmeservice.dto.ExerciceResponse;
import com.gymflow.programmeservice.entity.Exercice;
import com.gymflow.programmeservice.entity.Niveau;
import com.gymflow.programmeservice.exception.ConflictException;
import com.gymflow.programmeservice.exception.ResourceNotFoundException;
import com.gymflow.programmeservice.mapper.ProgrammeMapper;
import com.gymflow.programmeservice.repository.ExerciceRepository;
import com.gymflow.programmeservice.repository.ProgrammeRepository;
import com.gymflow.programmeservice.repository.SeanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExerciceService {

    private final ExerciceRepository exerciceRepository;
    private final ProgrammeRepository programmeRepository;
    private final SeanceRepository seanceRepository;
    private final EquipementClient equipementClient;

    public ExerciceService(ExerciceRepository exerciceRepository,
                           ProgrammeRepository programmeRepository,
                           SeanceRepository seanceRepository,
                           EquipementClient equipementClient) {
        this.exerciceRepository = exerciceRepository;
        this.programmeRepository = programmeRepository;
        this.seanceRepository = seanceRepository;
        this.equipementClient = equipementClient;
    }

    /** Liste les exercices, filtres optionnels par muscle cible et par niveau. */
    @Transactional(readOnly = true)
    public List<ExerciceResponse> search(String muscle, Niveau niveau) {
        String m = (muscle == null || muscle.isBlank()) ? null : muscle.trim();
        return exerciceRepository.search(m, niveau).stream().map(ProgrammeMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExerciceResponse findById(Long id) {
        return ProgrammeMapper.toResponse(getExercice(id));
    }

    public ExerciceResponse create(ExerciceRequest request) {
        Exercice exercice = ProgrammeMapper.toEntity(request);
        exercice.setEtatEquipement(verifierEquipement(exercice.getEquipementId()));
        return ProgrammeMapper.toResponse(exerciceRepository.save(exercice));
    }

    public ExerciceResponse update(Long id, ExerciceRequest request) {
        Exercice exercice = getExercice(id);
        ProgrammeMapper.updateEntity(exercice, request);
        exercice.setEtatEquipement(verifierEquipement(exercice.getEquipementId()));
        return ProgrammeMapper.toResponse(exerciceRepository.saveAndFlush(exercice));
    }

    /** Un exercice utilise dans un programme ou dans une seance ne peut pas etre supprime (409). */
    public void delete(Long id) {
        Exercice exercice = getExercice(id);
        if (programmeRepository.existsByExercicesId(id) || seanceRepository.existsByExerciceId(id)) {
            throw new ConflictException("Exercice " + id + " is used in a programme; remove it from the programme first");
        }
        exerciceRepository.delete(exercice);
    }

    /**
     * Communication synchrone (OpenFeign) : demande a equipement-service l'etat de l'equipement.
     * - pas d'equipement : DISPONIBLE
     * - equipement inexistant : 404 (leve par le fallback)
     * - equipement HORS_SERVICE : 409, on ne cree pas d'exercice sur une machine en panne
     * - equipement-service injoignable : A_VERIFIER (le fallback renvoie null)
     */
    EtatEquipement verifierEquipement(Long equipementId) {
        if (equipementId == null) {
            return EtatEquipement.DISPONIBLE;
        }
        EquipementDto equipement = equipementClient.getEquipement(equipementId);
        if (equipement == null) {
            return EtatEquipement.A_VERIFIER;
        }
        if (!equipement.enService()) {
            throw new ConflictException("Equipement " + equipementId + " (" + equipement.nom()
                    + ") est hors service : choisissez un autre equipement");
        }
        return EtatEquipement.DISPONIBLE;
    }

    // ---------------------------------------------- donnees d'Equipement (OpenFeign)

    /** Liste des equipements, recuperee dans equipement-service par Feign (vide si indisponible). */
    @Transactional(readOnly = true)
    public List<EquipementDto> listerEquipements() {
        return equipementClient.getEquipements();
    }

    /** Equipement utilise par un exercice, recupere dans equipement-service par Feign. */
    @Transactional(readOnly = true)
    public EquipementDto equipementDeLExercice(Long exerciceId) {
        Exercice exercice = getExercice(exerciceId);
        if (exercice.getEquipementId() == null) {
            throw new ResourceNotFoundException("Equipement de l'exercice", exerciceId);
        }
        EquipementDto equipement = equipementClient.getEquipement(exercice.getEquipementId());
        if (equipement == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "equipement-service est indisponible");
        }
        return equipement;
    }

    Exercice getExercice(Long id) {
        return exerciceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercice", id));
    }
}
