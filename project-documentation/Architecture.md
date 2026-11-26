# Architecture Document — PolicyKart

**Project**: PolicyKart (SecureInsure) — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026

---

## 1. System Overview

PolicyKart is a monolithic full-stack web application with a clear client-server separation:

```
┌──────────────────────────┐          ┌──────────────────────────────────┐
│     Frontend (SPA)       │  HTTP    │        Backend (REST API)        │
│     React 19 + TS        │─────────→│        Spring Boot 3.2           │
│     Port 5173 (dev)      │  /api/*  │        Port 8080                 │
│                          │←─────────│                                  │
│  Vite 8                  │  JSON    │  Java 21                         │
│  Tailwind CSS v4         │  + JWT   │  Spring Security + JPA           │
│  shadcn/ui               │          │  H2 Embedded Database            │
└──────────────────────────┘          └──────────────────────────────────┘
```

## 2. Backend Architecture

### 2.1 Layered Architecture

```
Request → JwtAuthenticationFilter → Controller → Service → Repository → H2 Database
                                        ↑              ↑
                                      DTOs          Entities
```

| Layer | Responsibility | Package |
|-------|---------------|---------|
| **Config** | Security, CORS, Swagger, data seeding | `com.secureinsure.config` |
| **Security** | JWT generation/validation, user details, auth filter | `com.secureinsure.security` |
| **Controller** | REST endpoints, request validation, response mapping | `com.secureinsure.controller` |
| **Service** | Business logic, premium calculation, risk scoring | `com.secureinsure.service` |
| **Repository** | Data access via Spring Data JPA interfaces | `com.secureinsure.repository` |
| **Entity** | JPA entity classes (18 entities) | `com.secureinsure.entity` |
| **DTO** | Request/response data transfer objects | `com.secureinsure.dto` |
| **Exception** | Global exception handler, custom exceptions | `com.secureinsure.exception` |

### 2.2 Controllers (14)

| Controller | Base Path | Purpose |
|-----------|-----------|---------|
| AuthController | `/api/auth` | Login, register, token refresh |
| HealthController | `/api/health` | Health check for deployment |
| CustomerController | `/api/customers` | Customer CRUD + search |
| ProductController | `/api/products` | Product catalog CRUD |
| QuoteController | `/api/quotes` | Quote generation + premium calc |
| ApplicationController | `/api/applications` | Insurance application processing |
| UnderwritingController | `/api/underwriting` | Risk review queue + decisions |
| PolicyController | `/api/policies` | Policy lifecycle management |
| PaymentController | `/api/payments` | Payment processing + history |
| RenewalController | `/api/renewals` | Renewal detection + offers |
| ClaimController | `/api/claims` | Claim submission + settlement |
| DashboardController | `/api/dashboard` | Role-specific analytics |
| NotificationController | `/api/notifications` | In-app notification system |
| AuditController | `/api/audit` | Audit log queries |

### 2.3 Security Architecture

```
Client Request
     │
     ▼
┌─────────────────────┐
│ JwtAuthFilter       │ Extracts JWT from Authorization header
│ (OncePerRequest)    │ Validates token signature + expiry
│                     │ Loads UserDetails, sets SecurityContext
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│ SecurityConfig      │ URL-based access rules (permitAll for public endpoints)
│ (SecurityFilterChain)│ @PreAuthorize for method-level RBAC
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│ Controller Method   │ @PreAuthorize("hasRole('ADMIN')")
└─────────────────────┘
```

**Security features**:
- Stateless sessions (no server-side session storage)
- BCrypt password hashing (strength 10)
- JWT access tokens + refresh tokens (JJWT 0.12.5)
- Account lockout after repeated failed login attempts
- Security headers: X-Frame-Options DENY, X-Content-Type-Options nosniff, HSTS, CSP
- CORS configured per environment
- File upload validation (type, size)

### 2.4 API Response Pattern

