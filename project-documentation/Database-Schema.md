# Database Schema — PolicyKart

**Database**: H2 Embedded (file-based)
**ORM**: Spring Data JPA / Hibernate 6.4.4
**DDL Strategy**: Auto-generated from JPA entities (`ddl-auto=update`)
**Total Entities**: 18

---

## Entity Relationship Diagram

```
┌──────────┐    1:1    ┌──────────┐    1:N    ┌──────────┐    1:1    ┌─────────────────┐
│   User   │──────────→│ Customer │──────────→│  Quote   │──────────→│ InsuranceApp    │
│          │           │          │           │          │           │                 │
│ email    │           │ customerId│          │ quoteNumber│         │ applicationNumber│
│ password │           │ firstName │          │ coverageAmt│         │ riskScore       │
│ role     │           │ lastName  │          │ premium    │         │ status          │
│ active   │           │ dob       │          │ status     │         │ underwriter     │
│ locked   │           │ mobile    │          └──────────┘           └────────┬────────┘
└──────────┘           │ income    │                                          │
                       └────┬─────┘                                   ┌──────▼──────┐
                            │                                         │ ManualReview │
                   ┌────────┼─────────┐                              │ priority     │
                   │        │         │                              │ riskScore    │
              1:N  │   1:N  │    1:N  │                              │ decision     │
                   ▼        ▼         ▼                              └──────────────┘
            ┌─────────┐ ┌──────┐ ┌─────────────┐
            │ Address  │ │ KYC  │ │   Nominee   │
            │ type     │ │ type │ │ fullName    │
            │ city     │ │ docNo│ │ relationship│
            │ state    │ │status│ │ percentage  │
            └─────────┘ └──────┘ └─────────────┘

Customer ──1:N──→ Policy ──1:N──→ Payment
                     │
                     ├──1:N──→ Renewal
                     ├──1:N──→ Claim
                     └──1:N──→ Document

InsuranceProduct ──1:N──→ ProductCoverage
                 ──1:N──→ ProductRider

Notification (linked by User)
AuditLog (standalone)
```

---

## Table Definitions

### 1. User

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-generated | Primary key |
| email | VARCHAR(150) | NOT NULL, UNIQUE | Login email |
| password | VARCHAR(255) | NOT NULL | BCrypt-hashed password |
| first_name | VARCHAR(100) | NOT NULL | First name |
| last_name | VARCHAR(100) | NOT NULL | Last name |
| role | VARCHAR(20) | NOT NULL, ENUM | SUPER_ADMIN, ADMIN, CUSTOMER, AGENT, UNDERWRITER, CLAIMS_OFFICER, FINANCE, QA |
| active | BOOLEAN | NOT NULL, default true | Account active flag |
| failed_login_attempts | INTEGER | default 0 | Failed login counter |
| locked_until | TIMESTAMP | nullable | Account lockout expiry |
| created_at | TIMESTAMP | NOT NULL, immutable | Creation timestamp |
| updated_at | TIMESTAMP | nullable | Last update timestamp |

### 2. Customer

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| customer_id | VARCHAR(20) | NOT NULL, UNIQUE | Business key (CUS-XXXXX) |
| user_id | BIGINT | FK → User | Linked user account |
| first_name | VARCHAR(100) | NOT NULL | First name |
| middle_name | VARCHAR(100) | nullable | Middle name |
| last_name | VARCHAR(100) | NOT NULL | Last name |
| date_of_birth | DATE | NOT NULL | Date of birth |
| gender | VARCHAR(10) | ENUM | MALE, FEMALE, OTHER |
| marital_status | VARCHAR(15) | ENUM | SINGLE, MARRIED, DIVORCED, WIDOWED |
| nationality | VARCHAR(50) | nullable | Nationality |
| occupation | VARCHAR(100) | nullable | Occupation |
| annual_income | DECIMAL(15,2) | nullable | Annual income |
| mobile_number | VARCHAR(15) | NOT NULL | Phone number |
| email | VARCHAR(150) | NOT NULL, UNIQUE | Email address |
| customer_type | VARCHAR(30) | nullable | Customer classification |
| status | VARCHAR(15) | ENUM | ACTIVE, INACTIVE, SUSPENDED, BLACKLISTED |
| created_at | TIMESTAMP | immutable | Registration date |

