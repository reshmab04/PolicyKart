import api from './api';

export interface QuoteListItem {
  id: number;
  quoteNumber: string;
  status: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  productId: number;
  productName: string;
  productCategory: string;
  coverageAmount: number;
  policyDuration: number;
  finalPremium: number;
  createdDate: string;
  expiryDate: string | null;
}

export interface QuoteDetail extends QuoteListItem {
  startDate: string | null;
  endDate: string | null;
  customerAge: number;
  deductible: number | null;
  coPayment: number | null;
  basePremium: number;
  ageLoading: number;
  riskLoading: number;
  riderPremium: number;
  addOnCharges: number;
  discount: number;
  taxAmount: number;
}

export interface QuoteRequest {
  customerId: number;
  productId: number;
  coverageAmount: number;
  policyDuration?: number;
  startDate?: string;
  customerAge: number;
  hasRiders?: boolean;
  hasAddOns?: boolean;
  deductible?: number;
  coPayment?: number;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const quoteService = {
  getAll: (params: { page?: number; size?: number; status?: string; sortBy?: string; sortDir?: string }) =>
    api.get<{ data: PaginatedResponse<QuoteListItem> }>('/quotes', { params }),

  getById: (id: number) =>
    api.get<{ data: QuoteDetail }>(`/quotes/${id}`),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<QuoteListItem> }>(`/quotes/customer/${customerId}`, { params }),

  generate: (data: QuoteRequest) =>
    api.post<{ data: QuoteDetail }>('/quotes', data),

  updateStatus: (id: number, status: string) =>
    api.patch<{ data: QuoteDetail }>(`/quotes/${id}/status`, null, { params: { status } }),
};
