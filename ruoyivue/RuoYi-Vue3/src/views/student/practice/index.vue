<template>
  <div class="app-container">
    <el-card>
      <template #header><span>练习测试</span></template>
      <div v-if="!paper">
        <el-form :model="form" label-width="110px" class="practice-form">
          <el-form-item label="知识点">
            <el-tree-select
              v-model="form.pointIds"
              :data="treeData"
              :props="treeProps"
              value-key="id"
              placeholder="请选择知识点（可多选）"
              multiple
              check-strictly
              clearable
            />
          </el-form-item>
          <el-form-item label="题目数量">
            <el-input-number v-model="form.count" :min="1" :max="20" />
          </el-form-item>
          <el-form-item label="难度（1-5）">
            <el-rate v-model="form.difficulty" :max="5" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="generating" @click="handleGenerate">开始组卷</el-button>
          </el-form-item>
        </el-form>
        <div class="tip">组卷后题目不含答案，交卷后统一判分并给出解析。</div>
      </div>
      <div v-else>
        <div v-for="(question, index) in paper.questions || []" :key="question.questionId" class="question-block">
          <div class="question-stem">{{ index + 1 }}. {{ question.stem }}</div>
          <div v-if="question.type === 'choice' && question.options" class="question-body">
            <el-radio-group v-model="answers[question.questionId]">
              <el-radio v-for="(option, oIndex) in question.options" :key="oIndex" :label="option" class="option-radio">
                {{ option }}
              </el-radio>
            </el-radio-group>
          </div>
          <div v-else-if="question.type === 'fill'" class="question-body">
            <el-input v-model="answers[question.questionId]" placeholder="请输入答案" />
          </div>
          <div v-else class="question-body">
            <el-input v-model="answers[question.questionId]" type="textarea" :rows="3" placeholder="请输入你的回答" />
          </div>
        </div>
        <el-empty v-if="!(paper.questions || []).length" description="本次组卷没有题目" />
        <div class="action-row">
          <el-button type="primary" :loading="submitting" @click="handleSubmit">交卷</el-button>
          <el-button @click="handleReset">重新组卷</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getKnowledgeTree } from '@/api/ai/knowledge'
import { generatePaper, submitPaper } from '@/api/ai/practice'

const router = useRouter()
const treeData = ref([])
const generating = ref(false)
const submitting = ref(false)
const paper = ref(null)
const answers = reactive({})

const form = reactive({
  pointIds: [],
  count: 5,
  difficulty: 3
})

const treeProps = {
  value: 'id',
  label: 'label',
  children: 'children'
}

function handleGenerate() {
  if (!form.pointIds.length) {
    ElMessage.warning('请先选择知识点')
    return
  }
  generating.value = true
  generatePaper({
    pointIds: form.pointIds,
    count: form.count,
    difficulty: form.difficulty
  }).then((res) => {
    paper.value = res.data || null
    Object.keys(answers).forEach((key) => {
      delete answers[key]
    })
  }).finally(() => {
    generating.value = false
  })
}

function handleSubmit() {
  if (!paper.value) {
    return
  }
  const answerList = (paper.value.questions || []).map((question) => {
    return {
      questionId: question.questionId,
      answer: answers[question.questionId] || ''
    }
  })
  submitting.value = true
  submitPaper({
    paperId: paper.value.paperId,
    answers: answerList
  }).then((res) => {
    const data = res.data || {}
    try {
      sessionStorage.setItem('practiceResult', JSON.stringify({
        paperId: paper.value.paperId,
        score: data.score,
        total: data.total,
        details: data.details || []
      }))
    } catch (e) {
      // 存储失败时仍跳转，结果页显示空状态
    }
    router.push({ path: '/student/practice-result', query: { paperId: String(paper.value.paperId) } })
  }).finally(() => {
    submitting.value = false
  })
}

function handleReset() {
  paper.value = null
}

onMounted(() => {
  getKnowledgeTree().then((res) => {
    const data = res.data
    treeData.value = Array.isArray(data) ? data : []
  }).catch(() => {
    treeData.value = []
  })
})
</script>

<style scoped>
.practice-form {
  max-width: 640px;
}
.tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
}
.question-block {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 14px;
  margin-bottom: 12px;
}
.question-stem {
  font-weight: 600;
  line-height: 1.6;
  margin-bottom: 10px;
}
.option-radio {
  display: block;
  margin-bottom: 8px;
  line-height: 1.6;
  white-space: normal;
  height: auto;
}
.action-row {
  margin-top: 8px;
}
</style>