### 3. InsuranceProduct

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| product_code | VARCHAR(20) | NOT NULL, UNIQUE | Product code (PRD-XXXXX) |
| product_name | VARCHAR(150) | NOT NULL | Display name |
| category | VARCHAR(10) | NOT NULL, ENUM | LIFE, HEALTH, AUTO, HOME, TRAVEL |
| description | VARCHAR(2000) | nullable | Product description |
| insurance_provider | VARCHAR(150) | nullable | Provider name |
| coverage_type | VARCHAR(50) | nullable | Coverage type |
| min_age / max_age | INTEGER | nullable | Eligible age range |
| min_coverage_amount | DECIMAL(15,2) | nullable | Minimum coverage |
| max_coverage_amount | DECIMAL(15,2) | nullable | Maximum coverage |
| base_premium | DECIMAL(12,2) | nullable | Base premium amount |
| policy_duration | INTEGER | nullable | Duration in years |
| waiting_period | INTEGER | nullable | Waiting period in days |
| deductible | DECIMAL(12,2) | nullable | Deductible amount |
| co_payment | DECIMAL(5,2) | nullable | Co-payment percentage |
| status | VARCHAR(10) | ENUM | ACTIVE, DISCONTINUED |

### 4. Quote

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| quote_number | VARCHAR(20) | NOT NULL, UNIQUE | Quote reference (QOT-XXXXX) |
| customer_id | BIGINT | FK → Customer | Customer reference |
| product_id | BIGINT | FK → InsuranceProduct | Product reference |
| coverage_amount | DECIMAL(15,2) | | Selected coverage |
| policy_duration | INTEGER | | Duration in years |
| start_date / end_date | DATE | | Coverage period |
| customer_age | INTEGER | | Age at quote time |
| base_premium | DECIMAL(12,2) | | Base premium |
| age_loading | DECIMAL(12,2) | | Age-based adjustment |
| risk_loading | DECIMAL(12,2) | | Risk-based adjustment |
| rider_premium | DECIMAL(12,2) | | Additional rider cost |
| tax_amount | DECIMAL(12,2) | | Tax (GST 18%) |
| discount | DECIMAL(12,2) | | Discounts applied |
| final_premium | DECIMAL(12,2) | | Total premium |
| status | VARCHAR(15) | ENUM | DRAFT, ACTIVE, EXPIRED, CONVERTED, CANCELLED |

### 5. InsuranceApplication

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| application_number | VARCHAR(20) | NOT NULL, UNIQUE | Reference (APP-XXXXX) |
| quote_id | BIGINT | FK → Quote | Source quote |
| customer_id | BIGINT | FK → Customer | Applicant |
| product_id | BIGINT | FK → InsuranceProduct | Applied product |
| medical_declaration | TEXT | nullable | Health declarations |
| risk_information | TEXT | nullable | Risk details |
| assigned_underwriter_id | BIGINT | FK → User | Assigned reviewer |
| risk_score | INTEGER | nullable | Calculated risk score (0-100) |
| status | VARCHAR(25) | NOT NULL, ENUM | SUBMITTED, UNDER_REVIEW, DOCUMENTS_REQUIRED, APPROVED, REJECTED, WITHDRAWN |
| remarks | VARCHAR(1000) | nullable | Review remarks |
| submission_date | TIMESTAMP | | Submission timestamp |

### 6. ManualReview

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| application_id | BIGINT | FK → InsuranceApplication | Reviewed application |
| review_type | VARCHAR(50) | | Type of review |
| trigger_reason | VARCHAR(500) | | Why review was triggered |
| risk_score | INTEGER | | Calculated risk score |
| priority | VARCHAR(10) | NOT NULL, ENUM | LOW, MEDIUM, HIGH, CRITICAL |
| assigned_reviewer_id | BIGINT | FK → User | Assigned underwriter |
| status | VARCHAR(25) | NOT NULL, ENUM | PENDING, IN_PROGRESS, COMPLETED, ESCALATED |
| decision | VARCHAR(50) | | Approve/Reject/Escalate |
| decision_reason | VARCHAR(1000) | | Rationale |

