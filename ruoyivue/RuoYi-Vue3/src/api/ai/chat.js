import { getToken } from '@/utils/auth'

// 会话列表
import request from '@/utils/request'

export function getChatSessions() {
  return request({
    url: '/ai/chat/sessions',
    method: 'get'
  })
}

// 会话历史消息
export function getChatSession(sessionId) {
  return request({
    url: '/ai/chat/session/' + sessionId,
    method: 'get'
  })
}

/**
 * SSE 流式问答：POST /ai/chat/sse，逐段 data: {"delta":"..."}，以 data: [DONE] 结束。
 * onDelta(deltaText) 逐段回调；返回取消函数（调用后中止请求）。
 */
export function streamChat(data, onDelta, onDone, onError, signal) {
  const controller = new AbortController()
  const abort = () => controller.abort()
  const effectiveSignal = signal || controller.signal
  fetch(import.meta.env.VITE_APP_BASE_API + '/ai/chat/sse', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=utf-8',
      'Authorization': 'Bearer ' + getToken()
    },
    body: JSON.stringify(data),
    signal: effectiveSignal
  }).then(async (response) => {
    if (!response.ok || !response.body) {
      throw new Error('辅导服务连接异常')
    }
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        break
      }
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      for (const line of lines) {
        const text = line.trim()
        if (!text.startsWith('data:')) {
          continue
        }
        const payload = text.slice(5).trim()
        if (payload === '[DONE]') {
          onDone && onDone()
          return
        }
        try {
          const parsed = JSON.parse(payload)
          if (parsed.delta) {
            onDelta && onDelta(parsed.delta)
          }
        } catch (e) {
          // 非 JSON 行直接当增量文本处理
          onDelta && onDelta(payload)
        }
      }
    }
    onDone && onDone()
  }).catch((error) => {
    if (error && error.name === 'AbortError') {
      return
    }
    onError && onError(error)
  })
  return abort
}
