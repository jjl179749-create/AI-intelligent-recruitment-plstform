<template>
  <div class="chat-room-container" :key="`chat-${currentUserId}-${sessionId}`">
    <!-- 头部 -->
    <el-card class="header-card">
      <div class="header-content">
        <el-button @click="goBack" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        
        <div class="user-info">
          <el-avatar :size="40" :src="sessionDetail?.otherUserAvatar">
            {{ sessionDetail?.otherUserName?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="user-details">
            <div class="user-name">{{ sessionDetail?.otherUserName }}</div>
            <div class="user-status">
              <span v-if="sessionDetail?.isOnline" class="online-text">
                <el-icon color="#67c23a"><CircleCheckFilled /></el-icon>
                在线
              </span>
              <span v-else class="offline-text">离线</span>
            </div>
          </div>
        </div>
        
        <div class="job-info" v-if="sessionDetail?.jobTitle">
          <el-tag type="info">{{ sessionDetail.jobTitle }}</el-tag>
        </div>
      </div>
    </el-card>

    <!-- 消息列表 -->
    <el-card class="message-list-card">
      <div ref="messageListRef" class="message-list" @scroll="handleScroll">
        <el-empty v-if="messages.length === 0 && !loading" description="暂无消息，开始聊天吧~" />
        
        <el-skeleton v-if="loading" :rows="5" animated />
        
        <div v-else class="messages">
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message-item"
            :class="{ 'message-self': msg.senderId === currentUserId }"
            @contextmenu.prevent="showContextMenu($event, msg)"
          >
            <!-- 对方消息 -->
            <div v-if="msg.senderId !== currentUserId" class="message-other">
              <el-avatar :size="40" :src="msg.senderAvatar">
                {{ msg.senderName?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="message-content-wrapper">
                <div class="message-sender">{{ msg.senderName }}</div>
                <div class="message-bubble message-bubble-other">
                  <div v-if="msg.isRecalled" class="message-recalled">
                    <el-icon><InfoFilled /></el-icon>
                    消息已撤回
                  </div>
                  <div v-else class="message-text">{{ msg.content }}</div>
                </div>
                <div class="message-time">
                  {{ formatMessageTime(msg.sentAt) }}
                  <span v-if="msg.status === 3" class="read-status">
                    <el-icon color="#67c23a" size="12"><CircleCheck /></el-icon>
                    已读
                  </span>
                </div>
              </div>
            </div>
            
            <!-- 自己发送的消息 -->
            <div v-else class="message-self-content">
              <div class="message-content-wrapper">
                <div class="message-bubble message-bubble-self">
                  <div v-if="msg.isRecalled" class="message-recalled">
                    <el-icon><InfoFilled /></el-icon>
                    消息已撤回
                  </div>
                  <div v-else class="message-text">{{ msg.content }}</div>
                </div>
                <div class="message-time">
                  {{ formatMessageTime(msg.sentAt) }}
                  <span v-if="msg.status === 3" class="read-status">
                    <el-icon color="#67c23a" size="12"><CircleCheck /></el-icon>
                    已读
                  </span>
                  <span v-else-if="msg.status === 2" class="read-status">
                    <el-icon size="12"><CircleCheck /></el-icon>
                    已送达
                  </span>
                </div>
              </div>
              <el-avatar :size="40" :src="currentUserAvatar">
                {{ currentUserName?.charAt(0) || '我' }}
              </el-avatar>
            </div>
          </div>
          
          <!-- 加载更多提示 -->
          <div v-if="hasMore" class="load-more">
            <el-button text @click="loadMoreMessages">
              <el-icon><ArrowUp /></el-icon>
              加载更多
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 输入框 -->
    <el-card class="input-card">
      <div class="input-wrapper">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="输入消息... (Ctrl+Enter发送)"
          @keydown.ctrl.enter="sendMessage"
        />
        <div class="input-actions">
          <span class="tip-text">按 Ctrl+Enter 发送</span>
          <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
            <el-icon><Promotion /></el-icon>
            发送
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 右键菜单 -->
    <div
      v-show="contextMenuVisible"
      class="context-menu"
      :style="{ top: contextMenuY + 'px', left: contextMenuX + 'px' }"
    >
      <div
        v-if="canRecall(currentMessage)"
        class="menu-item"
        @click="recallMessage(currentMessage)"
      >
        <el-icon><Delete /></el-icon>
        撤回消息
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  CircleCheckFilled,
  InfoFilled,
  CircleCheck,
  ArrowUp,
  Promotion,
  Delete
} from '@element-plus/icons-vue'
import {
  getSessionDetail,
  getMessageHistory,
  recallMessage as apiRecallMessage,
  markAsRead,
  resetUnread
} from '@/api/chat'
import chatWS from '@/utils/websocket'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 数据
const sessionId = ref(route.params.sessionId)
const sessionDetail = ref(null)
const messages = ref([])
const loading = ref(false)
const inputMessage = ref('')
const messageListRef = ref(null)
const hasMore = ref(true)
const lastMessageId = ref(null)

// 右键菜单
const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const currentMessage = ref(null)

// 当前用户信息
const currentUserId = computed(() => userStore.userInfo?.id)
const currentUserName = computed(() => userStore.userInfo?.username)
const currentUserAvatar = computed(() => userStore.userInfo?.avatar)

// 加载会话详情
const loadSessionDetail = async () => {
  try {
    const res = await getSessionDetail(sessionId.value)
    if (res.code === 200) {
      sessionDetail.value = res.data
    }
  } catch (error) {
    console.error('加载会话详情失败:', error)
    ElMessage.error('加载会话详情失败')
  }
}

// 加载消息历史
const loadMessages = async (isLoadMore = false) => {
  loading.value = true
  try {
    const res = await getMessageHistory(sessionId.value, {
      lastMessageId: isLoadMore ? lastMessageId.value : null,
      limit: 20
    })
    
    if (res.code === 200) {
      const newMessages = res.data || []
      
      if (isLoadMore) {
        // 加载更多，添加到前面
        messages.value = [...newMessages, ...messages.value]
      } else {
        // 首次加载
        messages.value = newMessages
      }
      
      // 更新最后一条消息ID
      if (newMessages.length > 0) {
        lastMessageId.value = newMessages[0].id
      }
      
      // 判断是否还有更多
      hasMore.value = newMessages.length === 20
      
      // 滚动到底部
      if (!isLoadMore) {
        await nextTick()
        scrollToBottom()
      }
    }
  } catch (error) {
    console.error('加载消息历史失败:', error)
    ElMessage.error('加载消息历史失败')
  } finally {
    loading.value = false
  }
}

// 加载更多消息
const loadMoreMessages = async () => {
  await loadMessages(true)
}

// 滚动处理
const handleScroll = (e) => {
  const scrollTop = e.target.scrollTop
  // 滚动到顶部时加载更多
  if (scrollTop < 50 && hasMore.value && !loading.value) {
    loadMoreMessages()
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

// 发送消息
const sendMessage = () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  
  const content = inputMessage.value.trim()
  
  // 通过WebSocket发送
  chatWS.sendMessage('TEXT', {
    sessionId: sessionId.value,
    receiverId: sessionDetail.value.otherUserId,
    content: content
  })
  
  // 清空输入框
  inputMessage.value = ''
  
  // 滚动到底部
  nextTick(() => {
    scrollToBottom()
  })
}

// 撤回消息
const canRecall = (msg) => {
  if (!msg || msg.senderId !== currentUserId.value) return false
  if (msg.isRecalled) return false
  
  // 检查是否在2分钟内
  const sentTime = new Date(msg.sentAt).getTime()
  const now = Date.now()
  return (now - sentTime) < 2 * 60 * 1000
}

const showContextMenu = (event, msg) => {
  if (!canRecall(msg)) return
  
  event.preventDefault()
  currentMessage.value = msg
  contextMenuX.value = event.clientX
  contextMenuY.value = event.clientY
  contextMenuVisible.value = true
}

const recallMessage = async (msg) => {
  contextMenuVisible.value = false
  
  try {
    await ElMessageBox.confirm('确定要撤回这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiRecallMessage(msg.id)
    ElMessage.success('消息已撤回')
    
    // 重新加载消息
    await loadMessages()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤回消息失败:', error)
      ElMessage.error('撤回消息失败')
    }
  }
}

// 格式化消息时间
const formatMessageTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// 返回
const goBack = () => {
  router.push('/chat')
}

// WebSocket消息处理
const setupWebSocket = () => {
  // 监听新消息
  chatWS.onMessage('TEXT', (data) => {
    if (data.sessionId === sessionId.value) {
      // 是当前会话的消息，添加到列表
      messages.value.push(data)
      scrollToBottom()
      
      // 标记为已读
      if (data.senderId !== currentUserId.value) {
        markAsRead(data.id)
      }
    }
  })
  
  // 监听已读回执
  chatWS.onMessage('READ_RECEIPT', (data) => {
    // 更新消息状态
    const msg = messages.value.find(m => m.id === data.messageId)
    if (msg) {
      msg.status = 3
    }
  })
}

onMounted(async () => {
  // 确保用户信息已加载
  if (!userStore.userInfo || !userStore.userInfo.id) {
    console.log('用户信息未加载，尝试获取...')
    try {
      await userStore.fetchUserInfo()
      console.log('用户信息加载成功:', userStore.userInfo)
    } catch (error) {
      console.error('获取用户信息失败:', error)
      ElMessage.error('获取用户信息失败，请重新登录')
      router.push('/login')
      return
    }
  }
  
  console.log('当前用户ID:', currentUserId.value)
  
  // 加载会话详情
  await loadSessionDetail()
  
  // 加载消息历史
  await loadMessages()
  
  // 重置未读数
  await resetUnread(sessionId.value)
  
  // 设置WebSocket监听
  setupWebSocket()
})

onUnmounted(() => {
  // 清理
  contextMenuVisible.value = false
})

// 点击其他地方关闭菜单
document.addEventListener('click', () => {
  contextMenuVisible.value = false
})
</script>

<style scoped>
.chat-room-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
  height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
}

.header-card {
  margin-bottom: 12px;
  flex-shrink: 0;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.header-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  letter-spacing: 0.3px;
}

.user-status {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 2px;
}

.online-text {
  color: #67c23a;
  font-weight: 500;
}

.offline-text {
  color: #909399;
}

.job-info {
  flex-shrink: 0;
}

.message-list-card {
  flex: 1;
  margin-bottom: 12px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.message-list {
  height: 100%;
  overflow-y: auto;
  padding: 20px;
  background: linear-gradient(to bottom, #fafbfc 0%, #f5f7fa 100%);
}

/* 美化滚动条 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: transparent;
}

.message-list::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
  transition: background 0.3s;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc;
}

.messages {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  margin-bottom: 4px;
  animation: messageSlideIn 0.3s ease-out;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 对方消息 - 左边 */
.message-other {
  display: flex;
  gap: 12px;
  max-width: 65%;
  align-items: flex-start;
}

/* 自己消息 - 右边 */
.message-self-content {
  display: flex;
  gap: 12px;
  max-width: 65%;
  margin-left: auto; /* 靠右对齐 */
  flex-direction: row-reverse; /* 反转顺序：头像在右，内容在左 */
  align-items: flex-start;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-width: 100%;
}

.message-sender {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
  padding-left: 4px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  word-break: break-word;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.2s ease;
  line-height: 1.6;
}

.message-bubble:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-1px);
}

/* 对方消息气泡 - 左上角直角 */
.message-bubble-other {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  color: #303133;
  border-top-left-radius: 4px;
  border: 1px solid #e4e7ed;
}

/* 自己消息气泡 - 右上角直角 */
.message-bubble-self {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  border-top-right-radius: 4px;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.25);
}

.message-text {
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
}

.message-recalled {
  font-size: 13px;
  color: #909399;
  font-style: italic;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
}

.message-time {
  font-size: 11px;
  color: #c0c4cc;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 4px;
}

/* 自己消息的时间靠右对齐 */
.message-self-content .message-time {
  justify-content: flex-end;
}

.read-status {
  display: flex;
  align-items: center;
  gap: 3px;
  font-weight: 500;
}

.load-more {
  text-align: center;
  padding: 15px;
}

.input-card {
  flex-shrink: 0;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.input-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tip-text {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

.context-menu {
  position: fixed;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  z-index: 9999;
  min-width: 140px;
  overflow: hidden;
  animation: contextMenuFadeIn 0.2s ease-out;
}

@keyframes contextMenuFadeIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.menu-item {
  padding: 12px 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
  transition: all 0.2s ease;
  font-weight: 500;
}

.menu-item:hover {
  background-color: #f5f7fa;
  color: #f56c6c;
}
</style>
