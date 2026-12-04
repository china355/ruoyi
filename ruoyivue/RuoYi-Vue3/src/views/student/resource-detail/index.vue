<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>{{ pageTitle }}</span>
        <el-button size="small" class="header-btn" @click="goBack">返回</el-button>
      </template>
      <el-empty v-if="!loading && !resource" description="未找到该资源" />
      <div v-else-if="resource" v-loading="loading">
        <div class="resource-meta">
          <el-tag :type="tagType">{{ typeLabel }}</el-tag>
          <span v-if="resource.pointName" class="point-name">知识点：{{ resource.pointName }}</span>
          <span v-if="resource.status" class="status-text">状态：{{ resource.status }}</span>
        </div>
        <h2 class="resource-title">{{ resource.title || '未命名资源' }}</h2>

        <!-- DOC：讲解文档 -->
        <MarkdownView v-if="resource.resourceType === 'DOC'" :content="content.markdown || ''" />

        <!-- MINDMAP：思维导图 -->
        <MindmapView v-if="resource.resourceType === 'MINDMAP'" :data="content" />

        <!-- QUIZ：练习题库 -->
        <div v-if="resource.resourceType === 'QUIZ'">
          <div v-for="(question, index) in content.questions || []" :key="index" class="question-block">
            <div class="question-stem">{{ index + 1 }}. {{ question.stem }}</div>
            <div v-if="question.options" class="question-options">
              <div v-for="(option, oIndex) in question.options" :key="oIndex">{{ option }}</div>
            </div>
            <div class="question-answer">答案：{{ question.answer }}</div>
            <div v-if="question.analysis" class="question-analysis">解析：{{ question.analysis }}</div>
          </div>
          <el-empty v-if="!(content.questions || []).length" description="暂无题目数据" />
        </div>

        <!-- READING：拓展阅读 -->
        <div v-if="resource.resourceType === 'READING'">
          <el-card
            v-for="(item, index) in content.items || []"
            :key="index"
            class="reading-card"
            shadow="never"
          >
            <div class="reading-title">{{ item.title }}</div>
            <div class="reading-meta">
              <span v-if="item.source">来源：{{ item.source }}</span>
              <span v-if="item.level">难度：{{ item.level }}</span>
              <span v-if="item.minutes">预计时长：{{ item.minutes }} 分钟</span>
            </div>
            <div v-if="item.summary" class="reading-summary">{{ item.summary }}</div>
          </el-card>
          <el-empty v-if="!(content.items || []).length" description="暂无阅读材料数据" />
        </div>

        <!-- SCRIPT：视频/动画脚本 -->
        <div v-if="resource.resourceType === 'SCRIPT'">
          <div v-if="content.title" class="script-title">{{ content.title }}</div>
          <el-timeline>
            <el-timeline-item
              v-for="scene in content.scenes || []"
              :key="scene.index"
              :timestamp="'分镜 ' + scene.index + (scene.duration ? ' · ' + scene.duration : '')"
              placement="top"
            >
              <div class="scene-visual">画面：{{ scene.visual }}</div>
              <div class="scene-narration">口播：{{ scene.narration }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="!(content.scenes || []).length" description="暂无分镜数据" />
        </div>

        <!-- CODE：代码实操案例 -->
        <div v-if="resource.resourceType === 'CODE'">
          <div class="code-meta">
            <el-tag v-if="content.language" size="small">{{ content.language }}</el-tag>
          </div>
          <pre class="code-block"><code>{{ content.code || '' }}</code></pre>
          <div v-if="content.explanation" class="code-section">
            <div class="section-label">讲解</div>
            <MarkdownView :content="content.explanation" />
          </div>
          <div v-if="(content.steps || []).length" class="code-section">
            <div class="section-label">运行步骤</div>
            <ol class="step-list">
              <li v-for="(step, index) in content.steps" :key="index">{{ step }}</li>
            </ol>
          </div>
          <div v-if="content.expectedOutput" class="code-section">
            <div class="section-label">预期输出</div>
            <pre class="code-block"><code>{{ content.expectedOutput }}</code></pre>
          </div>
        </div>

        <el-divider />
        <div class="feedback-block">
          <div class="feedback-label">这份资源对你有帮助吗？</div>
          <el-rate v-model="feedback.rating" />
          <el-input
            v-model="feedback.comment"
            type="textarea"
            :rows="2"
            placeholder="写下你的反馈，帮助我们为你推荐更合适的内容"
            class="feedback-input"
          />
          <el-button type="primary" :loading="feedbackSubmitting" @click="handleFeedback">提交反馈</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getResource, feedbackResource } from '@/api/ai/resource'
