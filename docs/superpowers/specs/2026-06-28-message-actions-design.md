# 聊天消息操作 — 单删 / 批删 / 复制 / 重试 设计

- **日期**: 2026-06-28
- **范围**: 后端 `ConversationController` / `ConversationService` / `ConversationServiceImpl`;前端 `api/conversation.js` / `stores/conversation.js` / `ChatMessages.vue`
- **目标**: 在每条消息下加常驻操作条(复制 / 重试 / 删除);支持勾选多条批量删除;重试仅对 bot 消息生效,重发后覆盖原 AI 回复。

## 1. 背景与现状

**前端 `ChatMessages.vue`** 当前每条消息只渲染气泡 + 时间戳,无任何操作入口。`conversationStore.messages` 是前端 in-memory 数组,只通过 `sendMessage()` / 流式 token 追加。

**后端 `ConversationController`** 已有:
- `DELETE /conversation/{id}` (删除整个会话)
- `POST /conversation/{id}/message` (同步发送)
- `POST /conversation/{id}/message/stream` (SSE 流式)
- `GET /conversation/{id}/message` (分页查询)

**没有**: 单条消息删除、批量消息删除、消息重试相关端点。

**`ConversationMessage` 实体** 已带 `@TableLogic isDeleted`,软删除已就绪。

## 2. 目标

1. 用户消息 + AI 消息均可:单条删除、复制
2. AI 消息(bot)还可:重试(覆盖原消息)
3. 用户消息 + AI 消息均可:勾选 → 批量删除(顶栏出现"已选 N 条"工具条)
4. 删除经后端持久化(软删除),刷新后保持一致

## 3. 非目标

- 不实现消息编辑 / 撤回 / 转发
- 不实现"清空除勾选外全部" — 当前没有这类需求
- 不修改会话级接口(`GET/POST/PUT/DELETE /conversation/{id}`)
- 不修改流式接口本身,重试仅复用现有 `/message/stream`

## 4. 设计

### 4.1 后端 API

#### 4.1.1 单条删除
```
DELETE /conversation/{id}/message/{messageId}
→ Result<Void>  (success/error)
```
- Service: `boolean deleteMessage(Long conversationId, Long messageId, Long userId)`
- 校验消息归属(convId + userId)
- MyBatis-Plus 软删,自动设 `is_deleted=1`
- 失败返回 `false` → Controller 返回 `Result.error("消息不存在或无权操作")`

#### 4.1.2 批量删除
```
POST /conversation/{id}/message/batch-delete
Body: { "ids": [101, 102, 103] }
→ Result<Integer>  (data = 实际删除条数)
```
- 新增 DTO `BatchDeleteMessagesRequest { List<Long> ids; }`
- Service: `int batchDeleteMessages(Long conversationId, List<Long> messageIds, Long userId)`
- 一次性 `update().set("is_deleted", 1).in("id", ids).eq("conversation_id", convId).eq("user_id", userId).update()`
- 返回影响行数
- `ids` 为空 → 返回 0 + `Result.success(0)`(幂等)

### 4.2 后端 Service 接口与实现

**接口新增** (`ConversationService.java`):
```java
boolean deleteMessage(Long conversationId, Long messageId, Long userId);
int batchDeleteMessages(Long conversationId, List<Long> messageIds, Long userId);
```

**实现** (`ConversationServiceImpl.java`):
- 复用现有 `ConversationMessage` mapper,`@TableLogic` 自动过滤软删
- 删除前 `selectCount(...where conversationId = ? AND id IN (?) AND userId = ?)` 防越权
- 批量用 `LambdaUpdateWrapper` 一次性更新

### 4.3 前端 API

**`frontend/src/api/conversation.js`** 新增:
```js
deleteMessage: (convId, msgId) => api.delete(`/conversation/${convId}/message/${msgId}`),
batchDeleteMessages: (convId, ids) => api.post(`/conversation/${convId}/message/batch-delete`, { ids })
```

### 4.4 前端 Store

