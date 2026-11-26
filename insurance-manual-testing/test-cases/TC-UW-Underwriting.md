# Test Cases — Underwriting Module (TC-UW)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-UW-001 | View underwriter queue | Critical | Applications in MANUAL_REVIEW | 1. Login as Underwriter 2. Navigate to /underwriting | Queue displays applications needing manual review with risk scores, customer info, product, submission date. |
| TC-UW-002 | Review application detail | Critical | MANUAL_REVIEW application exists | 1. Click "Review" on queue item | Review page: application info (left), decision form (right). Risk score breakdown visible. |
| TC-UW-003 | Approve application | Critical | Reviewing an application | 1. View review page 2. Select decision: "Approve" 3. Add comments 4. Click "Submit Decision" | Application status → APPROVED. Success toast. Removed from queue. Policy issuance triggered. |
| TC-UW-004 | Reject application | Critical | Reviewing an application | 1. Select decision: "Reject" 2. Enter rejection reason (required) 3. Submit | Application status → REJECTED. Rejection reason stored. Customer notified. |
| TC-UW-005 | Request additional documents | High | Reviewing an application | 1. Select decision: "Request Documents" 2. Enter notes on what documents needed 3. Submit | Application status → DOCUMENTS_REQUESTED. Notes stored. |
| TC-UW-006 | Approve — rejection reason not required | Medium | Approving application | 1. Select "Approve" | Rejection reason field hidden or not required. Can approve without it. |
| TC-UW-007 | Reject — rejection reason required | High | Rejecting application | 1. Select "Reject" 2. Leave rejection reason empty 3. Submit | Validation error: "Rejection reason is required". |
| TC-UW-008 | Queue — empty state | Low | No MANUAL_REVIEW applications | 1. View /underwriting | "No applications pending review" message. |
| TC-UW-009 | Queue — risk score color coding | Medium | Applications with varying scores | 1. View queue | High risk (>60): red badge. Medium (31-60): amber. Low (≤30): green. |
| TC-UW-010 | Queue — sort by risk score | Medium | Multiple queue items | 1. View queue sorted by risk score | Highest risk first (default). |
| TC-UW-011 | Underwriter API — GET /api/underwriting/queue | Critical | MANUAL_REVIEW apps exist | 1. GET /api/underwriting/queue | 200 OK. List of applications needing review. |
| TC-UW-012 | Underwriter API — POST /api/underwriting/review/{id} approve | Critical | Application in queue | 1. POST with decision: "APPROVE" | 200 OK. Application approved. |
| TC-UW-013 | Underwriter API — POST /api/underwriting/review/{id} reject | Critical | Application in queue | 1. POST with decision: "REJECT", rejectionReason | 200 OK. Application rejected. |
| TC-UW-014 | Underwriter API — unauthorized role | High | Logged in as Customer | 1. GET /api/underwriting/queue with Customer token | 403 Forbidden. Only UNDERWRITER, ADMIN, SUPER_ADMIN. |
| TC-UW-015 | Review already-decided application | Medium | APPROVED application | 1. Try to POST review for approved app | Error: "Application already reviewed" or similar. |
| TC-UW-016 | Underwriter dashboard stats | High | Various application statuses | 1. Login as Underwriter 2. View dashboard | Stats: pending reviews count, approved today, rejected today, average processing time. |
| TC-UW-017 | Multiple underwriters — no double review | Medium | Two underwriters | 1. Underwriter A opens review 2. Underwriter B reviews same app | Only one decision recorded. Second attempt shows error or already-decided state. |
| TC-UW-018 | Queue pagination | Medium | More than 10 queue items | 1. Navigate pages in queue | Pagination works. |
| TC-UW-019 | Review page — customer medical history | High | Application with medical data | 1. View review page | Medical history clearly displayed for underwriter assessment. |
| TC-UW-020 | Approve triggers policy creation | Critical | Application approved | 1. Approve application 2. Check /policies | New policy created with PENDING_ISSUANCE or PENDING_PAYMENT status. |

**Total: 20 test cases**
