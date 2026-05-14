<template>
  <div class="application-list-container">
    <el-card class="header-card">
      <div class="page-header">
        <h2>我的投递</h2>
        <p class="subtitle">查看和管理您的岗位投递记录</p>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.total || 0 }}</div>
            <div class="stat-label">总投递数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value primary">{{ statistics.applied || 0 }}</div>
            <div class="stat-label">已投递</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value success">{{ statistics.interviewPending || 0 }}</div>
            <div class="stat-label">待面试</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value warning">{{ statistics.passed || 0 }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态筛选">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="已投递" :value="1" />
            <el-option label="已查看" :value="2" />
            <el-option label="待面试" :value="3" />
            <el-option label="面试中" :value="4" />
            <el-option label="已通过" :value="5" />
            <el-option label="已拒绝" :value="6" />
            <el-option label="已撤回" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 投递列表 -->
    <el-card class="list-card">
      <el-table
        v-loading="loading"
        :data="applicationList"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="jobTitle" label="岗位名称" min-width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="goToJobDetail(row.jobId)">
              {{ row.jobTitle }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="companyName" label="公司名称" min-width="150" />
        
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="matchScore" label="匹配度" width="100">
          <template #default="{ row }">
            <el-progress
              v-if="row.matchScore"
              :percentage="row.matchScore"
              :color="getMatchScoreColor(row.matchScore)"
              :stroke-width="8"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="appliedAt" label="投递时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.appliedAt) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="viewedAt" label="查看时间" width="180">
          <template #default="{ row }">
            {{ row.viewedAt ? formatDateTime(row.viewedAt) : '-' }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="handleViewDetail(row.id)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="canWithdraw(row.status)"
              type="danger"
              link
              size="small"
              @click="handleWithdraw(row.id)"
            >
              撤回
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getUserApplications, withdrawApplication } from '@/api/application'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 数据
const loading = ref(false)
const applicationList = ref([])
const total = ref(0)
const statistics = ref({})

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null
})

// 加载投递列表
const loadApplications = async () => {
  // 检查用户类型
  if (userStore.userInfo?.userType === 2) {
    ElMessage.warning('HR用户请访问“投递管理”页面')
    router.push('/application/hr-manage')
    return
  }
  
  loading.value = true
  try {
    const res = await getUserApplications(queryParams)
    if (res.code === 200) {
      applicationList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载投递列表失败:', error)
    ElMessage.error(error.message || '加载投递列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadApplications()
}

// 重置
const handleReset = () => {
  queryParams.status = null
  queryParams.pageNum = 1
  loadApplications()
}

// 分页大小变化
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadApplications()
}

// 页码变化
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadApplications()
}

// 查看详情
const handleViewDetail = (applicationId) => {
  router.push(`/application/${applicationId}`)
}

// 跳转到岗位详情
const goToJobDetail = (jobId) => {
  router.push(`/job/${jobId}`)
}

// 撤回投递
const handleWithdraw = async (applicationId) => {
  try {
    await ElMessageBox.confirm('确定要撤回该投递吗？撤回后无法恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await withdrawApplication(applicationId)
    if (res.code === 200) {
      ElMessage.success('撤回成功')
      loadApplications()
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
    1: 'info',      // 已投递
    2: '',          // 已查看
    3: 'primary',   // 待面试
    4: 'warning',   // 面试中
    5: 'success',   // 已通过
    6: 'danger',    // 已拒绝
    7: 'info'       // 已撤回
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

// 初始化
onMounted(() => {
  loadApplications()
})
</script>

<style scoped lang="scss">
.application-list-container {
  padding: 20px;
  
  .header-card {
    margin-bottom: 20px;
    
    .page-header {
      h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        color: #303133;
      }
      
      .subtitle {
        margin: 0;
        font-size: 14px;
        color: #909399;
      }
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
    
    .stat-card {
      text-align: center;
      
      .stat-item {
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: #303133;
          margin-bottom: 8px;
          
          &.primary {
            color: #409eff;
          }
          
          &.success {
            color: #67c23a;
          }
          
          &.warning {
            color: #e6a23c;
          }
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .list-card {
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
