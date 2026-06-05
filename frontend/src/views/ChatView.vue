<template>
  <div class="chat-container">
    <div class="chat-messages" ref="messagesRef">
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message', msg.role]"
      >
        <div class="message-avatar">
          {{ msg.role === 'user' ? '👤' : '🧊' }}
        </div>
        <div class="message-content">
          <!-- 工具调用指示器 -->
          <div v-if="msg.toolCalls && msg.toolCalls.length > 0" class="tool-calls">
            <div v-for="(tool, ti) in msg.toolCalls" :key="ti" class="tool-call-item">
              <el-icon class="tool-spin"><Loading /></el-icon>
              <span>{{ toolLabel(tool) }}</span>
            </div>
          </div>
          <!-- 正常文本 -->
          <div v-if="msg.text" class="message-text" v-html="renderMarkdown(msg.text)"></div>
        </div>
      </div>
      <!-- 加载指示器 -->
      <div v-if="loading" class="message assistant">
        <div class="message-avatar">🧊</div>
        <div class="message-content">
          <div v-if="currentTool" class="tool-calls">
            <div class="tool-call-item">
              <el-icon class="tool-spin"><Loading /></el-icon>
              <span>{{ toolLabel(currentTool) }}</span>
            </div>
          </div>
          <div v-else class="message-text typing">
            <span class="dot-typing">思考中</span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <el-input
        v-model="inputText"
        :placeholder="inputPlaceholder"
        size="large"
        @keyup.enter="sendMessage"
        :disabled="loading"
      >
        <template #append>
          <el-button @click="sendMessage" :loading="loading" type="primary">
            发送
          </el-button>
        </template>
      </el-input>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import { chatStream } from '../api'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

interface ChatMessage {
  role: 'user' | 'assistant'
  text: string
  toolCalls: string[]
}

const messages = ref<ChatMessage[]>([])
const inputText = ref('')
const loading = ref(false)
const currentTool = ref('')
const messagesRef = ref<HTMLElement>()

const userId = 1
const sessionId = ref(`session_${Date.now()}`)

const inputPlaceholder = '输入消息，例如：家里有什么食材？能做什么菜？'

const toolNameMap: Record<string, string> = {
  list_fridge: '📦 查看食材库存',
  search_recipes: '🍳 搜索食谱',
  consume_ingredients: '🔪 消耗食材',
  add_items_manual: '➕ 添加食材',
}

function toolLabel(name: string): string {
  return toolNameMap[name] || `🔧 ${name}`
}

function renderMarkdown(text: string): string {
  const raw = marked.parse(text) as string
  return DOMPurify.sanitize(raw, { ADD_ATTR: ['target'] })
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', text, toolCalls: [] })
  inputText.value = ''
  loading.value = true
  currentTool.value = ''

  const msg: ChatMessage = { role: 'assistant', text: '', toolCalls: [] }
  messages.value.push(msg)

  try {
    await chatStream(sessionId.value, userId, text, (chunk) => {
      // 检测工具调用
      const toolMatch = chunk.match(/\[调用工具:\s*(\w+)\]/)
      if (toolMatch) {
        const toolName = toolMatch[1]
        msg.toolCalls.push(toolName)
        currentTool.value = toolName
        scrollToBottom()
        return
      }

      // 正常文本
      currentTool.value = ''
      msg.text += chunk
      scrollToBottom()
    })
  } catch (error: any) {
    msg.text = '请求失败: ' + error.message
  } finally {
    loading.value = false
    currentTool.value = ''
    scrollToBottom()
  }
}
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 160px);
  max-width: 800px;
  margin: 0 auto;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  background: #f0f0f0;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  word-break: break-word;
}

.message.user .message-text {
  background: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
}

.message.assistant .message-text {
  background: #fff;
  color: #303133;
  border: 1px solid #e4e7ed;
  border-bottom-left-radius: 4px;
}

/* 工具调用指示器 */
.tool-calls {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tool-call-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: #f4f4f5;
  border-radius: 8px;
  font-size: 13px;
  color: #909399;
}

.tool-spin {
  animation: spin 1s linear infinite;
  color: #409eff;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 打字动画 */
.dot-typing::after {
  content: '';
  animation: dots 1.5s steps(4, end) infinite;
}

@keyframes dots {
  0%, 20% { content: ''; }
  40% { content: '.'; }
  60% { content: '..'; }
  80%, 100% { content: '...'; }
}

.typing {
  color: #909399;
  font-style: italic;
}

.chat-input {
  padding: 16px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}
</style>
