package org.acme;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.fixture.DBFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@QuarkusTestResource(DBFixture.class)
class UsersTest {

    private static final long NON_EXISTENT_ID = 999_999L;

    // ===================== GET /api/users =====================
    @Test
    @DisplayName("List all users")
    void testListUsers() {
        given()
                .when().get("/api/users")
                .then()
                .statusCode(200)
                .body("", not(empty()))
                .body("size()", greaterThanOrEqualTo(2)); // учитываем фикстуру
    }

    // ===================== GET /api/users/{id} =====================
    @Test
    @DisplayName("Get user by ID - exists")
    void testGetUser() {
        given()
                .when().get("/api/users/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("username", notNullValue());
    }

    @Test
    @DisplayName("Get user by ID - not found")
    void testGetUserNotFound() {
        given()
                .when().get("/api/users/" + NON_EXISTENT_ID)
                .then()
                .statusCode(404)
                .body("error", containsString("Entry with ID [" + NON_EXISTENT_ID + "] not found"));
    }

    // ===================== POST /api/users =====================
    @Test
    @DisplayName("Create user - success")
    void testCreateUser() {
        Map<String, Object> payload = Map.of(
                "username", "newuser",
                "email", "newuser@example.com",
                "password", "password123",
                "fullName", "New User",
                "role", "user"
        );

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/api/users")
                .then()
                .statusCode(201)
                .body("username", is("newuser"))
                .body("email", is("newuser@example.com"))
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Create user - BadRequest")
    void testCreateUserBadRequest() {
        given()
                .contentType("application/json")
                .body(Map.of())
                .when().post("/api/users")
                .then()
                .statusCode(400);
    }

    // ===================== PUT /api/users/{id} =====================
    @Test
    @DisplayName("Update user - success")
    void testUpdateUser() {
        Map<String, Object> payload = Map.of(
                "username", "updateduser",
                "email", "updated@example.com",
                "password", "newpass",
                "fullName", "Updated User",
                "role", "admin"
        );

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/api/users/1")
                .then()
                .statusCode(200)
                .body("username", is("updateduser"))
                .body("email", is("updated@example.com"))
                .body("role", is("admin"));
    }

    @Test
    @DisplayName("Update user - NotFound")
    void testUpdateUserNotFound() {
        Map<String, Object> payload = Map.of(
                "username", "x",
                "email", "x@example.com",
                "password", "x",
                "fullName", "X",
                "role", "user"
        );

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/api/users/" + NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // ===================== DELETE /api/users/{id} =====================
    @Test
    @DisplayName("Delete user - success")
    void testDeleteUser() {
        // создаем тестового пользователя
        Map<String, Object> payload = Map.of(
                "username", "tobedeleted",
                "email", "delete@example.com",
                "password", "pass",
                "fullName", "To Be Deleted",
                "role", "user"
        );

        int id = given()
                .contentType("application/json")
                .body(payload)
                .when().post("/api/users")
                .then()
                .statusCode(201)
                .extract().path("id");

        // удаляем его
        given()
                .when().delete("/api/users/" + id)
                .then()
                .statusCode(204);

        // проверяем, что не найден
        given()
                .when().get("/api/users/" + id)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Delete user - non-existent")
    void testDeleteUserNotFound() {
        given()
                .when().delete("/api/users/" + NON_EXISTENT_ID)
                .then()
                .statusCode(204); // Panache возвращает false → no content
    }
}
