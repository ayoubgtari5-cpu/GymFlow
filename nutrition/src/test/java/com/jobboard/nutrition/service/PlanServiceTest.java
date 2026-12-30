package com.jobboard.nutrition.service;

import com.jobboard.nutrition.client.BoutiqueClient;
import com.jobboard.nutrition.client.ObjectifClient;
import com.jobboard.nutrition.entity.PlanAlimentaire;
import com.jobboard.nutrition.entity.Repas;
import com.jobboard.nutrition.repository.PlanAlimentaireRepository;
import com.jobboard.nutrition.repository.RepasRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {
    @Mock
    private PlanAlimentaireRepository planRepository;
    @Mock
    private RepasRepository repasRepository;
    @Mock
    private ObjectifClient objectifClient;
    @Mock
    private BoutiqueClient boutiqueClient;
    @InjectMocks
    private PlanService planService;

    @Test
    void calculeLesSommesEtCompareLaCibleCalorique() {
        PlanAlimentaire plan = new PlanAlimentaire();
        plan.setId(7L);
        plan.setCaloriesParJour(1800);
        when(planRepository.findById(7L)).thenReturn(Optional.of(plan));
        when(repasRepository.findByPlanId(7L)).thenReturn(List.of(
                repas(700, "35.50"), repas(1200, "60.25")));

        var result = planService.calculerTotaux(7L);

        assertThat(result.caloriesTotales()).isEqualTo(1900);
        assertThat(result.proteinesTotales()).isEqualByComparingTo("95.75");
        assertThat(result.ecartCalories()).isEqualTo(100);
        assertThat(result.objectifCaloriqueAtteint()).isTrue();
    }

    @Test
    void totalNulResteSousLaCibleQuandLePlanNeContientAucunRepas() {
        PlanAlimentaire plan = new PlanAlimentaire();
        plan.setId(8L);
        plan.setCaloriesParJour(2000);
        when(planRepository.findById(8L)).thenReturn(Optional.of(plan));
        when(repasRepository.findByPlanId(8L)).thenReturn(List.of());

        var result = planService.calculerTotaux(8L);

        assertThat(result.caloriesTotales()).isZero();
        assertThat(result.proteinesTotales()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.objectifCaloriqueAtteint()).isFalse();
    }

    private Repas repas(int calories, String proteines) {
        Repas repas = new Repas();
        repas.setCalories(calories);
        repas.setProteines(new BigDecimal(proteines));
        return repas;
    }
}
