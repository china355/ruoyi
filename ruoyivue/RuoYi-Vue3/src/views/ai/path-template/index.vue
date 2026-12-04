<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="模板名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入模板名称" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['ai:path-template:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['ai:path-template:remove']">删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="templateList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="模板名称" align="center" prop="name" :show-overflow-tooltip="true" />
      <el-table-column label="步骤数" align="center" width="100">
        <template #default="scope">
          <span>{{ (scope.row.steps || []).length }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['ai:path-template:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:path-template:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && templateList.length === 0" description="暂无路径模板" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="680px" append-to-body>
      <el-form :model="form" :rules="rules" ref="templateRef" label-width="90px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="学习步骤">
          <div v-for="(step, index) in form.steps" :key="index" class="step-row">
            <span class="step-order">{{ index + 1 }}</span>
            <el-input v-model="step.title" placeholder="步骤标题" style="width: 220px" />
            <el-select v-model="step.pointId" placeholder="选择知识点" clearable style="width: 200px">
              <el-option v-for="item in pointOptions" :key="item.id" :label="item.label" :value="item.id" />
            </el-select>
            <el-button link icon="ArrowUp" :disabled="index === 0" @click="moveStep(index, -1)" />
            <el-button link icon="ArrowDown" :disabled="index === form.steps.length - 1" @click="moveStep(index, 1)" />
            <el-button link type="danger" icon="Delete" @click="removeStep(index)" />
          </div>
          <el-button type="primary" plain icon="Plus" @click="addStep">添加步骤</el-button>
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

<script setup name="AiPathTemplate">
import { listPathTemplate, getPathTemplate, addPathTemplate, updatePathTemplate, delPathTemplate, listKnowledgeTree } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const templateList = ref([])
const pointOptions = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const multiple = ref(true)
const total = ref(0)
const title = ref('')

const data = reactive({
  form: { steps: [] },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: undefined
  },
  rules: {
    name: [{ required: true, message: '模板名称不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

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
  listPathTemplate(queryParams.value).then(response => {
    templateList.value = response.rows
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

function addStep() {
  form.value.steps.push({ title: '', pointId: undefined, orderNum: form.value.steps.length + 1 })
}

function removeStep(index) {
  form.value.steps.splice(index, 1)
}

function moveStep(index, delta) {
  const target = index + delta
  if (target < 0 || target >= form.value.steps.length) return
  const steps = form.value.steps
  const temp = steps[index]
  steps[index] = steps[target]
  steps[target] = temp
}

function reset() {
  form.value = { steps: [] }
  proxy.resetForm('templateRef')
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '添加路径模板'
}

function handleUpdate(row) {
  reset()
  getPathTemplate(row.id).then(response => {
    form.value = response.data
    if (!Array.isArray(form.value.steps)) form.value.steps = []
    open.value = true
    title.value = '修改路径模板'
  })
}

function submitForm() {
  proxy.$refs['templateRef'].validate(valid => {
    if (valid) {
      const payload = {
        ...form.value,
        steps: form.value.steps.map((step, index) => ({ ...step, orderNum: index + 1 }))
      }
      if (payload.id !== undefined) {
        updatePathTemplate(payload).then(() => {
          proxy.$modal.msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addPathTemplate(payload).then(() => {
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
  proxy.$modal.confirm('是否确认删除路径模板编号为"' + delIds + '"的数据项?').then(function () {
    return delPathTemplate(delIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

getPointOptions()
getList()
</script>

<style scoped>
.step-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.step-order {
  width: 20px;
  text-align: center;
  color: #909399;
}
</style>
