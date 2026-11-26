# Test Cases — Dashboards Module (TC-DASH)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-DASH-001 | Admin dashboard — stat cards | Critical | Data exists | 1. Login as Admin 2. View /dashboard | 8 stat cards: Total Customers, Active Policies, Pending Applications, Pending Claims, Total Premium Collected, Claims Settled, Upcoming Renewals, Total Quotes. |
| TC-DASH-002 | Admin dashboard — stat values accuracy | Critical | Known data in DB | 1. View admin dashboard | Stat values match actual DB counts (customers, policies, claims, etc.). |
| TC-DASH-003 | Admin dashboard — recent activity | High | Audit log entries exist | 1. View admin dashboard | "Recent Activity" section shows last 8 audit log entries with action badges, comments, user email, timestamp. |
| TC-DASH-004 | Admin dashboard — premium formatting | Medium | Payments exist | 1. View dashboard | Total Premium Collected shows ₹ format with Indian number grouping. |
| TC-DASH-005 | Customer dashboard — my policies | Critical | Logged as Customer with policies | 1. Login as Customer | Customer Dashboard shows: my policies, my claims, recent payments. |
| TC-DASH-006 | Customer dashboard — stats | High | Customer data exists | 1. View customer dashboard | Stats: active policies count, pending claims, total premium paid, next renewal date. |
| TC-DASH-007 | Underwriter dashboard — queue stats | High | Logged as Underwriter | 1. View underwriter dashboard | Shows: pending reviews, approved today, rejected today, risk assessment stats. |
| TC-DASH-008 | Claims dashboard — claims stats | High | Logged as Claims Officer | 1. View claims dashboard | Shows: open claims, under investigation, settled this month, settlement amount. |
| TC-DASH-009 | Generic dashboard — other roles | Medium | Logged as Agent/Finance/QA | 1. View dashboard | Generic dashboard displayed with appropriate messaging. |
| TC-DASH-010 | Dashboard — loading state | Medium | Slow connection | 1. View dashboard during data load | Skeleton loading cards shown. No layout shift when data loads. |
| TC-DASH-011 | Dashboard — trend indicators | Low | Stat cards with trends | 1. View admin dashboard | TrendingUp (green) and TrendingDown (red) icons with percentage. |
| TC-DASH-012 | Dashboard API — GET /api/dashboard/admin | Critical | Auth as Admin | 1. GET /api/dashboard/admin | 200 OK. DashboardStatsResponse with 15 fields. |
| TC-DASH-013 | Dashboard API — GET /api/dashboard/customer | High | Auth as Customer | 1. GET /api/dashboard/customer/{id} | 200 OK. Customer-specific stats. |
| TC-DASH-014 | Dashboard API — unauthorized | High | Auth as Customer | 1. GET /api/dashboard/admin with Customer token | 403 Forbidden. |
| TC-DASH-015 | Dashboard — dark mode | Medium | Dark mode active | 1. Toggle dark mode 2. View dashboard | All stat cards, activity section render correctly in dark theme. |

**Total: 15 test cases**
