package com.gymflow.coursservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class CoursApiTest {

    private static final String COURS = """
            {
              "titre": "Yoga du matin",
              "discipline": "Yoga",
              "coachId": "coach-demo",
              "salle": "Studio 1",
              "dateHeureDebut": "2030-03-04T09:00:00",
              "dureeMinutes": 60,
              "capaciteMax": 12
            }
            """;

    @Autowired
    private MockMvc http;

    @Test
    void permetDeCreerModifierEtSupprimerUnCours() throws Exception {
        String lien = http.perform(post("/api/cours").contentType(MediaType.APPLICATION_JSON).content(COURS))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.capaciteMax").value(12))
                .andReturn().getResponse().getHeader("Location");

        http.perform(get(lien)).andExpect(status().isOk());
        http.perform(get("/api/cours").param("semaine", "2030-03-06"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        http.perform(get("/api/cours").param("semaine", "2030-03-11"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        http.perform(put(lien).contentType(MediaType.APPLICATION_JSON)
                        .content(COURS.replace("Yoga du matin", "Yoga débutant")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.titre").value("Yoga débutant"));
        http.perform(delete(lien)).andExpect(status().isNoContent());
        http.perform(get(lien)).andExpect(status().isNotFound());
    }

    @Test
    void refuseUneCapaciteNulle() throws Exception {
        http.perform(post("/api/cours").contentType(MediaType.APPLICATION_JSON)
                        .content(COURS.replace("12", "0")))
                .andExpect(status().isBadRequest());
    }
}
