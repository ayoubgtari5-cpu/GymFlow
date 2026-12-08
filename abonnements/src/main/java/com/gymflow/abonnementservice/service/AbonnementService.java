package com.gymflow.abonnementservice.service;

import com.gymflow.abonnementservice.dto.AbonnementRequest;
import com.gymflow.abonnementservice.dto.AbonnementResponse;
import com.gymflow.abonnementservice.dto.AbonnementUpdateRequest;
import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.Formule;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.exception.BadRequestException;
import com.gymflow.abonnementservice.exception.ConflictException;
import com.gymflow.abonnementservice.exception.ResourceNotFoundException;
import com.gymflow.abonnementservice.mapper.AbonnementMapper;
import com.gymflow.abonnementservice.messaging.AbonnementTermine;
import com.gymflow.abonnementservice.messaging.TypeEvenement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class AbonnementService {

    private static final List<StatutAbonnement> EN_COURS = List.of(StatutAbonnement.ACTIF, StatutAbonnement.SUSPENDU);

    private final AbonnementRepository abonnementRepository;
    private final FormuleService formuleService;
    private final ApplicationEventPublisher evenements;
    private final Clock clock;

    public AbonnementService(AbonnementRepository abonnementRepository, FormuleService formuleService,
                             ApplicationEventPublisher evenements, Clock clock) {
        this.abonnementRepository = abonnementRepository;
        this.formuleService = formuleService;
        this.evenements = evenements;
        this.clock = clock;
    }

    /** Dernier jour inclus : un abonnement d'un mois commence le 8/12 se termine le 7/01. */
    public static LocalDate calculerDateFin(LocalDate debut, int dureeMois) {
        return debut.plusMonths(dureeMois).minusDays(1);
    }

    @Transactional(readOnly = true)
    public List<AbonnementResponse> search(StatutAbonnement statut, String membreId, Long formuleId) {
        LocalDate aujourdhui = aujourdhui();
        return abonnementRepository.search(statut, membreId, formuleId).stream()
                .map(a -> AbonnementMapper.toResponse(a, aujourdhui)).toList();
    }

    @Transactional(readOnly = true)
    public AbonnementResponse findById(Long id) {
        return AbonnementMapper.toResponse(getAbonnement(id), aujourdhui());
    }

    /** Appele par Cours (OpenFeign) : 200 si le membre a un abonnement actif aujourd'hui, 404 sinon. */
    @Transactional(readOnly = true)
    public AbonnementResponse findActif(String membreId) {
        LocalDate aujourdhui = aujourdhui();
        return abonnementRepository.findActif(membreId, aujourdhui)
                .map(a -> AbonnementMapper.toResponse(a, aujourdhui))
                .orElseThrow(() -> new ResourceNotFoundException("Aucun abonnement actif pour le membre " + membreId));
    }

    public AbonnementResponse souscrire(AbonnementRequest request) {
        Formule formule = formuleService.getFormule(request.formuleId());   // 404
        verifierSouscriptible(formule);                                     // 400
        String membreId = request.membreId().trim();
        if (abonnementRepository.existsByMembreIdAndStatutIn(membreId, EN_COURS)) {
            throw new ConflictException("Le membre " + membreId + " a deja un abonnement en cours");
        }
        Abonnement abonnement = new Abonnement();
        abonnement.setMembreId(membreId);
        abonnement.setMembreEmail(request.membreEmail());
        abonnement.setFormule(formule);
        abonnement.setDateDebut(request.dateDebut() != null ? request.dateDebut() : aujourdhui());
        abonnement.setDateFin(calculerDateFin(abonnement.getDateDebut(), formule.getDureeMois()));
        abonnement.setRenouvellementAutomatique(Boolean.TRUE.equals(request.renouvellementAutomatique()));
        abonnement.setStatut(StatutAbonnement.ACTIF);
        // saveAndFlush : une souscription concurrente est rejetee ici par la contrainte unique (409)
        return AbonnementMapper.toResponse(abonnementRepository.saveAndFlush(abonnement), aujourdhui());
    }

    /** Change la formule, la date de debut ou le renouvellement ; la date de fin est recalculee. */
    public AbonnementResponse modifier(Long id, AbonnementUpdateRequest request) {
        Abonnement abonnement = getAbonnement(id);
        if (!abonnement.getStatut().estEnCours()) {
            throw new ConflictException("Un abonnement " + abonnement.getStatut() + " ne peut plus etre modifie");
        }
        Formule formule = formuleService.getFormule(request.formuleId());
        if (!formule.getId().equals(abonnement.getFormule().getId())) {
            verifierSouscriptible(formule);
        }
        abonnement.setFormule(formule);
        abonnement.setDateDebut(request.dateDebut());
        abonnement.setDateFin(calculerDateFin(request.dateDebut(), formule.getDureeMois()));
        abonnement.setRenouvellementAutomatique(request.renouvellementAutomatique());
        abonnement.setMembreEmail(request.membreEmail());
        abonnement.setRappelEnvoye(false);
        return AbonnementMapper.toResponse(abonnementRepository.saveAndFlush(abonnement), aujourdhui());
    }

    /**
     * Transitions autorisees : ACTIF -> SUSPENDU, SUSPENDU -> ACTIF (reprise), ACTIF ou SUSPENDU -> RESILIE.
     * A la reprise, la date de fin est repoussee du nombre de jours de suspension.
     * L'expiration est reservee a la tache planifiee.
     */
    public AbonnementResponse changerStatut(Long id, StatutAbonnement nouveau) {
        Abonnement abonnement = getAbonnement(id);
        StatutAbonnement actuel = abonnement.getStatut();
        LocalDate aujourdhui = aujourdhui();
        if (!actuel.estEnCours()) {
            throw new ConflictException("L'abonnement " + id + " est " + actuel + " : son statut ne peut plus changer");
        }
        if (nouveau == actuel) {
            throw new ConflictException("L'abonnement " + id + " est deja " + actuel);
        }
        switch (nouveau) {
            case SUSPENDU -> abonnement.setDateSuspension(aujourdhui);
            case ACTIF -> {
                long joursSuspendus = ChronoUnit.DAYS.between(abonnement.getDateSuspension(), aujourdhui);
                abonnement.setDateFin(abonnement.getDateFin().plusDays(joursSuspendus));
                abonnement.setDateSuspension(null);
            }
            case RESILIE -> {
                abonnement.setDateSuspension(null);
                evenements.publishEvent(new AbonnementTermine(TypeEvenement.RESILIE,
                        abonnement.getMembreId(), clock.instant()));
            }
            case EXPIRE -> throw new ConflictException("L'expiration est geree automatiquement a la date de fin");
        }
        abonnement.setStatut(nouveau);
        return AbonnementMapper.toResponse(abonnementRepository.saveAndFlush(abonnement), aujourdhui);
    }

    public void supprimer(Long id) {
        abonnementRepository.delete(getAbonnement(id));
    }

    private void verifierSouscriptible(Formule formule) {
        if (!formule.isActive()) {
            throw new BadRequestException("La formule " + formule.getId() + " n'est plus proposee");
        }
    }

    private Abonnement getAbonnement(Long id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement", id));
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(clock);
    }
}
