# Test Cases — Audit Log Module (TC-AUDIT)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-AUDIT-001 | View audit log page | Critical | Audit entries exist | 1. Navigate to /audit | Table: expand chevron, action badge, user (email + role), entity (type + ID), result badge, timestamp. |
| TC-AUDIT-002 | Audit log — entity type filter | High | Entries for various entities | 1. Select filter: "Policy" | Only POLICY entity entries shown. |
| TC-AUDIT-003 | Audit log — All Entities filter | Medium | Various entries | 1. Select "All Entities" | All audit entries displayed (default). |
| TC-AUDIT-004 | Expandable row detail | Critical | Audit entries exist | 1. Click on a row | Row expands showing: comments, IP address, old value (if present), new value (if present). |
| TC-AUDIT-005 | Collapse expanded row | Medium | Row is expanded | 1. Click expanded row again | Row collapses. Chevron changes from up to down. |
| TC-AUDIT-006 | Action badges | High | Various actions | 1. View audit log | Color-coded badges: LOGIN (blue), CREATE_POLICY (green), PROCESS_PAYMENT (indigo), SUBMIT_CLAIM (amber), APPROVE_CLAIM (green), REJECT_CLAIM (red), GENERATE_RENEWAL (orange). |
| TC-AUDIT-007 | Result badges | High | Entries with results | 1. View log | SUCCESS: green badge. Other results: red badge. |
| TC-AUDIT-008 | Pagination | High | More than 15 entries | 1. Navigate pages | Shows "Showing 1-15 of N". Previous/Next buttons work. |
| TC-AUDIT-009 | Audit log — user info display | Medium | Entries exist | 1. View log | User email (bold) and role (muted) shown per entry. |
| TC-AUDIT-010 | Audit log — timestamp format | Medium | Entries exist | 1. View log | Timestamp in "24 Nov, 08:10 pm" format (Indian locale). |
| TC-AUDIT-011 | Audit log — empty state | Low | No audit entries | 1. View /audit | ScrollText icon, "No audit logs", "System activity will be logged here". |
| TC-AUDIT-012 | Audit API — GET /api/audit | Critical | Entries exist | 1. GET /api/audit | 200 OK. Paginated audit logs sorted by timestamp DESC. |
| TC-AUDIT-013 | Audit API — GET /api/audit/entity/{type} | High | Entries for entity | 1. GET /api/audit/entity/POLICY | 200 OK. Only POLICY entries. |
| TC-AUDIT-014 | Audit API — GET /api/audit/user/{id} | High | Entries by user | 1. GET /api/audit/user/1 | 200 OK. Only user 1's entries. |
| TC-AUDIT-015 | Audit API — unauthorized role | Critical | Logged in as Customer | 1. GET /api/audit with Customer token | 403 Forbidden. Only SUPER_ADMIN, ADMIN, QA allowed. |
| TC-AUDIT-016 | Audit log — entity filter + pagination | Medium | Filtered entries > 15 | 1. Filter by entity 2. Navigate pages | Pagination respects filter. Reset to page 1 on filter change. |
| TC-AUDIT-017 | Audit log — responsive layout | Low | Entries exist | 1. View at mobile width | Entity and Result columns hidden. Table scrollable. |
| TC-AUDIT-018 | Audit entry — old/new value display | Medium | Entry with value changes | 1. Expand entry with old/new values | Code-formatted values shown with labels. |
| TC-AUDIT-019 | Audit log — only one row expanded at a time | Low | Multiple entries | 1. Expand row A 2. Click row B | Row A collapses. Row B expands. |
| TC-AUDIT-020 | Audit log — filter entity types exhaustive | Medium | Various entries | 1. Test each filter: USER, POLICY, PAYMENT, CLAIM, RENEWAL, APPLICATION, QUOTE | Each filter returns correct subset. |

**Total: 20 test cases**
