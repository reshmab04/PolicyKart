import api from './api';

export interface CustomerListItem {
  id: number;
  customerId: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  gender: string | null;
  mobileNumber: string;
  email: string;
  status: string;
  registrationDate: string | null;
  createdAt: string;
}

export interface CustomerDetail extends CustomerListItem {
  middleName: string | null;
  maritalStatus: string | null;
  nationality: string | null;
  occupation: string | null;
  annualIncome: number | null;
  alternateMobile: string | null;
  notes: string | null;
  addresses: Address[];
  kycDocuments: KycDocument[];
  nominees: NomineeInfo[];
}

export interface Address {
  id?: number;
  addressType: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  state: string;
  country: string;
  pinCode: string;
  sameAsPermanent?: boolean;
}

export interface KycDocument {
  id?: number;
  documentType: string;
  documentNumber: string;
  kycStatus?: string;
  verificationDate?: string;
  verificationRemarks?: string;
}

export interface NomineeInfo {
  id?: number;
  fullName: string;
  relationship: string;
  dateOfBirth?: string;
  contactNumber?: string;
  percentage?: number;
  address?: string;
}

export interface CustomerRequest {
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: string;
  gender?: string;
  maritalStatus?: string;
  nationality?: string;
  occupation?: string;
  annualIncome?: number;
  mobileNumber: string;
  alternateMobile?: string;
  email: string;
  notes?: string;
  addresses?: Address[];
  kycDocuments?: Omit<KycDocument, 'id' | 'kycStatus' | 'verificationDate' | 'verificationRemarks'>[];
  nominees?: Omit<NomineeInfo, 'id'>[];
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const customerService = {
  getAll: (params: { page?: number; size?: number; search?: string; status?: string; sortBy?: string; sortDir?: string }) =>
    api.get<{ data: PaginatedResponse<CustomerListItem> }>('/customers', { params }),

  getById: (id: number) =>
    api.get<{ data: CustomerDetail }>(`/customers/${id}`),

  create: (data: CustomerRequest) =>
    api.post<{ data: CustomerDetail }>('/customers', data),

  update: (id: number, data: CustomerRequest) =>
    api.put<{ data: CustomerDetail }>(`/customers/${id}`, data),
};
