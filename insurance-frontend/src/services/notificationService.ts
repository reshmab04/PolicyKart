import api from './api';

export interface NotificationItem {
  id: number;
  type: string;
  title: string;
  message: string;
  entityType: string | null;
  entityId: number | null;
  read: boolean;
  createdAt: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const notificationService = {
  getAll: (userId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<NotificationItem> }>('/notifications', {
      params: { userId, ...params },
    }),

  getUnread: (userId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<NotificationItem> }>('/notifications/unread', {
      params: { userId, ...params },
    }),

  getLatest: (userId: number) =>
    api.get<{ data: NotificationItem[] }>('/notifications/latest', { params: { userId } }),

  getUnreadCount: (userId: number) =>
    api.get<{ data: { unreadCount: number } }>('/notifications/count', { params: { userId } }),

  markAsRead: (id: number) =>
    api.patch<{ data: NotificationItem }>(`/notifications/${id}/read`),

  markAllAsRead: (userId: number) =>
    api.post('/notifications/mark-all-read', null, { params: { userId } }),
};
