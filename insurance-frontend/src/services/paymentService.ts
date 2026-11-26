import api from './api';

export interface PaymentListItem {
  id: number;
  paymentReference: string;
  invoiceNumber: string;
  status: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  policyId: number | null;
  policyNumber: string | null;
  paymentAmount: number;
  premiumAmount: number;
  taxAmount: number;
  paymentMethod: string | null;
  paymentDate: string | null;
  createdAt: string;
}

export interface PaymentDetail extends PaymentListItem {
  transactionResponse: string | null;
  failureReason: string | null;
  retryCount: number;
  refundAmount: number | null;
  refundDate: string | null;
}

export interface PaymentRequest {
  policyId: number;
  paymentMethod: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const paymentService = {
  getAll: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<PaymentListItem> }>('/payments', { params }),

  getById: (id: number) =>
    api.get<{ data: PaymentDetail }>(`/payments/${id}`),

  getByPolicy: (policyId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<PaymentListItem> }>(`/payments/policy/${policyId}`, { params }),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<PaymentListItem> }>(`/payments/customer/${customerId}`, { params }),

  initiate: (data: PaymentRequest) =>
    api.post<{ data: PaymentDetail }>('/payments/initiate', data),

  process: (id: number) =>
    api.post<{ data: PaymentDetail }>(`/payments/${id}/process`),
};
