package com.gymflow.programmeservice.repository;

import com.gymflow.programmeservice.entity.Exercice;
import com.gymflow.programmeservice.entity.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExerciceRepository extends JpaRepository<Exercice, Long> {

    /** Filtres optionnels par muscle cible et par niveau. */
    @Query("""
            select e from Exercice e
            where (:muscle is null or lower(e.muscleCible) = lower(:muscle))
              and (:niveau is null or e.niveau = :niveau)
            order by e.nom
            """)
    List<Exercice> search(@Param("muscle") String muscle, @Param("niveau") Niveau niveau);

    /** Utilise par EquipementListener (RabbitMQ : equipement.hors-service / equipement.repare). */
    List<Exercice> findByEquipementId(Long equipementId);
}
