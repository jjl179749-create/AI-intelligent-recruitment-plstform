<template>
  <div class="chat-list-container">
    <el-card class="header-card">
      <div class="header-content">
        <h2>💬 我的消息</h2>
        <el-badge :value="totalUnread" :hidden="totalUnread === 0" class="unread-badge">
          <el-button type="primary" @click="refreshSessions">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </el-badge>
      </div>
    </el-card>

    <el-card class="session-list-card">
      <el-empty v-if="sessions.length === 0 && !loading" description="暂无会话" />
      
      <el-skeleton v-if="loading" :rows="5" animated />
      
      <div v-else class="session-list">
        <div
          v-for="session in sessions"
          :key="session.sessionId"
          class="session-item"
          :class="{ active: currentSessionId === session.sessionId }"
          @click="enterChat(session)"
        >
          <div class="session-avatar">
            <el-avatar :size="50" :src="session.otherUserAvatar">
              {{ session.otherUserName?.charAt(0) || 'U' }}
            </el-avatar>
            <span
              v-if="session.isOnline"
              class="online-indicator"
              title="在线"
            ></span>
          </div>
          
          <div class="session-info">
            <div class="session-header">
              <span class="session-name">{{ session.otherUserName }}</span>
              <span class="session-time">{{ formatTime(session.lastMessageTime) }}</span>
            </div>
            
            <div class="session-job" v-if="session.jobTitle">
              <el-tag size="small" type="info">{{ session.jobTitle }}</el-tag>
            </div>
            
            <div class="session-footer">
              <span class="last-message">{{ session.lastMessage || '暂无消息' }}</span>
              <el-badge
                v-if="session.unreadCount > 0"
                :value="session.unreadCount"
                :max="99"
                class="unread-count"
              />
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadSessions"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getSessions, getUnreadCount } from '@/api/chat'
import chatWS from '@/utils/websocket'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 数据
const sessions = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(20)
const total = ref(0)
const unreadCounts = ref({})
const currentSessionId = ref(null)

// 总未读数
const totalUnread = computed(() => {
  return Object.values(unreadCounts.value).reduce((sum, count) => sum + count, 0)
})

// 加载会话列表
const loadSessions = async () => {
  loading.value = true
  try {
    const res = await getSessions({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    
    if (res.code === 200) {
      sessions.value = res.data.records || res.data || []
      total.value = res.data.total || sessions.value.length
    }
  } catch (error) {
    console.error('加载会话列表失败:', error)
    ElMessage.error('加载会话列表失败')
  } finally {
    loading.value = false
  }
}

// 加载未读数
const loadUnreadCounts = async () => {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCounts.value = res.data || {}
    }
  } catch (error) {
    console.error('加载未读数失败:', error)
  }
}

// 刷新会话
const refreshSessions = async () => {
  await Promise.all([loadSessions(), loadUnreadCounts()])
  ElMessage.success('刷新成功')
}

// 进入聊天
const enterChat = (session) => {
  currentSessionId.value = session.sessionId
  router.push(`/chat/${session.sessionId}`)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  // 今天
  if (diff < 24 * 60 * 60 * 1000 && date.getDate() === now.getDate()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  
  // 昨天
  if (diff < 48 * 60 * 60 * 1000) {
    return '昨天'
  }
  
  // 更早
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

// WebSocket消息处理
const setupWebSocket = () => {
  // 监听新消息
  chatWS.onMessage('TEXT', (data) => {
    // 如果收到新消息，刷新会话列表
    if (data.sessionId) {
      loadSessions()
      loadUnreadCounts()
    }
  })
  
  // 监听已读回执
  chatWS.onMessage('READ_RECEIPT', () => {
    loadUnreadCounts()
  })
}

onMounted(() => {
  loadSessions()
  loadUnreadCounts()
  setupWebSocket()
})
</script>

<style scoped>
.chat-list-container {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.unread-badge {
  margin-left: 10px;
}

.session-list-card {
  min-height: 500px;
}

.session-list {
  max-height: 600px;
  overflow-y: auto;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: all 0.3s;
}

.session-item:hover {
  background-color: #f5f7fa;
}

.session-item.active {
  background-color: #ecf5ff;
  border-left: 3px solid #409eff;
}

.session-avatar {
  position: relative;
  margin-right: 15px;
}

.online-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background-color: #67c23a;
  border: 2px solid #fff;
  border-radius: 50%;
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.session-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.session-time {
  font-size: 12px;
  color: #909399;
}

.session-job {
  margin-bottom: 5px;
}

.session-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-message {
  flex: 1;
  font-size: 14px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-count {
  margin-left: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
