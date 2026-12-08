package com.gymflow.performanceservice.document;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

/** Objectif physique d'un membre (collection "objectifs"). */
@Document(collection = "objectifs")
@Getter
@Setter
@NoArgsConstructor
public class Objectif {

    @Id
    private String id;

    @Indexed
    private Long membreId;

    private String titre;

    private TypeObjectif type;

    /** Valeur de depart : relevee sur la derniere mesure a la creation (ou fournie). */
    private Double valeurInitiale;

    private Double valeurCible;

    private LocalDate dateLimite;

    private StatutObjectif statut = StatutObjectif.EN_COURS;

    private LocalDate dateCreation;
}
