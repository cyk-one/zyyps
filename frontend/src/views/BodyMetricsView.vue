<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import { alertApi, metricApi, profileApi } from '../api/modules';
import type { AlertRecord, BodyMetric, DataSource, HealthProfile, MetricImportResult } from '../types';

const metrics = ref<BodyMetric[]>([]);
const alerts = ref<AlertRecord[]>([]);
const profile = ref<HealthProfile | null>(null);
const message = ref('');
const error = ref('');
const saving = ref(false);
const savingProfile = ref(false);
const importing = ref(false);
const importFile = ref<File | null>(null);
const importResult = ref<MetricImportResult | null>(null);
const profileForm = reactive<HealthProfile>({ heightCm: undefined });
const form = reactive<BodyMetric>({
  measureTime: toLocalDateTime(),
  weightKg: 70,
  bmi: undefined,
  heartRate: 76,
  systolicPressure: 120,
  diastolicPressure: 80,
  bodyFatRate: 20,
  remark: ''
});
const heightMeters = computed(() => {
  const heightCm = Number(profile.value?.heightCm || 0);
  return heightCm >= 50 && heightCm <= 250 ? heightCm / 100 : 0;
});
const calculatedBmi = computed(() => {
  const weight = Number(form.weightKg);
  if (!heightMeters.value || !weight || weight <= 0) return null;
  return Math.round((weight / heightMeters.value ** 2) * 10) / 10;
});
const latestMetric = computed(() => metrics.value[0] ?? null);
const latestStatuses = computed(() => latestMetric.value ? getStatuses(latestMetric.value) : []);
const assessmentText = computed(() => {
  if (!latestMetric.value) return '录入一组指标后，这里会显示参考范围评估。';
  const referenceStatuses = latestStatuses.value.filter((item) => item.state !== '仅记录');
  if (referenceStatuses.length === 0) return '当前记录缺少可评估的指标，请补充 BMI、心率或血压数据。';
  const abnormal = referenceStatuses.filter((item) => item.state !== '正常').length;
  return abnormal === 0 ? '已录入指标均处于参考范围内。' : `${abnormal} 项指标超出参考范围，建议复测并结合专业意见关注。`;
});

async function loadData() {
  const [metricData, alertData, profileData] = await Promise.all([metricApi.list(), alertApi.list(), profileApi.get()]);
  metrics.value = metricData;
  alerts.value = alertData;
  profile.value = profileData;
  profileForm.heightCm = profileData.heightCm;
}

async function submit() {
  message.value = '';
  error.value = '';
  saving.value = true;
  try {
    await metricApi.create(cleanPayload({ ...form, bmi: calculatedBmi.value ?? form.bmi }));
    message.value = '指标已保存，评估结果已更新';
    await loadData();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '保存失败';
  } finally {
    saving.value = false;
  }
}

async function saveProfile() {
  error.value = '';
  message.value = '';
  savingProfile.value = true;
  try {
    profile.value = await profileApi.save({ ...(profile.value ?? {}), ...profileForm });
    message.value = '身高档案已保存，BMI 将按该身高自动计算';
  } catch (err) {
    error.value = err instanceof Error ? err.message : '档案保存失败';
  } finally {
    savingProfile.value = false;
  }
}

function selectImportFile(event: Event) {
  const input = event.target as HTMLInputElement;
  importFile.value = input.files?.[0] ?? null;
  importResult.value = null;
}

async function importCsv() {
  if (!importFile.value) {
    error.value = '请先选择 CSV 体检数据文件';
    return;
  }
  message.value = '';
  error.value = '';
  importResult.value = null;
  importing.value = true;
  try {
    importResult.value = await metricApi.importCsv(importFile.value);
    message.value = `已导入 ${importResult.value.successCount} 条体检数据`;
    await loadData();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '体检数据导入失败';
  } finally {
    importing.value = false;
  }
}

function toLocalDateTime() {
  const now = new Date();
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
  return now.toISOString().slice(0, 16);
}

function sourceLabel(source?: DataSource) {
  return source === 'CHECKUP' ? '体检导入' : source === 'DEVICE' ? '设备采集' : '用户录入';
}

function getStatuses(metric: BodyMetric) {
  const statuses: Array<{ label: string; value: string; state: string }> = [];
  if (metric.bmi != null) statuses.push({ label: 'BMI', value: String(metric.bmi), state: metric.bmi < 18.5 ? '偏低' : metric.bmi > 24 ? '偏高' : '正常' });
  if (metric.heartRate != null) statuses.push({ label: '心率', value: `${metric.heartRate} 次/分`, state: metric.heartRate < 60 || metric.heartRate > 100 ? '关注' : '正常' });
  if (metric.systolicPressure != null) statuses.push({ label: '收缩压', value: `${metric.systolicPressure} mmHg`, state: metric.systolicPressure < 90 || metric.systolicPressure > 140 ? '关注' : '正常' });
  if (metric.diastolicPressure != null) statuses.push({ label: '舒张压', value: `${metric.diastolicPressure} mmHg`, state: metric.diastolicPressure < 60 || metric.diastolicPressure > 90 ? '关注' : '正常' });
  if (metric.bodyFatRate != null) statuses.push({ label: '体脂率', value: `${metric.bodyFatRate}%`, state: '仅记录' });
  return statuses;
}

function cleanPayload(metric: BodyMetric): BodyMetric {
  const payload = { ...metric };
  for (const key of ['weightKg', 'bmi', 'heartRate', 'systolicPressure', 'diastolicPressure', 'bodyFatRate'] as const) {
    const value = payload[key] as unknown;
    if (value === '' || value === null || Number.isNaN(value)) {
      delete payload[key];
    }
  }
  return payload;
}

