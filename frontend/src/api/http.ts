import axios from 'axios';
import { useAuthStore } from '../stores/auth';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export class ApiError extends Error {
  constructor(message: string, public readonly status?: number, public readonly code?: string) {
    super(message);
    this.name = 'ApiError';
  }
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
});

http.interceptors.request.use((config) => {
  const auth = useAuthStore();
  if (auth.user?.token) {
    config.headers.Authorization = `Bearer ${auth.user.token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiResponse<unknown>;
    if (payload && typeof payload.success === 'boolean') {
      if (!payload.success) {
        throw new ApiError(payload.message || '请求失败', response.status);
      }
      return payload.data as never;
    }
    return response.data;
  },
  (error) => {
    const status = error.response?.status as number | undefined;
    const message = error.code === 'ERR_NETWORK' || error.code === 'ECONNABORTED'
      ? '无法连接后端服务。请确认 Spring Boot 后端已在 8081 端口启动。'
      : error.response?.data?.message || error.message || '网络异常';
    if (status === 401 && !error.config?.url?.startsWith('/auth/')) {
      const auth = useAuthStore();
      auth.logout();
      if (window.location.pathname !== '/login') {
        window.location.assign('/login');
      }
    }
    return Promise.reject(new ApiError(message, status, error.code));
  }
);

