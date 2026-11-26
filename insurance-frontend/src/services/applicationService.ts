import api from './api';

export interface ApplicationListItem {
  id: number;
  applicationNumber: string;
  status: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  productId: number;
  productName: string;
  productCategory: string;
  coverageAmount: number;
  finalPremium: number;
  riskScore: number | null;
  riskLevel: string | null;
  assignedUnderwriterName: string | null;
  submissionDate: string;
  createdAt: string;
}

export interface ApplicationDetail extends ApplicationListItem {
  quoteId: number;
  quoteNumber: string;
  medicalDeclaration: string | null;
  riskInformation: string | null;
  previousInsurance: string | null;
  previousClaimHistory: string | null;
  kycStatus: string;
  remarks: string | null;
  updatedAt: string;
}

export interface ApplicationRequest {
  quoteId: number;
  medicalDeclaration?: string;
  riskInformation?: string;
  previousInsurance?: string;
  previousClaimHistory?: string;
}

export interface ReviewItem {
  id: number;
  applicationId: number;
  applicationNumber: string;
  reviewType: string;
  triggerReason: string;
  riskScore: number;
  priority: string;
  status: string;
  assignedReviewerName: string | null;
  assignedDate: string | null;
  reviewComments: string | null;
  decision: string | null;
  decisionReason: string | null;
  approvalConditions: string | null;
  reviewTimestamp: string | null;
  escalationRemarks: string | null;
  createdAt: string;
}

export interface ReviewDecisionRequest {
  decision: string;
  decisionReason?: string;
  approvalConditions?: string;
  reviewComments?: string;
}

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const applicationService = {
  getAll: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ApplicationListItem> }>('/applications', { params }),

  getById: (id: number) =>
    api.get<{ data: ApplicationDetail }>(`/applications/${id}`),

  getByCustomer: (customerId: number, params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ApplicationListItem> }>(`/applications/customer/${customerId}`, { params }),

  getQueue: (params?: { page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ApplicationListItem> }>('/applications/queue', { params }),

  submit: (data: ApplicationRequest) =>
    api.post<{ data: ApplicationDetail }>('/applications', data),

  assignUnderwriter: (id: number, underwriterId: number) =>
    api.patch<{ data: ApplicationDetail }>(`/applications/${id}/assign`, null, { params: { underwriterId } }),

  updateStatus: (id: number, status: string, remarks?: string) =>
    api.patch<{ data: ApplicationDetail }>(`/applications/${id}/status`, null, { params: { status, remarks } }),
};

export const underwritingService = {
  getReviews: (params?: { status?: string; page?: number; size?: number }) =>
    api.get<{ data: PaginatedResponse<ReviewItem> }>('/underwriting/reviews', { params }),

  getReviewById: (id: number) =>
    api.get<{ data: ReviewItem }>(`/underwriting/reviews/${id}`),

  getReviewsByApplication: (applicationId: number) =>
    api.get<{ data: ReviewItem[] }>(`/underwriting/reviews/application/${applicationId}`),

  submitDecision: (reviewId: number, data: ReviewDecisionRequest) =>
    api.post<{ data: ReviewItem }>(`/underwriting/reviews/${reviewId}/decision`, data),
};