All endpoints return a consistent `ApiResponse<T>` wrapper:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2026-11-26T15:30:00Z"
}
```

Error responses follow the same pattern with `success: false` and an appropriate HTTP status code.

## 3. Frontend Architecture

### 3.1 Component Structure

```
src/
├── components/
│   ├── ui/              # 30 shadcn/ui components (button, card, table, form, etc.)
│   └── shared/          # Reusable business components
│       ├── DataTable    # @tanstack/react-table wrapper with search/sort/pagination
│       ├── StatCard     # KPI card with icon, value, trend
│       ├── StatusBadge  # Color-coded status indicators
│       ├── FormWizard   # Multi-step form with stepper
│       ├── Timeline     # Vertical event timeline
│       ├── DocumentUpload # Drag-and-drop file upload
│       ├── PageHeader   # Page title + breadcrumb + actions
│       └── FilterBar    # Search + dropdown filters
├── pages/               # 34 page components (grouped by module)
├── layouts/             # DashboardLayout, AuthLayout
├── contexts/            # AuthContext (JWT + user state)
├── services/            # API client per module (Axios + types)
├── hooks/               # useAuth, useTheme, useRoleAccess
├── types/               # TypeScript interfaces per module
└── lib/                 # utils, constants, roleConfig
```

### 3.2 State Management

| Concern | Solution |
|---------|----------|
| Auth state | React Context (`AuthContext`) with localStorage persistence |
| Server state | @tanstack/react-query v5 (5-min stale time, mutation toasts) |
| Form state | react-hook-form + zod validation |
| Theme | CSS class toggle (`.dark`) with localStorage |
| URL state | react-router-dom v7 |

### 3.3 Routing & Access Control

```
<BrowserRouter>
  <Routes>
    /                   → LandingPage (public)
    /features           → FeaturesPage (public)
    /login              → Login (public)

    <ProtectedRoute>    → Requires valid JWT
      <DashboardLayout> → Sidebar + header shell
        /dashboard      → Role-specific dashboard (DashboardRouter)
        /customers      → CustomerList, CustomerDetail, CustomerRegistration
        /products       → ProductCatalog, ProductDetail, CompareProducts
        /quotes         → QuoteList, QuoteWizard, QuoteDetail
        /applications   → ApplicationList, ApplicationDetail, ApplicationSubmit
        /underwriting   → UnderwriterQueue, ReviewDecision
        /policies       → PolicyList, PolicyDetail
        /payments       → PaymentList, PaymentDetail, MockPaymentGateway
        /renewals       → RenewalList
        /claims         → ClaimList, ClaimDetail, ClaimSubmit
        /notifications  → NotificationPage
        /audit          → AuditLogPage
        /profile        → ProfilePage
      </DashboardLayout>
    </ProtectedRoute>
  </Routes>
</BrowserRouter>
```

### 3.4 Role-Based Navigation

Each role sees a filtered sidebar. Navigation defined as data in `roleConfig.ts`:

| Role | Sidebar Sections |
|------|-----------------|
| Admin / Super Admin | Overview, Management (4 items), Operations (5 items), System (2 items) |
| Customer | My Insurance (8 items), Account (2 items) |
| Agent | Sales (6 items), System |
| Underwriter | Review (4 items), System |
| Claims Officer | Claims (3 items), System |
| Finance | Finance (4 items), System |
| QA | Testing (6 items), System |

## 4. Database Design

### 4.1 Entity Relationship Overview

18 JPA entities with the following core relationships:

```
User ──1:N──→ Customer ──1:N──→ Quote ──1:1──→ InsuranceApplication
                │                                      │
                │                               ┌──────▼──────┐
                ├──1:N──→ Policy ◄──────────── ManualReview
                │            │
                │            ├──1:N──→ Payment
                │            ├──1:N──→ Renewal
                │            └──1:N──→ Claim
                │
                ├──1:N──→ CustomerAddress
                ├──1:N──→ CustomerKYC
                ├──1:N──→ Nominee
                └──1:N──→ Document

InsuranceProduct ──1:N──→ ProductCoverage
                 ──1:N──→ ProductRider

Notification (standalone, linked by userId)
AuditLog (standalone, tracks all entity changes)
```

### 4.2 Database Configuration

- **Development**: H2 file-based (`jdbc:h2:file:./data/secureinsure`)
- **Testing**: H2 in-memory (`jdbc:h2:mem:testdb`, create-drop)
- **Production**: H2 file-based (acceptable for demo; migration path to MySQL/PostgreSQL via JPA)
- **DDL**: Auto-generated from JPA entities (`spring.jpa.hibernate.ddl-auto=update`)
- **Seed data**: `DataSeeder.java` creates 8 demo users, 5 products, sample customers/policies/claims on startup

## 5. Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| H2 instead of MySQL/PostgreSQL | Zero-config, embedded, no external dependency — suitable for demo |
| Monolithic architecture | Single deployable unit, simpler for a demo/portfolio project |
| JWT (stateless) over sessions | Scales horizontally, no session store needed |
| shadcn/ui over component library | Copy-paste components, full control, consistent with design system |
| ApiResponse wrapper | Consistent error handling, predictable client parsing |
| Role-based navigation in data | Easy to modify per-role views without code changes |
| Mock payment gateway | Demonstrates flow without real payment integration |
| DataSeeder for demo data | Fresh demo state on every restart (H2 file mode preserves across restarts) |

## 6. Deployment Architecture

```
GitHub (main branch)
     │
     ├──→ GitHub Actions CI ──→ Tests pass ──→ ✓
     │
     ├──→ Render (Backend)
     │      Docker build (Temurin JDK 21)
     │      Free tier (750 hrs/month)
     │      Health check: /api/health
     │
     └──→ Vercel (Frontend)
            Vite static build
            API rewrites → Render backend
            Security headers (X-Frame-Options, etc.)
```

## 7. Technology Versions

| Technology | Version |
|-----------|---------|
| Java | 21.0.2 (Temurin) |
| Spring Boot | 3.2.5 |
| Spring Security | 6.1.6 |
| JJWT | 0.12.5 |
| Hibernate | 6.4.4 |
| H2 Database | 2.2.x |
| Lombok | 1.18.x |
| SpringDoc OpenAPI | 2.3.0 |
| React | 19.x |
| TypeScript | 5.x |
| Vite | 8.3.x |
| Tailwind CSS | 4.x |
| @tanstack/react-query | 5.x |
| @tanstack/react-table | 8.x |
| ApexCharts | 4.x |
| Node.js | 20+ |
