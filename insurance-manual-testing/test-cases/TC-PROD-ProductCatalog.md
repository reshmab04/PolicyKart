# Test Cases — Product Catalog Module (TC-PROD)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-PROD-001 | View product catalog | Critical | Products exist (5 seeded) | 1. Navigate to /products | Product grid displayed with all 5 insurance products (Term Life, Health, Motor, Home, Travel). |
| TC-PROD-002 | Product card display | High | Products exist | 1. View product catalog | Each card shows: product icon/image, name, description, category, base premium, "Get Quote" button. |
| TC-PROD-003 | View product detail | Critical | Products exist | 1. Click on a product card | Product detail page with Overview tab: name, description, category, base premium, min/max coverage, policy term, features. |
| TC-PROD-004 | Product detail — coverage info | High | Product exists | 1. View product detail | Coverage section shows min coverage, max coverage, default coverage, policy term. |
| TC-PROD-005 | Product detail — features list | Medium | Product with features | 1. View product detail | Features list shows all product features/benefits. |
| TC-PROD-006 | Get Quote from product detail | Critical | Product exists, logged in | 1. View product detail 2. Click "Get Quote" | Redirected to /quotes/generate with product pre-selected. |
| TC-PROD-007 | Product catalog — card layout responsive | Medium | Products exist | 1. View at desktop width (>1024px) 2. Resize to tablet 3. Resize to mobile | Grid adjusts: 3 columns → 2 columns → 1 column. |
| TC-PROD-008 | Product API — GET /api/products | Critical | Products exist | 1. GET /api/products | 200 OK. Array of all products with details. |
| TC-PROD-009 | Product API — GET /api/products/{id} | Critical | Product exists | 1. GET /api/products/1 | 200 OK. Single product with all fields. |
| TC-PROD-010 | Product API — GET /api/products/{invalid} | Medium | — | 1. GET /api/products/99999 | 404 Not Found or appropriate error. |
| TC-PROD-011 | Product catalog — search/filter | Medium | Products exist | 1. Search for "Health" | Filtered to show only Health insurance products. |
| TC-PROD-012 | Product — category display | Medium | Products across categories | 1. View catalog | Products show correct category badges (LIFE, HEALTH, MOTOR, HOME, TRAVEL). |
| TC-PROD-013 | Product — premium formatting | Low | Products exist | 1. View catalog | Premium amounts display in Indian format (e.g., ₹10,000). |
| TC-PROD-014 | Product — status badges | Medium | Active/inactive products | 1. View catalog | Only ACTIVE products shown. Status badge green for active. |
| TC-PROD-015 | Product catalog — empty state | Low | No products | 1. View /products | Empty state: "No products available". |

**Total: 15 test cases**
