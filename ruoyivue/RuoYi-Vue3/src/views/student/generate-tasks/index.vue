<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>生成进度追踪</span>
        <el-button size="small" class="header-btn" @click="getList">刷新</el-button>
      </template>
      <el-table v-loading="loading" :data="taskList">
        <el-table-column label="任务编号" prop="taskId" width="120" align="center" />
        <el-table-column label="资源类型" prop="resourceType" width="140" align="center">
          <template #default="scope">{{ typeLabel(scope.row.resourceType) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template #default="scope">
            <el-tag :type="statusTag(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" align="center">
          <template #default="scope">
            <el-progress :percentage="scope.row.progress || 0" />
          </template>
        </el-table-column>
        <el-table-column label="失败原因" prop="errorMsg" align="center" :show-overflow-tooltip="true" />
        <el-table-column label="创建时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-button
              v-if="scope.row.resourceId"
              link
              type="primary"
              @click="goResource(scope.row.resourceId)"
            >查看资源</el-button>
            <span v-else>--</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !taskList.length" description="暂无生成任务，去工作台下单吧" />
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listTasks } from '@/api/ai/task'

const router = useRouter()
const loading = ref(false)
const taskList = ref([])
const total = ref(0)
const timer = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const STATUS_MAP = {
  PENDING: { label: '排队', tag: 'info' },
  RUNNING: { label: '生成中', tag: '' },
  REVIEWING: { label: '待审核', tag: 'warning' },
  SUCCESS: { label: '已完成', tag: 'success' },
  FAILED: { label: '失败', tag: 'danger' },
  REJECTED: { label: '被驳回', tag: 'danger' }
}

const TYPE_MAP = {
  DOC: '讲解文档',
  MINDMAP: '思维导图',
  QUIZ: '练习题库',
  READING: '拓展阅读',
  SCRIPT: '视频脚本',
  CODE: '代码案例'
}

function typeLabel(type) {
  return TYPE_MAP[type] || type || '--'
}

function statusLabel(status) {
  const item = STATUS_MAP[status]
  return item ? item.label : (status || '--')
}

function statusTag(status) {
  const item = STATUS_MAP[status]
  return item ? item.tag : 'info'
}

function goResource(resourceId) {
  router.push({ path: '/student/resource-detail', query: { id: String(resourceId) } })
}

function getList() {
  loading.value = true
  listTasks(queryParams).then((res) => {
    taskList.value = res.rows || []
    total.value = res.total || 0
    schedulePolling()
  }).catch(() => {
    taskList.value = []
    total.value = 0
  }).finally(() => {
    loading.value = false
  })
}

function hasRunningTask() {
  return taskList.value.some((item) => ['PENDING', 'RUNNING', 'REVIEWING'].includes(item.status))
}

function schedulePolling() {
  stopPolling()
  if (hasRunningTask()) {
    timer.value = setInterval(getList, 5000)
  }
}

function stopPolling() {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
}

onMounted(getList)
onBeforeUnmount(stopPolling)
</script>

<style scoped>
.header-btn {
  float: right;
}
</style>
