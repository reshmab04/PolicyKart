# Demo Walkthrough Guide — PolicyKart

**Duration**: 15–20 minutes (full demo) | 8–10 minutes (highlights only)
**Prerequisites**: Backend running on port 8080, frontend on port 5173

---

## Setup (Before the Demo)

```bash
# Terminal 1 — Backend
cd ~/CoreInsuranceSystem/insurance-backend
export JAVA_HOME=~/.local/java/jdk-21.0.2.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:~/.local/maven/apache-maven-3.9.6/bin:$PATH"
mvn spring-boot:run

# Terminal 2 — Frontend
cd ~/CoreInsuranceSystem/insurance-frontend
npm run dev
```

Open http://localhost:5173 in your browser. Keep the browser console open (F12) to show no errors.

---

## Act 1: First Impressions (2 min)

### 1.1 Landing Page

**Show**: Open http://localhost:5173

> "This is PolicyKart — a Core Insurance Management System I built from scratch. The landing page gives an overview of all 12 modules and 8 user roles."

**Walk through**:
- Scroll to show the **12 Integrated Modules** grid
- Point out the **8 User Roles** section with descriptions
- Scroll to **Technology Stack** cards (React, Spring Boot, JUnit, GitHub Actions, Docker)
- Click **"View All Features"** to show the detailed features page

### 1.2 Features Page

> "This page details every feature per module — from customer registration through claims settlement."

- Scroll through 2–3 module cards showing the checkmark feature lists
- Point out the **Security Features** section (BCrypt, JWT, RBAC, account lockout)
- Show the **QA & Testing** stats (63+ unit tests, 26 UAT scenarios)
- Click **"Sign In"** to go to login

---

## Act 2: Authentication & Role-Based Access (3 min)

### 2.1 Login Page

> "The login page has quick-fill buttons for all demo roles. Let me show how role-based access works."

**Show**: Point out the **"Back to home"** link and **7 demo credential buttons**

### 2.2 Admin Login

- Click the **Admin** button (fills in admin@cis.com / Admin@123)
- Click **Sign In**
- **Show**: Admin Dashboard with:
  - KPI stat cards (Total Customers, Active Policies, Pending Applications, Pending Claims)
  - Revenue stats (Total Premium Collected, Claims Settled)
  - Recent Activity table

> "The admin sees the full picture — business metrics, revenue, and system-wide activity."

### 2.3 Sidebar Navigation

- **Show**: Sidebar with 4 grouped sections — Overview, Management, Operations, System
- **Toggle**: Click the **Collapse** button to show collapsed sidebar
- **Toggle**: Click **Dark Mode** in the sidebar footer

> "Every page supports dark mode. The sidebar is fully collapsible and responsive."

### 2.4 Role Switching (Quick Demo)

- Click **Sign Out** → Click **Customer** button → Sign In
- **Show**: Customer Dashboard (personal policies, claims, payment summary)
- Point out the **different sidebar** (My Insurance, Account sections only)

> "Each role gets a tailored dashboard and navigation. The customer sees only their own data."

- Sign out → Sign back in as **Admin** for the remaining demo

---

## Act 3: Core Insurance Workflow (5 min)

### 3.1 Customer Management

**Navigate**: Sidebar → Customers

> "Full customer lifecycle — registration, search, and detailed profiles."

- **Show**: Customer list with search bar, pagination
- **Click** on a customer to show the detail page
- Point out: Personal info, linked policies, claims, documents

**Optional**: Click **"Register Customer"** to show the multi-step wizard
- Step 1: Personal Information
- Step 2: Address Details
- Step 3: KYC Documents (file upload)
- Step 4: Nominee Details

### 3.2 Product Catalog

**Navigate**: Sidebar → Products

> "Five insurance product types — Life, Health, Auto, Home, Travel."

- **Show**: Product grid with cards (name, category, premium range)
- **Click** a product to show detail page with tabs (Overview, Coverage, Pricing)
- Point out the **Compare Products** feature

### 3.3 Quote Generation

**Navigate**: Sidebar → Quotes

> "Real-time premium calculation based on coverage amount, age, and risk factors."

- **Show**: Quote list with status badges (Draft, Active, Expired, Converted)
- **Click** on a quote to show the premium breakdown:
  - Base premium, age loading, risk loading, rider premium, tax (GST 18%), discounts, final premium

> "The premium engine calculates everything server-side — no hardcoded numbers."

### 3.4 Underwriting

**Navigate**: Sidebar → Underwriting

> "Applications that need manual review land in the underwriter's queue with risk scores."

- **Show**: Review queue with priority badges (Low/Medium/High/Critical)
- Point out risk score progress bars
- **Click** a review to show the split-panel detail (application info + assessment form)

### 3.5 Policies

**Navigate**: Sidebar → Policies

> "Active policies with full lifecycle tracking."

