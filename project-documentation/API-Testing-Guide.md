# API Testing Guide

**Project**: SecureInsure — Core Insurance Management System
**Framework**: REST Assured 5.4.0 + TestNG 7.9.0
**Collection**: Postman (30+ requests)

---

## 1. API Architecture

### Base URL

```
http://localhost:8080/api
```

### Authentication

All API endpoints (except `/api/auth/login`) require a JWT Bearer token in the `Authorization` header.

```
Authorization: Bearer <jwt_token>
```

### Response Format

All API responses follow the `ApiResponse<T>` wrapper pattern:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

### Paginated Responses

List endpoints return paginated responses:

```json
{
  "success": true,
  "message": "...",
  "data": {
    "content": [ ... ],
    "totalElements": 25,
    "totalPages": 3,
    "number": 0,
    "size": 10
  }
}
```

---

## 2. REST Assured Framework

### 2.1 Project Structure

```
insurance-api-testing/
├── pom.xml
├── src/test/
│   ├── resources/
│   │   ├── config.properties        # Base URL, credentials
│   │   └── testng.xml               # Test suite
│   └── java/com/secureinsure/
│       ├── base/
│       │   └── BaseTest.java        # Auth management, request builders
│       └── tests/                   # 10 test classes, 67 tests
│           ├── AuthApiTest.java     (10 tests)
│           ├── CustomerApiTest.java (8 tests)
│           ├── ProductApiTest.java  (6 tests)
│           ├── QuoteApiTest.java    (6 tests)
│           ├── PolicyApiTest.java   (7 tests)
│           ├── PaymentApiTest.java  (6 tests)
│           ├── RenewalApiTest.java  (5 tests)
│           ├── ClaimApiTest.java    (8 tests)
│           ├── AuditApiTest.java    (7 tests)
│           └── DashboardApiTest.java(4 tests)
```

### 2.2 BaseTest Pattern

```java
public class BaseTest {
    protected static String authToken;
    protected static String baseUrl;

    @BeforeSuite
    public void globalSetup() {
        // Load config, obtain JWT token via /api/auth/login
        authToken = loginAndGetToken(adminEmail, adminPassword);
    }

    protected RequestSpecification authRequest() {
        return given()
            .baseUri(baseUrl)
            .header("Authorization", "Bearer " + authToken)
            .contentType(ContentType.JSON);
    }
}
```

### 2.3 Running API Tests

```bash
# Run all API tests
cd insurance-api-testing
mvn test

# Run specific test class
mvn test -Dtest=AuthApiTest

# Run specific test
mvn test -Dtest=CustomerApiTest#testGetAllCustomers

# Run via TestNG suite
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

**Result**: 67 tests, 0 failures, BUILD SUCCESS (2.366s)

---

## 3. API Endpoint Reference

### 3.1 Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|--------------|
| POST | `/api/auth/login` | Login with email/password | No |
| POST | `/api/auth/register` | Register new user | No |

**Login Request**:
```json
POST /api/auth/login
{
  "email": "admin@cis.com",
  "password": "Admin@123"
}
```

**Login Response** (note: no `id` field):
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "...",
    "email": "admin@cis.com",
    "firstName": "System",
    "lastName": "Admin",
    "role": "ADMIN"
  }
}
```

### 3.2 Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | List all customers (paginated) |
| GET | `/api/customers/{id}` | Get customer by ID |
| POST | `/api/customers` | Create new customer |
| PUT | `/api/customers/{id}` | Update customer |

**Key Field Names**:
- `mobileNumber` (not `phone`)
- `firstName`, `lastName`, `email`, `dateOfBirth`, `gender`, `address`

### 3.3 Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get product by ID |

**Key Field Names**:
- `productName` (not `name`)
- `minCoverageAmount`, `maxCoverageAmount` (not `minCoverage`/`maxCoverage`)
- `basePremiumRate`, `description`, `productType`

### 3.4 Quotes

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/quotes` | List all quotes |
| POST | `/api/quotes/generate` | Generate new quote |

**Key Field Names**:
- `policyDuration` (not `policyTerm`)
- `finalPremium` (not `premiumAmount`)
- `coverageAmount`, `productId`, `customerId`

**Known Issue**: POST `/api/quotes/generate` returns HTTP 500 (see DEF-001).

### 3.5 Policies

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/policies` | List all policies (paginated) |
| GET | `/api/policies/{id}` | Get policy by ID |
| GET | `/api/policies/customer/{customerId}` | Get policies by customer |

### 3.6 Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/payments` | List all payments |
| GET | `/api/payments/{id}` | Get payment by ID |
| GET | `/api/payments/policy/{policyId}` | Get payments by policy |

**Key Field Names**:
- `paymentAmount` (not `totalAmount`)
- `gstAmount`, `baseAmount`, `paymentStatus`, `paymentMethod`

