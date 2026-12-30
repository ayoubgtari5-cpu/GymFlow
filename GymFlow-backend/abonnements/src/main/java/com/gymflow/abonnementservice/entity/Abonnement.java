package com.gymflow.abonnementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "abonnement", uniqueConstraints =
        @UniqueConstraint(name = "uk_abonnement_membre_en_cours", columnNames = "membre_en_cours"))
@Getter
@Setter
@NoArgsConstructor
public class Abonnement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant Keycloak du membre (sujet du JWT) : pas de cle etrangere vers un autre service. */
    @Column(nullable = false, length = 100)
    private String membreId;

    /** Adresse utilisee pour le rappel avant expiration (optionnelle). */
    @Column(length = 150)
    private String membreEmail;

    /** Relation N-1 : plusieurs abonnements pour une formule. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "formule_id", nullable = false)
    private Formule formule;

    @Column(nullable = false)
    private LocalDate dateDebut;

    /** Dernier jour inclus de l'abonnement, calcule a partir de la duree de la formule. */
    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutAbonnement statut = StatutAbonnement.ACTIF;

    @Column(nullable = false)
    private boolean renouvellementAutomatique;

    /** Date de debut de la suspension en cours (null si l'abonnement n'est pas suspendu). */
    private LocalDate dateSuspension;

    /** Evite d'envoyer deux fois le rappel pour la meme periode. */
    @Column(nullable = false)
    private boolean rappelEnvoye;

    /**
     * Vaut membreId tant que l'abonnement est en cours (ACTIF ou SUSPENDU), null sinon.
     * La contrainte d'unicite sur cette colonne garantit en base un seul abonnement en cours
     * par membre, meme si deux souscriptions arrivent en meme temps.
     */
    @Column(name = "membre_en_cours", length = 100)
    private String membreEnCours;

    @PrePersist
    @PreUpdate
    void synchroniserMembreEnCours() {
        membreEnCours = statut.estEnCours() ? membreId : null;
    }
}
