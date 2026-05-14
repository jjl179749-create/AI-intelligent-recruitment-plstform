<template>
  <div class="profile-manage-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <h2>档案管理</h2>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>
      
      <!-- 求职者档案 -->
      <div v-if="userStore.userInfo?.userType === 1">
        <el-alert
          title="完善您的档案信息，可以提高求职成功率"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        />
        
        <el-form :model="seekerForm" :rules="seekerRules" ref="seekerFormRef" label-width="120px">
          <el-divider content-position="left">基本信息</el-divider>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="seekerForm.realName" placeholder="请输入真实姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="seekerForm.gender">
                  <el-radio :label="0">未知</el-radio>
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="年龄" prop="age">
                <el-input-number v-model="seekerForm.age" :min="18" :max="65" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="工作年限" prop="workYears">
                <el-input-number v-model="seekerForm.workYears" :min="0" :max="40" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="所在城市" prop="city">
                <el-input v-model="seekerForm.city" placeholder="例如：北京" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="最高学历" prop="educationLevel">
                <el-select v-model="seekerForm.educationLevel" placeholder="请选择学历" style="width: 100%">
                  <el-option label="高中" value="高中" />
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士" value="硕士" />
                  <el-option label="博士" value="博士" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="详细地址" prop="address">
            <el-input v-model="seekerForm.address" placeholder="请输入详细地址" />
          </el-form-item>
          
          <el-divider content-position="left">求职意向</el-divider>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="期望职位" prop="expectedPosition">
                <el-input v-model="seekerForm.expectedPosition" placeholder="例如：Java工程师" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="期望城市" prop="expectedCity">
                <el-input v-model="seekerForm.expectedCity" placeholder="例如：上海" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="最低薪资(K)" prop="expectedSalaryMin">
                <el-input-number v-model="seekerForm.expectedSalaryMin" :min="0" :step="1" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="最高薪资(K)" prop="expectedSalaryMax">
                <el-input-number v-model="seekerForm.expectedSalaryMax" :min="0" :step="1" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="自我介绍" prop="selfIntroduction">
            <el-input 
              v-model="seekerForm.selfIntroduction" 
              type="textarea" 
              :rows="6" 
              placeholder="请介绍您的专业技能、项目经验、职业优势等..."
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSaveSeekerProfile" :loading="saveLoading">
              保存档案
            </el-button>
            <el-button @click="resetSeekerForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 企业档案 -->
      <div v-else-if="userStore.userInfo?.userType === 2">
        <el-alert
          title="完善企业信息，可以吸引更多优质求职者"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        />
        
        <el-form :model="enterpriseForm" :rules="enterpriseRules" ref="enterpriseFormRef" label-width="120px">
          <el-divider content-position="left">企业信息</el-divider>
          
          <el-form-item label="企业名称" prop="companyName">
            <el-input v-model="enterpriseForm.companyName" placeholder="请输入企业名称" />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="公司规模" prop="companySize">
                <el-select v-model="enterpriseForm.companySize" placeholder="请选择规模" style="width: 100%">
                  <el-option label="0-20人" value="0-20人" />
                  <el-option label="20-99人" value="20-99人" />
                  <el-option label="100-499人" value="100-499人" />
                  <el-option label="500-999人" value="500-999人" />
                  <el-option label="1000人以上" value="1000人以上" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属行业" prop="industry">
                <el-input v-model="enterpriseForm.industry" placeholder="例如：互联网/软件" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="公司网站" prop="website">
            <el-input v-model="enterpriseForm.website" placeholder="例如：https://www.example.com" />
          </el-form-item>
          
          <el-form-item label="公司地址" prop="address">
            <el-input v-model="enterpriseForm.address" placeholder="请输入公司地址" />
          </el-form-item>
          
          <el-form-item label="企业简介" prop="companyIntro">
            <el-input 
              v-model="enterpriseForm.companyIntro" 
              type="textarea" 
              :rows="6" 
              placeholder="请介绍公司业务、发展历程、企业文化等..."
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
          
          <el-divider content-position="left">HR信息</el-divider>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="HR姓名" prop="hrName">
                <el-input v-model="enterpriseForm.hrName" placeholder="请输入HR姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="HR职位" prop="hrPosition">
                <el-input v-model="enterpriseForm.hrPosition" placeholder="例如：招聘经理" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item>
            <el-button type="primary" @click="handleSaveEnterpriseProfile" :loading="saveLoading">
              保存档案
            </el-button>
            <el-button @click="resetEnterpriseForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getJobSeekerProfile, updateJobSeekerProfile, getEnterpriseProfile, updateEnterpriseProfile } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const seekerFormRef = ref(null)
