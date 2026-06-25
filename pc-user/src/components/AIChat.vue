<template>
  <div class="ai-chat">
    <div class="chat-toggle" @click="toggleChat">
      <el-icon v-if="!isOpen"><ChatDotRound /></el-icon>
      <el-icon v-else><Close /></el-icon>
    </div>
    
    <div class="chat-window" v-show="isOpen">
      <div class="chat-header">
        <div class="header-left">
          <el-icon class="ai-icon"><Service /></el-icon>
          <span>AI智能客服</span>
        </div>
        <div class="header-right">
          <el-button link @click="transferToHuman">
            <el-icon><User /></el-icon>
            转人工
          </el-button>
          <el-button link @click="toggleChat">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </div>
      
      <div class="chat-messages" ref="messagesRef">
        <div class="message-item ai-message" v-if="messages.length === 0">
          <div class="message-avatar">
            <el-icon><Service /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-text">
              您好！我是公益平台的AI智能客服，很高兴为您服务！请问有什么可以帮助您的？
            </div>
            <div class="message-time">{{ getCurrentTime() }}</div>
          </div>
        </div>
        
        <div 
          class="message-item" 
          :class="message.type === 'user' ? 'user-message' : 'ai-message'"
          v-for="(message, index) in messages" 
          :key="index"
        >
          <div class="message-avatar">
            <el-icon v-if="message.type === 'ai'"><Service /></el-icon>
            <el-icon v-else><User /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-text">{{ message.text }}</div>
            <div class="message-time">{{ message.time }}</div>
            <div class="message-actions" v-if="message.type === 'ai' && !message.rated">
              <el-button link size="small" @click="rateMessage(index, 'good')">
                <el-icon><SuccessFilled /></el-icon>
                有用
              </el-button>
              <el-button link size="small" @click="rateMessage(index, 'bad')">
                <el-icon><WarningFilled /></el-icon>
                没用
              </el-button>
            </div>
            <div class="message-rating" v-if="message.rated">
              <el-tag :type="message.rating === 'good' ? 'success' : 'info'" size="small">
                {{ message.rating === 'good' ? '已好评' : '已差评' }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <div class="message-item ai-message" v-if="isTyping">
          <div class="message-avatar">
            <el-icon><Service /></el-icon>
          </div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="quick-questions">
        <span class="quick-title">常见问题：</span>
        <el-tag 
          v-for="(question, index) in quickQuestions" 
          :key="index"
          class="quick-tag"
          @click="sendQuickQuestion(question)"
        >
          {{ question }}
        </el-tag>
      </div>
      
      <div class="chat-input">
        <div class="input-actions">
          <el-button link @click="toggleVoice">
            <el-icon v-if="!isRecording"><Microphone /></el-icon>
            <el-icon v-else style="color: #f56c6c;"><Microphone /></el-icon>
          </el-button>
        </div>
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="1"
          placeholder="输入您的问题..."
          @keydown.enter.prevent="sendMessage"
          resize="none"
          autosize
        />
        <el-button type="primary" @click="sendMessage" :loading="isTyping">
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  ChatDotRound, 
  Close, 
  Service, 
  User, 
  Microphone, 
  SuccessFilled, 
  WarningFilled
} from '@element-plus/icons-vue'
import { getEnabledKnowledge, sendAIChat } from '@/api/index'

const isOpen = ref(false)
const isTyping = ref(false)
const isRecording = ref(false)
const inputMessage = ref('')
const messages = ref([])
const messagesRef = ref(null)
const knowledgeList = ref([])
const sessionId = ref(null)
const userId = ref(null)

const quickQuestions = ref([])

const getCurrentTime = () => {
  const now = new Date()
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

const loadKnowledge = async () => {
  try {
    const res = await getEnabledKnowledge()
    if (res.data) {
      knowledgeList.value = res.data
      quickQuestions.value = res.data.map(k => k.question)
    }
  } catch (error) {
    console.error('加载知识库失败:', error)
  }
}

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    scrollToBottom()
  }
}

