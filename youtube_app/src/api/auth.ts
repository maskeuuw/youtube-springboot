import axiosInstance from './axiosInstance';

export interface User {
  userId: number;
  userName: string;
  userEmail: string;
  userRole: string;
  userStatus: string;
  channelId?: number;
}

export interface AuthResponse {
  success: boolean;
  user?: User;
  message?: string;
}

export const login = (email: string, password: string) =>
  axiosInstance.post<AuthResponse>('/auth/login', { email, password });

export const register = (userName: string, email: string, password: string, confirmPassword: string) =>
  axiosInstance.post<AuthResponse>('/auth/register', { userName, email, password, confirmPassword });

export const logout = () =>
  axiosInstance.post<{ success: boolean; message: string }>('/auth/logout');

export const getCurrentUser = () =>
  axiosInstance.get<{ success: boolean; user?: User }>('/auth/me');