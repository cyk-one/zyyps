import { http } from './http';
import type { AlertRecord, AuthUser, BodyMetric, DashboardSummary, ExercisePlan, ExerciseRecord, HealthProfile, MetricImportResult } from '../types';

export const authApi = {
  login: (payload: { username: string; password: string }) => http.post<unknown, AuthUser>('/auth/login', payload),
  register: (payload: { username: string; password: string; realName?: string; phone?: string }) =>
    http.post<unknown, AuthUser>('/auth/register', payload),
  logout: () => http.post<unknown, void>('/auth/logout')
};

export const systemApi = {
  status: () => http.get<unknown, { status: string; service: string }>('/system/status')
};

export const profileApi = {
  get: () => http.get<unknown, HealthProfile>('/profile'),
  save: (payload: HealthProfile) => http.put<unknown, HealthProfile>('/profile', payload)
};

export const dashboardApi = {
  summary: () => http.get<unknown, DashboardSummary>('/dashboard/summary')
};

export const exerciseApi = {
  list: () => http.get<unknown, ExerciseRecord[]>('/exercise-records'),
  create: (payload: ExerciseRecord) => http.post<unknown, ExerciseRecord>('/exercise-records', payload),
  update: (id: number, payload: ExerciseRecord) => http.put<unknown, ExerciseRecord>(`/exercise-records/${id}`, payload),
  remove: (id: number) => http.delete<unknown, void>(`/exercise-records/${id}`)
};

export const metricApi = {
  list: () => http.get<unknown, BodyMetric[]>('/body-metrics'),
  create: (payload: BodyMetric) => http.post<unknown, BodyMetric>('/body-metrics', payload),
  importCsv: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return http.post<unknown, MetricImportResult>('/body-metrics/import-csv', formData);
  }
};

export const alertApi = {
  list: () => http.get<unknown, AlertRecord[]>('/alerts'),
  markRead: (id: number) => http.post<unknown, AlertRecord>(`/alerts/${id}/read`),
  markAllRead: () => http.post<unknown, number>('/alerts/read-all')
};

export const planApi = {
  list: () => http.get<unknown, ExercisePlan[]>('/plans'),
  create: (payload: ExercisePlan) => http.post<unknown, ExercisePlan>('/plans', payload),
  submitExecution: (planId: number, payload: { executionDate?: string; completed: boolean; feedback?: string }) =>
    http.post<unknown, unknown>(`/plans/${planId}/executions`, payload)
};

export const adminApi = {
  users: () => http.get<unknown, Array<{ id: number; username: string; realName?: string; role: string; enabled: boolean }>>('/admin/users'),
  statistics: () => http.get<unknown, Record<string, number>>('/admin/statistics')
};

