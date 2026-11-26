package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AuthApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-AUTH-API-001: Successful admin login returns JWT token")
    public void testValidLogin() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\",\"password\":\"Admin@123\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.token", notNullValue())
            .body("data.email", equalTo("admin@cis.com"))
            .body("data.role", equalTo("ADMIN"));
    }

    @Test(priority = 2, description = "TC-AUTH-API-002: Invalid password returns 401")
    public void testInvalidPassword() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\",\"password\":\"wrongpassword\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(401);
    }

    @Test(priority = 3, description = "TC-AUTH-API-003: Non-existent user returns 401")
    public void testNonExistentUser() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"nobody@test.com\",\"password\":\"Test@123\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(401);
    }

    @Test(priority = 4, description = "TC-AUTH-API-004: Missing email field")
    public void testMissingEmail() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"password\":\"Admin@123\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(401)));
    }

    @Test(priority = 5, description = "TC-AUTH-API-005: Missing password field")
    public void testMissingPassword() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(401)));
    }

    @Test(priority = 6, description = "TC-AUTH-API-006: Empty request body")
    public void testEmptyBody() {
        given()
            .contentType(ContentType.JSON)
            .body("{}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(401)));
    }

    @Test(priority = 7, description = "TC-AUTH-API-007: Access protected endpoint without token")
    public void testProtectedEndpointNoToken() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/customers")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 8, description = "TC-AUTH-API-008: Access protected endpoint with invalid token")
    public void testProtectedEndpointInvalidToken() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer invalidtoken123xyz")
        .when()
            .get("/customers")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 9, description = "TC-AUTH-API-009: Access with valid token succeeds")
    public void testProtectedEndpointValidToken() {
        authRequest()
        .when()
            .get("/customers")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 10, description = "TC-AUTH-API-010: Token contains correct role info")
    public void testTokenRoleInfo() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\",\"password\":\"Admin@123\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .body("data.role", equalTo("ADMIN"))
            .body("data.email", equalTo("admin@cis.com"))
            .body("data.firstName", notNullValue());
    }
}