### 7. Policy

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| policy_number | VARCHAR(20) | NOT NULL, UNIQUE | Policy reference (POL-XXXXX) |
| application_id | BIGINT | FK → InsuranceApplication | Source application |
| customer_id | BIGINT | FK → Customer | Policy holder |
| product_id | BIGINT | FK → InsuranceProduct | Insurance product |
| coverage_amount | DECIMAL(15,2) | | Coverage amount |
| premium_amount | DECIMAL(12,2) | | Premium amount |
| start_date / end_date | DATE | | Coverage period |
| policy_duration | INTEGER | | Duration in years |
| status | VARCHAR(20) | NOT NULL, ENUM | DRAFT, ACTIVE, EXPIRED, CANCELLED, LAPSED, SURRENDERED |

### 8. Payment

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| payment_reference | VARCHAR(30) | NOT NULL, UNIQUE | Payment reference (PAY-XXXXX) |
| customer_id | BIGINT | FK → Customer | Payer |
| policy_id | BIGINT | FK → Policy | Associated policy |
| payment_amount | DECIMAL(12,2) | NOT NULL | Total payment |
| premium_amount | DECIMAL(12,2) | | Premium portion |
| tax_amount | DECIMAL(12,2) | | Tax portion |
| payment_method | VARCHAR(15) | ENUM | CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, WALLET |
| payment_date | TIMESTAMP | | Payment timestamp |
| status | VARCHAR(15) | NOT NULL, ENUM | PENDING, COMPLETED, FAILED, REFUNDED |

### 9. Renewal

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| policy_id | BIGINT | FK → Policy | Policy to renew |
| customer_id | BIGINT | FK → Customer | Policy holder |
| previous_coverage / renewal_coverage | DECIMAL(15,2) | | Coverage comparison |
| previous_premium / renewal_premium | DECIMAL(12,2) | | Premium comparison |
| renewal_date / expiry_date | DATE | | Renewal period |
| discount | DECIMAL(12,2) | | Applied discount |
| status | VARCHAR(25) | NOT NULL, ENUM | UPCOMING, OFFER_SENT, CONFIRMED, DECLINED, EXPIRED, COMPLETED |

### 10. Claim

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK | Primary key |
| claim_number | VARCHAR(20) | NOT NULL, UNIQUE | Claim reference (CLM-XXXXX) |
| policy_id | BIGINT | FK → Policy | Associated policy |
| customer_id | BIGINT | FK → Customer | Claimant |
| claim_type / claim_category | VARCHAR(50) | | Classification |
| incident_date | DATE | | Incident date |
| incident_description | TEXT | | Incident details |
| claim_amount | DECIMAL(12,2) | | Estimated loss |
| requested_amount | DECIMAL(12,2) | | Amount requested |
| approved_amount | DECIMAL(12,2) | | Amount approved |
| assigned_officer_id | BIGINT | FK → User | Claims officer |
| status | VARCHAR(25) | NOT NULL, ENUM | FILED, UNDER_REVIEW, INVESTIGATION, APPROVED, REJECTED, SETTLEMENT_PENDING, SETTLED, CLOSED |

### 11–18. Supporting Tables

| Table | Key Fields | Linked To |
|-------|-----------|-----------|
| **CustomerAddress** | addressType, city, state, pinCode | Customer (N:1) |
| **CustomerKYC** | documentType, documentNumber, kycStatus | Customer (N:1) |
| **Nominee** | fullName, relationship, percentage | Customer (N:1) |
| **Document** | documentType, fileName, filePath, verificationStatus | Customer, Application, Policy, Claim |
| **ProductCoverage** | coverageName, coverageAmount, isIncluded | InsuranceProduct (N:1) |
| **ProductRider** | riderName, riderPremium, isOptional | InsuranceProduct (N:1) |
| **Notification** | type, title, message, read | User (N:1) |
| **AuditLog** | action, entityType, entityId, userId, timestamp | Standalone |

---

## Seed Data

`DataSeeder.java` runs on application startup and creates:

- **8 users** (one per role, all with pre-configured credentials)
- **5 insurance products** (Life, Health, Auto, Home, Travel with coverages and riders)
- **Sample customers** with linked addresses, KYC, and nominees
- **Sample policies, quotes, claims, payments** for demo scenarios
- **Notifications and audit log entries** for realistic dashboards
