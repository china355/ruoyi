<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>测试结果与解析</span>
        <el-button size="small" class="header-btn" @click="goPractice">再练一次</el-button>
      </template>
      <el-empty v-if="!result" description="暂无本次测试结果，请先完成一次练习测试" />
      <div v-else>
        <div class="score-block">
          <span class="score-text">得分：{{ result.score }} / {{ result.total }}</span>
          <el-progress :percentage="scorePercent" class="score-progress" />
        </div>
        <el-divider />
        <div v-for="(detail, index) in result.details || []" :key="detail.questionId || index" class="detail-block">
          <div class="detail-head">
            <span>第 {{ index + 1 }} 题</span>
            <el-tag :type="detail.correct ? 'success' : 'danger'" size="small">
              {{ detail.correct ? '回答正确' : '回答错误' }}
            </el-tag>
          </div>
          <div class="detail-line">你的答案：{{ detail.answer || '未作答' }}</div>
          <div v-if="detail.analysis" class="detail-line">解析：{{ detail.analysis }}</div>
        </div>
        <el-empty v-if="!(result.details || []).length" description="暂无逐题解析" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const result = ref(null)

const scorePercent = computed(() => {
  if (!result.value || !result.value.total) {
    return 0
  }
  return Math.round((result.value.score / result.value.total) * 100)
})

function goPractice() {
  router.push({ path: '/student/practice' })
}

onMounted(() => {
  try {
    const raw = sessionStorage.getItem('practiceResult')
    if (!raw) {
      return
    }
    const parsed = JSON.parse(raw)
    const paperId = route.query.paperId
    if (paperId && String(parsed.paperId) !== String(paperId)) {
      return
    }
    result.value = parsed
  } catch (e) {
    result.value = null
  }
})
</script>

<style scoped>
.header-btn {
  float: right;
}
.score-block {
  margin-bottom: 8px;
}
.score-text {
  font-size: 20px;
  font-weight: 600;
}
.score-progress {
  margin-top: 10px;
  max-width: 480px;
}
.detail-block {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 14px;
  margin-bottom: 12px;
}
.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  margin-bottom: 8px;
}
.detail-line {
  line-height: 1.7;
  color: #606266;
  margin-top: 4px;
}
</style>
