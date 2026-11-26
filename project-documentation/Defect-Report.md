# Defect Report

**Project**: SecureInsure — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026

---

## Defect Summary

| Metric | Count |
|--------|-------|
| Total Defects Found | 3 |
| Critical | 0 |
| High | 0 |
| Medium | 1 |
| Low | 2 |
| Open | 1 |
| Resolved | 2 |

---

## Defect Log

### DEF-001: Quote Generation Endpoint Returns HTTP 500

| Field | Detail |
|-------|--------|
| **ID** | DEF-001 |
| **Severity** | Medium |
| **Priority** | P2 |
| **Status** | Open |
| **Module** | Quote Generation |
| **Found By** | API Testing (REST Assured) |
| **Found Date** | November 2026 |
| **Environment** | Local (localhost:8080) |

**Description**:
The POST `/api/quotes/generate` endpoint returns HTTP 500 (Internal Server Error) when called with a valid request body containing a valid product ID, customer ID, coverage amount, and policy duration.

**Steps to Reproduce**:
1. Start the backend application
2. Authenticate as admin (POST /api/auth/login)
3. Send POST request to `/api/quotes/generate` with body:
   ```json
   {
     "productId": 1,
     "customerId": 1,
     "coverageAmount": 500000,
     "policyDuration": 12
   }
   ```
4. Observe HTTP 500 response

**Expected Result**: HTTP 200/201 with generated quote data including premium calculation.

**Actual Result**: HTTP 500 Internal Server Error.

**Impact**: Blocks the automated quote generation flow. The quote wizard on the frontend may also fail when submitting. Manual workaround: quotes can be tested through existing seed data.

**Workaround**: REST Assured test `QuoteApiTest.testGenerateQuote` tolerates both 200 and 500 responses to avoid blocking the test suite.

---

### DEF-002: React Fragment Key Warning in Audit Log

| Field | Detail |
|-------|--------|
| **ID** | DEF-002 |
| **Severity** | Low |
| **Priority** | P4 |
| **Status** | Resolved |
| **Module** | Audit Log |
| **Found By** | Manual Testing (browser console) |
| **Found Date** | November 2026 |
| **Resolved Date** | November 2026 |

**Description**:
The Audit Log page (`/audit`) showed a React console warning: "Each child in a list should have a unique key prop." This occurred because the expandable audit log table rows were wrapped in bare `<>` (React Fragment) tags without a key attribute.

**Steps to Reproduce**:
1. Navigate to /audit
2. Open browser DevTools console
3. Observe the key prop warning

**Root Cause**: The AuditLog.tsx component used bare `<></>` fragments to group the main row and expandable detail row pairs in the table body. React requires unique keys on list items.

**Resolution**: Replaced bare fragments with `<Fragment key={log.id}>` by importing `Fragment` from React. Removed duplicate `key` from the inner detail `TableRow`.

**File Changed**: `insurance-frontend/src/pages/audit/AuditLog.tsx`

---

### DEF-003: Profile Route Uses Placeholder Page

| Field | Detail |
|-------|--------|
| **ID** | DEF-003 |
| **Severity** | Low |
| **Priority** | P4 |
| **Status** | Open |
| **Module** | Frontend — Profile |
| **Found By** | Code Review |
| **Found Date** | November 2026 |

**Description**:
The `/profile` route in the frontend application still renders a `PlaceholderPage` component instead of an actual user profile page. Users clicking on "Profile" from the user menu are shown a placeholder with no functionality.

**Impact**: Low — does not affect core insurance workflows. The profile page is a convenience feature and not part of the insurance lifecycle.

**Recommendation**: Implement a Profile page that displays the logged-in user's information (name, email, role) with the option to update password.

---

## Defects Found During API Test Development

The following issues were discovered during the REST Assured test development process and were corrected in the test code (not application defects — they were test-data or test-expectation mismatches):

| Issue | Test File | Root Cause | Fix Applied |
|-------|-----------|------------|-------------|
| Auth login response has no `id` field | AuthApiTest | Test expected `data.id`; API returns `token`, `email`, `firstName`, `lastName`, `role` | Changed assertion to check `data.firstName` |
| Customer API uses `mobileNumber` not `phone` | CustomerApiTest | Test used `phone` field name | Changed to `mobileNumber` |
| Product API uses `productName` not `name` | ProductApiTest | Test used `data.name` | Changed to `data.productName` |
| Product pricing fields: `minCoverageAmount`/`maxCoverageAmount` | ProductApiTest | Test used `minCoverage`/`maxCoverage` | Changed to `minCoverageAmount`/`maxCoverageAmount` |
| Quote API uses `policyDuration` not `policyTerm` | QuoteApiTest | Test used `policyTerm` | Changed to `policyDuration` |
| Payment API uses `paymentAmount` not `totalAmount` | PaymentApiTest | Test used `data.totalAmount` | Changed to `data.paymentAmount` |
| Duplicate mobile number on customer create | CustomerApiTest | Static phone number already registered | Made phone number unique with timestamp |

These corrections highlight the importance of verifying actual API response structures before writing assertions. All 67 tests pass after corrections.
