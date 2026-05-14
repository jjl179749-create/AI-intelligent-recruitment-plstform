<template>
  <div class="resume-parse-container">
    <el-card class="parse-card">
      <template #header>
        <div class="card-header">
          <span>AI简历智能解析</span>
          <el-tag type="success" v-if="userStore.userInfo?.isVip">VIP用户</el-tag>
        </div>
      </template>

      <!-- 解析方式选择 -->
      <el-tabs v-model="activeTab" class="parse-tabs">
        <!-- 上传文件解析 -->
        <el-tab-pane label="上传文件解析" name="upload">
          <div class="upload-section">
            <el-upload
              class="upload-demo"
              drag
              :auto-upload="false"
              :on-change="handleFileChange"
              :file-list="fileList"
              accept=".pdf,.doc,.docx"
              :limit="1"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                拖拽文件到此处或 <em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持 PDF、Word 格式，文件大小不超过 10MB
                </div>
              </template>
            </el-upload>

            <el-button 
              type="primary" 
              size="large"
              :loading="parsing"
              :disabled="!selectedFile"
              @click="handleParseFile"
              style="margin-top: 20px; width: 100%"
            >
              {{ parsing ? '解析中...' : '开始智能解析' }}
            </el-button>
          </div>
        </el-tab-pane>

        <!-- 已有简历解析 -->
        <el-tab-pane label="已有简历解析" name="existing">
          <div class="existing-section">
            <el-select 
              v-model="selectedResumeId" 
              placeholder="请选择要解析的简历"
              style="width: 100%; margin-bottom: 20px"
            >
              <el-option
                v-for="resume in resumeList"
                :key="resume.id"
                :label="resume.name || `简历${resume.id}`"
                :value="resume.id"
              />
            </el-select>

            <el-button 
              type="primary" 
              size="large"
              :loading="parsing"
              :disabled="!selectedResumeId"
              @click="handleParseExisting"
              style="width: 100%"
            >
              {{ parsing ? '解析中...' : '开始智能解析' }}
            </el-button>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 解析进度提示 -->
      <el-alert
        v-if="parsing"
        title="AI正在智能解析您的简历，请稍候..."
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 20px"
      >
        <template #default>
          <el-progress :percentage="progress" :stroke-width="8" />
        </template>
      </el-alert>

      <!-- 解析结果展示 -->
      <div v-if="parseResult" class="result-section">
        <el-divider content-position="left">解析结果</el-divider>

        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="姓名">{{ parseResult.name }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ parseResult.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ parseResult.email }}</el-descriptions-item>
          <el-descriptions-item label="城市">{{ parseResult.city }}</el-descriptions-item>
        </el-descriptions>

        <!-- 教育经历 -->
        <div v-if="parseResult.educations && parseResult.educations.length" class="result-block">
          <h3>教育经历</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(edu, index) in parseResult.educations"
              :key="index"
              :timestamp="`${edu.startDate} - ${edu.endDate}`"
              placement="top"
            >
              <el-card>
                <h4>{{ edu.school }}</h4>
                <p><strong>专业：</strong>{{ edu.major }}</p>
                <p><strong>学历：</strong>{{ edu.degree }}</p>
                <p v-if="edu.gpa"><strong>GPA：</strong>{{ edu.gpa }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 工作经历 -->
        <div v-if="parseResult.workExperiences && parseResult.workExperiences.length" class="result-block">
          <h3>工作经历</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(work, index) in parseResult.workExperiences"
              :key="index"
              :timestamp="`${work.startDate} - ${work.endDate}`"
              placement="top"
            >
              <el-card>
                <h4>{{ work.company }} - {{ work.position }}</h4>
                <p v-if="work.department"><strong>部门：</strong>{{ work.department }}</p>
                <p v-if="work.description"><strong>工作描述：</strong>{{ work.description }}</p>
                <p v-if="work.achievements"><strong>主要成就：</strong>{{ work.achievements }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 项目经历 -->
        <div v-if="parseResult.projects && parseResult.projects.length" class="result-block">
          <h3>项目经历</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(project, index) in parseResult.projects"
              :key="index"
              placement="top"
            >
              <el-card>
                <h4>{{ project.projectName }}</h4>
                <p v-if="project.role"><strong>担任角色：</strong>{{ project.role }}</p>
                <p v-if="project.techStack"><strong>技术栈：</strong>{{ project.techStack }}</p>
                <p v-if="project.description"><strong>项目描述：</strong>{{ project.description }}</p>
                <p v-if="project.achievements"><strong>项目成果：</strong>{{ project.achievements }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 技能清单 -->
        <div v-if="parseResult.skills && parseResult.skills.length" class="result-block">
          <h3>技能清单</h3>
          <el-tag
            v-for="(skill, index) in parseResult.skills"
            :key="index"
            :type="getSkillType(skill.proficiency)"
            style="margin: 5px"
          >
            {{ skill.skillName }} ({{ skill.category }})
          </el-tag>
        </div>

        <div class="result-actions">
          <el-button type="primary" @click="handleSaveToResume">保存到简历</el-button>
          <el-button @click="handleReparse">重新解析</el-button>
          <el-button @click="parseResult = null">清除结果</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getResumeList } from '@/api/resume'
import { parseResumeAsync, parseResumeSync, getParseResult, reparseResume } from '@/api/ai'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('upload')
const fileList = ref([])
const selectedFile = ref(null)
const selectedResumeId = ref(null)
const resumeList = ref([])
const parsing = ref(false)
const progress = ref(0)
const parseResult = ref(null)
const currentLogId = ref(null)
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
    // 如果有token但没用户信息，尝试获取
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

// 文件选择变化
const handleFileChange = (file) => {
  selectedFile.value = file.raw
}

// 解析上传的文件
const handleParseFile = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }

  parsing.value = true
  progress.value = 0
  startProgress()

  try {
    const res = await parseResumeSync(selectedFile.value, userStore.userInfo.id)
    if (res.code === 200) {
      parseResult.value = res.data
      ElMessage.success('解析成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '解析失败')
  } finally {
    parsing.value = false
    stopProgress()
  }
}

// 解析已有简历
const handleParseExisting = async () => {
  if (!selectedResumeId.value) {
    ElMessage.warning('请先选择简历')
    return
  }

  // 确保用户信息已加载
  try {
    await ensureUserInfo()
  } catch (error) {
    return
  }

  parsing.value = true
  progress.value = 0
  startProgress()

  try {
    const res = await parseResumeAsync(selectedResumeId.value, userStore.userInfo.id)
    if (res.code === 200) {
      currentLogId.value = res.data
      ElMessage.success('已提交解析任务，正在处理...')
      
      // 轮询获取结果
      pollParseResult(currentLogId.value)
    }
  } catch (error) {
    console.error('解析失败:', error)
    ElMessage.error(error.message || '提交解析任务失败')
    parsing.value = false
    stopProgress()
  }
}

// 轮询获取解析结果
const pollParseResult = (logId) => {
  const maxAttempts = 30
  let attempts = 0
  let hasNotified = false // 防止重复提示

  const timer = setInterval(async () => {
    attempts++
    
    try {
      const res = await getParseResult(logId)
      if (res.code === 200) {
        parseResult.value = res.data
        
        // 只在第一次成功时提示
        if (!hasNotified) {
          ElMessage.success('解析完成')
          hasNotified = true
        }
        
        clearInterval(timer)
        parsing.value = false
        stopProgress()
      }
    } catch (error) {
      // 检查是否是解析失败的错误
      if (error.message && error.message.includes('解析失败')) {
        clearInterval(timer)
        if (!hasNotified) {
          ElMessage.error(error.message || '解析失败')
          hasNotified = true
        }
        parsing.value = false
        stopProgress()
      } else if (attempts >= maxAttempts) {
        // 超时
        clearInterval(timer)
        if (!hasNotified) {
          ElMessage.error('解析超时，请稍后重试')
          hasNotified = true
        }
        parsing.value = false
        stopProgress()
      }
      // 其他错误（如解析中）不提示，继续轮询
    }
  }, 2000)
}

// 重新解析
const handleReparse = async () => {
  if (!selectedResumeId.value) {
    ElMessage.warning('请先选择简历')
    return
  }

  // 确保用户信息已加载
  try {
    await ensureUserInfo()
  } catch (error) {
    return
  }

  parsing.value = true
  progress.value = 0
  startProgress()

  try {
    const res = await reparseResume(selectedResumeId.value, userStore.userInfo.id)
    if (res.code === 200) {
      currentLogId.value = res.data
      ElMessage.success('已重新提交解析任务')
      pollParseResult(currentLogId.value)
    }
  } catch (error) {
    ElMessage.error(error.message || '重新解析失败')
    parsing.value = false
    stopProgress()
  }
}

// 保存解析结果到简历
const handleSaveToResume = () => {
  // TODO: 实现保存逻辑，将解析结果填充到简历编辑页面
  ElMessage.info('保存功能开发中...')
  // router.push({ name: 'ResumeEdit', query: { data: JSON.stringify(parseResult.value) } })
}

// 启动进度条
const startProgress = () => {
  progressTimer = setInterval(() => {
    if (progress.value < 90) {
      progress.value += 10
    }
  }, 500)
}

// 停止进度条
const stopProgress = () => {
  if (progressTimer) {
    clearInterval(progressTimer)
    progressTimer = null
  }
  progress.value = 100
}

// 获取技能标签类型
const getSkillType = (proficiency) => {
  if (proficiency >= 80) return 'success'
  if (proficiency >= 60) return 'primary'
  if (proficiency >= 40) return 'warning'
  return 'info'
}

onMounted(async () => {
  // 先确保用户信息已加载
  try {
    await ensureUserInfo()
    // 再获取简历列表
    await fetchResumeList()
  } catch (error) {
    console.error('初始化失败', error)
  }
})
</script>

<style scoped>
.resume-parse-container {
  padding: 20px;
}

.parse-card {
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

.parse-tabs {
  margin-top: 20px;
}

.upload-section,
.existing-section {
  padding: 20px 0;
}

.result-section {
  margin-top: 30px;
}

.result-block {
  margin-top: 30px;
}

.result-block h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
}

.result-actions {
  margin-top: 30px;
  text-align: center;
}

:deep(.el-upload-dragger) {
  padding: 40px;
}
</style>
