package com.myapps.hub;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@SpringBootApplication
public class MyAppsHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyAppsHubApplication.class, args);
    }

    @Bean
    @Profile({"dev", "test"})
    CommandLineRunner seedDemoData(JdbcTemplate jdbcTemplate) {
        return args -> {
            createUserIfMissing(jdbcTemplate, 1L, "jean@myapps.com", "Jean", "Dupont");
            createUserIfMissing(jdbcTemplate, 2L, "marie@myapps.com", "Marie", "Martin");
            createNoteIfMissing(jdbcTemplate, 1L, 1L, "Architecture MVP", "Valider le monolithe modulaire, les DTOs et la separation controller/service/repository.");
            createNoteIfMissing(jdbcTemplate, 2L, 1L, "Idees produit", "Ajouter des companions simples avant de complexifier la plateforme.");
            createNoteIfMissing(jdbcTemplate, 3L, 2L, "Courses", "Preparer la liste hebdomadaire et comparer le budget alimentation.");
            createNoteIfMissing(jdbcTemplate, 4L, 2L, "Lecture", "Relire les notes de conception avant la prochaine iteration.");

            createTaskIfMissing(jdbcTemplate, 1L, 1L, "Finaliser README", "Ajouter exemples curl et workflow local.", "IN_PROGRESS", "HIGH", Instant.parse("2026-05-15T09:00:00Z"));
            createTaskIfMissing(jdbcTemplate, 2L, 1L, "Tester interface", "Creer une note, une task et une transaction depuis le navigateur.", "TODO", "MEDIUM", Instant.parse("2026-05-16T14:00:00Z"));
            createTaskIfMissing(jdbcTemplate, 3L, 1L, "Nettoyer backlog", "Classer les demandes MVP restantes.", "DONE", "LOW", Instant.parse("2026-05-10T10:00:00Z"));
            createTaskIfMissing(jdbcTemplate, 4L, 2L, "Planifier budget", "Verifier les transactions du mois.", "TODO", "HIGH", Instant.parse("2026-05-18T08:30:00Z"));
            createTaskIfMissing(jdbcTemplate, 5L, 2L, "Preparer reunion", "Lister les points produit et les risques.", "IN_PROGRESS", "MEDIUM", Instant.parse("2026-05-20T13:00:00Z"));

            createTransactionIfMissing(jdbcTemplate, 1L, 1L, "Salaire", new BigDecimal("2500.00"), "INCOME", Instant.parse("2026-05-01T08:00:00Z"));
            createTransactionIfMissing(jdbcTemplate, 2L, 1L, "Loyer", new BigDecimal("780.00"), "HOUSING", Instant.parse("2026-05-03T09:00:00Z"));
            createTransactionIfMissing(jdbcTemplate, 3L, 1L, "Courses", new BigDecimal("126.40"), "FOOD", Instant.parse("2026-05-04T17:30:00Z"));
            createTransactionIfMissing(jdbcTemplate, 4L, 1L, "Metro", new BigDecimal("35.50"), "TRANSPORT", Instant.parse("2026-05-05T07:45:00Z"));
            createTransactionIfMissing(jdbcTemplate, 5L, 1L, "Cinema", new BigDecimal("18.00"), "ENTERTAINMENT", Instant.parse("2026-05-08T20:00:00Z"));
            createTransactionIfMissing(jdbcTemplate, 6L, 2L, "Salaire", new BigDecimal("2300.00"), "INCOME", Instant.parse("2026-05-01T08:00:00Z"));
            createTransactionIfMissing(jdbcTemplate, 7L, 2L, "Supermarche", new BigDecimal("94.75"), "FOOD", Instant.parse("2026-05-04T18:10:00Z"));
            createTransactionIfMissing(jdbcTemplate, 8L, 2L, "Abonnement transport", new BigDecimal("42.00"), "TRANSPORT", Instant.parse("2026-05-06T08:00:00Z"));
            createTransactionIfMissing(jdbcTemplate, 9L, 2L, "Internet", new BigDecimal("29.99"), "OTHER", Instant.parse("2026-05-07T12:00:00Z"));
        };
    }

    private void createUserIfMissing(JdbcTemplate jdbcTemplate, Long id, String email, String firstName, String lastName) {
        Instant now = Instant.now();
        jdbcTemplate.update("""
                        insert into users (id, email, first_name, last_name, created_at, updated_at)
                        select ?, ?, ?, ?, ?, ?
                        where not exists (select 1 from users where email = ?)
                        """,
                id,
                email,
                firstName,
                lastName,
                Timestamp.from(now),
                Timestamp.from(now),
                email
        );
    }

    private void createNoteIfMissing(JdbcTemplate jdbcTemplate, Long id, Long userId, String title, String content) {
        Instant now = Instant.now();
        jdbcTemplate.update("""
                        insert into notes (id, user_id, title, content, created_at, updated_at)
                        select ?, ?, ?, ?, ?, ?
                        where not exists (select 1 from notes where id = ?)
                        """,
                id,
                userId,
                title,
                content,
                Timestamp.from(now),
                Timestamp.from(now),
                id
        );
    }

    private void createTaskIfMissing(
            JdbcTemplate jdbcTemplate,
            Long id,
            Long userId,
            String title,
            String description,
            String status,
            String priority,
            Instant dueDate
    ) {
        Instant now = Instant.now();
        jdbcTemplate.update("""
                        insert into tasks (id, user_id, title, description, status, priority, due_date, created_at, updated_at)
                        select ?, ?, ?, ?, ?, ?, ?, ?, ?
                        where not exists (select 1 from tasks where id = ?)
                        """,
                id,
                userId,
                title,
                description,
                status,
                priority,
                Timestamp.from(dueDate),
                Timestamp.from(now),
                Timestamp.from(now),
                id
        );
    }

    private void createTransactionIfMissing(
            JdbcTemplate jdbcTemplate,
            Long id,
            Long userId,
            String label,
            BigDecimal amount,
            String category,
            Instant transactionDate
    ) {
        Instant now = Instant.now();
        jdbcTemplate.update("""
                        insert into transactions (id, user_id, label, amount, category, transaction_date, created_at)
                        select ?, ?, ?, ?, ?, ?, ?
                        where not exists (select 1 from transactions where id = ?)
                        """,
                id,
                userId,
                label,
                amount,
                category,
                Timestamp.from(transactionDate),
                Timestamp.from(now),
                id
        );
    }
}
