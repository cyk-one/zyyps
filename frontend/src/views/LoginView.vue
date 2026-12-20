<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { systemApi } from '../api/modules';
import { useAuthStore } from '../stores/auth';

const auth = useAuthStore();
const router = useRouter();
const isRegister = ref(false);
const username = ref('admin');
const password = ref('admin123456');
const realName = ref('');
const phone = ref('');
const loading = ref(false);
const error = ref('');
const serviceStatus = ref<'checking' | 'ready' | 'unavailable'>('checking');
const serviceMessage = ref('');

async function checkBackend() {
  serviceStatus.value = 'checking';
  serviceMessage.value = '';
  try {
    await systemApi.status();
    serviceStatus.value = 'ready';
  } catch (err) {
    serviceStatus.value = 'unavailable';
    serviceMessage.value = err instanceof Error
      ? err.message
      : '请确认 Spring Boot 后端已启动，且 MySQL 连接信息正确。';
  }
}

async function submit() {
  loading.value = true;
  error.value = '';
  try {
    if (isRegister.value) {
      await auth.register(username.value, password.value, realName.value, phone.value);
    } else {
      await auth.login(username.value, password.value);
    }
    router.push('/');
  } catch (err) {
    error.value = err instanceof Error ? err.message : '操作失败';
  } finally {
    loading.value = false;
  }
}

onMounted(checkBackend);
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="login-heading">
        <span class="brand-mark large">H</span>
        <div>
          <h1>体检中心运动健康检测系统</h1>
          <p>健康档案、运动打卡、指标趋势与异常提醒</p>
        </div>
      </div>

      <p v-if="serviceStatus === 'checking'" class="service-status checking">正在检测后端服务…</p>
      <p v-else-if="serviceStatus === 'ready'" class="service-status ready">后端服务已连接</p>
      <div v-else class="service-status unavailable">
        <span>后端服务未连接，暂时无法登录。</span>
        <button class="text-button compact" type="button" @click="checkBackend">重新检测</button>
        <small>{{ serviceMessage }}</small>
      </div>

      <form class="form-grid" @submit.prevent="submit">
        <label>
          用户名
          <input v-model.trim="username" required autocomplete="username" />
        </label>
        <label>
          密码
          <input v-model="password" required type="password" autocomplete="current-password" minlength="6" />
        </label>
        <label v-if="isRegister">
          姓名
          <input v-model.trim="realName" />
        </label>
        <label v-if="isRegister">
          手机号
          <input v-model.trim="phone" />
        </label>
        <p v-if="error" class="error-message">{{ error }}</p>
        <button class="primary-button" :disabled="loading || serviceStatus !== 'ready'" type="submit">
          {{ loading ? '处理中...' : isRegister ? '注册并进入' : '登录系统' }}
        </button>
        <button class="text-button" type="button" @click="isRegister = !isRegister">
          {{ isRegister ? '已有账号，去登录' : '没有账号，注册用户' }}
        </button>
      </form>
    </section>
  </main>
</template>

