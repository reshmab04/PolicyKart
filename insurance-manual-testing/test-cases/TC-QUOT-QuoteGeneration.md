# Test Cases — Quote Generation Module (TC-QUOT)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-QUOT-001 | Generate quote — full valid flow | Critical | Product and customer exist | 1. Navigate to /quotes/generate 2. Select product 3. Select customer 4. Enter coverage amount within range 5. Enter policy term 6. Click "Calculate Premium" | Quote generated. Premium breakdown shown: base premium, GST, total. Quote saved with GENERATED status. |
| TC-QUOT-002 | Generate quote — coverage below minimum | High | Product with min coverage 100,000 | 1. Start quote wizard 2. Enter coverage: 10,000 | Validation error: "Coverage must be at least ₹1,00,000". |
| TC-QUOT-003 | Generate quote — coverage above maximum | High | Product with max coverage 50,00,000 | 1. Start quote wizard 2. Enter coverage: 1,00,00,000 | Validation error: "Coverage cannot exceed ₹50,00,000". |
| TC-QUOT-004 | Generate quote — view premium breakdown | Critical | Quote generated | 1. Complete quote wizard | Premium breakdown card shows: base premium, risk loading, taxes (18% GST), total premium. |
| TC-QUOT-005 | View quote list | Critical | Quotes exist | 1. Navigate to /quotes | Table with: quote reference, customer name, product, coverage, premium, status, date. |
| TC-QUOT-006 | View quote detail | Critical | Quote exists | 1. Click on a quote row | Detail page: customer info, product info, coverage, premium breakdown, status, "Apply Now" button. |
| TC-QUOT-007 | Quote list — status filter | Medium | Quotes with various statuses | 1. Filter by status: GENERATED | Only GENERATED quotes shown. |
| TC-QUOT-008 | Quote list — pagination | High | More than 10 quotes | 1. Navigate pages | Pagination works. Page counter updates. |
| TC-QUOT-009 | Quote status badges | Medium | Quotes in various statuses | 1. View quote list | Badges: GENERATED (blue), ACCEPTED (green), EXPIRED (gray), REJECTED (red). |
| TC-QUOT-010 | Apply from quote | Critical | GENERATED quote exists | 1. View quote detail 2. Click "Apply Now" | Redirected to /applications/submit with quote data pre-populated. |
| TC-QUOT-011 | Quote API — POST /api/quotes/generate | Critical | Valid auth token | 1. POST with productId, customerId, coverageAmount, policyTerm | 200 OK. Quote with premium breakdown returned. |
| TC-QUOT-012 | Quote API — GET /api/quotes | Critical | Quotes exist | 1. GET /api/quotes | 200 OK. Paginated quote list. |
| TC-QUOT-013 | Quote API — GET /api/quotes/{id} | High | Quote exists | 1. GET /api/quotes/1 | 200 OK. Full quote details. |
| TC-QUOT-014 | Quote API — invalid product ID | High | — | 1. POST /api/quotes/generate with productId: 99999 | Error: "Product not found". |
| TC-QUOT-015 | Quote API — invalid customer ID | High | — | 1. POST /api/quotes/generate with customerId: 99999 | Error: "Customer not found". |
| TC-QUOT-016 | Quote — premium calculation accuracy | Critical | Known product pricing | 1. Generate quote with specific coverage 2. Verify premium math | Premium = basePremium * (coverage / defaultCoverage) * ageFactor. GST = premium * 0.18. Total matches. |
| TC-QUOT-017 | Quote — expiry display | Medium | Quote near expiry | 1. View quote with approaching expiry | Expiry date shown. Status changes to EXPIRED after validity period. |
| TC-QUOT-018 | Multiple quotes for same customer | Medium | Customer exists | 1. Generate quote 1 2. Generate quote 2 for same customer | Both quotes saved independently with different IDs. |
| TC-QUOT-019 | Quote wizard — back navigation | Low | In quote wizard | 1. Fill step 1 2. Go to step 2 3. Click back | Step 1 data preserved. Can navigate forward again. |
| TC-QUOT-020 | Quote wizard — step validation | High | In quote wizard | 1. Try to advance without filling required fields | Cannot proceed. Validation errors shown on current step. |

**Total: 20 test cases**
