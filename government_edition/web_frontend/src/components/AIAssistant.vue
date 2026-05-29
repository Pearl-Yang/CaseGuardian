<template>
  <div class="ai-assistant">
    <!-- AI助手悬浮按钮 -->
    <el-button 
      class="ai-float-btn" 
      type="primary" 
      circle 
      @click="toggleChat"
      :icon="ChatDotRound"
      size="large"
    />

    <!-- AI助手对话窗口 -->
    <el-drawer
      v-model="chatVisible"
      title="AI智能助手"
      direction="rtl"
      size="500px"
      :with-header="false"
    >
      <div class="chat-container">
        <!-- 聊天头部 -->
        <div class="chat-header">
          <div class="header-info">
            <el-avatar :size="40" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <div class="header-text">
              <div class="assistant-name">检管家AI助手</div>
              <div class="assistant-status">
                <el-icon><CircleCheck /></el-icon>
                在线 | 智能法律助手
              </div>
            </div>
          </div>
          <el-button 
            class="clear-btn" 
            link 
            @click="clearChat"
          >
            <el-icon><Delete /></el-icon>
            清空对话
          </el-button>
        </div>

        <!-- 聊天内容区 -->
        <div class="chat-messages" ref="messagesContainer">
          <!-- 欢迎消息 -->
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="welcome-card">
              <div class="welcome-title">您好！我是检管家AI助手</div>
              <div class="welcome-desc">我可以帮助您：</div>
              <div class="feature-list">
                <div class="feature-item" @click="sendQuickMessage('法律咨询')">
                  <el-icon><ChatLineRound /></el-icon>
                  <span>法律咨询</span>
                </div>
                <div class="feature-item" @click="sendQuickMessage('案例分析')">
                  <el-icon><DocumentCopy /></el-icon>
                  <span>案例分析</span>
                </div>
                <div class="feature-item" @click="sendQuickMessage('文书生成')">
                  <el-icon><EditPen /></el-icon>
                  <span>文书生成</span>
                </div>
                <div class="feature-item" @click="sendQuickMessage('质量检查')">
                  <el-icon><Search /></el-icon>
                  <span>质量检查</span>
                </div>
                <div class="feature-item" @click="sendQuickMessage('学习路径')">
                  <el-icon><TrendCharts /></el-icon>
                  <span>学习路径</span>
                </div>
                <div class="feature-item" @click="sendQuickMessage('相似案例')">
                  <el-icon><CopyDocument /></el-icon>
                  <span>相似案例</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 消息列表 -->
          <div v-for="(msg, index) in messages" :key="index" 
               :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']">
            <div class="message-avatar">
              <el-avatar v-if="msg.role === 'ai'" :size="36" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              <el-avatar v-else :size="36" icon="User" />
            </div>
            <div class="message-content">
              <div class="message-text">{{ msg.content }}</div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>

          <!-- 输入中状态 -->
          <div v-if="isTyping" class="typing-indicator">
            <div class="message-avatar">
              <el-avatar :size="36" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            </div>
            <div class="typing-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="chat-input-area">
          <div class="input-tools">
            <el-dropdown @command="handleCommand">
              <el-button link>
                <el-icon><Tools /></el-icon>
                快捷功能
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="quality-check">
                    <el-icon><DocumentChecked /></el-icon>
                    文书质量检查
                  </el-dropdown-item>
                  <el-dropdown-item command="similar-case">
                    <el-icon><Files /></el-icon>
                    相似案例推荐
                  </el-dropdown-item>
                  <el-dropdown-item command="legal-basis">
                    <el-icon><Reading /></el-icon>
                    法律依据查询
                  </el-dropdown-item>
                  <el-dropdown-item command="progress-check">
                    <el-icon><Calendar /></el-icon>
                    办案进度检查
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入您的问题..."
            @keydown.enter.prevent="handleSend"
          />
          <el-button 
            type="primary" 
            :disabled="!inputMessage.trim()" 
            @click="handleSend"
          >
            发送
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, nextTick, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ChatDotRound, 
  Delete, 
  CircleCheck,
  ChatLineRound,
  DocumentCopy,
  EditPen,
  Search,
  TrendCharts,
  CopyDocument,
  Tools,
  DocumentChecked,
  Files,
  Reading,
  Calendar
} from '@element-plus/icons-vue'
import { chatWithAI, checkDocumentQuality, getSimilarCases, queryLegalBasis } from '@/api/aiAssistant'

