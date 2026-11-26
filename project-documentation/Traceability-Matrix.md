# Requirements Traceability Matrix

**Project**: SecureInsure — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026

---

## 1. Overview

This matrix maps each functional requirement to its corresponding test cases across all testing layers (manual, API automation, UI automation) to ensure complete coverage.

**Legend**:
- **TC-xxx**: Manual test case ID
- **API**: REST Assured automated test
- **UI**: Selenium automated test
- **PM**: Postman collection request

---

## 2. Authentication Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| AUTH-01 | User can login with valid credentials | TC-AUTH-001 to 003 | AuthApiTest.testValidLogin | LoginTest.testValidAdminLogin | Auth > Login |
| AUTH-02 | Invalid credentials show error | TC-AUTH-004 to 006 | AuthApiTest.testInvalidCredentials | LoginTest.testInvalidPassword | — |
| AUTH-03 | JWT token issued on login | TC-AUTH-007 | AuthApiTest.testTokenStructure | — | Auth > Login (Tests) |
| AUTH-04 | Protected endpoints require auth | TC-AUTH-008 to 010 | AuthApiTest.testProtectedEndpoint | — | — |
| AUTH-05 | Role-based access control | TC-AUTH-011 to 015 | AuthApiTest.testTokenRoleInfo | — | — |
| AUTH-06 | Empty fields validation | TC-AUTH-016 to 018 | AuthApiTest.testMissingFields | LoginTest.testEmptyFieldsValidation | — |
| AUTH-07 | Login page displays correctly | TC-AUTH-019 to 021 | — | LoginTest.testLoginPageDisplayed | — |
| AUTH-08 | Sign In button state | TC-AUTH-022 | — | LoginTest.testSignInButtonPresent | — |
| AUTH-09 | XSS/SQL injection prevention | TC-AUTH-023 to 025 | — | — | — |

---

## 3. Customer Management Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| CUST-01 | List all customers (paginated) | TC-CUST-001 to 003 | CustomerApiTest.testGetAllCustomers | CustomerTest.testCustomerTableHasData | Customers > List |
| CUST-02 | Register new customer | TC-CUST-004 to 008 | CustomerApiTest.testCreateCustomer | CustomerTest.testRegisterButtonDisplayed | Customers > Create |
| CUST-03 | View customer details | TC-CUST-009 to 011 | CustomerApiTest.testGetCustomerById | — | Customers > Get by ID |
| CUST-04 | Update customer | TC-CUST-012 to 014 | CustomerApiTest.testUpdateCustomer | — | Customers > Update |
| CUST-05 | Customer validation (email, phone) | TC-CUST-015 to 019 | CustomerApiTest.testValidation | — | — |
| CUST-06 | Customer table headers | TC-CUST-020 | — | CustomerTest.testCustomerTableHeaders | — |
| CUST-07 | Customer search | TC-CUST-021 to 023 | — | — | — |
| CUST-08 | Customer pagination | TC-CUST-024 to 025 | CustomerApiTest.testPagination | CustomerTest.testPaginationPresent | — |

---

## 4. Product Catalog Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| PROD-01 | List all products | TC-PROD-001 to 003 | ProductApiTest.testGetAllProducts | ProductCatalogTest.testProductCardsDisplayed | Products > List |
| PROD-02 | View product details | TC-PROD-004 to 006 | ProductApiTest.testGetProductById | ProductCatalogTest.testProductNamesVisible | Products > Get by ID |
| PROD-03 | Product pricing fields | TC-PROD-007 to 009 | ProductApiTest.testPricingFields | — | — |
| PROD-04 | Product catalog page | TC-PROD-010 to 012 | — | ProductCatalogTest.testProductCatalogDisplayed | — |
| PROD-05 | Product types (5 insurance types) | TC-PROD-013 to 015 | — | — | — |

---

## 5. Quote Generation Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| QUOT-01 | Generate quote with premium calc | TC-QUOT-001 to 005 | QuoteApiTest.testGenerateQuote | — | Quotes > Generate |
| QUOT-02 | Quote list view | TC-QUOT-006 to 008 | QuoteApiTest.testGetAllQuotes | — | Quotes > List |
| QUOT-03 | Invalid product/customer handling | TC-QUOT-009 to 012 | QuoteApiTest.testInvalidProduct/Customer | — | — |
| QUOT-04 | Premium breakdown display | TC-QUOT-013 to 016 | QuoteApiTest.testPremiumFields | — | — |
| QUOT-05 | Quote wizard (multi-step form) | TC-QUOT-017 to 020 | — | — | — |

