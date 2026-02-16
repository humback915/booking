import apiClient from './client';
import type { ApiResponse, LoginResponse } from '../types';

export const authApi = {
  signup: (email: string, password: string, name: string) =>
    apiClient.post<ApiResponse<void>>('/auth/signup', { email, password, name }),

  login: (email: string, password: string) =>
    apiClient.post<ApiResponse<LoginResponse>>('/auth/login', { email, password }),

  logout: () =>
    apiClient.post<ApiResponse<void>>('/auth/logout'),

  refresh: () =>
    apiClient.post<ApiResponse<LoginResponse>>('/auth/refresh'),
};
