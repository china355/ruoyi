<template>
  <div class="app-container chat-page">
    <el-row :gutter="16" class="chat-layout">
      <el-col :span="6">
        <el-card class="session-card">
          <template #header>
            <span>会话</span>
            <el-button size="small" type="primary" class="header-btn" @click="handleNewSession">新会话</el-button>
          </template>
          <el-empty v-if="!sessions.length" description="暂无会话" />
          <div
            v-for="session in sessions"
            :key="session.id || session.sessionId"
            :class="['session-item', currentSessionId === (session.id || session.sessionId) ? 'session-active' : '']"
            @click="handleSelectSession(session)"
          >
            {{ session.title || '未命名会话' }}
          </div>
        </el-card>
      </el-col>
      <el-col :span="18">
        <el-card class="chat-card">
          <template #header><span>智能辅导问答</span></template>
          <div class="message-list" ref="listRef">
            <el-empty v-if="!messages.length" description="向我提问吧，我会结合你的学习画像与知识库回答" />
            <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message-row', msg.role === 'user' ? 'message-user' : 'message-assistant']"
            >
              <div class="bubble">
                <template v-if="msg.role === 'assistant'">
                  <template v-for="(segment, sIndex) in parseSegments(msg.content)" :key="sIndex">
                    <MarkdownView v-if="segment.type === 'text'" :content="segment.content" />
                    <div v-else-if="segment.type === 'card'" class="card-slot">
                      <ResourceCard v-if="cardResources[segment.id]" :resource="cardResources[segment.id]" />
                      <el-skeleton v-else :rows="2" animated />
                    </div>
                  </template>
                </template>
                <div v-else class="bubble-text">{{ msg.content }}</div>
              </div>
            </div>
            <div v-if="streaming" class="message-row message-assistant">
              <div class="bubble"><div class="bubble-text">正在输入…</div></div>
            </div>
          </div>
          <div class="input-row">
            <el-input
              v-model="input"
              type="textarea"
              :rows="2"
              placeholder="输入你的问题，例如：红黑树和 AVL 树有什么区别？"
              @keyup.enter.ctrl="handleSend"
            />
            <el-button type="primary" :disabled="!input.trim() || streaming" @click="handleSend">发送</el-button>
            <el-button v-if="streaming" type="danger" @click="handleStop">停止</el-button>
          </div>
          <div class="input-tip">按 Ctrl + Enter 发送；回答中的资源卡片可点击查看详情。</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { nextTick, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getChatSessions, getChatSession, streamChat } from '@/api/ai/chat'
import { getResource } from '@/api/ai/resource'
import MarkdownView from '@/components/ai/MarkdownView.vue'
import ResourceCard from '@/components/ai/ResourceCard.vue'

const messages = ref([])
const sessions = ref([])
const currentSessionId = ref('')
const input = ref('')
const streaming = ref(false)
const listRef = ref(null)
const cardResources = reactive({})
const loadedCardIds = new Set()
let abortStream = null

function parseSegments(text) {
  const segments = []
  if (!text) {
    return segments
  }
  const pattern = /\[\[CARD:([^\]]+)\]\]/g
  let lastIndex = 0
  let match = null
  while ((match = pattern.exec(text)) !== null) {
    if (match.index > lastIndex) {
      segments.push({ type: 'text', content: text.slice(lastIndex, match.index) })
    }
    const cardId = match[1].trim()
    segments.push({ type: 'card', id: cardId })
    loadCardResource(cardId)
    lastIndex = match.index + match[0].length
  }
  if (lastIndex < text.length) {
    segments.push({ type: 'text', content: text.slice(lastIndex) })
  }
  if (!segments.length) {
    segments.push({ type: 'text', content: text })
  }
  return segments
}

function loadCardResource(cardId) {
  if (!cardId || loadedCardIds.has(cardId)) {
    return
  }
  loadedCardIds.add(cardId)
  getResource(cardId).then((res) => {
    const data = res.data || {}
    cardResources[cardId] = {
      id: cardId,
      resourceId: cardId,
      resourceType: data.resourceType,
      title: data.title,
      pointName: data.pointName
    }
  }).catch(() => {
    loadedCardIds.delete(cardId)
  })
}

function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

function handleNewSession() {
  currentSessionId.value = 'session-' + Date.now()
  messages.value = []
}

function handleSelectSession(session) {
  const sessionId = session.id || session.sessionId
  currentSessionId.value = String(sessionId)
  getChatSession(sessionId).then((res) => {
    const data = res.data
    messages.value = Array.isArray(data) ? data : (data && data.messages ? data.messages : [])
    scrollToBottom()
  }).catch(() => {
    messages.value = []
  })
}

function handleStop() {
  if (abortStream) {
    abortStream()
    abortStream = null
  }
  streaming.value = false
}

function handleSend() {
  const text = input.value.trim()
  if (!text || streaming.value) {
    return
  }
  if (!currentSessionId.value) {
    currentSessionId.value = 'session-' + Date.now()
  }
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  const assistantMessage = { role: 'assistant', content: '' }
  messages.value.push(assistantMessage)
  streaming.value = true
  scrollToBottom()
  abortStream = streamChat(
    { message: text, sessionId: currentSessionId.value },
    (delta) => {
      assistantMessage.content += delta
      scrollToBottom()
    },
    () => {
      streaming.value = false
      abortStream = null
      loadSessions()
    },
    () => {
      streaming.value = false
      abortStream = null
      ElMessage.error('辅导服务连接异常，请稍后重试')
    }
  )
}

function loadSessions() {
  getChatSessions().then((res) => {
    const data = res.data
    sessions.value = Array.isArray(data) ? data : (data && data.rows ? data.rows : [])
  }).catch(() => {
    sessions.value = []
  })
}

loadSessions()
</script>

<style scoped>
.chat-page {
  height: calc(100vh - 120px);
}
.chat-layout {
  height: 100%;
}
.session-card,
.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.session-card :deep(.el-card__body),
.chat-card :deep(.el-card__body) {
  flex: 1;
  overflow-y: auto;
}
.header-btn {
  float: right;
}
.session-item {
  padding: 10px 8px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.session-item:hover {
  background: #f5f7fa;
}
.session-active {
  background: #ecf5ff;
  color: #409eff;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 4px;
}
.chat-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.message-row {
  display: flex;
  margin-bottom: 12px;
}
.message-user {
  justify-content: flex-end;
}
.bubble {
  max-width: 85%;
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.7;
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
.card-slot {
  margin: 8px 0;
}
.card-slot .resource-card {
  margin-bottom: 0;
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
