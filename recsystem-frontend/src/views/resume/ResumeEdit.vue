<template>
  <div class="resume-edit-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑简历' : '创建简历' }}</span>
          <div>
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              {{ isEdit ? '保存' : '创建' }}
            </el-button>
          </div>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="简历名称" prop="name">
              <el-input v-model="form.name" placeholder="例如：Java工程师简历" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="性别">
              <el-select v-model="form.gender" placeholder="请选择性别">
                <el-option label="未知" :value="0" />
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="年龄">
              <el-input-number v-model="form.age" :min="16" :max="100" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="所在城市">
              <el-input v-model="form.city" placeholder="例如：北京" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="工作年限">
              <el-input-number v-model="form.workYears" :min="0" :max="50" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高学历">
              <el-select v-model="form.educationLevel" placeholder="请选择学历">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="期望职位">
              <el-input v-model="form.expectedPosition" placeholder="例如：Java开发工程师" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望最低薪资">
              <el-input-number v-model="form.expectedSalaryMin" :min="0" :step="1000" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望最高薪资">
              <el-input-number v-model="form.expectedSalaryMax" :min="0" :step="1000" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="自我介绍">
          <el-input
            v-model="form.selfIntroduction"
            type="textarea"
            :rows="4"
            placeholder="请简要介绍自己..."
          />
        </el-form-item>

        <!-- 教育经历 -->
        <el-divider content-position="left">
          教育经历
          <el-button type="primary" size="small" @click="addEducation" style="margin-left: 10px">
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
        </el-divider>

        <div v-for="(edu, index) in form.educations" :key="index" class="sub-item">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="学校名称" :rules="[{ required: true, message: '请输入学校名称', trigger: 'blur' }]">
                <el-input v-model="edu.school" placeholder="学校名称" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="专业">
                <el-input v-model="edu.major" placeholder="专业名称" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="学历">
                <el-select v-model="edu.degree" placeholder="学历">
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士" value="硕士" />
                  <el-option label="博士" value="博士" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" size="small" @click="removeEducation(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="10">
              <el-form-item label="入学时间">
                <el-date-picker
                  v-model="edu.startDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="毕业时间">
                <el-date-picker
                  v-model="edu.endDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 工作经历 -->
        <el-divider content-position="left">
          工作经历
          <el-button type="primary" size="small" @click="addWorkExperience" style="margin-left: 10px">
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
        </el-divider>

        <div v-for="(work, index) in form.workExperiences" :key="index" class="sub-item">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="公司名称" :rules="[{ required: true, message: '请输入公司名称', trigger: 'blur' }]">
                <el-input v-model="work.company" placeholder="公司名称" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="职位" :rules="[{ required: true, message: '请输入职位名称', trigger: 'blur' }]">
                <el-input v-model="work.position" placeholder="职位名称" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="是否在职">
                <el-switch v-model="work.isCurrent" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" size="small" @click="removeWorkExperience(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="10">
              <el-form-item label="开始时间">
                <el-date-picker
                  v-model="work.startDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="结束时间">
                <el-date-picker
                  v-model="work.endDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                  :disabled="work.isCurrent === 1"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="工作描述">
            <el-input
              v-model="work.description"
              type="textarea"
              :rows="3"
              placeholder="描述你的工作内容..."
            />
          </el-form-item>
        </div>

        <!-- 项目经历 -->
        <el-divider content-position="left">
          项目经历
          <el-button type="primary" size="small" @click="addProject" style="margin-left: 10px">
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
        </el-divider>

        <div v-for="(project, index) in form.projects" :key="index" class="sub-item">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="项目名称" :rules="[{ required: true, message: '请输入项目名称', trigger: 'blur' }]">
                <el-input v-model="project.projectName" placeholder="项目名称" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="担任角色">
                <el-input v-model="project.role" placeholder="例如：后端开发" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="技术栈">
                <el-input v-model="project.techStack" placeholder="例如：Java, Spring Boot" />
              </el-form-item>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" size="small" @click="removeProject(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="10">
              <el-form-item label="开始时间">
                <el-date-picker
                  v-model="project.startDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="结束时间">
                <el-date-picker
                  v-model="project.endDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="项目描述">
            <el-input
              v-model="project.description"
              type="textarea"
              :rows="3"
              placeholder="描述项目背景和目标..."
            />
          </el-form-item>
          <el-form-item label="个人职责">
            <el-input
              v-model="project.responsibilities"
              type="textarea"
              :rows="3"
              placeholder="描述你在项目中的职责..."
            />
          </el-form-item>
        </div>

        <!-- 技能清单 -->
        <el-divider content-position="left">
          技能清单
          <el-button type="primary" size="small" @click="addSkill" style="margin-left: 10px">
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
        </el-divider>

        <div v-for="(skill, index) in form.skills" :key="index" class="sub-item">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="技能名称" :rules="[{ required: true, message: '请输入技能名称', trigger: 'blur' }]">
                <el-input v-model="skill.skillName" placeholder="例如：Java" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="熟练程度">
                <el-select v-model="skill.proficiency" placeholder="熟练程度">
                  <el-option label="了解" :value="1" />
                  <el-option label="熟悉" :value="2" />
                  <el-option label="精通" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="分类">
                <el-input v-model="skill.category" placeholder="例如：编程语言" />
              </el-form-item>
            </el-col>
            <el-col :span="2">
              <el-button type="danger" size="small" @click="removeSkill(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { createResume, updateResume, getResumeDetail } from '@/api/resume'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const submitting = ref(false)

// 判断是否为编辑模式
const isEdit = computed(() => !!route.params.id)

// 表单数据
const form = reactive({
  name: '',
  realName: '',
  phone: '',
  email: '',
  gender: null,
  age: null,
  city: '',
  workYears: 0,
  educationLevel: '',
  expectedSalaryMin: null,
  expectedSalaryMax: null,
  expectedCity: '',
  expectedPosition: '',
  selfIntroduction: '',
  educations: [],
  workExperiences: [],
  projects: [],
  skills: []
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入简历名称', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

// 添加教育经历
const addEducation = () => {
  form.educations.push({
    school: '',
    major: '',
    degree: '',
    startDate: '',
    endDate: '',
    gpa: '',
    description: ''
  })
}

// 删除教育经历
const removeEducation = (index) => {
  form.educations.splice(index, 1)
}

// 添加工作经历
const addWorkExperience = () => {
  form.workExperiences.push({
    company: '',
    position: '',
    department: '',
    startDate: '',
    endDate: '',
    isCurrent: 0,
    description: '',
    achievements: ''
  })
}

// 删除工作经历
const removeWorkExperience = (index) => {
  form.workExperiences.splice(index, 1)
}

// 添加项目经历
const addProject = () => {
  form.projects.push({
    projectName: '',
    role: '',
    startDate: '',
    endDate: '',
    techStack: '',
    description: '',
    responsibilities: '',
    achievements: ''
  })
}

// 删除项目经历
const removeProject = (index) => {
  form.projects.splice(index, 1)
}

// 添加技能
const addSkill = () => {
  form.skills.push({
    skillName: '',
    proficiency: 1,
    category: ''
  })
}

// 删除技能
const removeSkill = (index) => {
  form.skills.splice(index, 1)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  // 验证主表单
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('请填写基本信息中的必填项')
      return
    }

    // 验证教育经历
    if (form.educations.length > 0) {
      for (let i = 0; i < form.educations.length; i++) {
        const edu = form.educations[i]
        if (!edu.school || edu.school.trim() === '') {
          ElMessage.warning(`请填写第 ${i + 1} 条教育经历的学校名称`)
          return
        }
      }
    }

    // 验证工作经历
    if (form.workExperiences.length > 0) {
      for (let i = 0; i < form.workExperiences.length; i++) {
        const work = form.workExperiences[i]
        if (!work.company || work.company.trim() === '') {
          ElMessage.warning(`请填写第 ${i + 1} 条工作经历的公司名称`)
          return
        }
        if (!work.position || work.position.trim() === '') {
          ElMessage.warning(`请填写第 ${i + 1} 条工作经历的职位名称`)
          return
        }
      }
    }

    // 验证项目经历
    if (form.projects.length > 0) {
      for (let i = 0; i < form.projects.length; i++) {
        const project = form.projects[i]
        if (!project.projectName || project.projectName.trim() === '') {
          ElMessage.warning(`请填写第 ${i + 1} 个项目经历的项目名称`)
          return
        }
      }
    }

    // 验证技能清单
    if (form.skills.length > 0) {
      for (let i = 0; i < form.skills.length; i++) {
        const skill = form.skills[i]
        if (!skill.skillName || skill.skillName.trim() === '') {
          ElMessage.warning(`请填写第 ${i + 1} 个技能的名称`)
          return
        }
      }
    }

    submitting.value = true
    try {
      if (isEdit.value) {
        await updateResume(route.params.id, form)
        ElMessage.success('更新成功')
      } else {
        await createResume(form)
        ElMessage.success('创建成功')
      }
      router.push('/resume/list')
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    } finally {
      submitting.value = false
    }
  })
}

// 取消
const handleCancel = () => {
  router.back()
}

// 获取简历详情（编辑模式）
const fetchResumeDetail = async (id) => {
  try {
    const res = await getResumeDetail(id)
    const detail = res.data
    
    // 填充基本信息
    Object.assign(form, {
      name: detail.name,
      realName: detail.realName,
      phone: detail.phone,
      email: detail.email,
      gender: detail.gender,
      age: detail.age,
      city: detail.city,
      workYears: detail.workYears,
      educationLevel: detail.educationLevel,
      expectedSalaryMin: detail.expectedSalaryMin,
      expectedSalaryMax: detail.expectedSalaryMax,
      expectedPosition: detail.expectedPosition,
      selfIntroduction: detail.selfIntroduction,
      educations: detail.educations || [],
      workExperiences: detail.workExperiences || [],
      projects: detail.projects || [],
      skills: detail.skills || []
    })
  } catch (error) {
    console.error('获取简历详情失败:', error)
    ElMessage.error('获取简历详情失败')
  }
}

onMounted(() => {
  if (isEdit.value) {
    fetchResumeDetail(route.params.id)
  }
})
</script>

<style scoped>
.resume-edit-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sub-item {
  padding: 16px;
  margin-bottom: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>
