import api from './api';
import type { LoginRequest, RegisterRequest, AuthResponse, ApiResponse, User } from '@/types';

export interface ProfileUpdateData {
  firstName: string;
  lastName: string;
}

export interface PasswordChangeData {
  currentPassword: string;
  newPassword: string;
}

export const authService = {
  login: (data: LoginRequest) =>
    api.post<ApiResponse<AuthResponse>>('/auth/login', data),

  register: (data: RegisterRequest) =>
    api.post<ApiResponse<AuthResponse>>('/auth/register', data),

  logout: () => api.post('/auth/logout'),

  getCurrentUser: () =>
    api.get<ApiResponse<User>>('/auth/me'),

  updateProfile: (data: ProfileUpdateData) =>
    api.put<ApiResponse<AuthResponse>>('/auth/profile', data),

  changePassword: (data: PasswordChangeData) =>
    api.put<ApiResponse<void>>('/auth/password', data),
};
