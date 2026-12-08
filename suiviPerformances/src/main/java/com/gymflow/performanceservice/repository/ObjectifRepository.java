package com.gymflow.performanceservice.repository;

import com.gymflow.performanceservice.document.Objectif;
import com.gymflow.performanceservice.document.StatutObjectif;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ObjectifRepository extends MongoRepository<Objectif, String> {

    List<Objectif> findByMembreId(Long membreId);

    List<Objectif> findByStatut(StatutObjectif statut);

    List<Objectif> findByMembreIdAndStatut(Long membreId, StatutObjectif statut);

    boolean existsByMembreIdAndStatut(Long membreId, StatutObjectif statut);
}
