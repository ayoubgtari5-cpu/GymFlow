package com.gymflow.performanceservice.service;

import com.gymflow.performanceservice.document.Mesure;
import com.gymflow.performanceservice.document.Objectif;
import com.gymflow.performanceservice.document.StatutObjectif;
import com.gymflow.performanceservice.document.TypeObjectif;
import com.gymflow.performanceservice.dto.ObjectifRequest;
import com.gymflow.performanceservice.dto.ObjectifResponse;
import com.gymflow.performanceservice.exception.BadRequestException;
import com.gymflow.performanceservice.exception.ConflictException;
import com.gymflow.performanceservice.exception.ResourceNotFoundException;
import com.gymflow.performanceservice.messaging.ObjectifEventPublisher;
import com.gymflow.performanceservice.repository.MesureRepository;
import com.gymflow.performanceservice.repository.ObjectifRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Objectifs d'un membre et calcul du pourcentage d'atteinte :
 * atteinte = (valeurInitiale - valeurActuelle) / (valeurInitiale - valeurCible) x 100, borne entre 0 et 100.
 * La meme formule marche pour perdre (cible < initiale) et pour prendre (cible > initiale).
 */
@Service
public class ObjectifService {

    private final ObjectifRepository objectifRepository;
    private final MesureRepository mesureRepository;
    private final ObjectifEventPublisher evenements;

    public ObjectifService(ObjectifRepository objectifRepository, MesureRepository mesureRepository,
                           ObjectifEventPublisher evenements) {
        this.objectifRepository = objectifRepository;
        this.mesureRepository = mesureRepository;
        this.evenements = evenements;
    }

    // ------------------------------------------------------------------ CRUD

    /** Filtres optionnels par membre et par statut. */
    public List<ObjectifResponse> search(Long membreId, StatutObjectif statut) {
        List<Objectif> objectifs;
        if (membreId != null && statut != null) {
            objectifs = objectifRepository.findByMembreIdAndStatut(membreId, statut);
        } else if (membreId != null) {
            objectifs = objectifRepository.findByMembreId(membreId);
        } else if (statut != null) {
            objectifs = objectifRepository.findByStatut(statut);
        } else {
            objectifs = objectifRepository.findAll();
        }
        return objectifs.stream()
                .sorted(Comparator.comparing(Objectif::getDateLimite))
                .map(this::toResponse)
                .toList();
    }

    public ObjectifResponse findById(String id) {
        return toResponse(getObjectif(id));
    }

    public ObjectifResponse create(ObjectifRequest request) {
        Objectif objectif = new Objectif();
        apply(objectif, request);
        objectif.setDateCreation(LocalDate.now());
        objectif.setStatut(StatutObjectif.EN_COURS);
        return toResponse(objectifRepository.save(objectif));
    }

    public ObjectifResponse update(String id, ObjectifRequest request) {
        Objectif objectif = getObjectif(id);
        apply(objectif, request);
        boolean atteint = objectif.getStatut() == StatutObjectif.EN_COURS && marquerSiAtteint(objectif);
        Objectif enregistre = objectifRepository.save(objectif);
        if (atteint) {
            evenements.objectifAtteint(enregistre);   // RabbitMQ -> Nutrition
        }
        return toResponse(enregistre);
    }

    public void delete(String id) {
        objectifRepository.delete(getObjectif(id));
    }

    // ------------------------------------------------------------ statut

    /** Un objectif EN_COURS peut etre abandonne ou valide a la main ; un objectif clos ne change plus (409). */
    public ObjectifResponse changerStatut(String id, StatutObjectif nouveau) {
        Objectif objectif = getObjectif(id);
        if (objectif.getStatut() != StatutObjectif.EN_COURS) {
            throw new ConflictException("Objectif " + id + " is already " + objectif.getStatut());
        }
        if (nouveau == StatutObjectif.EN_COURS) {
            throw new ConflictException("Objectif " + id + " is already EN_COURS");
        }
        objectif.setStatut(nouveau);
        Objectif enregistre = objectifRepository.save(objectif);
        if (nouveau == StatutObjectif.ATTEINT) {
            evenements.objectifAtteint(enregistre);   // RabbitMQ -> Nutrition
        }
        return toResponse(enregistre);
    }

