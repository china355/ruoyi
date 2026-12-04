<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="智能体编码" prop="agentCode">
        <el-input v-model="queryParams.agentCode" placeholder="请输入智能体编码" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="智能体名称" prop="agentName">
        <el-input v-model="queryParams.agentName" placeholder="请输入智能体名称" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['ai:agent:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['ai:agent:remove']">删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="agentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="智能体编码" align="center" prop="agentCode" :show-overflow-tooltip="true" />
      <el-table-column label="智能体名称" align="center" prop="agentName" :show-overflow-tooltip="true" />
      <el-table-column label="职责描述" align="center" prop="duty" :show-overflow-tooltip="true" />
      <el-table-column label="启用状态" align="center" width="110">
        <template #default="scope">
          <el-switch v-model="scope.row.enabled" @change="handleEnabledChange(scope.row)" v-hasPermi="['ai:agent:edit']" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['ai:agent:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:agent:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && agentList.length === 0" description="暂无智能体配置" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="560px" append-to-body>
      <el-form :model="form" :rules="rules" ref="agentRef" label-width="110px">
        <el-form-item label="智能体编码" prop="agentCode">
          <el-input v-model="form.agentCode" placeholder="请输入智能体编码，如 profile" :disabled="form.id !== undefined" />
        </el-form-item>
        <el-form-item label="智能体名称" prop="agentName">
          <el-input v-model="form.agentName" placeholder="请输入智能体名称" />
        </el-form-item>
        <el-form-item label="职责描述" prop="duty">
          <el-input v-model="form.duty" type="textarea" :rows="3" placeholder="请输入智能体职责描述" />
        </el-form-item>
        <el-form-item label="启用状态" prop="enabled">
          <el-switch v-model="form.enabled" />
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

<script setup name="AiAgentConfig">
import { listAgent, getAgent, addAgent, updateAgent, delAgent } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const agentList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    agentCode: undefined,
    agentName: undefined
  },
  rules: {
    agentCode: [{ required: true, message: '智能体编码不能为空', trigger: 'blur' }],
    agentName: [{ required: true, message: '智能体名称不能为空', trigger: 'blur' }],
    duty: [{ required: true, message: '职责描述不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function getList() {
  loading.value = true
  listAgent(queryParams.value).then(response => {
    agentList.value = response.rows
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
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function handleEnabledChange(row) {
  updateAgent(row).then(() => {
    proxy.$modal.msgSuccess('状态修改成功')
  }).catch(() => {
    row.enabled = !row.enabled
  })
}

function reset() {
  form.value = { enabled: true }
  proxy.resetForm('agentRef')
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '添加智能体配置'
}

function handleUpdate(row) {
  reset()
  const id = row.id || ids.value[0]
  getAgent(id).then(response => {
    form.value = response.data
    open.value = true
    title.value = '修改智能体配置'
  })
}

function submitForm() {
  proxy.$refs['agentRef'].validate(valid => {
    if (valid) {
      if (form.value.id !== undefined) {
        updateAgent(form.value).then(() => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addAgent(form.value).then(() => {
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
  proxy.$modal.confirm('是否确认删除智能体配置编号为"' + delIds + '"的数据项?').then(function () {
    return delAgent(delIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

getList()
</script>
