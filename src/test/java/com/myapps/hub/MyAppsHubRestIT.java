package com.myapps.hub;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.profiles.active=it",
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.flyway.baseline-on-migrate=false"
        }
)
class MyAppsHubRestIT {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("myapps_hub_it")
            .withUsername("myapps")
            .withPassword("myapps");

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldCreateAndFilterUserScopedCompanions() {
        Long userId = createUser();

        post("/api/notes", userId, Map.of(
                "title", "Runbook PostgreSQL",
                "content", "Verifier migrations Flyway et index applicatifs."
        ));

        post("/api/tasks", userId, Map.of(
                "title", "Valider filtres",
                "description", "Tester status et priority",
                "status", "TODO",
                "priority", "HIGH",
                "dueDate", "2026-06-01T10:00:00Z"
        ));

        post("/api/budget/transactions", userId, Map.of(
                "label", "Salaire test",
                "amount", "1200.00",
                "category", "INCOME",
                "transactionDate", "2026-05-01T08:00:00Z"
        ));

        post("/api/budget/transactions", userId, Map.of(
                "label", "Transport test",
                "amount", "40.00",
                "category", "TRANSPORT",
                "transactionDate", "2026-05-03T08:00:00Z"
        ));

        JsonNode notes = get("/api/notes?q=postgres&page=0&size=10", userId);
        assertThat(notes.at("/data/content")).hasSize(1);

        JsonNode tasks = get("/api/tasks?status=TODO&priority=HIGH&page=0&size=10", userId);
        assertThat(tasks.at("/data/content")).hasSize(1);

        JsonNode transactions = get("/api/budget/transactions?category=TRANSPORT&page=0&size=10", userId);
        assertThat(transactions.at("/data/content")).hasSize(1);

        JsonNode dashboard = get("/api/dashboard", userId);
        assertThat(dashboard.at("/data/notesCount").asLong()).isEqualTo(1);
        assertThat(dashboard.at("/data/openTasksCount").asLong()).isEqualTo(1);
        assertThat(dashboard.at("/data/budgetBalance").decimalValue()).isEqualByComparingTo("1160.00");
    }

    private Long createUser() {
        ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                baseUrl("/api/users"),
                jsonEntity(Map.of(
                        "email", "integration@myapps.com",
                        "firstName", "Integration",
                        "lastName", "Test"
                ), null),
                JsonNode.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody().at("/data/id").asLong();
    }

    private void post(String path, Long userId, Map<String, String> body) {
        ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                baseUrl(path),
                jsonEntity(body, userId),
                JsonNode.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private JsonNode get(String path, Long userId) {
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                baseUrl(path),
                HttpMethod.GET,
                jsonEntity(null, userId),
                JsonNode.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private HttpEntity<?> jsonEntity(Object body, Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (userId != null) {
            headers.set("X-User-Id", String.valueOf(userId));
        }
        return new HttpEntity<>(body, headers);
    }

    private String baseUrl(String path) {
        return "http://localhost:" + port + path;
    }
}
