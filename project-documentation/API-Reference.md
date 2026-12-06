# API Reference — PolicyKart

**Base URL**: `http://localhost:8080` (dev) | `https://policykart-backend.onrender.com` (prod)
**Auth**: Bearer JWT token in `Authorization` header
**Response format**: All endpoints return `ApiResponse<T>` — `{ success, message, data, timestamp }`
**Interactive docs**: Swagger UI at `/swagger-ui.html`

---

## Authentication

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/login` | Public | Login with email/password, returns JWT |
| POST | `/api/auth/register` | Public | Register new user |
| POST | `/api/auth/logout` | Authenticated | Invalidate token |
| GET | `/api/auth/me` | Authenticated | Get current user profile |
| PUT | `/api/auth/profile` | Authenticated | Update profile |
| PUT | `/api/auth/password` | Authenticated | Change password |

**Login request**:
```json
{ "email": "admin@cis.com", "password": "Admin@123" }
```

**Login response** (`data` field):
```json
{
  "token": "eyJhbG...",
  "refreshToken": "eyJhbG...",
  "email": "admin@cis.com",
  "firstName": "System",
  "lastName": "Admin",
  "role": "ADMIN",
  "message": "Login successful"
}
```

---

## Health Check

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/health` | Public | Service health status |

---

## Customers

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/customers` | ADMIN, AGENT, QA | List all customers (paginated) |
| GET | `/api/customers/{id}` | ADMIN, AGENT, QA | Get customer by ID |
| POST | `/api/customers` | ADMIN, AGENT | Create customer |
| PUT | `/api/customers/{id}` | ADMIN, AGENT | Update customer |
| PATCH | `/api/customers/{id}/deactivate` | ADMIN | Deactivate customer (set status INACTIVE) |
| PATCH | `/api/customers/{id}/activate` | ADMIN | Activate customer (set status ACTIVE) |

**Query parameters** (GET list): `page`, `size`, `search`, `status`, `sortBy`, `sortDir`

---

## Products

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/products` | **Public** | List products (filterable by category) |
| GET | `/api/products/{id}` | **Public** | Get product by ID |
| GET | `/api/products/{id}/calculate-premium` | **Public** | Calculate premium for product |

**Query parameters** (GET list): `category` (HEALTH, LIFE, TERM, MOTOR, TRAVEL)
**Premium calculation params**: `customerAge`, `coverageAmount`, `policyDuration`, `hasRiders`, `hasAddOns`

**Premium response** (`data` field):
```json
{
  "productId": 1,
  "basePremium": 25000.00,
  "ageLoading": 1250.00,
  "riskLoading": 2500.00,
  "riderPremium": 2000.00,
  "addOnPremium": 1250.00,
  "discount": 0.00,
  "subtotal": 32000.00,
  "taxPercentage": 18,
  "taxAmount": 5760.00,
  "finalPremium": 37760.00,
  "monthlyPremium": 3146.67
}
```

---

## Quotes

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/quotes` | ADMIN, AGENT, CUSTOMER | Generate new quote |
| GET | `/api/quotes` | ADMIN, AGENT, UNDERWRITER, QA | List quotes (paginated) |
| GET | `/api/quotes/{id}` | ADMIN, AGENT, UNDERWRITER, QA, CUSTOMER | Get quote by ID |
| GET | `/api/quotes/customer/{customerId}` | ADMIN, AGENT, CUSTOMER | Get quotes for customer |
| PATCH | `/api/quotes/{id}/status` | ADMIN, AGENT | Update quote status |

---

## Applications

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/applications` | ADMIN, AGENT, CUSTOMER | Submit application |
| GET | `/api/applications` | ADMIN, AGENT, UNDERWRITER, QA | List applications |
| GET | `/api/applications/{id}` | ADMIN, AGENT, UNDERWRITER, QA, CUSTOMER | Get application by ID |
| GET | `/api/applications/customer/{customerId}` | ADMIN, AGENT, CUSTOMER | Get customer's applications |
| GET | `/api/applications/queue` | ADMIN, UNDERWRITER | Get underwriting queue |
| PATCH | `/api/applications/{id}/assign` | ADMIN | Assign to underwriter |
| PATCH | `/api/applications/{id}/status` | ADMIN, UNDERWRITER | Update application status |

---

## Underwriting

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/underwriting/reviews` | ADMIN, UNDERWRITER | List manual reviews |
| GET | `/api/underwriting/reviews/{id}` | ADMIN, UNDERWRITER | Get review by ID |
| GET | `/api/underwriting/reviews/application/{applicationId}` | ADMIN, UNDERWRITER, QA | Get review for application |
| POST | `/api/underwriting/reviews/{id}/decision` | ADMIN, UNDERWRITER | Submit review decision |

---

## Policies

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/policies/issue/{applicationId}` | ADMIN, UNDERWRITER | Issue policy from application |
| GET | `/api/policies` | All authenticated | List policies (paginated) |
| GET | `/api/policies/{id}` | Ownership check | Get policy by ID |
| GET | `/api/policies/customer/{customerId}` | Ownership check | Get customer's policies |
| PATCH | `/api/policies/{id}/activate` | ADMIN | Activate policy |
| GET | `/api/policies/{id}/document` | Ownership check | Get policy document |
| PATCH | `/api/policies/{id}/cancel` | ADMIN | Cancel policy |

---

