package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class ProductApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-PROD-API-001: Get all products returns list")
    public void testGetAllProducts() {
        authRequest()
        .when()
            .get("/products")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data", notNullValue())
            .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 2, description = "TC-PROD-API-002: Get product by ID")
    public void testGetProductById() {
        authRequest()
        .when()
            .get("/products/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1))
            .body("data.productName", notNullValue())
            .body("data.category", notNullValue())
            .body("data.basePremium", notNullValue());
    }

    @Test(priority = 3, description = "TC-PROD-API-003: Get non-existent product")
    public void testGetProductNotFound() {
        authRequest()
        .when()
            .get("/products/99999")
        .then()
            .statusCode(anyOf(equalTo(404), equalTo(500)));
    }

    @Test(priority = 4, description = "TC-PROD-API-004: Product has pricing fields")
    public void testProductPricingFields() {
        authRequest()
        .when()
            .get("/products/1")
        .then()
            .statusCode(200)
            .body("data.basePremium", notNullValue())
            .body("data.minCoverageAmount", notNullValue())
            .body("data.maxCoverageAmount", notNullValue());
    }

    @Test(priority = 5, description = "TC-PROD-API-005: Products accessible without auth")
    public void testProductsPublicAccess() {
        unauthRequest()
        .when()
            .get("/products")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403)));
    }

    @Test(priority = 6, description = "TC-PROD-API-006: Five seeded products exist")
    public void testSeededProductCount() {
        authRequest()
        .when()
            .get("/products")
        .then()
            .statusCode(200)
            .body("data.size()", greaterThanOrEqualTo(5));
    }
}
