# UAT Sign-Off Checklist — PolicyKart

**Project**: PolicyKart (SecureInsure) — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026
**UAT Cycle**: 1

---

## Sign-Off Status: PENDING

> **This document requires explicit stakeholder approval. UAT is NOT auto-approved.**

---

## 1. Business Workflow Verification

| # | Scenario | Result | Verified By | Date | Notes |
|---|----------|--------|------------|------|-------|
| 1 | Customer registration and login | | | | |
| 2 | Product browsing and quote generation | | | | |
| 3 | Application submission | | | | |
| 4 | Underwriting review (auto + manual) | | | | |
| 5 | Policy issuance after approval | | | | |
| 6 | Premium payment (mock gateway) | | | | |
| 7 | Policy activation after payment | | | | |
| 8 | Claim submission by customer | | | | |
| 9 | Claim investigation and settlement | | | | |
| 10 | Renewal offer and confirmation | | | | |

---

## 2. Role-Based Access Verification

| # | Role | Correct Sidebar | Correct Permissions | Result | Notes |
|---|------|----------------|-------------------|--------|-------|
| 1 | SUPER_ADMIN | | | | |
| 2 | ADMIN | | | | |
| 3 | CUSTOMER | | | | |
| 4 | AGENT | | | | |
| 5 | UNDERWRITER | | | | |
| 6 | CLAIMS_OFFICER | | | | |
| 7 | FINANCE | | | | |
| 8 | QA | | | | |

---

## 3. Security Verification

| # | Feature | Result | Notes |
|---|---------|--------|-------|
| 1 | Account lockout (5 failed attempts) | | |
| 2 | Rate limiting (10 req/min auth, 60 req/min general) | | |
| 3 | Security headers (X-Frame-Options, HSTS, etc.) | | |
| 4 | JWT authentication on all protected endpoints | | |
| 5 | IDOR prevention (ownership-based access) | | |
| 6 | File upload validation (type, size, path traversal) | | |
| 7 | Environment variable externalization (.env) | | |
| 8 | H2 console restricted to SUPER_ADMIN | | |

---

## 4. Data Integrity Verification

| # | Check | Result | Notes |
|---|-------|--------|-------|
| 1 | Premium calculation matches expected formula | | |
| 2 | Dashboard stats match actual record counts | | |
| 3 | Audit log captures all operations | | |
| 4 | Payment-Policy linkage correct | | |
| 5 | Claim-Policy linkage correct | | |
| 6 | Renewal creates new policy version | | |

---

## 5. UI/UX Verification

| # | Check | Result | Notes |
|---|-------|--------|-------|
| 1 | Responsive at mobile width (375px) | | |
| 2 | Dark mode renders all pages correctly | | |
| 3 | Breadcrumb navigation works | | |
| 4 | Toast notifications on CRUD operations | | |
| 5 | Form validation shows inline errors | | |
| 6 | Loading states and skeleton screens | | |
| 7 | Empty states displayed correctly | | |

---

## 6. Test Metrics Summary

| Metric | Value |
|--------|-------|
| Total UAT Scenarios | |
| Passed | |
| Failed | |
| Blocked | |
| Pass Rate | |
| Defects Found | |
| Critical/Blocker Defects Open | |

---

## 7. Defects Found During UAT

| Defect # | Severity | Module | Description | Status |
|----------|----------|--------|-------------|--------|
| | | | | |

---

## 8. Sign-Off

| Role | Name | Signature | Date | Decision |
|------|------|-----------|------|----------|
| QA Lead | | | | APPROVE / REJECT |
| Product Owner | | | | APPROVE / REJECT |
| Project Manager | | | | APPROVE / REJECT |

**Decision**: ☐ APPROVED for Release &nbsp;&nbsp; ☐ CONDITIONALLY APPROVED &nbsp;&nbsp; ☐ REJECTED

**Conditions (if conditional)**:

---

**Remarks**:
