<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>画像看板</span>
        <span class="header-actions">
          <el-button size="small" @click="go('/student/profile-edit')">编辑画像</el-button>
          <el-button size="small" type="primary" @click="go('/student/profile-chat')">继续对话完善</el-button>
        </span>
      </template>
      <el-empty v-if="!board" description="暂无画像数据，请先进行对话画像采集" />
      <div v-else>
        <div class="board-meta">
          <span>画像版本：v{{ board.version }}</span>
          <span v-if="board.updatedTime">更新时间：{{ board.updatedTime }}</span>
        </div>
        <el-row :gutter="16">
          <el-col :span="12">
            <ProfileRadar :dimensions="board.dimensions || []" />
          </el-col>
          <el-col :span="12">
            <div v-for="item in board.dimensions" :key="item.key" class="dimension-row">
              <div class="dimension-head">
                <span class="dimension-label">{{ item.label }}</span>
                <span class="dimension-score">{{ item.score }} 分</span>
              </div>
              <el-progress :percentage="item.score" :show-text="false" />
              <div v-if="item.desc" class="dimension-desc">{{ item.desc }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getProfileBoard } from '@/api/ai/profile'
import ProfileRadar from '@/components/ai/ProfileRadar.vue'

const router = useRouter()
const board = ref(null)

function go(path) {
  router.push({ path: path })
}

onMounted(() => {
  getProfileBoard().then((res) => {
    board.value = res.data || null
  }).catch(() => {
    board.value = null
  })
})
</script>

<style scoped>
.header-actions {
  float: right;
}
.board-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 16px;
}
.dimension-row {
  margin-bottom: 18px;
}
.dimension-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 14px;
}
.dimension-score {
  color: #409eff;
  font-weight: 600;
}
.dimension-desc {
  font-size: 13px;
  color: #606266;
  margin-top: 4px;
  line-height: 1.6;
}
</style>
