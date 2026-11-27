# Interview Q&A Guide — PolicyKart

Anticipated questions and prepared answers for presenting PolicyKart in interviews or reviews.

---

## Architecture & Design

**Q: Why did you choose a monolithic architecture instead of microservices?**

For a portfolio/demo project, a monolith is the right choice — it's simpler to deploy, debug, and demonstrate. The architecture is cleanly layered (Controller → Service → Repository), so breaking it into microservices later would follow natural module boundaries (Customer, Policy, Claims, Payment services). The stateless JWT authentication already supports horizontal scaling.

**Q: Why H2 instead of MySQL or PostgreSQL?**

H2 gives zero-configuration startup — no database server to install, no connection strings to manage. Since the project uses JPA/Hibernate with standard entity annotations, switching to MySQL or PostgreSQL is a configuration change in `application.yml` — the entities, repositories, and queries work identically. For a demo project, the trade-off (simpler setup vs. production-grade persistence) is worth it.

**Q: How does your authentication work?**

Stateless JWT authentication with Spring Security. On login, the server issues an access token and a refresh token. The `JwtAuthenticationFilter` (extends `OncePerRequestFilter`) intercepts every request, extracts the token from the `Authorization: Bearer` header, validates its signature and expiry using JJWT 0.12.5, loads the `UserDetails`, and sets the `SecurityContext`. Role-based access is enforced at two levels: URL patterns in `SecurityConfig` and method-level `@PreAuthorize` annotations on controllers.

**Q: How do you handle security?**

Multiple layers:
- BCrypt password hashing (strength 10)
- JWT with HMAC-SHA256 signing
- Account lockout after repeated failed login attempts
- Security headers (X-Frame-Options DENY, HSTS, Content-Type-Options nosniff, CSP)
- CORS configuration per environment
- Input validation on all endpoints (Bean Validation + custom validators)
- File upload validation (type whitelist, 5MB size limit)
- SQL injection prevention via JPA parameterized queries
- GitHub Actions security scan workflow that checks for `.env` files and hardcoded secrets

**Q: Explain your API response pattern.**

Every endpoint returns an `ApiResponse<T>` wrapper with `success` (boolean), `message` (string), `data` (generic payload), and `timestamp`. This gives the frontend a consistent parsing contract — it always checks `response.data.success` before accessing `response.data.data`. Errors follow the same pattern with appropriate HTTP status codes, so the frontend can display `response.data.message` as a toast notification.

---

## Frontend

**Q: Why shadcn/ui instead of Material UI or Ant Design?**

shadcn/ui gives you the source code of each component — you copy it into your project and own it. This means zero dependency lock-in, full customization control, and smaller bundle size (you only include what you use). The components are built on Radix UI primitives (accessible by default) and styled with Tailwind CSS, which gives consistent theming through CSS variables. I used the base-nova style variant for a professional fintech look.

**Q: How does role-based navigation work?**

Navigation is defined as data, not code. The file `roleConfig.ts` has a `getNavForRole(role)` function that returns an array of navigation groups (label + items) for each role. The `DashboardLayout` calls this function with the logged-in user's role and renders the sidebar accordingly. This means adding a new role or changing a role's navigation is a data change, not a component rewrite.

**Q: How do you handle state management?**

Three strategies:
1. **Auth state**: React Context (`AuthContext`) with localStorage persistence for the JWT and user object
2. **Server state**: @tanstack/react-query with 5-minute stale time — it handles caching, refetching, and loading/error states
3. **Form state**: react-hook-form with zod schema validation — the multi-step wizards use `useFormPersist` to save progress to sessionStorage

No Redux — for this application, React Query handles 90% of state needs since most state comes from the server.

**Q: How did you implement the premium calculation?**

The backend `PremiumCalculationService` takes coverage amount, customer age, policy duration, and product type as inputs. It applies:
1. Base premium (percentage of coverage, varies by product)
2. Age loading (higher premiums for older customers)
3. Risk loading (based on product category and coverage tier)
4. Rider premiums (optional add-ons)
5. GST at 18%
6. Loyalty/multi-year discounts

The calculation runs server-side — the frontend sends the parameters and displays the breakdown. This prevents client-side manipulation and keeps the pricing logic centralized.

---

## Backend

**Q: Explain the underwriting workflow.**

1. Customer generates a quote and submits an application
2. `ApplicationService` calculates a risk score (0-100) based on age, coverage amount, medical declarations, and claim history
3. If the risk score exceeds the auto-approval threshold, a `ManualReview` record is created with priority (LOW/MEDIUM/HIGH/CRITICAL)
4. The review appears in the underwriter's queue, sorted by priority
5. The underwriter opens the split-panel view — application details on the left, assessment form on the right
6. They can APPROVE (optionally with conditions), REJECT (with reason), or REQUEST_DOCUMENTS
7. On approval, `PolicyService.issuePolicy()` creates the policy record and triggers a notification

**Q: How does claims settlement work?**

Claim status lifecycle: FILED → UNDER_REVIEW → INVESTIGATION → APPROVED/REJECTED → SETTLEMENT_PENDING → SETTLED → CLOSED

