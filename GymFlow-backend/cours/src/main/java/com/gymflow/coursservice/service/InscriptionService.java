package com.gymflow.coursservice.service;

import com.gymflow.coursservice.abonnement.VerificationAbonnement;
import com.gymflow.coursservice.dto.InscriptionRequest;
import com.gymflow.coursservice.dto.InscriptionResponse;
import com.gymflow.coursservice.entity.Cours;
import com.gymflow.coursservice.entity.Inscription;
import com.gymflow.coursservice.entity.StatutInscription;
import com.gymflow.coursservice.repository.CoursRepository;
import com.gymflow.coursservice.repository.InscriptionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final CoursRepository coursRepository;
    private final VerificationAbonnement verificationAbonnement;
    private final TransactionTemplate transactions;

    public InscriptionService(InscriptionRepository inscriptionRepository, CoursRepository coursRepository,
                              VerificationAbonnement verificationAbonnement, TransactionTemplate transactions) {
        this.inscriptionRepository = inscriptionRepository;
        this.coursRepository = coursRepository;
        this.verificationAbonnement = verificationAbonnement;
        this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponse> lister(Long coursId) {
        List<Inscription> inscriptions = coursId == null
                ? inscriptionRepository.findAll(Sort.by("dateInscription", "id"))
                : inscriptionRepository.findByCoursIdOrderByDateInscriptionAscIdAsc(coursId);
        return inscriptions.stream().map(InscriptionService::versReponse).toList();
    }

    @Transactional(readOnly = true)
    public InscriptionResponse lire(Long id) {
        return versReponse(rechercher(id));
    }

    public InscriptionResponse creer(InscriptionRequest request) {
        verificationAbonnement.verifier(request.membreId());
        return transactions.execute(transaction -> inscrire(request));
    }

    private InscriptionResponse inscrire(InscriptionRequest request) {
        Cours cours = verrouillerCours(request.coursId());
        if (!cours.getDateHeureDebut().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le cours a déjà commencé");
        }
        if (inscriptionRepository.existsByCoursIdAndMembreId(cours.getId(), request.membreId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre est déjà inscrit à ce cours");
        }
        StatutInscription statut = compterConfirmations(cours.getId()) < cours.getCapaciteMax()
                ? StatutInscription.CONFIRMEE : StatutInscription.LISTE_ATTENTE;
        return versReponse(inscriptionRepository.save(new Inscription(cours, request.membreId(), statut)));
    }

    @Transactional
    public InscriptionResponse pointerPresence(Long id, boolean presence) {
        verrouillerCours(coursIdDe(id));
        Inscription inscription = rechercher(id);
        if (inscription.getStatut() != StatutInscription.CONFIRMEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seule une inscription confirmée peut être pointée");
        }
        inscription.setPresence(presence);
        return versReponse(inscription);
    }

    @Transactional
    public void supprimer(Long id) {
        Cours cours = verrouillerCours(coursIdDe(id));
        annuler(cours, rechercher(id));
    }

    @Transactional
    public void annulerInscriptionsAVenir(String membreId, Instant survenuLe) {
        LocalDateTime maintenant = LocalDateTime.now();
        for (Long coursId : inscriptionRepository.trouverCoursAAnnuler(membreId, survenuLe, maintenant)) {
            Cours cours = coursRepository.verrouiller(coursId).orElse(null);
            if (cours != null && cours.getDateHeureDebut().isAfter(LocalDateTime.now())) {
                inscriptionRepository.findByCoursIdAndMembreIdAndDateInscriptionLessThanEqual(
                                coursId, membreId, survenuLe)
                        .ifPresent(inscription -> annuler(cours, inscription));
            }
        }
    }

    private void annuler(Cours cours, Inscription inscription) {
        inscriptionRepository.delete(inscription);
        if (inscription.getStatut() == StatutInscription.CONFIRMEE) {
            promouvoirListeAttente(cours, 1);
        }
    }

    long compterConfirmations(Long coursId) {
        return inscriptionRepository.countByCoursIdAndStatut(coursId, StatutInscription.CONFIRMEE);
    }

    boolean aDesInscriptions(Long coursId) {
        return inscriptionRepository.existsByCoursId(coursId);
    }

    void promouvoirListeAttente(Cours cours, int places) {
        if (places > 0 && cours.getDateHeureDebut().isAfter(LocalDateTime.now())) {
            inscriptionRepository.findByCoursIdAndStatutOrderByDateInscriptionAscIdAsc(
                            cours.getId(), StatutInscription.LISTE_ATTENTE, PageRequest.of(0, places))
                    .forEach(Inscription::confirmer);
        }
    }

    private Long coursIdDe(Long id) {
        return inscriptionRepository.trouverCoursId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription introuvable"));
    }

    private Inscription rechercher(Long id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription introuvable"));
    }

    private Cours verrouillerCours(Long id) {
        return coursRepository.verrouiller(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable"));
    }

    private static InscriptionResponse versReponse(Inscription inscription) {
        return new InscriptionResponse(inscription.getId(), inscription.getCours().getId(), inscription.getMembreId(),
                inscription.getDateInscription(), inscription.getStatut(), inscription.isPresence());
    }
}
