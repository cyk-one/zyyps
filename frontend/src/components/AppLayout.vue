<script setup lang="ts">
import { RouterLink, useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const auth = useAuthStore();
const router = useRouter();

function logout() {
  auth.logout();
  router.push('/login');
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">H</span>
        <div>
          <strong>运动健康检测</strong>
          <small>体检中心管理端</small>
        </div>
      </div>
      <nav class="nav-links">
        <RouterLink to="/">仪表盘</RouterLink>
        <RouterLink to="/exercise-records">运动打卡</RouterLink>
        <RouterLink to="/body-metrics">身体指标</RouterLink>
        <RouterLink to="/alerts">异常提醒</RouterLink>
        <RouterLink to="/profile">健康档案</RouterLink>
        <RouterLink to="/plans">运动计划</RouterLink>
        <RouterLink v-if="auth.user?.role === 'ADMIN'" to="/admin">后台管理</RouterLink>
      </nav>
    </aside>

    <main class="main-panel">
      <header class="topbar">
        <div>
          <p class="eyebrow">{{ auth.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
          <h1><slot name="title">体检中心运动健康检测系统</slot></h1>
        </div>
        <div class="user-area">
          <span>{{ auth.user?.realName || auth.user?.username }}</span>
          <button class="ghost-button" type="button" @click="logout">退出</button>
        </div>
      </header>
      <section class="content-area">
        <slot />
      </section>
    </main>
  </div>
</template>

