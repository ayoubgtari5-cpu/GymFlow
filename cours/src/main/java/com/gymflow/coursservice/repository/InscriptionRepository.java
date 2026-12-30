package com.gymflow.coursservice.repository;

import com.gymflow.coursservice.entity.Inscription;
import com.gymflow.coursservice.entity.StatutInscription;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    List<Inscription> findByCoursIdOrderByDateInscriptionAscIdAsc(Long coursId);

    List<Inscription> findByCoursIdAndStatutOrderByDateInscriptionAscIdAsc(
            Long coursId, StatutInscription statut, Pageable page);

    long countByCoursIdAndStatut(Long coursId, StatutInscription statut);

    boolean existsByCoursIdAndMembreId(Long coursId, String membreId);

    boolean existsByCoursId(Long coursId);

    @Query("""
            select inscription.cours.id from Inscription inscription
            where inscription.membreId = :membreId and inscription.dateInscription <= :survenuLe
                and inscription.cours.dateHeureDebut > :maintenant
            order by inscription.cours.id
            """)
    List<Long> trouverCoursAAnnuler(String membreId, Instant survenuLe, LocalDateTime maintenant);

    Optional<Inscription> findByCoursIdAndMembreIdAndDateInscriptionLessThanEqual(
            Long coursId, String membreId, Instant survenuLe);

    @Query("select inscription.cours.id from Inscription inscription where inscription.id = :id")
    Optional<Long> trouverCoursId(Long id);
}
