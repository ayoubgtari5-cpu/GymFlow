package com.gymflow.coursservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "inscription", uniqueConstraints = @UniqueConstraint(columnNames = {"cours_id", "membre_id"}))
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;

    @Column(name = "membre_id", nullable = false, length = 100)
    private String membreId;

    @Column(nullable = false)
    private Instant dateInscription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutInscription statut;

    @Column(nullable = false)
    private boolean presence;

    protected Inscription() {
    }

    public Inscription(Cours cours, String membreId, StatutInscription statut) {
        this.cours = cours;
        this.membreId = membreId;
        this.statut = statut;
        this.dateInscription = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Cours getCours() {
        return cours;
    }

    public String getMembreId() {
        return membreId;
    }

    public Instant getDateInscription() {
        return dateInscription;
    }

    public StatutInscription getStatut() {
        return statut;
    }

    public boolean isPresence() {
        return presence;
    }

    public void confirmer() {
        statut = StatutInscription.CONFIRMEE;
    }

    public void setPresence(boolean presence) {
        this.presence = presence;
    }
}
