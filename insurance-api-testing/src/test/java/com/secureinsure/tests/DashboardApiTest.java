package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class DashboardApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-DASH-API-001: Get admin dashboard stats")
    public void testGetAdminDashboardStats() {
        authRequest()
        .when()
            .get("/dashboard/admin")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.totalCustomers", greaterThanOrEqualTo(0))
            .body("data.activePolicies", greaterThanOrEqualTo(0))
            .body("data.totalQuotes", greaterThanOrEqualTo(0));
    }

    @Test(priority = 2, description = "TC-DASH-API-002: Dashboard stats have all expected fields")
    public void testDashboardStatsFields() {
        authRequest()
        .when()
            .get("/dashboard/admin")
        .then()
            .statusCode(200)
            .body("data.totalCustomers", notNullValue())
            .body("data.activePolicies", notNullValue())
            .body("data.pendingApplications", notNullValue())
            .body("data.pendingClaims", notNullValue())
            .body("data.totalPremiumCollected", notNullValue())
            .body("data.totalClaimSettled", notNullValue())
            .body("data.totalQuotes", notNullValue());
    }

    @Test(priority = 3, description = "TC-DASH-API-003: Dashboard unauthorized without token")
    public void testDashboardUnauthorized() {
        unauthRequest()
        .when()
            .get("/dashboard/admin")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 4, description = "TC-DASH-API-004: Customer dashboard stats")
    public void testCustomerDashboardStats() {
        authRequest()
        .when()
            .get("/dashboard/customer/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }
}
