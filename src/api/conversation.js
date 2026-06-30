import api from './index'

// 对话管理 API
export const conversationApi = {
  // 获取对话列表
  getList: (params) => api.get('/conversation/list', { params }),

  // 创建新对话
  create: (data) => api.post('/conversation/create', data),

  // 获取对话详情
  getById: (id) => api.get(`/conversation/${id}`),

  // 更新对话（标题等）
  update: (id, data) => api.put(`/conversation/${id}`, data),

  // 删除对话
  delete: (id) => api.delete(`/conversation/${id}`),

  // 获取消息列表
  getMessageList: (id, params) => api.get(`/conversation/${id}/message`, { params }),

  // 发送消息（同步返回）
  sendMessage: (id, data) => api.post(`/conversation/${id}/message`, data),

  // 语音情绪分析
  analyzeVoice: (data) => api.post('/emotion/voice', data),

  // 表情图片情绪识别
  analyzeExpression: (data) => api.post('/emotion/expression', data),

  // 删除单条消息
  deleteMessage: (convId, msgId) => api.delete(`/conversation/${convId}/message/${msgId}`),

  // 批量删除消息
  batchDeleteMessages: (convId, ids) => api.post(`/conversation/${convId}/message/batch-delete`, { ids }),

  // 自动生成对话标题
  generateTitle: (id) => api.post(`/conversation/${id}/generate-title`)
}

/**
 * 上传表情图片到 MinIO
 * @param {File|Blob} file 图片文件
 * @param {number|string} conversationId 会话 ID
 * @returns {Promise<{id, fileUrl, fileName, fileSize}>}
 */
export async function uploadFaceImage(file, conversationId) {
  const token = localStorage.getItem('token') || ''
  const formData = new FormData()
  formData.append('file', file)
  formData.append('conversationId', conversationId)

  const response = await fetch(`/emotion/upload-face?conversationId=${conversationId}`, {
    method: 'POST',
    headers: {
      ...(token ? { satoken: token } : {})
    },
    body: formData
  })

  const result = await response.json()
  if (result.code === 200) {
    return result.data
  }
  throw new Error(result.message || '上传失败')
}

/**
 * 上传语音音频到 MinIO
 * @param {File|Blob} file 音频文件
 * @param {number|string} conversationId 会话 ID
 * @returns {Promise<{id, fileUrl, fileName, fileSize}>}
 */
export async function uploadVoiceAudio(file, conversationId) {
  const token = localStorage.getItem('token') || ''
  const formData = new FormData()
  formData.append('file', file)
  formData.append('conversationId', conversationId)

  const response = await fetch(`/emotion/upload-voice?conversationId=${conversationId}`, {
    method: 'POST',
    headers: {
      ...(token ? { satoken: token } : {})
    },
    body: formData
  })

  const result = await response.json()
  if (result.code === 200) {
    return result.data
  }
  throw new Error(result.message || '上传失败')
}

/**
 * 流式发送消息（SSE，三模态统一）
 * 事件序列: start → chunk(s) → emotion → risk → done | error
 *
 * @param {number|string} id 会话 ID
 * @param {object} payload  SendMessageRequest 字段（role/contentType/textContent/voiceData/faceData/...）
 * @param {object} handlers { onStart, onChunk, onEmotion, onRisk, onDone, onError }
 * @returns {{ abort: () => void }} 可调用 abort() 主动断开
 */
export function sendMessageStream(id, payload, handlers = {}) {
  const token = localStorage.getItem('token') || ''
  const url = `/conversation/${id}/message/stream`

  const controller = new AbortController()

  fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'text/event-stream',
      ...(token ? { satoken: token } : {})
    },
    body: JSON.stringify(payload),
    signal: controller.signal
  })
    .then(async (response) => {
      if (!response.ok) {
        const text = await response.text().catch(() => '')
        const err = new Error(`SSE 请求失败: ${response.status} ${text}`)
        handlers.onError?.({ code: 'HTTP_ERROR', message: err.message })
        return
      }
      if (!response.body) {
        handlers.onError?.({ code: 'NO_BODY', message: '响应为空' })
        return
      }
      await readSseStream(response.body, handlers)
    })
    .catch((err) => {
      if (err.name === 'AbortError') return
      handlers.onError?.({ code: 'NETWORK_ERROR', message: err.message || String(err) })
    })

  return { abort: () => controller.abort() }
}

// 解析 SSE 文本流
// 注意：Spring SseEmitter.send(SseEvent) 把整个对象写到 data: 行，
// 不会自动输出 event: 行；事件名在 data 内的 JSON "name" 字段。
async function readSseStream(body, handlers) {
  const reader = body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  let dataLines = []

  const flush = () => {
    if (!dataLines.length) return
    const raw = dataLines.join('\n')
    dataLines = []
    let payload = raw
    try {
      payload = JSON.parse(raw)
    } catch {
      dispatch('message', raw, handlers)
      return
    }
    // 后端 SseEvent 形态：{ name, data }
    if (payload && typeof payload === 'object' && 'name' in payload && 'data' in payload) {
      dispatch(payload.name, payload.data, handlers)
    } else {
      dispatch('message', payload, handlers)
    }
  }

  while (true) {
    const { value, done } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })

    let idx
    while ((idx = buffer.indexOf('\n')) >= 0) {
      const line = buffer.slice(0, idx).replace(/\r$/, '')
      buffer = buffer.slice(idx + 1)

      if (line === '') {
        flush()
        continue
      }
      if (line.startsWith(':')) continue
      if (line.startsWith('data:')) {
        dataLines.push(line.slice(5).trimStart())
        continue
      }
      // 忽略 event:/id:/retry: 等行（后端目前用 SseEvent 内嵌 name）
    }
  }
  flush()
}

function dispatch(eventName, payload, handlers) {
  switch (eventName) {
    case 'start':
      handlers.onStart?.(payload)
      break
    case 'chunk':
      handlers.onChunk?.(payload)
      break
    case 'emotion':
      handlers.onEmotion?.(payload)
      break
    case 'risk':
      handlers.onRisk?.(payload)
      break
    case 'done':
      handlers.onDone?.(payload)
      break
    case 'interim_done':
      handlers.onInterimDone?.(payload)
      break
    case 'error':
      handlers.onError?.(payload)
      break
    default:
      // 未知事件忽略
      break
  }
}
