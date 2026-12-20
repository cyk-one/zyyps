<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import { planApi } from '../api/modules';
import { useAuthStore } from '../stores/auth';
import type { ExercisePlan } from '../types';

const auth = useAuthStore();
const plans = ref<ExercisePlan[]>([]);
const message = ref('');
const error = ref('');
const planForm = reactive<ExercisePlan>({
  title: '每周有氧运动计划',
  description: '每周完成3次中等强度有氧运动，每次不少于30分钟。',
  targetType: '分钟',
  targetValue: 90,
  startDate: new Date().toISOString().slice(0, 10),
  endDate: ''
});
const feedback = reactive<Record<number, string>>({});

async function loadPlans() {
  plans.value = await planApi.list();
}

async function createPlan() {
  message.value = '';
  error.value = '';
  try {
    const payload = { ...planForm, status: 'ACTIVE' as const };
    if (!payload.endDate) {
      delete payload.endDate;
    }
    await planApi.create(payload);
    message.value = '运动计划已创建';
    await loadPlans();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '创建失败';
  }
}

async function submitExecution(plan: ExercisePlan) {
  if (!plan.id) {
    return;
  }
  message.value = '';
  error.value = '';
  try {
    await planApi.submitExecution(plan.id, {
      completed: true,
      feedback: feedback[plan.id] || '已按计划完成'
    });
    message.value = '执行反馈已提交';
  } catch (err) {
    error.value = err instanceof Error ? err.message : '提交失败';
  }
}

onMounted(loadPlans);
</script>

<template>
  <AppLayout>
    <template #title>运动计划管理</template>
    <p v-if="message" class="success-message">{{ message }}</p>
    <p v-if="error" class="error-message">{{ error }}</p>

    <section class="panel-grid two-columns align-start">
      <form v-if="auth.user?.role === 'ADMIN'" class="panel form-grid" @submit.prevent="createPlan">
        <div class="panel-title"><h2>新增运动计划</h2></div>
        <label class="full-span">计划名称<input v-model.trim="planForm.title" required /></label>
        <label>目标类型<input v-model.trim="planForm.targetType" /></label>
        <label>目标值<input v-model.number="planForm.targetValue" type="number" min="0" step="0.1" /></label>
        <label>开始日期<input v-model="planForm.startDate" type="date" /></label>
        <label>结束日期<input v-model="planForm.endDate" type="date" /></label>
        <label class="full-span">计划说明<textarea v-model.trim="planForm.description" rows="4"></textarea></label>
        <button class="primary-button" type="submit">创建计划</button>
      </form>

      <article class="panel" :class="{ 'full-span': auth.user?.role !== 'ADMIN' }">
        <div class="panel-title">
          <h2>当前计划</h2>
          <span>{{ plans.length }} 项</span>
        </div>
        <div class="plan-list">
          <article v-for="plan in plans" :key="plan.id" class="plan-item">
            <div>
              <h3>{{ plan.title }}</h3>
              <p>{{ plan.description }}</p>
              <small>{{ plan.startDate || '-' }} 至 {{ plan.endDate || '-' }} · {{ plan.targetType }} {{ plan.targetValue }}</small>
            </div>
            <div class="feedback-row">
              <input v-model.trim="feedback[plan.id || 0]" placeholder="填写执行反馈" />
              <button class="primary-button compact" type="button" @click="submitExecution(plan)">完成</button>
            </div>
          </article>
          <p v-if="plans.length === 0" class="empty-row">暂无运动计划</p>
        </div>
      </article>
    </section>
  </AppLayout>
</template>
