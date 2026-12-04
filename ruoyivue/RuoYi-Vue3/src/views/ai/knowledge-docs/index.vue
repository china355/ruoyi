<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="知识点" prop="pointId">
        <el-select v-model="queryParams.pointId" placeholder="请选择知识点" clearable style="width: 240px">
          <el-option v-for="item in pointOptions" :key="item.id" :label="item.label" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="文档标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入文档标题" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-upload
          :http-request="handleUpload"
          :show-file-list="false"
          :before-upload="beforeUpload"
          accept=".txt,.md,.pdf,.doc,.docx"
        >
          <el-button type="primary" plain icon="Upload" v-hasPermi="['ai:doc:add']">上传文档</el-button>
        </el-upload>
      </el-col>
      <el-col :span="1.5">
        <el-select v-model="uploadPointId" placeholder="上传前先选择知识点" clearable style="width: 240px">
          <el-option v-for="item in pointOptions" :key="item.id" :label="item.label" :value="item.id" />
        </el-select>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="docList">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="文档标题" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="知识点" align="center" prop="pointName" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:doc:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && docList.length === 0" description="暂无文档" />
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="文档内容" v-model="viewOpen" width="720px" append-to-body>
      <el-scrollbar max-height="480px">
        <pre class="doc-content">{{ viewContent }}</pre>
      </el-scrollbar>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AiKnowledgeDocs">
import { listDoc, delDoc, uploadDoc, listKnowledgeTree } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const docList = ref([])
const pointOptions = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const uploadPointId = ref(undefined)
const viewOpen = ref(false)
const viewContent = ref('')

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    pointId: undefined,
    title: undefined
  }
})

const { queryParams } = toRefs(data)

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
  listDoc(queryParams.value).then(response => {
    docList.value = response.rows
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

function beforeUpload() {
  if (!uploadPointId.value) {
    proxy.$modal.msgError('上传前请先选择知识点')
    return false
  }
  return true
}

function handleUpload(options) {
  const formData = new FormData()
  formData.append('file', options.file)
  formData.append('pointId', uploadPointId.value)
  uploadDoc(formData).then(() => {
    proxy.$modal.msgSuccess('上传成功')
    getList()
  }).catch(() => {
    options.onError()
  })
}

function handleView(row) {
  viewContent.value = row.content || '（无内容）'
  viewOpen.value = true
}

function handleDelete(row) {
  proxy.$modal.confirm('是否确认删除文档"' + row.title + '"?').then(function () {
    return delDoc(row.id)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess('删除成功')
  }).catch(() => {})
}

getPointOptions()
getList()
</script>

<style scoped>
.doc-content {
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
}
</style>
