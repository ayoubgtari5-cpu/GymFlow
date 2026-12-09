package com.gymflow.equipementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipement")
@Getter
@Setter
@NoArgsConstructor
public class Equipement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    /** Categorie, ex : cardio, musculation, poids libres. */
    @Column(nullable = false, length = 50)
    private String categorie;

    @Column(length = 100)
    private String marque;

    @Column(nullable = false)
    private Integer quantite;

    /** Lien vers une photo de l'equipement. */
    @Column(length = 500)
    private String photoUrl;

    /** Gere par les maintenances : jamais modifie directement par le CRUD. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatEquipement etat = EtatEquipement.EN_SERVICE;

    /** Relation 1-N : supprimer un equipement supprime son historique de maintenances. */
    @OneToMany(mappedBy = "equipement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Maintenance> maintenances = new ArrayList<>();
}
