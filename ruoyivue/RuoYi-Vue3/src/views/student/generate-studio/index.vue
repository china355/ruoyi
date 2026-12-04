<template>
  <div class="app-container">
    <el-card>
      <template #header><span>资源生成工作台</span></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px" class="studio-form">
        <el-form-item label="资源类型" prop="resourceType">
          <el-select v-model="form.resourceType" placeholder="请选择资源类型">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="知识点" prop="pointId">
          <el-tree-select
            v-model="form.pointId"
            :data="treeData"
            :props="treeProps"
            value-key="id"
            placeholder="请选择知识点"
            check-strictly
            clearable
          />
        </el-form-item>
        <el-form-item label="难度（1-5）" prop="difficulty">
          <el-rate v-model="form.difficulty" :max="5" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="对本次生成内容的要求，例如：多举生活中的例子" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">开始生成</el-button>
          <el-button @click="goTasks">查看生成进度</el-button>
        </el-form-item>
      </el-form>
      <div class="tip">提交后生成任务进入队列，可在"生成进度追踪"页查看状态；资源需审核通过后发布。</div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getKnowledgeTree } from '@/api/ai/knowledge'
import { generateTask } from '@/api/ai/task'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const treeData = ref([])

const typeOptions = [
  { value: 'DOC', label: '课程讲解文档' },
  { value: 'MINDMAP', label: '知识点思维导图' },
  { value: 'QUIZ', label: '练习题库' },
  { value: 'READING', label: '拓展阅读材料' },
  { value: 'SCRIPT', label: '多模态教学视频/动画脚本' },
  { value: 'CODE', label: '代码实操案例' }
]

const treeProps = {
  value: 'id',
  label: 'label',
  children: 'children'
}

const form = reactive({
  resourceType: 'DOC',
  pointId: '',
  difficulty: 3,
  remark: ''
})

const rules = {
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  pointId: [{ required: true, message: '请选择知识点', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

function goTasks() {
  router.push({ path: '/student/generate-tasks' })
}

function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) {
      return
    }
    submitting.value = true
    generateTask({
      resourceType: form.resourceType,
      pointId: form.pointId,
      difficulty: form.difficulty,
      remark: form.remark
    }).then(() => {
      ElMessage.success('已提交生成任务')
      goTasks()
    }).finally(() => {
      submitting.value = false
    })
  })
}

onMounted(() => {
  getKnowledgeTree().then((res) => {
    const data = res.data
    treeData.value = Array.isArray(data) ? data : []
  }).catch(() => {
    treeData.value = []
  })
  const pointId = route.query.pointId
  if (pointId) {
    form.pointId = pointId
  }
})
</script>

<style scoped>
.studio-form {
  max-width: 640px;
}
.tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
}
</style>
