<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="资源类型" prop="resourceType">
        <el-select v-model="queryParams.resourceType" placeholder="请选择资源类型" clearable style="width: 240px">
          <el-option v-for="item in resourceTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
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

    <el-table v-loading="loading" :data="auditList">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="资源标题" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="资源类型" align="center" prop="resourceType" width="120">
        <template #default="scope">
          <el-tag>{{ resourceTypeLabel(scope.row.resourceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="知识点" align="center" prop="pointName" :show-overflow-tooltip="true" />
      <el-table-column label="提交人" align="center" prop="userName" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">详情</el-button>
          <el-button link type="success" icon="Check" @click="handleApprove(scope.row)" v-hasPermi="['ai:resource:audit']">通过</el-button>
          <el-button link type="danger" icon="Close" @click="handleReject(scope.row)" v-hasPermi="['ai:resource:audit']">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && auditList.length === 0" description="暂无待审核资源" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-drawer title="资源详情" v-model="drawerOpen" direction="rtl" size="50%">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="资源类型">{{ resourceTypeLabel(currentRow.resourceType) }}</el-descriptions-item>
        <el-descriptions-item label="知识点">{{ currentRow.pointName }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentRow.userName }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">资源内容</el-divider>
      <el-scrollbar max-height="520px">
        <pre class="resource-content">{{ prettyContent(currentRow.content) }}</pre>
      </el-scrollbar>
    </el-drawer>

    <el-dialog title="驳回资源" v-model="rejectOpen" width="480px" append-to-body>
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectRef" label-width="80px">
        <el-form-item label="驳回理由" prop="reason">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="4" placeholder="请输入驳回理由（必填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitReject">确 定</el-button>
          <el-button @click="rejectOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AiResourceAudit">
import { listAudit, approveResource, rejectResource } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const auditList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const drawerOpen = ref(false)
const currentRow = ref({})
const rejectOpen = ref(false)
const rejectRow = ref({})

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
    resourceType: undefined,
    title: undefined
  },
  rejectForm: { reason: '' },
  rejectRules: {
    reason: [{ required: true, message: '驳回理由不能为空', trigger: 'blur' }]
  }
})

const { queryParams, rejectForm, rejectRules } = toRefs(data)

function resourceTypeLabel(value) {
  const found = resourceTypeOptions.value.find(item => item.value === value)
  return found ? found.label : value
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
  listAudit(queryParams.value).then(response => {
    auditList.value = response.rows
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
  drawerOpen.value = true
}

function handleApprove(row) {
  proxy.$modal.confirm('是否确认审核通过资源"' + row.title + '"?').then(function () {
    return approveResource(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('审核通过')
  }).catch(() => {})
}

function handleReject(row) {
  rejectRow.value = row
  rejectForm.value = { reason: '' }
  rejectOpen.value = true
}

function submitReject() {
  proxy.$refs['rejectRef'].validate(valid => {
    if (valid) {
      rejectResource(rejectRow.value.id, { reason: rejectForm.value.reason }).then(() => {
        proxy.$modal.msgSuccess('已驳回')
        rejectOpen.value = false
        getList()
      })
    }
  })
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
