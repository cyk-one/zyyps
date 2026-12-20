<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import { profileApi } from '../api/modules';
import type { HealthProfile } from '../types';

const form = reactive<HealthProfile>({
  gender: '',
  birthDate: '',
  heightCm: undefined,
  initialWeightKg: undefined,
  medicalNote: ''
});
const loading = ref(true);
const saving = ref(false);
const message = ref('');
const error = ref('');

async function loadProfile() {
  loading.value = true;
  error.value = '';
  try {
    const profile = await profileApi.get();
    Object.assign(form, {
      gender: profile.gender || '',
      birthDate: profile.birthDate || '',
      heightCm: profile.heightCm,
      initialWeightKg: profile.initialWeightKg,
      medicalNote: profile.medicalNote || ''
    });
  } catch (err) {
    error.value = err instanceof Error ? err.message : '健康档案加载失败';
  } finally {
    loading.value = false;
  }
}

async function saveProfile() {
  message.value = '';
  error.value = '';
  saving.value = true;
  try {
    const saved = await profileApi.save({
      ...form,
      gender: form.gender || undefined,
      birthDate: form.birthDate || undefined,
      medicalNote: form.medicalNote || undefined
    });
    Object.assign(form, saved);
    message.value = '健康档案已保存';
  } catch (err) {
    error.value = err instanceof Error ? err.message : '健康档案保存失败';
  } finally {
    saving.value = false;
  }
}

onMounted(loadProfile);
</script>

<template>
  <AppLayout>
    <template #title>健康档案</template>
    <section class="profile-layout">
      <form class="panel form-grid" @submit.prevent="saveProfile">
        <div class="panel-title full-span">
          <div>
            <h2>基础健康信息</h2>
            <span>用于身体指标的记录与 BMI 自动计算</span>
          </div>
        </div>
        <p v-if="loading" class="loading-message full-span">正在读取健康档案...</p>
        <template v-else>
          <label>
            性别
            <select v-model="form.gender">
              <option value="">未填写</option>
              <option value="男">男</option>
              <option value="女">女</option>
              <option value="其他">其他</option>
            </select>
          </label>
          <label>
            出生日期
            <input v-model="form.birthDate" type="date" />
          </label>
          <label>
            身高 cm
            <input v-model.number="form.heightCm" type="number" min="50" max="250" step="0.1" />
          </label>
          <label>
            初始体重 kg
            <input v-model.number="form.initialWeightKg" type="number" min="10" max="400" step="0.1" />
          </label>
          <label class="full-span">
            健康备注
            <textarea v-model.trim="form.medicalNote" rows="5" maxlength="500" placeholder="可记录既往运动禁忌、体检提示等非诊疗信息" />
            <small class="field-hint">请勿将本系统作为医疗诊断或紧急求助渠道。</small>
          </label>
          <p v-if="message" class="success-message">{{ message }}</p>
          <p v-if="error" class="error-message">{{ error }}</p>
          <button class="primary-button" type="submit" :disabled="saving">
            {{ saving ? '保存中...' : '保存健康档案' }}
          </button>
        </template>
      </form>

      <aside class="profile-guide">
        <h2>档案使用说明</h2>
        <p>填写身高后，身体指标页面会在录入体重时自动计算 BMI。</p>
        <p>健康备注仅作为个人健康管理记录，不替代专业诊疗意见。</p>
      </aside>
    </section>
  </AppLayout>
</template>
