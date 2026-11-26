# UAT Test Plan — PolicyKart Core Insurance System

**Project**: PolicyKart (SecureInsure) — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026
**UAT Phase**: Phase 5
**Status**: PENDING SIGN-OFF

---

## 1. Purpose

This UAT Test Plan validates that PolicyKart meets business requirements from the end-user perspective. UAT focuses on real-world business workflows, role-based access, and data integrity across the full insurance lifecycle.

**Important**: UAT approval requires explicit stakeholder sign-off. This document will NOT be marked as approved automatically.

---

## 2. UAT Scope

### In Scope
- End-to-end insurance lifecycle (customer → quote → application → underwriting → policy → payment → renewal → claim)
- Role-based access verification for all 8 roles
- Business rule validation (premium calculation, risk scoring, claim processing)
- Security features (account lockout, rate limiting, IDOR prevention)
- UI/UX usability across all modules
- Data consistency between UI, API, and database
- Responsive design (desktop and mobile)
- Dark mode rendering

### Out of Scope
- Performance/load testing
- Security penetration testing
- Mobile native app testing
- Production environment testing

---

## 3. UAT Entry Criteria

| # | Criteria | Status |
|---|---------|--------|
| 1 | All Phase 1-4 development complete | PASS |
| 2 | Backend unit tests passing (63/63) | PASS |
| 3 | No critical/blocker defects open | PASS |
| 4 | Test environment available (localhost) | PASS |
| 5 | Test data seeded (demo users, products) | PASS |
| 6 | All 13 modules accessible via UI | TO VERIFY |

---

## 4. UAT Test Scenarios

### 4.1 Business Workflow Scenarios

| UAT ID | Scenario | Business Requirement | Roles Involved | Priority |
|--------|----------|---------------------|----------------|----------|
| UAT-BW-001 | Complete policy purchase lifecycle | Customer can buy an insurance policy end-to-end | Admin, Customer | Critical |
| UAT-BW-002 | Claim filing and settlement | Customer can file a claim and get it resolved | Customer, Claims Officer | Critical |
| UAT-BW-003 | Policy renewal workflow | Existing policies can be renewed before expiry | Admin, Customer | Critical |
| UAT-BW-004 | High-risk underwriting review | Manual underwriting for high-risk applications | Agent, Underwriter | High |
| UAT-BW-005 | Multi-role handoff workflow | Work passes correctly between all roles | All 8 roles | Critical |
| UAT-BW-006 | Customer self-service portal | Customer can view own policies, claims, payments | Customer | High |

### 4.2 Role-Based Access Scenarios

| UAT ID | Scenario | Expected Behavior | Priority |
|--------|----------|-------------------|----------|
| UAT-RA-001 | Admin sees all modules in sidebar | Full navigation: 13+ menu items | Critical |
| UAT-RA-002 | Customer sees restricted sidebar | Only: Dashboard, Policies, Claims, Payments, Renewals, Notifications, Profile | Critical |
| UAT-RA-003 | Agent sees sales-focused sidebar | Customers, Products, Quotes, Applications, Policies | High |
| UAT-RA-004 | Underwriter sees review queue | Applications, Risk Assessment, Policies | High |
| UAT-RA-005 | Claims Officer sees claims queue | Claims, Policies (read-only) | High |
| UAT-RA-006 | Finance sees financial modules | Payments, Renewals, Policies (read-only) | High |
| UAT-RA-007 | QA sees read-only access | All modules visible, no create/edit actions | Medium |

### 4.3 Security UAT Scenarios

| UAT ID | Scenario | Expected Behavior | Priority |
|--------|----------|-------------------|----------|
| UAT-SEC-001 | Account lockout after 5 wrong passwords | Account locked for 15 min, error message shown | Critical |
| UAT-SEC-002 | Security headers in all responses | X-Frame-Options, HSTS, CSP headers present | High |
| UAT-SEC-003 | JWT token required for protected pages | Redirect to login when token absent/expired | Critical |
| UAT-SEC-004 | IDOR prevention | Customer A cannot access Customer B's data | Critical |

### 4.4 Data Integrity Scenarios

| UAT ID | Scenario | Expected Behavior | Priority |
|--------|----------|-------------------|----------|
| UAT-DI-001 | Premium calculation accuracy | Premium = base × age_factor × coverage_factor + riders − discounts + tax | Critical |
| UAT-DI-002 | Dashboard statistics match list counts | Customer count, policy count, payment totals match | High |
| UAT-DI-003 | Audit trail completeness | All CRUD operations logged with user, timestamp, action | High |
| UAT-DI-004 | Payment records link to correct policy | Each payment references the correct policy ID | High |

### 4.5 UI/UX Scenarios

| UAT ID | Scenario | Expected Behavior | Priority |
|--------|----------|-------------------|----------|
| UAT-UX-001 | Responsive layout at mobile (375px) | Sidebar collapses, forms stack, tables scroll horizontally | Medium |
| UAT-UX-002 | Dark mode renders correctly | All pages, badges, charts visible in dark mode | Medium |
| UAT-UX-003 | Navigation breadcrumbs work | Correct trail on all nested pages | Medium |
| UAT-UX-004 | Toast notifications appear on actions | Success/error toasts for all CRUD operations | Medium |
| UAT-UX-005 | Form validation shows inline errors | Required fields, email format, phone format validated | High |

---

## 5. UAT Exit Criteria

| # | Criteria | Required |
|---|---------|----------|
| 1 | All Critical UAT scenarios pass | YES |
| 2 | All High priority scenarios pass | YES |
| 3 | Medium priority: ≥ 80% pass rate | YES |
| 4 | No Critical or Blocker defects open | YES |
| 5 | UAT Sign-Off document completed | YES |
| 6 | Stakeholder explicit approval received | YES (not auto-approved) |

---

## 6. Test Environment

| Component | Detail |
|-----------|--------|
| Backend | Java 21 + Spring Boot 3.2.5, H2 embedded DB |
| Frontend | React 19 + Vite 8, http://localhost:5173 |
| API Base URL | http://localhost:8080/api |
| Browser | Chrome (latest) |
| Demo Admin | admin@cis.com / Admin@123 |
| Database | H2 file-based (`./data/secureinsure`) |

---

## 7. Defect Severity Classification

| Severity | Definition | UAT Impact |
|----------|-----------|------------|
| Blocker | System crash, data loss, cannot proceed | Blocks UAT sign-off |
| Critical | Major feature broken, no workaround | Blocks UAT sign-off |
| Major | Feature partially broken, workaround exists | Must fix before sign-off |
| Minor | Cosmetic or low-impact issue | Can defer |
| Enhancement | Improvement suggestion | Backlog |
