export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp?: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface DashboardStats {
  totalCustomers: number;
  totalPolicies: number;
  activePolicies: number;
  pendingApplications: number;
  manualReviewRequired: number;
  documentsRequired: number;
  pendingClaims: number;
  claimsUnderInvestigation: number;
  claimsApproved: number;
  claimsRejected: number;
  settlementPending: number;
  upcomingRenewals: number;
  totalQuotes: number;
  totalPremiumCollected: number;
  totalClaimSettled: number;
}
