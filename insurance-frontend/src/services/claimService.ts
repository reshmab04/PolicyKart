import api from './api';

export interface ClaimListItem {
  id: number;
  claimNumber: string;
  status: string;
  policyId: number;
  policyNumber: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  productName: string;
  productCategory: string;
  claimType: string;
  claimCategory: string;
  incidentDate: string;
  submissionDate: string;
  requestedAmount: number;
  approvedAmount: number | null;
  assignedOfficerId: number | null;
  assignedOfficerName: string | null;
  createdAt: string;
}

export interface ClaimDetail extends ClaimListItem {
  incidentLocation: string;
  incidentDescription: string;
  claimAmount: number;
  investigationNotes: string | null;
  fraudFlags: string | null;
  decision: string | null;
  rejectionReason: string | null;
  settlementMethod: string | null;
  settlementDate: string | null;
  paymentReference: string | null;
  closureDate: string | null;
  updatedAt: string;
}

export interface ClaimRequest {
  policyId: number;
  claimType: string;
  claimCategory?: string;
  incidentDate: string;
  incidentLocation?: string;
  incidentDescription: string;
  requestedAmount: number;
}

export interface ClaimDecisionRequest {
  decision: string;
  approvedAmount?: number;
  rejectionReason?: string;
  investigationNotes?: string;
  settlementMethod?: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const claimService = {
  getAll: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ClaimListItem> }>('/claims', { params }),

  getById: (id: number) =>
    api.get<{ data: ClaimDetail }>(`/claims/${id}`),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ClaimListItem> }>(`/claims/customer/${customerId}`, { params }),

  getByPolicy: (policyId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ClaimListItem> }>(`/claims/policy/${policyId}`, { params }),

  getQueue: (params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ClaimListItem> }>('/claims/queue', { params }),

  submit: (data: ClaimRequest) =>
    api.post<{ data: ClaimDetail }>('/claims', data),

  investigate: (id: number, notes?: string) =>
    api.post<{ data: ClaimDetail }>(`/claims/${id}/investigate`, null, { params: { notes } }),

  submitDecision: (id: number, data: ClaimDecisionRequest) =>
    api.post<{ data: ClaimDetail }>(`/claims/${id}/decision`, data),

  settle: (id: number, method?: string) =>
    api.post<{ data: ClaimDetail }>(`/claims/${id}/settle`, null, { params: { method } }),

  close: (id: number) =>
    api.post<{ data: ClaimDetail }>(`/claims/${id}/close`),
};
