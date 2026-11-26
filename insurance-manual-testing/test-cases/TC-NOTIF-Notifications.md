# Test Cases — Notifications Module (TC-NOTIF)

| TC ID | Title | Priority | Precondition | Steps | Expected Result |
|-------|-------|----------|-------------|-------|-----------------|
| TC-NOTIF-001 | View notifications page | Critical | Logged in | 1. Navigate to /notifications | Page displays with "All" and "Unread" tabs. Header: "Notifications". |
| TC-NOTIF-002 | Notifications — empty state | Medium | No notifications for user | 1. View /notifications | Bell icon, "No notifications", "You're all caught up!" |
| TC-NOTIF-003 | Notifications — All tab | High | Notifications exist | 1. Click "All" tab | All notifications (read + unread) displayed. |
| TC-NOTIF-004 | Notifications — Unread tab | High | Mix of read/unread notifications | 1. Click "Unread" tab | Only unread notifications shown. |
| TC-NOTIF-005 | Mark single notification as read | Critical | Unread notification exists | 1. Click checkmark button on unread notification | Notification marked as read. Mail icon changes from filled to open. Background highlight removed. |
| TC-NOTIF-006 | Mark All Read | Critical | Multiple unread notifications | 1. Click "Mark All Read" button | All notifications marked as read. Success toast. Unread tab shows empty. |
| TC-NOTIF-007 | Notification type badges | Medium | Various notification types | 1. View notifications | Type badges with correct colors: REGISTRATION (blue), POLICY_ISSUED (green), PAYMENT_FAILED (red), CLAIM_SUBMITTED (amber), RENEWAL_REMINDER (orange). |
| TC-NOTIF-008 | Time ago display | Medium | Notifications at various times | 1. View notifications | "Just now", "5m ago", "2h ago", "3d ago" formats. |
| TC-NOTIF-009 | Notification — unread visual indicator | Medium | Mix of read/unread | 1. View notification list | Unread: filled Mail icon + primary color + bg highlight. Read: open MailOpen icon + muted text. |
| TC-NOTIF-010 | Notifications — pagination | Medium | More than 15 notifications | 1. Navigate pages | Pagination works. Shows "Showing 1-15 of N". |
| TC-NOTIF-011 | Notification API — GET /api/notifications | Critical | Notifications exist | 1. GET /api/notifications?userId=1 | 200 OK. Paginated notifications. |
| TC-NOTIF-012 | Notification API — GET unread | High | Unread notifications | 1. GET /api/notifications/unread?userId=1 | 200 OK. Only unread notifications. |
| TC-NOTIF-013 | Notification API — GET count | High | Unread notifications | 1. GET /api/notifications/count?userId=1 | 200 OK. {unreadCount: N}. |
| TC-NOTIF-014 | Notification API — PATCH mark as read | High | Unread notification | 1. PATCH /api/notifications/1/read | 200 OK. Notification marked read. |
| TC-NOTIF-015 | Notification API — POST mark all read | High | Unread notifications | 1. POST /api/notifications/mark-all-read?userId=1 | 200 OK. All marked read. |

**Total: 15 test cases**
