# Test Cases — Policy Administration Module (TC-POL)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-POL-001 | View policy list | Critical | Policies exist | 1. Navigate to /policies | Table: policy number, customer, product, premium, status, payment status, start/end date. |
| TC-POL-002 | View policy detail | Critical | Policy exists | 1. Click on policy row | Detail page: header (policy# + status badge), customer card, product card, coverage card, policy details, payment history. |
| TC-POL-003 | Policy list — status filter | High | Policies with various statuses | 1. Select status filter: ACTIVE | Only active policies shown. |
| TC-POL-004 | Policy list — pagination | High | More than 10 policies | 1. Navigate pages | Pagination works correctly. |
| TC-POL-005 | Policy status badges | High | Policies in various statuses | 1. View list | PENDING_ISSUANCE (blue), PENDING_PAYMENT (amber), ACTIVE (green), EXPIRED (gray), CANCELLED (red), LAPSED (orange), RENEWED (teal). |
| TC-POL-006 | Payment status badges | High | Policies with payment statuses | 1. View list | PENDING (amber), PAID (green), OVERDUE (red), PARTIAL (orange). |
| TC-POL-007 | Policy detail — Pay Now banner | Critical | Policy with PENDING_PAYMENT status | 1. View policy detail | Amber "Pay Now (Mock)" banner card displayed prominently. |
| TC-POL-008 | Pay Now — mock payment success | Critical | PENDING_PAYMENT policy | 1. View policy detail 2. Click "Pay Now (Mock)" | Payment processed. Success toast. Policy status → ACTIVE. Payment status → PAID. Payment record created. |
| TC-POL-009 | Pay Now — payment history updated | High | Just completed payment | 1. After paying, check payment history section | New payment entry visible with TXN- reference, amount, COMPLETED status, date. |
| TC-POL-010 | Policy detail — no Pay Now for ACTIVE policy | Medium | ACTIVE policy | 1. View active policy detail | No "Pay Now" banner. Policy details shown normally. |
| TC-POL-011 | Policy detail — customer info card | Medium | Policy exists | 1. View policy detail | Customer card shows: name, email, phone. |
| TC-POL-012 | Policy detail — product info card | Medium | Policy exists | 1. View policy detail | Product card shows: product name, category, type. |
| TC-POL-013 | Policy detail — coverage info card | Medium | Policy exists | 1. View policy detail | Coverage card shows: coverage amount, premium, sum assured. |
| TC-POL-014 | Policy detail — policy dates | High | Policy exists | 1. View policy detail | Shows: start date, end date, term, next renewal date. |
| TC-POL-015 | Policy API — GET /api/policies | Critical | Policies exist | 1. GET /api/policies | 200 OK. Paginated policy list. |
| TC-POL-016 | Policy API — GET /api/policies/{id} | Critical | Policy exists | 1. GET /api/policies/1 | 200 OK. Full policy detail. |
| TC-POL-017 | Policy API — GET /api/policies/customer/{id} | High | Customer has policies | 1. GET /api/policies/customer/1 | 200 OK. Customer's policies. |
| TC-POL-018 | Policy API — unauthorized access | High | Logged in with restricted role | 1. Access policy with unauthorized token | 403 Forbidden. |
| TC-POL-019 | Policy list — search by policy number | Medium | Policy exists | 1. Search for specific policy number | Matching policy displayed. |
| TC-POL-020 | Policy list — empty state | Low | No policies | 1. Navigate to /policies | "No policies found" message. |
| TC-POL-021 | Policy — issued from approved application | Critical | Application just approved | 1. Check /policies after application approval | New policy created with correct customer, product, coverage, premium. |
| TC-POL-022 | Policy — version tracking | Medium | Policy exists | 1. View policy detail | Policy version displayed. Version increments on endorsement/renewal. |
| TC-POL-023 | Policy list — responsive layout | Low | Policies exist | 1. View at mobile width | Table scrolls horizontally or columns collapse appropriately. |
| TC-POL-024 | Policy detail — navigate to customer | Medium | Policy with customer link | 1. Click customer name on detail page | Navigates to customer detail. |
| TC-POL-025 | Policy detail — navigate to product | Medium | Policy with product link | 1. Click product name on detail page | Navigates to product detail. |

**Total: 25 test cases**
