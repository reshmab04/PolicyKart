# Project Summary — PolicyKart

**Project Name**: PolicyKart (SecureInsure)
**Type**: Core Insurance Management System
**Date**: November 2026

---

## 1. Project Overview

PolicyKart is a full-stack, enterprise-grade insurance management platform that covers the complete policy lifecycle — from customer registration and product browsing through quote generation, underwriting, policy issuance, payments, renewals, and claims settlement.

The system demonstrates real-world insurance domain concepts with 13 integrated modules, 8 user roles with tailored dashboards, a React Native mobile app, and comprehensive QA coverage across all layers (149 automated tests, 100% pass rate).

---

## 2. Scope & Deliverables

### Modules Delivered (12)

| # | Module | Key Capabilities |
|---|--------|-----------------|
| 1 | Authentication & Security | JWT auth, BCrypt passwords, 8-role RBAC, account lockout |
| 2 | Customer Management | Multi-step registration, KYC verification, document uploads |
| 3 | Product Catalog | 5 insurance types, comparison tool, configurable coverage |
| 4 | Quote Engine | Real-time premium calculation, risk-factor adjustments |
| 5 | Application Processing | Pipeline tracking, document collection, status management |
| 6 | Underwriting | Automated risk scoring, review queue, manual decisions |
| 7 | Policy Administration | Issuance, endorsements, cancellation, lifecycle timeline |
| 8 | Payment Processing | Mock gateway, invoices, receipts, payment history |
| 9 | Renewals | Auto-detection, offer generation, renewal management |
| 10 | Claims Management | Submission wizard, investigation, settlement workflow |
| 11 | Notifications | In-app alerts, categorized by event type |
| 12 | Audit Trail | Comprehensive logging with filtering and compliance |
| 13 | Document Management | Upload, verification, download, multi-entity association |

### User Roles Delivered (8)

| Role | Dashboard | Access Level |
|------|-----------|-------------|
| Super Admin | Full admin dashboard | Complete system access |
| Admin | KPI stats, charts, activity feed | Full CRUD on all modules |
| Customer | Personal policies, claims, payments | Self-service portal |
| Agent | Sales-focused metrics | Customer and policy management |
| Underwriter | Review queue with risk scores | Application assessment |
| Claims Officer | Claims queue with investigation tools | Claims processing |
| Finance | Payment and renewal metrics | Financial oversight |
| QA Tester | Audit log and read-only access | Testing and compliance |

---

## 3. Technical Metrics

### Codebase Size

| Component | Count |
|-----------|-------|
| Java source files | 97 |
| Java test files | 43 |
| JPA entities | 18 |
| REST controllers | 14 |
| Service classes | 15 |
| JPA repositories | 13 |
| React pages | 34 |
| React components | 31 |
| Frontend TypeScript files | 89 |
| Total source files | ~230 |

### Test Coverage

| Test Type | Count | Framework |
|-----------|-------|-----------|
| Backend unit tests | 46 | JUnit 5, Mockito |
| Backend integration tests | 37 | Spring Boot Test, MockMvc |
| Backend security tests | 18 | MockMvc, JWT validation |
| Backend performance tests | 7 | MockMvc, response time SLAs |
| Backend database tests | 30 | DataJpaTest, H2 |
| Frontend tests | 11 | Vitest, Testing Library |
| API test suite | 67 | REST Assured, TestNG |
| UI automation | 55 | Selenium WebDriver, TestNG |
| Manual test cases | 270 | 15 test case documents |
| **Total automated** | **271** | **100% pass rate** |

### Infrastructure

| Item | Technology | Cost |
|------|-----------|------|
| Backend hosting | Render (Docker, free tier) | $0 |
| Frontend hosting | Vercel (static, hobby plan) | $0 |
| CI/CD | GitHub Actions (3 workflows) | $0 |
| Database | H2 Embedded | $0 |
| Domain | Not required (free subdomains) | $0 |
| **Total monthly cost** | | **$0** |

---

## 4. Development Phases

| Phase | Description | Commit | Status |
|-------|-------------|--------|--------|
| 1 | Project foundation — backend + frontend setup, auth, database schema, seed data | 9ed51c0 | Done |
| 2 | Customer management, product catalog, quote engine | 9ed51c0 | Done |
| 3 | Applications, underwriting, policies, payments, renewals, claims, dashboards, notifications, audit | 9ed51c0 | Done |
| 4 | QA testing suite — 63 unit/integration tests (JUnit, Mockito, MockMvc) | 269a51e | Done |
| 5 | UAT testing — 26 browser-verified scenarios, all passing | 3877684 | Done |
| 6 | CI/CD pipeline — 3 GitHub Actions workflows (CI, security scan, preview) | 775eeb3 | Done |
| 7 | Cloud deployment config — Dockerfile, Render blueprint, Vercel config, deployment guide | e53b964 | Done |
| 8 | Single-link experience — landing page, features page, demo credential buttons | 354e9ed | Done |
| 9 | Final documentation — README, architecture, API reference, database schema, project summary | — | Done |
| 10 | Phase 4 — Document management API, customer lifecycle, public premium calculator | 19d82e8 | Done |
| 11 | Phase 5 — React Native/Expo mobile app (5 screens, all connected to backend) | 9f2eac0 | Done |
| 12 | Phase 6 — Comprehensive testing (138 backend + 11 frontend, security + performance) | 0771a06 | Done |
| 13 | Phase 7 — Deployment verification + documentation updates | — | Done |

