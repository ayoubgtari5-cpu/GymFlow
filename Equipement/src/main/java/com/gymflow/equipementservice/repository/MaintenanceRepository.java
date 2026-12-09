package com.gymflow.equipementservice.repository;

import com.gymflow.equipementservice.entity.Maintenance;
import com.gymflow.equipementservice.entity.StatutMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    /** Historique des pannes d'un equipement, la plus recente d'abord. */
    List<Maintenance> findByEquipementIdOrderByDateSignalementDescIdDesc(Long equipementId);

    /** Vrai si l'equipement a encore une maintenance non terminee. */
    boolean existsByEquipementIdAndStatutNot(Long equipementId, StatutMaintenance statut);

    @Query("""
            select m from Maintenance m
            where (:statut is null or m.statut = :statut)
              and (:equipementId is null or m.equipement.id = :equipementId)
            order by m.dateSignalement desc, m.id desc
            """)
    List<Maintenance> search(@Param("statut") StatutMaintenance statut, @Param("equipementId") Long equipementId);
}
