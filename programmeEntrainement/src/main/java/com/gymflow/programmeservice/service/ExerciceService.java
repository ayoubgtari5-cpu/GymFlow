package com.gymflow.programmeservice.service;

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

    public ExerciceService(ExerciceRepository exerciceRepository,
                           ProgrammeRepository programmeRepository,
                           SeanceRepository seanceRepository) {
        this.exerciceRepository = exerciceRepository;
        this.programmeRepository = programmeRepository;
        this.seanceRepository = seanceRepository;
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
        return ProgrammeMapper.toResponse(exerciceRepository.save(ProgrammeMapper.toEntity(request)));
    }

    public ExerciceResponse update(Long id, ExerciceRequest request) {
        Exercice exercice = getExercice(id);
        ProgrammeMapper.updateEntity(exercice, request);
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

    Exercice getExercice(Long id) {
        return exerciceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercice", id));
    }
}
