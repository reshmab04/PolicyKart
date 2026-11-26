# Test Cases — Insurance Applications Module (TC-APP)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-APP-001 | Submit application from quote | Critical | GENERATED quote exists | 1. Navigate to /applications/submit?quoteId=1 2. Review pre-filled data 3. Confirm medical history questions 4. Submit | Application created with SUBMITTED status. Success toast. Redirected to application detail. |
| TC-APP-002 | View application list | Critical | Applications exist | 1. Navigate to /applications | Table with: app ID, customer, product, coverage, status, submission date. |
| TC-APP-003 | View application detail | Critical | Application exists | 1. Click on application row | Detail page: customer info, product, coverage, premium, status timeline, medical history, risk score (if assessed). |
| TC-APP-004 | Application list — status filter | High | Various status applications | 1. Filter by SUBMITTED | Only submitted applications shown. |
| TC-APP-005 | Application list — pagination | Medium | More than 10 applications | 1. Navigate pages | Pagination works correctly. |
| TC-APP-006 | Application status badges | High | Applications in various statuses | 1. View list | Badges: SUBMITTED (blue), UNDER_REVIEW (amber), APPROVED (green), REJECTED (red), MANUAL_REVIEW (purple). |
| TC-APP-007 | Application detail — risk score display | High | Application has risk score | 1. View application detail | Risk score shown with progress bar: green (0-30), amber (31-60), red (61-100). |
| TC-APP-008 | Application — auto risk assessment | Critical | New application submitted | 1. Submit application | Backend automatically calculates risk score from age + medical + claims history + coverage. Score stored. |
| TC-APP-009 | Application — high risk triggers manual review | Critical | Applicant with risk score > 60 | 1. Submit application for high-risk customer | Application status set to MANUAL_REVIEW. Appears in underwriter queue. |
| TC-APP-010 | Application — low risk auto-approved | High | Applicant with risk score ≤ 60 | 1. Submit application for low-risk customer | Application status set to APPROVED (or proceeds to policy issuance). |
| TC-APP-011 | Application API — POST /api/applications | Critical | Valid quote | 1. POST with quoteId, medical history fields | 201 Created. Application with risk score. |
| TC-APP-012 | Application API — GET /api/applications | Critical | Applications exist | 1. GET /api/applications | 200 OK. Paginated list. |
| TC-APP-013 | Application API — GET /api/applications/{id} | High | Application exists | 1. GET /api/applications/1 | 200 OK. Full application detail with risk assessment. |
| TC-APP-014 | Application — duplicate submission from same quote | High | Quote already has application | 1. Try to submit another application for same quote | Error: "Application already exists for this quote" or similar. |
| TC-APP-015 | Application — medical history fields | High | Submitting application | 1. Fill medical history (pre-existing conditions, smoking, alcohol, family history) | All fields saved. Visible on application detail. |
| TC-APP-016 | Submit application — customer unauthorized role | High | Logged in as Finance | 1. POST /api/applications with Finance token | 403 Forbidden. Finance cannot submit applications. |
| TC-APP-017 | Application detail — navigate to quote | Medium | Application with linked quote | 1. View application detail 2. Click quote reference | Navigates to associated quote detail. |
| TC-APP-018 | Application detail — navigate to customer | Medium | Application exists | 1. View application detail 2. Click customer name | Navigates to customer detail page. |
| TC-APP-019 | Application — risk score breakdown | Medium | Application has risk score | 1. View application detail | Risk breakdown: age component (0-50), medical (0-25), claims (0-20), coverage (0-15). |
| TC-APP-020 | Application list — empty state | Low | No applications | 1. Navigate to /applications | Empty state: "No applications found". |

**Total: 20 test cases**
