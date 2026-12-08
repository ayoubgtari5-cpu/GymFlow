package com.gymflow.performanceservice.document;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

/** Une mesure corporelle horodatee d'un membre (collection "mesures"). */
@Document(collection = "mesures")
@Getter
@Setter
@NoArgsConstructor
public class Mesure {

    @Id
    private String id;

    /** Membre mesure (identite Keycloak, pas de cle etrangere). */
    @Indexed
    private Long membreId;

    private LocalDate date;

    /** Poids en kg. */
    private Double poids;

    /** Taille en cm. */
    private Double taille;

    /** Tour de taille en cm (optionnel). */
    private Double tourDeTaille;

    /** Indice de masse corporelle, calcule par le service : poids / (taille en m)^2. */
    private Double imc;

    private String commentaireCoach;
}
