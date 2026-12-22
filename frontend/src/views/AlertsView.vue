<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import { alertApi } from '../api/modules';
import type { AlertRecord } from '../types';

const alerts = ref<AlertRecord[]>([]);
const loading = ref(false);
const error = ref('');
const message = ref('');

const unreadCount = computed(() => alerts.value.filter((item) => !item.readStatus).length);

async function loadData() {
  loading.value = true;
  error.value = '';
  try {
    alerts.value = await alertApi.list();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '提醒加载失败';
  } finally {
    loading.value = false;
  }
}

async function markRead(id: number) {
  error.value = '';
  message.value = '';
  try {
    await alertApi.markRead(id);
    message.value = '已标记为已读';
    await loadData();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '操作失败';
  }
}

async function markAllRead() {
  error.value = '';
  message.value = '';
  try {
    const count = await alertApi.markAllRead();
    message.value = count > 0 ? `已将 ${count} 条提醒标记为已读` : '没有未读提醒';
    await loadData();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '操作失败';
  }
}

function levelClass(level: AlertRecord['level']) {
  return level === 'DANGER' ? 'status-attention' : level === 'INFO' ? 'status-normal' : '';
}

function levelLabel(level: AlertRecord['level']) {
  return level === 'DANGER' ? '重度提醒' : level === 'INFO' ? '一般提示' : '轻度提醒';
}

onMounted(loadData);
</script>

<template>
  <AppLayout>
    <template #title>异常提醒</template>

    <article class="panel">
      <div class="panel-title">
        <h2>提醒列表</h2>
        <span>{{ unreadCount }} 条未读 / 共 {{ alerts.length }} 条</span>
      </div>

      <div class="panel-title-actions">
        <button class="ghost-button" type="button" :disabled="loading || unreadCount === 0" @click="markAllRead">
          全部标为已读
        </button>
      </div>

      <p v-if="message" class="success-message">{{ message }}</p>
      <p v-if="error" class="error-message">{{ error }}</p>

      <ul class="alert-list">
        <li v-for="alert in alerts" :key="alert.id" :class="{ 'alert-read': alert.readStatus }">
          <strong>
            {{ alert.metricName }} {{ alert.metricValue }}
            <small :class="levelClass(alert.level)">{{ levelLabel(alert.level) }}</small>
            <small>{{ alert.readStatus ? '已读' : '未读' }}</small>
          </strong>
          <span>{{ alert.message }}</span>
          <small>{{ alert.createdAt }}</small>
          <button v-if="!alert.readStatus" class="text-button compact" type="button" @click="markRead(alert.id)">
            标为已读
          </button>
        </li>
        <li v-if="alerts.length === 0" class="empty-row">暂无异常提醒</li>
      </ul>
    </article>
  </AppLayout>
</template>

<style scoped>
.alert-read {
  opacity: 0.6;
}

.panel-title-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}
</style>
