<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in cards" :key="card.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>核心指标</span></template>
          <div ref="indicatorChart" style="height: 320px" />
          <el-empty v-if="noIndicatorData" description="暂无数据" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>学习趋势</span></template>
          <div ref="trendChart" style="height: 320px" />
          <el-empty v-if="noTrendData" description="暂无数据" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="AiDashboard">
import * as echarts from 'echarts'
import { getDashboard, getBehavior } from '@/api/ai/admin'

const stats = ref({ userCount: 0, resourceCount: 0, taskCount: 0, todayCalls: 0 })
const noIndicatorData = ref(false)
const noTrendData = ref(false)
const indicatorChart = ref(null)
const trendChart = ref(null)
let indicatorInstance = null
let trendInstance = null

const cards = computed(() => [
  { key: 'userCount', label: '用户总数', value: stats.value.userCount },
  { key: 'resourceCount', label: '生成资源总数', value: stats.value.resourceCount },
  { key: 'taskCount', label: '生成任务总数', value: stats.value.taskCount },
  { key: 'todayCalls', label: '今日模型调用次数', value: stats.value.todayCalls }
])

function renderIndicatorChart() {
  const data = [stats.value.userCount, stats.value.resourceCount, stats.value.taskCount, stats.value.todayCalls]
  noIndicatorData.value = data.every(v => !v)
  if (indicatorInstance) indicatorInstance.dispose()
  indicatorInstance = echarts.init(indicatorChart.value, 'macarons')
  indicatorInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['用户总数', '生成资源', '生成任务', '今日调用'] },
    yAxis: { type: 'value' },
    series: [{ name: '数量', type: 'bar', data: data }]
  })
}

function renderTrendChart(trend) {
  const list = Array.isArray(trend) ? trend : []
  noTrendData.value = list.length === 0
  if (trendInstance) trendInstance.dispose()
  trendInstance = echarts.init(trendChart.value, 'macarons')
  trendInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: list.map(t => t.date || t.day || '') },
    yAxis: { type: 'value' },
    series: [{ name: '学习时长(分钟)', type: 'line', data: list.map(t => t.minutes ?? t.value ?? t.count ?? 0) }]
  })
}

function getData() {
  getDashboard().then(response => {
    stats.value = response.data || {}
    renderIndicatorChart()
  })
  getBehavior().then(response => {
    const data = response.data || {}
    renderTrendChart(data.trend)
  })
}

function handleResize() {
  if (indicatorInstance) indicatorInstance.resize()
  if (trendInstance) trendInstance.resize()
}

onMounted(() => {
  getData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (indicatorInstance) indicatorInstance.dispose()
  if (trendInstance) trendInstance.dispose()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-top: 8px;
}
</style>