---

## 6. Applications Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| APP-01 | Submit application from quote | TC-APP-001 to 005 | — | — | Applications > Submit |
| APP-02 | Application list view | TC-APP-006 to 008 | — | — | Applications > List |
| APP-03 | Automated risk scoring | TC-APP-009 to 013 | — | — | — |
| APP-04 | Application detail view | TC-APP-014 to 016 | — | — | Applications > Get by ID |
| APP-05 | Application status tracking | TC-APP-017 to 020 | — | — | — |

---

## 7. Underwriting Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| UW-01 | Underwriting review queue | TC-UW-001 to 005 | — | — | Underwriting > Queue |
| UW-02 | Manual review workflow | TC-UW-006 to 010 | — | — | — |
| UW-03 | Approve/reject decisions | TC-UW-011 to 015 | — | — | Underwriting > Review |
| UW-04 | Document request | TC-UW-016 to 018 | — | — | — |
| UW-05 | Risk assessment display | TC-UW-019 to 020 | — | — | — |

---

## 8. Policy Administration Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| POL-01 | Policy list view (paginated) | TC-POL-001 to 004 | PolicyApiTest.testGetAllPolicies | PolicyTest.testPolicyTableLoads | Policies > List |
| POL-02 | Policy detail view | TC-POL-005 to 008 | PolicyApiTest.testGetPolicyById | — | Policies > Get by ID |
| POL-03 | Policy status badges | TC-POL-009 to 012 | PolicyApiTest.testPolicyStatus | PolicyTest.testPolicyStatusBadges | — |
| POL-04 | Policies by customer | TC-POL-013 to 015 | PolicyApiTest.testPoliciesByCustomer | — | Policies > By Customer |
| POL-05 | Pay Now flow | TC-POL-016 to 019 | — | — | — |
| POL-06 | Policy lifecycle | TC-POL-020 to 022 | — | — | — |
| POL-07 | Policy pagination | TC-POL-023 to 025 | PolicyApiTest.testPagination | PolicyTest.testPolicyPagination | — |

---

## 9. Payments Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| PAY-01 | Payment list view | TC-PAY-001 to 004 | PaymentApiTest.testGetAllPayments | PaymentTest.testPaymentTableLoads | Payments > List |
| PAY-02 | Payment detail view | TC-PAY-005 to 007 | PaymentApiTest.testGetPaymentById | — | Payments > Get by ID |
| PAY-03 | GST calculation | TC-PAY-008 to 011 | PaymentApiTest.testGSTCalculation | — | — |
| PAY-04 | Mock payment gateway | TC-PAY-012 to 015 | — | — | Payments > Process |
| PAY-05 | Payments by policy | TC-PAY-016 to 018 | PaymentApiTest.testPaymentsByPolicy | — | — |
| PAY-06 | Payment status badges | TC-PAY-019 to 020 | — | PaymentTest.testPaymentPageDisplayed | — |

---

## 10. Renewals Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| REN-01 | Renewal list view | TC-REN-001 to 004 | RenewalApiTest.testGetAllRenewals | RenewalTest.testRenewalTableLoads | Renewals > List |
| REN-02 | Renewal detail view | TC-REN-005 to 007 | RenewalApiTest.testGetRenewalById | — | — |
| REN-03 | Renewal pricing | TC-REN-008 to 011 | RenewalApiTest.testPricingFields | — | — |
| REN-04 | Confirm/decline renewal | TC-REN-012 to 015 | — | — | Renewals > Confirm |
| REN-05 | Renewal offer generation | TC-REN-016 to 020 | — | — | — |

---

