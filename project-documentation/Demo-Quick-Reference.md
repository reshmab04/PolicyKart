# Demo Quick Reference — PolicyKart

One-page cheat sheet for presenting PolicyKart. Keep this beside you during the demo.

---

## Start Servers

```bash
# Backend (Terminal 1)
cd ~/CoreInsuranceSystem/insurance-backend
export JAVA_HOME=~/.local/java/jdk-21.0.2.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:~/.local/maven/apache-maven-3.9.6/bin:$PATH"
mvn spring-boot:run

# Frontend (Terminal 2)
cd ~/CoreInsuranceSystem/insurance-frontend
npm run dev
```

## URLs

| What | URL |
|------|-----|
| App | http://localhost:5173 |
| Swagger | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2-console |
| Health Check | http://localhost:8080/api/health |

## Demo Logins

| Role | Email | Password | Shows |
|------|-------|----------|-------|
| **Admin** | admin@cis.com | Admin@123 | Full dashboard, all modules |
| **Customer** | john.doe@email.com | Customer@123 | Self-service portal |
| **Underwriter** | underwriter@cis.com | Under@123 | Review queue |
| **Claims** | claims@cis.com | Claims@123 | Claims queue |

## Key Numbers to Remember

| Metric | Value |
|--------|-------|
| Modules | 12 |
| User roles | 8 |
| JPA entities | 18 |
| REST controllers | 14 |
| Backend source files | 97 |
| Frontend pages | 34 |
| Unit/integration tests | 63+ |
| UAT scenarios | 26 (all pass) |
| Manual test cases | 500+ |
| CI/CD workflows | 3 |
| Monthly cost | $0 |

## Demo Flow (choose one)

**Full (15 min)**: Landing → Login → Admin Dashboard → Customers → Products → Quotes → Underwriting → Policies → Payments → Claims → Audit → Responsive → Swagger → H2

**Quick (8 min)**: Landing → Admin Dashboard → Customer Detail → Product Detail → Quote Breakdown → Policy Timeline → Claim Workflow → Swagger

## Talking Points

- "Built from scratch — backend, frontend, testing, deployment"
- "Real-time premium calculation with risk factors"
- "Role-based access — each role sees different navigation and data"
- "Full claims lifecycle — Filed through Settlement to Closed"
- "Zero-cost deployment on Render + Vercel"
- "63+ automated tests plus 26 browser-verified UAT scenarios"
- "Mock payment gateway — labeled clearly, demonstrates complete flow"

## If Something Goes Wrong

| Problem | Quick Fix |
|---------|-----------|
| Login fails | Backend not running → check terminal, restart |
| Account locked | Wait 60s (auto-unlock) |
| Page blank | `npm install` → `npm run dev` |
| API errors | Check backend terminal for stack trace |
| Skip to Swagger | http://localhost:8080/swagger-ui.html always works |
