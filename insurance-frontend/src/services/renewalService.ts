import api from './api';

export interface RenewalListItem {
  id: number;
  status: string;
  policyId: number;
  policyNumber: string;
  policyStatus: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  productName: string;
  productCategory: string;
  previousCoverage: number;
  renewalCoverage: number;
  previousPremium: number;
  renewalPremium: number;
  discount: number;
  renewalDate: string;
  expiryDate: string;
  paymentStatus: string | null;
  reminderSent: boolean;
  createdAt: string;
}

export interface RenewalOfferRequest {
  policyId: number;
  renewalCoverage?: number;
  discount?: number;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const renewalService = {
  getAll: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<RenewalListItem> }>('/renewals', { params }),

  getById: (id: number) =>
    api.get<{ data: RenewalListItem }>(`/renewals/${id}`),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<RenewalListItem> }>(`/renewals/customer/${customerId}`, { params }),

  generateOffer: (data: RenewalOfferRequest) =>
    api.post<{ data: RenewalListItem }>('/renewals/generate-offer', data),

  confirm: (id: number) =>
    api.post<{ data: RenewalListItem }>(`/renewals/${id}/confirm`),

  decline: (id: number) =>
    api.post<{ data: RenewalListItem }>(`/renewals/${id}/decline`),
};
