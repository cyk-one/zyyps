<script setup lang="ts">
import { init, use } from 'echarts/core';
import { BarChart, LineChart } from 'echarts/charts';
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import { nextTick, onMounted, ref } from 'vue';
import AppLayout from '../components/AppLayout.vue';
import StatCard from '../components/StatCard.vue';
import { dashboardApi, exerciseApi, metricApi } from '../api/modules';
import type { BodyMetric, DashboardSummary, ExerciseRecord } from '../types';

const summary = ref<DashboardSummary | null>(null);
const metrics = ref<BodyMetric[]>([]);
const records = ref<ExerciseRecord[]>([]);
const chartRef = ref<HTMLDivElement | null>(null);
const error = ref('');

// 仪表盘只注册实际使用的图表与组件，避免把完整 ECharts 包加载到登录页首屏。
use([BarChart, LineChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer]);

async function loadData() {
  try {
    const [summaryData, metricData, recordData] = await Promise.all([
      dashboardApi.summary(),
      metricApi.list(),
      exerciseApi.list()
    ]);
    summary.value = summaryData;
    metrics.value = metricData;
    records.value = recordData;
    await nextTick();
    renderChart();
  } catch (err) {
    error.value = err instanceof Error ? err.message : '数据加载失败';
  }
}

function renderChart() {
  if (!chartRef.value) {
    return;
  }
  const recentMetrics = [...metrics.value].reverse().slice(-10);
  const chart = init(chartRef.value);
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['BMI', '心率'] },
    grid: { left: 40, right: 24, top: 42, bottom: 34 },
    xAxis: { type: 'category', data: recentMetrics.map((item) => item.measureTime?.slice(0, 10) || '') },
    yAxis: { type: 'value' },
    series: [
      { name: 'BMI', type: 'line', smooth: true, data: recentMetrics.map((item) => item.bmi ?? null) },
      { name: '心率', type: 'bar', data: recentMetrics.map((item) => item.heartRate ?? null) }
    ]
  });
}

onMounted(loadData);
</script>

<template>
  <AppLayout>
    <template #title>健康数据仪表盘</template>
    <p v-if="error" class="error-message">{{ error }}</p>
    <section class="stats-grid">
      <StatCard label="运动记录" :value="summary?.exerciseRecordCount ?? 0" hint="累计打卡次数" />
      <StatCard label="身体指标" :value="summary?.bodyMetricCount ?? 0" hint="累计录入次数" />
      <StatCard label="未读提醒" :value="summary?.unreadAlertCount ?? 0" hint="异常指标提示" />
      <StatCard label="计划完成" :value="summary?.completedPlanCount ?? 0" hint="执行反馈次数" />
    </section>

    <section class="panel-grid two-columns">
      <article class="panel">
        <div class="panel-title">
          <h2>指标趋势</h2>
          <span>最近10条</span>
        </div>
        <div ref="chartRef" class="trend-chart"></div>
      </article>
      <article class="panel">
        <div class="panel-title">
          <h2>最近运动</h2>
          <span>{{ records.length }} 条</span>
        </div>
        <ul class="simple-list">
          <li v-for="record in records.slice(0, 6)" :key="record.id">
            <strong>{{ record.recordDate }}</strong>
            <span>{{ record.exerciseType }} · {{ record.durationMinutes }}分钟 · {{ record.steps }}步</span>
          </li>
          <li v-if="records.length === 0" class="empty-row">暂无运动记录</li>
        </ul>
      </article>
    </section>
  </AppLayout>
</template>

