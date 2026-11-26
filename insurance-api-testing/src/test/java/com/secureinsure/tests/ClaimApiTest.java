package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class ClaimApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-CLM-API-001: Get all claims returns paginated list")
    public void testGetAllClaims() {
        authRequest()
        .when()
            .get("/claims")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue());
    }

    @Test(priority = 2, description = "TC-CLM-API-002: Get claim by ID")
    public void testGetClaimById() {
        authRequest()
        .when()
            .get("/claims/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1))
            .body("data.claimNumber", notNullValue())
            .body("data.status", notNullValue());
    }

    @Test(priority = 3, description = "TC-CLM-API-003: Get claims by customer ID")
    public void testGetClaimsByCustomer() {
        authRequest()
        .when()
            .get("/claims/customer/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 4, description = "TC-CLM-API-004: Get claims by policy ID")
    public void testGetClaimsByPolicy() {
        authRequest()
        .when()
            .get("/claims/policy/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 5, description = "TC-CLM-API-005: Get claims queue")
    public void testGetClaimsQueue() {
        authRequest()
        .when()
            .get("/claims/queue")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 6, description = "TC-CLM-API-006: Claim has expected response fields")
    public void testClaimResponseFields() {
        authRequest()
        .when()
            .get("/claims/1")
        .then()
            .statusCode(200)
            .body("data.claimNumber", notNullValue())
            .body("data.status", notNullValue())
            .body("data.claimType", notNullValue())
            .body("data.requestedAmount", notNullValue());
    }

    @Test(priority = 7, description = "TC-CLM-API-007: Get non-existent claim")
    public void testGetClaimNotFound() {
        authRequest()
        .when()
            .get("/claims/99999")
        .then()
            .statusCode(anyOf(equalTo(404), equalTo(500)));
    }

    @Test(priority = 8, description = "TC-CLM-API-008: Get claims without auth")
    public void testGetClaimsUnauthorized() {
        unauthRequest()
        .when()
            .get("/claims")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }
}