---

## 5. Architecture Highlights

- **Monolithic architecture** with clear client-server separation
- **Stateless authentication** using JWT access + refresh tokens
- **Role-based access control** at both URL and method level (`@PreAuthorize`)
- **Consistent API pattern** — all responses wrapped in `ApiResponse<T>`
- **Component-driven frontend** using shadcn/ui primitives and reusable shared components
- **Role-based navigation** defined as data, not code (easy to modify per role)
- **Multi-stage Docker build** for optimized production images (JDK build → JRE runtime)
- **Zero-configuration database** with auto-seeded demo data on startup
- **Cross-platform mobile app** using React Native/Expo (iOS + Android + Web)
- **Document management** with file upload validation, UUID naming, and verification workflow
- **Configurable rate limiting** for API protection (disabled in test profile)

---

## 6. Key Design Decisions

| Decision | Why |
|----------|-----|
| H2 over MySQL | Zero-config, embedded, no external dependency — demo-appropriate |
| JWT over sessions | Stateless, horizontally scalable, no session store needed |
| shadcn/ui over full component library | Copy-paste ownership, full design control, TailAdmin-inspired layouts |
| Mock payment gateway | Demonstrates complete flow without real payment integration |
| DataSeeder over SQL scripts | Programmatic seeding with BCrypt passwords, type-safe data |
| Render + Vercel over AWS/GCP | Zero-cost, zero-config, automatic deploys on push |
| H2 file mode in production | Data persists across restarts (resets on redeploy — acceptable for demo) |

---

## 7. Documentation Index

| Document | Location | Description |
|----------|----------|-------------|
| README | `README.md` | Project overview and quick start |
| Architecture | `project-documentation/Architecture.md` | System architecture and design patterns |
| API Reference | `project-documentation/API-Reference.md` | Complete REST API documentation |
| Database Schema | `project-documentation/Database-Schema.md` | Entity relationships and table definitions |
| Deployment Guide | `project-documentation/Deployment-Guide.md` | Render + Vercel deployment steps |
| CI/CD Pipeline | `project-documentation/CI-CD-Pipeline.md` | GitHub Actions workflow docs |
| Test Strategy | `project-documentation/Test-Strategy.md` | Testing methodology and approach |
| Test Summary | `project-documentation/Test-Summary-Report.md` | Test execution results |
| Traceability Matrix | `project-documentation/Traceability-Matrix.md` | Requirements-to-tests mapping |
| API Testing Guide | `project-documentation/API-Testing-Guide.md` | REST Assured test framework guide |
| Automation Guide | `project-documentation/Automation-Framework-Guide.md` | Selenium automation framework |
| Defect Report | `project-documentation/Defect-Report.md` | Bug tracking and resolution |
| QA README | `project-documentation/QA-Project-README.md` | QA project overview |
| UAT Test Plan | `insurance-manual-testing/test-plans/UAT-TestPlan-v1.md` | UAT scenarios and criteria |
| UAT Test Report | `insurance-manual-testing/test-plans/UAT-TestReport-v1.md` | UAT execution evidence |
| UAT Sign-Off | `insurance-manual-testing/test-plans/UAT-SignOff-Checklist.md` | Stakeholder sign-off checklist |
| Manual Test Cases | `insurance-manual-testing/test-cases/` | 15 module-specific test case files |
| Test Plan | `insurance-manual-testing/test-plans/TestPlan-SecureInsure-v1.md` | Master test plan |

---

## 8. Known Limitations

| Limitation | Impact | Mitigation |
|-----------|--------|------------|
| H2 database (not production-grade) | Data resets on container redeploy | JPA entities work identically with MySQL/PostgreSQL |
| Mock payment gateway | No real payment processing | Clearly labeled as mock; demonstrates complete flow |
| Render free tier cold starts | 30-60s delay after 15 min inactivity | Acceptable for demo; upgrade path available |
| No email/SMS integration | Notifications are in-app only | Architecture supports external notification providers |
| Single-server deployment | No horizontal scaling | Stateless JWT design supports scaling when needed |
| Demo premium calculation | Not actuarially accurate | Demonstration logic only, clearly disclaimed |

---

## 9. Future Enhancement Path

These are documented for reference, not planned for implementation:

- MySQL/PostgreSQL migration (JPA makes this a configuration change)
- Email/SMS notification providers
- Real payment gateway integration (Razorpay/Stripe)
- Document storage (AWS S3 / Cloudinary)
- Microservice decomposition for scaling
- Mobile app (React Native, sharing TypeScript types)
- Advanced analytics with historical trend analysis
