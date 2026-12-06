package com.gymflow.programmeservice.repository;

import com.gymflow.programmeservice.entity.Programme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProgrammeRepository extends JpaRepository<Programme, Long> {

    /** Filtres optionnels : un parametre null est ignore. */
    @Query("""
            select p from Programme p
            where (:membreId is null or p.membreId = :membreId)
              and (:coachId is null or p.coachId = :coachId)
            order by p.id desc
            """)
    List<Programme> search(@Param("membreId") Long membreId, @Param("coachId") Long coachId);

    boolean existsByExercicesId(Long exerciceId);
}
