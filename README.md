# PolicyKart — Core Insurance Management System

A full-stack, enterprise-grade insurance management platform covering the complete policy lifecycle — from customer registration and quote generation through underwriting, policy issuance, payments, renewals, and claims settlement.

Built with **Java 21 / Spring Boot 3.2** (backend) and **React 19 / TypeScript / Vite 8** (frontend), featuring 12 integrated modules, 8 user roles with tailored dashboards, and comprehensive QA coverage.

---

## Features

| Module | Description |
|--------|-------------|
| Authentication | JWT-based auth with BCrypt passwords, role-based access, account lockout |
| Customer Management | Multi-step registration wizard, KYC verification, document uploads |
| Product Catalog | 5 insurance types (Life, Health, Auto, Home, Travel), product comparison |
| Quote Engine | Real-time premium calculation with risk factors and coverage selection |
| Application Processing | Application submission, document collection, status pipeline |
| Underwriting | Automated risk scoring, review queue, approve/reject/request-docs workflow |
| Policy Administration | Policy issuance, endorsements, cancellation, lifecycle timeline |
| Payment Processing | Mock payment gateway, invoices, receipts, payment history |
| Renewals | Automated renewal detection, offer generation, renewal management |
| Claims Management | Claim submission wizard, investigation workflow, settlement tracking |
| Notifications | In-app alerts with unread count, categorized by policy/payment/claim events |
| Audit Trail | Comprehensive logging with user/action/module filtering |

## Tech Stack

| Layer | Technologies |
|-------|-------------|
| **Frontend** | React 19, TypeScript, Vite 8, Tailwind CSS v4, shadcn/ui (base-nova), ApexCharts |
| **Backend** | Java 21, Spring Boot 3.2.5, Spring Security, Spring Data JPA, Lombok, SpringDoc OpenAPI |
| **Database** | H2 Embedded (file-based), JPA/Hibernate ORM |
| **Auth** | JWT (JJWT 0.12.5), BCrypt password encoding, refresh tokens |
| **Testing** | JUnit 5, Mockito, Spring Boot Test, REST Assured, Selenium WebDriver, TestNG |
| **CI/CD** | GitHub Actions (3 workflows), Docker, Render (backend), Vercel (frontend) |
| **Cost** | $0 — all free tier services |

## Quick Start

### Prerequisites

- Java 21 (OpenJDK / Temurin)
- Maven 3.9+
- Node.js 20+

### Backend

```bash
cd insurance-backend
export JAVA_HOME=~/.local/java/jdk-21.0.2.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:~/.local/maven/apache-maven-3.9.6/bin:$PATH"
mvn spring-boot:run
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console
- Health Check: http://localhost:8080/api/health

### Frontend

```bash
cd insurance-frontend
npm install
npm run dev
```

- App: http://localhost:5173
- Landing page at `/`, login at `/login`, features at `/features`
- Vite proxy forwards `/api` to Spring Boot on port 8080

## Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| Super Admin | superadmin@cis.com | Admin@123 |
| Admin | admin@cis.com | Admin@123 |
| Customer | john.doe@email.com | Customer@123 |
| Agent | agent@cis.com | Agent@123 |
| Underwriter | underwriter@cis.com | Under@123 |
| Claims Officer | claims@cis.com | Claims@123 |
| Finance | finance@cis.com | Finance@123 |
| QA Tester | qa@cis.com | Tester@123 |

Each role has a tailored dashboard, navigation sidebar, and access level. Quick-fill buttons on the login page let you switch roles instantly.

## Project Structure

```
CoreInsuranceSystem/
├── insurance-backend/           # Java Spring Boot REST API
│   ├── src/main/java/           # 97 source files (18 entities, 14 controllers, 15 services)
│   └── src/test/java/           # 43 test files (63+ unit/integration tests)
├── insurance-frontend/          # React TypeScript SPA
│   └── src/
│       ├── pages/               # 34 page components across 12 modules
│       ├── components/          # 31 shared + UI components
│       ├── contexts/            # Auth context with JWT management
│       ├── services/            # API client per module (Axios + typed functions)
│       └── hooks/               # useAuth, useTheme, useRoleAccess
├── insurance-automation/        # Selenium WebDriver + TestNG (POM framework)
├── insurance-api-testing/       # REST Assured + Postman collections
├── insurance-manual-testing/    # 15 test case files + UAT plans and reports
├── insurance-database/          # Schema DDL and seed scripts
├── project-documentation/       # Architecture, API, testing, and deployment docs
├── .github/workflows/           # 3 CI/CD pipelines (CI, security scan, preview)
├── render.yaml                  # Render free tier deployment blueprint
└── Dockerfile                   # Backend multi-stage Docker build
```

## Architecture

```
┌─────────────────────┐         ┌───────────────────────────────────┐
│   React Frontend    │  /api   │       Spring Boot Backend         │
│   (Vite + TS)       │────────→│                                   │
│                     │         │  ┌─────────┐  ┌───────────────┐   │
│  Landing Page       │         │  │ Security │  │  Controllers  │   │
│  Login              │  JWT    │  │  Filter  │→ │  (14 REST)    │   │
│  Dashboard (×5)     │←────────│  └─────────┘  └───────┬───────┘   │
│  Module Pages (×29) │         │                       │           │
│                     │         │               ┌───────▼───────┐   │
│  shadcn/ui + Tailwind│        │               │   Services    │   │
│  ApexCharts          │        │               │  (15 classes) │   │
│  React Query         │        │               └───────┬───────┘   │
└─────────────────────┘         │               ┌───────▼───────┐   │
                                │               │  Repositories │   │
                                │               │  (JPA/H2 DB)  │   │
                                │               └───────────────┘   │
                                └───────────────────────────────────┘
