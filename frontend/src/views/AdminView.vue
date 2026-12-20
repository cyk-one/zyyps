<script setup lang="ts">
import { onMounted, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import StatCard from '../components/StatCard.vue';
import { adminApi } from '../api/modules';

const stats = ref<Record<string, number>>({});
const users = ref<Array<{ id: number; username: string; realName?: string; role: string; enabled: boolean }>>([]);
const error = ref('');
const loading = ref(false);

async function loadAdminData() {
  loading.value = true;
  error.value = '';
  try {
    const [statData, userData] = await Promise.all([adminApi.statistics(), adminApi.users()]);
    stats.value = statData;
    users.value = userData;
  } catch (err) {
    error.value = err instanceof Error ? err.message : '后台数据加载失败';
  } finally {
    loading.value = false;
  }
}

onMounted(loadAdminData);
</script>

<template>
  <AppLayout>
    <template #title>后台管理</template>
    <p v-if="error" class="error-message">{{ error }}</p>
    <section class="stats-grid">
      <StatCard label="用户数" :value="stats.userCount ?? 0" />
      <StatCard label="运动记录" :value="stats.exerciseRecordCount ?? 0" />
      <StatCard label="身体指标" :value="stats.bodyMetricCount ?? 0" />
      <StatCard label="活动计划" :value="stats.activePlanCount ?? 0" />
      <StatCard label="异常提醒" :value="stats.alertCount ?? 0" />
    </section>

    <article class="panel top-gap">
      <div class="panel-title">
        <h2>用户列表</h2>
        <div class="panel-title-actions">
          <span>{{ loading ? '加载中…' : `${users.length} 人` }}</span>
          <button class="text-button compact" type="button" :disabled="loading" @click="loadAdminData">刷新</button>
        </div>
      </div>
      <table class="data-table">
        <thead>
          <tr><th>ID</th><th>用户名</th><th>姓名</th><th>角色</th><th>状态</th></tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.realName || '-' }}</td>
            <td>{{ user.role }}</td>
            <td>{{ user.enabled ? '启用' : '停用' }}</td>
          </tr>
          <tr v-if="users.length === 0"><td colspan="5">暂无用户数据</td></tr>
        </tbody>
      </table>
    </article>
  </AppLayout>
</template>

