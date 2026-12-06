export type UserRole =
  | 'SUPER_ADMIN'
  | 'ADMIN'
  | 'CUSTOMER'
  | 'AGENT'
  | 'UNDERWRITER'
  | 'CLAIMS_OFFICER'
  | 'FINANCE'
  | 'QA';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  active: boolean;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  role?: UserRole;
}

export interface AuthResponse {
  id: number;
  token: string;
  refreshToken: string;
  email: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  message: string;
}
