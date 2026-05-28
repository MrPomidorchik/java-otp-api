package com.example.otp.config;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MigrationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigrationRunner.class);

    private MigrationRunner() {
    }

    public static void runMigrations() {
        log.info("Starting database migrations...");

        Flyway flyway = Flyway.configure()
                .dataSource(
                        AppConfig.getRequired("DB_URL"),
                        AppConfig.getRequired("DB_USER"),
                        AppConfig.getRequired("DB_PASSWORD")
                )
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();

        flyway.migrate();

        log.info("Database migrations completed");
    }
}