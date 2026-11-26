# SecureInsure — Core Insurance Management System

A complete, full-stack insurance management platform for policy lifecycle management from customer registration through claims settlement.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.2, Spring Security, Spring Data JPA, H2/MySQL |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS v4, shadcn/ui |
| Testing | Selenium WebDriver + Java, TestNG, REST Assured, Postman |

## Quick Start

### Backend
```bash
cd insurance-backend
export JAVA_HOME=~/.local/java/jdk-21.0.2.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:~/.local/maven/apache-maven-3.9.6/bin:$PATH"
mvn spring-boot:run
```
Backend runs at http://localhost:8080  
H2 Console at http://localhost:8080/h2-console  
Swagger UI at http://localhost:8080/swagger-ui.html

### Frontend
```bash
cd insurance-frontend
npm install
npm run dev
```
Frontend runs at http://localhost:5173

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

## Project Structure

```
CoreInsuranceSystem/
├── insurance-backend/        # Java Spring Boot REST API
├── insurance-frontend/       # React TypeScript SPA
├── insurance-database/       # Schema DDL and seed scripts
├── insurance-automation/     # Selenium + TestNG framework
├── insurance-api-testing/    # REST Assured + Postman
├── insurance-manual-testing/ # Test case documentation
└── project-documentation/    # Architecture and guides
```

## Modules

- Authentication & Role-Based Access (8 roles)
- Customer Registration & KYC
- Insurance Product Catalog (Health, Life, Term, Motor, Travel)
- Quote Generation & Premium Calculation Engine
- Insurance Application & Underwriting
- Manual Review & Approval Workflow
- Policy Administration
- Payment Processing (Mock Gateway)
- Policy Renewal
- Claims Management & Settlement
- Notifications
- Audit Logging
- Role-Specific Dashboards

> **Note**: All premium calculations, risk rules, and product configurations are demonstration logic only — they do not represent actual insurer pricing.
