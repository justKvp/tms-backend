package org.acme;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.fixture.DBFixture;
import org.acme.dto.tag.TaskTagRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
@QuarkusTestResource(DBFixture.class)
class TaskTagsTest {

    @Test
    @DisplayName("POST /api/task-tags - create new task-tag")
    void testCreateTaskTag() {
        // Task 2, Tag 3 → должно существовать
        TaskTagRequestDTO dto = new TaskTagRequestDTO(2L, 3L);
        given()
                .contentType("application/json")
                .body(dto)
                .when()
                .post("/api/task-tags")
                .then()
                .statusCode(201)
                .body("taskId", is(2))
                .body("tagId", is(3));
    }

    @Test
    @DisplayName("POST /api/task-tags - conflict existing task-tag")
    void testCreateDuplicateTaskTag() {
        // Task 1, Tag 1 уже есть в БД
        TaskTagRequestDTO dto = new TaskTagRequestDTO(1L, 1L);
        given()
                .contentType("application/json")
                .body(dto)
                .when()
                .post("/api/task-tags")
                .then()
                .statusCode(409); // TaskTag already exists
    }

    @Test
    @DisplayName("POST /api/task-tags - bad request for non-existing task/tag")
    void testCreateTaskTagBadRequest() {
        // Task 999, Tag 999 не существует
        TaskTagRequestDTO dto = new TaskTagRequestDTO(999L, 999L);
        given()
                .contentType("application/json")
                .body(dto)
                .when()
                .post("/api/task-tags")
                .then()
                .statusCode(400); // Task or Tag not found
    }

    @Test
    @DisplayName("GET /api/task-tags - list all")
    void testListTaskTags() {
        given()
                .when()
                .get("/api/task-tags")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(3)); // минимум 3 записей по скрипту
    }

    @Test
    @DisplayName("DELETE /api/task-tags/{id} - delete existing")
    void testDeleteTaskTag() {
        given()
                .when()
                .delete("/api/task-tags/3")
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("DELETE /api/task-tags/{id} - idempotent delete non-existing")
    void testDeleteTaskTagNotFound() {
        given()
                .when()
                .delete("/api/task-tags/9999")
                .then()
                .statusCode(204); // идемпотентный DELETE
    }
}
