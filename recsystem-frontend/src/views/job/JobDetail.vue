<template>
  <div class="job-detail-page" v-loading="loading">
    <el-card v-if="jobDetail" class="detail-card">
      <!-- 岗位头部信息 -->
      <div class="job-header">
        <h1 class="job-title">{{ jobDetail.title }}</h1>
        <div class="job-meta">
          <span class="salary">
            ¥{{ formatSalary(jobDetail.salaryMin) }}-{{ formatSalary(jobDetail.salaryMax) }}/{{ jobDetail.salaryUnit }}
          </span>
          <el-tag type="success" size="large">{{ jobDetail.city }}</el-tag>
          <el-tag v-if="jobDetail.experienceRequired" size="large">
            {{ jobDetail.experienceRequired }}
          </el-tag>
          <el-tag v-if="jobDetail.educationRequired" size="large">
            {{ jobDetail.educationRequired }}
          </el-tag>
          <el-tag v-if="jobDetail.jobType" type="warning" size="large">
            {{ jobDetail.jobType }}
          </el-tag>
        </div>
      </div>

      <!-- 匹配度（如果登录且有匹配度） -->
      <div v-if="jobDetail.matchScore !== null && jobDetail.matchScore !== undefined" class="match-score">
        <div class="score-header">
          <span class="label">岗位匹配度</span>
          <span class="value" :style="{ color: getScoreColor(jobDetail.matchScore) }">
            {{ jobDetail.matchScore.toFixed(1) }}%
          </span>
        </div>
        <el-progress
          :percentage="jobDetail.matchScore"
          :color="getScoreColor(jobDetail.matchScore)"
          :stroke-width="8"
        />
      </div>

      <!-- 技能标签 -->
      <div v-if="jobDetail.skillTags && jobDetail.skillTags.length > 0" class="skill-tags">
        <span class="label">技能要求：</span>
        <el-tag
          v-for="tag in jobDetail.skillTags"
          :key="tag"
          class="skill-tag"
          effect="plain"
        >
          {{ tag }}
        </el-tag>
      </div>

      <!-- 其他标签 -->
      <div v-if="jobDetail.tags" class="other-tags">
        <el-tag
          v-for="tag in jobDetail.tags.split(',')"
          :key="tag"
          type="danger"
          effect="dark"
          size="small"
        >
          {{ tag }}
        </el-tag>
      </div>

      <!-- 基本信息 -->
      <el-descriptions :column="2" border class="basic-info">
        <el-descriptions-item label="招聘人数">
          {{ jobDetail.recruitNumber || 1 }}人
        </el-descriptions-item>
        <el-descriptions-item label="发布日期">
          {{ formatDate(jobDetail.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="刷新时间">
          {{ formatTime(jobDetail.refreshTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="截止日期">
          {{ jobDetail.deadline ? formatDate(jobDetail.deadline) : '长期有效' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 职位描述 -->
      <div class="section">
        <h3 class="section-title">
          <el-icon><Document /></el-icon>
          职位描述
        </h3>
        <div class="content" v-html="formatContent(jobDetail.description)"></div>
      </div>

      <!-- 职位要求 -->
      <div class="section">
        <h3 class="section-title">
          <el-icon><List /></el-icon>
          职位要求
        </h3>
        <div class="content" v-html="formatContent(jobDetail.requirements)"></div>
      </div>

      <!-- 福利待遇 -->
      <div v-if="jobDetail.welfare" class="section">
        <h3 class="section-title">
          <el-icon><Present /></el-icon>
          福利待遇
        </h3>
        <div class="welfare-tags">
          <el-tag
            v-for="welfare in jobDetail.welfare.split(',')"
            :key="welfare"
            type="warning"
            effect="plain"
            size="large"
          >
            {{ welfare }}
          </el-tag>
        </div>
      </div>

      <!-- 工作地址 -->
      <div v-if="jobDetail.address" class="section">
        <h3 class="section-title">
          <el-icon><Location /></el-icon>
          工作地址
        </h3>
        <div class="address">
          <el-icon><LocationInformation /></el-icon>
          {{ jobDetail.city }} {{ jobDetail.address }}
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button size="large" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
        <el-button type="success" size="large" @click="handleChat" v-if="isLoggedIn && !isEnterprise">
          <el-icon><ChatDotRound /></el-icon>
          立即沟通
        </el-button>
        <el-button type="primary" size="large" @click="handleApply" v-if="isLoggedIn && !isEnterprise">
          <el-icon><Position /></el-icon>
          立即投递
        </el-button>
      </div>
    </el-card>

    <!-- 选择简历对话框 -->
    <el-dialog
      v-model="applyDialogVisible"
      title="投递简历"
      width="600px"
    >
      <el-form label-width="100px">
        <el-form-item label="应聘岗位">
          <el-input :value="jobDetail?.title" disabled />
        </el-form-item>
        
        <el-form-item label="选择简历" required>
          <el-select
            v-model="selectedResumeId"
            placeholder="请选择简历"
            style="width: 100%"
          >
            <el-option
              v-for="resume in resumeList"
              :key="resume.id"
              :label="resume.name || '未命名简历'"
              :value="resume.id"
            >
              <div class="resume-option">
                <span>{{ resume.name || '未命名简历' }}</span>
                <el-tag v-if="resume.isDefault === 1" type="success" size="small">默认</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="求职信">
          <el-input
            v-model="coverLetter"
            type="textarea"
            :rows="4"
            placeholder="请输入求职信（可选），简要说明您的优势和对该岗位的兴趣..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApply" :loading="submitting">
          确认投递
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document,
  List,
  Present,
  Location,
  LocationInformation,
  ArrowLeft,
  Position,
  ChatDotRound
} from '@element-plus/icons-vue'
import { getJobDetail } from '@/api/job'
import { applyJob } from '@/api/application'
import { getResumeList } from '@/api/resume'
import { createSession } from '@/api/chat'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const jobDetail = ref(null)

// 计算属性
const isLoggedIn = computed(() => !!userStore.token)
const isEnterprise = computed(() => userStore.userInfo?.userType === 2)

// 投递相关
const applyDialogVisible = ref(false)
const resumeList = ref([])
const selectedResumeId = ref(null)
const coverLetter = ref('')
const submitting = ref(false)

onMounted(() => {
  loadJobDetail()
})

const loadJobDetail = async () => {
  loading.value = true
  try {
    const res = await getJobDetail(route.params.id)
    jobDetail.value = res.data
  } catch (error) {
    ElMessage.error('加载岗位详情失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const formatContent = (content) => {
  if (!content) return ''
  // 将换行符转换为<br>
  return content.replace(/\n/g, '<br>')
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatTime = (time) => {
  if (!time) return '-'
  const now = new Date()
  const target = new Date(time)
  const diff = now - target

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return target.toLocaleDateString('zh-CN')
  }
}

const formatSalary = (salary) => {
  if (!salary) return '0'
  return salary >= 10000 ? (salary / 10000).toFixed(1) + 'W' : salary
}

const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const goBack = () => {
  router.back()
}

const handleApply = async () => {
  // 1. 检查是否登录
  if (!userStore.token) {
    ElMessageBox.confirm('登录后才能投递简历，是否前往登录？', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {})
    return
  }
  
  // 2. 检查用户类型（仅求职者可投递）
  if (userStore.userInfo?.userType === 2) {
    ElMessage.warning('企业用户不能投递简历')
    return
  }
  
  // 3. 加载简历列表
  try {
    const res = await getResumeList()
    if (res.code === 200 && res.data && res.data.length > 0) {
      resumeList.value = res.data
      // 默认选中默认简历
      const defaultResume = res.data.find(r => r.isDefault === 1)
      selectedResumeId.value = defaultResume ? defaultResume.id : res.data[0].id
      applyDialogVisible.value = true
    } else {
      ElMessageBox.confirm('您还没有简历，是否先去创建简历？', '提示', {
        confirmButtonText: '去创建',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        router.push('/resume/edit')
      }).catch(() => {})
    }
  } catch (error) {
    console.error('加载简历列表失败:', error)
    ElMessage.error('加载简历列表失败')
  }
}

// 确认投递
const confirmApply = async () => {
  if (!selectedResumeId.value) {
    ElMessage.warning('请选择一份简历')
    return
  }
  
  submitting.value = true
  try {
    const data = {
      jobId: jobDetail.value.id,
      resumeId: selectedResumeId.value,
      coverLetter: coverLetter.value || undefined
    }
    
    const res = await applyJob(data)
    if (res.code === 200) {
      ElMessage.success('投递成功！')
      applyDialogVisible.value = false
      // 跳转到投递列表
      router.push('/application/list')
    }
  } catch (error) {
    console.error('投递失败:', error)
    ElMessage.error(error.message || '投递失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 立即沟通
const handleChat = async () => {
  // 1. 检查是否登录
  if (!isLoggedIn.value) {
    ElMessageBox.confirm('登录后才能与 HR 沟通，是否前往登录？', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {})
    return
  }
  
  // 2. 检查用户类型（仅求职者可发起聊天）
  if (isEnterprise.value) {
    ElMessage.warning('企业用户不能主动发起聊天')
    return
  }
  
  // 3. 获取岗位的HR ID
  const hrId = jobDetail.value?.hrId || jobDetail.value?.companyId
  if (!hrId) {
    ElMessage.error('岗位信息不完整')
    return
  }
  
  try {
    loading.value = true
    
    // 4. 创建或获取会话
    const res = await createSession({
      hrId: hrId,  // 优先使用 hrId，如果没有则使用 companyId
      jobId: jobDetail.value.id,
      applicationId: null
    })
    
    if (res.code === 200) {
      const sessionId = res.data
      ElMessage.success('正在跳转到聊天页面...')
      // 5. 跳转到聊天页面
      router.push(`/chat/${sessionId}`)
    }
  } catch (error) {
    console.error('创建会话失败:', error)
    ElMessage.error(error.message || '创建会话失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.job-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.detail-card {
  max-width: 900px;
  margin: 0 auto;

  :deep(.el-card__body) {
    padding: 24px;
  }
}

.job-header {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 2px solid #ebeef5;

  .job-title {
    font-size: 26px;
    font-weight: bold;
    margin-bottom: 16px;
    color: #303133;
    line-height: 1.4;
  }

  .job-meta {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;

    .salary {
      font-size: 24px;
      color: #f56c6c;
      font-weight: bold;
      margin-right: 8px;
    }
  }
}

.match-score {
  margin: 20px 0;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;

  .score-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    color: white;

    .label {
      font-size: 16px;
      font-weight: 500;
    }

    .value {
      font-size: 24px;
      font-weight: bold;
    }
  }

  :deep(.el-progress__text) {
    color: white !important;
  }
}

.skill-tags {
  margin: 16px 0;
  display: flex;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 8px;

  .label {
    font-weight: bold;
    color: #606266;
    font-size: 14px;
    line-height: 32px;
  }

  .skill-tag {
    margin: 0;
  }
}

.other-tags {
  margin-bottom: 20px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.basic-info {
  margin: 20px 0;

  :deep(.el-descriptions__label) {
    font-weight: 500;
    width: 100px;
  }
}

.section {
  margin: 28px 0;

  .section-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 8px;

    &::before {
      content: '';
      display: inline-block;
      width: 4px;
      height: 18px;
      background: #409eff;
      border-radius: 2px;
    }
  }

  .content {
    line-height: 1.8;
    color: #606266;
    font-size: 15px;
    padding-left: 12px;
  }
}

.welfare-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding-left: 12px;
}

.address {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 12px;
}

.action-bar {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  gap: 16px;

  .el-button {
    flex: 1;
    max-width: 200px;
  }
}

.resume-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}
</style>