    /** Appele apres chaque mesure : les objectifs EN_COURS dont la cible est atteinte passent ATTEINT. */
    public void verifierObjectifs(Long membreId) {
        for (Objectif objectif : objectifRepository.findByMembreIdAndStatut(membreId, StatutObjectif.EN_COURS)) {
            if (marquerSiAtteint(objectif)) {
                evenements.objectifAtteint(objectifRepository.save(objectif));   // RabbitMQ -> Nutrition
            }
        }
    }

    // ------------------------------------------------------------ calculs

    /** Valeur la plus recente du type suivi (poids, tour de taille ou IMC), null si aucune mesure. */
    public Double valeurActuelle(Long membreId, TypeObjectif type) {
        for (Mesure m : mesureRepository.findByMembreIdOrderByDateDescIdDesc(membreId)) {
            Double v = valeur(m, type);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    static Double valeur(Mesure m, TypeObjectif type) {
        return switch (type) {
            case POIDS -> m.getPoids();
            case TOUR_DE_TAILLE -> m.getTourDeTaille();
            case IMC -> m.getImc();
        };
    }

    double pourcentageAtteinte(Objectif o, Double actuelle) {
        if (o.getStatut() == StatutObjectif.ATTEINT) {
            return 100.0;
        }
        if (actuelle == null || o.getValeurInitiale() == null) {
            return 0.0;
        }
        double ecart = o.getValeurInitiale() - o.getValeurCible();
        if (ecart == 0) {
            return 100.0;
        }
        double pct = (o.getValeurInitiale() - actuelle) / ecart * 100.0;
        pct = Math.max(0.0, Math.min(100.0, pct));
        return Math.round(pct * 10) / 10.0;
    }

    private boolean estAtteint(Objectif o, double actuelle) {
        return o.getValeurInitiale() >= o.getValeurCible()
                ? actuelle <= o.getValeurCible()     // objectif de baisse
                : actuelle >= o.getValeurCible();    // objectif de hausse
    }

    private boolean marquerSiAtteint(Objectif objectif) {
        Double actuelle = valeurActuelle(objectif.getMembreId(), objectif.getType());
        if (actuelle != null && objectif.getValeurInitiale() != null && estAtteint(objectif, actuelle)) {
            objectif.setStatut(StatutObjectif.ATTEINT);
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- utils

    private void apply(Objectif objectif, ObjectifRequest r) {
        // a la modification, on garde la valeur initiale si le type et le membre ne changent pas
        boolean garderInitiale = objectif.getId() != null
                && objectif.getValeurInitiale() != null
                && objectif.getType() == r.type()
                && r.membreId().equals(objectif.getMembreId());

        Double initiale;
        if (r.valeurInitiale() != null) {
            initiale = r.valeurInitiale();
        } else if (garderInitiale) {
            initiale = objectif.getValeurInitiale();
        } else {
            initiale = valeurActuelle(r.membreId(), r.type());
        }
        if (initiale == null) {
            throw new BadRequestException("No " + r.type() + " measure for member " + r.membreId()
                    + ": add a measure first or provide valeurInitiale");
        }
        if (initiale.equals(r.valeurCible())) {
            throw new BadRequestException("valeurCible must differ from the initial value (" + initiale + ")");
        }

        objectif.setMembreId(r.membreId());
        objectif.setTitre(r.titre().trim());
        objectif.setType(r.type());
        objectif.setValeurCible(r.valeurCible());
        objectif.setDateLimite(r.dateLimite());
        objectif.setValeurInitiale(initiale);
    }

    private ObjectifResponse toResponse(Objectif o) {
        Double actuelle = valeurActuelle(o.getMembreId(), o.getType());
        return new ObjectifResponse(o.getId(), o.getMembreId(), o.getTitre(), o.getType(), o.getValeurInitiale(),
                o.getValeurCible(), actuelle, pourcentageAtteinte(o, actuelle), o.getDateLimite(),
                o.getDateCreation(), o.getStatut());
    }

    private Objectif getObjectif(String id) {
        return objectifRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objectif", id));
    }
}
