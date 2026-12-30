package com.gymflow.abonnementservice.config;

import javax.sql.DataSource;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Verrou partage en base pour les taches planifiees : si plusieurs instances du service
 * tournent, une seule execute le cron (sinon un abonnement serait expire et notifie deux fois).
 */
@Configuration
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
public class ShedLockConfig {

    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        // Hibernate ne cree pas cette table (pas d'entite) : on la cree au demarrage.
        // DATETIME(3) et non TIMESTAMP(3) : MariaDB (XAMPP) refuse deux TIMESTAMP NOT NULL sans valeur par defaut.
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS shedlock (
                    name VARCHAR(64) NOT NULL PRIMARY KEY,
                    lock_until DATETIME(3) NOT NULL,
                    locked_at DATETIME(3) NOT NULL,
                    locked_by VARCHAR(255) NOT NULL
                )""");
        return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder()
                .withJdbcTemplate(jdbc)
                .usingDbTime()
                .build());
    }
}
