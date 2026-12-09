package com.jobboard.nutrition;

import com.jobboard.nutrition.dto.PlanRequest;
import com.jobboard.nutrition.dto.PlanResponse;
import com.jobboard.nutrition.service.PlanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:nutrition;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class NutritionApplicationTests {
    @Autowired
    private PlanService planService;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void creeEtRelitUnPlanDansLaBaseDeTest() {
        PlanResponse created = planService.creer(
                new PlanRequest("Plan prise de masse", "prise de masse", 2800, 30),
                "coach-test");

        assertThat(created.id()).isNotNull();
        assertThat(planService.rechercher("PRISE DE MASSE"))
                .extracting(PlanResponse::id)
                .contains(created.id());
    }

    @Test
    void endpointPostCreeUnPlanAvecLeCoachDuJwt() throws Exception {
        mockMvc.perform(post("/api/plans")
                        .with(jwt().jwt(token -> token.subject("coach-endpoint"))
                                .authorities(() -> "ROLE_COACH"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titre": "Plan endurance",
                                  "objectif": "endurance",
                                  "caloriesParJour": 2200,
                                  "duree": 21
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.coachId").value("coach-endpoint"));

        mockMvc.perform(get("/api/plans?objectif=endurance")
                        .with(jwt().authorities(() -> "ROLE_MEMBRE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].objectif").value("endurance"));
    }
}
