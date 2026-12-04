<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>为你推荐</span>
        <el-button size="small" class="header-btn" @click="loadRecommend">刷新</el-button>
      </template>
      <el-empty v-if="!loading && !recommendList.length" description="暂无推荐资源，先完善画像或生成学习资源吧" />
      <div v-loading="loading">
        <ResourceCard
          v-for="item in recommendList"
          :key="item.resourceId"
          :resource="item"
        />
      </div>
      <div class="tip">推荐按你的学习画像与学习路径生成，每条推荐都附带推荐理由。</div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getRecommend } from '@/api/ai/path'
import ResourceCard from '@/components/ai/ResourceCard.vue'

const loading = ref(false)
const recommendList = ref([])

function loadRecommend() {
  loading.value = true
  getRecommend().then((res) => {
    const data = res.data
    recommendList.value = Array.isArray(data) ? data : (data && data.rows ? data.rows : [])
  }).catch(() => {
    recommendList.value = []
  }).finally(() => {
    loading.value = false
  })
}

onMounted(loadRecommend)
</script>

<style scoped>
.header-btn {
  float: right;
}
.tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  margin-top: 8px;
}
</style>
