package com.gymflow.equipementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "maintenance")
@Getter
@Setter
@NoArgsConstructor
public class Maintenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipement_id", nullable = false)
    private Equipement equipement;

    @Column(nullable = false, length = 500)
    private String descriptionPanne;

    @Column(nullable = false)
    private LocalDate dateSignalement;

    /** Null tant que la panne n'est pas reparee. */
    private LocalDate dateReparation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutMaintenance statut = StatutMaintenance.OUVERTE;

    /** Membre ou coach qui a signale la panne (lu dans le JWT plus tard, pas de cle etrangere). */
    private Long signaleParId;
}
