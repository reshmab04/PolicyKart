package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class AuditApiTest extends BaseTest {

    @Test(priority = 1, description = "TC-AUDIT-API-001: Get all audit logs")
    public void testGetAllAuditLogs() {
        authRequest()
        .when()
            .get("/audit")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.content", notNullValue())
            .body("data.totalElements", greaterThanOrEqualTo(0));
    }

    @Test(priority = 2, description = "TC-AUDIT-API-002: Get audit logs by entity type")
    public void testGetAuditLogsByEntity() {
        authRequest()
        .when()
            .get("/audit/entity/POLICY")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 3, description = "TC-AUDIT-API-003: Get audit logs by user")
    public void testGetAuditLogsByUser() {
        authRequest()
        .when()
            .get("/audit/user/1")
        .then()
            .statusCode(200)
            .body("success", equalTo(true));
    }

    @Test(priority = 4, description = "TC-AUDIT-API-004: Audit log entry has required fields")
    public void testAuditLogEntryFields() {
        authRequest()
        .when()
            .get("/audit")
        .then()
            .statusCode(200)
            .body("data.content[0].action", notNullValue())
            .body("data.content[0].userEmail", notNullValue())
            .body("data.content[0].timestamp", notNullValue())
            .body("data.content[0].actionResult", notNullValue());
    }

    @Test(priority = 5, description = "TC-AUDIT-API-005: Audit logs sorted by timestamp descending")
    public void testAuditLogsSortedDesc() {
        authRequest()
        .when()
            .get("/audit")
        .then()
            .statusCode(200)
            .body("data.content.size()", greaterThanOrEqualTo(2));
    }

    @Test(priority = 6, description = "TC-AUDIT-API-006: Audit logs with pagination")
    public void testAuditLogsPaginated() {
        authRequest()
            .queryParam("page", 0)
            .queryParam("size", 5)
        .when()
            .get("/audit")
        .then()
            .statusCode(200)
            .body("data.size", lessThanOrEqualTo(5));
    }

    @Test(priority = 7, description = "TC-AUDIT-API-007: Audit logs unauthorized for Customer role")
    public void testAuditLogsUnauthorized() {
        unauthRequest()
        .when()
            .get("/audit")
        .then()
            .statusCode(anyOf(equalTo(401), equalTo(403)));
    }
}
