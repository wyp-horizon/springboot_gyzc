<template>
  <div class="chat-page">
    <el-card class="chat-card">
      <template #header>
        <div class="chat-header">
          <div class="header-left">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI智能客服</span>
          </div>
        </div>
      </template>

      <div class="chat-container">
        <div class="chat-messages" ref="messagesContainer">
          <div v-for="(msg, index) in messages" :key="index" :class="['message-item', msg.role]">
            <div class="message-avatar">
              <el-avatar :size="36" :icon="msg.role === 'user' ? User : ChatDotRound" />
            </div>
            <div class="message-content">
              <div class="message-bubble">{{ msg.content }}</div>
            </div>
          </div>
          <div v-if="loading" class="message-item assistant">
            <div class="message-avatar">
              <el-avatar :size="36" :icon="ChatDotRound" />
            </div>
            <div class="message-content">
              <div class="message-bubble typing">
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input-wrapper">
          <div class="quick-questions" v-if="messages.length === 0">
            <span class="quick-label">常见问题：</span>
            <el-tag class="quick-tag" @click="sendQuickQuestion('如何发起众筹')">如何发起众筹</el-tag>
            <el-tag class="quick-tag" @click="sendQuickQuestion('如何捐赠旧物')">如何捐赠旧物</el-tag>
            <el-tag class="quick-tag" @click="sendQuickQuestion('捐款后如何提现')">捐款后如何提现</el-tag>
          </div>
          <div class="input-area">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="请输入您的问题..."
              @keydown.enter.prevent="handleSend"
            />
            <el-button type="primary" @click="handleSend" :loading="loading">
              <el-icon><Promotion /></el-icon>
              发送
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { sendAIChat, getEnabledKnowledge } from '@/api'
import { userInfo } from '@/utils/globalState'

const messagesContainer = ref(null)
const messages = ref([
  {
    role: 'assistant',
    content: '您好！欢迎来到公益众筹平台，我是AI客服，有什么可以帮您的吗？'
  }
])
const inputMessage = ref('')
const loading = ref(false)
const currentSessionId = ref(null)

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const sendQuickQuestion = (question) => {
  inputMessage.value = question
  handleSend()
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入您的问题')
    return
  }

  const userMsg = inputMessage.value.trim()
  inputMessage.value = ''

  messages.value.push({
    role: 'user',
    content: userMsg
  })

  loading.value = true
  scrollToBottom()

  try {
    const userId = userInfo.value?.id || 1
    const res = await sendAIChat({
      message: userMsg,
      sessionId: currentSessionId.value,
      userId: userId
    })

    if (res.code === 200) {
      currentSessionId.value = res.data.sessionId
      messages.value.push({
        role: 'assistant',
        content: res.data.message
      })
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
.chat-page {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.chat-card {
  height: calc(100vh - 150px);
  min-height: 600px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  margin-bottom: 20px;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
  gap: 12px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  word-break: break-word;
}

.message-item.user .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

.message-item.assistant .message-bubble {
  background: #f0f2f5;
  color: #333;
  border-bottom-left-radius: 4px;
}

.message-bubble.typing::after {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #909399;
  margin-left: 4px;
  animation: blink 1.4s infinite;
}

.message-bubble.typing::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #909399;
  animation: blink 1.4s infinite 0.2s;
}

@keyframes blink {
  0%, 80%, 100% {
    opacity: 0.3;
  }
  40% {
    opacity: 1;
  }
}

.chat-input-wrapper {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.quick-questions {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-label {
  color: #909399;
  font-size: 14px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  color: #409eff;
  border-color: #409eff;
}

.input-area {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.input-area :deep(.el-textarea) {
  flex: 1;
}
</style>
