package com.gymflow.abonnementservice.repository;

import com.gymflow.abonnementservice.entity.Formule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormuleRepository extends JpaRepository<Formule, Long> {

    List<Formule> findByActiveOrderByPrixAsc(boolean active);

    List<Formule> findAllByOrderByPrixAsc();

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);
}
