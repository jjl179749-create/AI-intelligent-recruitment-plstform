<template>
  <!-- 全屏页面（登录/注册） -->
  <router-view v-if="isFullScreen" />
  
  <!-- 带导航栏的布局 -->
  <div v-else class="layout-container">
    <!-- 顶部导航栏 -->
    <el-header class="layout-header">
      <div class="header-content">
        <div class="logo" @click="goToHome">
          <el-icon size="24"><Briefcase /></el-icon>
          <span>AI招聘系统</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          class="header-menu"
        >
          <el-menu-item index="/jobs">
            <el-icon><Briefcase /></el-icon>
            <span>岗位列表</span>
          </el-menu-item>
          
          <el-menu-item v-if="isLoggedIn && isEnterprise" index="/job-manage">
            <el-icon><Management /></el-icon>
            <span>岗位管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isLoggedIn" index="/resume/list">
            <el-icon><Document /></el-icon>
            <span>我的简历</span>
          </el-menu-item>
          
          <el-menu-item v-if="isLoggedIn && !isEnterprise" index="/application/list">
            <el-icon><Postcard /></el-icon>
            <span>我的投递</span>
          </el-menu-item>
          
          <el-menu-item v-if="isLoggedIn && isEnterprise" index="/application/hr-manage">
            <el-icon><Tickets /></el-icon>
            <span>投递管理</span>
          </el-menu-item>
          
          <!-- 聊天功能菜单 -->
          <el-menu-item v-if="isLoggedIn" index="/chat">
            <el-icon><ChatDotRound /></el-icon>
            <span>我的消息</span>
          </el-menu-item>
          
          <!-- AI功能菜单 -->
          <el-sub-menu v-if="isLoggedIn && !isEnterprise" index="ai">
            <template #title>
              <el-icon><MagicStick /></el-icon>
              <span>AI助手</span>
            </template>
            <el-menu-item index="/ai/parse">
              <el-icon><DocumentChecked /></el-icon>
              <span>简历解析</span>
            </el-menu-item>
            <el-menu-item index="/ai/match">
              <el-icon><DataAnalysis /></el-icon>
              <span>人岗匹配</span>
            </el-menu-item>
            <el-menu-item index="/ai/optimize">
              <el-icon><EditPen /></el-icon>
              <span>简历优化</span>
            </el-menu-item>
          </el-sub-menu>
          
          <el-menu-item v-if="isLoggedIn" index="/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
        
        <div class="user-info">
          <template v-if="isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="password">
                    <el-icon><Lock /></el-icon>
                    修改密码
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="goToLogin">登录</el-button>
            <el-button @click="goToRegister">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    
    <!-- 主内容区 -->
    <el-main class="layout-main">
      <router-view />
    </el-main>
    
    <!-- AI智能助手 -->
    <AiAssistant v-if="isLoggedIn && !isEnterprise" />
  </div>
</template>

<script setup>
import { computed, watch, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Briefcase, Management, Document, Postcard, Tickets, User, ArrowDown, Lock, SwitchButton, MagicStick, DocumentChecked, DataAnalysis, EditPen, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import AiAssistant from '@/components/AiAssistant.vue'
import chatWS from '@/utils/websocket'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 计算属性
const isFullScreen = computed(() => route.meta.fullScreen === true)
const isLoggedIn = computed(() => !!userStore.token)
const isEnterprise = computed(() => userStore.userInfo?.userType === 2)
const activeMenu = computed(() => route.path)

// 监听登录状态，自动连接/断开WebSocket
watch(isLoggedIn, (newValue) => {
  if (newValue && userStore.token) {
    // 用户登录，建立WebSocket连接（如果未连接）
    if (!chatWS.getConnectedStatus()) {
      console.log('用户已登录，建立WebSocket连接')
      chatWS.connect(userStore.token)
    } else {
      console.log('WebSocket已连接，跳过')
    }
  } else {
    // 用户登出，断开WebSocket连接
    console.log('用户已登出，断开WebSocket连接')
    chatWS.disconnect()
  }
}, { immediate: true })

// 组件挂载时，如果已有token且未连接则连接（处理页面刷新情况）
onMounted(() => {
  if (userStore.token && !chatWS.getConnectedStatus()) {
    console.log('检测到已有token，建立WebSocket连接')
    chatWS.connect(userStore.token)
  } else if (chatWS.getConnectedStatus()) {
    console.log('WebSocket已连接，无需重复连接')
  }
})

// 导航方法
const goToHome = () => {
  router.push('/jobs')
}

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

// 下拉菜单命令处理
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'password':
      router.push('/change-password')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 退出登录
const handleLogout = () => {
  // 先断开WebSocket
  chatWS.disconnect()
  // 再清除登录状态
  userStore.logout()
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped lang="scss">
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  
  .header-content {
    max-width: 1400px;
    margin: 0 auto;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: bold;
    color: #409eff;
    cursor: pointer;
    transition: opacity 0.3s;
    
    &:hover {
      opacity: 0.8;
    }
  }
  
  .header-menu {
    flex: 1;
    border-bottom: none;
    margin: 0 40px;
    
    :deep(.el-menu-item) {
      height: 60px;
      line-height: 60px;
      
      &.is-active {
        background: #ecf5ff;
        color: #409eff;
      }
      
      &:hover {
        background: #f5f7fa;
      }
    }
  }
  
  .user-info {
    .user-dropdown {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      transition: background 0.3s;
      
      &:hover {
        background: #f5f7fa;
      }
      
      .username {
        font-size: 14px;
        color: #303133;
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }
}

.layout-main {
  flex: 1;
  background: #f5f7fa;
  padding: 0;
}
</style>
