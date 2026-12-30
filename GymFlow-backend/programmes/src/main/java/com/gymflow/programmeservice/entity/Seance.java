package com.gymflow.programmeservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Une seance cochee : l'exercice X a ete realise pendant la semaine N du programme.
 * L'avancement d'un programme = seances cochees / (duree en semaines x nombre d'exercices).
 */
@Entity
@Table(name = "seance",
        uniqueConstraints = @UniqueConstraint(name = "uk_seance_programme_semaine_exercice",
                columnNames = {"programme_id", "semaine", "exercice_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "programme_id", nullable = false)
    private Programme programme;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "exercice_id", nullable = false)
    private Exercice exercice;

    /** Numero de la semaine dans le programme (1 .. dureeSemaines). */
    @Column(nullable = false)
    private Integer semaine;

    @Column(nullable = false)
    private LocalDate dateRealisation;

    @Column(length = 500)
    private String commentaire;
}
