# Test Cases — Customer Management Module (TC-CUST)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-CUST-001 | Register new customer — all fields valid | Critical | Logged in as Admin/Agent | 1. Navigate to /customers/register 2. Fill all required fields (name, email, phone, DOB, gender, address) 3. Click "Register Customer" | Customer created. Success toast displayed. Redirected to customer list or detail. |
| TC-CUST-002 | Register customer — duplicate email | High | Customer with same email exists | 1. Navigate to /customers/register 2. Enter email of existing customer 3. Fill other fields 4. Submit | Error: "Email already registered". Customer not created. |
| TC-CUST-003 | Register customer — missing required fields | High | Logged in as Admin | 1. Navigate to /customers/register 2. Leave first name empty 3. Submit | Validation error on required fields. |
| TC-CUST-004 | Register customer — invalid email format | Medium | Logged in as Admin | 1. Enter email: "invalidemail" 2. Submit | Validation error: "Invalid email address". |
| TC-CUST-005 | Register customer — invalid phone number | Medium | Logged in as Admin | 1. Enter phone: "abc" 2. Submit | Validation error on phone field. |
| TC-CUST-006 | Register customer — future date of birth | Medium | Logged in as Admin | 1. Enter DOB in the future 2. Submit | Validation error: DOB must be in the past. |
| TC-CUST-007 | Register customer — underage (less than 18) | High | Logged in as Admin | 1. Enter DOB making customer under 18 2. Submit | Validation error or warning about age. |
| TC-CUST-008 | View customer list | Critical | Customers exist in DB | 1. Navigate to /customers | Customer list displayed with name, email, phone, status, registration date columns. |
| TC-CUST-009 | Customer list pagination | High | More than 10 customers | 1. Navigate to /customers 2. Click "Next" page | Second page of customers displayed. Page counter updates. |
| TC-CUST-010 | Customer list search | High | Customers exist | 1. Navigate to /customers 2. Type name in search box | Customer list filtered to matching results. |
| TC-CUST-011 | View customer detail | Critical | Customer exists | 1. Navigate to /customers 2. Click on a customer row | Customer detail page shows all info: personal, address, KYC, policies. |
| TC-CUST-012 | Customer detail — KYC section | High | Customer exists | 1. View customer detail | KYC section shows ID type, ID number, verification status. |
| TC-CUST-013 | Customer detail — associated policies | High | Customer has policies | 1. View customer detail | Policies section lists the customer's policies with status badges. |
| TC-CUST-014 | Register customer — long name | Low | Logged in as Admin | 1. Enter name with 100+ characters 2. Submit | Name accepted or truncated gracefully. No server error. |
| TC-CUST-015 | Register customer — special characters in name | Low | Logged in as Admin | 1. Enter name: "O'Brien-Smith" 2. Submit | Customer created successfully with special characters preserved. |
| TC-CUST-016 | Customer status display | Medium | Customers with various statuses | 1. View customer list | Status badges correctly show ACTIVE (green), INACTIVE (gray), KYC_PENDING (amber). |
| TC-CUST-017 | Customer API — GET /api/customers | Critical | Auth token, customers exist | 1. GET /api/customers with valid token | 200 OK. Paginated response with customer list. |
| TC-CUST-018 | Customer API — GET /api/customers/{id} | Critical | Customer exists | 1. GET /api/customers/1 | 200 OK. Customer details returned. |
| TC-CUST-019 | Customer API — GET /api/customers/{invalid} | Medium | — | 1. GET /api/customers/99999 | 404 Not Found or empty response. |
| TC-CUST-020 | Customer API — POST /api/customers (unauthorized role) | High | Logged in as QA | 1. POST /api/customers with QA token | 403 Forbidden. QA role cannot create customers. |
| TC-CUST-021 | Customer registration — all genders | Medium | Logged in as Admin | 1. Register customer with gender MALE 2. Register with FEMALE 3. Register with OTHER | All gender options accepted. |
| TC-CUST-022 | Customer list — empty state | Low | No customers in DB | 1. Navigate to /customers | Empty state message displayed: "No customers found". |
| TC-CUST-023 | Customer detail — back navigation | Low | Viewing customer detail | 1. Click browser back or breadcrumb | Returns to customer list with same page/filter state. |
| TC-CUST-024 | Register customer — address fields | Medium | Logged in as Admin | 1. Enter full address (street, city, state, pincode) 2. Submit | Address saved correctly. Visible on customer detail. |
| TC-CUST-025 | Register customer — nominee details | Medium | Logged in as Admin | 1. Enter nominee name, relationship, contact 2. Submit | Nominee info saved and visible on customer detail. |

**Total: 25 test cases**
