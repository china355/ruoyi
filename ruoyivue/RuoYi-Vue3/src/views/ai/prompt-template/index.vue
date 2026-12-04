<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="智能体编码" prop="agentCode">
        <el-select v-model="queryParams.agentCode" placeholder="请选择智能体" clearable style="width: 240px">
          <el-option v-for="item in agentOptions" :key="item.agentCode" :label="item.agentName + '（' + item.agentCode + '）'" :value="item.agentCode" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['ai:prompt:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['ai:prompt:remove']">删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="promptList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="智能体编码" align="center" prop="agentCode" />
      <el-table-column label="版本号" align="center" prop="version" width="100" />
      <el-table-column label="模板内容" align="center" prop="content" :show-overflow-tooltip="true">
        <template #default="scope">
          <span>{{ truncate(scope.row.content) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['ai:prompt:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:prompt:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && promptList.length === 0" description="暂无提示词模板" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="640px" append-to-body>
      <el-form :model="form" :rules="rules" ref="promptRef" label-width="110px">
        <el-form-item label="智能体" prop="agentCode">
          <el-select v-model="form.agentCode" placeholder="请选择智能体" style="width: 100%">
            <el-option v-for="item in agentOptions" :key="item.agentCode" :label="item.agentName + '（' + item.agentCode + '）'" :value="item.agentCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本号" prop="version">
          <el-input-number v-model="form.version" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="模板内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入系统提示词模板内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AiPromptTemplate">
import { listPrompt, getPrompt, addPrompt, updatePrompt, delPrompt, listAgent } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const promptList = ref([])
const agentOptions = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    agentCode: undefined
  },
  rules: {
    agentCode: [{ required: true, message: '智能体不能为空', trigger: 'change' }],
    version: [{ required: true, message: '版本号不能为空', trigger: 'blur' }],
    content: [{ required: true, message: '模板内容不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function truncate(text) {
  if (!text) return ''
  return text.length > 60 ? text.slice(0, 60) + '...' : text
}

function getList() {
  loading.value = true
  listPrompt(queryParams.value).then(response => {
    promptList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

function getAgentOptions() {
  listAgent({ pageNum: 1, pageSize: 100 }).then(response => {
    agentOptions.value = response.rows || []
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

function reset() {
  form.value = { version: 1 }
  proxy.resetForm('promptRef')
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '添加提示词模板'
}

function handleUpdate(row) {
  reset()
  getPrompt(row.id).then(response => {
    form.value = response.data
    open.value = true
    title.value = '修改提示词模板'
  })
}

function submitForm() {
  proxy.$refs['promptRef'].validate(valid => {
    if (valid) {
      if (form.value.id !== undefined) {
        updatePrompt(form.value).then(() => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addPrompt(form.value).then(() => {
          proxy.$modal.msgSuccess('新增成功')
          open.value = false
          getList()
        })
      }
    }
  })
}

function cancel() {
  open.value = false
  reset()
}

function handleDelete(row) {
  const delIds = row.id || ids.value
  proxy.$modal.confirm('是否确认删除提示词模板编号为"' + delIds + '"的数据项?').then(function () {
    return delPrompt(delIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

getAgentOptions()
getList()
</script>