## Payments

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/payments/initiate` | ADMIN, AGENT, CUSTOMER | Initiate payment |
| POST | `/api/payments/{id}/process` | ADMIN, AGENT, CUSTOMER | Process payment |
| GET | `/api/payments` | ADMIN, FINANCE, QA | List payments (paginated) |
| GET | `/api/payments/{id}` | Ownership check | Get payment by ID |
| GET | `/api/payments/policy/{policyId}` | Ownership check | Get payments for policy |
| GET | `/api/payments/customer/{customerId}` | Ownership check | Get customer's payments |

---

## Renewals

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/renewals/generate-offer` | ADMIN, AGENT | Generate renewal offer |
| GET | `/api/renewals` | ADMIN, AGENT, FINANCE, QA | List renewals (paginated) |
| GET | `/api/renewals/{id}` | Authenticated | Get renewal by ID |
| GET | `/api/renewals/customer/{customerId}` | Authenticated | Get customer's renewals |
| POST | `/api/renewals/{id}/confirm` | ADMIN, AGENT, CUSTOMER | Confirm renewal |
| POST | `/api/renewals/{id}/decline` | Authenticated | Decline renewal |

---

## Claims

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/claims` | ADMIN, AGENT, CUSTOMER | Submit claim |
| GET | `/api/claims` | ADMIN, CLAIMS_OFFICER, FINANCE, QA | List claims (paginated) |
| GET | `/api/claims/{id}` | Ownership check | Get claim by ID |
| GET | `/api/claims/customer/{customerId}` | Ownership check | Get customer's claims |
| GET | `/api/claims/policy/{policyId}` | Ownership check | Get claims for policy |
| GET | `/api/claims/queue` | ADMIN, CLAIMS_OFFICER | Get claims queue |
| POST | `/api/claims/{id}/investigate` | ADMIN, CLAIMS_OFFICER | Start investigation |
| POST | `/api/claims/{id}/decision` | ADMIN, CLAIMS_OFFICER | Approve/reject claim |
| POST | `/api/claims/{id}/settle` | ADMIN, CLAIMS_OFFICER | Settle claim |
| POST | `/api/claims/{id}/close` | ADMIN, CLAIMS_OFFICER | Close claim |

---

## Dashboard

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/dashboard/admin` | ADMIN | Admin KPIs and stats |
| GET | `/api/dashboard/customer/{customerId}` | Authenticated | Customer dashboard data |
| GET | `/api/dashboard/underwriter` | ADMIN, UNDERWRITER | Underwriter queue stats |
| GET | `/api/dashboard/claims` | ADMIN, CLAIMS_OFFICER | Claims queue stats |

---

## Notifications

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/notifications?userId={id}` | Authenticated | List notifications |
| GET | `/api/notifications/unread?userId={id}` | Authenticated | List unread notifications |
| GET | `/api/notifications/latest?userId={id}` | Authenticated | Latest 5 notifications |
| GET | `/api/notifications/count?userId={id}` | Authenticated | Unread count |
| PATCH | `/api/notifications/{id}/read` | Authenticated | Mark as read |
| POST | `/api/notifications/mark-all-read?userId={id}` | Authenticated | Mark all as read |

---

## Audit Log

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/audit` | ADMIN, QA | List audit entries (paginated) |
| GET | `/api/audit/entity/{entityType}` | ADMIN, QA | Filter by entity type |
| GET | `/api/audit/user/{userId}` | ADMIN, QA | Filter by user |
| POST | `/api/audit` | ADMIN | Create audit entry |

---

## Document Management

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/documents` | ADMIN, AGENT, CUSTOMER | Upload document (multipart) |
| GET | `/api/documents/customer/{customerId}` | ADMIN, AGENT, CUSTOMER, QA | List documents by customer |
| GET | `/api/documents/application/{applicationId}` | ADMIN, AGENT, UNDERWRITER, QA | List documents by application |
| GET | `/api/documents/claim/{claimId}` | ADMIN, CLAIMS_OFFICER, QA | List documents by claim |
| GET | `/api/documents/policy/{policyId}` | ADMIN, AGENT, QA | List documents by policy |
| GET | `/api/documents/{id}/download` | All authenticated | Download document file |
| PATCH | `/api/documents/{id}/verify` | ADMIN | Verify/reject document |
| DELETE | `/api/documents/{id}` | ADMIN | Delete document |

**Upload request** (multipart/form-data):
- `file` — the document file (PDF, JPEG, PNG, GIF, DOC, DOCX; max 10MB)
- `customerId` — customer ID (required)
- `documentType` — one of: IDENTITY, KYC, ADDRESS_PROOF, MEDICAL, APPLICATION, POLICY, PAYMENT_RECEIPT, CLAIM, SUPPORTING
- `applicationId`, `policyId`, `claimId` — optional association IDs

**Verify params**: `status` (VERIFIED, REJECTED), `remarks` (optional)

---

## Common HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created |
| 400 | Validation error (details in `message`) |
| 401 | Unauthorized (missing or invalid JWT) |
| 403 | Forbidden (insufficient role) |
| 404 | Resource not found |
| 409 | Conflict (duplicate email, etc.) |
| 500 | Internal server error |

## Pagination

List endpoints support standard pagination:

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number (0-indexed) |
| `size` | 20 | Items per page |
| `sort` | varies | Sort field and direction (e.g., `createdAt,desc`) |

Response includes pagination metadata in the `data` field when applicable.
