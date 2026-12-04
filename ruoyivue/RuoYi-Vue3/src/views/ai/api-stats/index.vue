<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in cards" :key="card.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px" style="margin-top: 20px">
      <el-form-item label="模型" prop="model">
        <el-input v-model="queryParams.model" placeholder="请输入模型名称" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="调用状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择调用状态" clearable style="width: 240px">
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAILED" />
        </el-select>
      </el-form-item>
      <el-form-item label="调用时间" style="width: 308px">
        <el-date-picker v-model="dateRange" value-format="YYYY-MM-DD" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="statsList">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="模型" align="center" prop="model" :show-overflow-tooltip="true" />
      <el-table-column label="用户" align="center" prop="userName" :show-overflow-tooltip="true" />
      <el-table-column label="Token 数" align="center" prop="tokens" width="110" />
      <el-table-column label="耗时（毫秒）" align="center" prop="durationMs" width="120" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="费用估算" align="center" prop="cost" width="110" />
      <el-table-column label="调用时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && statsList.length === 0" description="暂无调用记录" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup name="AiApiStats">
import { listApiStats } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const statsList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const dateRange = ref([])
const summary = ref({})

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    model: undefined,
    status: undefined
  }
})

const { queryParams } = toRefs(data)

const cards = computed(() => [
  { key: 'totalCalls', label: '调用总次数', value: summary.value.totalCalls ?? total.value },
  { key: 'totalTokens', label: 'Token 总量', value: summary.value.totalTokens ?? '-' },
  { key: 'totalCost', label: '费用估算合计', value: summary.value.totalCost ?? '-' },
  { key: 'failRate', label: '失败率', value: summary.value.failRate !== undefined ? summary.value.failRate + '%' : '-' }
])

function getList() {
  loading.value = true
  listApiStats(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    statsList.value = response.rows
    total.value = response.total
    summary.value = response.summary || (response.data && response.data.summary) || {}
    loading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  dateRange.value = []
  proxy.resetForm('queryRef')
  handleQuery()
}

getList()
</script>

<style scoped>
.stat-card {
  text-align: center;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-top: 8px;
}
</style>