- **Show**: Policy list with status badges (Active, Draft, Expired, Cancelled)
- **Click** a policy to show:
  - Policy details, coverage, premium
  - Timeline of lifecycle events
  - Linked payments and documents

---

## Act 4: Financial & Claims (3 min)

### 4.1 Payments

**Navigate**: Sidebar → Payments

> "Payment processing with a mock gateway — clearly labeled as mock, but demonstrates the complete flow."

- **Show**: Payment list with status badges (Completed, Pending, Failed)
- **Click** a payment to show invoice/receipt details

### 4.2 Renewals

**Navigate**: Sidebar → Renewals

> "Automated renewal detection before policy expiry with offer comparison."

- **Show**: Renewal list (Upcoming, Offers, Completed views)

### 4.3 Claims Management

**Navigate**: Sidebar → Claims

> "The most complex module — full claims lifecycle from filing to settlement."

- **Show**: Claims list with status badges
- **Click** a claim to show the detail page:
  - Claim status lifecycle: Filed → Under Review → Investigation → Approved → Settlement → Closed
  - Incident details, documents, investigation notes
  - Approved vs. requested amounts

---

## Act 5: System Features (3 min)

### 5.1 Notifications

**Navigate**: Sidebar → Notifications

> "In-app notification system categorized by policy events, payments, and claims."

- **Show**: Notification list with All/Unread tabs
- Mark a notification as read

### 5.2 Audit Log

**Navigate**: Sidebar → Audit Log

> "Complete audit trail for compliance — every action is logged with who, what, when."

- **Show**: Audit log with filtering (by user, action type, module, date range)
- Point out the detailed entries showing before/after data

### 5.3 Responsive Design

> "Let me show this works on mobile too."

- Open browser DevTools → Toggle device toolbar → Select iPhone
- **Show**: Mobile sidebar (hamburger menu → Sheet drawer)
- Navigate to dashboard → Show stat cards stacking to 1 column
- Navigate to a data table → Show horizontal scroll behavior

### 5.4 Dark Mode

If not already shown, toggle dark mode:

> "Full dark mode support across every component and chart."

---

## Act 6: Technical Deep Dive (3 min)

### 6.1 API (Swagger)

**Open**: http://localhost:8080/swagger-ui.html

> "Every API endpoint is documented with SpringDoc OpenAPI."

- **Show**: Grouped controllers, expand one to show endpoints
- Point out the ApiResponse wrapper pattern

### 6.2 Database

**Open**: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/secureinsure`
- User: `SA`, no password

> "18 JPA entities auto-generating the schema. Here's the actual data."

- Run: `SELECT COUNT(*) FROM USERS` to show seeded users
- Run: `SELECT * FROM INSURANCE_PRODUCT` to show product data

### 6.3 Security Demo

> "Let me show the security features in action."

- **Show**: Browser DevTools → Application → Local Storage → JWT token stored
- **Show**: Network tab → Any API call → Authorization: Bearer header
- **Optional**: Try accessing admin endpoint from customer login → 403 Forbidden

### 6.4 CI/CD & Code Quality

> "Three GitHub Actions workflows — CI pipeline, security scanning, and frontend preview."

- Open `.github/workflows/ci.yml` in your editor
- Point out: backend build + test, frontend type-check + build, API tests
- Show `Dockerfile` for multi-stage Docker build

---

## Closing (1 min)

> "To summarize — PolicyKart is a full-stack insurance platform with:
> - 12 integrated modules covering the complete policy lifecycle
> - 8 user roles with tailored dashboards and access control
> - 63+ automated tests plus 26 browser-verified UAT scenarios
> - Zero-cost deployment infrastructure with CI/CD
> - Comprehensive documentation — architecture, API reference, database schema, and test reports
>
> Everything was built from scratch — the backend, frontend, testing framework, and deployment configuration."

---

## Quick Demo (8 min version)

If time is limited, cover only:

1. **Landing page** → scroll through modules and roles (1 min)
2. **Admin login** → dashboard, dark mode toggle (1 min)
3. **Customer list** → click detail → show linked data (1 min)
4. **Product catalog** → click product detail (1 min)
5. **Quote detail** → show premium breakdown (1 min)
6. **Policy detail** → show lifecycle timeline (1 min)
7. **Claims detail** → show status workflow (1 min)
8. **Swagger UI** → show API documentation (1 min)

---

## Common Demo Issues & Fixes

| Issue | Fix |
|-------|-----|
| Backend won't start | Check JAVA_HOME and PATH exports |
| Frontend shows blank page | Run `npm install` first, then `npm run dev` |
| Login fails | Backend might not be running — check http://localhost:8080/api/health |
| Admin account locked | Wait 60 seconds (lockout from previous failed attempts) |
| Charts not loading | Clear browser cache, hard refresh (Cmd+Shift+R) |
| Dark mode flickers | Refresh page after toggling (theme persists in localStorage) |
