<template>
  <div class="job-list-page">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索岗位名称、公司"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="城市">
          <el-input
            v-model="searchForm.city"
            placeholder="输入城市"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 筛选和排序 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <span class="filter-label">分类：</span>
        <el-select
          v-model="filterForm.categoryId"
          placeholder="全部分类"
          clearable
          style="width: 150px"
          @change="handleFilter"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        
        <span class="filter-label" style="margin-left: 20px;">薪资：</span>
        <el-select
          v-model="salaryRange"
          placeholder="不限"
          clearable
          style="width: 150px"
          @change="handleSalaryChange"
        >
          <el-option label="面议" value="negotiable" />
          <el-option label="3K以下" value="0-3000" />
          <el-option label="3K-5K" value="3000-5000" />
          <el-option label="5K-10K" value="5000-10000" />
          <el-option label="10K-20K" value="10000-20000" />
          <el-option label="20K以上" value="20000-999999" />
        </el-select>
        
        <div class="sort-options">
          <span class="filter-label">排序：</span>
          <el-radio-group v-model="sortBy" size="small" @change="handleSort">
            <el-radio-button label="created_at">最新</el-radio-button>
            <el-radio-button label="view_count">最热</el-radio-button>
            <el-radio-button label="salary">薪资</el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </el-card>

    <!-- 岗位列表（无限滚动） -->
    <div
      ref="scrollContainer"
      class="job-list-container"
      @scroll="handleScroll"
    >
      <!-- 骨架屏（首次加载） -->
      <div v-if="loading && jobList.length === 0" class="skeleton-wrapper">
        <el-skeleton
          v-for="i in 5"
          :key="i"
          :rows="4"
          animated
          class="skeleton-item"
        />
      </div>

      <!-- 岗位卡片列表 -->
      <div v-else class="job-cards">
        <el-card
          v-for="job in jobList"
          :key="job.id"
          class="job-card"
          shadow="hover"
          @click="goToDetail(job.id)"
        >
          <div class="card-header">
            <h3 class="job-title">{{ job.title }}</h3>
            <div class="salary">
              ¥{{ formatSalary(job.salaryMin) }}-{{ formatSalary(job.salaryMax) }}/{{ job.salaryUnit }}
            </div>
          </div>

          <div class="company-name" v-if="job.companyName">
            <el-icon><OfficeBuilding /></el-icon>
            {{ job.companyName }}
          </div>

          <div class="card-body">
            <div class="meta-info">
              <el-tag size="small" type="success">{{ job.city }}</el-tag>
              <el-tag v-if="job.experienceRequired" size="small" type="info">
                {{ job.experienceRequired }}
              </el-tag>
              <el-tag v-if="job.educationRequired" size="small" type="info">
                {{ job.educationRequired }}
              </el-tag>
            </div>

            <div v-if="job.skillTags && job.skillTags.length > 0" class="skill-tags">
              <el-tag
                v-for="tag in job.skillTags.slice(0, 5)"
                :key="tag"
                size="small"
                effect="plain"
                class="skill-tag"
              >
                {{ tag }}
              </el-tag>
            </div>

            <div class="card-footer">
              <span class="stats">
                <el-icon><View /></el-icon> {{ job.viewCount || 0 }}
                <el-icon style="margin-left: 12px;"><Document /></el-icon> {{ job.applyCount || 0 }}
              </span>
              <span class="time">{{ formatTime(job.refreshTime || job.createdAt) }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 加载更多提示 -->
      <div class="load-status">
        <span v-if="loading" class="loading-text">
          <el-icon class="is-loading"><Loading /></el-icon>
          加载中...
        </span>
        <span v-else-if="noMore && jobList.length > 0" class="no-more-text">
          ✨ 已经到底啦~
        </span>
        <span v-else-if="jobList.length > 0" class="hint-text">
          继续下滑查看更多
        </span>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="!loading && jobList.length === 0"
        description="暂无岗位数据"
        :image-size="120"
      >
        <el-button type="primary" @click="handleReset">重置搜索</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, View, Document, Loading, OfficeBuilding } from '@element-plus/icons-vue'
import { searchJobs, getCategoryList } from '@/api/job'

const router = useRouter()

// ==================== 状态管理 ====================

// 搜索表单
const searchForm = reactive({
  keyword: '',
  city: ''
})

// 筛选表单
const filterForm = reactive({
  categoryId: null,
  salaryMin: null,
  salaryMax: null
})

// 薪资范围选择
const salaryRange = ref('')

// 排序
const sortBy = ref('created_at')

// 岗位列表
const jobList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载状态
const loading = ref(false)
const noMore = ref(false)

// 分类列表
const categories = ref([])

// 滚动容器
const scrollContainer = ref(null)

// ==================== 生命周期 ====================

onMounted(() => {
  loadCategories()
  loadJobs()
})

// ==================== 数据加载 ====================

// 加载分类
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

