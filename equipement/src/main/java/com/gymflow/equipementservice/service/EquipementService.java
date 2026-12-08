package com.gymflow.equipementservice.service;

import com.gymflow.equipementservice.dto.EquipementRequest;
import com.gymflow.equipementservice.dto.EquipementResponse;
import com.gymflow.equipementservice.dto.MaintenanceResponse;
import com.gymflow.equipementservice.entity.EtatEquipement;
import com.gymflow.equipementservice.entity.Equipement;
import com.gymflow.equipementservice.exception.ResourceNotFoundException;
import com.gymflow.equipementservice.mapper.EquipementMapper;
import com.gymflow.equipementservice.repository.EquipementRepository;
import com.gymflow.equipementservice.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EquipementService {

    private final EquipementRepository equipementRepository;
    private final MaintenanceRepository maintenanceRepository;

    public EquipementService(EquipementRepository equipementRepository,
                             MaintenanceRepository maintenanceRepository) {
        this.equipementRepository = equipementRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    /** Liste les equipements, filtres optionnels par etat et par categorie. */
    @Transactional(readOnly = true)
    public List<EquipementResponse> search(EtatEquipement etat, String categorie) {
        String c = (categorie == null || categorie.isBlank()) ? null : categorie.trim();
        return equipementRepository.search(etat, c).stream().map(EquipementMapper::toResponse).toList();
    }

    /** Appele plus tard par le microservice Programmes (OpenFeign) pour connaitre l'etat. */
    @Transactional(readOnly = true)
    public EquipementResponse findById(Long id) {
        return EquipementMapper.toResponse(getEquipement(id));
    }

    public EquipementResponse create(EquipementRequest request) {
        return EquipementMapper.toResponse(equipementRepository.save(EquipementMapper.toEntity(request)));
    }

    /** L'etat n'est pas modifiable ici : il depend des maintenances. */
    public EquipementResponse update(Long id, EquipementRequest request) {
        Equipement equipement = getEquipement(id);
        EquipementMapper.updateEntity(equipement, request);
        return EquipementMapper.toResponse(equipementRepository.saveAndFlush(equipement));
    }

    /** Supprime l'equipement et son historique de maintenances (cascade). */
    public void delete(Long id) {
        equipementRepository.delete(getEquipement(id));
    }

    /** Historique des pannes d'un equipement. */
    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getPannes(Long id) {
        getEquipement(id);
        return maintenanceRepository.findByEquipementIdOrderByDateSignalementDescIdDesc(id).stream()
                .map(EquipementMapper::toResponse).toList();
    }

    Equipement getEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
