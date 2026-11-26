# CI/CD Pipeline — PolicyKart

**Project**: PolicyKart (SecureInsure) — Core Insurance Management System
**Version**: 1.0
**Date**: November 2026
**Platform**: GitHub Actions (free tier)

---

## 1. Pipeline Overview

PolicyKart uses GitHub Actions for continuous integration and delivery. All workflows run on GitHub's free tier (2,000 minutes/month for private repos, unlimited for public).

### Workflow Files

| Workflow | File | Trigger | Purpose |
|----------|------|---------|---------|
| PolicyKart CI | `ci.yml` | Push to main/develop, PRs to main | Build, test, and validate both backend and frontend |
| Security Scan | `security-scan.yml` | Push to main, weekly schedule (Mon 6am UTC) | Dependency audits, secret detection, .env leak prevention |
| Frontend Preview | `frontend-preview.yml` | PRs with frontend changes | Build preview, report bundle size |

---

## 2. CI Pipeline (`ci.yml`)

### Jobs

#### 2.1 Backend Build & Test
- **Runner**: `ubuntu-latest`
- **JDK**: Temurin 21 (cached via `setup-java`)
- **Steps**: Checkout → Setup JDK → `mvn clean compile` → `mvn test` → Upload test reports
- **Tests**: 63 JUnit 5 tests (unit + integration)
- **Artifact**: `backend-test-results` (Surefire reports, 7-day retention)

#### 2.2 Frontend Build & Lint
- **Runner**: `ubuntu-latest`
- **Node**: 20 LTS (cached via `setup-node`)
- **Steps**: Checkout → Setup Node → `npm ci` → `tsc --noEmit` → `npm run build` → Upload build
- **Artifact**: `frontend-build` (production dist/, 7-day retention)

#### 2.3 API Tests (REST Assured)
- **Runner**: `ubuntu-latest`
- **Depends on**: Backend Build (runs only if backend compiles)
- **Steps**: Checkout → Setup JDK → Start backend (`mvn spring-boot:run &`) → Wait for ready → `mvn test` (API tests)
- **Artifact**: `api-test-results` (7-day retention)

### Pipeline Flow

```
Push/PR
  ├── backend-build ──→ api-tests
  └── frontend-build
```

Backend and frontend build in parallel. API tests run after backend build succeeds.

---

## 3. Security Scan (`security-scan.yml`)

Runs on every push to main and weekly (Monday 6am UTC).

| Check | What It Does | Failure Behavior |
|-------|-------------|-----------------|
| Dependency tree | Lists all Maven dependencies | Informational |
| npm audit | Checks frontend dependencies for known vulnerabilities | Warns (non-blocking) |
| .env file detection | Scans repo for accidentally committed .env files | Fails build |
| Hardcoded secrets | Greps config files for non-externalized values | Warns |

---

## 4. Frontend Preview (`frontend-preview.yml`)

Runs on PRs that change `insurance-frontend/**` files only.

- Builds the production bundle
- Reports bundle size in the GitHub Actions job summary
- Helps catch build regressions before merging

---

## 5. GitHub Repository Setup

To connect this repository to GitHub:

```bash
# 1. Create the repository on GitHub (via browser or gh CLI)
gh repo create PolicyKart --private --source=. --remote=origin

# 2. Or add an existing remote
git remote add origin https://github.com/<username>/PolicyKart.git

# 3. Push all branches
git push -u origin main
```

### Required Repository Settings

| Setting | Value | Why |
|---------|-------|-----|
| Default branch | `main` | Pipeline triggers on main |
| Branch protection on `main` | Require PR, require CI pass | Prevent broken code from merging |
| Actions permissions | Allow all actions | Needed for setup-java, setup-node, etc. |

### Secrets (None Required)

The pipeline uses no secrets — the backend runs with H2 embedded database and auto-generated JWT keys during CI. No API keys, database credentials, or deployment tokens are needed.

---

## 6. Local Development Workflow

```bash
# Run backend tests locally (same as CI)
cd insurance-backend
export JAVA_HOME=/path/to/jdk-21
mvn clean test

# Run frontend build locally (same as CI)
cd insurance-frontend
npm ci
npx tsc --noEmit
npm run build

# Run API tests locally (backend must be running)
cd insurance-backend && mvn spring-boot:run &
cd insurance-api-testing && mvn test
```

---

## 7. Pipeline Costs

| Resource | Limit (Free Tier) | Estimated Usage |
|----------|-------------------|-----------------|
| GitHub Actions minutes | 2,000/month (private) or unlimited (public) | ~5 min per CI run |
| Artifact storage | 500 MB | ~10 MB per run (7-day retention) |
| Concurrent jobs | 20 | 2-3 per run |

**Cost: $0** — Fully within GitHub free tier limits.
