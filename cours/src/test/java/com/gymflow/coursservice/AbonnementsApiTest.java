package com.gymflow.coursservice;

import com.gymflow.coursservice.dto.CoursRequest;
import com.gymflow.coursservice.service.CoursService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:cours-abonnements")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AbonnementsApiTest {

    private static final HttpServer ABONNEMENTS = demarrerAbonnements();

    @Autowired
    private MockMvc http;

    @Autowired
    private CoursService coursService;

    @DynamicPropertySource
    static void configurerClient(DynamicPropertyRegistry properties) {
        properties.add("gymflow.abonnements.url", () -> "http://127.0.0.1:" + ABONNEMENTS.getAddress().getPort());
    }

    @AfterAll
    static void arreterAbonnements() {
        ABONNEMENTS.stop(0);
    }

    @Test
    void accepteUnMembreAvecUnAbonnementActif() throws Exception {
        Long coursId = creerCours();
        inscrire(coursId, "membre-actif")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));
    }

    @Test
    void refuseUnMembreSansAbonnementActif() throws Exception {
        Long coursId = creerCours();
        inscrire(coursId, "membre-inactif").andExpect(status().isForbidden());
        http.perform(get("/api/inscriptions").param("coursId", coursId.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void repond503SiAbonnementsEstIndisponibleEtLaisseConsulterLePlanning() throws Exception {
        Long coursId = creerCours();
        inscrire(coursId, "membre-indisponible").andExpect(status().isServiceUnavailable());
        http.perform(get("/api/inscriptions").param("coursId", coursId.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        http.perform(get("/api/cours")).andExpect(status().isOk());
    }

    private Long creerCours() {
        return coursService.creer(new CoursRequest("Yoga", "Yoga", "coach-demo", "Studio 1",
                LocalDateTime.now().plusDays(1).withNano(0), 45, 1)).id();
    }

    private ResultActions inscrire(Long coursId, String membreId) throws Exception {
        String body = """
                {"coursId": %d, "membreId": "%s"}
                """.formatted(coursId, membreId);
        return http.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static HttpServer demarrerAbonnements() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/abonnements/membre/", AbonnementsApiTest::repondre);
            server.start();
            return server;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void repondre(HttpExchange requete) throws IOException {
        try (requete) {
            int statut = switch (requete.getRequestURI().getPath()) {
                case "/api/abonnements/membre/membre-actif/actif" -> 200;
                case "/api/abonnements/membre/membre-inactif/actif" -> 404;
                default -> 503;
            };
            if (statut == 200) {
                byte[] body = "{\"actif\":true}".getBytes(StandardCharsets.UTF_8);
                requete.getResponseHeaders().set("Content-Type", "application/json");
                requete.sendResponseHeaders(statut, body.length);
                requete.getResponseBody().write(body);
            } else {
                requete.sendResponseHeaders(statut, -1);
            }
        }
    }
}
