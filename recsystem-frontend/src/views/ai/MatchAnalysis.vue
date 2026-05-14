<template>
  <div class="match-analysis-container">
    <el-card class="analysis-card">
      <template #header>
        <div class="card-header">
          <span>AI人岗匹配分析</span>
          <el-tag type="warning">智能评估</el-tag>
        </div>
      </template>

      <!-- 选择岗位和简历 -->
      <el-form :model="form" label-width="120px" class="select-form">
        <el-form-item label="选择岗位">
          <el-select 
            v-model="form.jobId" 
            placeholder="请选择目标岗位"
            style="width: 100%"
            @change="handleJobChange"
          >
            <el-option
              v-for="job in jobList"
              :key="job.id"
              :label="job.title"
              :value="job.id"
            >
              <span>{{ job.title }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ job.companyName }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="选择简历">
          <el-select 
            v-model="form.resumeId" 
            placeholder="请选择用于匹配的简历"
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

        <el-form-item>
          <el-button 
            type="primary" 
            size="large"
            :loading="analyzing"
            :disabled="!form.jobId || !form.resumeId"
            @click="handleAnalyze"
            style="width: 100%"
          >
            {{ analyzing ? '分析中...' : '开始智能匹配分析' }}
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 分析进度 -->
      <el-alert
        v-if="analyzing"
        title="AI正在深度分析人岗匹配度，请稍候..."
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 20px"
      >
        <template #default>
          <el-progress :percentage="progress" :stroke-width="8" />
        </template>
      </el-alert>

      <!-- 分析结果 -->
      <div v-if="analysisResult" class="result-section">
        <el-divider content-position="left">匹配分析结果</el-divider>

        <!-- 综合评分 -->
        <div class="score-overview">
          <div class="overall-score">
            <el-progress
              type="dashboard"
              :percentage="analysisResult.overallScore"
              :color="getScoreColor(analysisResult.overallScore)"
              :stroke-width="15"
            >
              <template #default="{ percentage }">
                <span class="score-text">{{ percentage }}</span>
                <span class="score-label">综合匹配度</span>
              </template>
            </el-progress>
          </div>

          <div class="dimension-scores">
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="score-item">
                  <div class="score-value" :style="{ color: getScoreColor(analysisResult.skillScore) }">
                    {{ analysisResult.skillScore }}
                  </div>
                  <div class="score-name">技能匹配</div>
                  <el-progress 
                    :percentage="analysisResult.skillScore" 
                    :color="getScoreColor(analysisResult.skillScore)"
                    :show-text="false"
                  />
                </div>
              </el-col>
              <el-col :span="6">
                <div class="score-item">
                  <div class="score-value" :style="{ color: getScoreColor(analysisResult.experienceScore) }">
                    {{ analysisResult.experienceScore }}
                  </div>
                  <div class="score-name">经验匹配</div>
                  <el-progress 
                    :percentage="analysisResult.experienceScore" 
                    :color="getScoreColor(analysisResult.experienceScore)"
                    :show-text="false"
                  />
                </div>
              </el-col>
              <el-col :span="6">
                <div class="score-item">
                  <div class="score-value" :style="{ color: getScoreColor(analysisResult.educationScore) }">
                    {{ analysisResult.educationScore }}
                  </div>
                  <div class="score-name">学历匹配</div>
                  <el-progress 
                    :percentage="analysisResult.educationScore" 
                    :color="getScoreColor(analysisResult.educationScore)"
                    :show-text="false"
                  />
                </div>
              </el-col>
              <el-col :span="6">
                <div class="score-item">
                  <div class="score-value" :style="{ color: getScoreColor(analysisResult.industryScore) }">
                    {{ analysisResult.industryScore }}
                  </div>
                  <div class="score-name">行业匹配</div>
                  <el-progress 
                    :percentage="analysisResult.industryScore" 
                    :color="getScoreColor(analysisResult.industryScore)"
                    :show-text="false"
                  />
                </div>
              </el-col>
            </el-row>
          </div>
        </div>

        <!-- 优势分析 -->
        <div v-if="analysisResult.advantages && analysisResult.advantages.length" class="analysis-block">
          <h3><el-icon color="#67c23a"><circle-check /></el-icon> 优势分析</h3>
          <el-card class="advantage-card" v-for="(adv, index) in analysisResult.advantages" :key="index">
            <div class="advantage-item">
              <el-tag type="success" effect="dark">{{ index + 1 }}</el-tag>
              <span>{{ adv }}</span>
            </div>
          </el-card>
        </div>

        <!-- 劣势分析 -->
        <div v-if="analysisResult.disadvantages && analysisResult.disadvantages.length" class="analysis-block">
          <h3><el-icon color="#e6a23c"><warning /></el-icon> 待提升方面</h3>
          <el-card class="disadvantage-card" v-for="(dis, index) in analysisResult.disadvantages" :key="index">
            <div class="disadvantage-item">
              <el-tag type="warning" effect="dark">{{ index + 1 }}</el-tag>
              <span>{{ dis }}</span>
            </div>
          </el-card>
        </div>

        <!-- 改进建议 -->
        <div v-if="analysisResult.suggestions && analysisResult.suggestions.length" class="analysis-block">
          <h3><el-icon color="#409eff"><lightbulb /></el-icon> 改进建议</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(sug, index) in analysisResult.suggestions"
              :key="index"
              :type="getSuggestionType(index)"
              :icon="Document"
            >
              {{ sug }}
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 完整报告 -->
        <div v-if="analysisResult.analysisReport" class="analysis-block">
          <h3><el-icon><document /></el-icon> 完整分析报告</h3>
          <el-card>
            <div class="report-content" v-html="formatReport(analysisResult.analysisReport)"></div>
          </el-card>
        </div>

        <div class="result-actions">
          <el-button type="primary" @click="handleApplyJob">一键投递该岗位</el-button>
          <el-button @click="handleOptimizeResume">根据建议优化简历</el-button>
          <el-button @click="analysisResult = null">重新分析</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, Warning, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getResumeList } from '@/api/resume'
