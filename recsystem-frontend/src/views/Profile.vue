<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <h2>个人中心</h2>
          <el-button type="danger" @click="handleLogout">退出登录</el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="userInfoForm" :rules="rules" ref="userInfoFormRef" label-width="100px">
            <el-form-item label="用户名">
              <el-input :model-value="userStore.userInfo?.username || ''" disabled />
            </el-form-item>
            
            <el-form-item label="用户类型">
              <el-tag :type="userStore.userInfo?.userType === 1 ? 'success' : 'warning'">
                {{ userStore.userInfo?.userType === 1 ? '求职者' : '企业HR' }}
              </el-tag>
            </el-form-item>
            
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="userInfoForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userInfoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userInfoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            
            <el-form-item label="头像" prop="avatar">
              <el-input v-model="userInfoForm.avatar" placeholder="请输入头像URL" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleUpdateUserInfo" :loading="updateLoading">
                保存修改
              </el-button>
              <el-button @click="goToChangePassword">修改密码</el-button>
              <el-button type="success" @click="goToProfileManage">完善档案</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <!-- 账户信息 -->
        <el-tab-pane label="账户信息" name="account">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户ID">
              {{ userStore.userInfo?.id }}
            </el-descriptions-item>
            <el-descriptions-item label="用户名">
              {{ userStore.userInfo?.username }}
            </el-descriptions-item>
            <el-descriptions-item label="用户类型">
              <el-tag :type="userStore.userInfo?.userType === 1 ? 'success' : 'warning'">
                {{ userStore.userInfo?.userType === 1 ? '求职者' : '企业HR' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="账户状态">
              <el-tag type="success">正常</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        
        <!-- 教育经历 -->
        <el-tab-pane label="教育经历" name="education">
          <div class="tab-content">
            <el-button type="primary" @click="showEducationDialog()" style="margin-bottom: 15px">
              <el-icon><Plus /></el-icon> 添加教育经历
            </el-button>
            
            <el-table :data="educations" border stripe>
              <el-table-column prop="school" label="学校" width="200" />
              <el-table-column prop="major" label="专业" width="150" />
              <el-table-column prop="degree" label="学历" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ getDegreeText(row.degree) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="startTime" label="开始时间" width="120" />
              <el-table-column prop="endTime" label="结束时间" width="120">
                <template #default="{ row }">
                  {{ row.endTime || '至今' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="showEducationDialog(row)">编辑</el-button>
                  <el-button link type="danger" @click="handleDeleteEducation(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <!-- 工作经历 -->
        <el-tab-pane label="工作经历" name="work">
          <div class="tab-content">
            <el-button type="primary" @click="showWorkDialog()" style="margin-bottom: 15px">
              <el-icon><Plus /></el-icon> 添加工作经历
            </el-button>
            
            <el-table :data="workExperiences" border stripe>
              <el-table-column prop="company" label="公司" width="200" />
              <el-table-column prop="position" label="职位" width="150" />
              <el-table-column prop="startTime" label="开始时间" width="120" />
              <el-table-column prop="endTime" label="结束时间" width="120">
                <template #default="{ row }">
                  {{ row.endTime || '至今' }}
                </template>
              </el-table-column>
              <el-table-column prop="description" label="工作描述" show-overflow-tooltip />
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="showWorkDialog(row)">编辑</el-button>
                  <el-button link type="danger" @click="handleDeleteWorkExperience(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 教育经历对话框 -->
    <el-dialog v-model="educationDialogVisible" :title="educationDialogTitle" width="600px">
      <el-form :model="educationForm" :rules="educationRules" ref="educationFormRef" label-width="100px">
        <el-form-item label="学校" prop="school">
          <el-input v-model="educationForm.school" placeholder="请输入学校名称" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="educationForm.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="学历" prop="degree">
          <el-select v-model="educationForm.degree" placeholder="请选择学历" style="width: 100%">
            <el-option label="高中" :value="1" />
            <el-option label="大专" :value="2" />
            <el-option label="本科" :value="3" />
            <el-option label="硕士" :value="4" />
            <el-option label="博士" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="educationForm.startTime" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="educationForm.endTime" type="date" placeholder="选择日期（留空表示至今）" style="width: 100%" value-format="YYYY-MM-DD" clearable />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="educationForm.description" type="textarea" :rows="3" placeholder="请输入描述（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="educationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEducation" :loading="educationLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 工作经历对话框 -->
    <el-dialog v-model="workDialogVisible" :title="workDialogTitle" width="600px">
      <el-form :model="workForm" :rules="workRules" ref="workFormRef" label-width="100px">
        <el-form-item label="公司" prop="company">
          <el-input v-model="workForm.company" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="workForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="workForm.startTime" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="workForm.endTime" type="date" placeholder="选择日期（留空表示至今）" style="width: 100%" value-format="YYYY-MM-DD" clearable />
        </el-form-item>
        <el-form-item label="工作描述" prop="description">
          <el-input v-model="workForm.description" type="textarea" :rows="4" placeholder="请输入工作描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="workDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveWorkExperience" :loading="workLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUserInfo, getEducations, addEducation, updateEducation, deleteEducation, getWorkExperiences, addWorkExperience, updateWorkExperience, deleteWorkExperience } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const userInfoFormRef = ref(null)
const activeTab = ref('basic')
const updateLoading = ref(false)

// 教育经历相关
const educations = ref([])
const educationDialogVisible = ref(false)
const educationDialogTitle = ref('添加教育经历')
const educationFormRef = ref(null)
const educationLoading = ref(false)
const educationForm = reactive({
  id: null,
  school: '',
  major: '',
  degree: 3,
  startTime: '',
  endTime: '',
  description: ''
})

// 工作经历相关
const workExperiences = ref([])
const workDialogVisible = ref(false)
const workDialogTitle = ref('添加工作经历')
const workFormRef = ref(null)
const workLoading = ref(false)
const workForm = reactive({
  id: null,
  company: '',
  position: '',
  startTime: '',
  endTime: '',
  description: ''
})

const userInfoForm = reactive({
  nickname: '',
  email: '',
  phone: '',
  avatar: ''
})

const rules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const educationRules = {
  school: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  degree: [{ required: true, message: '请选择学历', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }]
}

const workRules = {
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  description: [{ required: true, message: '请输入工作描述', trigger: 'blur' }]
}

onMounted(async () => {
  // 获取用户信息
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  
  // 填充表单
  if (userStore.userInfo) {
    userInfoForm.nickname = userStore.userInfo.nickname || ''
    userInfoForm.email = userStore.userInfo.email || ''
    userInfoForm.phone = userStore.userInfo.phone || ''
    userInfoForm.avatar = userStore.userInfo.avatar || ''
  }
})

const handleUpdateUserInfo = async () => {
  if (!userInfoFormRef.value) return
  
  await userInfoFormRef.value.validate(async (valid) => {
    if (valid) {
      updateLoading.value = true
      try {
        await updateUserInfo(userInfoForm)
        ElMessage.success('用户信息更新成功')
        // 重新获取用户信息
        await userStore.fetchUserInfo()
      } catch (error) {
        console.error('更新失败:', error)
      } finally {
        updateLoading.value = false
      }
    }
  })
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
  }).catch(() => {})
}

const goToChangePassword = () => {
  router.push('/change-password')
}

const goToProfileManage = () => {
  router.push('/profile-manage')
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.profile-card {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}
</style>
