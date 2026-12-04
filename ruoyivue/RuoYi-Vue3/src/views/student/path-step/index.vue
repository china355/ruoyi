<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>步骤详情</span>
        <el-button size="small" class="header-btn" @click="goBack">返回路径</el-button>
      </template>
      <el-empty v-if="!loading && !step" description="未找到该步骤" />
      <div v-else-if="step" v-loading="loading">
        <div class="step-title">{{ step.title }}</div>
        <div class="step-meta">
          <span v-if="step.pointName">知识点：{{ step.pointName }}</span>
          <el-tag :type="stepTag(step.status)" size="small">{{ stepLabel(step.status) }}</el-tag>
        </div>
        <el-divider />
        <div v-if="step.resourceId">
          <div class="section-label">关联资源</div>
          <ResourceCard :resource="cardResource" />
        </div>
        <el-empty v-else description="该步骤暂无关联资源" />
        <div class="action-row">
          <el-button
            v-if="step.status !== 'DONE'"
            type="success"
            :loading="completing"
            @click="handleComplete"
          >完成打勾</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCurrentPath, completeStep } from '@/api/ai/path'
import { getResource } from '@/api/ai/resource'
import ResourceCard from '@/components/ai/ResourceCard.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const completing = ref(false)
const step = ref(null)
const resourceDetail = ref(null)

const cardResource = computed(() => {
  if (!step.value) {
    return {}
  }
  return {
    id: step.value.resourceId,
    resourceId: step.value.resourceId,
    resourceType: resourceDetail.value ? resourceDetail.value.resourceType : '',
    title: resourceDetail.value ? resourceDetail.value.title : step.value.title,
    pointName: step.value.pointName
  }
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

function goBack() {
  router.push({ path: '/student/learning-path' })
}

function handleComplete() {
  if (!step.value) {
    return
  }
  completing.value = true
  completeStep(step.value.stepId).then(() => {
    ElMessage.success('步骤已完成')
    step.value.status = 'DONE'
  }).finally(() => {
    completing.value = false
  })
}

onMounted(() => {
  const stepId = route.query.id
  if (!stepId) {
    return
  }
  loading.value = true
  getCurrentPath().then((res) => {
    const data = res.data || {}
    const found = (data.steps || []).find((item) => String(item.stepId) === String(stepId))
    step.value = found || null
    if (found && found.resourceId) {
      getResource(found.resourceId).then((rRes) => {
        resourceDetail.value = rRes.data || null
      }).catch(() => {
        resourceDetail.value = null
      })
    }
  }).catch(() => {
    step.value = null
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style scoped>
.header-btn {
  float: right;
}
.step-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}
.step-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #909399;
}
.section-label {
  font-weight: 600;
  margin-bottom: 10px;
}
.action-row {
  margin-top: 16px;
}
</style>
