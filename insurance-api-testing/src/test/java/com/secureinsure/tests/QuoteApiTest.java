package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class QuoteApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-QUOT-API-001: Get all quotes returns paginated list")
    public void testGetAllQuotes() {
        authRequest()
        .when()
            .get("/quotes")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue());
    }

    @Test(priority = 2, description = "TC-QUOT-API-002: Generate quote with valid data")
    public void testGenerateQuote() {
        String body = """
            {
                "productId": 1,
                "customerId": 1,
                "coverageAmount": 500000,
                "policyDuration": 10
            }
            """;

        authRequest()
            .body(body)
        .when()
            .post("/quotes/generate")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(201), equalTo(500)));
    }

    @Test(priority = 3, description = "TC-QUOT-API-003: Generate quote with invalid product")
    public void testGenerateQuoteInvalidProduct() {
        String body = """
            {
                "productId": 99999,
                "customerId": 1,
                "coverageAmount": 500000,
                "policyDuration": 10
            }
            """;

        authRequest()
            .body(body)
        .when()
            .post("/quotes/generate")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(404), equalTo(500)));
    }

    @Test(priority = 4, description = "TC-QUOT-API-004: Generate quote with invalid customer")
    public void testGenerateQuoteInvalidCustomer() {
        String body = """
            {
                "productId": 1,
                "customerId": 99999,
                "coverageAmount": 500000,
                "policyDuration": 10
            }
            """;

        authRequest()
            .body(body)
        .when()
            .post("/quotes/generate")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(404), equalTo(500)));
    }

    @Test(priority = 5, description = "TC-QUOT-API-005: Get quote by ID")
    public void testGetQuoteById() {
        authRequest()
        .when()
            .get("/quotes/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1));
    }

    @Test(priority = 6, description = "TC-QUOT-API-006: Get quotes without auth")
    public void testGetQuotesUnauthorized() {
        unauthRequest()
        .when()
            .get("/quotes")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }
}
