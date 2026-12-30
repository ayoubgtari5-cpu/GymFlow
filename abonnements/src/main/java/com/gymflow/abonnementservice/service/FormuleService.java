package com.gymflow.abonnementservice.service;

import com.gymflow.abonnementservice.dto.FormuleRequest;
import com.gymflow.abonnementservice.dto.FormuleResponse;
import com.gymflow.abonnementservice.entity.Formule;
import com.gymflow.abonnementservice.exception.ConflictException;
import com.gymflow.abonnementservice.exception.ResourceNotFoundException;
import com.gymflow.abonnementservice.mapper.AbonnementMapper;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import com.gymflow.abonnementservice.repository.FormuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FormuleService {

    private final FormuleRepository formuleRepository;
    private final AbonnementRepository abonnementRepository;

    public FormuleService(FormuleRepository formuleRepository, AbonnementRepository abonnementRepository) {
        this.formuleRepository = formuleRepository;
        this.abonnementRepository = abonnementRepository;
    }

    @Transactional(readOnly = true)
    public List<FormuleResponse> findAll(Boolean active) {
        List<Formule> formules = active == null
                ? formuleRepository.findAllByOrderByPrixAsc()
                : formuleRepository.findByActiveOrderByPrixAsc(active);
        return formules.stream().map(AbonnementMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FormuleResponse findById(Long id) {
        return AbonnementMapper.toResponse(getFormule(id));
    }

    public FormuleResponse create(FormuleRequest request) {
        if (formuleRepository.existsByNomIgnoreCase(request.nom().trim())) {
            throw new ConflictException("Une formule nommee '" + request.nom().trim() + "' existe deja");
        }
        Formule formule = new Formule();
        AbonnementMapper.updateEntity(formule, request);
        return AbonnementMapper.toResponse(formuleRepository.save(formule));
    }

    /** Les abonnements deja souscrits gardent leurs dates : seule une nouvelle periode utilisera la nouvelle duree. */
    public FormuleResponse update(Long id, FormuleRequest request) {
        Formule formule = getFormule(id);
        if (formuleRepository.existsByNomIgnoreCaseAndIdNot(request.nom().trim(), id)) {
            throw new ConflictException("Une formule nommee '" + request.nom().trim() + "' existe deja");
        }
        AbonnementMapper.updateEntity(formule, request);
        return AbonnementMapper.toResponse(formule);
    }

    /** Une formule deja souscrite ne peut pas etre supprimee : il faut la desactiver. */
    public void delete(Long id) {
        Formule formule = getFormule(id);
        if (abonnementRepository.existsByFormuleId(id)) {
            throw new ConflictException("La formule " + id + " a des abonnements : desactivez-la au lieu de la supprimer");
        }
        formuleRepository.delete(formule);
    }

    Formule getFormule(Long id) {
        return formuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formule", id));
    }
}
