package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class PolicyApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-POL-API-001: Get all policies returns paginated list")
    public void testGetAllPolicies() {
        authRequest()
        .when()
            .get("/policies")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue())
            .body("data.totalElements", greaterThanOrEqualTo(0));
    }

    @Test(priority = 2, description = "TC-POL-API-002: Get policy by ID")
    public void testGetPolicyById() {
        authRequest()
        .when()
            .get("/policies/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1))
            .body("data.policyNumber", notNullValue())
            .body("data.status", notNullValue());
    }

    @Test(priority = 3, description = "TC-POL-API-003: Get policies for a customer")
    public void testGetPoliciesByCustomer() {
        authRequest()
        .when()
            .get("/policies/customer/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 4, description = "TC-POL-API-004: Policy has required response fields")
    public void testPolicyResponseFields() {
        authRequest()
        .when()
            .get("/policies/1")
        .then()
            .statusCode(200)
            .body("data.policyNumber", notNullValue())
            .body("data.status", notNullValue())
            .body("data.premiumAmount", notNullValue())
            .body("data.coverageAmount", notNullValue());
    }

    @Test(priority = 5, description = "TC-POL-API-005: Get non-existent policy")
    public void testGetPolicyNotFound() {
        authRequest()
        .when()
            .get("/policies/99999")
        .then()
            .statusCode(anyOf(equalTo(404), equalTo(500)));
    }

    @Test(priority = 6, description = "TC-POL-API-006: Get policies without auth")
    public void testGetPoliciesUnauthorized() {
        unauthRequest()
        .when()
            .get("/policies")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 7, description = "TC-POL-API-007: Get policies with pagination")
    public void testGetPoliciesPaginated() {
        authRequest()
            .queryParam("page", 0)
            .queryParam("size", 5)
        .when()
            .get("/policies")
        .then()
            .statusCode(200)
            .body("data.size", lessThanOrEqualTo(5));
    }
}
