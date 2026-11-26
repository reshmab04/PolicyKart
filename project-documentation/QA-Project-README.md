# SecureInsure — QA Project Documentation

## Project Overview

**SecureInsure** is an enterprise-grade Core Insurance Management System (CIS) built as a full-stack web application with a comprehensive QA testing suite. The platform manages the complete insurance lifecycle — from customer registration and quote generation through policy administration, claims processing, and renewals.

### Application Under Test

| Component | Technology |
|-----------|-----------|
| **Backend** | Java 21, Spring Boot 3.2.5, Spring Security (JWT), Spring Data JPA |
| **Frontend** | React 19, TypeScript, Vite 8, Tailwind CSS v4, shadcn/ui |
| **Database** | H2 Embedded (file-based) |
| **API Docs** | SpringDoc OpenAPI (Swagger) |

### Application Modules

| # | Module | Description |
|---|--------|-------------|
| 1 | Authentication | JWT-based login, role-based access control (8 roles) |
| 2 | Customer Management | Registration, KYC, CRUD operations |
| 3 | Product Catalog | 5 insurance product types with pricing tiers |
| 4 | Quote Generation | Premium calculation engine, multi-step wizard |
| 5 | Applications | Submission, automated risk scoring |
| 6 | Underwriting | Manual review queue, approve/reject workflow |
| 7 | Policy Administration | Issuance, lifecycle management, pay-now flow |
| 8 | Payments | Mock payment gateway, GST calculation, receipts |
| 9 | Renewals | Offer generation, confirm/decline workflow |
| 10 | Claims | Submission, investigation, settlement lifecycle |
| 11 | Notifications | In-app notifications with read/unread tabs |
| 12 | Audit Log | Action tracking with expandable detail rows |
| 13 | Dashboards | Role-specific stats, charts, recent activity |

### User Roles

| Role | Access Level |
|------|-------------|
| SUPER_ADMIN | Full system access |
| ADMIN | Full module access, user management |
| CUSTOMER | Own policies, claims, payments, renewals |
| AGENT | Customer management, quotes, applications |
| UNDERWRITER | Application review, risk assessment |
| CLAIMS_OFFICER | Claims queue, investigation, settlement |
| FINANCE | Payments, invoices, renewals |
| QA | Read-only access to all modules, audit log |

---

## QA Testing Suite

### Testing Layers

```
┌──────────────────────────────────────────────────┐
│          Manual Test Cases (270 cases)            │
│       14 test case documents + 1 master plan      │
├──────────────────────────────────────────────────┤
│        REST Assured API Tests (67 tests)          │
│    10 test classes + Postman collection (30+ req)  │
├──────────────────────────────────────────────────┤
│      Selenium UI Automation (55 tests)            │
│   11 test classes + 11 page objects (POM pattern)  │
└──────────────────────────────────────────────────┘
```

### Directory Structure

