package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class CustomerApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-CUST-API-001: Get all customers returns paginated list")
    public void testGetAllCustomers() {
        authRequest()
        .when()
            .get("/customers")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue())
            .body("data.totalElements", greaterThanOrEqualTo(0))
            .body("data.totalPages", greaterThanOrEqualTo(0));
    }

    @Test(priority = 2, description = "TC-CUST-API-002: Get all customers with pagination params")
    public void testGetCustomersPaginated() {
        authRequest()
            .queryParam("page", 0)
            .queryParam("size", 5)
        .when()
            .get("/customers")
        .then()
            .statusCode(200)
            .body("data.size", lessThanOrEqualTo(5))
            .body("data.number", equalTo(0));
    }

    @Test(priority = 3, description = "TC-CUST-API-003: Create new customer with valid data")
    public void testCreateCustomer() {
        long ts = System.currentTimeMillis() % 10000000;
        String body = """
            {
                "firstName": "Rahul",
                "lastName": "Sharma",
                "email": "rahul.test%d@example.com",
                "mobileNumber": "%010d",
                "dateOfBirth": "1990-05-15",
                "gender": "MALE"
            }
            """.formatted(ts, ts);

        authRequest()
            .body(body)
        .when()
            .post("/customers")
        .then()
            .statusCode(anyOf(equalTo(200), equalTo(201)))
            .body("success", equalTo(true))
            .body("data.firstName", equalTo("Rahul"))
            .body("data.lastName", equalTo("Sharma"))
            .body("data.id", notNullValue());
    }

    @Test(priority = 4, description = "TC-CUST-API-004: Get customer by ID")
    public void testGetCustomerById() {
        authRequest()
        .when()
            .get("/customers/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.id", equalTo(1))
            .body("data.firstName", notNullValue())
            .body("data.email", notNullValue());
    }

    @Test(priority = 5, description = "TC-CUST-API-005: Get non-existent customer returns 404")
    public void testGetCustomerNotFound() {
        authRequest()
        .when()
            .get("/customers/99999")
        .then()
            .statusCode(anyOf(equalTo(404), equalTo(500)));
    }

    @Test(priority = 6, description = "TC-CUST-API-006: Create customer with missing required fields")
    public void testCreateCustomerMissingFields() {
        authRequest()
            .body("{\"firstName\": \"Test\"}")
        .when()
            .post("/customers")
        .then()
            .statusCode(anyOf(equalTo(400), equalTo(500)));
    }

    @Test(priority = 7, description = "TC-CUST-API-007: Get customers without authentication")
    public void testGetCustomersUnauthorized() {
        unauthRequest()
        .when()
            .get("/customers")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 8, description = "TC-CUST-API-008: Customer response has expected fields")
    public void testCustomerResponseFields() {
        authRequest()
        .when()
            .get("/customers/1")
        .then()
            .statusCode(200)
            .body("data.id", notNullValue())
            .body("data.firstName", notNullValue())
            .body("data.lastName", notNullValue())
            .body("data.email", notNullValue());
    }
}
