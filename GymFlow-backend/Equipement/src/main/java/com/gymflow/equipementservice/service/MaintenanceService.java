package com.gymflow.equipementservice.service;

import com.gymflow.equipementservice.messaging.EquipementEvenement;
import org.springframework.context.ApplicationEventPublisher;
import java.time.Instant;

import com.gymflow.equipementservice.dto.MaintenanceRequest;
import com.gymflow.equipementservice.dto.MaintenanceResponse;
import com.gymflow.equipementservice.dto.MaintenanceUpdateRequest;
import com.gymflow.equipementservice.entity.EtatEquipement;
import com.gymflow.equipementservice.entity.Equipement;
import com.gymflow.equipementservice.entity.Maintenance;
import com.gymflow.equipementservice.entity.StatutMaintenance;
import com.gymflow.equipementservice.exception.ConflictException;
import com.gymflow.equipementservice.exception.ResourceNotFoundException;
import com.gymflow.equipementservice.mapper.EquipementMapper;
import com.gymflow.equipementservice.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Regle metier : un equipement est HORS_SERVICE tant qu'il a au moins une maintenance
 * non terminee, EN_SERVICE sinon.
 */
@Service
@Transactional
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final EquipementService equipementService;
    private final ApplicationEventPublisher evenements;

    public MaintenanceService(MaintenanceRepository maintenanceRepository, EquipementService equipementService,
                              ApplicationEventPublisher evenements) {
        this.maintenanceRepository = maintenanceRepository;
        this.equipementService = equipementService;
        this.evenements = evenements;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> search(StatutMaintenance statut, Long equipementId) {
        return maintenanceRepository.search(statut, equipementId).stream()
                .map(EquipementMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MaintenanceResponse findById(Long id) {
        return EquipementMapper.toResponse(getMaintenance(id));
    }

    /** Signaler une panne : ouvre une maintenance et passe l'equipement hors service. */
    public MaintenanceResponse signalerPanne(MaintenanceRequest request) {
        Equipement equipement = equipementService.getEquipement(request.equipementId()); // 404
        Maintenance maintenance = new Maintenance();
        maintenance.setEquipement(equipement);
        maintenance.setDescriptionPanne(request.descriptionPanne().trim());
        maintenance.setDateSignalement(request.dateSignalement() != null ? request.dateSignalement() : LocalDate.now());
        maintenance.setSignaleParId(request.signaleParId());
        maintenance.setStatut(StatutMaintenance.OUVERTE);
        equipement.getMaintenances().add(maintenance);

        EtatEquipement avant = equipement.getEtat();
        equipement.setEtat(EtatEquipement.HORS_SERVICE);
        if (avant != EtatEquipement.HORS_SERVICE) {
            // Communication asynchrone : publie "equipement.hors-service" apres le commit
            publier(EquipementEvenement.HORS_SERVICE, equipement);
        }

        return EquipementMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    /** Modifie la description ou la date de signalement (le statut a son propre endpoint). */
    public MaintenanceResponse update(Long id, MaintenanceUpdateRequest request) {
        Maintenance maintenance = getMaintenance(id);
        maintenance.setDescriptionPanne(request.descriptionPanne().trim());
        if (request.dateSignalement() != null) {
            maintenance.setDateSignalement(request.dateSignalement());
        }
        return EquipementMapper.toResponse(maintenanceRepository.saveAndFlush(maintenance));
    }

    /**
     * Change le statut : OUVERTE -> EN_COURS -> TERMINEE (ou OUVERTE -> TERMINEE).
     * Une maintenance terminee ne peut plus changer (409).
     */
    public MaintenanceResponse changerStatut(Long id, StatutMaintenance nouveau) {
        Maintenance maintenance = getMaintenance(id);
        StatutMaintenance actuel = maintenance.getStatut();
        if (actuel == StatutMaintenance.TERMINEE) {
            throw new ConflictException("Maintenance " + id + " is already finished");
        }
        if (nouveau == StatutMaintenance.OUVERTE || nouveau == actuel) {
            throw new ConflictException("Cannot change status from " + actuel + " to " + nouveau);
        }
        maintenance.setStatut(nouveau);
        if (nouveau == StatutMaintenance.TERMINEE) {
            maintenance.setDateReparation(LocalDate.now());
        }
        rafraichirEtat(maintenance.getEquipement());
        return EquipementMapper.toResponse(maintenance);
    }

    /** Supprimer une maintenance peut remettre l'equipement en service. */
    public void delete(Long id) {
        Maintenance maintenance = getMaintenance(id);
        Equipement equipement = maintenance.getEquipement();
        equipement.getMaintenances().remove(maintenance);   // orphanRemoval supprime la ligne
        rafraichirEtat(equipement);
    }

    /** HORS_SERVICE s'il reste une maintenance non terminee, EN_SERVICE sinon. */
    private void rafraichirEtat(Equipement equipement) {
        maintenanceRepository.flush();
        boolean pannesOuvertes = maintenanceRepository
                .existsByEquipementIdAndStatutNot(equipement.getId(), StatutMaintenance.TERMINEE);
        EtatEquipement avant = equipement.getEtat();
        equipement.setEtat(pannesOuvertes ? EtatEquipement.HORS_SERVICE : EtatEquipement.EN_SERVICE);
        if (avant == EtatEquipement.HORS_SERVICE && equipement.getEtat() == EtatEquipement.EN_SERVICE) {
            // Communication asynchrone : publie "equipement.repare" apres le commit
            publier(EquipementEvenement.REPARE, equipement);
        }
    }

    private void publier(String cleRoutage, Equipement equipement) {
        evenements.publishEvent(new EquipementEvenement(cleRoutage, equipement.getId(), equipement.getNom(),
                equipement.getEtat().name(), Instant.now()));
    }

    Maintenance getMaintenance(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
