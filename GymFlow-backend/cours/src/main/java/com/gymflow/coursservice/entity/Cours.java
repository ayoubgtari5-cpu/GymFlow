package com.gymflow.coursservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "cours")
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 80)
    private String discipline;

    @Column(nullable = false, length = 100)
    private String coachId;

    @Column(nullable = false, length = 80)
    private String salle;

    @Column(nullable = false)
    private LocalDateTime dateHeureDebut;

    @Column(nullable = false)
    private int dureeMinutes;

    @Column(nullable = false)
    private int capaciteMax;

    protected Cours() {
    }

    public Cours(String titre, String discipline, String coachId, String salle,
                 LocalDateTime dateHeureDebut, int dureeMinutes, int capaciteMax) {
        modifier(titre, discipline, coachId, salle, dateHeureDebut, dureeMinutes, capaciteMax);
    }

    public void modifier(String titre, String discipline, String coachId, String salle,
                         LocalDateTime dateHeureDebut, int dureeMinutes, int capaciteMax) {
        this.titre = titre;
        this.discipline = discipline;
        this.coachId = coachId;
        this.salle = salle;
        this.dateHeureDebut = dateHeureDebut;
        this.dureeMinutes = dureeMinutes;
        this.capaciteMax = capaciteMax;
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDiscipline() {
        return discipline;
    }

    public String getCoachId() {
        return coachId;
    }

    public String getSalle() {
        return salle;
    }

    public LocalDateTime getDateHeureDebut() {
        return dateHeureDebut;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }
}
