<template>
  <div class="ai-assistant">
    <!-- 悬浮按钮 -->
    <el-button
      v-if="!isOpen"
      class="floating-button"
      type="primary"
      circle
      size="large"
      @click="toggleChat"
    >
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </el-button>

    <!-- 聊天窗口 -->
    <transition name="chat-slide">
      <div v-if="isOpen" class="chat-window">
        <!-- 头部 -->
        <div class="chat-header">
          <div class="header-title">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI智能助手</span>
          </div>
          <div class="header-actions">
            <el-button link @click="clearHistory" title="清空对话">
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-button link @click="toggleChat" title="关闭">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="quick-actions">
          <el-button size="small" @click="sendQuickMessage('帮我优化简历')">
            <el-icon><EditPen /></el-icon>
            优化简历
          </el-button>
          <el-button size="small" @click="sendQuickMessage('推荐适合的岗位')">
            <el-icon><Briefcase /></el-icon>
            推荐岗位
          </el-button>
          <el-button size="small" @click="sendQuickMessage('面试技巧建议')">
            <el-icon><Lightning /></el-icon>
            面试技巧
          </el-button>
        </div>

        <!-- 消息列表 -->
        <div class="chat-messages" ref="messagesRef">
          <div v-if="messages.length === 0" class="welcome-message">
            <el-icon :size="48" color="#409eff"><ChatDotRound /></el-icon>
            <p>你好！我是AI智能助手</p>
            <p class="subtitle">我可以帮你优化简历、推荐岗位、提供求职建议</p>
          </div>

          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message-item', msg.role === 'user' ? 'user-message' : 'assistant-message']"
          >
            <div class="message-avatar">
              <el-avatar v-if="msg.role === 'user'" :size="32">
                {{ userNickname }}
              </el-avatar>
              <el-avatar v-else :size="32" :icon="ChatDotRound" />
            </div>
            <div class="message-content">
              <div class="message-text">{{ msg.content }}</div>
              <div class="message-time">{{ formatTime(msg.timestamp) }}</div>
            </div>
          </div>

          <!-- 加载中 -->
          <div v-if="isTyping" class="message-item assistant-message">
            <div class="message-avatar">
              <el-avatar :size="32" :icon="ChatDotRound" />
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

        <!-- 输入框 -->
        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入问题，按 Enter 发送..."
            :disabled="isTyping"
            @keydown.enter.prevent="handleEnter"
          />
          <el-button
            type="primary"
            :loading="isTyping"
            :disabled="!inputMessage.trim()"
            @click="sendMessage"
          >
            发送
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Close, Delete, EditPen, Briefcase, Lightning } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { chatWithAI } from '@/api/ai'

const route = useRoute()
const userStore = useUserStore()

const isOpen = ref(false)
const messages = ref([])
const inputMessage = ref('')
const isTyping = ref(false)
const messagesRef = ref(null)

// 用户昵称
const userNickname = computed(() => {
  return userStore.userInfo?.nickname?.charAt(0) || 'U'
})

// 切换聊天窗口
const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value && messages.value.length === 0) {
    // 首次打开时添加欢迎语
    addMessage('assistant', '你好！我是AI智能助手，有什么可以帮助你的吗？')
  }
}

// 发送快捷消息
const sendQuickMessage = (text) => {
  inputMessage.value = text
  sendMessage()
}

