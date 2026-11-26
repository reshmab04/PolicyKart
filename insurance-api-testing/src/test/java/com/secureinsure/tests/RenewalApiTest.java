package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class RenewalApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-REN-API-001: Get all renewals")
    public void testGetAllRenewals() {
        authRequest()
        .when()
            .get("/renewals")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue());
    }

    @Test(priority = 2, description = "TC-REN-API-002: Get renewal by ID")
    public void testGetRenewalById() {
        authRequest()
        .when()
            .get("/renewals/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1));
    }

    @Test(priority = 3, description = "TC-REN-API-003: Get renewals by customer")
    public void testGetRenewalsByCustomer() {
        authRequest()
        .when()
            .get("/renewals/customer/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 4, description = "TC-REN-API-004: Renewal has pricing fields")
    public void testRenewalPricingFields() {
        authRequest()
        .when()
            .get("/renewals/1")
        .then()
            .statusCode(200)
            .body("data.previousPremium", notNullValue())
            .body("data.renewalPremium", notNullValue());
    }

    @Test(priority = 5, description = "TC-REN-API-005: Get renewals without auth")
    public void testGetRenewalsUnauthorized() {
        unauthRequest()
        .when()
            .get("/renewals")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }
}
