# TC-SEC: Security Testing — Phase 3

## Account Lockout

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-001 | Login with wrong password shows remaining attempts | 1. Go to login page 2. Enter valid email, wrong password 3. Submit | Error shows "X attempt(s) remaining" | High |
| TC-SEC-002 | Failed attempt counter decrements correctly | 1. Enter wrong password 5 times 2. Observe messages | Counter goes 4→3→2→1→locked | High |
| TC-SEC-003 | Account locks after 5 failed attempts | 1. Enter wrong password 5 times | Error: "Account locked due to 5 failed login attempts" | High |
| TC-SEC-004 | Locked account rejects correct password | 1. Lock account with 5 wrong attempts 2. Enter correct password | Error: "Account is locked. Try again in X minute(s)" | High |
| TC-SEC-005 | Account unlocks after 15 minutes | 1. Lock account 2. Wait 15 min 3. Login with correct password | Login succeeds, counter resets | High |
| TC-SEC-006 | Successful login resets failed attempts | 1. Enter wrong password 2 times 2. Enter correct password 3. Enter wrong password | Counter restarts from 4 remaining | Medium |

## Rate Limiting

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-007 | Auth endpoints limited to 10 req/min | 1. Send 11 rapid login requests via API | 11th request returns HTTP 429 | High |
| TC-SEC-008 | General API limited to 60 req/min | 1. Send 61 rapid API requests | 61st request returns HTTP 429 | High |
| TC-SEC-009 | Rate limit error message is JSON | 1. Trigger rate limit | Response: {"success":false,"message":"Too many requests..."} | Medium |
| TC-SEC-010 | Rate limit resets after 1 minute | 1. Trigger rate limit 2. Wait 60s 3. Retry | Request succeeds | Medium |
| TC-SEC-011 | Frontend displays rate limit error | 1. Trigger rate limit on login page | Toast/error shows "Too many requests" | Medium |

## Security Headers

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-012 | X-Frame-Options: DENY present | 1. Check response headers | X-Frame-Options: DENY | High |
| TC-SEC-013 | X-Content-Type-Options: nosniff present | 1. Check response headers | X-Content-Type-Options: nosniff | High |
| TC-SEC-014 | Strict-Transport-Security present | 1. Check response headers | HSTS header with max-age=31536000 | Medium |
| TC-SEC-015 | Referrer-Policy present | 1. Check response headers | Referrer-Policy: strict-origin-when-cross-origin | Medium |
| TC-SEC-016 | Permissions-Policy restricts features | 1. Check response headers | camera=(), microphone=(), etc. | Medium |

## IDOR Prevention

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-017 | Customer cannot access another customer's policy | 1. Login as Customer A 2. GET /api/policies/{customerB-policyId} | HTTP 403 Forbidden | High |
| TC-SEC-018 | Customer cannot access another customer's claims | 1. Login as Customer A 2. GET /api/claims/{customerB-claimId} | HTTP 403 Forbidden | High |
| TC-SEC-019 | Customer cannot access another customer's payments | 1. Login as Customer A 2. GET /api/payments/{customerB-paymentId} | HTTP 403 Forbidden | High |
| TC-SEC-020 | Admin can access any customer's policy | 1. Login as Admin 2. GET /api/policies/{anyPolicyId} | HTTP 200 OK | High |
| TC-SEC-021 | Customer can access own policy | 1. Login as Customer 2. GET /api/policies/{ownPolicyId} | HTTP 200 OK with policy data | High |
| TC-SEC-022 | Staff roles can access all resources | 1. Login as Agent/Underwriter/Claims Officer 2. Access any resource | HTTP 200 OK | Medium |

## Environment & Secrets

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-023 | .env file not in git | 1. Run git status 2. Check .gitignore | .env is listed in .gitignore and not tracked | High |
| TC-SEC-024 | .env.example has no real secrets | 1. Read .env.example | JWT_SECRET value is empty placeholder | High |
| TC-SEC-025 | Application starts without .env | 1. Remove .env 2. Start backend | Backend starts with random JWT key (warning logged) | Medium |
| TC-SEC-026 | H2 console requires SUPER_ADMIN role | 1. Login as Customer 2. Access /h2-console | HTTP 403 Forbidden | High |

## File Upload Validation (preparation for future uploads)

| Test Case ID | Description | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-SEC-027 | PDF upload accepted | 1. Upload valid PDF under 10MB | Upload succeeds | Medium |
| TC-SEC-028 | Executable file rejected | 1. Upload .exe file | Error: "File extension not allowed" | High |
| TC-SEC-029 | File over 10MB rejected | 1. Upload 15MB file | Error: "File size exceeds maximum" | Medium |
| TC-SEC-030 | Path traversal in filename rejected | 1. Upload file named "../../etc/passwd" | Error: "path traversal detected" | High |
