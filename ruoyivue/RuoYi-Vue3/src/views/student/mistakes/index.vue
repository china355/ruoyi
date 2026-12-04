<template>
  <div class="app-container">
    <el-card>
      <template #header><span>错题本</span></template>
      <el-form :model="queryParams" :inline="true" label-width="80px">
        <el-form-item label="知识点">
          <el-tree-select
            v-model="queryParams.pointId"
            :data="treeData"
            :props="treeProps"
            value-key="id"
            placeholder="全部知识点"
            check-strictly
            clearable
            @change="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="mistakeList">
        <el-table-column label="题干" prop="stem" align="left" :show-overflow-tooltip="true" />
        <el-table-column label="知识点" prop="pointName" width="150" align="center" />
        <el-table-column label="题型" prop="type" width="100" align="center">
          <template #default="scope">{{ typeLabel(scope.row.type) }}</template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="110" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'MASTERED' ? 'success' : 'warning'" size="small">
              {{ scope.row.status === 'MASTERED' ? '已掌握' : '待重练' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="记录时间" prop="createTime" width="170" align="center" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleRetry(scope.row)">重练</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !mistakeList.length" description="暂无错题，继续保持" />
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <el-dialog title="错题重练" v-model="retryOpen" width="600px" append-to-body>
      <div v-if="retryQuestion">
        <div class="retry-stem">{{ retryQuestion.stem }}</div>
        <div v-if="retryQuestion.options" class="retry-options">
          <div v-for="(option, index) in retryQuestion.options" :key="index">{{ option }}</div>
        </div>
        <el-input
          v-model="retryAnswer"
          type="textarea"
          :rows="3"
          placeholder="写下你的答案，自行对照检查"
          class="retry-input"
        />
        <div class="tip">重练题目不含答案与判分，请结合解析自行检查；完成后可关闭本窗口。</div>
      </div>
      <el-empty v-else description="暂无重练题目" />
      <template #footer>
        <el-button @click="retryOpen = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { listMistakes, retryMistake } from '@/api/ai/practice'
import { getKnowledgeTree } from '@/api/ai/knowledge'

const loading = ref(false)
const mistakeList = ref([])
const total = ref(0)
const treeData = ref([])
const retryOpen = ref(false)
const retryQuestion = ref(null)
const retryAnswer = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  pointId: ''
})

const treeProps = {
  value: 'id',
  label: 'label',
  children: 'children'
}

function typeLabel(type) {
  if (type === 'choice') {
    return '选择题'
  }
  if (type === 'fill') {
    return '填空题'
  }
  if (type === 'qa') {
    return '简答题'
  }
  return type || '--'
}

function getList() {
  loading.value = true
  const params = {
    pageNum: queryParams.pageNum,
    pageSize: queryParams.pageSize
  }
  if (queryParams.pointId) {
    params.pointId = queryParams.pointId
  }
  listMistakes(params).then((res) => {
    mistakeList.value = res.rows || []
    total.value = res.total || 0
  }).catch(() => {
    mistakeList.value = []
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
  queryParams.pointId = ''
  handleQuery()
}

function handleRetry(row) {
  const mistakeId = row.id || row.mistakeId
  if (!mistakeId) {
    return
  }
  retryMistake(mistakeId).then((res) => {
    const data = res.data || {}
    const questions = data.questions || data.question ? (data.questions || [data.question]) : []
    retryQuestion.value = questions.length ? questions[0] : data
    retryAnswer.value = ''
    retryOpen.value = true
  })
}

onMounted(() => {
  getList()
  getKnowledgeTree().then((res) => {
    const data = res.data
    treeData.value = Array.isArray(data) ? data : []
  }).catch(() => {
    treeData.value = []
  })
})
</script>

<style scoped>
.retry-stem {
  font-weight: 600;
  line-height: 1.6;
  margin-bottom: 10px;
}
.retry-options {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 10px;
}
.retry-input {
  margin-bottom: 8px;
}
.tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
}
</style>
