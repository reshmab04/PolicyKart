# Test Cases — Renewals Module (TC-REN)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-REN-001 | Generate renewal offer | Critical | ACTIVE policy exists | 1. POST /api/renewals/generate-offer with policyId | Renewal created with OFFER_GENERATED status. Renewal premium = previous * 1.05 (5% inflation). |
| TC-REN-002 | Generate offer — custom coverage | High | ACTIVE policy | 1. Generate offer with higher renewalCoverage | Renewal premium proportionally adjusted: prevPremium * 1.05 * (newCoverage / prevCoverage). |
| TC-REN-003 | Generate offer — with discount | High | ACTIVE policy | 1. Generate offer with discount: 500 | Renewal premium reduced by discount amount. |
| TC-REN-004 | Generate offer — non-active policy | High | EXPIRED or CANCELLED policy | 1. Try to generate offer | Error: "Policy must be ACTIVE for renewal". |
| TC-REN-005 | View renewal list | Critical | Renewals exist | 1. Navigate to /renewals | Table: policy#, customer, product, previous premium, new premium, discount, status, expiry date. |
| TC-REN-006 | Renewal list — status badges | High | Various renewal statuses | 1. View list | OFFER_GENERATED (blue), RENEWED (green), NOT_RENEWED (red), EXPIRED (gray). |
| TC-REN-007 | Confirm renewal — inline action | Critical | OFFER_GENERATED renewal | 1. View renewal list 2. Click green checkmark button | Renewal confirmed. Status → RENEWED. Policy updated with new coverage, premium, dates, version+1. |
| TC-REN-008 | Decline renewal — inline action | High | OFFER_GENERATED renewal | 1. Click red X button | Renewal declined. Status → NOT_RENEWED. Policy unchanged. |
| TC-REN-009 | Confirm renewal — policy updates | Critical | Just confirmed renewal | 1. Check policy after renewal confirmation | Policy: status RENEWED, new premium, new coverage, new end date (1 year), version incremented. |
| TC-REN-010 | Renewal list — pagination | Medium | More than 10 renewals | 1. Navigate pages | Pagination works. |
| TC-REN-011 | Renewal list — previous vs new premium display | Medium | Renewal with different premiums | 1. View renewal | Previous and new premium shown side by side. Discount shown if applicable. |
| TC-REN-012 | Renewal API — GET /api/renewals | Critical | Renewals exist | 1. GET /api/renewals | 200 OK. Paginated list. |
| TC-REN-013 | Renewal API — GET /api/renewals/{id} | High | Renewal exists | 1. GET /api/renewals/1 | 200 OK. Full renewal detail. |
| TC-REN-014 | Renewal API — GET /api/renewals/customer/{id} | High | Customer has renewals | 1. GET /api/renewals/customer/1 | 200 OK. Customer's renewals. |
| TC-REN-015 | Renewal API — POST confirm | Critical | OFFER_GENERATED renewal | 1. POST /api/renewals/1/confirm | 200 OK. Status: RENEWED. |
| TC-REN-016 | Renewal API — POST decline | High | OFFER_GENERATED renewal | 1. POST /api/renewals/1/decline | 200 OK. Status: NOT_RENEWED. |
| TC-REN-017 | Confirm already-confirmed renewal | Medium | RENEWED renewal | 1. POST /api/renewals/1/confirm | Error: "Renewal already processed". |
| TC-REN-018 | Renewal — unauthorized role | High | Logged in as QA | 1. POST generate-offer with QA token | 403 Forbidden. Only ADMIN, SUPER_ADMIN, AGENT. |
| TC-REN-019 | Renewal pricing accuracy | Critical | Known previous premium | 1. Policy premium ₹10,000, same coverage, no discount | Renewal premium = ₹10,500 (5% increase). |
| TC-REN-020 | Renewal — customer can confirm | High | Logged in as Customer | 1. POST /api/renewals/1/confirm with Customer token | 200 OK. Customer role allowed to confirm. |

**Total: 20 test cases**