## 11. Claims Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| CLM-01 | Claims list view (paginated) | TC-CLM-001 to 004 | ClaimApiTest.testGetAllClaims | ClaimTest.testClaimsTableLoads | Claims > List |
| CLM-02 | Claim detail view | TC-CLM-005 to 008 | ClaimApiTest.testGetClaimById | — | Claims > Get by ID |
| CLM-03 | File new claim | TC-CLM-009 to 014 | — | ClaimTest.testFileClaimButtonDisplayed | Claims > Submit |
| CLM-04 | Claims officer queue | TC-CLM-015 to 018 | ClaimApiTest.testGetClaimsQueue | — | — |
| CLM-05 | Claims by customer/policy | TC-CLM-019 to 022 | ClaimApiTest.testByCustomer/ByPolicy | — | — |
| CLM-06 | Investigation workflow | TC-CLM-023 to 026 | — | — | Claims > Update Status |
| CLM-07 | Settlement process | TC-CLM-027 to 030 | — | — | — |

---

## 12. Notifications Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| NOTIF-01 | Notification page display | TC-NOTIF-001 to 003 | — | NotificationTest.testNotificationPageDisplayed | Notifications > List |
| NOTIF-02 | All/Unread tabs | TC-NOTIF-004 to 007 | — | NotificationTest.testAllTab/UnreadTab | — |
| NOTIF-03 | Mark All Read | TC-NOTIF-008 to 010 | — | NotificationTest.testMarkAllReadButton | Notifications > Mark Read |
| NOTIF-04 | Notification type badges | TC-NOTIF-011 to 013 | — | — | — |
| NOTIF-05 | Tab switching | TC-NOTIF-014 to 015 | — | NotificationTest.testClickUnreadTab | — |

---

## 13. Audit Log Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| AUDIT-01 | Audit log list (paginated) | TC-AUDIT-001 to 004 | AuditApiTest.testGetAllAuditEntries | AuditLogTest.testAuditLogTableHasEntries | Audit > List |
| AUDIT-02 | Filter by entity type | TC-AUDIT-005 to 008 | AuditApiTest.testFilterByEntity | AuditLogTest.testEntityFilterPresent | Audit > By Entity |
| AUDIT-03 | Filter by user | TC-AUDIT-009 to 011 | AuditApiTest.testFilterByUser | — | — |
| AUDIT-04 | Action badges | TC-AUDIT-012 to 014 | — | AuditLogTest.testActionBadgesDisplayed | — |
| AUDIT-05 | Expandable detail rows | TC-AUDIT-015 to 017 | — | — | — |
| AUDIT-06 | Pagination | TC-AUDIT-018 to 020 | AuditApiTest.testPagination | AuditLogTest.testAuditLogPagination | — |

---

## 14. Dashboards Module

| Req ID | Requirement | Manual TCs | API Tests | UI Tests | Postman |
|--------|------------|------------|-----------|----------|---------|
| DASH-01 | Admin dashboard stats | TC-DASH-001 to 004 | DashboardApiTest.testAdminStats | DashboardTest.testStatCardsDisplayed | Dashboard > Admin |
| DASH-02 | Dashboard stat cards | TC-DASH-005 to 008 | DashboardApiTest.testStatFields | DashboardTest.testStatCardsDisplayed | — |
| DASH-03 | Recent activity section | TC-DASH-009 to 011 | — | DashboardTest.testRecentActivitySection | — |
| DASH-04 | Customer dashboard | TC-DASH-012 to 013 | DashboardApiTest.testCustomerStats | — | — |
| DASH-05 | Sidebar navigation | TC-DASH-014 to 015 | — | DashboardTest.testSidebarNavigation | — |

---

## 15. End-to-End Flows

| Req ID | Flow | Manual TCs | Automated Coverage |
|--------|------|------------|-------------------|
| E2E-01 | Login → Dashboard → Navigate all modules | TC-E2E-001 to 003 | NavigationTest (8 tests) |
| E2E-02 | Customer Registration → Quote → Application | TC-E2E-004 to 007 | Partial (API: Auth + Customer + Quote) |
| E2E-03 | Application → Underwriting → Policy | TC-E2E-008 to 011 | Manual only |
| E2E-04 | Policy → Payment → Active Policy | TC-E2E-012 to 014 | Partial (API: Policy + Payment) |
| E2E-05 | Policy → Claim → Investigation → Settlement | TC-E2E-015 to 018 | Partial (API: Claim list/detail) |
| E2E-06 | Policy → Renewal → Confirm | TC-E2E-019 to 020 | Partial (API: Renewal list) |

---

## 16. Security Module (Phase 3)

