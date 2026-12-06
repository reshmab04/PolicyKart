# PolicyKart — Phase 1: Complete Project Audit Report

**Date:** 2026-12-06  
**Auditor:** Claude (Automated Audit)  
**Project:** PolicyKart — Core Insurance Management System  
**Repository:** https://github.com/reshmab04/PolicyKart

---

## 1. Architecture Overview

| Layer | Technology | Status |
|-------|-----------|--------|
| Frontend | React 19, TypeScript, Vite 8, Tailwind CSS v4, shadcn/ui | Deployed on Vercel |
| Backend | Java 21, Spring Boot 3.2.5, Spring Security + JWT | Deployed on Render (free tier) |
| Database | H2 Embedded (file-based) | Ephemeral on Render restarts |
| Auth | JWT (JJWT 0.12.5), BCrypt passwords | Working |
| API Pattern | REST, `ApiResponse<T>` wrapper | Consistent |
| Testing | Selenium automation + REST Assured API tests + Manual test cases | Present but not verified |

**Project Structure:** 4 modules
- `insurance-backend/` — Spring Boot backend (15 entities, 11 controllers, 12 services)
- `insurance-frontend/` — React SPA (27 routes, 12 service files, 30+ UI components)
- `insurance-api-testing/` — REST Assured API test suite
- `insurance-automation/` — Selenium WebDriver test suite
- `insurance-manual-testing/` — Manual test cases and plans

---

## 2. What's Working

### Authentication
- Login with email/password (JWT access + refresh tokens)
- Demo credential quick-fill buttons (Admin, Customer, Agent, Underwriter, Claims, Finance, QA)
- Role-based sidebar navigation (8 roles)
- Account lockout after failed attempts (60s)
- Protected routes and API endpoints

### Customer Module
- Customer list with search, filter by status, pagination
- Multi-step customer registration (Personal → Address → KYC → Nominee)
- Customer detail view
- Zod validation on forms

### Insurance Products
- 5 sample products seeded (Term Life, Whole Life, Endowment, Money Back, ULIP)
- Product catalog, detail view, comparison page
- Product coverage and riders

### Quotes
- 3-step quote wizard (Product → Customer → Review)
- Real-time premium calculation with detailed breakdown
- Quote list and detail pages

### Applications
- Application submission from quote
- Application list with status filters
- Application detail page
- Underwriter queue and assignment

### Policies
- Policy list and detail pages
- 5 sample policies seeded
- Policy status tracking

### Claims
- Claim submission, list, detail pages
- Claims queue for officers
- Claim decision workflow

### Payments
- Mock payment gateway with 4 methods (Credit/Debit Card, Net Banking, UPI)
- Clearly labeled as SANDBOX
- Payment list and detail pages

### Dashboard
- Admin dashboard with 8 stat cards (real data from backend)
- Recent activity from audit logs
- Customer, Underwriter, Claims dashboards

### UI/UX
- Consistent shadcn/ui component library
- Dark mode support
- Loading skeletons on data fetch
- Empty states
- Mobile-responsive layout (hamburger nav)
- Lucide icons throughout

---

## 3. Issues Found

### Critical Issues

| # | Issue | Module | Severity |
|---|-------|--------|----------|
| C1 | **H2 database resets on Render container restart** — all seed data and user-created data is lost | Database | CRITICAL |
| C2 | **No public customer registration page** — `/register` route doesn't exist; registration requires being already logged in | Auth | CRITICAL |
| C3 | **No forgot/reset password flow** — no backend endpoint, no frontend page | Auth | CRITICAL |
| C4 | **No file/document upload endpoints** — KYC, claims, applications have no file upload API | Backend | CRITICAL |
| C5 | **User ID hardcoded to 0 after login** (AuthContext line 41) — may cause ownership checks to fail | Auth | CRITICAL |
| C6 | **Render free tier cold start takes 1-3 minutes** — users see "Signing in..." with no feedback about backend waking up | UX | CRITICAL |

### Major Issues

| # | Issue | Module | Severity |
|---|-------|--------|----------|
| M1 | **No customer delete/deactivate endpoint** — no way to remove or soft-delete customers | Backend | MAJOR |
| M2 | **No customer edit form** — editing must happen but no edit UI exists | Frontend | MAJOR |
| M3 | **Policy document is plain text, not PDF** — unprofessional for an insurance platform | Backend | MAJOR |
| M4 | **Dashboard trend percentages are hardcoded** ("+12.5%", "+8.2%") — not calculated from data | Frontend | MAJOR |
| M5 | **No charts/graphs on dashboards** — stats are card-only, no visual analytics | Frontend | MAJOR |
| M6 | **No email notifications** — only DB-persisted notifications, no email/SMS delivery | Backend | MAJOR |
| M7 | **No standalone premium calculator** — only accessible inside quote wizard | Frontend | MAJOR |
| M8 | **No renewal payment flow** — renewal list exists but no accept/reject or payment | Frontend | MAJOR |
| M9 | **No mobile application** — no React Native/Expo project exists | Mobile | MAJOR |
| M10 | **Landing page looks like a tech demo** — reads as a feature list, not a customer-facing insurance product | UI/UX | MAJOR |

