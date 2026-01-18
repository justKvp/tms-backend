package org.acme;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.fixture.DBFixture;
import org.acme.dto.task.TaskRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@QuarkusTestResource(DBFixture.class)
class TasksTest {

    @Test
    @DisplayName("GET /api/tasks - list tasks")
    void testListTasks() {
        given()
                .when().get("/api/tasks")
                .then()
                .statusCode(200)
                .body("$", hasSize(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("POST /api/tasks - create task")
    void testCreateTask() {
        TaskRequestDTO dto = new TaskRequestDTO(
                "New Task",
                "Task description",
                "new",
                "medium",
                1L,
                1L,
                Instant.now().plusSeconds(3600 * 24 * 3) // 3 дня
        );

        given()
                .contentType("application/json")
                .body(dto)
                .when().post("/api/tasks")
                .then()
                .statusCode(201)
                .body("title", is("New Task"));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} - exists")
    void testGetTaskById() {
        given()
                .when().get("/api/tasks/1")
                .then()
                .statusCode(200)
                .body("id", is(1));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} - not found")
    void testGetTaskNotFound() {
        given()
                .when().get("/api/tasks/999999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("PUT /api/tasks/{id} - update task")
    void testUpdateTask() {
        TaskRequestDTO dto = new TaskRequestDTO(
                "Updated Task",
                "Updated description",
                "in_progress",
                "high",
                1L,
                1L,
                Instant.now().plusSeconds(3600 * 24 * 5)
        );

        given()
                .contentType("application/json")
                .body(dto)
                .when().put("/api/tasks/1")
                .then()
                .statusCode(200)
                .body("title", is("Updated Task"));
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} - success/idempotent")
    void testDeleteTask() {
        given()
                .when().delete("/api/tasks/1")
                .then()
                .statusCode(204);

        // Идемпотентная проверка
        given()
                .when().delete("/api/tasks/1")
                .then()
                .statusCode(204);
    }
}
