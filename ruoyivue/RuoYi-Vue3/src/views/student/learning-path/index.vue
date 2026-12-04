<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>我的学习路径</span>
        <el-button size="small" type="primary" class="header-btn" @click="goSelect">重新生成路径</el-button>
      </template>
      <el-empty v-if="!loading && !path" description="暂无学习路径，先去选择知识点生成吧" />
      <div v-else-if="path" v-loading="loading">
        <div class="path-head">
          <h3 class="path-title">{{ path.title || '学习路径' }}</h3>
          <div class="path-progress">
            <span>总体进度：{{ Math.round(path.progress || 0) }}%</span>
            <el-progress :percentage="Math.round(path.progress || 0)" />
          </div>
        </div>
        <el-steps direction="vertical" :active="activeIndex" class="path-steps">
          <el-step
            v-for="step in path.steps || []"
            :key="step.stepId"
            :title="step.title"
            :description="step.pointName || ''"
            :status="stepStatus(step.status)"
          />
        </el-steps>
        <el-divider />
        <div v-for="step in path.steps || []" :key="'row-' + step.stepId" class="step-row">
          <div class="step-info">
            <div class="step-title">{{ step.title }}</div>
            <div class="step-meta">
              <span v-if="step.pointName">知识点：{{ step.pointName }}</span>
              <el-tag :type="stepTag(step.status)" size="small">{{ stepLabel(step.status) }}</el-tag>
            </div>
          </div>
          <div class="step-actions">
            <el-button size="small" @click="goStep(step)">步骤详情</el-button>
            <el-button
              v-if="step.resourceId"
              size="small"
              @click="goResource(step.resourceId)"
            >查看资源</el-button>
            <el-button
              v-if="step.status !== 'DONE'"
              size="small"
              type="success"
              :loading="completingId === step.stepId"
              @click="handleComplete(step)"
            >完成打勾</el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCurrentPath, completeStep } from '@/api/ai/path'

const router = useRouter()
const loading = ref(false)
const path = ref(null)
const completingId = ref(null)

const steps = computed(() => (path.value && path.value.steps) || [])

const activeIndex = computed(() => {
  const list = steps.value
  const doingIndex = list.findIndex((item) => item.status === 'DOING')
  if (doingIndex >= 0) {
    return doingIndex + 1
  }
  const doneCount = list.filter((item) => item.status === 'DONE').length
  return doneCount
})

function stepLabel(status) {
  if (status === 'DONE') {
    return '已完成'
  }
  if (status === 'DOING') {
    return '进行中'
  }
  return '待开始'
}

function stepTag(status) {
  if (status === 'DONE') {
    return 'success'
  }
  if (status === 'DOING') {
    return ''
  }
  return 'info'
}

function stepStatus(status) {
  if (status === 'DONE') {
    return 'success'
  }
  if (status === 'DOING') {
    return 'process'
  }
  return 'wait'
}

function goSelect() {
  router.push({ path: '/student/course-select' })
}

function goStep(step) {
  router.push({ path: '/student/path-step', query: { id: String(step.stepId) } })
}

function goResource(resourceId) {
  router.push({ path: '/student/resource-detail', query: { id: String(resourceId) } })
}

function loadPath() {
  loading.value = true
  getCurrentPath().then((res) => {
    path.value = res.data || null
  }).catch(() => {
    path.value = null
  }).finally(() => {
    loading.value = false
  })
}

function handleComplete(step) {
  completingId.value = step.stepId
  completeStep(step.stepId).then(() => {
    ElMessage.success('步骤已完成')
    loadPath()
  }).finally(() => {
    completingId.value = null
  })
}

onMounted(loadPath)
</script>

<style scoped>
.header-btn {
  float: right;
}
.path-title {
  margin: 0 0 12px;
}
.path-progress {
  margin-bottom: 20px;
}
.path-steps {
  margin-bottom: 8px;
}
.step-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  border-top: 1px solid #ebeef5;
  padding: 12px 0;
}
.step-title {
  font-weight: 600;
  margin-bottom: 4px;
}
.step-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #909399;
}
.step-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}
</style>
