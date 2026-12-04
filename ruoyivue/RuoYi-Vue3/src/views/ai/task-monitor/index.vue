<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="任务状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择任务状态" clearable style="width: 240px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="资源类型" prop="resourceType">
        <el-select v-model="queryParams.resourceType" placeholder="请选择资源类型" clearable style="width: 240px">
          <el-option v-for="item in resourceTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button icon="RefreshRight" @click="getList">刷新</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="taskList">
      <el-table-column label="任务编号" align="center" prop="id" width="90" />
      <el-table-column label="用户" align="center" prop="userName" :show-overflow-tooltip="true" />
      <el-table-column label="资源类型" align="center" prop="resourceType" width="120">
        <template #default="scope">
          <el-tag>{{ resourceTypeLabel(scope.row.resourceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="知识点" align="center" prop="pointName" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" prop="status" width="110">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="进度" align="center" width="180">
        <template #default="scope">
          <el-progress :percentage="scope.row.progress || 0" />
        </template>
      </el-table-column>
      <el-table-column label="错误信息" align="center" prop="errorMsg" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="110" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button v-if="scope.row.status === 'FAILED'" link type="primary" icon="RefreshRight" @click="handleRetry(scope.row)" v-hasPermi="['ai:task:retry']">重试</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && taskList.length === 0" description="暂无生成任务" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup name="AiTaskMonitor">
import { listTaskMonitor, retryTask } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const taskList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)

const statusOptions = ref([
  { value: 'PENDING', label: '排队中' },
  { value: 'RUNNING', label: '生成中' },
  { value: 'REVIEWING', label: '待审核' },
  { value: 'SUCCESS', label: '已完成' },
  { value: 'FAILED', label: '失败' },
  { value: 'REJECTED', label: '已驳回' }
])

const resourceTypeOptions = ref([
  { value: 'DOC', label: '讲解文档' },
  { value: 'MINDMAP', label: '思维导图' },
  { value: 'QUIZ', label: '练习题库' },
  { value: 'READING', label: '拓展阅读' },
  { value: 'SCRIPT', label: '视频脚本' },
  { value: 'CODE', label: '代码案例' }
])

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    status: undefined,
    resourceType: undefined
  }
})

const { queryParams } = toRefs(data)

function statusLabel(value) {
  const found = statusOptions.value.find(item => item.value === value)
  return found ? found.label : value
}

function statusTagType(value) {
  if (value === 'SUCCESS') return 'success'
  if (value === 'FAILED' || value === 'REJECTED') return 'danger'
  if (value === 'RUNNING') return ''
  return 'warning'
}

function resourceTypeLabel(value) {
  const found = resourceTypeOptions.value.find(item => item.value === value)
  return found ? found.label : value
}

function getList() {
  loading.value = true
  listTaskMonitor(queryParams.value).then(response => {
    taskList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

function handleRetry(row) {
  proxy.$modal.confirm('是否确认重试任务编号为"' + row.id + '"的生成任务?').then(function () {
    return retryTask(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('已重新下发任务')
  }).catch(() => {})
}

getList()
</script>
