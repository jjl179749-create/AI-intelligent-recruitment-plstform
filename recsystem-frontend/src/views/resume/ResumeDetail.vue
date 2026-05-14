<template>
  <div class="resume-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>简历详情</span>
          <div>
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <div v-if="resumeDetail" class="resume-content">
        <!-- 基本信息 -->
        <div class="section">
          <h2 class="section-title">基本信息</h2>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="姓名">{{ resumeDetail.realName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ getGenderText(resumeDetail.gender) }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ resumeDetail.age || '-' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ resumeDetail.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ resumeDetail.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所在城市">{{ resumeDetail.city || '-' }}</el-descriptions-item>
            <el-descriptions-item label="工作年限">{{ resumeDetail.workYears || 0 }}年</el-descriptions-item>
            <el-descriptions-item label="最高学历">{{ resumeDetail.educationLevel || '-' }}</el-descriptions-item>
            <el-descriptions-item label="期望职位">{{ resumeDetail.expectedPosition || '-' }}</el-descriptions-item>
            <el-descriptions-item label="期望薪资">
              {{ formatSalary(resumeDetail.expectedSalaryMin) }} - {{ formatSalary(resumeDetail.expectedSalaryMax) }}
            </el-descriptions-item>
          </el-descriptions>
          
          <div v-if="resumeDetail.selfIntroduction" class="intro-section">
            <h3>自我介绍</h3>
            <p>{{ resumeDetail.selfIntroduction }}</p>
          </div>
        </div>

        <!-- 教育经历 -->
        <div v-if="resumeDetail.educations && resumeDetail.educations.length > 0" class="section">
          <h2 class="section-title">教育经历</h2>
          <el-timeline>
            <el-timeline-item
              v-for="(edu, index) in resumeDetail.educations"
              :key="index"
              :timestamp="formatDateRange(edu.startDate, edu.endDate)"
              placement="top"
            >
              <el-card>
                <h4>{{ edu.school }}</h4>
                <p><strong>专业：</strong>{{ edu.major || '-' }}</p>
                <p><strong>学历：</strong>{{ edu.degree || '-' }}</p>
                <p v-if="edu.gpa"><strong>GPA：</strong>{{ edu.gpa }}</p>
                <p v-if="edu.description">{{ edu.description }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 工作经历 -->
        <div v-if="resumeDetail.workExperiences && resumeDetail.workExperiences.length > 0" class="section">
          <h2 class="section-title">工作经历</h2>
          <el-timeline>
            <el-timeline-item
              v-for="(work, index) in resumeDetail.workExperiences"
              :key="index"
              :timestamp="formatDateRange(work.startDate, work.endDate, work.isCurrent)"
              placement="top"
            >
              <el-card>
                <h4>{{ work.company }}</h4>
                <p><strong>职位：</strong>{{ work.position }}</p>
                <p v-if="work.department"><strong>部门：</strong>{{ work.department }}</p>
                <p v-if="work.description"><strong>工作描述：</strong></p>
                <p v-if="work.description" class="description-text">{{ work.description }}</p>
                <p v-if="work.achievements"><strong>工作业绩：</strong></p>
                <p v-if="work.achievements" class="description-text">{{ work.achievements }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 项目经历 -->
        <div v-if="resumeDetail.projects && resumeDetail.projects.length > 0" class="section">
          <h2 class="section-title">项目经历</h2>
          <el-timeline>
            <el-timeline-item
              v-for="(project, index) in resumeDetail.projects"
              :key="index"
              :timestamp="formatDateRange(project.startDate, project.endDate)"
              placement="top"
            >
              <el-card>
                <h4>{{ project.projectName }}</h4>
                <p><strong>担任角色：</strong>{{ project.role || '-' }}</p>
                <p v-if="project.techStack"><strong>技术栈：</strong>{{ project.techStack }}</p>
                <p v-if="project.description"><strong>项目描述：</strong></p>
                <p v-if="project.description" class="description-text">{{ project.description }}</p>
                <p v-if="project.responsibilities"><strong>个人职责：</strong></p>
                <p v-if="project.responsibilities" class="description-text">{{ project.responsibilities }}</p>
                <p v-if="project.achievements"><strong>项目成果：</strong></p>
                <p v-if="project.achievements" class="description-text">{{ project.achievements }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 技能清单 -->
        <div v-if="resumeDetail.skills && resumeDetail.skills.length > 0" class="section">
          <h2 class="section-title">技能清单</h2>
          <div class="skills-container">
            <el-tag
              v-for="(skill, index) in resumeDetail.skills"
              :key="index"
              :type="getSkillType(skill.proficiency)"
              size="large"
              style="margin: 5px"
            >
              {{ skill.skillName }} - {{ getProficiencyText(skill.proficiency) }}
            </el-tag>
          </div>
        </div>

        <!-- 证书 -->
        <div v-if="resumeDetail.certificates && resumeDetail.certificates.length > 0" class="section">
          <h2 class="section-title">证书</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item
              v-for="(cert, index) in resumeDetail.certificates"
              :key="index"
              :label="cert.certificateName"
            >
              <p v-if="cert.issuer">颁发机构：{{ cert.issuer }}</p>
              <p v-if="cert.issueDate">获得时间：{{ formatDate(cert.issueDate) }}</p>
              <p v-if="cert.certificateNo">证书编号：{{ cert.certificateNo }}</p>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 完整度 -->
        <div class="section completeness-section">
          <h2 class="section-title">简历完整度</h2>
          <el-progress
            :percentage="resumeDetail.completenessScore || 0"
            :color="getProgressColor(resumeDetail.completenessScore)"
            :stroke-width="20"
          />
          <p class="completeness-tip">{{ getCompletenessTip(resumeDetail.completenessScore) }}</p>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getResumeDetail } from '@/api/resume'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const resumeDetail = ref(null)

// 获取简历详情
const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getResumeDetail(route.params.id)
    resumeDetail.value = res.data
  } catch (error) {
    console.error('获取简历详情失败:', error)
    ElMessage.error('获取简历详情失败')
  } finally {
    loading.value = false
  }
}

// 返回
const handleBack = () => {
  router.back()
}

// 编辑
const handleEdit = () => {
  router.push(`/resume/edit/${route.params.id}`)
}

// 格式化日期范围
const formatDateRange = (startDate, endDate, isCurrent) => {
  if (!startDate) return ''
  const start = formatDate(startDate)
  if (isCurrent === 1) {
    return `${start} - 至今`
  }
  const end = endDate ? formatDate(endDate) : ''
  return end ? `${start} - ${end}` : start
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit'
  })
}

