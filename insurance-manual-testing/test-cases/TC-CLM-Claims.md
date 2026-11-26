# Test Cases — Claims Management Module (TC-CLM)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-CLM-001 | Submit claim — full valid flow | Critical | ACTIVE policy exists | 1. Navigate to /claims/submit?policyId=1 2. Select claim type 3. Select category 4. Enter incident date, location, description 5. Enter requested amount 6. Submit | Claim created with SUBMITTED status. CLM-UUID number generated. Auto-assigned to Claims Officer. |
| TC-CLM-002 | Submit claim — policy info pre-loaded | High | Valid policyId in URL | 1. Navigate to /claims/submit?policyId=1 | Policy info card shows: policy number, product, coverage amount. |
| TC-CLM-003 | Submit claim — missing required fields | High | On claim submit page | 1. Leave claim type empty 2. Submit | Validation errors on required fields. |
| TC-CLM-004 | Submit claim — future incident date | Medium | On claim submit page | 1. Enter incident date in the future | Validation error: "Incident date cannot be in the future". |
| TC-CLM-005 | Submit claim — amount exceeds coverage | High | Policy with ₹5,00,000 coverage | 1. Enter requested amount: ₹10,00,000 | Warning or error: amount exceeds policy coverage. |
| TC-CLM-006 | Submit claim — non-active policy | High | EXPIRED policy | 1. Try to submit claim for expired policy | Error: "Claims can only be filed for active policies". |
| TC-CLM-007 | View claim list | Critical | Claims exist | 1. Navigate to /claims | Table: claim#, customer, type, requested amount, approved amount, status, filed date. |
| TC-CLM-008 | View claim detail | Critical | Claim exists | 1. Click on claim row | Detail page: header (claim# + status), customer card, policy card, claim info card, incident details, investigation notes, resolution. |
| TC-CLM-009 | Claim list — "File a Claim" button | High | On claims page | 1. Click "File a Claim" | Navigated to /claims/submit. |
| TC-CLM-010 | Claim list — status badges (10 statuses) | High | Claims in various statuses | 1. View list | SUBMITTED (blue), PENDING_DOCUMENTS (amber), UNDER_INVESTIGATION (purple), MANUAL_REVIEW (indigo), APPROVED (green), REJECTED (red), SETTLEMENT_PENDING (orange), SETTLED (teal), CLOSED (gray), DRAFT (slate). |
| TC-CLM-011 | Claim list — pagination | Medium | More than 10 claims | 1. Navigate pages | Pagination works. |
| TC-CLM-012 | Start investigation | Critical | SUBMITTED claim, logged as Claims Officer | 1. View claim detail 2. Enter investigation notes 3. Click "Start Investigation" | Claim status → UNDER_INVESTIGATION. Notes saved. |
| TC-CLM-013 | Submit decision — Approve | Critical | UNDER_INVESTIGATION claim | 1. Select decision: "Approve" 2. Enter approved amount 3. Submit | Claim status → APPROVED. Approved amount recorded. |
| TC-CLM-014 | Submit decision — Reject | Critical | UNDER_INVESTIGATION claim | 1. Select decision: "Reject" 2. Enter rejection reason 3. Submit | Claim status → REJECTED. Rejection reason stored. |
| TC-CLM-015 | Submit decision — Request Documents | High | SUBMITTED claim | 1. Select "Request Documents" 2. Enter notes 3. Submit | Claim status → PENDING_DOCUMENTS. Notes stored. |
| TC-CLM-016 | Settle claim | Critical | APPROVED claim | 1. Click "Settle Claim (Bank Transfer)" | Claim status → SETTLED. Settlement reference (STL-UUID) generated. Settlement date recorded. |
| TC-CLM-017 | Close claim | High | SETTLED claim | 1. Click "Close Claim" | Claim status → CLOSED. Closure date recorded. |
| TC-CLM-018 | Claim detail — contextual actions | High | Various claim statuses | 1. SUBMITTED: shows "Start Investigation" 2. UNDER_INVESTIGATION: shows decision form 3. APPROVED: shows "Settle" 4. SETTLED: shows "Close" | Correct action buttons shown per status. No actions for CLOSED/REJECTED. |
| TC-CLM-019 | Claim lifecycle — full flow | Critical | ACTIVE policy | 1. Submit claim 2. Start investigation 3. Approve 4. Settle 5. Close | Each transition succeeds. Status progression: SUBMITTED → UNDER_INVESTIGATION → APPROVED → SETTLED → CLOSED. |
| TC-CLM-020 | Claim — auto-assign officer | High | Claims Officer exists | 1. Submit claim | assignedOfficer field populated with first active Claims Officer. |
| TC-CLM-021 | Claims queue | High | Claims in SUBMITTED/UNDER_INVESTIGATION | 1. GET /api/claims/queue | Returns only claims with actionable statuses (SUBMITTED, PENDING_DOCUMENTS, UNDER_INVESTIGATION, MANUAL_REVIEW). |
| TC-CLM-022 | Claim API — POST /api/claims | Critical | ACTIVE policy | 1. POST with policyId, claimType, etc. | 201 Created. Claim with CLM- number. |
| TC-CLM-023 | Claim API — GET /api/claims/{id} | High | Claim exists | 1. GET /api/claims/1 | 200 OK. Full claim detail with 30+ fields. |
| TC-CLM-024 | Claim API — GET /api/claims/customer/{id} | High | Customer has claims | 1. GET /api/claims/customer/1 | 200 OK. Customer's claims list. |
| TC-CLM-025 | Claim API — GET /api/claims/policy/{id} | High | Policy has claims | 1. GET /api/claims/policy/1 | 200 OK. Claims for that policy. |
| TC-CLM-026 | Claim — unauthorized investigation | High | Logged in as Customer | 1. POST /api/claims/1/investigate with Customer token | 403 Forbidden. Only CLAIMS_OFFICER, ADMIN, SUPER_ADMIN. |
| TC-CLM-027 | Claim submit — all claim types | Medium | On submit page | 1. Test each claim type: DEATH, MATURITY, HEALTH, ACCIDENT, THEFT, FIRE, NATURAL_DISASTER, OTHER | All types accepted. |
| TC-CLM-028 | Claim submit — all categories | Medium | On submit page | 1. Test categories: CASHLESS, REIMBURSEMENT, THIRD_PARTY, OWN_DAMAGE, PERSONAL_ACCIDENT | All categories accepted. |
| TC-CLM-029 | Claim detail — approved vs requested amount | Medium | APPROVED claim | 1. View detail | Both requested and approved amounts shown. Can differ (partial approval). |
| TC-CLM-030 | Claim detail — settlement details | Medium | SETTLED claim | 1. View detail | Settlement method (BANK_TRANSFER), settlement reference (STL-...), settlement date shown. |

**Total: 30 test cases**
