package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class SecurityApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-SEC-API-001: Account lockout after 5 failed login attempts")
    public void testAccountLockout() {
        String body = "{\"email\":\"admin@cis.com\",\"password\":\"wrong-password\"}";

        for (int i = 0; i < 4; i++) {
            given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .post("/auth/login")
            .then()
                .statusCode(401)
                .body("message", containsString("attempt(s) remaining"));
        }

        given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/auth/login")
        .then()
            .statusCode(423)
            .body("message", containsString("Account locked"));
    }

    @Test(priority = 2, description = "TC-SEC-API-002: Locked account rejects correct password")
    public void testLockedAccountRejectsCorrectPassword() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\",\"password\":\"Admin@123\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(423)
            .body("message", containsString("locked"));
    }

    @Test(priority = 3, description = "TC-SEC-API-003: Security headers present in response")
    public void testSecurityHeaders() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"admin@cis.com\",\"password\":\"wrong\"}")
        .when()
            .post("/auth/login")
        .then()
            .header("X-Frame-Options", "DENY")
            .header("X-Content-Type-Options", "nosniff")
            .header("Referrer-Policy", notNullValue())
            .header("Permissions-Policy", containsString("camera=()"));
    }

    @Test(priority = 4, description = "TC-SEC-API-004: Rate limiting returns 429 on auth endpoints")
    public void testRateLimiting() {
        String body = "{\"email\":\"ratetest@cis.com\",\"password\":\"test\"}";

        boolean rateLimited = false;
        for (int i = 0; i < 15; i++) {
            int statusCode = given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .post("/auth/login")
            .then()
                .extract().statusCode();

            if (statusCode == 429) {
                rateLimited = true;
                break;
            }
        }

        org.testng.Assert.assertTrue(rateLimited,
                "Rate limiting should have triggered within 15 requests");
    }

    @Test(priority = 5, description = "TC-SEC-API-005: Protected endpoint requires authentication")
    public void testProtectedEndpointRequiresAuth() {
        given()
        .when()
            .get("/products")
        .then()
            .statusCode(401);
    }

    @Test(priority = 6, description = "TC-SEC-API-006: H2 console requires SUPER_ADMIN role")
    public void testH2ConsoleRestricted() {
        given()
        .when()
            .get("/h2-console")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 7, description = "TC-SEC-API-007: Login error does not leak user existence")
    public void testLoginErrorNoInfoLeak() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"nonexistent@cis.com\",\"password\":\"test\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(401)
            .body("message", containsString("Invalid email or password"));
    }

    @Test(priority = 8, description = "TC-SEC-API-008: JWT token required for API access")
    public void testJwtRequired() {
        given()
        .when()
            .get("/customers")
        .then()
            .statusCode(401);
    }

    @Test(priority = 9, description = "TC-SEC-API-009: Invalid JWT token returns 401")
    public void testInvalidJwt() {
        given()
            .header("Authorization", "Bearer invalid.jwt.token")
        .when()
            .get("/customers")
        .then()
            .statusCode(401);
    }

    @Test(priority = 10, description = "TC-SEC-API-010: Too many requests response is valid JSON")
    public void testRateLimitResponseFormat() {
        String body = "{\"email\":\"formattest@cis.com\",\"password\":\"test\"}";

        for (int i = 0; i < 15; i++) {
            var response = given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .post("/auth/login")
            .then()
                .extract();

            if (response.statusCode() == 429) {
                response.then()
                    .contentType(ContentType.JSON)
                    .body("success", equalTo(false))
                    .body("message", containsString("Too many requests"));
                return;
            }
        }
    }
}
