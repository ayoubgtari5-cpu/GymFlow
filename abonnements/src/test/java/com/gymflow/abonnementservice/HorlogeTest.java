package com.gymflow.abonnementservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.*;

/** Horloge reglable : les tests fixent "aujourd'hui" et avancent dans le temps. */
public class HorlogeTest extends Clock {

    public static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 8);

    private Instant maintenant;

    public HorlogeTest() {
        reinitialiser();
    }

    public void reinitialiser() {
        maintenant = AUJOURDHUI.atTime(9, 0).toInstant(ZoneOffset.UTC);
    }

    public void avancerDe(int jours) {
        maintenant = maintenant.plus(Duration.ofDays(jours));
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return maintenant;
    }

    @TestConfiguration
    public static class Config {
        @Bean
        @Primary
        public HorlogeTest horlogeTest() {
            return new HorlogeTest();
        }
    }
}
