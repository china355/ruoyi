<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="资源类型" prop="resourceType">
        <el-select v-model="queryParams.resourceType" placeholder="请选择资源类型" clearable style="width: 240px">
          <el-option v-for="item in resourceTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable style="width: 240px">
          <el-option v-for="item in auditStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="资源标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入资源标题" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="resourceList">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="资源标题" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="资源类型" align="center" prop="resourceType" width="120">
        <template #default="scope">
          <el-tag>{{ resourceTypeLabel(scope.row.resourceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="知识点" align="center" prop="pointName" :show-overflow-tooltip="true" />
      <el-table-column label="审核状态" align="center" prop="auditStatus" width="110">
        <template #default="scope">
          <el-tag :type="auditTagType(scope.row.auditStatus)">{{ auditStatusLabel(scope.row.auditStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布状态" align="center" prop="publishStatus" width="110">
        <template #default="scope">
          <span>{{ scope.row.publishStatus || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="warning" icon="Download" @click="handleOffline(scope.row)" v-hasPermi="['ai:resource:edit']">下架</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:resource:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && resourceList.length === 0" description="暂无资源" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="资源详情" v-model="viewOpen" width="720px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">{{ resourceTypeLabel(currentRow.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="知识点">{{ currentRow.pointName }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">{{ auditStatusLabel(currentRow.auditStatus) }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">资源内容</el-divider>
      <el-scrollbar max-height="420px">
        <pre class="resource-content">{{ prettyContent(currentRow.content) }}</pre>
      </el-scrollbar>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AiResourceManage">
import { listResource, delResource, offlineResource } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const resourceList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const viewOpen = ref(false)
const currentRow = ref({})

const resourceTypeOptions = ref([
  { value: 'DOC', label: '讲解文档' },
  { value: 'MINDMAP', label: '思维导图' },
  { value: 'QUIZ', label: '练习题库' },
  { value: 'READING', label: '拓展阅读' },
  { value: 'SCRIPT', label: '视频脚本' },
  { value: 'CODE', label: '代码案例' }
])

const auditStatusOptions = ref([
  { value: 'PENDING', label: '待审核' },
  { value: 'APPROVED', label: '已通过' },
  { value: 'REJECTED', label: '已驳回' }
])

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    resourceType: undefined,
    auditStatus: undefined,
    title: undefined
  }
})

const { queryParams } = toRefs(data)

function resourceTypeLabel(value) {
  const found = resourceTypeOptions.value.find(item => item.value === value)
  return found ? found.label : value
}

function auditStatusLabel(value) {
  const found = auditStatusOptions.value.find(item => item.value === value)
  return found ? found.label : value
}

function auditTagType(value) {
  if (value === 'APPROVED') return 'success'
  if (value === 'REJECTED') return 'danger'
  return 'warning'
}

function prettyContent(content) {
  if (!content) return '（无内容）'
  try {
    return JSON.stringify(JSON.parse(content), null, 2)
  } catch (e) {
    return content
  }
}

function getList() {
  loading.value = true
  listResource(queryParams.value).then(response => {
    resourceList.value = response.rows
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

function handleView(row) {
  currentRow.value = row
  viewOpen.value = true
}

function handleOffline(row) {
  proxy.$modal.confirm('是否确认下架资源"' + row.title + '"?').then(function () {
    return offlineResource(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('下架成功')
  }).catch(() => {})
}

function handleDelete(row) {
  proxy.$modal.confirm('是否确认删除资源"' + row.title + '"?').then(function () {
    return delResource(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

getList()
</script>

<style scoped>
.resource-content {
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13px;
  line-height: 1.6;
  margin: 0;
}
</style>
