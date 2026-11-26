import api from './api';

export interface AuditLogItem {
  id: number;
  userId: number;
  userEmail: string;
  userRole: string;
  action: string;
  entityType: string;
  entityId: number | null;
  oldValue: string | null;
  newValue: string | null;
  timestamp: string;
  ipAddress: string | null;
  comments: string | null;
  actionResult: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const auditService = {
  getAll: (params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<AuditLogItem> }>('/audit', { params }),

  getByEntity: (entityType: string, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<AuditLogItem> }>(`/audit/entity/${entityType}`, { params }),

  getByUser: (userId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<AuditLogItem> }>(`/audit/user/${userId}`, { params }),
};