// 格式化薪资
const formatSalary = (salary) => {
  if (!salary) return '面议'
  return `¥${salary}`
}

// 获取性别文本
const getGenderText = (gender) => {
  const texts = {
    0: '未知',
    1: '男',
    2: '女'
  }
  return texts[gender] || '-'
}

// 获取熟练程度文本
const getProficiencyText = (proficiency) => {
  const texts = {
    1: '了解',
    2: '熟悉',
    3: '精通'
  }
  return texts[proficiency] || '未知'
}

// 获取技能标签类型
const getSkillType = (proficiency) => {
  const types = {
    1: '',
    2: 'success',
    3: 'danger'
  }
  return types[proficiency] || ''
}

// 获取进度条颜色
const getProgressColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 获取完整度提示
const getCompletenessTip = (score) => {
  if (score >= 80) return '简历质量良好，继续保持！'
  if (score >= 60) return '简历基本完整，建议补充更多细节以提高竞争力。'
  return '简历信息较少，建议完善基本信息、教育和工作经历。'
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.resume-detail-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.resume-content {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid #409eff;
}

.intro-section {
  margin-top: 16px;
}

.intro-section h3 {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.intro-section p {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

.description-text {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

.skills-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.completeness-section {
  text-align: center;
}

.completeness-tip {
  margin-top: 16px;
  font-size: 14px;
  color: #606266;
}
</style>
