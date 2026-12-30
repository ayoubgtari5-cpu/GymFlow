package com.gymflow.programmeservice.repository;

import com.gymflow.programmeservice.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeanceRepository extends JpaRepository<Seance, Long> {

    List<Seance> findByProgrammeIdOrderBySemaineAscDateRealisationAsc(Long programmeId);

    long countByProgrammeId(Long programmeId);

    long countByProgrammeIdAndSemaine(Long programmeId, Integer semaine);

    boolean existsByProgrammeIdAndSemaineAndExerciceId(Long programmeId, Integer semaine, Long exerciceId);

    boolean existsByExerciceId(Long exerciceId);

    void deleteByProgrammeId(Long programmeId);

    void deleteByProgrammeIdAndExerciceId(Long programmeId, Long exerciceId);

    void deleteByProgrammeIdAndSemaineGreaterThan(Long programmeId, Integer semaine);
}