onMounted(() => loadData().catch((err) => { error.value = err instanceof Error ? err.message : '数据加载失败'; }));
</script>

<template>
  <AppLayout>
    <template #title>身体指标管理</template>
    <section class="panel-grid two-columns align-start">
      <form class="panel form-grid" @submit.prevent="submit">
        <div class="panel-title"><h2>新增身体指标</h2></div>
        <label>测量时间<input v-model="form.measureTime" type="datetime-local" required /></label>
        <label>体重kg<input v-model.number="form.weightKg" type="number" min="0.1" max="400" step="0.1" /></label>
        <label>BMI<input :value="calculatedBmi ?? '填写身高档案后自动计算'" readonly /><small class="field-hint">{{ heightMeters ? `按档案身高 ${profile?.heightCm} cm 计算` : '请先在健康档案中填写有效身高（50至250 cm）' }}</small></label>
        <label>心率<input v-model.number="form.heartRate" type="number" min="20" max="250" /></label>
        <label>收缩压<input v-model.number="form.systolicPressure" type="number" min="50" max="300" /></label>
        <label>舒张压<input v-model.number="form.diastolicPressure" type="number" min="30" max="200" /></label>
        <label>体脂率%<input v-model.number="form.bodyFatRate" type="number" min="0" max="70" step="0.1" /></label>
        <label class="full-span">备注<input v-model.trim="form.remark" /></label>
        <p v-if="message" class="success-message">{{ message }}</p>
        <p v-if="error" class="error-message">{{ error }}</p>
        <button class="primary-button" type="submit" :disabled="saving">{{ saving ? '保存中...' : '保存并评估' }}</button>
      </form>

      <form class="panel form-grid import-panel" @submit.prevent="importCsv">
        <div class="panel-title full-span"><h2>导入体检数据</h2><span>CSV</span></div>
        <label class="full-span">选择文件<input accept=".csv,text/csv" type="file" @change="selectImportFile" /></label>
        <p class="import-hint full-span">首行需为字段标题。支持：测量时间、体重、心率、收缩压、舒张压、体脂率、备注；每次最多导入 200 条，仅写入当前登录账户。</p>
        <button class="ghost-button full-span" type="submit" :disabled="importing || !importFile">{{ importing ? '导入中...' : '上传并分析记录' }}</button>
        <div v-if="importResult" class="import-result full-span">
          <strong>导入结果：{{ importResult.successCount }} 条成功，{{ importResult.failedCount }} 条失败</strong>
          <ul v-if="importResult.issues.length">
            <li v-for="issue in importResult.issues" :key="issue.rowNumber">第 {{ issue.rowNumber }} 行：{{ issue.reason }}</li>
          </ul>
        </div>
      </form>

      <article class="panel assessment-panel">
        <div class="panel-title"><h2>最近一次评估</h2><span>{{ latestMetric ? `${latestMetric.measureTime} · ${sourceLabel(latestMetric.source)}` : '暂无记录' }}</span></div>
        <p class="assessment-summary">{{ assessmentText }}</p>
        <div v-if="latestStatuses.length" class="assessment-grid">
          <div v-for="item in latestStatuses" :key="item.label" class="assessment-item">
            <span>{{ item.label }}</span><strong>{{ item.value }}</strong>
            <small :class="item.state === '正常' ? 'status-normal' : item.state === '仅记录' ? 'status-neutral' : 'status-attention'">{{ item.state }}</small>
          </div>
        </div>
        <p class="medical-note">参考范围仅用于健康记录提示，不能替代医生诊断；测量异常时请在安静状态下复测。</p>
      </article>

      <form class="panel form-grid profile-panel" @submit.prevent="saveProfile">
        <div class="panel-title full-span"><h2>身高档案</h2><span>{{ profile?.heightCm ? '已设置' : '未设置' }}</span></div>
        <label class="full-span">身高 cm<input v-model.number="profileForm.heightCm" type="number" min="50" max="250" step="0.1" required /></label>
        <button class="ghost-button full-span" type="submit" :disabled="savingProfile">{{ savingProfile ? '保存中...' : '保存身高档案' }}</button>
      </form>

      <article class="panel">
        <div class="panel-title">
          <h2>异常提醒</h2>
          <span>{{ alerts.length }} 条</span>
        </div>
        <ul class="alert-list">
          <li v-for="alert in alerts.slice(0, 8)" :key="alert.id">
            <strong>{{ alert.metricName }} {{ alert.metricValue }}</strong>
            <span>{{ alert.message }}</span>
            <small>{{ alert.createdAt }}</small>
          </li>
          <li v-if="alerts.length === 0" class="empty-row">暂无异常提醒</li>
        </ul>
      </article>
    </section>

    <article class="panel top-gap">
      <div class="panel-title">
        <h2>指标历史</h2>
        <span>{{ metrics.length }} 条</span>
      </div>
      <table class="data-table">
        <thead>
          <tr><th>测量时间</th><th>来源</th><th>体重</th><th>BMI</th><th>心率</th><th>血压</th><th>体脂率</th></tr>
        </thead>
        <tbody>
          <tr v-for="metric in metrics" :key="metric.id">
            <td>{{ metric.measureTime }}</td>
            <td>{{ sourceLabel(metric.source) }}</td>
            <td>{{ metric.weightKg ?? '-' }}</td>
            <td>{{ metric.bmi ?? '-' }}</td>
            <td>{{ metric.heartRate ?? '-' }}</td>
            <td>{{ metric.systolicPressure ?? '-' }}/{{ metric.diastolicPressure ?? '-' }}</td>
            <td>{{ metric.bodyFatRate ?? '-' }}</td>
          </tr>
          <tr v-if="metrics.length === 0"><td colspan="7">暂无指标记录</td></tr>
        </tbody>
      </table>
    </article>
  </AppLayout>
</template>
