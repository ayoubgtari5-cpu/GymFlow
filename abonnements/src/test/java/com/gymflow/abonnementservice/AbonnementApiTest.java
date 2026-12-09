package com.gymflow.abonnementservice;

import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.Formule;
import com.gymflow.abonnementservice.messaging.AbonnementTermine;
import com.gymflow.abonnementservice.messaging.TypeEvenement;
import com.gymflow.abonnementservice.repository.AbonnementRepository;
import com.gymflow.abonnementservice.repository.FormuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@RecordApplicationEvents
@Import(HorlogeTest.Config.class)
class AbonnementApiTest {

    @Autowired
    private MockMvc http;

    @Autowired
    private AbonnementRepository abonnements;

    @Autowired
    private FormuleRepository formules;

    @Autowired
    private HorlogeTest horloge;

    @Autowired
    private ApplicationEvents evenements;

    private Long mensuelle;

    @BeforeEach
    void preparer() {
        horloge.reinitialiser();
        abonnements.deleteAll();
        formules.deleteAll();
        mensuelle = formule("Mensuelle", 1, true).getId();
    }

    @Test
    void souscritEtCalculeLaDateDeFin() throws Exception {
        souscrire("membre-1", mensuelle)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.statut").value("ACTIF"))
                .andExpect(jsonPath("$.dateDebut").value("2026-12-08"))
                .andExpect(jsonPath("$.dateFin").value("2027-01-07"))
                .andExpect(jsonPath("$.formuleNom").value("Mensuelle"))
                .andExpect(jsonPath("$.joursRestants").value(31));
    }

