import api from './api';

export interface ProductCoverage {
  id: number;
  coverageName: string;
  coverageDescription: string | null;
  coverageAmount: number | null;
  isIncluded: boolean;
}

export interface ProductRider {
  id: number;
  riderName: string;
  riderDescription: string | null;
  riderPremium: number | null;
  isOptional: boolean;
}

export interface Product {
  id: number;
  productCode: string;
  productName: string;
  category: 'HEALTH' | 'LIFE' | 'TERM' | 'MOTOR' | 'TRAVEL';
  description: string | null;
  insuranceProvider: string | null;
  coverageType: string | null;
  minAge: number | null;
  maxAge: number | null;
  minCoverageAmount: number | null;
  maxCoverageAmount: number | null;
  basePremium: number | null;
  policyDuration: number | null;
  waitingPeriod: number | null;
  deductible: number | null;
  coPayment: number | null;
  taxPercentage: number | null;
  status: string;
  effectiveDate: string | null;
  expiryDate: string | null;
  termsAndConditions: string | null;
  coverages: ProductCoverage[];
  riders: ProductRider[];
}

export interface PremiumBreakdown {
  productId: number;
  productName: string;
  coverageAmount: number;
  policyDuration: number;
  customerAge: number;
  basePremium: number;
  ageLoading: number;
  riskLoading: number;
  riderPremium: number;
  addOnCharges: number;
  discount: number;
  subtotal: number;
  taxPercentage: number;
  taxAmount: number;
  finalPremium: number;
}

export const productService = {
  getAll: (category?: string) =>
    api.get<{ data: Product[] }>('/products', { params: category ? { category } : {} }),

  getById: (id: number) =>
    api.get<{ data: Product }>(`/products/${id}`),

  calculatePremium: (id: number, params: {
    customerAge: number;
    coverageAmount: number;
    policyDuration?: number;
    hasRiders?: boolean;
    hasAddOns?: boolean;
  }) => api.get<{ data: PremiumBreakdown }>(`/products/${id}/calculate-premium`, { params }),
};
