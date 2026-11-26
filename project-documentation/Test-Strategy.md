# Test Strategy Document

**Project**: SecureInsure — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026
**Prepared By**: QA Team

---

## 1. Introduction

### 1.1 Purpose

This document defines the testing strategy for the SecureInsure Core Insurance Management System. It outlines the testing approach, scope, types, tools, environments, and risk mitigation plans to ensure the application meets quality standards before release.

### 1.2 Scope

The testing effort covers the full SecureInsure platform:
- **13 application modules** (Authentication through Dashboards)
- **REST API layer** (all /api/* endpoints)
- **React frontend** (all user-facing pages and workflows)
- **Role-based access control** (8 user roles)
- **Cross-module integration flows** (end-to-end insurance lifecycle)

### 1.3 Out of Scope

- Performance/load testing
- Security penetration testing
- Mobile app testing (web-only application)
- Third-party payment gateway integration (mock gateway used)
- Database migration testing (H2 embedded, no migration path)

---

## 2. Test Approach

### 2.1 Testing Levels

| Level | Description | Tools | Phase |
|-------|-------------|-------|-------|
| **Unit Testing** | Backend service/controller unit tests | JUnit 5, Mockito | Built-in with backend |
| **API Testing** | REST endpoint validation, request/response contracts | REST Assured 5.4.0, Postman | Phase 8 |
| **UI Testing** | Frontend page verification, user workflow automation | Selenium 4.18.1, TestNG | Phase 9 |
| **Manual Testing** | Exploratory, edge cases, visual validation, UX flows | Manual execution | Phase 8 |
| **Integration Testing** | Cross-module end-to-end flows | Manual + API chaining | Phase 8 |

### 2.2 Testing Types

| Type | Description | Coverage |
|------|-------------|----------|
| **Functional Testing** | Verify features work per requirements | All 13 modules |
| **Regression Testing** | Ensure new changes don't break existing features | TestNG suites (re-runnable) |
| **Smoke Testing** | Quick verification of core workflows | Login → Dashboard → Key pages |
| **Integration Testing** | End-to-end multi-module flows | Quote → Application → Policy → Claim |
| **API Contract Testing** | Validate request/response field names and types | REST Assured assertions |
| **Negative Testing** | Invalid inputs, unauthorized access, boundary values | Manual + automated |
| **Role-Based Access Testing** | Verify role permissions per module | Manual test cases |
| **Cross-Browser Testing** | Chrome and Firefox support | Selenium config (browser param) |

### 2.3 Test Design Techniques

- **Equivalence Partitioning**: Valid/invalid input classes for form fields
- **Boundary Value Analysis**: Min/max coverage amounts, premium ranges, date boundaries
- **Decision Tables**: Underwriting approve/reject criteria, risk scoring thresholds
- **State Transition**: Policy lifecycle (Draft → Active → Renewed/Cancelled), Claim lifecycle (Filed → Under Review → Settled/Closed)
- **Error Guessing**: Common failure patterns (expired tokens, concurrent updates, duplicate submissions)

---

## 3. Test Environment

### 3.1 Architecture

```
┌─────────────┐    ┌──────────────────┐    ┌────────────┐
│   Browser    │───▶│  React Frontend  │───▶│  Vite Dev  │
│  (Chrome)    │    │  localhost:5173   │    │   Server   │
└─────────────┘    └────────┬─────────┘    └────────────┘
                            │ /api proxy
                   ┌────────▼─────────┐
                   │  Spring Boot API  │
                   │  localhost:8080   │
                   └────────┬─────────┘
                            │
                   ┌────────▼─────────┐
                   │   H2 Database    │
                   │  (file-based)    │
                   └──────────────────┘
```

### 3.2 Environment Details

| Component | Specification |
|-----------|--------------|
| **OS** | macOS (Darwin) |
| **JDK** | OpenJDK 21.0.2 |
| **Maven** | 3.9.6 |
| **Node.js** | 18+ |
| **Browser** | Google Chrome (latest) |
| **Backend Port** | 8080 |
| **Frontend Port** | 5173 |
| **Database** | H2 embedded, file: ./data/secureinsure |

### 3.3 Test Data

- **Seed data**: Pre-loaded via `data.sql` (demo users, 5 insurance products, sample customers, policies, claims)
- **Dynamic data**: REST Assured and Selenium tests generate unique test data using timestamps and random generators
- **Credentials**: admin@cis.com / Admin@123 (admin role, all permissions)

---

## 4. Test Tools

| Tool | Version | Purpose | License |
|------|---------|---------|---------|
| **REST Assured** | 5.4.0 | API test automation | Apache 2.0 |
| **Selenium WebDriver** | 4.18.1 | UI test automation | Apache 2.0 |
| **WebDriverManager** | 5.7.0 | Automatic browser driver management | Apache 2.0 |
| **TestNG** | 7.9.0 | Test framework, suite execution, reporting | Apache 2.0 |
| **ExtentReports** | 5.1.1 | HTML test reports | Apache 2.0 |
| **Jackson** | 2.17.0 | JSON serialization/deserialization | Apache 2.0 |
| **Postman** | Latest | Manual API testing, collection runner | Freemium |
| **Maven** | 3.9.6 | Build and dependency management | Apache 2.0 |

---

## 5. Test Automation Framework

### 5.1 API Testing Framework (REST Assured)

```
insurance-api-testing/
├── pom.xml
├── src/test/resources/
│   ├── config.properties          # Base URL, credentials
│   └── testng.xml                 # Test suite configuration
└── src/test/java/com/secureinsure/
    ├── base/BaseTest.java         # Auth token management, request builders
    └── tests/                     # 10 test classes, 67 tests
```

**Key Patterns**:
- Centralized authentication in BaseTest (token obtained once per suite)
- RequestSpecification builders for consistent headers
- Response validation using Hamcrest matchers and JsonPath
- TestNG priority ordering for dependent test flows

### 5.2 UI Testing Framework (Selenium)

```
insurance-automation/
├── pom.xml
├── src/test/resources/
│   ├── config.properties          # Browser, waits, credentials
│   └── testng.xml                 # Test suite (11 test groups)
└── src/test/java/com/secureinsure/
    ├── base/BaseTest.java         # WebDriver lifecycle, screenshots
    ├── utils/                     # WaitUtils, TestDataUtils
    ├── pages/                     # 11 Page Object classes (POM)
    └── tests/                     # 11 test classes, 55 tests
```

**Key Patterns**:
- **Page Object Model (POM)**: Each page has a dedicated class encapsulating locators and actions
- **BasePage abstraction**: Common methods (click, type, getText, isDisplayed) in abstract base
- **Explicit waits**: WaitUtils wraps WebDriverWait for reliable element interaction
- **Screenshot on failure**: Automatic screenshot capture via TestNG `@AfterMethod`
- **Headless execution**: Default headless Chrome for CI compatibility

---

## 6. Risk Assessment

| Risk | Impact | Likelihood | Mitigation |
|------|--------|------------|------------|
| H2 database resets on restart | Test data loss | Medium | Seed data in data.sql, tests generate own data |
| Flaky UI tests from timing | False failures | Medium | Explicit waits in WaitUtils, sleep buffers for async loads |
| Backend API field name changes | Test breakage | Low | Tests validate field names; documented in API guide |
| Browser version mismatch | WebDriver failures | Low | WebDriverManager auto-downloads matching driver |
| Concurrent test execution conflicts | Data conflicts | Medium | Unique test data via timestamps; sequential TestNG suites |
| Quote generation endpoint returns 500 | Blocked flows | Known | Documented as known defect; test tolerates 500 response |

---

## 7. Entry and Exit Criteria

### 7.1 Entry Criteria

- [ ] Backend application starts successfully on port 8080
- [ ] Frontend dev server starts successfully on port 5173
- [ ] Database is seeded with demo data
- [ ] Admin login (admin@cis.com / Admin@123) works
- [ ] All 13 modules are accessible from the sidebar

### 7.2 Exit Criteria

- [ ] All 270 manual test cases executed
- [ ] REST Assured suite: 67/67 tests passing
- [ ] Selenium suite: 55/55 tests compiling (runtime requires live servers)
- [ ] All critical and high-severity defects resolved or documented
- [ ] Test documentation complete and reviewed

---

## 8. Deliverables

| Deliverable | Location |
|-------------|----------|
| Master Test Plan | `insurance-manual-testing/test-plans/TestPlan-SecureInsure-v1.md` |
| Manual Test Cases (270) | `insurance-manual-testing/test-cases/` |
| Defect Report | `project-documentation/Defect-Report.md` |
| API Test Suite (67 tests) | `insurance-api-testing/` |
| Postman Collection (30+ requests) | `insurance-api-testing/postman/` |
| Selenium UI Suite (55 tests) | `insurance-automation/` |
| Test Strategy | `project-documentation/Test-Strategy.md` |
| Test Summary Report | `project-documentation/Test-Summary-Report.md` |
| Traceability Matrix | `project-documentation/Traceability-Matrix.md` |
| Automation Framework Guide | `project-documentation/Automation-Framework-Guide.md` |
| API Testing Guide | `project-documentation/API-Testing-Guide.md` |