### Minor Issues

| # | Issue | Module | Severity |
|---|-------|--------|----------|
| m1 | Login page exposes demo credentials including passwords in plain text | Security | MINOR |
| m2 | No 404 page — wildcard redirects to `/` | Frontend | MINOR |
| m3 | Logout is stateless (client-only) — no server-side token blacklist | Security | MINOR |
| m4 | `updateCustomer` doesn't check for email/mobile uniqueness on other customers | Backend | MINOR |
| m5 | No duplicate payment prevention at API level | Backend | MINOR |
| m6 | H2 console enabled (even if role-gated) | Security | MINOR |
| m7 | No input sanitization for XSS in free-text fields | Security | MINOR |
| m8 | CORS env var name mismatch potential (`CORS_ALLOWED_ORIGINS` vs `APP_CORS_ALLOWED_ORIGINS`) | Config | MINOR |
| m9 | Stepper component duplicated across CustomerRegistration and QuoteWizard | Code Quality | MINOR |
| m10 | Application requires quoteId — no way to apply without generating a quote first | Workflow | MINOR |

---

## 4. Missing Features (Priority Order)

### Must Have (P0)
1. Public customer self-registration page
2. Forgot password / password reset flow
3. File/document upload (KYC, claims, applications)
4. Customer edit and deactivate functionality
5. Fix user ID hardcode in AuthContext
6. Backend cold-start loading indicator

### Should Have (P1)
1. Mobile application (React Native/Expo)
2. Standalone premium calculator (public-facing)
3. Dashboard charts and real analytics
4. PDF policy document generation
5. Renewal payment workflow
6. Professional landing page redesign
7. Admin product management (CRUD)
8. Claim document upload

### Nice to Have (P2)
1. Email/SMS notifications
2. Agent dashboard (currently uses GenericDashboard)
3. 404 error page
4. Save-as-draft for applications
5. Customer communication history
6. Payment receipt download
7. Claim tracking timeline
8. Performance optimizations

---

## 5. Database Schema (Current)

**15 Entities:**
- User, Customer, CustomerAddress, CustomerKYC, Nominee
- InsuranceProduct, ProductCoverage, ProductRider
- Quote, InsuranceApplication, ManualReview
- Policy, Payment, Renewal, Claim
- Document, Notification, AuditLog

**Database:** H2 file-based (`./data/secureinsure`), ddl-auto=update  
**Risk:** H2 is not production-grade; needs migration to PostgreSQL for Render

---

## 6. Security Assessment

### Implemented
- JWT authentication with BCrypt password hashing
- Role-based access control with `@PreAuthorize`
- Resource-level ownership checks (`@ownership`)
- Rate limiting filter
- File upload validator
- HSTS, X-Frame-Options DENY, Content-Type-Options nosniff
- CSRF disabled (appropriate for stateless JWT API)

### Gaps
- No server-side token invalidation/blacklist
- No XSS sanitization on free-text inputs
- H2 console exposed (role-gated but still a surface)
- Demo credentials visible on login page
- No CSRF protection for future cookie-based auth

---

## 7. Deployment Status

| Component | URL | Status | Issues |
|-----------|-----|--------|--------|
| Frontend | https://policy-kart-u4tm.vercel.app | Live | Working |
| Backend | https://policykart-backend.onrender.com | Live | Cold start delay (1-3 min) |
| Health Check | /api/health | Working | Verified |
| GitHub | https://github.com/reshmab04/PolicyKart | Pushed | 8 commits on main |

---

## 8. Recommended Implementation Order

Based on audit findings, recommended phased approach:

**Phase 2: Critical Fixes** (fix what's broken)
- Fix AuthContext user ID hardcode
- Add public registration page
- Add forgot password flow
- Add cold-start loading indicator
- Migrate H2 → PostgreSQL (for Render persistence)

**Phase 3: UI/UX Redesign** (professional look)
- Redesign landing page as customer-facing insurance product
- Add dashboard charts and real analytics
- Standalone premium calculator
- Professional branding overhaul
- Remove hardcoded trend percentages

**Phase 4: Missing Core Features** (complete the platform)
- File/document upload system
- Customer edit/deactivate
- PDF policy documents
- Renewal payment workflow
- Admin product management
- Claim document uploads

**Phase 5: Mobile Application** (React Native/Expo)
- Customer-facing mobile app
- Login, plan browsing, premium calculator
- Application submission, document upload
- Policy viewing, claims submission

**Phase 6: Testing & Security**
- Run existing API test suite
- Run existing automation test suite
- Security testing (OWASP ZAP, Semgrep)
- Performance testing (Lighthouse, k6)
- End-to-end workflow testing

**Phase 7: Final Deployment & Documentation**
- Production deployment configuration
- API documentation (Swagger/OpenAPI)
- Complete setup instructions
- Final delivery report
