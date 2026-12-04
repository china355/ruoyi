<template>
  <div class="app-container">
    <el-card>
      <template #header><span>学习报告（周）</span></template>
      <el-empty v-if="!report" description="暂无学习报告数据" />
      <div v-else>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-card class="stat-card" shadow="never">
              <div class="stat-label">练习正确率</div>
              <div class="stat-value">{{ Math.round((report.accuracy || 0) * 100) }}%</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card" shadow="never">
              <div class="stat-label">学习完成率</div>
              <div class="stat-value">{{ Math.round((report.completion || 0) * 100) }}%</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card" shadow="never">
              <div class="stat-label">累计学习时长（分钟）</div>
              <div class="stat-value">{{ report.minutes || 0 }}</div>
            </el-card>
          </el-col>
        </el-row>

        <div class="chart-block">
          <div class="block-title">每日学习时长趋势</div>
          <div ref="chartRef" class="trend-chart"></div>
        </div>

        <div v-if="(report.weakPoints || []).length" class="block">
          <div class="block-title">薄弱知识点</div>
          <el-space wrap>
            <el-tag v-for="point in report.weakPoints" :key="point" type="danger">{{ point }}</el-tag>
          </el-space>
        </div>

        <div v-if="(report.suggestions || []).length" class="block">
          <div class="block-title">学习建议</div>
          <ol class="suggestion-list">
            <li v-for="(item, index) in report.suggestions" :key="index">{{ item }}</li>
          </ol>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getWeeklyReport } from '@/api/ai/report'

const report = ref(null)
const chartRef = ref(null)
let chart = null

function renderChart() {
  if (!chartRef.value || !report.value) {
    return
  }
  const trend = report.value.trend || []
  if (!chart) {
    chart = echarts.init(chartRef.value, 'macarons')
  }
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: trend.map((item) => item.date)
    },
    yAxis: { type: 'value', name: '分钟' },
    series: [
      {
        name: '学习时长',
        type: 'line',
        smooth: true,
        data: trend.map((item) => item.minutes)
      }
    ]
  })
}

function handleResize() {
  if (chart) {
    chart.resize()
  }
}

onMounted(() => {
  getWeeklyReport().then((res) => {
    report.value = res.data || null
    nextTick(renderChart)
  }).catch(() => {
    report.value = null
  })
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.stat-card {
  text-align: center;
  margin-bottom: 16px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}
.stat-value {
  font-size: 26px;
  font-weight: 600;
}
.chart-block {
  margin: 8px 0 20px;
}
.trend-chart {
  width: 100%;
  height: 320px;
}
.block {
  margin-bottom: 20px;
}
.block-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 10px;
}
.suggestion-list {
  margin-left: 20px;
  line-height: 1.9;
}
</style>
