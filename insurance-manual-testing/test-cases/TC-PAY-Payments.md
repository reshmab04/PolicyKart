# Test Cases — Payments Module (TC-PAY)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-PAY-001 | View payment list | Critical | Payments exist | 1. Navigate to /payments | Table: payment reference, invoice, customer, method, amount, status, date. |
| TC-PAY-002 | View payment detail | Critical | Payment exists | 1. Click on payment row | Detail page: header (reference + status badge), amount breakdown, customer card, payment method card, transaction details. |
| TC-PAY-003 | Payment detail — amount breakdown | Critical | Payment exists | 1. View payment detail | Shows: premium amount, GST (18%), total amount. Math correct. |
| TC-PAY-004 | Payment detail — status icon | Medium | Payments in various statuses | 1. View COMPLETED payment: CheckCircle (green) 2. View FAILED payment: XCircle (red) 3. View PENDING: Clock (amber) | Correct icon and color per status. |
| TC-PAY-005 | Payment detail — transaction info | High | Completed payment | 1. View payment detail | Transaction ID (TXN-...), transaction response, payment date, completion date shown. |
| TC-PAY-006 | Payment list — method display names | Medium | Payments with various methods | 1. View payment list | CREDIT_CARD → "Credit Card", DEBIT_CARD → "Debit Card", NET_BANKING → "Net Banking", UPI → "UPI". |
| TC-PAY-007 | Payment list — status badges | High | Various payment statuses | 1. View payment list | COMPLETED (green), PENDING (amber), FAILED (red), REFUNDED (purple). |
| TC-PAY-008 | Payment list — pagination | Medium | More than 10 payments | 1. Navigate pages | Pagination works. |
| TC-PAY-009 | Mock payment — creates correct records | Critical | PENDING_PAYMENT policy | 1. Trigger payment from policy detail | Payment record created: correct amount (premium + 18% GST), TXN- reference, COMPLETED status. |
| TC-PAY-010 | Mock payment — policy activation | Critical | Payment just completed | 1. After payment, check policy | Policy status: ACTIVE. Payment status: PAID. |
| TC-PAY-011 | Payment API — GET /api/payments | Critical | Payments exist | 1. GET /api/payments | 200 OK. Paginated payment list. |
| TC-PAY-012 | Payment API — GET /api/payments/{id} | High | Payment exists | 1. GET /api/payments/1 | 200 OK. Full payment details. |
| TC-PAY-013 | Payment API — GET /api/payments/policy/{id} | High | Policy with payments | 1. GET /api/payments/policy/1 | 200 OK. Payments for that policy. |
| TC-PAY-014 | Payment API — POST /api/payments/initiate | Critical | Valid policy | 1. POST with policyId, paymentMethod | 200 OK. Payment initiated with PENDING status. |
| TC-PAY-015 | Payment API — POST /api/payments/{id}/process | Critical | Initiated payment | 1. POST to process payment | 200 OK. Payment processed. Status: COMPLETED. |
| TC-PAY-016 | Payment — GST calculation accuracy | Critical | Known premium | 1. Pay for policy with premium ₹10,000 | GST = ₹1,800. Total = ₹11,800. |
| TC-PAY-017 | Payment detail — failure reason | Medium | Failed payment exists | 1. View failed payment detail | Failure reason displayed. |
| TC-PAY-018 | Payment detail — refund info | Medium | Refunded payment exists | 1. View refunded payment | Refund amount, refund date shown. |
| TC-PAY-019 | Payment list — empty state | Low | No payments | 1. Navigate to /payments | "No payments found" message. |
| TC-PAY-020 | Payment — unauthorized role | High | Logged in as QA | 1. POST /api/payments/initiate with QA token | 403 Forbidden or allowed (verify role configuration). |

**Total: 20 test cases**
