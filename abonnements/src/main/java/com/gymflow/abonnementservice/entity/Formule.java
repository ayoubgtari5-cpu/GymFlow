package com.gymflow.abonnementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "formule")
@Getter
@Setter
@NoArgsConstructor
public class Formule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    /** Duree d'une periode d'abonnement, en mois. */
    @Column(nullable = false)
    private Integer dureeMois;

    /** La formule donne-t-elle acces aux cours collectifs ? */
    @Column(nullable = false)
    private boolean accesCoursCollectifs;

    /** Une formule inactive n'accepte plus de nouvelles souscriptions. */
    @Column(nullable = false)
    private boolean active = true;
}
