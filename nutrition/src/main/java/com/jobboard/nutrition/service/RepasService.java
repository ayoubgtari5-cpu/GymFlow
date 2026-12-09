package com.jobboard.nutrition.service;

import com.jobboard.nutrition.dto.RepasRequest;
import com.jobboard.nutrition.dto.RepasResponse;
import com.jobboard.nutrition.entity.PlanAlimentaire;
import com.jobboard.nutrition.entity.Repas;
import com.jobboard.nutrition.exception.ResourceNotFoundException;
import com.jobboard.nutrition.repository.RepasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepasService {
    private final RepasRepository repasRepository;
    private final PlanService planService;

    public RepasService(RepasRepository repasRepository, PlanService planService) {
        this.repasRepository = repasRepository;
        this.planService = planService;
    }

    @Transactional
    public RepasResponse creer(RepasRequest request, String actorId, boolean admin) {
        PlanAlimentaire plan = planService.getPlan(request.planId());
        planService.verifierProprietaire(plan, actorId, admin);
        Repas repas = new Repas();
        appliquer(repas, request, plan);
        return toResponse(repasRepository.save(repas));
    }

    @Transactional(readOnly = true)
    public List<RepasResponse> lister(Long planId) {
        List<Repas> repas = planId == null ? repasRepository.findAll() : repasRepository.findByPlanId(planId);
        return repas.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RepasResponse obtenir(Long id) {
        return toResponse(getRepas(id));
    }

    @Transactional
    public RepasResponse modifier(Long id, RepasRequest request, String actorId, boolean admin) {
        Repas repas = getRepas(id);
        planService.verifierProprietaire(repas.getPlan(), actorId, admin);
        PlanAlimentaire targetPlan = planService.getPlan(request.planId());
        planService.verifierProprietaire(targetPlan, actorId, admin);
        appliquer(repas, request, targetPlan);
        return toResponse(repasRepository.save(repas));
    }

    @Transactional
    public void supprimer(Long id, String actorId, boolean admin) {
        Repas repas = getRepas(id);
        planService.verifierProprietaire(repas.getPlan(), actorId, admin);
        repasRepository.delete(repas);
    }

    private Repas getRepas(Long id) {
        return repasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repas " + id + " introuvable."));
    }

    private void appliquer(Repas repas, RepasRequest request, PlanAlimentaire plan) {
        repas.setPlan(plan);
        repas.setType(request.type());
        repas.setDescription(request.description());
        repas.setCalories(request.calories());
        repas.setProteines(request.proteines());
    }

    private RepasResponse toResponse(Repas repas) {
        return new RepasResponse(repas.getId(), repas.getPlan().getId(), repas.getType(),
                repas.getDescription(), repas.getCalories(), repas.getProteines());
    }
}