// 加载岗位列表
const loadJobs = async (isLoadMore = false) => {
  if (loading.value || (noMore.value && isLoadMore)) return

  loading.value = true

  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchForm.keyword || undefined,
      city: searchForm.city || undefined,
      categoryId: filterForm.categoryId || undefined,
      salaryMin: filterForm.salaryMin || undefined,
      salaryMax: filterForm.salaryMax || undefined,
      sortBy: sortBy.value,
      sortOrder: 'desc'
    }

    const res = await searchJobs(params)

    if (isLoadMore) {
      // 追加数据（无限滚动）
      jobList.value.push(...res.data.records)
    } else {
      // 替换数据（搜索/筛选/排序）
      jobList.value = res.data.records
    }

    total.value = res.data.total

    // 判断是否还有更多
    noMore.value = jobList.value.length >= total.value
  } catch (error) {
    ElMessage.error('加载岗位列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// ==================== 事件处理 ====================

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  noMore.value = false
  loadJobs(false)
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.city = ''
  filterForm.categoryId = null
  filterForm.salaryMin = null
  filterForm.salaryMax = null
  salaryRange.value = ''
  sortBy.value = 'created_at'
  pageNum.value = 1
  noMore.value = false
  loadJobs(false)
}

// 筛选
const handleFilter = () => {
  pageNum.value = 1
  noMore.value = false
  loadJobs(false)
}

// 薪资变化
const handleSalaryChange = (value) => {
  if (!value) {
    filterForm.salaryMin = null
    filterForm.salaryMax = null
  } else if (value === 'negotiable') {
    filterForm.salaryMin = 0
    filterForm.salaryMax = 0
  } else {
    const [min, max] = value.split('-').map(Number)
    filterForm.salaryMin = min
    filterForm.salaryMax = max
  }
  pageNum.value = 1
  noMore.value = false
  loadJobs(false)
}

// 排序
const handleSort = () => {
  pageNum.value = 1
  noMore.value = false
  loadJobs(false)
}

// 滚动加载
let scrollTimer = null
const handleScroll = (e) => {
  // 防抖处理
  if (scrollTimer) clearTimeout(scrollTimer)

  scrollTimer = setTimeout(() => {
    const { scrollTop, clientHeight, scrollHeight } = e.target

    // 距离底部100px时触发加载
    if (scrollTop + clientHeight >= scrollHeight - 100) {
      if (!noMore.value && !loading.value) {
        pageNum.value++
        loadJobs(true)
      }
    }
  }, 200)
}

// 跳转详情
const goToDetail = (id) => {
  router.push(`/job/${id}`)
}

// ==================== 工具函数 ====================

// 格式化薪资
const formatSalary = (salary) => {
  if (!salary) return '0'
  return salary >= 10000 ? (salary / 10000).toFixed(1) + 'W' : salary
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const target = new Date(time)
  const diff = now - target

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return target.toLocaleDateString()
  }
}
</script>

<style scoped lang="scss">
.job-list-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.search-card {
  margin-bottom: 16px;

  .search-form {
    margin: 0;
  }
}

.filter-card {
  margin-bottom: 16px;

  .filter-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;

    .filter-label {
      font-size: 14px;
      color: #606266;
      white-space: nowrap;
    }

    .sort-options {
      margin-left: auto;
    }
  }
}

.job-list-container {
  height: calc(100vh - 280px);
  overflow-y: auto;
  padding-right: 4px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: #dcdfe6;
    border-radius: 3px;

    &:hover {
      background: #c0c4cc;
    }
  }
}

.skeleton-wrapper {
  .skeleton-item {
    margin-bottom: 16px;
  }
}

.job-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.job-card {
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  :deep(.el-card__body) {
    padding: 16px 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;

    .job-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin: 0;
      flex: 1;
    }

    .salary {
      font-size: 18px;
      color: #f56c6c;
      font-weight: bold;
      white-space: nowrap;
      margin-left: 16px;
    }
  }

  .company-name {
    font-size: 14px;
    color: #606266;
    margin-bottom: 12px;
    display: flex;
    align-items: center;
    gap: 4px;

    .el-icon {
      font-size: 16px;
      color: #909399;
    }
  }

  .card-body {
    .meta-info {
      display: flex;
      gap: 8px;
      margin-bottom: 8px;
      flex-wrap: wrap;
    }

    .skill-tags {
      display: flex;
      gap: 6px;
      margin-bottom: 12px;
      flex-wrap: wrap;

      .skill-tag {
        margin: 0;
      }
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 8px;
      border-top: 1px solid #ebeef5;

      .stats {
        font-size: 13px;
        color: #909399;
        display: flex;
        align-items: center;
      }

      .time {
        font-size: 13px;
        color: #c0c4cc;
      }
    }
  }
}

.load-status {
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 14px;

  .loading-text {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
  }

  .no-more-text {
    color: #c0c4cc;
  }

  .hint-text {
    color: #dcdfe6;
  }
}
</style>