import MarkdownView from '@/components/ai/MarkdownView.vue'
import MindmapView from '@/components/ai/MindmapView.vue'

const props = defineProps({
  title: {
    type: String,
    default: '资源详情'
  }
})

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const resource = ref(null)

const feedback = reactive({
  rating: 0,
  comment: ''
})
const feedbackSubmitting = ref(false)

const pageTitle = computed(() => props.title)

const TYPE_MAP = {
  DOC: { label: '讲解文档', tag: '' },
  MINDMAP: { label: '思维导图', tag: 'success' },
  QUIZ: { label: '练习题库', tag: 'warning' },
  READING: { label: '拓展阅读', tag: 'info' },
  SCRIPT: { label: '视频脚本', tag: 'danger' },
  CODE: { label: '代码案例', tag: '' }
}

const typeLabel = computed(() => {
  if (!resource.value) {
    return ''
  }
  const item = TYPE_MAP[resource.value.resourceType]
  return item ? item.label : resource.value.resourceType
})

const tagType = computed(() => {
  if (!resource.value) {
    return 'info'
  }
  const item = TYPE_MAP[resource.value.resourceType]
  return item ? item.tag : 'info'
})

const content = computed(() => {
  if (!resource.value || !resource.value.content) {
    return {}
  }
  if (typeof resource.value.content === 'object') {
    return resource.value.content
  }
  try {
    return JSON.parse(resource.value.content)
  } catch (e) {
    return { markdown: String(resource.value.content) }
  }
})

function goBack() {
  router.back()
}

function loadResource() {
  const id = route.query.id
  if (!id) {
    resource.value = null
    return
  }
  loading.value = true
  getResource(id).then((res) => {
    resource.value = res.data || null
  }).catch(() => {
    resource.value = null
  }).finally(() => {
    loading.value = false
  })
}

function handleFeedback() {
  const id = route.query.id
  if (!id) {
    return
  }
  if (!feedback.rating) {
    ElMessage.warning('请先评分')
    return
  }
  feedbackSubmitting.value = true
  feedbackResource(id, {
    rating: feedback.rating,
    comment: feedback.comment
  }).then(() => {
    ElMessage.success('反馈已提交')
    feedback.rating = 0
    feedback.comment = ''
  }).finally(() => {
    feedbackSubmitting.value = false
  })
}

onMounted(loadResource)
</script>

<style scoped>
.header-btn {
  float: right;
}
.resource-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.resource-title {
  font-size: 20px;
  margin: 0 0 16px;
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
  margin-bottom: 8px;
}
.question-options {
  line-height: 1.8;
  color: #606266;
}
.question-answer {
  margin-top: 8px;
  color: #67c23a;
}
.question-analysis {
  margin-top: 4px;
  color: #606266;
  line-height: 1.6;
}
.reading-card {
  margin-bottom: 12px;
}
.reading-title {
  font-weight: 600;
  margin-bottom: 6px;
}
.reading-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}
.reading-summary {
  font-size: 14px;
  line-height: 1.7;
  color: #606266;
}
.script-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}
.scene-visual,
.scene-narration {
  line-height: 1.7;
  margin-bottom: 4px;
}
.code-meta {
  margin-bottom: 8px;
}
.code-block {
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
  overflow-x: auto;
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-all;
}
.code-section {
  margin-top: 16px;
}
.section-label {
  font-weight: 600;
  margin-bottom: 6px;
}
.step-list {
  margin-left: 20px;
  line-height: 1.8;
}
.feedback-block {
  margin-top: 8px;
}
.feedback-label {
  font-size: 14px;
  margin-bottom: 8px;
}
.feedback-input {
  margin: 10px 0;
}
</style>