const toggleVoice = () => {
  isRecording.value = !isRecording.value
  if (isRecording.value) {
    ElMessage.info('语音输入功能开发中...')
    setTimeout(() => {
      isRecording.value = false
    }, 2000)
  }
}

const sendQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return
  
  const userMessage = {
    type: 'user',
    text: inputMessage.value,
    time: getCurrentTime()
  }
  
  messages.value.push(userMessage)
  const userText = inputMessage.value
  inputMessage.value = ''
  scrollToBottom()
  
  isTyping.value = true
  
  try {
    console.log('发送AI请求，消息:', userText)
    
    const response = await sendAIChat({
      message: userText,
      sessionId: sessionId.value || null,
      userId: null
    })
    
    console.log('AI响应:', response)
    
    if (response && response.data) {
      // 保存会话ID
      if (response.data.sessionId) {
        sessionId.value = response.data.sessionId
      }
      
      const aiMessage = {
        type: 'ai',
        text: response.data.message,
        time: getCurrentTime(),
        rated: false,
        rating: null
      }
      
      messages.value.push(aiMessage)
    } else {
      // 响应格式不对，显示默认消息
      showDefaultReply()
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败，请稍后再试')
    showDefaultReply()
  }
  
  isTyping.value = false
  scrollToBottom()
}

const showDefaultReply = () => {
  const defaultMessage = {
    type: 'ai',
    text: '感谢您的咨询！我是公益平台的AI客服，很高兴为您服务。如果您有任何关于公益众筹、捐款、旧物捐赠等问题，请随时告诉我！',
    time: getCurrentTime(),
    rated: false,
    rating: null
  }
  messages.value.push(defaultMessage)
}

const rateMessage = (index, rating) => {
  messages.value[index].rated = true
  messages.value[index].rating = rating
  ElMessage.success(rating === 'good' ? '感谢您的好评！' : '感谢您的反馈，我们会改进！')
}

const transferToHuman = () => {
  ElMessage.info('正在为您转接人工客服，请稍候...')
  setTimeout(() => {
    ElMessage.success('人工客服已接入，您可以开始咨询了！')
  }, 1500)
}

onMounted(() => {
  loadKnowledge()
})
</script>

<style scoped>
.ai-chat {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 9999;
}

.chat-toggle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s;
}

.chat-toggle:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 25px rgba(102, 126, 234, 0.5);
}

.chat-toggle .el-icon {
  font-size: 28px;
  color: white;
}

.chat-window {
  position: absolute;
  bottom: 80px;
  right: 0;
  width: 420px;
  height: 600px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  font-size: 16px;
  font-weight: bold;
}

.ai-icon {
  font-size: 24px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 5px;
}

.header-right .el-button {
  color: white;
  padding: 5px 10px;
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f8f9fa;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.ai-message {
  flex-direction: row;
}

.message-item.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-item.user-message .message-avatar {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.message-avatar .el-icon {
  font-size: 22px;
  color: white;
}

.message-content {
  max-width: 70%;
}

.message-item.user-message .message-content {
  align-items: flex-end;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.message-item.ai-message .message-text {
  background: white;
  color: #333;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.message-item.user-message .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-top-right-radius: 4px;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 6px;
}

.message-item.user-message .message-time {
  text-align: right;
}

.message-actions {
  display: flex;
  gap: 5px;
  margin-top: 8px;
}

.message-actions .el-button {
  padding: 2px 8px;
  font-size: 12px;
}

.message-rating {
  margin-top: 8px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: white;
  border-radius: 12px;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #667eea;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.quick-questions {
  padding: 10px 20px;
  background: white;
  border-top: 1px solid #eee;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.quick-title {
  font-size: 13px;
  color: #999;
  margin-right: 5px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.chat-input {
  padding: 15px 20px;
  background: white;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.input-actions {
  display: flex;
  gap: 5px;
}

.chat-input .el-textarea {
  flex: 1;
}

.chat-input .el-textarea :deep(textarea) {
  max-height: 100px;
}
</style>
