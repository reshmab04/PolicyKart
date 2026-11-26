# SecureInsure — Master Test Plan v1.0

## 1. Project Overview

**Application**: SecureInsure — Core Insurance Management System
**Version**: 1.0
**Technology Stack**: Java 21 + Spring Boot 3.2.5 (backend), React 19 + TypeScript + Vite (frontend), H2 Database
**Date**: November 2026

## 2. Scope

### In Scope
- Authentication & Authorization (8 roles, JWT)
- Customer Registration & KYC Management
- Product Catalog Browsing
- Quote Generation & Premium Calculation
- Insurance Application Submission
- Underwriting & Risk Assessment
- Policy Administration
- Payment Processing (Mock Gateway)
- Renewal Management
- Claims Lifecycle Management
- Notifications
- Audit Logging
- Role-Specific Dashboards
- End-to-End Business Flows

### Out of Scope
- Performance/Load Testing
- Mobile App Testing
- Production Deployment Testing
- Third-Party Integration Testing

## 3. Test Case Summary

| Module | File | Test Cases | Priority Breakdown |
|--------|------|------------|-------------------|
| Authentication | TC-AUTH | 25 | Critical: 8, High: 7, Medium: 8, Low: 2 |
| Customer Management | TC-CUST | 25 | Critical: 5, High: 7, Medium: 8, Low: 5 |
| Product Catalog | TC-PROD | 15 | Critical: 3, High: 2, Medium: 6, Low: 4 |
| Quote Generation | TC-QUOT | 20 | Critical: 5, High: 5, Medium: 5, Low: 5 |
| Applications | TC-APP | 20 | Critical: 4, High: 7, Medium: 5, Low: 4 |
| Underwriting | TC-UW | 20 | Critical: 5, High: 5, Medium: 7, Low: 3 |
| Policy Administration | TC-POL | 25 | Critical: 5, High: 7, Medium: 8, Low: 5 |
| Payments | TC-PAY | 20 | Critical: 5, High: 5, Medium: 5, Low: 5 |
| Renewals | TC-REN | 20 | Critical: 5, High: 6, Medium: 5, Low: 4 |
| Claims | TC-CLM | 30 | Critical: 8, High: 10, Medium: 8, Low: 4 |
| Notifications | TC-NOTIF | 15 | Critical: 3, High: 5, Medium: 5, Low: 2 |
| Audit Log | TC-AUDIT | 20 | Critical: 3, High: 5, Medium: 7, Low: 5 |
| Dashboards | TC-DASH | 15 | Critical: 3, High: 4, Medium: 5, Low: 3 |
| End-to-End | TC-E2E | 20 | Critical: 5, High: 7, Medium: 8, Low: 0 |
| **TOTAL** | | **270** | |

## 4. Test Environment

| Component | Detail |
|-----------|--------|
| Backend | Java 21 + Spring Boot 3.2.5, H2 embedded DB |
| Frontend | React 19 + Vite 8, http://localhost:5173 |
| API Base URL | http://localhost:8080/api |
| Browser | Chrome (latest), Firefox (latest) |
| Devices | Desktop (1920x1080), Tablet (768x1024), Mobile (375x812) |

## 5. Test Data

### Demo Users (Seeded)
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@cis.com | Admin@123 |
| Customer | (registered via app) | (set at registration) |
| Agent | agent@cis.com | Agent@123 |
| Underwriter | underwriter@cis.com | Under@123 |
| Claims Officer | claims@cis.com | Claims@123 |
| Finance | finance@cis.com | Finance@123 |
| QA | qa@cis.com | QA@123 |
| Super Admin | superadmin@cis.com | Super@123 |

### Seeded Products
1. Term Life Insurance
2. Health Insurance
3. Motor Insurance
4. Home Insurance
5. Travel Insurance

## 6. Entry & Exit Criteria

### Entry Criteria
- Backend compiles and starts without errors
- Frontend builds and dev server starts
- Database initialized with seed data
- All demo users can log in

### Exit Criteria
- All Critical test cases pass (100%)
- All High priority test cases pass (≥95%)
- Medium priority pass rate ≥90%
- No open Critical or High severity defects
- All end-to-end flows complete successfully

## 7. Defect Severity Levels

| Severity | Description |
|----------|-------------|
| S1 — Blocker | Application crash, data loss, security breach, complete feature failure |
| S2 — Critical | Major feature broken, workaround exists but difficult |
| S3 — Major | Feature partially working, easy workaround available |
| S4 — Minor | Cosmetic issue, typo, minor UI inconsistency |

## 8. Test Deliverables
- Manual Test Cases (this repository — 270 test cases across 14 files)
- REST Assured API Test Suite (insurance-api-testing/)
- Postman Collection (insurance-api-testing/postman/)
- Defect Reports (insurance-manual-testing/defect-reports/)
