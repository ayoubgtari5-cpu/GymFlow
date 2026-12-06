package com.gymflow.programmeservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "programme")
@Getter
@Setter
@NoArgsConstructor
public class Programme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titre;

    /** Objectif du programme, ex : prise de masse, perte de poids. */
    @Column(nullable = false, length = 100)
    private String objectif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Niveau niveau;

    @Column(nullable = false)
    private Integer dureeSemaines;

    /** Coach auteur du programme (identite Keycloak, pas de cle etrangere). */
    @Column(nullable = false)
    private Long coachId;

    /** Membre a qui le programme est affecte (null tant qu'il n'est pas affecte). */
    private Long membreId;

    /** Relation N-N : un programme contient plusieurs exercices, un exercice peut etre dans plusieurs programmes. */
    @ManyToMany
    @JoinTable(name = "programme_exercice",
            joinColumns = @JoinColumn(name = "programme_id"),
            inverseJoinColumns = @JoinColumn(name = "exercice_id"))
    private Set<Exercice> exercices = new LinkedHashSet<>();
}
