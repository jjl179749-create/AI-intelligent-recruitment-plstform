<template>
  <div class="hr-application-container">
    <el-card class="header-card">
      <div class="page-header">
        <h2>投递管理</h2>
        <p class="subtitle">管理和处理收到的岗位投递</p>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="4" v-for="(count, status) in statistics" :key="status">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" :style="{ color: getStatusColor(status) }">{{ count }}</div>
            <div class="stat-label">{{ getStatusLabel(status) }}</div>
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
        <el-table-column prop="applicantName" label="求职者" width="120" />
        
        <el-table-column prop="resumeName" label="简历" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewResume(row.resumeId)">
              {{ row.resumeName || '未命名简历' }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="jobTitle" label="应聘岗位" min-width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="goToJobDetail(row.jobId)">
              {{ row.jobTitle }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="appliedAt" label="投递时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.appliedAt) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="handleViewDetail(row.id)"
            >
              查看详情
            </el-button>
            <el-dropdown
              trigger="click"
              @command="(command) => handleUpdateStatus(row.id, command)"
            >
              <el-button type="success" link size="small">
                更新状态
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-if="canChangeStatus(row.status, 2)"
                    :command="2"
                  >
                    标记为已查看
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="canChangeStatus(row.status, 3)"
                    :command="3"
                  >
                    安排面试
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="canChangeStatus(row.status, 5)"
                    :command="5"
                  >
                    通过
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="canChangeStatus(row.status, 6)"
                    :command="6"
                    divided
                  >
                    拒绝
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <!-- 更新状态对话框 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="更新投递状态"
      width="500px"
    >
      <el-form :model="statusForm" label-width="100px">
        <el-form-item label="新状态">
          <el-tag :type="getStatusType(selectedStatus)" size="large">
            {{ getStatusLabel(selectedStatus) }}
          </el-tag>
        </el-form-item>
        
        <el-form-item
          v-if="selectedStatus === 6"
          label="拒绝原因"
          required
        >
          <el-input
            v-model="statusForm.rejectReason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input
            v-model="statusForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmUpdateStatus" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import { getCompanyApplications, updateApplicationStatus, getApplicationStatistics } from '@/api/application'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 数据
const loading = ref(false)
const submitting = ref(false)
const applicationList = ref([])
const total = ref(0)
const statistics = ref({})

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null
})

// 状态更新对话框
const statusDialogVisible = ref(false)
const currentApplicationId = ref(null)
const selectedStatus = ref(null)
const statusForm = reactive({
  remark: '',
  rejectReason: ''
})

// 加载投递列表
const loadApplications = async () => {
  // 检查用户类型
  if (userStore.userInfo?.userType !== 2) {
    ElMessage.warning('只有HR用户可以访问此页面')
    router.push('/application/list')
    return
  }
  
  loading.value = true
  try {
    const res = await getCompanyApplications(queryParams)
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

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getApplicationStatistics()
    if (res.code === 200) {
      statistics.value = res.data
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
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

// 查看简历
const handleViewResume = (resumeId) => {
  console.log('点击简历链接，resumeId:', resumeId)
  
  if (!resumeId) {
    ElMessage.warning('该投递没有关联简历')
    return
  }
  
  console.log('跳转到简历详情:', `/resume/detail/${resumeId}`)
  router.push(`/resume/detail/${resumeId}`)
}

// 跳转到岗位详情
const goToJobDetail = (jobId) => {
  router.push(`/job/${jobId}`)
}

// 更新状态
const handleUpdateStatus = (applicationId, status) => {
  currentApplicationId.value = applicationId
  selectedStatus.value = status
  statusForm.remark = ''
  statusForm.rejectReason = ''
  statusDialogVisible.value = true
}

// 确认更新状态
const confirmUpdateStatus = async () => {
  // 验证拒绝原因
  if (selectedStatus.value === 6 && !statusForm.rejectReason) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  submitting.value = true
  try {
    const data = {
      status: selectedStatus.value,
      remark: statusForm.remark
    }
    
    if (selectedStatus.value === 6) {
      data.rejectReason = statusForm.rejectReason
    }
    
    const res = await updateApplicationStatus(currentApplicationId.value, data)
    if (res.code === 200) {
      ElMessage.success('状态更新成功')
      statusDialogVisible.value = false
      loadApplications()
      loadStatistics()
    }
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error(error.message || '更新状态失败')
  } finally {
    submitting.value = false
  }
}

// 判断是否可以更改状态
const canChangeStatus = (currentStatus, newStatus) => {
  // 终态不可更改
  if (currentStatus === 5 || currentStatus === 6 || currentStatus === 7) {
    return false
  }
  return true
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

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    1: '#909399',
    2: '#606266',
    3: '#409eff',
    4: '#e6a23c',
    5: '#67c23a',
    6: '#f56c6c',
    7: '#909399'
  }
  return colorMap[status] || '#303133'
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
  loadStatistics()
})
</script>

<style scoped lang="scss">
.hr-application-container {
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
          font-size: 28px;
          font-weight: bold;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 13px;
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
