<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="知识点" prop="pointId">
        <el-select v-model="queryParams.pointId" placeholder="请选择知识点" clearable style="width: 240px">
          <el-option v-for="item in pointOptions" :key="item.id" :label="item.label" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="题型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择题型" clearable style="width: 240px">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="难度" prop="difficulty">
        <el-select v-model="queryParams.difficulty" placeholder="请选择难度" clearable style="width: 240px">
          <el-option v-for="n in 5" :key="n" :label="n + ' 级'" :value="n" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['ai:question:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['ai:question:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-upload :http-request="handleImport" :show-file-list="false" accept=".json">
          <el-button type="info" plain icon="Upload" v-hasPermi="['ai:question:import']">导入</el-button>
        </el-upload>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="questionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="题干" align="center" prop="stem" :show-overflow-tooltip="true" />
      <el-table-column label="题型" align="center" prop="type" width="100">
        <template #default="scope">
          <span>{{ typeLabel(scope.row.type) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="难度" align="center" prop="difficulty" width="80" />
      <el-table-column label="知识点" align="center" prop="pointName" :show-overflow-tooltip="true" />
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['ai:question:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:question:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && questionList.length === 0" description="暂无题目" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup name="AiQuestionBank">
import { listQuestion, delQuestion, importQuestion, listKnowledgeTree } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()
const router = useRouter()

const questionList = ref([])
const pointOptions = ref([])
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const multiple = ref(true)
const total = ref(0)

const typeOptions = ref([
  { value: 'choice', label: '选择题' },
  { value: 'fill', label: '填空题' },
  { value: 'qa', label: '简答题' }
])

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    pointId: undefined,
    type: undefined,
    difficulty: undefined
  }
})

const { queryParams } = toRefs(data)

function typeLabel(value) {
  const found = typeOptions.value.find(item => item.value === value)
  return found ? found.label : value
}

function flattenPoints(nodes, prefix, result) {
  ;(nodes || []).forEach(node => {
    const label = prefix ? prefix + ' / ' + node.label : node.label
    if (node.children && node.children.length) {
      flattenPoints(node.children, label, result)
    } else if (prefix) {
      result.push({ id: node.id, label: label })
    }
  })
  return result
}

function getPointOptions() {
  listKnowledgeTree().then(response => {
    pointOptions.value = flattenPoints(response.data || [], '', [])
  })
}

function getList() {
  loading.value = true
  listQuestion(queryParams.value).then(response => {
    questionList.value = response.rows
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

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

function handleAdd() {
  router.push({ path: '/ai/question-edit' })
}

function handleUpdate(row) {
  router.push({ path: '/ai/question-edit', query: { id: row.id } })
}

function handleDelete(row) {
  const delIds = row.id || ids.value
  proxy.$modal.confirm('是否确认删除题目编号为"' + delIds + '"的数据项?').then(function () {
    return delQuestion(delIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

function handleImport(options) {
  const formData = new FormData()
  formData.append('file', options.file)
  importQuestion(formData).then(() => {
    proxy.$modal.msgSuccess('导入成功')
    getList()
  }).catch(() => {
    options.onError()
  })
}

getPointOptions()
getList()
</script>
