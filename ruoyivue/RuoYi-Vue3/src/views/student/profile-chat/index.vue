<template>
  <div class="app-container chat-page">
    <el-card class="chat-card">
      <template #header>
        <span>对话画像采集</span>
        <el-button type="primary" size="small" class="header-btn" @click="goBoard">查看画像看板</el-button>
      </template>
      <div class="message-list" ref="listRef">
        <el-empty v-if="!messages.length" description="和我聊聊你的学习情况，我来帮你建立学习画像" />
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-row', msg.role === 'user' ? 'message-user' : 'message-assistant']"
        >
          <div class="bubble">
            <div class="bubble-text">{{ msg.content }}</div>
            <div v-if="msg.delta" class="bubble-delta">
              <el-divider content-position="left">本次画像更新</el-divider>
              <div v-for="(value, key) in msg.delta" :key="key" class="delta-line">
                <span class="delta-key">{{ key }}：</span>
                <span>{{ formatDeltaValue(value) }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-if="sending" class="message-row message-assistant">
          <div class="bubble"><div class="bubble-text">正在思考，请稍候…</div></div>
        </div>
      </div>
      <div class="input-row">
        <el-input
          v-model="input"
          type="textarea"
          :rows="2"
          placeholder="例如：我是大二学生，正在学数据结构，红黑树总学不会，每天能学 30 分钟"
          @keydown.enter="handleEnter"
        />
        <el-button type="primary" :loading="sending" :disabled="!input.trim()" @click="handleSend">发送</el-button>
      </div>
      <div class="input-tip">Enter 发送，Shift + Enter 换行；对话结束后可到画像看板确认画像内容。</div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { chatProfile } from '@/api/ai/profile'

const router = useRouter()
const messages = ref([])
const input = ref('')
const sending = ref(false)
const listRef = ref(null)

function formatDeltaValue(value) {
  if (value === null || value === undefined) {
    return ''
  }
  if (typeof value === 'object') {
    return JSON.stringify(value)
  }
  return String(value)
}

function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

function goBoard() {
  router.push({ path: '/student/profile-board' })
}

function handleEnter(e) {
  if (e.shiftKey) {
    return
  }
  e.preventDefault()
  handleSend()
}

function handleSend() {
  const text = input.value.trim()
  if (!text || sending.value) {
    return
  }
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  sending.value = true
  scrollToBottom()
  chatProfile({ message: text }).then((res) => {
    const data = res.data || {}
    const item = { role: 'assistant', content: data.reply || '' }
    if (data.profileDelta && Object.keys(data.profileDelta).length) {
      item.delta = data.profileDelta
    }
    messages.value.push(item)
    if (data.finished) {
      ElMessage.success('画像采集完成，可以去画像看板查看')
    }
    scrollToBottom()
  }).catch(() => {
    messages.value.push({ role: 'assistant', content: '对话请求失败，请稍后重试。' })
    scrollToBottom()
  }).finally(() => {
    sending.value = false
  })
}
</script>

<style scoped>
.chat-page {
  height: calc(100vh - 120px);
}
.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.chat-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.header-btn {
  float: right;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 4px;
}
.message-row {
  display: flex;
  margin-bottom: 12px;
}
.message-user {
  justify-content: flex-end;
}
.bubble {
  max-width: 75%;
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
.message-user .bubble {
  background: #409eff;
  color: #fff;
}
.message-assistant .bubble {
  background: #f5f7fa;
}
.bubble-text {
  white-space: pre-wrap;
}
.delta-line {
  font-size: 13px;
  margin-top: 4px;
}
.delta-key {
  color: #909399;
}
.input-row {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  margin-top: 12px;
}
.input-row .el-textarea {
  flex: 1;
}
.input-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}
</style>
