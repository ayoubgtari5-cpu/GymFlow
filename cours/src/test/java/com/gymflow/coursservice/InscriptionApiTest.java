package com.gymflow.coursservice;

import com.gymflow.coursservice.dto.CoursRequest;
import com.gymflow.coursservice.dto.InscriptionRequest;
import com.gymflow.coursservice.entity.StatutInscription;
import com.gymflow.coursservice.service.CoursService;
import com.gymflow.coursservice.service.InscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class InscriptionApiTest {

    @Autowired
    private MockMvc http;

    @Autowired
    private CoursService coursService;

    @Autowired
    private InscriptionService inscriptionService;

    @Test
    void libereLaPlacePourLePremierMembreEnAttente() throws Exception {
        Long coursId = creerCours(1);
        String confirmee = inscrire(coursId, "membre-1", "CONFIRMEE");
        String enAttente = inscrire(coursId, "membre-2", "LISTE_ATTENTE");
        String secondEnAttente = inscrire(coursId, "membre-3", "LISTE_ATTENTE");

        http.perform(patch(enAttente).contentType(MediaType.APPLICATION_JSON).content("{\"presence\":true}"))
                .andExpect(status().isConflict());
        http.perform(delete(confirmee)).andExpect(status().isNoContent());
        http.perform(get(enAttente)).andExpect(jsonPath("$.statut").value("CONFIRMEE"));
        http.perform(get(secondEnAttente)).andExpect(jsonPath("$.statut").value("LISTE_ATTENTE"));
        http.perform(patch(enAttente).contentType(MediaType.APPLICATION_JSON).content("{\"presence\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.presence").value(true));
    }

    @Test
    void refuseLeDoublonEtLaSuppressionDUnCoursReserve() throws Exception {
        Long coursId = creerCours(1);
        inscrire(coursId, "membre-1", "CONFIRMEE");
        http.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content(inscriptionJson(coursId, "membre-1")))
                .andExpect(status().isConflict());
        http.perform(delete("/api/cours/{id}", coursId)).andExpect(status().isConflict());
    }

    @Test
    void neDepassePasLaCapaciteEnCasDInscriptionsSimultanees() throws Exception {
        Long coursId = creerCours(1);
        var executor = Executors.newFixedThreadPool(2);
        var depart = new CountDownLatch(1);
        try {
            var premier = executor.submit(() -> {
                depart.await();
                return inscriptionService.creer(new InscriptionRequest(coursId, "membre-1")).statut();
            });
            var second = executor.submit(() -> {
                depart.await();
                return inscriptionService.creer(new InscriptionRequest(coursId, "membre-2")).statut();
            });
            depart.countDown();
            assertThat(java.util.List.of(premier.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(StatutInscription.CONFIRMEE, StatutInscription.LISTE_ATTENTE);
        } finally {
            executor.shutdownNow();
        }
    }

    private Long creerCours(int capacite) {
        return coursService.creer(new CoursRequest("Yoga", "Yoga", "coach-demo", "Studio 1",
                LocalDateTime.now().plusYears(4).withNano(0), 60, capacite)).id();
    }

    private String inscrire(Long coursId, String membreId, String statut) throws Exception {
        return http.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                        .content(inscriptionJson(coursId, membreId)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value(statut))
                .andReturn().getResponse().getHeader("Location");
    }

    private String inscriptionJson(Long coursId, String membreId) {
        return """
                {"coursId": %d, "membreId": "%s"}
                """.formatted(coursId, membreId);
    }
}
