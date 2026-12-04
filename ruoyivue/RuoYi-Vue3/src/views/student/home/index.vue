<template>
  <div class="app-container">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">练习正确率</div>
          <div class="stat-value">{{ report ? Math.round((report.accuracy || 0) * 100) + '%' : '--' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">学习完成率</div>
          <div class="stat-value">{{ report ? Math.round((report.completion || 0) * 100) + '%' : '--' }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">本周学习时长（分钟）</div>
          <div class="stat-value">{{ report ? (report.minutes || 0) : '--' }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="section-card">
      <template #header><span>快捷入口</span></template>
      <el-space wrap>
        <el-button type="primary" @click="go('/student/profile-chat')">对话画像采集</el-button>
        <el-button @click="go('/student/generate-studio')">生成资源</el-button>
        <el-button @click="go('/student/learning-path')">我的学习路径</el-button>
        <el-button @click="go('/student/tutor-chat')">智能辅导</el-button>
        <el-button @click="go('/student/practice')">练习测试</el-button>
        <el-button @click="go('/student/report')">学习报告</el-button>
      </el-space>
    </el-card>

    <el-card v-if="report && report.weakPoints && report.weakPoints.length" class="section-card">
      <template #header><span>薄弱知识点</span></template>
      <el-space wrap>
        <el-tag v-for="point in report.weakPoints" :key="point" type="danger">{{ point }}</el-tag>
      </el-space>
    </el-card>

    <el-card class="section-card">
      <template #header><span>为你推荐</span></template>
      <el-empty v-if="!recommendList.length" description="暂无推荐资源，先去生成学习资源吧" />
      <ResourceCard
        v-for="item in recommendList"
        :key="item.resourceId"
        :resource="item"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getWeeklyReport } from '@/api/ai/report'
import { getRecommend } from '@/api/ai/path'
import ResourceCard from '@/components/ai/ResourceCard.vue'

const router = useRouter()
const report = ref(null)
const recommendList = ref([])

function go(path) {
  router.push({ path: path })
}

onMounted(() => {
  getWeeklyReport().then((res) => {
    report.value = res.data || null
  }).catch(() => {
    report.value = null
  })
  getRecommend().then((res) => {
    const data = res.data
    recommendList.value = Array.isArray(data) ? data : (data && data.rows ? data.rows : [])
  }).catch(() => {
    recommendList.value = []
  })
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
.section-card {
  margin-bottom: 16px;
}
</style>
