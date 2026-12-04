<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <span>{{ isEdit ? '修改题目' : '新增题目' }}</span>
        <el-button link type="primary" style="float: right" @click="goBack">返回题库</el-button>
      </template>
      <el-form :model="form" :rules="rules" ref="questionRef" label-width="100px" style="max-width: 720px" v-loading="loading">
        <el-form-item label="知识点" prop="pointId">
          <el-select v-model="form.pointId" placeholder="请选择知识点" clearable style="width: 100%">
            <el-option v-for="item in pointOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-select v-model="form.type" placeholder="请选择题型" style="width: 100%" @change="handleTypeChange">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度" prop="difficulty">
          <el-input-number v-model="form.difficulty" :min="1" :max="5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="题干" prop="stem">
          <el-input v-model="form.stem" type="textarea" :rows="3" placeholder="请输入题干" />
        </el-form-item>
        <el-form-item v-if="form.type === 'choice'" label="选项" prop="options">
          <div v-for="(option, index) in form.options" :key="index" class="option-row">
            <el-radio v-model="answerIndex" :value="index">{{ optionLetter(index) }}</el-radio>
            <el-input v-model="form.options[index]" :placeholder="'选项 ' + optionLetter(index)" style="width: 420px" />
            <el-button link type="danger" icon="Delete" :disabled="form.options.length <= 2" @click="removeOption(index)" />
          </div>
          <el-button type="primary" plain icon="Plus" @click="addOption">添加选项</el-button>
          <div class="form-tip">勾选的选项为正确答案</div>
        </el-form-item>
        <el-form-item v-else label="答案" prop="answer">
          <el-input v-model="form.answer" type="textarea" :rows="3" placeholder="请输入答案" />
        </el-form-item>
        <el-form-item label="解析" prop="analysis">
          <el-input v-model="form.analysis" type="textarea" :rows="3" placeholder="请输入题目解析" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" v-hasPermi="['ai:question:edit']">保 存</el-button>
          <el-button @click="goBack">取 消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="AiQuestionEdit">
import { getQuestion, addQuestion, updateQuestion, listKnowledgeTree } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()
const router = useRouter()
const route = useRoute()

const loading = ref(false)
const pointOptions = ref([])
const answerIndex = ref(0)
const isEdit = computed(() => route.query.id !== undefined)

const typeOptions = ref([
  { value: 'choice', label: '选择题' },
  { value: 'fill', label: '填空题' },
  { value: 'qa', label: '简答题' }
])

const data = reactive({
  form: {
    type: 'choice',
    difficulty: 2,
    options: ['', '']
  },
  rules: {
    pointId: [{ required: true, message: '知识点不能为空', trigger: 'change' }],
    type: [{ required: true, message: '题型不能为空', trigger: 'change' }],
    stem: [{ required: true, message: '题干不能为空', trigger: 'blur' }],
    answer: [{ validator: (rule, value, callback) => {
      if (form.value.type === 'choice') return callback()
      if (!value) return callback(new Error('答案不能为空'))
      return callback()
    }, trigger: 'blur' }],
    analysis: [{ required: true, message: '解析不能为空', trigger: 'blur' }]
  }
})

const { form, rules } = toRefs(data)

function optionLetter(index) {
  return String.fromCharCode(65 + index)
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

function parseOptions(row) {
  let options = row.options
  if (typeof options === 'string') {
    try {
      options = JSON.parse(options)
    } catch (e) {
      options = []
    }
  }
  if (!Array.isArray(options) || options.length === 0) {
    const raw = row.optionsJson
    if (typeof raw === 'string') {
      try {
        options = JSON.parse(raw)
      } catch (e) {
        options = []
      }
    }
  }
  return Array.isArray(options) && options.length ? options : ['', '']
}

function loadQuestion(id) {
  loading.value = true
  getQuestion(id).then(response => {
    const row = response.data || {}
    form.value = { ...row, options: parseOptions(row) }
    if (form.value.type === 'choice') {
      const idx = form.value.options.findIndex(opt => opt === form.value.answer)
      answerIndex.value = form.value.answer && /^[A-Z]$/.test(form.value.answer)
        ? form.value.answer.charCodeAt(0) - 65
        : (idx >= 0 ? idx : 0)
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function handleTypeChange() {
  if (form.value.type === 'choice' && (!Array.isArray(form.value.options) || form.value.options.length === 0)) {
    form.value.options = ['', '']
  }
}

function addOption() {
  form.value.options.push('')
}

function removeOption(index) {
  form.value.options.splice(index, 1)
  if (answerIndex.value >= form.value.options.length) {
    answerIndex.value = form.value.options.length - 1
  }
}

function buildPayload() {
  const payload = { ...form.value }
  if (payload.type === 'choice') {
    payload.answer = optionLetter(answerIndex.value)
    payload.options = payload.options.filter(opt => opt !== '')
    payload.optionsJson = JSON.stringify(payload.options)
  } else {
    payload.options = []
    payload.optionsJson = '[]'
  }
  return payload
}

function submitForm() {
  proxy.$refs['questionRef'].validate(valid => {
    if (valid) {
      const payload = buildPayload()
      if (payload.id !== undefined) {
        updateQuestion(payload).then(() => {
          proxy.$modal.msgSuccess('修改成功')
          goBack()
        })
      } else {
        addQuestion(payload).then(() => {
          proxy.$modal.msgSuccess('新增成功')
          goBack()
        })
      }
    }
  })
}

function goBack() {
  router.push({ path: '/ai/question-bank' })
}

getPointOptions()
if (isEdit.value) {
  loadQuestion(route.query.id)
}
</script>

<style scoped>
.option-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
