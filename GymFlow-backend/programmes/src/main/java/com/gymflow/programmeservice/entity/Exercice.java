package com.gymflow.programmeservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercice")
@Getter
@Setter
@NoArgsConstructor
public class Exercice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    /** Muscle cible, ex : pectoraux, dos, jambes. */
    @Column(nullable = false, length = 50)
    private String muscleCible;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Niveau niveau;

    @Column(nullable = false)
    private Integer series;

    @Column(nullable = false)
    private Integer repetitions;

    /** Temps de repos entre deux series, en secondes. */
    @Column(nullable = false)
    private Integer tempsReposSecondes;

    /** Lien vers une image ou une video de l'exercice. */
    @Column(length = 500)
    private String mediaUrl;

    /** Identifiant de l'equipement dans le microservice Equipements (pas de cle etrangere). */
    private Long equipementId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatEquipement etatEquipement = EtatEquipement.DISPONIBLE;
}