    @Test
    void refuseUnSecondAbonnementEnCours() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        souscrire("membre-1", mensuelle).andExpect(status().isConflict());
        statut(id, "SUSPENDU").andExpect(status().isOk());
        souscrire("membre-1", mensuelle).andExpect(status().isConflict());
        souscrire("membre-2", mensuelle).andExpect(status().isCreated());
    }

    @Test
    void laBaseGarantitUnSeulAbonnementEnCoursParMembre() {
        Formule formule = formules.findById(mensuelle).orElseThrow();
        abonnements.saveAndFlush(abonnement("membre-1", formule));
        assertThatThrownBy(() -> abonnements.saveAndFlush(abonnement("membre-1", formule)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void refuseUneFormuleInactiveOuInconnue() throws Exception {
        Long inactive = formule("Ancienne", 1, false).getId();
        souscrire("membre-1", inactive).andExpect(status().isBadRequest());
        souscrire("membre-1", 999L).andExpect(status().isNotFound());
    }

    @Test
    void valideLesChamps() throws Exception {
        http.perform(post("/api/abonnements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membreId\":\" \",\"membreEmail\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.membreId").exists())
                .andExpect(jsonPath("$.errors.formuleId").exists())
                .andExpect(jsonPath("$.errors.membreEmail").exists());
    }

    @Test
    void indiqueSiLeMembreAUnAbonnementActif() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        http.perform(get("/api/abonnements/membre/membre-1/actif"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        http.perform(get("/api/abonnements/membre/inconnu/actif")).andExpect(status().isNotFound());
        statut(id, "SUSPENDU");
        http.perform(get("/api/abonnements/membre/membre-1/actif")).andExpect(status().isNotFound());
    }

    @Test
    void unAbonnementQuiNaPasCommenceNestPasActif() throws Exception {
        souscrire("membre-1", mensuelle, "2026-12-20").andExpect(status().isCreated());
        http.perform(get("/api/abonnements/membre/membre-1/actif")).andExpect(status().isNotFound());
        horloge.avancerDe(12);
        http.perform(get("/api/abonnements/membre/membre-1/actif")).andExpect(status().isOk());
    }

    @Test
    void laRepriseRepousseLaFinDesJoursSuspendus() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        statut(id, "SUSPENDU").andExpect(jsonPath("$.statut").value("SUSPENDU"));
        horloge.avancerDe(10);
        statut(id, "ACTIF")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACTIF"))
                .andExpect(jsonPath("$.dateFin").value("2027-01-17"));
    }

    @Test
    void laResiliationPublieUnEvenementEtLibereLeMembre() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        statut(id, "RESILIE").andExpect(status().isOk()).andExpect(jsonPath("$.joursRestants").value(0));

        List<AbonnementTermine> publies = evenements.stream(AbonnementTermine.class).toList();
        assertThat(publies).singleElement().satisfies(e -> {
            assertThat(e.type()).isEqualTo(TypeEvenement.RESILIE);
            assertThat(e.membreId()).isEqualTo("membre-1");
            assertThat(e.survenuLe()).isEqualTo(horloge.instant());
        });

        statut(id, "ACTIF").andExpect(status().isConflict());
        souscrire("membre-1", mensuelle).andExpect(status().isCreated());
    }

    @Test
    void refuseLesTransitionsInterdites() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        statut(id, "ACTIF").andExpect(status().isConflict());
        statut(id, "EXPIRE").andExpect(status().isConflict());
        statut(999L, "SUSPENDU").andExpect(status().isNotFound());
        http.perform(patch("/api/abonnements/" + id + "/statut").contentType(MediaType.APPLICATION_JSON)
                .content("{\"statut\":\"INCONNU\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void filtreParStatutEtParMembre() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        souscrire("membre-2", mensuelle);
        statut(id, "RESILIE");
        http.perform(get("/api/abonnements").param("statut", "ACTIF"))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].membreId").value("membre-2"));
        http.perform(get("/api/abonnements").param("membreId", "membre-1"))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].statut").value("RESILIE"));
        http.perform(get("/api/abonnements")).andExpect(jsonPath("$", hasSize(2)));
        http.perform(get("/api/abonnements").param("statut", "FAUX")).andExpect(status().isBadRequest());
    }

    @Test
    void modifieUnAbonnementEtRecalculeLaFin() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        Long annuelle = formule("Annuelle", 12, true).getId();
        http.perform(put("/api/abonnements/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"formuleId":%d,"dateDebut":"2026-12-10","renouvellementAutomatique":true}""".formatted(annuelle)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formuleNom").value("Annuelle"))
                .andExpect(jsonPath("$.dateFin").value("2027-12-09"))
                .andExpect(jsonPath("$.renouvellementAutomatique").value(true));
        statut(id, "RESILIE");
        http.perform(put("/api/abonnements/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"formuleId":%d,"dateDebut":"2026-12-10","renouvellementAutomatique":true}""".formatted(annuelle)))
                .andExpect(status().isConflict());
    }

    @Test
    void supprimeUnAbonnement() throws Exception {
        Long id = idDe(souscrire("membre-1", mensuelle));
        http.perform(delete("/api/abonnements/" + id)).andExpect(status().isNoContent());
        http.perform(get("/api/abonnements/" + id)).andExpect(status().isNotFound());
        http.perform(delete("/api/abonnements/" + id)).andExpect(status().isNotFound());
    }

    private Formule formule(String nom, int duree, boolean active) {
        Formule f = new Formule();
        f.setNom(nom);
        f.setPrix(new BigDecimal("50.00"));
        f.setDureeMois(duree);
        f.setAccesCoursCollectifs(true);
        f.setActive(active);
        return formules.save(f);
    }

    private Abonnement abonnement(String membreId, Formule formule) {
        Abonnement a = new Abonnement();
        a.setMembreId(membreId);
        a.setFormule(formule);
        a.setDateDebut(HorlogeTest.AUJOURDHUI);
        a.setDateFin(HorlogeTest.AUJOURDHUI.plusMonths(1));
        return a;
    }

    private ResultActions souscrire(String membreId, Long formuleId) throws Exception {
        return http.perform(post("/api/abonnements").contentType(MediaType.APPLICATION_JSON)
                .content("{\"membreId\":\"%s\",\"formuleId\":%d}".formatted(membreId, formuleId)));
    }

    private ResultActions souscrire(String membreId, Long formuleId, String dateDebut) throws Exception {
        return http.perform(post("/api/abonnements").contentType(MediaType.APPLICATION_JSON)
                .content("{\"membreId\":\"%s\",\"formuleId\":%d,\"dateDebut\":\"%s\"}"
                        .formatted(membreId, formuleId, dateDebut)));
    }

    private ResultActions statut(Long id, String statut) throws Exception {
        return http.perform(patch("/api/abonnements/" + id + "/statut").contentType(MediaType.APPLICATION_JSON)
                .content("{\"statut\":\"" + statut + "\"}"));
    }

    private Long idDe(ResultActions resultat) throws Exception {
        String corps = resultat.andReturn().getResponse().getContentAsString();
        return Long.valueOf(corps.replaceAll("^\\{\"id\":(\\d+).*", "$1"));
    }
}
