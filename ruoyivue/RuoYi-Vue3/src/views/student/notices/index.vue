<template>
  <div class="app-container">
    <el-card>
      <template #header><span>消息通知</span></template>
      <el-empty v-if="!loading && !noticeList.length" description="暂无消息通知" />
      <div v-loading="loading">
        <div
          v-for="notice in noticeList"
          :key="notice.noticeId"
          class="notice-item"
          @click="handleView(notice)"
        >
          <div class="notice-title">{{ notice.noticeTitle }}</div>
          <div class="notice-meta">
            <el-tag size="small" type="info">{{ noticeTypeLabel(notice.noticeType) }}</el-tag>
            <span>{{ notice.createTime }}</span>
          </div>
        </div>
      </div>
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <el-dialog :title="currentNotice.noticeTitle" v-model="open" width="600px" append-to-body>
      <div class="notice-content">{{ currentNotice.noticeContent }}</div>
      <template #footer>
        <el-button @click="open = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { listNotice, getNotice } from '@/api/system/notice'

const loading = ref(false)
const noticeList = ref([])
const total = ref(0)
const open = ref(false)
const currentNotice = ref({})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

function noticeTypeLabel(type) {
  if (type === '1') {
    return '通知'
  }
  if (type === '2') {
    return '公告'
  }
  return type || '通知'
}

function getList() {
  loading.value = true
  listNotice(queryParams).then((res) => {
    noticeList.value = res.rows || []
    total.value = res.total || 0
  }).catch(() => {
    noticeList.value = []
    total.value = 0
  }).finally(() => {
    loading.value = false
  })
}

function handleView(notice) {
  getNotice(notice.noticeId).then((res) => {
    currentNotice.value = res.data || notice
    open.value = true
  }).catch(() => {
    currentNotice.value = notice
    open.value = true
  })
}

onMounted(getList)
</script>

<style scoped>
.notice-item {
  padding: 12px 4px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}
.notice-item:hover {
  background: #f5f7fa;
}
.notice-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 6px;
}
.notice-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #909399;
}
.notice-content {
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
