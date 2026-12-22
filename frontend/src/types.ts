export type UserRole = 'USER' | 'ADMIN';
export type DataSource = 'USER' | 'DEVICE' | 'CHECKUP';

export interface AuthUser {
  token: string;
  userId: number;
  username: string;
  realName?: string;
  role: UserRole;
}

export interface HealthProfile {
  id?: number;
  userId?: number;
  gender?: string;
  birthDate?: string;
  heightCm?: number;
  initialWeightKg?: number;
  medicalNote?: string;
}

export interface ExerciseRecord {
  id?: number;
  recordDate: string;
  exerciseType: string;
  steps: number;
  durationMinutes: number;
  calories: number;
  source?: DataSource;
  remark?: string;
}

export interface BodyMetric {
  id?: number;
  measureTime?: string;
  weightKg?: number;
  bmi?: number;
  heartRate?: number;
  systolicPressure?: number;
  diastolicPressure?: number;
  bodyFatRate?: number;
  source?: DataSource;
  remark?: string;
}

export interface AlertRecord {
  id: number;
  metricCode: string;
  metricName: string;
  metricValue: number;
  level: 'INFO' | 'WARNING' | 'DANGER';
  message: string;
  readStatus: boolean;
  createdAt: string;
}

export interface ExercisePlan {
  id?: number;
  title: string;
  description?: string;
  targetType?: string;
  targetValue?: number;
  startDate?: string;
  endDate?: string;
  status?: 'DRAFT' | 'ACTIVE' | 'FINISHED' | 'DISABLED';
}

export interface DashboardSummary {
  exerciseRecordCount: number;
  bodyMetricCount: number;
  unreadAlertCount: number;
  completedPlanCount: number;
  latestMetric?: BodyMetric | null;
}

export interface MetricImportResult {
  totalRows: number;
  successCount: number;
  failedCount: number;
  issues: Array<{ rowNumber: number; reason: string }>;
}

