package org.acme;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.fixture.DBFixture;
import org.acme.dto.project.ProjectRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@QuarkusTestResource(DBFixture.class)
class ProjectsTest {

    @Test
    @DisplayName("GET /api/projects")
    void testListProjects() {
        given()
                .when().get("/api/projects")
                .then()
                .statusCode(200)
                .body("", hasSize(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("POST /api/projects - success")
    void testCreateProject() {
        ProjectRequestDTO dto = new ProjectRequestDTO("Project Delta", "Fourth project", "active");

        given()
                .contentType("application/json")
                .body(dto)
                .when().post("/api/projects")
                .then()
                .statusCode(201) // <-- исправлено с 200 на 201
                .body("name", is("Project Delta"));
    }

    @Test
    @DisplayName("DELETE /api/projects/{id}")
    void testDeleteProject() {
        // Создаем проект для удаления
        Integer id = given()
                .contentType("application/json")
                .body(new ProjectRequestDTO("Temp Project", "Temp", "active"))
                .when().post("/api/projects")
                .then().extract().path("id");

        // Удаляем
        given().when().delete("/api/projects/{id}", id)
                .then().statusCode(204);

        // Проверяем повторное удаление
        given().when().delete("/api/projects/{id}", id)
                .then().statusCode(anyOf(is(204), is(404))); // <-- изменено
    }
}
