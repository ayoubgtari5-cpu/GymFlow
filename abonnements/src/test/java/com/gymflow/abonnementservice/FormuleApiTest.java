package com.gymflow.abonnementservice;

import com.gymflow.abonnementservice.repository.AbonnementRepository;
import com.gymflow.abonnementservice.repository.FormuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(HorlogeTest.Config.class)
class FormuleApiTest {

    @Autowired
    private MockMvc http;

    @Autowired
    private AbonnementRepository abonnements;

    @Autowired
    private FormuleRepository formules;

    @BeforeEach
    void viderLaBase() {
        abonnements.deleteAll();
        formules.deleteAll();
    }

    @Test
    void creeUneFormuleActiveParDefaut() throws Exception {
        creer("Premium", "89.90", 1)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/formules/")))
                .andExpect(jsonPath("$.nom").value("Premium"))
                .andExpect(jsonPath("$.dureeMois").value(1))
                .andExpect(jsonPath("$.accesCoursCollectifs").value(true))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void refuseUneFormuleInvalide() throws Exception {
        http.perform(post("/api/formules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"prix\":-5,\"dureeMois\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nom").exists())
                .andExpect(jsonPath("$.errors.prix").exists())
                .andExpect(jsonPath("$.errors.dureeMois").exists())
                .andExpect(jsonPath("$.errors.accesCoursCollectifs").exists());
    }

    @Test
    void refuseUnNomDejaUtilise() throws Exception {
        creer("Premium", "89.90", 1).andExpect(status().isCreated());
        creer("premium", "50.00", 3).andExpect(status().isConflict());
    }

    @Test
    void repond404PourUneFormuleInconnue() throws Exception {
        http.perform(get("/api/formules/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"));
    }

    @Test
    void modifieEtDesactiveUneFormule() throws Exception {
        Long id = idDe(creer("Standard", "49.00", 1));
        http.perform(put("/api/formules/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"Standard","prix":55.00,"dureeMois":3,"accesCoursCollectifs":false,"active":false}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prix").value(55.0))
                .andExpect(jsonPath("$.dureeMois").value(3))
                .andExpect(jsonPath("$.active").value(false));
        creer("Premium", "89.90", 1);
        http.perform(get("/api/formules").param("active", "true"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Premium"));
        http.perform(get("/api/formules")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void supprimeUneFormuleNonSouscrite() throws Exception {
        Long id = idDe(creer("Essai", "0", 1));
        http.perform(delete("/api/formules/" + id)).andExpect(status().isNoContent());
        http.perform(get("/api/formules/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void refuseDeSupprimerUneFormuleSouscrite() throws Exception {
        Long id = idDe(creer("Premium", "89.90", 1));
        http.perform(post("/api/abonnements").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"membreId\":\"membre-1\",\"formuleId\":" + id + "}"))
                .andExpect(status().isCreated());
        http.perform(delete("/api/formules/" + id)).andExpect(status().isConflict());
    }

    private ResultActions creer(String nom, String prix, int duree) throws Exception {
        return http.perform(post("/api/formules").contentType(MediaType.APPLICATION_JSON).content("""
                {"nom":"%s","description":"Formule de test","prix":%s,"dureeMois":%d,"accesCoursCollectifs":true}"""
                .formatted(nom, prix, duree)));
    }

    private Long idDe(ResultActions resultat) throws Exception {
        String corps = resultat.andReturn().getResponse().getContentAsString();
        return Long.valueOf(corps.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }
}
