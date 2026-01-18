package org.acme;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.dto.tag.TagRequestDTO;
import org.acme.fixture.DBFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@QuarkusTestResource(DBFixture.class)
class TagsTest {

    @Test
    @DisplayName("GET /api/tags - list tags")
    void testListTags() {
        given()
                .when().get("/api/tags")
                .then()
                .statusCode(200)
                .body("$", hasSize(greaterThanOrEqualTo(3)));
    }

    @Test
    @DisplayName("POST /api/tags - create tag")
    void testCreateTag() {
        TagRequestDTO dto = new TagRequestDTO("urgent-new");

        given()
                .contentType("application/json")
                .body(dto)
                .when().post("/api/tags")
                .then()
                .statusCode(201)
                .body("name", is("urgent-new"));
    }

    @Test
    @DisplayName("GET /api/tags/{id} - exists")
    void testGetTagById() {
        given()
                .when().get("/api/tags/1")
                .then()
                .statusCode(200)
                .body("id", is(1));
    }

    @Test
    @DisplayName("DELETE /api/tags/{id} - idempotent")
    void testDeleteTag() {
        given()
                .when().delete("/api/tags/2")
                .then()
                .statusCode(204);

        // Проверка идемпотентности
        given()
                .when().delete("/api/tags/2")
                .then()
                .statusCode(204);
    }
}
