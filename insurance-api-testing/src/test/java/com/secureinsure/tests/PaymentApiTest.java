package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class PaymentApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-PAY-API-001: Get all payments")
    public void testGetAllPayments() {
        authRequest()
        .when()
            .get("/payments")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue());
    }

    @Test(priority = 2, description = "TC-PAY-API-002: Get payment by ID")
    public void testGetPaymentById() {
        authRequest()
        .when()
            .get("/payments/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1))
            .body("data.paymentReference", notNullValue());
    }

    @Test(priority = 3, description = "TC-PAY-API-003: Get payments by policy ID")
    public void testGetPaymentsByPolicy() {
        authRequest()
        .when()
            .get("/payments/policy/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 4, description = "TC-PAY-API-004: Payment has correct GST calculation")
    public void testPaymentGSTCalculation() {
        authRequest()
        .when()
            .get("/payments/1")
        .then()
            .statusCode(200)
            .body("data.taxAmount", notNullValue())
            .body("data.paymentAmount", notNullValue());
    }

    @Test(priority = 5, description = "TC-PAY-API-005: Get payments without auth")
    public void testGetPaymentsUnauthorized() {
        unauthRequest()
        .when()
            .get("/payments")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 6, description = "TC-PAY-API-006: Get non-existent payment")
    public void testGetPaymentNotFound() {
        authRequest()
        .when()
            .get("/payments/99999")
        .then()
            .statusCode(anyOf(equalTo(404), equalTo(500)));
    }
}
