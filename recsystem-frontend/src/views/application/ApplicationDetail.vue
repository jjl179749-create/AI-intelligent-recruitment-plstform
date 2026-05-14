<template>
  <div class="application-detail-container" v-loading="loading">
    <el-card v-if="applicationDetail">
      <!-- 头部信息 -->
      <div class="detail-header">
        <div class="header-left">
          <h2>{{ applicationDetail.jobTitle }}</h2>
          <p class="company-name">{{ applicationDetail.companyName }}</p>
        </div>
        <div class="header-right">
          <el-tag :type="getStatusType(applicationDetail.status)" size="large">
            {{ applicationDetail.statusDesc }}
          </el-tag>
        </div>
      </div>

      <el-divider />

      <!-- 基本信息 -->
      <div class="info-section">
        <h3 class="section-title">基本信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="求职者">
            {{ applicationDetail.applicantName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="简历">
            <span 
              v-if="applicationDetail.resumeId" 
              class="resume-link"
              @click="goToResume(applicationDetail.resumeId)"
            >
              {{ applicationDetail.resumeName || '未命名简历' }}
            </span>
            <span v-else>{{ applicationDetail.resumeName || '未命名简历' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="投递时间">
            {{ formatDateTime(applicationDetail.appliedAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="查看时间">
            {{ applicationDetail.viewedAt ? formatDateTime(applicationDetail.viewedAt) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="匹配度" v-if="applicationDetail.matchScore">
            <el-progress
              :percentage="applicationDetail.matchScore"
              :color="getMatchScoreColor(applicationDetail.matchScore)"
              :stroke-width="10"
              style="width: 200px"
            />
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 求职信 -->
      <div class="info-section" v-if="applicationDetail.coverLetter">
        <h3 class="section-title">求职信</h3>
        <div class="cover-letter-content">
          {{ applicationDetail.coverLetter }}
        </div>
      </div>

      <!-- HR备注 -->
      <div class="info-section" v-if="applicationDetail.hrRemark">
        <h3 class="section-title">HR备注</h3>
        <div class="remark-content">
          {{ applicationDetail.hrRemark }}
        </div>
      </div>

      <!-- 面试信息 -->
      <div class="info-section" v-if="applicationDetail.interviewTime">
        <h3 class="section-title">面试安排</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="面试时间">
            {{ formatDateTime(applicationDetail.interviewTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试形式">
            {{ applicationDetail.interviewForm || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="面试地点" :span="2">
            {{ applicationDetail.interviewLocation || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 拒绝原因 -->
      <div class="info-section" v-if="applicationDetail.rejectReason">
        <h3 class="section-title">拒绝原因</h3>
        <el-alert
          :title="applicationDetail.rejectReason"
          type="error"
          :closable="false"
          show-icon
        />
      </div>

      <!-- 状态流转历史 -->
      <div class="info-section" v-if="applicationDetail.statusHistory && applicationDetail.statusHistory.length > 0">
        <h3 class="section-title">状态流转历史</h3>
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in applicationDetail.statusHistory"
            :key="index"
            :timestamp="formatDateTime(item.createdAt)"
            placement="top"
            :type="getTimelineType(item.newStatus)"
          >
            <el-card>
              <div class="timeline-content">
                <div class="status-change">
                  <el-tag :type="getStatusType(item.oldStatus)" size="small">
                    {{ getStatusLabel(item.oldStatus) }}
                  </el-tag>
                  <el-icon><Right /></el-icon>
                  <el-tag :type="getStatusType(item.newStatus)" size="small">
                    {{ getStatusLabel(item.newStatus) }}
                  </el-tag>
                </div>
                <div class="operator-info" v-if="item.operatorType">
                  操作人：{{ item.operatorType === 1 ? '求职者' : 'HR' }}
                </div>
                <div class="remark" v-if="item.remark">
                  备注：{{ item.remark }}
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button @click="goBack">返回</el-button>
        <el-button
          v-if="canWithdraw(applicationDetail.status)"
          type="danger"
          @click="handleWithdraw"
        >
          撤回投递
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Right } from '@element-plus/icons-vue'
import { getApplicationDetail, withdrawApplication } from '@/api/application'

const router = useRouter()
const route = useRoute()

// 数据
const loading = ref(false)
const applicationDetail = ref(null)

// 加载详情
const loadDetail = async () => {
  const applicationId = route.params.id
  if (!applicationId) {
    ElMessage.error('缺少投递ID')
    goBack()
    return
  }
  
  loading.value = true
  try {
    const res = await getApplicationDetail(applicationId)
    if (res.code === 200) {
      applicationDetail.value = res.data
    }
  } catch (error) {
    console.error('加载投递详情失败:', error)
    ElMessage.error(error.message || '加载投递详情失败')
  } finally {
    loading.value = false
  }
}

// 查看简历
const goToResume = (resumeId) => {
  console.log('点击简历链接，resumeId:', resumeId)
  console.log('applicationDetail:', applicationDetail.value)
  
  if (!resumeId) {
    ElMessage.warning('该投递没有关联简历')
    return
  }
  
  console.log('跳转到简历详情:', `/resume/detail/${resumeId}`)
  router.push(`/resume/detail/${resumeId}`)
}

// 撤回投递
const handleWithdraw = async () => {
  try {
    await ElMessageBox.confirm('确定要撤回该投递吗？撤回后无法恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await withdrawApplication(route.params.id)
    if (res.code === 200) {
      ElMessage.success('撤回成功')
      loadDetail()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤回投递失败:', error)
      ElMessage.error(error.message || '撤回投递失败')
    }
  }
}

// 判断是否可以撤回
const canWithdraw = (status) => {
  return status === 1 || status === 2 // APPLIED or VIEWED
}

// 获取状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'info',
    2: '',
    3: 'primary',
    4: 'warning',
    5: 'success',
    6: 'danger',
    7: 'info'
  }
  return typeMap[status] || ''
}

// 获取状态标签
const getStatusLabel = (status) => {
  const labelMap = {
    1: '已投递',
    2: '已查看',
    3: '待面试',
    4: '面试中',
    5: '已通过',
    6: '已拒绝',
    7: '已撤回'
  }
  return labelMap[status] || '未知'
}

// 获取时间线类型
const getTimelineType = (status) => {
  const typeMap = {
    1: 'info',
    2: 'primary',
    3: 'primary',
    4: 'warning',
    5: 'success',
    6: 'danger',
    7: 'info'
  }
  return typeMap[status] || ''
}

// 获取匹配度颜色
const getMatchScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 返回
const goBack = () => {
  router.back()
}

// 初始化
onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
.application-detail-container {
  padding: 20px;
  min-height: calc(100vh - 60px);
  
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-left {
      h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        color: #303133;
      }
      
      .company-name {
        margin: 0;
        font-size: 16px;
        color: #606266;
      }
    }
  }
  
  .info-section {
    margin-bottom: 30px;
    
    .section-title {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 16px;
      padding-left: 12px;
      border-left: 4px solid #409eff;
    }
    
    .cover-letter-content,
    .remark-content {
      padding: 16px;
      background: #f5f7fa;
      border-radius: 4px;
      line-height: 1.8;
      color: #606266;
      white-space: pre-wrap;
    }
  }
  
  .timeline-content {
    .status-change {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
    }
    
    .operator-info {
      font-size: 13px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .remark {
      font-size: 13px;
      color: #606266;
    }
  }
  
  .action-buttons {
    margin-top: 30px;
    text-align: center;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
  }
  
  .resume-link {
    color: #409eff;
    cursor: pointer;
    text-decoration: underline;
    
    &:hover {
      color: #66b1ff;
    }
  }
}
</style>
