# Test Cases — Authentication Module (TC-AUTH)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-AUTH-001 | Valid admin login | Critical | Admin user exists (admin@cis.com / Admin@123) | 1. Navigate to /login 2. Enter email: admin@cis.com 3. Enter password: Admin@123 4. Click "Sign In" | User redirected to /dashboard. Admin Dashboard displayed with stat cards. JWT token stored in localStorage. |
| TC-AUTH-002 | Valid customer login | Critical | Customer user exists | 1. Navigate to /login 2. Enter valid customer credentials 3. Click "Sign In" | User redirected to /dashboard. Customer Dashboard displayed with "My Policies" focus. |
| TC-AUTH-003 | Invalid password | Critical | Admin user exists | 1. Navigate to /login 2. Enter email: admin@cis.com 3. Enter password: wrongpass 4. Click "Sign In" | Error toast displayed: "Invalid credentials". User remains on /login. |
| TC-AUTH-004 | Invalid email | High | — | 1. Navigate to /login 2. Enter email: nonexistent@test.com 3. Enter password: Admin@123 4. Click "Sign In" | Error toast displayed: "Invalid credentials". User remains on /login. |
| TC-AUTH-005 | Empty email field | High | — | 1. Navigate to /login 2. Leave email empty 3. Enter password 4. Click "Sign In" | Form validation error: "Email is required". |
| TC-AUTH-006 | Empty password field | High | — | 1. Navigate to /login 2. Enter valid email 3. Leave password empty 4. Click "Sign In" | Form validation error: "Password is required". |
| TC-AUTH-007 | Both fields empty | Medium | — | 1. Navigate to /login 2. Click "Sign In" with both fields empty | Validation errors on both fields. |
| TC-AUTH-008 | Invalid email format | Medium | — | 1. Navigate to /login 2. Enter email: "notanemail" 3. Enter password 4. Click "Sign In" | Validation error: "Invalid email address". |
| TC-AUTH-009 | Role-based redirect — Underwriter | High | Underwriter user exists | 1. Login as Underwriter | Redirected to /dashboard. Underwriter Dashboard with review queue displayed. |
| TC-AUTH-010 | Role-based redirect — Claims Officer | High | Claims Officer user exists | 1. Login as Claims Officer | Redirected to /dashboard. Claims Dashboard with claims queue displayed. |
| TC-AUTH-011 | Role-based redirect — Agent | Medium | Agent user exists | 1. Login as Agent | Redirected to /dashboard. Generic Dashboard displayed. |
| TC-AUTH-012 | Role-based redirect — Finance | Medium | Finance user exists | 1. Login as Finance | Redirected to /dashboard. Generic Dashboard displayed. |
| TC-AUTH-013 | Role-based redirect — QA | Medium | QA user exists | 1. Login as QA | Redirected to /dashboard. Generic Dashboard displayed. |
| TC-AUTH-014 | Logout | Critical | User is logged in | 1. Click user menu in top-right 2. Click "Logout" | User redirected to /login. JWT token removed from localStorage. |
| TC-AUTH-015 | Access protected page without login | Critical | User is not logged in | 1. Navigate directly to /dashboard | User redirected to /login page. |
| TC-AUTH-016 | Access protected API without token | Critical | — | 1. Send GET /api/customers without Authorization header | 401 Unauthorized response. |
| TC-AUTH-017 | Access with expired token | High | Obtain an expired JWT | 1. Send GET /api/customers with expired Bearer token | 401 Unauthorized response. |
| TC-AUTH-018 | Access with malformed token | High | — | 1. Send GET /api/customers with Bearer "invalidtoken123" | 401 Unauthorized response. |
| TC-AUTH-019 | Role-based sidebar navigation — Admin | High | Logged in as Admin | 1. Observe sidebar | Sidebar shows: Dashboard, Customers, Products, Quotes, Applications, Underwriting, Policies, Payments, Renewals, Claims, Notifications, Audit Log. |
| TC-AUTH-020 | Role-based API access — Customer cannot access admin endpoints | Critical | Logged in as Customer | 1. Send GET /api/audit with Customer token | 403 Forbidden response. |
| TC-AUTH-021 | Password with special characters | Medium | User with special char password | 1. Login with password containing @#$%^&* | Login succeeds if credentials are valid. |
| TC-AUTH-022 | SQL injection in email field | Critical | — | 1. Enter email: "' OR 1=1 --" 2. Enter any password 3. Click Sign In | Login fails. No SQL error exposed. |
| TC-AUTH-023 | XSS in email field | Critical | — | 1. Enter email: "<script>alert('xss')</script>" 2. Click Sign In | Input sanitized. No script execution. |
| TC-AUTH-024 | Concurrent sessions | Medium | Valid credentials | 1. Login in browser A 2. Login in browser B with same credentials | Both sessions active. No conflict. |
| TC-AUTH-025 | Browser back after logout | Medium | User just logged out | 1. Logout 2. Click browser back button | User remains on /login or is redirected to /login. No access to protected content. |

**Total: 25 test cases**
