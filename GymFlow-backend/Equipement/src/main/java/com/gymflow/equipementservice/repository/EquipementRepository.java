package com.gymflow.equipementservice.repository;

import com.gymflow.equipementservice.entity.EtatEquipement;
import com.gymflow.equipementservice.entity.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {

    /** Filtres optionnels par etat et par categorie : un parametre null est ignore. */
    @Query("""
            select e from Equipement e
            where (:etat is null or e.etat = :etat)
              and (:categorie is null or lower(e.categorie) = lower(:categorie))
            order by e.nom
            """)
    List<Equipement> search(@Param("etat") EtatEquipement etat, @Param("categorie") String categorie);
}
