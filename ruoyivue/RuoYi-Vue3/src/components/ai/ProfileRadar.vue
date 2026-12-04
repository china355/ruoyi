<template>
  <div>
    <el-empty v-if="!dimensions.length" description="暂无画像数据" />
    <div v-else ref="chartRef" class="radar-chart"></div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  // [{ key, label, score(0-100), desc }]
  dimensions: {
    type: Array,
    default: () => []
  }
})

const chartRef = ref(null)
let chart = null

function renderChart() {
  if (!chartRef.value || !props.dimensions.length) {
    return
  }
  if (!chart) {
    chart = echarts.init(chartRef.value, 'macarons')
  }
  chart.setOption({
    tooltip: {
      trigger: 'item'
    },
    radar: {
      indicator: props.dimensions.map((item) => {
        return { name: item.label, max: 100 }
      })
    },
    series: [
      {
        name: '画像维度',
        type: 'radar',
        data: [
          {
            value: props.dimensions.map((item) => item.score || 0),
            name: '维度得分'
          }
        ]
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
  nextTick(renderChart)
  window.addEventListener('resize', handleResize)
})

watch(
  () => props.dimensions,
  () => {
    nextTick(renderChart)
  },
  { deep: true }
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.radar-chart {
  width: 100%;
  height: 360px;
}
</style>
