<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">活跃用户数</div>
          <div class="stat-value">{{ behavior.activeUsers ?? '-' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">学习完成率</div>
          <div class="stat-value">{{ completionText }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">薄弱知识点数</div>
          <div class="stat-value">{{ weakPoints.length }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>薄弱知识点分布</span></template>
          <div ref="weakChart" style="height: 320px" />
          <el-empty v-if="weakPoints.length === 0" description="暂无数据" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>学习趋势</span></template>
          <div ref="trendChart" style="height: 320px" />
          <el-empty v-if="trendList.length === 0" description="暂无数据" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="AiBehaviorAnalysis">
import * as echarts from 'echarts'
import { getBehavior } from '@/api/ai/admin'

const behavior = ref({})
const weakPoints = ref([])
const trendList = ref([])
const weakChart = ref(null)
const trendChart = ref(null)
let weakInstance = null
let trendInstance = null

const completionText = computed(() => {
  const rate = behavior.value.completionRate
  if (rate === undefined || rate === null) return '-'
  return (rate <= 1 ? (rate * 100).toFixed(1) : rate.toFixed(1)) + '%'
})

function renderWeakChart() {
  if (weakInstance) weakInstance.dispose()
  weakInstance = echarts.init(weakChart.value, 'macarons')
  weakInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: weakPoints.value.map(item => item.pointName) },
    yAxis: { type: 'value' },
    series: [{ name: '人数', type: 'bar', data: weakPoints.value.map(item => item.count) }]
  })
}

function renderTrendChart() {
  if (trendInstance) trendInstance.dispose()
  trendInstance = echarts.init(trendChart.value, 'macarons')
  trendInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: trendList.value.map(t => t.date || t.day || '') },
    yAxis: { type: 'value' },
    series: [{ name: '学习时长(分钟)', type: 'line', data: trendList.value.map(t => t.minutes ?? t.value ?? t.count ?? 0) }]
  })
}

function getData() {
  getBehavior().then(response => {
    const data = response.data || {}
    behavior.value = data
    weakPoints.value = Array.isArray(data.weakPoints) ? data.weakPoints : []
    trendList.value = Array.isArray(data.trend) ? data.trend : []
    renderWeakChart()
    renderTrendChart()
  })
}

function handleResize() {
  if (weakInstance) weakInstance.resize()
  if (trendInstance) trendInstance.resize()
}

onMounted(() => {
  getData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (weakInstance) weakInstance.dispose()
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