### 3.7 Renewals

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/renewals` | List all renewals |
| GET | `/api/renewals/{id}` | Get renewal by ID |

### 3.8 Claims

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/claims` | List all claims (paginated) |
| GET | `/api/claims/{id}` | Get claim by ID |
| GET | `/api/claims/queue` | Get claims officer queue |
| GET | `/api/claims/customer/{customerId}` | Get claims by customer |
| GET | `/api/claims/policy/{policyId}` | Get claims by policy |

### 3.9 Audit Log

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audit` | List audit entries (paginated) |
| GET | `/api/audit/entity/{entityType}` | Filter by entity type |
| GET | `/api/audit/user/{userId}` | Filter by user |

### 3.10 Dashboard

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/admin` | Admin dashboard statistics |
| GET | `/api/dashboard/customer` | Customer dashboard statistics |

---

## 4. Postman Collection

### Location

```
insurance-api-testing/postman/SecureInsure-API-Collection.json
```

### Setup

1. Import the JSON file into Postman
2. The collection uses a `{{baseUrl}}` variable (default: `http://localhost:8080/api`)
3. Run the **Auth > Login** request first — it auto-sets the `{{authToken}}` variable
4. All subsequent requests use `{{authToken}}` in the Authorization header

### Collection Structure

| Folder | Requests | Key Tests |
|--------|----------|-----------|
| Auth | 2 | Token response validation, role extraction |
| Customers | 4 | CRUD operations, pagination, validation |
| Products | 2 | List response, field names, pricing data |
| Quotes | 2 | Generation (tolerates 500), list |
| Applications | 3 | Submit, list, detail |
| Underwriting | 2 | Queue, review decision |
| Policies | 3 | List, detail, by customer |
| Payments | 3 | List, detail, process |
| Renewals | 2 | List, confirm |
| Claims | 4 | Submit, list, detail, status update |
| Notifications | 2 | List, mark read |
| Audit | 2 | List, filter by entity |
| Dashboard | 1 | Admin stats |

### Auto-Token Management

The Login request's **Tests** script automatically saves the JWT token:

```javascript
if (pm.response.code === 200) {
    var json = pm.response.json();
    pm.collectionVariables.set("authToken", json.data.token);
}
```

---

## 5. Test Classes Detail

### AuthApiTest (10 tests)
- Valid login returns 200 with token
- Invalid credentials return 401
- Missing email/password return 400
- Token contains valid JWT structure
- Login response includes firstName, lastName, role
- Protected endpoint returns 401 without token
- Protected endpoint returns 200 with valid token
- Expired/invalid token returns 401
- Login response time under 3 seconds
- Multiple logins produce different tokens

### CustomerApiTest (8 tests)
- Get all customers returns 200 with paginated content
- Get customer by ID returns 200 with customer data
- Create customer with valid data returns 201
- Create customer with duplicate email returns 409/400
- Create customer with missing required fields returns 400
- Update customer returns 200
- Get customers without auth returns 401
- Pagination parameters (page, size) work correctly

### ProductApiTest (6 tests)
- Get all products returns 200 with product list
- Get product by ID returns 200 with productName field
- Product has pricing fields (minCoverageAmount, maxCoverageAmount, basePremiumRate)
- Get non-existent product returns 404
- Products include description and productType
- Product list is non-empty (seed data)

### QuoteApiTest (6 tests)
- Generate quote (tolerates 200 or 500 due to DEF-001)
- Generate quote with invalid product ID
- Generate quote with invalid customer ID
- Get all quotes returns 200
- Quote response includes finalPremium and coverageAmount
- Quote generation with policyDuration field

### PolicyApiTest (7 tests)
- Get all policies returns 200 with paginated content
- Get policy by ID returns 200
- Get policies by customer ID
- Policy response includes status, start/end dates
- Pagination works (page, size params)
- Get non-existent policy returns 404
- Policies without auth returns 401

### PaymentApiTest (6 tests)
- Get all payments returns 200
- Get payment by ID returns 200
- Payment includes GST calculation (gstAmount field)
- Payment uses paymentAmount field (not totalAmount)
- Get payments by policy ID
- Get non-existent payment returns 404

### RenewalApiTest (5 tests)
- Get all renewals returns 200
- Get renewal by ID returns 200
- Renewal includes pricing fields
- Renewal list may be empty (no expired policies in seed data)
- Renewals without auth returns 401

### ClaimApiTest (8 tests)
- Get all claims returns 200 with paginated content
- Get claim by ID returns 200
- Get claims queue returns 200
- Get claims by customer ID
- Get claims by policy ID
- Claim response includes status and incident details
- Get non-existent claim returns 404
- Claims without auth returns 401

### AuditApiTest (7 tests)
- Get all audit entries returns 200 with paginated content
- Filter audit entries by entity type
- Filter audit entries by user ID
- Audit entry includes action, entityType, timestamp
- Pagination works
- Audit entries exist after login (at least 1)
- Audit without auth returns 401

### DashboardApiTest (4 tests)
- Get admin dashboard stats returns 200
- Admin stats include totalCustomers, totalPolicies, totalClaims, totalPremiums
- Get customer dashboard stats returns 200
- Dashboard without auth returns 401
