import api from './api';

export interface PolicyListItem {
  id: number;
  policyNumber: string;
  status: string;
  paymentStatus: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  productId: number;
  productName: string;
  productCategory: string;
  coverageAmount: number;
  premiumAmount: number;
  startDate: string;
  endDate: string;
  issueDate: string;
  createdAt: string;
}

export interface PolicyDetail extends PolicyListItem {
  applicationId: number;
  applicationNumber: string;
  quoteId: number;
  quoteNumber: string;
  policyType: string;
  planName: string;
  policyDuration: number;
  deductible: number | null;
  coPayment: number | null;
  policyVersion: number;
  createdBy: string | null;
  approvedBy: string | null;
  updatedAt: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const policyService = {
  getAll: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<PolicyListItem> }>('/policies', { params }),

  getById: (id: number) =>
    api.get<{ data: PolicyDetail }>(`/policies/${id}`),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<PolicyListItem> }>(`/policies/customer/${customerId}`, { params }),

  issueFromApplication: (applicationId: number) =>
    api.post<{ data: PolicyDetail }>(`/policies/issue/${applicationId}`),

  activate: (id: number) =>
    api.patch<{ data: PolicyDetail }>(`/policies/${id}/activate`),

  cancel: (id: number, reason?: string) =>
    api.patch<{ data: PolicyDetail }>(`/policies/${id}/cancel`, null, { params: { reason } }),

  downloadDocument: (id: number) =>
    api.get(`/policies/${id}/document`, { responseType: 'blob' }),
};
