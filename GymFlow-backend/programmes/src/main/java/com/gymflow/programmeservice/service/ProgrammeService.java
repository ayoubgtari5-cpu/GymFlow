package com.gymflow.programmeservice.service;

import com.gymflow.programmeservice.dto.*;
import com.gymflow.programmeservice.entity.Exercice;
import com.gymflow.programmeservice.entity.Programme;
import com.gymflow.programmeservice.entity.Seance;
import com.gymflow.programmeservice.exception.BadRequestException;
import com.gymflow.programmeservice.exception.ConflictException;
import com.gymflow.programmeservice.exception.ForbiddenException;
import com.gymflow.programmeservice.exception.ResourceNotFoundException;
import com.gymflow.programmeservice.mapper.ProgrammeMapper;
import com.gymflow.programmeservice.repository.ProgrammeRepository;
import com.gymflow.programmeservice.repository.SeanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ProgrammeService {

    private final ProgrammeRepository programmeRepository;
    private final SeanceRepository seanceRepository;
    private final ExerciceService exerciceService;

    public ProgrammeService(ProgrammeRepository programmeRepository,
                            SeanceRepository seanceRepository,
                            ExerciceService exerciceService) {
        this.programmeRepository = programmeRepository;
        this.seanceRepository = seanceRepository;
        this.exerciceService = exerciceService;
    }

    // ------------------------------------------------------------------ CRUD

    /** Liste les programmes, filtres optionnels par membre et par coach. */
    @Transactional(readOnly = true)
    public List<ProgrammeResponse> search(Long membreId, Long coachId) {
        return programmeRepository.search(membreId, coachId).stream().map(ProgrammeMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProgrammeResponse findById(Long id) {
        return ProgrammeMapper.toResponse(getProgramme(id));
    }

    public ProgrammeResponse create(ProgrammeRequest request) {
        Programme programme = new Programme();
        ProgrammeMapper.updateEntity(programme, request);
        programme.setExercices(loadExercices(request.exerciceIds()));
        return ProgrammeMapper.toResponse(programmeRepository.save(programme));
    }

    public ProgrammeResponse update(Long id, ProgrammeRequest request) {
        Programme programme = getProgramme(id);
        ProgrammeMapper.updateEntity(programme, request);

        if (request.exerciceIds() != null) {
            Set<Exercice> nouveaux = loadExercices(request.exerciceIds());
            // les seances des exercices retires du programme n'ont plus de sens
            for (Exercice ancien : programme.getExercices()) {
                if (!nouveaux.contains(ancien)) {
                    seanceRepository.deleteByProgrammeIdAndExerciceId(id, ancien.getId());
                }
            }
            programme.getExercices().clear();
            programme.getExercices().addAll(nouveaux);
        }
        // si la duree diminue, les seances des semaines supprimees disparaissent
        seanceRepository.deleteByProgrammeIdAndSemaineGreaterThan(id, programme.getDureeSemaines());
        return ProgrammeMapper.toResponse(programmeRepository.saveAndFlush(programme));
    }

    public void delete(Long id) {
        Programme programme = getProgramme(id);
        seanceRepository.deleteByProgrammeId(id);
        programmeRepository.delete(programme);
    }

    // --------------------------------------------------- affectation membre

    /** Seul le coach auteur du programme peut l'affecter a un membre (sinon 403). */
    public ProgrammeResponse affecterMembre(Long id, AffectationRequest request) {
        Programme programme = getProgramme(id);
        if (!programme.getCoachId().equals(request.coachId())) {
            throw new ForbiddenException("Only the coach " + programme.getCoachId()
                    + " who created programme " + id + " can assign it");
        }
        if (programme.getMembreId() != null && !programme.getMembreId().equals(request.membreId())) {
            // nouveau membre : l'avancement de l'ancien membre est remis a zero
            seanceRepository.deleteByProgrammeId(id);
        }
        programme.setMembreId(request.membreId());
        return ProgrammeMapper.toResponse(programmeRepository.saveAndFlush(programme));
    }

    // --------------------------------------------- exercices du programme

    public ProgrammeResponse ajouterExercice(Long id, Long exerciceId) {
        Programme programme = getProgramme(id);
        Exercice exercice = exerciceService.getExercice(exerciceId);
        if (!programme.getExercices().add(exercice)) {
            throw new ConflictException("Exercice " + exerciceId + " is already in programme " + id);
        }
        return ProgrammeMapper.toResponse(programmeRepository.saveAndFlush(programme));
    }

    public ProgrammeResponse retirerExercice(Long id, Long exerciceId) {
        Programme programme = getProgramme(id);
        Exercice exercice = exerciceService.getExercice(exerciceId);
        if (!programme.getExercices().remove(exercice)) {
            throw new ResourceNotFoundException("Exercice in programme " + id, exerciceId);
        }
        seanceRepository.deleteByProgrammeIdAndExerciceId(id, exerciceId);
        return ProgrammeMapper.toResponse(programmeRepository.saveAndFlush(programme));
    }

    // ------------------------------------------------ seances et avancement

    /** Coche une seance : l'exercice a ete realise pendant la semaine donnee. */
    public SeanceResponse cocherSeance(Long id, SeanceRequest request) {
        Programme programme = getProgramme(id);
        if (programme.getMembreId() == null) {
            throw new ConflictException("Programme " + id + " is not assigned to a member yet");
        }
        if (request.semaine() > programme.getDureeSemaines()) {
            throw new BadRequestException("Week " + request.semaine() + " is outside the programme ("
                    + programme.getDureeSemaines() + " weeks)");
        }
        Exercice exercice = exerciceService.getExercice(request.exerciceId());
        if (!programme.getExercices().contains(exercice)) {
            throw new BadRequestException("Exercice " + exercice.getId() + " is not part of programme " + id);
        }
        if (seanceRepository.existsByProgrammeIdAndSemaineAndExerciceId(id, request.semaine(), exercice.getId())) {
            throw new ConflictException("This session is already checked for week " + request.semaine());
        }
        Seance seance = new Seance();
        seance.setProgramme(programme);
        seance.setExercice(exercice);
        seance.setSemaine(request.semaine());
        seance.setDateRealisation(request.dateRealisation() != null ? request.dateRealisation() : LocalDate.now());
        seance.setCommentaire(request.commentaire());
        return ProgrammeMapper.toResponse(seanceRepository.save(seance));
    }

    @Transactional(readOnly = true)
    public List<SeanceResponse> getSeances(Long id) {
        getProgramme(id);
        return seanceRepository.findByProgrammeIdOrderBySemaineAscDateRealisationAsc(id).stream()
                .map(ProgrammeMapper::toResponse).toList();
    }

    /** Decoche une seance. */
    public void decocherSeance(Long id, Long seanceId) {
        getProgramme(id);
        Seance seance = seanceRepository.findById(seanceId)
                .filter(s -> s.getProgramme().getId().equals(id))
                .orElseThrow(() -> new ResourceNotFoundException("Seance", seanceId));
        seanceRepository.delete(seance);
    }

    /** Avancement = seances cochees / (duree en semaines x nombre d'exercices). */
    @Transactional(readOnly = true)
    public AvancementResponse getAvancement(Long id) {
        Programme programme = getProgramme(id);
        int nbExercices = programme.getExercices().size();
        long prevues = (long) programme.getDureeSemaines() * nbExercices;
        long realisees = seanceRepository.countByProgrammeId(id);

        List<AvancementResponse.SemaineAvancement> semaines = new ArrayList<>();
        for (int s = 1; s <= programme.getDureeSemaines(); s++) {
            semaines.add(new AvancementResponse.SemaineAvancement(
                    s, seanceRepository.countByProgrammeIdAndSemaine(id, s), nbExercices));
        }
        double pourcentage = prevues == 0 ? 0.0 : Math.round(realisees * 1000.0 / prevues) / 10.0;
        return new AvancementResponse(id, prevues, realisees, pourcentage, semaines);
    }

    // ---------------------------------------------------------------- utils

    Programme getProgramme(Long id) {
        return programmeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Programme", id));
    }

    private Set<Exercice> loadExercices(List<Long> ids) {
        Set<Exercice> exercices = new LinkedHashSet<>();
        if (ids != null) {
            for (Long exerciceId : ids) {
                exercices.add(exerciceService.getExercice(exerciceId)); // 404 si un id n'existe pas
            }
        }
        return exercices;
    }
}