**`frontend/src/stores/conversation.js`** 新增 actions:
```js
// 单删(乐观更新 + 失败回滚)
async deleteMessage(msgId) {
  const idx = this.messages.findIndex(m => m.id === msgId)
  if (idx === -1) return false
  const removed = this.messages[idx]
  this.messages.splice(idx, 1)  // 乐观
  try {
    await conversationApi.deleteMessage(this.currentConversation.id, msgId)
    return true
  } catch (err) {
    this.messages.splice(idx, 0, removed)  // 回滚
    throw err
  }
}

// 批删(乐观更新 + 失败回滚)
async batchDeleteMessages(msgIds) {
  const ids = new Set(msgIds)
  const removed = this.messages.filter(m => ids.has(m.id))
  this.messages = this.messages.filter(m => !ids.has(m.id))
  try {
    await conversationApi.batchDeleteMessages(this.currentConversation.id, [...ids])
    return removed.length
  } catch (err) {
    // 失败:按原顺序插回
    const restored = [...this.messages]
    for (const m of removed) {
      const insertAt = restored.findIndex(x => x.createdAt > m.createdAt)
      restored.splice(insertAt === -1 ? restored.length : insertAt, 0, m)
    }
    this.messages = restored
    throw err
  }
}

// 重试(覆盖原 AI 消息,重发同一个 user 消息)
async retryMessage(botMsgId) {
  // 找 bot 消息
  const idx = this.messages.findIndex(m => m.id === botMsgId && m.type === 'bot')
  if (idx === -1) return
  // 找前一条 user 消息
  let userIdx = -1
  for (let i = idx - 1; i >= 0; i--) {
    if (this.messages[i].type === 'user') { userIdx = i; break }
  }
  if (userIdx === -1) return
  const userMsg = this.messages[userIdx]

  // 清空原 AI 消息并标记 streaming
  this.messages[idx] = {
    ...this.messages[idx],
    content: '',
    emotionResult: null,
    riskLevel: null,
    streaming: true
  }

  // 调流式接口,token 直接追加到 messages[idx].content
  // 已知限制:仅重试文本内容(contentType=1)。
  // 语音(contentType=2)/表情(contentType=3)消息的重试暂不实现,
  // 因为原始 voiceData/faceData 未持久化在 user message 上,
  // 重发只会得到"无语音输入"的文本回复。
  if (userMsg.contentType !== 1) {
    this.messages[idx] = {
      ...this.messages[idx],
      streaming: false,
      content: '该类型消息暂不支持重试(仅文本消息可重试)'
    }
    return
  }
  sendMessageStream(this.currentConversation.id, {
    role: 1,
    contentType: 1,
    textContent: userMsg.content || ''
  }, {
    onStart: (data) => {
      if (data?.messageId) this.messages[idx].serverMessageId = data.messageId
    },
    onChunk: (data) => {
      this.messages[idx].content += data?.token || ''
    },
    onEmotion: (data) => { this.messages[idx].emotionResult = {...} },
    onRisk: (data) => { this.messages[idx].riskLevel = data?.riskLevel },
    onDone: () => { this.messages[idx].streaming = false },
    onError: (data) => {
      this.messages[idx].streaming = false
      this.messages[idx].content = data?.message ? `抱歉,${data.message}` : '抱歉,重试失败'
    }
  })
}
```

### 4.5 前端 UI

**`frontend/src/components/chat/ChatMessages.vue`** 改造:

#### 4.5.1 模板
```vue
<template>
  <div class="chat-messages">
    <!-- 选择模式工具条 -->
    <Transition name="toolbar">
      <div v-if="selectedIds.size > 0" class="batch-toolbar">
        <span class="batch-toolbar__count">已选 {{ selectedIds.size }} 条</span>
        <el-button text @click="selectedIds = new Set()">取消</el-button>
        <el-button type="danger" plain :loading="batchDeleting" @click="handleBatchDelete">
          批量删除
        </el-button>
      </div>
    </Transition>

    <!-- 消息列表 -->
    <div class="messages-list">
      <div
        v-for="(msg, index) in conversationStore.messages"
        :key="msg.id"
        :class="['message', `message-${msg.type}`,
                 { 'message-selected': selectedIds.has(msg.id) }]"
      >
        <!-- 左侧勾选框 -->
        <label class="message-checkbox">
          <input
            type="checkbox"
            :checked="selectedIds.has(msg.id)"
            @change="toggleSelect(msg.id)"
          />
        </label>

        <div class="message-avatar">{{ msg.type === 'user' ? '👤' : '🌿' }}</div>

        <div class="message-content">
          <div class="message-text">{{ msg.content }}</div>
          <!-- 附件/情绪/时间 保持不变 -->

          <!-- 常驻操作条 -->
          <div class="message-actions">
            <button class="action-btn" @click="handleCopy(msg)" title="复制">
              <svg ...>复制图标</svg>
            </button>
            <button
              v-if="msg.type === 'bot'"
              class="action-btn"
              @click="handleRetry(msg)"
              title="重试"
              :disabled="msg.streaming"
            >
              <svg ...>刷新图标</svg>
            </button>
            <button class="action-btn action-btn--danger" @click="handleDelete(msg)" title="删除">
              <svg ...>删除图标</svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
```

#### 4.5.2 状态与处理函数
```js
const selectedIds = ref(new Set())
const batchDeleting = ref(false)

const toggleSelect = (id) => {
  const next = new Set(selectedIds.value)
  next.has(id) ? next.delete(id) : next.add(id)
  selectedIds.value = next
}

const handleCopy = async (msg) => {
  try {
    await navigator.clipboard.writeText(msg.content || '')
    ElMessage.success('已复制')
  } catch {
    ElMessage.error('复制失败,请手动选择文本')
  }
}

const handleRetry = (msg) => {
  conversationStore.retryMessage(msg.id)
}

const handleDelete = async (msg) => {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗?', '删除消息', {
      confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'
    })
    await conversationStore.deleteMessage(msg.id)
    ElMessage.success('已删除')
  } catch { /* 用户取消 */ }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定删除选中的 ${selectedIds.value.size} 条消息吗?`,
      '批量删除', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
    batchDeleting.value = true
    const ids = [...selectedIds.value]
    await conversationStore.batchDeleteMessages(ids)
    ElMessage.success(`已删除 ${ids.length} 条`)
    selectedIds.value = new Set()
  } catch { /* 用户取消 */ }
  finally { batchDeleting.value = false }
}
```

#### 4.5.3 样式
```css
.message { display: flex; gap: 12px; max-width: 80%; align-items: flex-start; }
.message-checkbox { padding-top: 16px; cursor: pointer; }
.message-checkbox input { width: 16px; height: 16px; cursor: pointer; }

