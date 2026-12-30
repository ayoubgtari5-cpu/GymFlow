package com.jobboard.nutrition.service;

import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import com.jobboard.nutrition.client.BoutiqueClient;
import com.jobboard.nutrition.client.ObjectifClient;
import com.jobboard.nutrition.dto.ObjectifPerformance;
import com.jobboard.nutrition.dto.PlanRequest;
import com.jobboard.nutrition.dto.PlanResponse;
import com.jobboard.nutrition.dto.ProduitBoutique;
import com.jobboard.nutrition.dto.TotauxResponse;
import com.jobboard.nutrition.entity.PlanAlimentaire;
import com.jobboard.nutrition.exception.ForbiddenException;
import com.jobboard.nutrition.exception.ResourceNotFoundException;
import com.jobboard.nutrition.repository.PlanAlimentaireRepository;
import com.jobboard.nutrition.repository.RepasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PlanService {
    private final PlanAlimentaireRepository planRepository;
    private final RepasRepository repasRepository;
    private final ObjectifClient objectifClient;
    private final BoutiqueClient boutiqueClient;

    public PlanService(PlanAlimentaireRepository planRepository, RepasRepository repasRepository,
                       ObjectifClient objectifClient, BoutiqueClient boutiqueClient) {
        this.planRepository = planRepository;
        this.repasRepository = repasRepository;
        this.objectifClient = objectifClient;
        this.boutiqueClient = boutiqueClient;
    }

    @Transactional
    public PlanResponse creer(PlanRequest request, String actorId) {
        PlanAlimentaire plan = new PlanAlimentaire();
        appliquer(plan, request);
        plan.setCoachId(actorId);
        return toResponse(planRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> rechercher(String objectif) {
        List<PlanAlimentaire> plans = objectif == null || objectif.isBlank()
                ? planRepository.findAll()
                : planRepository.findByObjectifIgnoreCase(objectif.trim());
        return plans.stream().map(this::toResponse).toList();
    }

    @Transactional
    public PlanResponse modifier(Long id, PlanRequest request, String actorId, boolean admin) {
        PlanAlimentaire plan = getPlan(id);
        verifierProprietaire(plan, actorId, admin);
        appliquer(plan, request);
        return toResponse(planRepository.save(plan));
    }

    @Transactional
    public void supprimer(Long id, String actorId, boolean admin) {
        PlanAlimentaire plan = getPlan(id);
        verifierProprietaire(plan, actorId, admin);
        planRepository.delete(plan);
    }

    @Transactional
    public PlanResponse affecter(Long id, String membreId, String actorId, boolean admin) {
        PlanAlimentaire plan = getPlan(id);
        verifierProprietaire(plan, actorId, admin);

        // Les roles (COACH, MEMBRE) sont portes par le jeton Keycloak : pas de service Utilisateurs dans GymFlow.
        plan.setMembreId(membreId);

        // Appel synchrone a Performances : l'objectif en cours du membre devient l'objectif du plan.
        // Si Performances est indisponible, le fallback renvoie une liste vide et l'objectif saisi est garde.
        // Performances identifie les membres par un nombre (Long) : on n'appelle que si l'id est numerique,
        // sinon Performances repondrait 400 et le fallback masquerait l'erreur.
        List<ObjectifPerformance> objectifs = membreId.matches("\\d+")
                ? objectifClient.getObjectifs(membreId, "EN_COURS")
                : List.of();
        objectifs.stream()
                .map(ObjectifPerformance::titre)
                .filter(titre -> titre != null && !titre.isBlank())
                .findFirst()
                .ifPresent(plan::setObjectif);
        return toResponse(planRepository.save(plan));
    }

    /**
     * Communication synchrone Nutrition -> Performance (OpenFeign) :
     * objectifs du membre affecte au plan, lus dans performance-service.
     */
    @Transactional(readOnly = true)
    public List<ObjectifPerformance> objectifsDuMembre(Long id, String statut) {
        PlanAlimentaire plan = getPlan(id);
        String membreId = plan.getMembreId();
        if (membreId == null || membreId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun membre n'est affecte au plan " + id);
        }
        // Performance identifie les membres par un nombre (Long)
        return membreId.matches("\\d+") ? objectifClient.getObjectifs(membreId, statut) : List.of();
    }

    /**
     * Communication synchrone Nutrition -> Boutique (OpenFeign) :
     * complements alimentaires disponibles (en stock) a suggerer avec le plan.
     * Boutique arretee : liste vide (fallback), le plan reste consultable.
     */
    @Transactional(readOnly = true)
    public List<ProduitBoutique> complementsSuggeres(Long id) {
        getPlan(id); // 404 si le plan n'existe pas
        return boutiqueClient.getProduits("complement").stream()
                .filter(p -> p.quantiteStock() != null && p.quantiteStock() > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public TotauxResponse calculerTotaux(Long id) {
        PlanAlimentaire plan = getPlan(id);
        var repas = repasRepository.findByPlanId(id);
        long calories = repas.stream()
                .mapToLong(meal -> meal.getCalories().longValue())
                .sum();
        BigDecimal proteines = repas.stream()
                .map(item -> item.getProteines() == null ? BigDecimal.ZERO : item.getProteines())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TotauxResponse(id, calories, proteines, plan.getCaloriesParJour(),
                calories - plan.getCaloriesParJour(), calories >= plan.getCaloriesParJour());
    }

    @Transactional
    public void anonymiserUtilisateur(String utilisateurId) {
        List<PlanAlimentaire> plans = planRepository.findAll().stream()
                .filter(plan -> utilisateurId.equals(plan.getCoachId())
                        || utilisateurId.equals(plan.getMembreId()))
                .toList();
        plans.forEach(plan -> {
            if (utilisateurId.equals(plan.getCoachId())) {
                plan.setCoachId(null);
            }
            if (utilisateurId.equals(plan.getMembreId())) {
                plan.setMembreId(null);
            }
        });
        planRepository.saveAll(plans);
    }

    @Transactional(readOnly = true)
    public PlanAlimentaire getPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan " + id + " introuvable."));
    }

    public void verifierProprietaire(PlanAlimentaire plan, String actorId, boolean admin) {
        if (!admin && (actorId == null || !actorId.equals(plan.getCoachId()))) {
            throw new ForbiddenException("Seul le coach propriétaire peut modifier ce plan.");
        }
    }

    private void appliquer(PlanAlimentaire plan, PlanRequest request) {
        plan.setTitre(request.titre());
        plan.setObjectif(request.objectif());
        plan.setCaloriesParJour(request.caloriesParJour());
        plan.setDuree(request.duree());
    }

    private PlanResponse toResponse(PlanAlimentaire plan) {
        return new PlanResponse(plan.getId(), plan.getTitre(), plan.getObjectif(),
                plan.getCaloriesParJour(), plan.getDuree(), plan.getCoachId(), plan.getMembreId());
    }
}
