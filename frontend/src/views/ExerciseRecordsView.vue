<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import { exerciseApi } from '../api/modules';
import type { DataSource, ExerciseRecord } from '../types';

const records = ref<ExerciseRecord[]>([]);
const message = ref('');
const error = ref('');
const loading = ref(false);
const saving = ref(false);
const editingId = ref<number | null>(null);
const form = reactive<ExerciseRecord>({
  recordDate: new Date().toISOString().slice(0, 10),
  exerciseType: '快走',
  steps: 6000,
  durationMinutes: 30,
  calories: 180,
  source: 'USER',
  remark: ''
});

function sourceLabel(source?: DataSource) {
  return source === 'CHECKUP' ? '体检导入' : source === 'DEVICE' ? '设备采集' : '用户录入';
}

async function loadRecords() {
  loading.value = true;
  try {
    records.value = await exerciseApi.list();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '运动记录加载失败';
  } finally {
    loading.value = false;
  }
}

async function submit() {
  message.value = '';
  error.value = '';
  saving.value = true;
  try {
    if (editingId.value) {
      await exerciseApi.update(editingId.value, { ...form });
      message.value = '运动记录已更新';
    } else {
      await exerciseApi.create({ ...form });
      message.value = '运动打卡已保存';
    }
    await loadRecords();
    resetForm();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '保存失败';
  } finally {
    saving.value = false;
  }
}

async function removeRecord(id?: number) {
  if (!id) {
    return;
  }
  if (!window.confirm('确定删除这条运动记录吗？此操作无法撤销。')) {
    return;
  }
  message.value = '';
  error.value = '';
  try {
    await exerciseApi.remove(id);
    if (editingId.value === id) resetForm();
    message.value = '运动记录已删除';
    await loadRecords();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '删除失败';
  }
}

function editRecord(record: ExerciseRecord) {
  editingId.value = record.id ?? null;
  form.recordDate = record.recordDate;
  form.exerciseType = record.exerciseType;
  form.steps = record.steps ?? 0;
  form.durationMinutes = record.durationMinutes ?? 0;
  form.calories = record.calories ?? 0;
  form.source = record.source ?? 'USER';
  form.remark = record.remark ?? '';
  message.value = '已载入该记录，可修改后保存';
  error.value = '';
}

function resetForm() {
  editingId.value = null;
  form.recordDate = new Date().toISOString().slice(0, 10);
  form.exerciseType = '快走';
  form.steps = 6000;
  form.durationMinutes = 30;
  form.calories = 180;
  form.source = 'USER';
  form.remark = '';
}

onMounted(loadRecords);
</script>

<template>
  <AppLayout>
    <template #title>每日运动打卡</template>
    <section class="panel-grid two-columns align-start">
      <form class="panel form-grid" @submit.prevent="submit">
        <div class="panel-title"><h2>{{ editingId ? '编辑运动记录' : '新增运动记录' }}</h2></div>
        <label>日期<input v-model="form.recordDate" type="date" required /></label>
        <label>运动类型<input v-model.trim="form.exerciseType" required /></label>
        <label>步数<input v-model.number="form.steps" type="number" min="0" /></label>
        <label>运动时长<input v-model.number="form.durationMinutes" type="number" min="0" /></label>
        <label>消耗热量<input v-model.number="form.calories" type="number" min="0" step="0.1" /></label>
        <label class="full-span">备注<input v-model.trim="form.remark" /></label>
        <p v-if="message" class="success-message">{{ message }}</p>
        <p v-if="error" class="error-message">{{ error }}</p>
        <button class="primary-button" type="submit" :disabled="saving">{{ saving ? '保存中...' : editingId ? '保存修改' : '保存打卡' }}</button>
        <button v-if="editingId" class="ghost-button" type="button" @click="resetForm">取消编辑</button>
      </form>

      <article class="panel">
        <div class="panel-title">
          <h2>运动记录</h2>
          <span>{{ loading ? '加载中…' : `${records.length} 条` }}</span>
        </div>
        <table class="data-table">
          <thead>
            <tr><th>日期</th><th>类型</th><th>步数</th><th>时长</th><th>来源</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="record in records" :key="record.id">
              <td>{{ record.recordDate }}</td>
              <td>{{ record.exerciseType }}</td>
              <td>{{ record.steps }}</td>
              <td>{{ record.durationMinutes }}分钟</td>
              <td>{{ sourceLabel(record.source) }}</td>
              <td class="action-cell">
                <button class="text-button" type="button" @click="editRecord(record)">编辑</button>
                <button class="text-button danger" type="button" @click="removeRecord(record.id)">删除</button>
              </td>
            </tr>
            <tr v-if="!loading && records.length === 0"><td colspan="6">暂无记录</td></tr>
          </tbody>
        </table>
      </article>
    </section>
  </AppLayout>
</template>