.message-actions {
  display: flex;
  gap: 4px;
  margin-top: 8px;
  opacity: 0.7;
  transition: opacity 0.15s;
}
.message:hover .message-actions { opacity: 1; }

.action-btn {
  display: flex; align-items: center; justify-content: center;
  width: 28px; height: 28px;
  padding: 0;
  background: transparent;
  border: none;
  border-radius: 6px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.15s;
}
.action-btn:hover { background: rgba(107, 155, 122, 0.1); color: var(--color-primary); }
.action-btn--danger:hover { background: rgba(245, 108, 108, 0.1); color: #f56c6c; }
.action-btn:disabled { opacity: 0.4; cursor: not-allowed; }

.message-selected { background: rgba(107, 155, 122, 0.05); border-radius: 12px; }

.batch-toolbar {
  position: sticky; top: 0; z-index: 10;
  display: flex; align-items: center; gap: 12px;
  padding: 10px 16px;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  box-shadow: var(--shadow-card);
}
.batch-toolbar__count { flex: 1; font-size: 14px; color: var(--color-text-primary); }

.toolbar-enter-active, .toolbar-leave-active { transition: all 0.2s; }
.toolbar-enter-from, .toolbar-leave-to { opacity: 0; transform: translateY(-8px); }
```

## 5. 错误处理

| 场景 | 表现 |
|---|---|
| 单删 — 网络失败 | 乐观更新回滚 + `ElMessage.error('删除失败')` |
| 单删 — 服务端返回消息不存在 | 回滚 + `ElMessage.error('消息不存在')` |
| 批删 — 全部失败 | 全部回滚 + `ElMessage.error('批量删除失败')` |
| 批删 — 部分失败 | 后端按 `eq("user_id", userId)` 过滤,失败的就是无权/不存在的;前端全数回滚(因为无法区分) |
| 复制 — clipboard 不可用 | 降级到 `<textarea>` + `document.execCommand('copy')` 或提示手动复制 |
| 重试 — 前一条 user 消息找不到 | `ElMessage.warning('找不到原始消息,无法重试')` |
| 重试 — 流式中断 | 复用现有 `onError` 流程,内容显示"抱歉,重试失败" |

## 6. 测试与验证

1. **启动后端** `mvn spring-boot:run`
2. **启动前端** `npm run dev`
3. **单条删除**:
   - 点 user 消息的删除按钮 → 确认 → 该消息消失
   - 刷新页面 → 该消息依然不存在
   - 点 bot 消息的删除按钮 → 同样消失
4. **批量删除**:
   - 勾选 3 条 → 顶部出现"已选 3 条"+ "批量删除" + "取消"
   - 点批量删除 → 确认 → 3 条全消失,顶部工具条消失
   - 刷新 → 3 条依然消失
5. **复制**:
   - 点 user/bot 的复制按钮 → toast 提示"已复制"
   - 在外部粘贴 → 看到消息纯文本
6. **重试**(仅 bot):
   - 点 bot 消息的重试按钮 → 原 bot 消息内容清空,流式重新生成
   - 流式完成后,内容是新的 AI 回复
   - 前一条 user 消息没变,也没新增重复 user 消息
7. **回归**:发送新消息、表情、语音、滚动自动底部、清除对话都正常
8. **后端冒烟**:
   ```bash
   curl -X DELETE -H "satoken: <token>" \
     http://localhost:8080/conversation/1/message/42
   curl -X POST -H "satoken: <token>" -H "Content-Type: application/json" \
     -d '{"ids":[10,11,12]}' \
     http://localhost:8080/conversation/1/message/batch-delete
   ```

## 7. 影响文件清单

| 文件 | 类型 |
|---|---|
| `src/main/java/.../controller/ConversationController.java` | 加 2 个 endpoint |
| `src/main/java/.../service/ConversationService.java` | 加 2 个方法 |
| `src/main/java/.../service/impl/ConversationServiceImpl.java` | 实现 2 个方法 |
| `src/main/java/.../dto/request/BatchDeleteMessagesRequest.java` | **新建** |
| `frontend/src/api/conversation.js` | 加 2 个 API 方法 |
| `frontend/src/stores/conversation.js` | 加 3 个 store action |
| `frontend/src/components/chat/ChatMessages.vue` | 模板+脚本+样式改造 |
