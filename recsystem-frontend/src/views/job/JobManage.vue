<template>
  <div class="job-manage-page">
    <el-card class="manage-card">
      <template #header>
        <div class="card-header">
          <h2>岗位管理</h2>
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            发布新岗位
          </el-button>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部状态" clearable style="width: 150px" @change="handleFilter">
            <el-option label="招聘中" :value="1" />
            <el-option label="已下架" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="loadJobs">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 岗位列表表格 -->
      <el-table
        v-loading="loading"
        :data="jobList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="岗位名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="companyName" label="公司名称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.companyName || '未填写' }}
          </template>
        </el-table-column>
        <el-table-column label="薪资" width="180">
          <template #default="{ row }">
            ¥{{ formatSalary(row.salaryMin) }}-{{ formatSalary(row.salaryMax) }}/{{ row.salaryUnit }}
          </template>
        </el-table-column>
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column label="浏览量" width="100">
          <template #default="{ row }">
            <el-icon><View /></el-icon> {{ row.viewCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="投递数" width="100">
          <template #default="{ row }">
            <el-icon><Document /></el-icon> {{ row.applyCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="refreshTime" label="刷新时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.refreshTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showEditDialog(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status === 1"
              link
              type="warning"
              size="small"
              @click="handleOffline(row)"
            >
              下架
            </el-button>
            <el-button
              v-if="row.status === 2"
              link
              type="success"
              size="small"
              @click="handleRefresh(row)"
            >
              刷新
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 岗位表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="jobFormRef"
        :model="jobForm"
        :rules="jobRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="title">
              <el-input v-model="jobForm.title" placeholder="请输入岗位名称" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位分类" prop="categoryId">
              <el-select v-model="jobForm.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作城市" prop="city">
              <el-input v-model="jobForm.city" placeholder="例如：北京" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="jobForm.address" placeholder="选填" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="最低薪资" prop="salaryMin">
              <el-input-number
                v-model="jobForm.salaryMin"
                :min="0"
                :step="1000"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高薪资" prop="salaryMax">
              <el-input-number
                v-model="jobForm.salaryMax"
                :min="0"
                :step="1000"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="薪资单位" prop="salaryUnit">
              <el-select v-model="jobForm.salaryUnit" style="width: 100%">
                <el-option label="月" value="月" />
                <el-option label="年" value="年" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="经验要求" prop="experienceRequired">
              <el-select v-model="jobForm.experienceRequired" placeholder="不限" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="1年以下" value="1年以下" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="学历要求" prop="educationRequired">
              <el-select v-model="jobForm.educationRequired" placeholder="不限" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="招聘人数" prop="recruitNumber">
              <el-input-number
                v-model="jobForm.recruitNumber"
                :min="1"
                :max="100"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作类型" prop="jobType">
              <el-radio-group v-model="jobForm.jobType">
                <el-radio label="全职">全职</el-radio>
                <el-radio label="兼职">兼职</el-radio>
                <el-radio label="实习">实习</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" prop="deadline">
              <el-date-picker
                v-model="jobForm.deadline"
                type="date"
                placeholder="选择日期（选填）"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="技能标签" prop="skillTags">
          <el-select
            v-model="jobForm.skillTags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入技能标签，按回车确认"
            style="width: 100%"
          >
            <el-option
              v-for="tag in commonSkills"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
          <div class="form-tip">常用技能：Java、Python、Vue、React、MySQL、Redis等</div>
        </el-form-item>

        <el-form-item label="福利待遇" prop="welfare">
          <el-input
            v-model="jobForm.welfare"
            type="textarea"
            :rows="2"
            placeholder="多个福利用逗号分隔，例如：五险一金,年终奖,弹性工作"
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="jobForm.description"
            type="textarea"
            :rows="6"
            placeholder="详细描述岗位职责、工作内容等"
          />
        </el-form-item>

        <el-form-item label="职位要求" prop="requirements">
          <el-input
            v-model="jobForm.requirements"
            type="textarea"
            :rows="6"
            placeholder="描述任职要求、技能要求、经验要求等"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, View, Document, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getCompanyJobs,
  createJob,
  updateJob,
  deleteJob,
  offlineJob,
  refreshJob,
  getCategoryList
} from '@/api/job'

const userStore = useUserStore()

// ==================== 状态管理 ====================

const loading = ref(false)
const submitLoading = ref(false)
const jobList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref(null)
const categories = ref([])

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentJobId = ref(null)
const jobFormRef = ref(null)

// 表单数据
const jobForm = reactive({
  title: '',
  categoryId: null,
  city: '',
  address: '',
  salaryMin: 5000,
  salaryMax: 10000,
  salaryUnit: '月',
  experienceRequired: '不限',
  educationRequired: '不限',
  recruitNumber: 1,
  jobType: '全职',
  deadline: null,
  skillTags: [],
  welfare: '',
  description: '',
  requirements: ''
})

// 常用技能标签
const commonSkills = [
  'Java', 'Python', 'JavaScript', 'TypeScript', 'Vue', 'React',
  'Angular', 'Node.js', 'Spring Boot', 'MySQL', 'PostgreSQL',
  'MongoDB', 'Redis', 'Docker', 'Kubernetes', 'Linux',
  'Git', 'AWS', 'Azure', '微服务', 'RESTful API'
]

// 表单验证规则
const jobRules = {
  title: [
    { required: true, message: '请输入岗位名称', trigger: 'blur' },
    { max: 100, message: '岗位名称不能超过100个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择岗位分类', trigger: 'change' }
  ],
  city: [
    { required: true, message: '请输入工作城市', trigger: 'blur' }
  ],
  salaryMin: [
    { required: true, message: '请输入最低薪资', trigger: 'blur' }
  ],
  salaryMax: [
    { required: true, message: '请输入最高薪资', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' }
  ],
  requirements: [
    { required: true, message: '请输入职位要求', trigger: 'blur' }
  ]
}

// 计算属性
const dialogTitle = computed(() => isEdit.value ? '编辑岗位' : '发布新岗位')

// ==================== 生命周期 ====================

onMounted(() => {
  loadCategories()
  loadJobs()
})

// ==================== 数据加载 ====================

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

// 加载岗位列表
const loadJobs = async () => {
  loading.value = true
  try {
    // 如果没有用户信息，先获取
    if (!userStore.userInfo || !userStore.userInfo.id) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        console.error('获取用户信息失败:', error)
        ElMessage.error('获取用户信息失败，请重新登录')
        window.location.href = '/login'
        return
      }
    }
    
    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('未获取到用户信息，请重新登录')
      window.location.href = '/login'
      return
    }

    // 注意：这里应该使用企业档案ID，而不是用户ID
    // 但为了简化，我们先传用户ID，后端会自动转换
    const res = await getCompanyJobs(userId, pageNum.value, pageSize.value)
    jobList.value = res.data.records
    total.value = res.data.total

    // 如果设置了状态筛选
    if (filterStatus.value !== null) {
      jobList.value = jobList.value.filter(job => job.status === filterStatus.value)
    }
  } catch (error) {
    ElMessage.error('加载岗位列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// ==================== 事件处理 ====================

// 筛选
const handleFilter = () => {
  pageNum.value = 1
  loadJobs()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadJobs()
}

// 页码变化
const handlePageChange = (val) => {
  pageNum.value = val
  loadJobs()
}

// 显示创建对话框
const showCreateDialog = () => {
  isEdit.value = false
  currentJobId.value = null
  resetForm()
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (row) => {
  isEdit.value = true
  currentJobId.value = row.id
  
  // 填充表单数据
  Object.assign(jobForm, {
    title: row.title,
    categoryId: row.categoryId,
    city: row.city,
    address: row.address || '',
    salaryMin: row.salaryMin,
    salaryMax: row.salaryMax,
    salaryUnit: row.salaryUnit || '月',
    experienceRequired: row.experienceRequired || '不限',
    educationRequired: row.educationRequired || '不限',
    recruitNumber: row.recruitNumber || 1,
    jobType: row.jobType || '全职',
    deadline: row.deadline || null,
    skillTags: row.skillTags || [],
    welfare: row.welfare || '',
    description: row.description,
    requirements: row.requirements
  })
  
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!jobFormRef.value) return

  await jobFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          // 更新岗位
          await updateJob(currentJobId.value, jobForm)
          ElMessage.success('岗位更新成功')
        } else {
          // 创建岗位
          await createJob(jobForm)
          ElMessage.success('岗位发布成功')
        }
        
        dialogVisible.value = false
        loadJobs()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '发布失败')
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 下架岗位
const handleOffline = async (row) => {
  try {
    await ElMessageBox.confirm('确定要下架该岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await offlineJob(row.id)
    ElMessage.success('岗位已下架')
    loadJobs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('下架失败')
      console.error(error)
    }
  }
}

// 刷新岗位
const handleRefresh = async (row) => {
  try {
    await refreshJob(row.id)
    ElMessage.success('岗位刷新成功')
    loadJobs()
  } catch (error) {
    ElMessage.error('刷新失败')
    console.error(error)
  }
}

// 删除岗位
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该岗位吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    await deleteJob(row.id)
    ElMessage.success('岗位已删除')
    loadJobs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(jobForm, {
    title: '',
    categoryId: null,
    city: '',
    address: '',
    salaryMin: 5000,
    salaryMax: 10000,
    salaryUnit: '月',
    experienceRequired: '不限',
    educationRequired: '不限',
    recruitNumber: 1,
    jobType: '全职',
    deadline: null,
    skillTags: [],
    welfare: '',
    description: '',
    requirements: ''
  })
  
  if (jobFormRef.value) {
    jobFormRef.value.clearValidate()
  }
}

// ==================== 工具函数 ====================

// 格式化薪资
const formatSalary = (salary) => {
  if (!salary) return '0'
  return salary >= 10000 ? (salary / 10000).toFixed(1) + 'W' : salary
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '招聘中',
    2: '已下架',
    3: '已结束'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}
</script>

<style scoped lang="scss">
.job-manage-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.manage-card {
  max-width: 1400px;
  margin: 0 auto;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }
  }
}

.filter-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