const route = useRoute()

// 状态
const chatVisible = ref(false)
const inputMessage = ref('')
const messages = ref([])
const isTyping = ref(false)
const messagesContainer = ref(null)

// 快捷消息
const sendQuickMessage = (feature) => {
  const quickMessages = {
    '法律咨询': '请问法律咨询有什么可以帮助您的？',
    '案例分析': '请提供您想分析的案例基本信息',
    '文书生成': '请选择您需要生成的文书类型',
    '质量检查': '请上传需要检查的文书',
    '学习路径': '我来帮您制定个性化学习路径',
    '相似案例': '请描述您的案情，我来推荐相似案例'
  }
  
  inputMessage.value = quickMessages[feature] || feature
  handleSend()
}

// 处理快捷功能命令
const handleCommand = (command) => {
  switch (command) {
    case 'quality-check':
      ElMessage.info('请选择需要检查的文书')
      break
    case 'similar-case':
      ElMessage.info('请输入案情描述')
      break
    case 'legal-basis':
      ElMessage.info('请输入需要查询的法律条款')
      break
    case 'progress-check':
      ElMessage.info('正在检查办案进度...')
      break
  }
}

// 发送消息
const handleSend = async () => {
  if (!inputMessage.value.trim()) return
  
  const userMessage = {
    role: 'user',
    content: inputMessage.value,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  
  messages.value.push(userMessage)
  const query = inputMessage.value
  inputMessage.value = ''
  
  scrollToBottom()
  
  // 显示输入中状态
  isTyping.value = true
  
  try {
    const response = await chatWithAI({
      message: query,
      context: route.path,
      caseId: route.params.id
    })
    
    const aiMessage = {
      role: 'ai',
      content: response.data.message,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }
    
    messages.value.push(aiMessage)
    
  } catch (error) {
    ElMessage.error('AI助手响应失败，请稍后重试')
    
    // 默认回复
    messages.value.push({
      role: 'ai',
      content: '抱歉，我暂时无法处理您的请求。请稍后重试或联系系统管理员。',
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

// 清空对话
const clearChat = () => {
  messages.value = []
  ElMessage.success('对话已清空')
}

// 切换聊天窗口
const toggleChat = () => {
  chatVisible.value = !chatVisible.value
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 9999;
}

.ai-float-btn {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  font-size: 24px;
}

.chat-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.chat-header {
  padding: 15px 20px;
  background: white;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-text .assistant-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.assistant-status {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #67c23a;
  margin-top: 2px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.welcome-card {
  background: white;
  border-radius: 12px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  max-width: 400px;
  width: 100%;
}

.welcome-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.welcome-desc {
  color: #606266;
  margin-bottom: 20px;
}

.feature-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 15px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
}

.feature-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.feature-item .el-icon {
  font-size: 24px;
  color: #409eff;
}

.feature-item span {
  font-size: 12px;
  color: #606266;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
}

.user-message .message-text {
  background: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-message .message-text {
  background: white;
  color: #303133;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
  text-align: right;
}

.typing-indicator {
  display: flex;
  align-items: center;
  gap: 12px;
}

.typing-dots {
  background: white;
  padding: 12px 16px;
  border-radius: 12px;
  display: flex;
  gap: 4px;
}

.typing-dots span {
  width: 8px;
  height: 8px;
  background: #c0c4cc;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  30% {
    opacity: 1;
    transform: scale(1);
  }
}

.chat-input-area {
  padding: 15px 20px;
  background: white;
  border-top: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.input-tools {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-input-area .el-textarea {
  margin-bottom: 10px;
}

.chat-input-area .el-button {
  align-self: flex-end;
  min-width: 80px;
}
</style>