// 发送消息
const sendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || isTyping.value) return

  // 添加用户消息
  addMessage('user', content)
  inputMessage.value = ''
  isTyping.value = true

  try {
    // 获取当前页面上下文
    const context = getCurrentContext()

    // 调用AI接口
    const res = await chatWithAI({
      message: content,
      context: context,
      userId: userStore.userInfo?.id
    })

    if (res.code === 200) {
      addMessage('assistant', res.data.reply)
    } else {
      throw new Error(res.message || '回复失败')
    }
  } catch (error) {
    console.error('AI对话失败:', error)
    addMessage('assistant', '抱歉，我遇到了一些问题，请稍后再试。')
    ElMessage.error(error.message || '对话失败')
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

// 添加消息
const addMessage = (role, content) => {
  messages.value.push({
    role,
    content,
    timestamp: new Date()
  })
  nextTick(() => {
    scrollToBottom()
  })
}

// 获取当前页面上下文
const getCurrentContext = () => {
  const path = route.path
  const contextMap = {
    '/resume/list': '用户正在查看简历列表',
    '/resume/edit': '用户正在编辑简历',
    '/jobs': '用户正在浏览岗位',
    '/job/': '用户正在查看岗位详情',
    '/application/list': '用户正在查看投递记录',
    '/ai/parse': '用户正在使用简历解析功能',
    '/ai/match': '用户正在使用人岗匹配功能',
    '/ai/optimize': '用户正在使用简历优化功能'
  }

  // 匹配路径
  for (const [key, value] of Object.entries(contextMap)) {
    if (path.startsWith(key)) {
      return value
    }
  }

  return '用户在系统中浏览'
}

// 处理回车键
const handleEnter = (e) => {
  if (!e.shiftKey) {
    sendMessage()
  }
}

// 清空历史
const clearHistory = () => {
  messages.value = []
  ElMessage.success('已清空对话记录')
}

// 滚动到底部
const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}
</script>

<style scoped lang="scss">
.ai-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 2000;

  .floating-button {
    width: 60px;
    height: 60px;
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
    transition: all 0.3s;

    &:hover {
      transform: scale(1.1);
      box-shadow: 0 6px 16px rgba(64, 158, 255, 0.6);
    }
  }

  .chat-window {
    width: 400px;
    height: 600px;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .chat-header {
      padding: 16px 20px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 600;
      }

      .header-actions {
        display: flex;
        gap: 4px;

        :deep(.el-button) {
          color: #fff;

          &:hover {
            color: #f0f0f0;
          }
        }
      }
    }

    .quick-actions {
      padding: 12px 16px;
      background: #f5f7fa;
      display: flex;
      gap: 8px;
      flex-wrap: wrap;

      :deep(.el-button) {
        border-radius: 16px;
      }
    }

    .chat-messages {
      flex: 1;
      overflow-y: auto;
      padding: 20px;
      background: #fafafa;

      &::-webkit-scrollbar {
        width: 6px;
      }

      &::-webkit-scrollbar-thumb {
        background: #dcdfe6;
        border-radius: 3px;
      }

      .welcome-message {
        text-align: center;
        padding: 40px 20px;
        color: #606266;

        p {
          margin: 12px 0 4px;
          font-size: 16px;

          &.subtitle {
            font-size: 13px;
            color: #909399;
          }
        }
      }

      .message-item {
        display: flex;
        gap: 12px;
        margin-bottom: 16px;

        &.user-message {
          flex-direction: row-reverse;

          .message-content {
            align-items: flex-end;

            .message-text {
              background: #409eff;
              color: #fff;
            }
          }
        }

        &.assistant-message {
          .message-content {
            align-items: flex-start;

            .message-text {
              background: #fff;
              color: #303133;
              border: 1px solid #e4e7ed;
            }
          }
        }

        .message-content {
          max-width: 70%;
          display: flex;
          flex-direction: column;
          gap: 4px;

          .message-text {
            padding: 10px 14px;
            border-radius: 8px;
            line-height: 1.6;
            word-break: break-word;
            font-size: 14px;
          }

          .message-time {
            font-size: 11px;
            color: #909399;
          }
        }
      }

      .typing-indicator {
        display: flex;
        gap: 4px;
        padding: 12px 16px;
        background: #fff;
        border: 1px solid #e4e7ed;
        border-radius: 8px;

        span {
          width: 8px;
          height: 8px;
          background: #909399;
          border-radius: 50%;
          animation: typing 1.4s infinite;

          &:nth-child(2) {
            animation-delay: 0.2s;
          }

          &:nth-child(3) {
            animation-delay: 0.4s;
          }
        }
      }
    }

    .chat-input {
      padding: 16px;
      background: #fff;
      border-top: 1px solid #e4e7ed;
      display: flex;
      gap: 12px;
      align-items: flex-end;

      :deep(.el-textarea__inner) {
        resize: none;
        padding: 8px 12px;
      }

      .el-button {
        min-width: 80px;
      }
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

.chat-slide-enter-active,
.chat-slide-leave-active {
  transition: all 0.3s ease;
}

.chat-slide-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.chat-slide-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}
</style>
