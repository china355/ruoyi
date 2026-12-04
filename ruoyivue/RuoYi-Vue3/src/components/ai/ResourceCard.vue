<template>
  <el-card class="resource-card" shadow="hover" @click="handleClick">
    <div class="card-head">
      <el-tag :type="tagType" size="small">{{ typeLabel }}</el-tag>
      <span v-if="resource.pointName" class="point-name">{{ resource.pointName }}</span>
    </div>
    <div class="card-title">{{ resource.title || '未命名资源' }}</div>
    <div v-if="resource.reason" class="card-reason">推荐理由：{{ resource.reason }}</div>
    <div v-if="resource.difficulty" class="card-meta">难度：{{ resource.difficulty }} 级</div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  resource: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const TYPE_MAP = {
  DOC: { label: '讲解文档', tag: '' },
  MINDMAP: { label: '思维导图', tag: 'success' },
  QUIZ: { label: '练习题库', tag: 'warning' },
  READING: { label: '拓展阅读', tag: 'info' },
  SCRIPT: { label: '视频脚本', tag: 'danger' },
  CODE: { label: '代码案例', tag: '' }
}

const typeLabel = computed(() => {
  const item = TYPE_MAP[props.resource.resourceType]
  return item ? item.label : (props.resource.resourceType || '资源')
})

const tagType = computed(() => {
  const item = TYPE_MAP[props.resource.resourceType]
  return item ? item.tag : 'info'
})

// 详情页按类型分流，均用 query 传参（菜单 url 不带 :id 占位）
const DETAIL_PATH = {
  MINDMAP: '/student/mindmap-detail',
  SCRIPT: '/student/video-script-detail',
  CODE: '/student/code-case-detail'
}

function handleClick() {
  const id = props.resource.resourceId || props.resource.id
  if (id === undefined || id === null || id === '') {
    return
  }
  const path = DETAIL_PATH[props.resource.resourceType] || '/student/resource-detail'
  router.push({ path: path, query: { id: String(id) } })
}
</script>

<style scoped>
.resource-card {
  cursor: pointer;
  margin-bottom: 12px;
}
.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.point-name {
  font-size: 12px;
  color: #909399;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.5;
  margin-bottom: 6px;
}
.card-reason {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}
.card-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
