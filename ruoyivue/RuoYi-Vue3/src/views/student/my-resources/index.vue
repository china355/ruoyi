<template>
  <div class="app-container">
    <el-card>
      <template #header><span>我的资源</span></template>
      <el-form :model="queryParams" :inline="true" label-width="80px">
        <el-form-item label="资源类型">
          <el-select v-model="queryParams.resourceType" placeholder="全部类型" clearable @change="handleQuery">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-empty v-if="!loading && !resourceList.length" description="暂无资源，去生成工作台生成你的第一份资源吧" />
      <ResourceCard
        v-for="item in resourceList"
        :key="item.id"
        :resource="item"
      />
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { listResources } from '@/api/ai/resource'
import ResourceCard from '@/components/ai/ResourceCard.vue'

const loading = ref(false)
const resourceList = ref([])
const total = ref(0)

const typeOptions = [
  { value: 'DOC', label: '讲解文档' },
  { value: 'MINDMAP', label: '思维导图' },
  { value: 'QUIZ', label: '练习题库' },
  { value: 'READING', label: '拓展阅读材料' },
  { value: 'SCRIPT', label: '视频/动画脚本' },
  { value: 'CODE', label: '代码实操案例' }
]

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  resourceType: ''
})

function getList() {
  loading.value = true
  const params = {
    pageNum: queryParams.pageNum,
    pageSize: queryParams.pageSize
  }
  if (queryParams.resourceType) {
    params.resourceType = queryParams.resourceType
  }
  listResources(params).then((res) => {
    resourceList.value = res.rows || []
    total.value = res.total || 0
  }).catch(() => {
    resourceList.value = []
    total.value = 0
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.resourceType = ''
  handleQuery()
}

onMounted(getList)
</script>
