# Deployment Guide — PolicyKart

**Project**: PolicyKart (SecureInsure) — Core Insurance Management System
**Version**: 2.0
**Date**: December 2026
**Cost**: $0 (free tier services)
**Live URLs**:
- Frontend: https://policy-kart-u4tm.vercel.app
- Backend API: https://policykart-backend.onrender.com
- Swagger UI: https://policykart-backend.onrender.com/swagger-ui.html
- Health Check: https://policykart-backend.onrender.com/api/health

---

## 1. Architecture Overview

```
┌─────────────────┐     HTTPS     ┌──────────────────────┐
│   Vercel (Free) │ ──────────→   │  Render (Free Tier)  │
│   Static React  │   /api/*      │  Spring Boot + H2    │
│   Frontend      │   rewrite     │  Backend API         │
└─────────────────┘               └──────────────────────┘
  policykart.vercel.app            policykart-backend.onrender.com
```

| Component | Service | Plan | Limits |
|-----------|---------|------|--------|
| Frontend | Vercel | Hobby (free) | 100 GB bandwidth/month, unlimited deploys |
| Backend | Render | Free | 750 hours/month, spins down after 15 min inactivity, 512 MB RAM |
| Database | H2 Embedded | Built-in | File-based, persists with container (resets on redeploy) |
| Domain | None required | — | Uses free *.vercel.app and *.onrender.com subdomains |

**Important limitations of Render free tier:**
- Instance spins down after 15 minutes of inactivity (first request after spin-down takes ~30-60 seconds)
- 512 MB RAM limit
- H2 data resets when the container redeploys (acceptable for demo purposes)

---

## 2. Prerequisites

- GitHub account (free)
- Vercel account (free, sign up with GitHub)
- Render account (free, sign up with GitHub)
- Repository pushed to GitHub

### Push to GitHub

```bash
# Create repo (via github.com or gh CLI)
# Then:
git remote add origin https://github.com/<your-username>/PolicyKart.git
git push -u origin main
```

---

## 3. Backend Deployment (Render)

### Option A: Using render.yaml (Blueprint)

1. Go to [render.com/dashboard](https://dashboard.render.com)
2. Click **New** → **Blueprint**
3. Connect your GitHub repo
4. Render reads `render.yaml` and creates the service automatically
5. The JWT_SECRET is auto-generated

### Option B: Manual Setup

1. Go to [render.com/dashboard](https://dashboard.render.com)
2. Click **New** → **Web Service**
3. Connect your GitHub repo
4. Configure:

| Setting | Value |
|---------|-------|
| Name | `policykart-backend` |
| Root Directory | `insurance-backend` |
| Runtime | Docker |
| Dockerfile Path | `Dockerfile` |
| Plan | Free |
| Health Check Path | `/api/health` |

5. Add environment variables:

| Variable | Value |
|----------|-------|
| `SERVER_PORT` | `8080` |
| `JWT_SECRET` | (click Generate) |
| `CORS_ALLOWED_ORIGINS` | `https://policykart.vercel.app` |
| `H2_CONSOLE_ENABLED` | `false` |
| `LOG_LEVEL_APP` | `INFO` |
| `LOG_LEVEL_SECURITY` | `WARN` |

6. Click **Create Web Service**
7. Wait for build (~3-5 minutes)
8. Verify: `https://policykart-backend.onrender.com/api/health`

---

## 4. Frontend Deployment (Vercel)

1. Go to [vercel.com](https://vercel.com) and sign in with GitHub
2. Click **Add New** → **Project**
3. Import your GitHub repo
4. Configure:

| Setting | Value |
|---------|-------|
| Framework Preset | Vite |
| Root Directory | `insurance-frontend` |
| Build Command | `npm run build` |
| Output Directory | `dist` |
| Install Command | `npm ci` |

5. Add environment variable:

| Variable | Value |
|----------|-------|
| `VITE_API_BASE_URL` | `https://policykart-backend.onrender.com/api` |

6. Click **Deploy**
7. Wait for build (~1-2 minutes)
8. Verify: `https://policykart.vercel.app` (or the auto-assigned URL)

### Update CORS on Render

After getting your Vercel URL, update the `CORS_ALLOWED_ORIGINS` on Render:

```
CORS_ALLOWED_ORIGINS=https://your-project.vercel.app,http://localhost:5173
```

---

## 5. Verification Checklist

After both services are deployed:

| # | Check | URL | Expected |
|---|-------|-----|----------|
| 1 | Backend health | `https://<backend>.onrender.com/api/health` | `{"success":true,"data":{"status":"UP"}}` |
| 2 | Frontend loads | `https://<frontend>.vercel.app` | PolicyKart login page |
| 3 | Login works | Login with admin@cis.com / Admin@123 | Dashboard with stat cards |
| 4 | API calls work | Navigate to Customers page | Customer list loads |
| 5 | Security headers | Check response headers | X-Frame-Options, X-Content-Type-Options present |

**Do not mark deployment as successful until the public URL has been verified.**

---

## 6. Continuous Deployment

Both services support auto-deploy on push to main:

| Service | Trigger | Action |
|---------|---------|--------|
| Render | Push to `main` | Rebuilds Docker image, redeploys backend |
| Vercel | Push to `main` | Rebuilds frontend, deploys to CDN |
| Vercel | Pull Request | Creates preview deployment |

Combined with the GitHub Actions CI pipeline (Phase 6), the flow is:

```
Push to main
  → GitHub Actions: Run tests (ci.yml)
  → Render: Rebuild and deploy backend
  → Vercel: Rebuild and deploy frontend
```

---

## 7. Environment Variables Summary

### Backend (Render)

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `SERVER_PORT` | No | 8080 | HTTP port |
| `JWT_SECRET` | Yes | (auto-generated if blank) | JWT signing key |
| `CORS_ALLOWED_ORIGINS` | Yes | localhost:5173 | Comma-separated allowed origins |
| `H2_CONSOLE_ENABLED` | No | true | Disable in production |
| `DB_URL` | No | file:./data/secureinsure | H2 database URL |
| `LOG_LEVEL_APP` | No | DEBUG | Application log level |

### Frontend (Vercel)

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `VITE_API_BASE_URL` | Yes | /api | Backend API base URL |

---

## 8. Troubleshooting

| Issue | Cause | Fix |
|-------|-------|-----|
| First load is slow (~30s) | Render free tier spins down after 15 min | Normal behavior; subsequent requests are fast |
| CORS errors in browser | Vercel URL not in CORS_ALLOWED_ORIGINS | Update Render env var with exact Vercel URL |
| Login fails after redeploy | H2 data reset on redeploy | Normal — DataSeeder recreates demo data on startup |
| Build fails on Render | Maven/JDK version mismatch | Dockerfile pins Temurin JDK 21, should work |
| Frontend 404 on refresh | SPA routing not configured | vercel.json has rewrite rule for all paths |

---

## 9. Cost Summary

| Service | Plan | Monthly Cost |
|---------|------|-------------|
| GitHub | Free | $0 |
| GitHub Actions | Free (2,000 min/month) | $0 |
| Render | Free (750 hrs/month) | $0 |
| Vercel | Hobby | $0 |
| Domain | Not required | $0 |
| **Total** | | **$0** |
