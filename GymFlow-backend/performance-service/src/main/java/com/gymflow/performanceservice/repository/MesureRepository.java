package com.gymflow.performanceservice.repository;

import com.gymflow.performanceservice.document.Mesure;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MesureRepository extends MongoRepository<Mesure, String> {

    /** Courbe d'evolution : mesures du membre de la plus ancienne a la plus recente. */
    List<Mesure> findByMembreIdOrderByDateAscIdAsc(Long membreId);

    /** Mesures du membre de la plus recente a la plus ancienne. */
    List<Mesure> findByMembreIdOrderByDateDescIdDesc(Long membreId);

    Optional<Mesure> findFirstByMembreIdOrderByDateAscIdAsc(Long membreId);

    Optional<Mesure> findFirstByMembreIdOrderByDateDescIdDesc(Long membreId);

    long countByMembreId(Long membreId);
}
