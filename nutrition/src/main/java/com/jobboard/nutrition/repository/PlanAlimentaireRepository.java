package com.jobboard.nutrition.repository;

import com.jobboard.nutrition.entity.PlanAlimentaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanAlimentaireRepository extends JpaRepository<PlanAlimentaire, Long> {
    List<PlanAlimentaire> findByObjectifIgnoreCase(String objectif);

    List<PlanAlimentaire> findByMembreId(String membreId);

    List<PlanAlimentaire> findByCoachId(String coachId);
}