```
CoreInsuranceSystem/
├── insurance-manual-testing/          # Phase 8A — Manual Testing
│   ├── test-plans/
│   │   └── TestPlan-SecureInsure-v1.md
│   ├── test-cases/                    # 14 test case documents (270 cases)
│   │   ├── TC-AUTH-Authentication.md
│   │   ├── TC-CUST-CustomerManagement.md
│   │   ├── TC-PROD-ProductCatalog.md
│   │   ├── TC-QUOT-QuoteGeneration.md
│   │   ├── TC-APP-Applications.md
│   │   ├── TC-UW-Underwriting.md
│   │   ├── TC-POL-PolicyAdministration.md
│   │   ├── TC-PAY-Payments.md
│   │   ├── TC-REN-Renewals.md
│   │   ├── TC-CLM-Claims.md
│   │   ├── TC-NOTIF-Notifications.md
│   │   ├── TC-AUDIT-AuditLog.md
│   │   ├── TC-DASH-Dashboards.md
│   │   └── TC-E2E-EndToEnd.md
│   └── defect-reports/
│
├── insurance-api-testing/             # Phase 8B — API Testing
│   ├── pom.xml
│   ├── postman/
│   │   └── SecureInsure-API-Collection.json
│   └── src/test/java/com/secureinsure/
│       ├── base/BaseTest.java
│       └── tests/                     # 10 test classes (67 tests)
│           ├── AuthApiTest.java
│           ├── CustomerApiTest.java
│           ├── ProductApiTest.java
│           ├── QuoteApiTest.java
│           ├── PolicyApiTest.java
│           ├── PaymentApiTest.java
│           ├── RenewalApiTest.java
│           ├── ClaimApiTest.java
│           ├── AuditApiTest.java
│           └── DashboardApiTest.java
│
├── insurance-automation/              # Phase 9 — Selenium UI Automation
│   ├── pom.xml
│   └── src/test/java/com/secureinsure/
│       ├── base/BaseTest.java
│       ├── utils/
│       │   ├── WaitUtils.java
│       │   └── TestDataUtils.java
│       ├── pages/                     # 11 page objects
│       │   ├── BasePage.java
│       │   ├── LoginPage.java
│       │   ├── DashboardPage.java
│       │   ├── CustomerListPage.java
│       │   ├── ProductCatalogPage.java
│       │   ├── PolicyListPage.java
│       │   ├── ClaimListPage.java
│       │   ├── PaymentListPage.java
│       │   ├── RenewalListPage.java
│       │   ├── NotificationPage.java
│       │   └── AuditLogPage.java
│       └── tests/                     # 11 test classes (55 tests)
│           ├── LoginTest.java
│           ├── DashboardTest.java
│           ├── NavigationTest.java
│           ├── CustomerTest.java
│           ├── ProductCatalogTest.java
│           ├── PolicyTest.java
│           ├── ClaimTest.java
│           ├── PaymentTest.java
│           ├── RenewalTest.java
│           ├── NotificationTest.java
│           └── AuditLogTest.java
│
└── project-documentation/             # Phase 10 — Documentation
    ├── QA-Project-README.md           (this file)
    ├── Test-Strategy.md
    ├── Test-Summary-Report.md
    ├── Defect-Report.md
    ├── Automation-Framework-Guide.md
    ├── API-Testing-Guide.md
    └── Traceability-Matrix.md
```

---

## Environment Setup

### Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| Java JDK | 21.0.2 | Backend + test execution |
| Apache Maven | 3.9.6 | Build tool |
| Node.js | 18+ | Frontend dev server |
| Chrome | Latest | Selenium browser driver |

### Environment Variables

```bash
export JAVA_HOME=/path/to/jdk-21
export PATH="$JAVA_HOME/bin:/path/to/maven/bin:$PATH"
```

### Starting the Application

```bash
# Terminal 1 — Backend (port 8080)
cd insurance-backend
mvn spring-boot:run

# Terminal 2 — Frontend (port 5173)
cd insurance-frontend
npm run dev
```

### Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@cis.com | Admin@123 |

---

## Running Tests

### Manual Tests

Open test case documents in `insurance-manual-testing/test-cases/` and execute against the running application.

### API Tests (REST Assured)

```bash
cd insurance-api-testing
mvn test
```

**Result**: 67 tests, 0 failures

### API Tests (Postman)

1. Import `insurance-api-testing/postman/SecureInsure-API-Collection.json` into Postman
2. Run the "Auth > Login" request first (auto-sets token variable)
3. Execute individual requests or run the full collection

### Selenium UI Tests

```bash
cd insurance-automation
mvn test
```

Runs in headless Chrome by default. Edit `src/test/resources/config.properties` to change browser or disable headless mode.

---

## Test Metrics Summary

| Metric | Count |
|--------|-------|
| Manual Test Cases | 270 |
| API Automated Tests (REST Assured) | 67 |
| UI Automated Tests (Selenium) | 55 |
| Postman Requests | 30+ |
| Test Case Documents | 14 |
| Page Object Classes | 11 |
| API Test Classes | 10 |
| UI Test Classes | 11 |
| Modules Covered | 13 |
| **Total Test Coverage Points** | **392** |