const enterpriseFormRef = ref(null)
const saveLoading = ref(false)

// 求职者档案表单
const seekerForm = reactive({
  realName: '',
  gender: 0,
  age: null,
  city: '',
  address: '',
  expectedSalaryMin: null,
  expectedSalaryMax: null,
  expectedCity: '',
  expectedPosition: '',
  workYears: 0,
  educationLevel: '',
  selfIntroduction: ''
})

// 企业档案表单
const enterpriseForm = reactive({
  companyName: '',
  companySize: '',
  industry: '',
  companyIntro: '',
  website: '',
  address: '',
  hrName: '',
  hrPosition: ''
})

// 验证规则
const seekerRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
  expectedPosition: [{ required: true, message: '请输入期望职位', trigger: 'blur' }]
}

const enterpriseRules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  companySize: [{ required: true, message: '请选择公司规模', trigger: 'change' }],
  industry: [{ required: true, message: '请输入所属行业', trigger: 'blur' }]
}

onMounted(async () => {
  await loadProfile()
})

const loadProfile = async () => {
  try {
    if (userStore.userInfo?.userType === 1) {
      // 加载求职者档案
      const res = await getJobSeekerProfile()
      if (res.data && res.data.jobSeekerProfile) {
        const profile = res.data.jobSeekerProfile
        Object.assign(seekerForm, {
          realName: profile.realName || '',
          gender: profile.gender ?? 0,
          age: profile.age,
          city: profile.city || '',
          address: profile.address || '',
          expectedSalaryMin: profile.expectedSalaryMin,
          expectedSalaryMax: profile.expectedSalaryMax,
          expectedCity: profile.expectedCity || '',
          expectedPosition: profile.expectedPosition || '',
          workYears: profile.workYears ?? 0,
          educationLevel: profile.educationLevel || '',
          selfIntroduction: profile.selfIntroduction || ''
        })
      }
    } else if (userStore.userInfo?.userType === 2) {
      // 加载企业档案
      const res = await getEnterpriseProfile()
      if (res.data) {
        const profile = res.data
        Object.assign(enterpriseForm, {
          companyName: profile.companyName || '',
          companySize: profile.companySize || '',
          industry: profile.industry || '',
          companyIntro: profile.companyIntro || '',
          website: profile.website || '',
          address: profile.address || '',
          hrName: profile.hrName || '',
          hrPosition: profile.hrPosition || ''
        })
      }
    }
  } catch (error) {
    console.error('加载档案失败:', error)
  }
}

const handleSaveSeekerProfile = async () => {
  if (!seekerFormRef.value) return
  
  await seekerFormRef.value.validate(async (valid) => {
    if (valid) {
      saveLoading.value = true
      try {
        await updateJobSeekerProfile(seekerForm)
        ElMessage.success('档案保存成功')
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        saveLoading.value = false
      }
    }
  })
}

const handleSaveEnterpriseProfile = async () => {
  if (!enterpriseFormRef.value) return
  
  await enterpriseFormRef.value.validate(async (valid) => {
    if (valid) {
      saveLoading.value = true
      try {
        await updateEnterpriseProfile(enterpriseForm)
        ElMessage.success('档案保存成功')
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        saveLoading.value = false
      }
    }
  })
}

const resetSeekerForm = () => {
  if (seekerFormRef.value) {
    seekerFormRef.value.resetFields()
  }
}

const resetEnterpriseForm = () => {
  if (enterpriseFormRef.value) {
    enterpriseFormRef.value.resetFields()
  }
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.profile-manage-container {
  padding: 20px;
  max-width: 1000px;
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
