<template>
  <div class="resume-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的简历</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建简历
          </el-button>
        </div>
      </template>

      <!-- 加载状态 -->
      <el-skeleton :loading="loading" animated>
        <template #template>
          <div v-for="i in 3" :key="i" class="skeleton-item">
            <el-skeleton-item variant="rect" style="width: 100%; height: 120px" />
          </div>
        </template>

        <template #default>
          <!-- 空状态 -->
          <el-empty v-if="!loading && resumeList.length === 0" description="暂无简历">
            <el-button type="primary" @click="handleCreate">创建第一份简历</el-button>
          </el-empty>

          <!-- 简历列表 -->
          <div v-else class="resume-list">
            <el-card
              v-for="resume in resumeList"
              :key="resume.id"
              class="resume-item"
              :class="{ 'is-default': resume.isDefault === 1 }"
            >
              <div class="resume-content">
                <div class="resume-info">
                  <h3>{{ resume.name }}</h3>
                  <div class="resume-meta">
                    <el-tag v-if="resume.isDefault === 1" type="success" size="small">默认简历</el-tag>
                    <el-tag :type="getStatusType(resume.status)" size="small">
                      {{ getStatusText(resume.status) }}
                    </el-tag>
                    <span class="completeness">完整度: {{ resume.completenessScore || 0 }}%</span>
                  </div>
                  <div class="resume-detail">
                    <p v-if="resume.realName">姓名: {{ resume.realName }}</p>
                    <p v-if="resume.phone">电话: {{ resume.phone }}</p>
                    <p v-if="resume.email">邮箱: {{ resume.email }}</p>
                    <p v-if="resume.expectedPosition">期望职位: {{ resume.expectedPosition }}</p>
                  </div>
                  <p class="create-time">创建于: {{ formatTime(resume.createdAt) }}</p>
                </div>

                <div class="resume-actions">
                  <el-button type="primary" size="small" @click="handleView(resume.id)">
                    查看详情
                  </el-button>
                  <el-button size="small" @click="handleEdit(resume.id)">
                    编辑
                  </el-button>
                  <el-button
                    v-if="resume.isDefault !== 1"
                    type="success"
                    size="small"
                    @click="handleSetDefault(resume.id)"
                  >
                    设为默认
                  </el-button>
                  <el-button
                    v-if="resume.isDefault !== 1"
                    type="danger"
                    size="small"
                    @click="handleDelete(resume.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>

              <!-- 完整度进度条 -->
              <el-progress
                :percentage="resume.completenessScore || 0"
                :color="getProgressColor(resume.completenessScore)"
                :stroke-width="6"
              />
            </el-card>
          </div>
        </template>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getResumeList, setDefaultResume, deleteResume } from '@/api/resume'

const router = useRouter()
const loading = ref(false)
const resumeList = ref([])

// 获取简历列表
const fetchResumeList = async () => {
  loading.value = true
  try {
    const res = await getResumeList()
    resumeList.value = res.data || []
  } catch (error) {
    console.error('获取简历列表失败:', error)
    ElMessage.error('获取简历列表失败')
  } finally {
    loading.value = false
  }
}

// 创建简历
const handleCreate = () => {
  router.push('/resume/edit')
}

// 查看简历详情
const handleView = (id) => {
  router.push(`/resume/detail/${id}`)
}

// 编辑简历
const handleEdit = (id) => {
  router.push(`/resume/edit/${id}`)
}

// 设置默认简历
const handleSetDefault = async (id) => {
  try {
    await ElMessageBox.confirm('确定要将此简历设为默认简历吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await setDefaultResume(id)
    ElMessage.success('设置成功')
    await fetchResumeList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('设置默认简历失败:', error)
    }
  }
}

// 删除简历
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除此简历吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    await deleteResume(id)
    ElMessage.success('删除成功')
    await fetchResumeList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除简历失败:', error)
    }
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'success'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    0: '草稿',
    1: '已完成'
  }
  return texts[status] || '未知'
}

// 获取进度条颜色
const getProgressColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

onMounted(() => {
  fetchResumeList()
})
</script>

<style scoped>
.resume-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.skeleton-item {
  margin-bottom: 16px;
}

.resume-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.resume-item {
  transition: all 0.3s;
  border-left: 4px solid transparent;
}

.resume-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.resume-item.is-default {
  border-left-color: #67c23a;
}

.resume-content {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.resume-info {
  flex: 1;
}

.resume-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.resume-meta {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
}

.completeness {
  font-size: 14px;
  color: #606266;
  font-weight: bold;
}

.resume-detail {
  margin: 8px 0;
}

.resume-detail p {
  margin: 4px 0;
  font-size: 14px;
  color: #606266;
}

.create-time {
  font-size: 12px;
  color: #909399;
  margin: 8px 0 0 0;
}

.resume-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 100px;
}
</style>
