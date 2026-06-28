# EmoCare AI 前端补丁: interim_done + metricsPending

本补丁对应 plan 中的 Task 10/11/12。需在主仓 `frontend/` 目录(独立 git 仓库)中手动应用。

修改文件:
1. `src/api/conversation.js` — SSE 解析支持 `interim_done`
2. `src/stores/conversation.js` — 新增 `metricsPending` 状态机
3. `src/components/chat/ChatMessages.vue` — 指标未到前显示占位

---

## 1. src/api/conversation.js

找到 SSE 事件分发函数 `dispatch`(参考原文件约 L129-L153),在 switch/case 中加入新分支:

```javascript
case 'interim_done':
    handlers.onInterimDone && handlers.onInterimDone({
        messageId: data.messageId,
        fullText: data.fullText ?? '',
        hasEmotion: !!data.hasEmotion,
    });
    break;
```

如果项目使用 Pinia action 字段名而非对象 handlers,在 store 调用层把 `onInterimDone` 替换为 `interimDone` action 即可。

---

## 2. src/stores/conversation.js

### 2a. 在 state 定义处新增 metricsPending:

```javascript
const state = () => ({
    // ... 既有字段 ...
    metricsPending: false,
});
```

### 2b. 在 sendMessage action 中新增 onInterimDone 处理:

```javascript
onInterimDone({ messageId, fullText, hasEmotion }) {
    const msg = messages.value.find(m => m.messageId === messageId);
    if (msg) {
        msg.content = fullText || msg.content;
        msg.streaming = false;
        this.metricsPending = !hasEmotion;
    }
},
```

### 2c. 在 onEmotion 中清除 metricsPending(就近):

```javascript
onEmotion({ messageId, emotionType, confidence, analysisSource, attentionPoints }) {
    // ... 既有情绪写入逻辑 ...
    this.metricsPending = false;
},
```

### 2d. 在 getters 中暴露:

```javascript
getters: {
    isMetricsPending: (state) => state.metricsPending,
}
```

---

## 3. src/components/chat/ChatMessages.vue

在 `<script setup>` 中:

```javascript
import { useConversationStore } from '@/stores/conversation';
const conversationStore = useConversationStore();
const isMetricsPending = computed(() => conversationStore.isMetricsPending);
```

在模板情绪卡片渲染分支前(或上方)加入:

```vue
<div v-if="isMetricsPending && msg.role === 2" class="emotion-pending">
    正在分析情绪指标…
</div>
```

`<style scoped>` 中:

```css
.emotion-pending {
    font-size: 12px;
    color: #888;
    padding: 4px 8px;
    font-style: italic;
}
```

---

## 验证步骤

1. `npm run dev`
2. 浏览器 Network 面板查看 SSE 流,确认 `interim_done` 事件被接收并被 store 处理
3. 发送文本消息:聊天内容立刻显示,1~2 秒内出现情绪卡片;中间短暂显示"正在分析情绪指标…"
4. 现有旧版功能(列表加载、多模态上传等)无回归