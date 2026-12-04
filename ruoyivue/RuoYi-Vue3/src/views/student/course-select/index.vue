<template>
  <div class="app-container">
    <el-card>
      <template #header><span>课程与知识点选择</span></template>
      <el-empty v-if="!treeData.length && loaded" description="暂无课程数据，请联系管理员维护知识库" />
      <el-tree
        v-else
        ref="treeRef"
        :data="treeData"
        :props="treeProps"
        show-checkbox
        node-key="id"
        default-expand-all
        highlight-current
      />
      <div class="action-row">
        <el-button type="primary" :disabled="!hasSelection" @click="handleGeneratePath">生成学习路径</el-button>
        <el-button :disabled="!hasSelection" @click="handleGenerateResource">去生成资源</el-button>
      </div>
      <div class="tip">勾选知识点后，可生成学习路径，或跳转到资源生成工作台按知识点生成资源。</div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getKnowledgeTree } from '@/api/ai/knowledge'
import { generatePath } from '@/api/ai/path'

const router = useRouter()
const treeRef = ref(null)
const treeData = ref([])
const loaded = ref(false)

const treeProps = {
  label: 'label',
  children: 'children'
}

const hasSelection = computed(() => {
  if (!treeRef.value) {
    return false
  }
  return treeRef.value.getCheckedKeys().length > 0
})

function handleGeneratePath() {
  const pointIds = treeRef.value.getCheckedKeys()
  if (!pointIds.length) {
    ElMessage.warning('请先勾选知识点')
    return
  }
  generatePath({ pointIds: pointIds }).then(() => {
    ElMessage.success('学习路径已生成')
    router.push({ path: '/student/learning-path' })
  })
}

function handleGenerateResource() {
  const pointIds = treeRef.value.getCheckedKeys()
  if (!pointIds.length) {
    ElMessage.warning('请先勾选知识点')
    return
  }
  router.push({ path: '/student/generate-studio', query: { pointId: String(pointIds[0]) } })
}

onMounted(() => {
  getKnowledgeTree().then((res) => {
    const data = res.data
    treeData.value = Array.isArray(data) ? data : []
    loaded.value = true
  }).catch(() => {
    loaded.value = true
  })
})
</script>

<style scoped>
.action-row {
  margin-top: 16px;
}
.tip {
  font-size: 13px;
  color: #909399;
  margin-top: 10px;
  line-height: 1.6;
}
</style>
