<template>
  <div class="resume-optimize-container">
    <el-card class="optimize-card">
      <template #header>
        <div class="card-header">
          <span>AI简历优化助手</span>
          <el-tag type="danger">智能提升</el-tag>
        </div>
      </template>

      <!-- 选择优化类型 -->
      <el-form :model="form" label-width="120px" class="optimize-form">
        <el-form-item label="选择简历">
          <el-select 
            v-model="form.resumeId" 
            placeholder="请选择要优化的简历"
            style="width: 100%"
          >
            <el-option
              v-for="resume in resumeList"
              :key="resume.id"
              :label="resume.name || `简历${resume.id}`"
              :value="resume.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="优化类型">
          <el-radio-group v-model="form.optimizationType">
            <el-radio-button label="completeness">完整性优化</el-radio-button>
            <el-radio-button label="quality">质量提升</el-radio-button>
            <el-radio-button label="targeted">针对性优化</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="优化内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            :placeholder="getPlaceholderText(form.optimizationType)"
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            size="large"
            :loading="optimizing"
            :disabled="!form.resumeId || !form.optimizationType"
            @click="handleOptimize"
            style="width: 100%"
          >
            {{ optimizing ? '优化中...' : '开始智能优化' }}
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 优化进度 -->
      <el-alert
        v-if="optimizing"
        title="AI正在智能优化您的简历内容，请稍候..."
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 20px"
      >
        <template #default>
          <el-progress :percentage="progress" :stroke-width="8" />
        </template>
      </el-alert>

      <!-- 优化结果 -->
      <div v-if="optimizationResult" class="result-section">
        <el-divider content-position="left">优化建议</el-divider>

        <!-- 优化前后对比 -->
        <div class="comparison-section">
          <el-row :gutter="20">
            <el-col :span="12">
              <h3>优化前</h3>
              <el-card class="original-card">
                <div class="content-text">{{ optimizationResult.originalContent }}</div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <h3>优化后</h3>
              <el-card class="optimized-card">
                <div class="content-text optimized">{{ optimizationResult.optimizedContent }}</div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 优化建议列表 -->
        <div v-if="optimizationResult.suggestions && optimizationResult.suggestions.length" class="suggestions-block">
          <h3><el-icon color="#67c23a"><circle-check /></el-icon> 优化要点</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(suggestion, index) in optimizationResult.suggestions"
              :key="index"
              type="success"
              :icon="CircleCheck"
            >
              {{ suggestion }}
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 优化统计 -->
        <el-descriptions title="优化统计" :column="3" border style="margin-top: 20px">
          <el-descriptions-item label="优化类型">
            <el-tag>{{ getOptimizationTypeText(optimizationResult.optimizationType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否采纳">
            <el-tag :type="optimizationResult.isAccepted ? 'success' : 'info'">
              {{ optimizationResult.isAccepted ? '已采纳' : '未采纳' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="优化时间">
            {{ formatTime(optimizationResult.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="result-actions">
          <el-button 
            type="success" 
            :disabled="optimizationResult.isAccepted"
            @click="handleAccept"
          >
            采纳优化建议
          </el-button>
          <el-button @click="handleRegenerate">重新生成</el-button>
          <el-button @click="optimizationResult = null">清除结果</el-button>
        </div>
      </div>

      <!-- 历史优化记录 -->
      <div v-if="historyList.length" class="history-section">
        <el-divider content-position="left">历史优化记录</el-divider>
        
        <el-table :data="historyList" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="optimizationType" label="优化类型" width="150">
            <template #default="{ row }">
              <el-tag>{{ getOptimizationTypeText(row.optimizationType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isAccepted" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isAccepted ? 'success' : 'info'" size="small">
                {{ row.isAccepted ? '已采纳' : '未采纳' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="优化时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button link type="primary" @click="viewHistoryDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getResumeList } from '@/api/resume'
import { optimizeResume, acceptOptimization, getOptimization } from '@/api/ai'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const form = ref({
  resumeId: null,
  optimizationType: 'completeness',
  content: ''
})

const resumeList = ref([])
const optimizing = ref(false)
const progress = ref(0)
const optimizationResult = ref(null)
const historyList = ref([])
let progressTimer = null

// 获取简历列表
const fetchResumeList = async () => {
  try {
    const res = await getResumeList()
    if (res.code === 200) {
      resumeList.value = res.data
    }
  } catch (error) {
    console.error('获取简历列表失败', error)
  }
}

// 确保用户信息已加载
const ensureUserInfo = async () => {
  if (!userStore.userInfo || !userStore.userInfo.id) {
    if (userStore.token) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        console.error('获取用户信息失败', error)
        ElMessage.error('获取用户信息失败，请重新登录')
        router.push('/login')
        throw new Error('用户信息缺失')
      }
    } else {
      ElMessage.error('请先登录')
      router.push('/login')
      throw new Error('未登录')
    }
  }
}

// 获取历史优化记录（示例数据）
const fetchHistoryList = async () => {
  // TODO: 调用真实的历史记录API
  historyList.value = []
}

// 开始优化
const handleOptimize = async () => {
  if (!form.value.resumeId) {
    ElMessage.warning('请选择简历')
    return
  }

  // 验证内容输入
  if (!form.value.content || form.value.content.trim() === '') {
    ElMessage.warning('请输入待优化的内容')
    return
  }

  // 确保用户信息已加载
  try {
    await ensureUserInfo()
  } catch (error) {
    return
  }

  optimizing.value = true
  progress.value = 0
  startProgress()

  try {
    const res = await optimizeResume(
      form.value.resumeId,
      form.value.optimizationType,
      form.value.content,
      userStore.userInfo.id
    )
    
    if (res.code === 200) {
      optimizationResult.value = res.data
      ElMessage.success('优化完成')
      
      // 刷新历史记录
      fetchHistoryList()
    }
  } catch (error) {
    ElMessage.error(error.message || '优化失败')
  } finally {
    optimizing.value = false
    stopProgress()
  }
}

// 采纳优化建议
const handleAccept = async () => {
  // 确保用户信息已加载
  try {
    await ensureUserInfo()
  } catch (error) {
    return
  }

  try {
    const res = await acceptOptimization(optimizationResult.value.id, userStore.userInfo.id)
    if (res.code === 200) {
      optimizationResult.value.isAccepted = true
      ElMessage.success('已采纳优化建议')
      
      // TODO: 实现将优化内容应用到简历的逻辑
      // applyOptimizationToResume(optimizationResult.value)
    }
  } catch (error) {
    ElMessage.error(error.message || '采纳失败')
  }
}

// 重新生成
const handleRegenerate = () => {
  optimizationResult.value = null
  handleOptimize()
}

// 查看历史详情
const viewHistoryDetail = async (record) => {
  try {
    const res = await getOptimization(record.id)
    if (res.code === 200) {
      optimizationResult.value = res.data
      ElMessage.success('加载历史记录成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  }
}

// 启动进度条
const startProgress = () => {
  progressTimer = setInterval(() => {
    if (progress.value < 90) {
      progress.value += 5
    }
  }, 300)
}

// 停止进度条
const stopProgress = () => {
  if (progressTimer) {
    clearInterval(progressTimer)
    progressTimer = null
  }
  progress.value = 100
}

// 获取优化类型文本
const getOptimizationTypeText = (type) => {
  const typeMap = {
    completeness: '完整性优化',
    quality: '质量提升',
    targeted: '针对性优化'
  }
  return typeMap[type] || type
}

// 获取输入框占位符文本
const getPlaceholderText = (type) => {
  const placeholderMap = {
    completeness: '请输入需要补充或完善的简历内容，例如：自我介绍、工作经历描述等',
    quality: '请输入需要优化的简历内容，AI将提升表达的专业性和吸引力',
    targeted: '请输入目标岗位描述，AI将根据岗位要求针对性优化您的简历'
  }
  return placeholderMap[type] || '请输入待优化的内容'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(async () => {
  try {
    await ensureUserInfo()
    await fetchResumeList()
    await fetchHistoryList()
    
    // 从路由参数获取初始值
    if (route.query.resumeId) {
      form.value.resumeId = Number(route.query.resumeId)
    }
    
    if (route.query.suggestions) {
      try {
        const suggestions = JSON.parse(route.query.suggestions)
        form.value.content = suggestions.join('\n')
        form.value.optimizationType = 'targeted'
      } catch (e) {
        console.error('解析建议失败', e)
      }
    }
  } catch (error) {
    console.error('初始化失败', error)
  }
})
</script>

<style scoped>
.resume-optimize-container {
  padding: 20px;
}

.optimize-card {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.optimize-form {
  margin-top: 20px;
}

.result-section {
  margin-top: 30px;
}

.comparison-section {
  margin-bottom: 30px;
}

.comparison-section h3 {
  margin-bottom: 10px;
  color: #303133;
  font-size: 16px;
}

.content-text {
  line-height: 1.8;
  color: #606266;
  min-height: 150px;
  white-space: pre-wrap;
}

.content-text.optimized {
  color: #67c23a;
  background: #f0f9ff;
  padding: 10px;
  border-radius: 4px;
}

.suggestions-block {
  margin-top: 30px;
}

.suggestions-block h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.result-actions {
  margin-top: 30px;
  text-align: center;
}

.history-section {
  margin-top: 40px;
}
</style>
