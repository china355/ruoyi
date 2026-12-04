<template>
  <div class="app-container knowledge-wrap">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>课程知识树</span>
            <el-button link type="primary" icon="Plus" style="float: right" @click="handleAddRoot" v-hasPermi="['ai:knowledge:add']">新增课程</el-button>
          </template>
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'label', children: 'children' }"
            node-key="nodeKey"
            highlight-current
            default-expand-all
            :expand-on-click-node="false"
            @node-click="handleNodeClick"
            v-loading="treeLoading"
          >
            <template #default="{ data }">
              <span>{{ data.label }}</span>
              <el-tag size="small" style="margin-left: 8px">{{ levelLabel(data.level) }}</el-tag>
            </template>
          </el-tree>
          <el-empty v-if="!treeLoading && treeData.length === 0" description="暂无课程数据" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never">
          <template #header><span>{{ formTitle }}</span></template>
          <el-empty v-if="!selected && !adding" description="请在左侧选择一个节点，或新增课程" :image-size="80" />
          <el-form v-else :model="form" :rules="rules" ref="knowledgeRef" label-width="100px" style="max-width: 560px">
            <el-form-item label="节点类型">
              <el-tag>{{ levelLabel(form.level) }}</el-tag>
            </el-form-item>
            <el-form-item v-if="parentLabel" label="上级节点">
              <span>{{ parentLabel }}</span>
            </el-form-item>
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入名称" />
            </el-form-item>
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitForm" v-hasPermi="['ai:knowledge:edit']">保 存</el-button>
              <el-button v-if="selected && !adding" type="success" :disabled="form.level >= 2" @click="handleAddChild" v-hasPermi="['ai:knowledge:add']">新增子级</el-button>
              <el-button v-if="selected && !adding" type="danger" @click="handleDelete" v-hasPermi="['ai:knowledge:remove']">删 除</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="AiKnowledge">
import {
  listKnowledgeTree,
  addCourse, updateCourse, delCourse,
  addChapter, updateChapter, delChapter,
  addPoint, updatePoint, delPoint
} from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const treeData = ref([])
const treeLoading = ref(true)
const selected = ref(null)
const adding = ref(false)
const parentLabel = ref('')
const formTitle = ref('节点信息')

const data = reactive({
  form: {},
  rules: {
    name: [{ required: true, message: '名称不能为空', trigger: 'blur' }]
  }
})

const { form, rules } = toRefs(data)

const levelNames = ['课程', '章节', '知识点']

function levelLabel(level) {
  return levelNames[level] || '未知'
}

// 递归标注层级、上级 id 与树节点 key
function annotate(nodes, level, parentId) {
  return (nodes || []).map(node => {
    const item = {
      ...node,
      level: level,
      parentId: parentId,
      nodeKey: level + '-' + node.id,
      children: []
    }
    if (node.children && node.children.length) {
      item.children = annotate(node.children, level + 1, node.id)
    }
    return item
  })
}

function getTree() {
  treeLoading.value = true
  listKnowledgeTree().then(response => {
    treeData.value = annotate(response.data || [], 0, null)
    treeLoading.value = false
  }).catch(() => {
    treeLoading.value = false
  })
}

function fillForm(node, isAdd) {
  form.value = {
    id: isAdd ? undefined : node.id,
    level: isAdd ? node.level + 1 : node.level,
    name: isAdd ? '' : node.label,
    sort: isAdd ? 0 : (node.sort ?? 0),
    parentId: isAdd ? node.id : node.parentId
  }
}

function handleNodeClick(node) {
  adding.value = false
  selected.value = node
  parentLabel.value = ''
  formTitle.value = levelLabel(node.level) + '信息'
  fillForm(node, false)
  proxy.$nextTick(() => {
    const ref = proxy.$refs['knowledgeRef']
    if (ref) ref.clearValidate()
  })
}

function handleAddRoot() {
  adding.value = true
  selected.value = null
  parentLabel.value = ''
  formTitle.value = '新增课程'
  form.value = { level: 0, name: '', sort: 0, parentId: null }
}

function handleAddChild() {
  if (!selected.value) return
  adding.value = true
  parentLabel.value = selected.value.label
  formTitle.value = '新增' + levelLabel(selected.value.level + 1)
  fillForm(selected.value, true)
}

function buildPayload() {
  const payload = { name: form.value.name, sort: form.value.sort }
  if (form.value.id !== undefined) payload.id = form.value.id
  if (form.value.level === 1) payload.courseId = form.value.parentId
  if (form.value.level === 2) payload.chapterId = form.value.parentId
  return payload
}

function submitForm() {
  proxy.$refs['knowledgeRef'].validate(valid => {
    if (!valid) return
    const payload = buildPayload()
    const isUpdate = form.value.id !== undefined
    let promise
    if (form.value.level === 0) promise = isUpdate ? updateCourse(payload) : addCourse(payload)
    else if (form.value.level === 1) promise = isUpdate ? updateChapter(payload) : addChapter(payload)
    else promise = isUpdate ? updatePoint(payload) : addPoint(payload)
    promise.then(() => {
      proxy.$modal.msgSuccess(isUpdate ? '修改成功' : '新增成功')
      adding.value = false
      selected.value = null
      getTree()
    })
  })
}

function handleDelete() {
  const node = selected.value
  if (!node) return
  proxy.$modal.confirm('是否确认删除"' + node.label + '"及其全部下级节点?').then(function () {
    if (node.level === 0) return delCourse(node.id)
    if (node.level === 1) return delChapter(node.id)
    return delPoint(node.id)
  }).then(() => {
    selected.value = null
    proxy.$modal.msgSuccess('删除成功')
    getTree()
  }).catch(() => {})
}

getTree()
</script>

<style scoped>
.knowledge-wrap .el-card {
  min-height: 420px;
}
</style>
