<template>
  <div class="app-container">
    <el-card>
      <template #header><span>画像编辑</span></template>
      <el-empty v-if="!loaded" description="正在加载画像数据…" />
      <el-form v-else :model="form" label-width="120px" class="profile-form">
        <el-divider content-position="left">基础信息</el-divider>
        <el-form-item label="年级">
          <el-input v-model="form.basic.grade" placeholder="例如：大二" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="form.basic.major" placeholder="例如：计算机科学与技术" />
        </el-form-item>
        <el-form-item label="当前课程">
          <el-input v-model="form.basic.course" placeholder="例如：数据结构" />
        </el-form-item>
        <el-divider content-position="left">学科基础</el-divider>
        <el-form-item label="学科">
          <el-input v-model="form.level.subject" placeholder="例如：数据结构" />
        </el-form-item>
        <el-form-item label="自评水平（1-5）">
          <el-rate v-model="form.level.selfRated" :max="5" />
        </el-form-item>
        <el-divider content-position="left">学习目标与偏好</el-divider>
        <el-form-item label="学习目标">
          <el-input v-model="form.goal" type="textarea" :rows="2" placeholder="例如：通过期末考试，掌握树与图" />
        </el-form-item>
        <el-form-item label="学习风格偏好">
          <el-checkbox-group v-model="form.style">
            <el-checkbox label="图文" />
            <el-checkbox label="视频" />
            <el-checkbox label="刷题" />
            <el-checkbox label="代码实操" />
            <el-checkbox label="阅读" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="每天可投入（分钟）">
          <el-input-number v-model="form.timePerDay" :min="0" :max="600" />
        </el-form-item>
        <el-divider content-position="left">薄弱点与兴趣</el-divider>
        <el-form-item label="薄弱知识点">
          <el-select v-model="form.weakPoints" multiple filterable allow-create default-first-option placeholder="输入后回车添加">
            <el-option v-for="item in form.weakPoints" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="兴趣方向">
          <el-select v-model="form.interests" multiple filterable allow-create default-first-option placeholder="输入后回车添加">
            <el-option v-for="item in form.interests" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-divider content-position="left">历史行为表现（只读）</el-divider>
        <el-form-item label="练习正确率">
          <span>{{ formatRate(form.behavior.accuracy) }}</span>
        </el-form-item>
        <el-form-item label="学习完成率">
          <span>{{ formatRate(form.behavior.completion) }}</span>
        </el-form-item>
        <el-form-item label="累计学习时长（分钟）">
          <span>{{ form.behavior.totalMinutes || 0 }}</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          <el-button @click="goBoard">返回看板</el-button>
        </el-form-item>
      </el-form>
      <div v-if="version !== null" class="version-tip">当前画像版本：v{{ version }}</div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyProfile, updateMyProfile } from '@/api/ai/profile'

const router = useRouter()
const loaded = ref(false)
const saving = ref(false)
const version = ref(null)

const form = reactive({
  basic: { grade: '', major: '', course: '' },
  level: { subject: '', selfRated: 3 },
  goal: '',
  style: [],
  timePerDay: 30,
  weakPoints: [],
  interests: [],
  behavior: { accuracy: 0, completion: 0, totalMinutes: 0 }
})

function formatRate(value) {
  if (value === null || value === undefined) {
    return '--'
  }
  return Math.round(value * 100) + '%'
}

function applyProfile(data) {
  if (!data) {
    return
  }
  if (data.basic) {
    Object.assign(form.basic, data.basic)
  }
  if (data.level) {
    Object.assign(form.level, data.level)
  }
  if (data.goal !== undefined) {
    form.goal = data.goal
  }
  if (Array.isArray(data.style)) {
    form.style = data.style.slice()
  }
  if (data.timePerDay !== undefined) {
    form.timePerDay = data.timePerDay
  }
  if (Array.isArray(data.weakPoints)) {
    form.weakPoints = data.weakPoints.slice()
  }
  if (Array.isArray(data.interests)) {
    form.interests = data.interests.slice()
  }
  if (data.behavior) {
    Object.assign(form.behavior, data.behavior)
  }
  if (data.version !== undefined) {
    version.value = data.version
  }
}

function goBoard() {
  router.push({ path: '/student/profile-board' })
}

function handleSave() {
  saving.value = true
  updateMyProfile(form).then((res) => {
    const data = res.data || {}
    if (data.version !== undefined) {
      version.value = data.version
    }
    ElMessage.success('画像已保存')
  }).finally(() => {
    saving.value = false
  })
}

onMounted(() => {
  getMyProfile().then((res) => {
    applyProfile(res.data)
    loaded.value = true
  }).catch(() => {
    loaded.value = true
  })
})
</script>

<style scoped>
.profile-form {
  max-width: 720px;
}
.version-tip {
  font-size: 13px;
  color: #909399;
  margin-top: 8px;
}
</style>
