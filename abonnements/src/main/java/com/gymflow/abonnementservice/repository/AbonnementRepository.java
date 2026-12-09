package com.gymflow.abonnementservice.repository;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {

    @EntityGraph(attributePaths = "formule")
    @Query("""
            select a from Abonnement a
            where (:statut is null or a.statut = :statut)
              and (:membreId is null or a.membreId = :membreId)
              and (:formuleId is null or a.formule.id = :formuleId)
            order by a.dateDebut desc, a.id desc
            """)
    List<Abonnement> search(@Param("statut") StatutAbonnement statut,
                            @Param("membreId") String membreId,
                            @Param("formuleId") Long formuleId);

    boolean existsByMembreIdAndStatutIn(String membreId, List<StatutAbonnement> statuts);

    boolean existsByFormuleId(Long formuleId);

    /** Abonnement actif et valide a la date donnee : utilise par Cours avant une inscription. */
    @EntityGraph(attributePaths = "formule")
    @Query("""
            select a from Abonnement a
            where a.membreId = :membreId and a.statut = com.gymflow.abonnementservice.entity.StatutAbonnement.ACTIF
              and a.dateDebut <= :date and a.dateFin >= :date
            """)
    Optional<Abonnement> findActif(@Param("membreId") String membreId, @Param("date") LocalDate date);

    /** Abonnements actifs dont la periode est terminee (dernier jour strictement avant la date). */
    @EntityGraph(attributePaths = "formule")
    List<Abonnement> findByStatutAndDateFinBefore(StatutAbonnement statut, LocalDate date);

    /** Abonnements actifs qui se terminent dans la fenetre de rappel et dont le rappel n'est pas parti. */
    @EntityGraph(attributePaths = "formule")
    List<Abonnement> findByStatutAndRappelEnvoyeFalseAndMembreEmailIsNotNullAndDateFinBetween(
            StatutAbonnement statut, LocalDate debut, LocalDate fin);
}