1. Customer files a claim via the multi-step wizard (select policy, describe incident, upload documents)
2. Claims officer picks it from the queue and starts investigation (adds notes, requests documents)
3. Officer makes a decision — approve with an amount (can differ from requested), or reject with reason
4. On approval, settlement is processed (mock payment)
5. After settlement confirmation, the claim is closed

Each status transition is audit-logged with the acting user and timestamp.

**Q: How is the DataSeeder implemented?**

`DataSeeder` implements `CommandLineRunner` and runs on application startup. It checks if users already exist (idempotent) and if not, creates 8 users with BCrypt-hashed passwords, 5 insurance products with coverages and riders, sample customers with addresses/KYC/nominees, and linked policies/quotes/claims/payments. This gives every demo a consistent starting state.

---

## Testing

**Q: What's your testing strategy?**

Four layers:
1. **Unit tests** (JUnit 5 + Mockito): 63+ tests covering services, security (JWT generation/validation/tampered tokens), file upload validation, and premium calculation. Services are tested in isolation with mocked repositories.
2. **Integration tests** (Spring Boot Test + MockMvc): 8 tests that boot the full application context with an in-memory H2 database and test the HTTP layer end-to-end.
3. **Manual/UAT testing**: 26 UAT scenarios across 5 categories (business workflows, role-based access, security, data integrity, UI/UX), all browser-verified with evidence.
4. **Automation framework** (Selenium + TestNG): Page Object Model framework for repeatable browser testing.

Plus REST Assured API tests and Postman collections for API validation.

**Q: Tell me about a real bug you found during testing.**

During Phase 4 testing, I discovered that `JwtTokenProvider.validateToken()` wasn't properly catching tampered JWT tokens. The catch block had `catch (SecurityException e)` which resolved to `java.lang.SecurityException`. But JJWT 0.12.x's `SignatureException` extends `io.jsonwebtoken.security.SecurityException` (which extends `JwtException`), not `java.lang.SecurityException`. So tampered tokens threw unhandled exceptions instead of returning false. I fixed it by explicitly importing and catching `io.jsonwebtoken.security.SignatureException`. This is exactly the kind of bug that only surfaces with real test cases — the happy path worked fine.

---

## DevOps & Deployment

**Q: Explain your CI/CD pipeline.**

Three GitHub Actions workflows:
1. **CI Pipeline** (`ci.yml`): Triggered on push/PR to main. Three jobs — backend build + test (JDK 21 Temurin, `mvn test`), frontend type-check + build (`tsc --noEmit`, `npm run build`), and API tests (starts the backend, waits for health check, runs REST Assured suite).
2. **Security Scan** (`security-scan.yml`): Weekly + on push. Checks Maven dependency tree, runs `npm audit`, fails if `.env` files are found, greps for hardcoded secrets.
3. **Frontend Preview** (`frontend-preview.yml`): Triggered on PRs with frontend changes. Builds the frontend and reports bundle size.

**Q: How does deployment work?**

Backend deploys to Render (free tier) using a multi-stage Dockerfile — JDK 21 build stage, then JRE 21 runtime stage for a smaller image. Render reads `render.yaml` for configuration, auto-generates the JWT_SECRET, and health-checks at `/api/health`.

Frontend deploys to Vercel. The `vercel.json` configures API rewrites to the Render backend, SPA routing (all paths → index.html), and security headers.

Both services auto-deploy on push to main. Total cost: $0/month.

**Q: What are the trade-offs of your deployment setup?**

The main trade-off is Render's free tier cold starts — the instance spins down after 15 minutes of inactivity, and the first request takes 30-60 seconds. Also, H2 data resets on container redeploy (the `DataSeeder` recreates demo data, so the app always works). For a production system, I'd use PostgreSQL on a managed service and Render's paid tier for always-on instances.

---

## Project Management

**Q: How did you organize the development?**

10 phases, each building on the previous:
1. Foundation (backend + frontend setup, auth, schema, seed data)
2. Customer management and product catalog
3. All remaining modules (quotes through audit)
4. Backend testing suite (63 unit/integration tests)
5. UAT testing (26 browser-verified scenarios)
6. CI/CD pipeline (3 GitHub Actions workflows)
7. Deployment infrastructure (Docker, Render, Vercel)
8. Single-link experience (landing page, features page)
9. Final documentation (architecture, API, schema, summary)
10. Demo walkthrough guide

Each phase was committed separately with a clear commit message.

**Q: What would you do differently if you started over?**

- Start with PostgreSQL from day one (even though H2 was faster to set up, the migration concern added complexity to the documentation)
- Add WebSocket for real-time notifications (currently polling-based)
- Implement proper file storage (S3/Cloudinary) instead of local filesystem references
- Add more granular permissions beyond role-based (e.g., agent can only see their own customers)
- Consider React Server Components for the data-heavy pages

**Q: What's the most complex part of the system?**

The claims module — it has the most states (8 status values), involves multiple roles (customer files, claims officer investigates, admin can override), requires document management, has financial implications (approved vs. requested amounts), and needs a full audit trail. Each status transition triggers notifications, audit logs, and potentially payment processing.
