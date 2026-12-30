package com.jobboard.nutrition.repository;

import com.jobboard.nutrition.entity.Repas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepasRepository extends JpaRepository<Repas, Long> {
    List<Repas> findByPlanId(Long planId);
}