| Req ID | Requirement | Manual TCs | API Tests | Unit Tests | Postman |
|--------|------------|------------|-----------|-----------|---------|
| SEC-01 | Account lockout after 5 failed attempts | TC-SEC-001 to 006 | SecurityApiTest.testAccountLockout, testLockedAccountRejectsCorrectPassword | AuthServiceTest (6 login tests) | — |
| SEC-02 | Rate limiting (10/min auth, 60/min general) | TC-SEC-007 to 011 | SecurityApiTest.testRateLimiting, testRateLimitResponseFormat | — | — |
| SEC-03 | Security headers in responses | TC-SEC-012 to 016 | SecurityApiTest.testSecurityHeaders | AuthControllerIntegrationTest.securityHeadersPresent | — |
| SEC-04 | IDOR prevention (ownership-based access) | TC-SEC-017 to 022 | SecurityApiTest.testProtectedEndpointRequiresAuth | — | — |
| SEC-05 | Environment variable externalization | TC-SEC-023 to 025 | — | JwtTokenProviderTest.randomKeyWhenSecretBlank | — |
| SEC-06 | H2 console restricted to SUPER_ADMIN | TC-SEC-026 | SecurityApiTest.testH2ConsoleRestricted | — | — |
| SEC-07 | File upload validation | TC-SEC-027 to 030 | — | FileUploadValidatorTest (17 tests) | — |
| SEC-08 | JWT token validation | — | SecurityApiTest.testInvalidJwt, testJwtRequired | JwtTokenProviderTest (8 tests) | — |
| SEC-09 | Login error no info leak | — | SecurityApiTest.testLoginErrorNoInfoLeak | AuthServiceTest.loginNonExistentUser | — |

---

## 17. Coverage Summary

| Module | Requirements | Manual | API | UI | Postman | Coverage |
|--------|-------------|--------|-----|-----|---------|----------|
| Authentication | 9 | 9/9 | 7/9 | 4/9 | 1/9 | 100% (manual) |
| Customer Mgmt | 8 | 8/8 | 6/8 | 4/8 | 4/8 | 100% (manual) |
| Product Catalog | 5 | 5/5 | 3/5 | 3/5 | 2/5 | 100% (manual) |
| Quote Generation | 5 | 5/5 | 4/5 | 0/5 | 2/5 | 100% (manual) |
| Applications | 5 | 5/5 | 0/5 | 0/5 | 3/5 | 100% (manual) |
| Underwriting | 5 | 5/5 | 0/5 | 0/5 | 2/5 | 100% (manual) |
| Policy Admin | 7 | 7/7 | 4/7 | 3/7 | 3/7 | 100% (manual) |
| Payments | 6 | 6/6 | 4/6 | 2/6 | 3/6 | 100% (manual) |
| Renewals | 5 | 5/5 | 3/5 | 1/5 | 2/5 | 100% (manual) |
| Claims | 7 | 7/7 | 4/7 | 2/7 | 4/7 | 100% (manual) |
| Notifications | 5 | 5/5 | 0/5 | 4/5 | 2/5 | 100% (manual) |
| Audit Log | 6 | 6/6 | 4/6 | 4/6 | 2/6 | 100% (manual) |
| Dashboards | 5 | 5/5 | 3/5 | 4/5 | 1/5 | 100% (manual) |
| End-to-End | 6 | 6/6 | — | 1/6 | — | 100% (manual) |
| Security | 9 | 9/9 | 7/9 | 0/9 | 0/9 | 100% (manual) |
| **TOTAL** | **93** | **93/93** | **49/93** | **32/93** | **31/93** | **100% manual** |

### Backend Unit/Integration Tests (Phase 4)

| Test Class | Tests | Coverage Area |
|-----------|-------|---------------|
| AuthServiceTest | 9 | Login, lockout, registration, password change |
| PremiumCalculationServiceTest | 12 | Age loading, riders, duration, coverage, tax |
| JwtTokenProviderTest | 8 | Generate, validate, extract, tampered, expired, blank secret |
| FileUploadValidatorTest | 17 | Valid types, oversized, path traversal, blocked extensions |
| UserRepositoryTest | 9 | CRUD, lockout fields, email uniqueness |
| AuthControllerIntegrationTest | 8 | Login, register, /me, security headers |
| **Total** | **63** | **All passing** |
