import api from './api';
import type { ApiResponse, DashboardStats } from '@/types';

export const dashboardService = {
  getAdminStats: () =>
    api.get<ApiResponse<DashboardStats>>('/dashboard/admin'),

  getCustomerStats: (customerId: number) =>
    api.get<ApiResponse<DashboardStats>>(`/dashboard/customer/${customerId}`),

  getUnderwriterStats: () =>
    api.get<ApiResponse<DashboardStats>>('/dashboard/underwriter'),

  getClaimsStats: () =>
    api.get<ApiResponse<DashboardStats>>('/dashboard/claims'),
};