import { analyzeMatch } from '@/api/ai'
import { searchJobs } from '@/api/job'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  jobId: null,
  resumeId: null
})

const jobList = ref([])
const resumeList = ref([])
const analyzing = ref(false)
const progress = ref(0)
const analysisResult = ref(null)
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

// 获取岗位列表
const fetchJobList = async () => {
  try {
    const res = await searchJobs({ pageNum: 1, pageSize: 100 }) // 获取所有岗位
    if (res.code === 200) {
      // 后端返回格式：{ records: [...], total: ..., pageNum: ..., pageSize: ... }
      jobList.value = res.data.records || []
      console.log('岗位列表:', jobList.value)
    }
  } catch (error) {
    console.error('获取岗位列表失败', error)
    ElMessage.warning('获取岗位列表失败，使用示例数据')
    // 降级为示例数据
    jobList.value = [
      { id: 1, title: '高级Java开发工程师', companyName: '某科技公司' },
      { id: 2, title: '前端开发工程师', companyName: '某互联网公司' }
    ]
  }
}

// 岗位变化
const handleJobChange = (jobId) => {
  console.log('选择的岗位:', jobId)
}

// 开始分析
const handleAnalyze = async () => {
  if (!form.value.jobId || !form.value.resumeId) {
    ElMessage.warning('请选择岗位和简历')
    return
  }

  // 确保用户信息已加载
  try {
    await ensureUserInfo()
  } catch (error) {
    return
  }

  analyzing.value = true
  progress.value = 0
  startProgress()

  try {
    const res = await analyzeMatch(form.value.jobId, form.value.resumeId, userStore.userInfo.id)
    if (res.code === 200) {
      analysisResult.value = res.data
      ElMessage.success('分析完成')
    }
  } catch (error) {
    ElMessage.error(error.message || '分析失败')
  } finally {
    analyzing.value = false
    stopProgress()
  }
}

// 一键投递
const handleApplyJob = () => {
  // TODO: 实现投递逻辑
  ElMessage.info('投递功能开发中...')
  // router.push({ name: 'ApplicationSubmit', query: { jobId: form.value.jobId, resumeId: form.value.resumeId } })
}

// 优化简历
const handleOptimizeResume = () => {
  router.push({ 
    name: 'ResumeOptimize', 
    query: { 
      resumeId: form.value.resumeId,
      suggestions: JSON.stringify(analysisResult.value.suggestions)
    } 
  })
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

// 获取分数颜色
const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#409eff'
  if (score >= 40) return '#e6a23c'
  return '#f56c6c'
}

// 获取建议类型
const getSuggestionType = (index) => {
  const types = ['success', 'primary', 'warning']
  return types[index % types.length]
}

// 格式化报告
const formatReport = (report) => {
  // 将换行符转换为HTML换行
  return report.replace(/\n/g, '<br/>')
}

onMounted(async () => {
  try {
    await ensureUserInfo()
    await fetchResumeList()
    await fetchJobList()
  } catch (error) {
    console.error('初始化失败', error)
  }
})
</script>

<style scoped>
.match-analysis-container {
  padding: 20px;
}

.analysis-card {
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

.select-form {
  margin-top: 20px;
}

.result-section {
  margin-top: 30px;
}

.score-overview {
  margin-bottom: 40px;
}

.overall-score {
  text-align: center;
  margin-bottom: 30px;
}

.score-text {
  font-size: 36px;
  font-weight: bold;
  display: block;
}

.score-label {
  font-size: 14px;
  color: #909399;
  display: block;
  margin-top: 5px;
}

.dimension-scores {
  margin-top: 20px;
}

.score-item {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.score-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.score-name {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.analysis-block {
  margin-top: 30px;
}

.analysis-block h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.advantage-item,
.disadvantage-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.report-content {
  line-height: 1.8;
  color: #606266;
}

.result-actions {
  margin-top: 30px;
  text-align: center;
}
</style>