```

## API Endpoints Overview

All responses wrapped in `ApiResponse<T>` with `success`, `message`, `data` fields.

| Module | Endpoints | Auth |
|--------|-----------|------|
| Auth | POST `/api/auth/login`, `/api/auth/register`, `/api/auth/refresh` | Public |
| Health | GET `/api/health` | Public |
| Customers | CRUD `/api/customers/**` | ADMIN, AGENT |
| Products | CRUD `/api/products/**` | All authenticated |
| Quotes | CRUD `/api/quotes/**`, POST `/api/quotes/calculate` | All authenticated |
| Applications | CRUD `/api/applications/**` | All authenticated |
| Underwriting | GET/PUT `/api/underwriting/**` | UNDERWRITER, ADMIN |
| Policies | CRUD `/api/policies/**` | All authenticated |
| Payments | CRUD `/api/payments/**`, POST `/api/payments/process` | All authenticated |
| Renewals | CRUD `/api/renewals/**` | All authenticated |
| Claims | CRUD `/api/claims/**` | All authenticated |
| Dashboard | GET `/api/dashboard/admin`, `/customer/{id}`, `/underwriter`, `/claims` | Role-specific |
| Notifications | GET `/api/notifications` | All authenticated |
| Audit | GET `/api/audit/**` | ADMIN, QA |

Full API documentation available at `/swagger-ui.html` when the backend is running.

## Testing

| Category | Count | Framework |
|----------|-------|-----------|
| Unit Tests | 63+ | JUnit 5, Mockito |
| Integration Tests | 8 | Spring Boot Test, MockMvc |
| UAT Scenarios | 26 (all passing) | Browser-verified manual testing |
| Manual Test Cases | 500+ | 15 test case documents across all modules |
| API Test Collection | 60+ requests | REST Assured + Postman |
| Automation Framework | POM pattern | Selenium WebDriver + TestNG |

See `project-documentation/Test-Summary-Report.md` for detailed results.

## Deployment

Zero-cost deployment using free tier services:

- **Backend**: Render (Docker, free tier) — see `render.yaml`
- **Frontend**: Vercel (static hosting) — see `insurance-frontend/vercel.json`
- **CI/CD**: GitHub Actions (3 workflows) — see `.github/workflows/`

See `project-documentation/Deployment-Guide.md` for step-by-step instructions.

## Documentation

| Document | Description |
|----------|-------------|
| [Architecture](project-documentation/Architecture.md) | System architecture, design patterns, data flow |
| [API Reference](project-documentation/API-Reference.md) | Complete REST API documentation |
| [Database Schema](project-documentation/Database-Schema.md) | Entity relationships and table definitions |
| [Deployment Guide](project-documentation/Deployment-Guide.md) | Render + Vercel deployment instructions |
| [CI/CD Pipeline](project-documentation/CI-CD-Pipeline.md) | GitHub Actions workflow documentation |
| [Test Strategy](project-documentation/Test-Strategy.md) | Testing approach and methodology |
| [Test Summary](project-documentation/Test-Summary-Report.md) | Test execution results and metrics |
| [Traceability Matrix](project-documentation/Traceability-Matrix.md) | Requirements-to-tests traceability |
| [UAT Report](insurance-manual-testing/test-plans/UAT-TestReport-v1.md) | User acceptance testing results |
| [Project Summary](project-documentation/Project-Summary.md) | Complete project overview and metrics |

---

> **Disclaimer**: All premium calculations, risk rules, and product configurations are demonstration logic only — they do not represent actual insurer pricing or underwriting criteria.
