# 岗位模块前端文件说明

## 📁 文件结构

```
src/
├── api/
│   └── job.js                    # 岗位相关API（13个接口）
└── views/
    └── job/
        ├── JobList.vue           # 岗位列表页（无限滚动）
        ├── JobDetail.vue         # 岗位详情页
        └── components/           # 子组件目录（预留）
```

## 🎯 功能特性

### JobList.vue - 岗位列表页

**核心功能：**
- ✅ 关键词搜索（岗位名称、公司）
- ✅ 城市筛选
- ✅ 分类筛选
- ✅ 薪资范围筛选（6档）
- ✅ 排序选项（最新、最热、薪资）
- ✅ 无限滚动加载（自动分页）
- ✅ 骨架屏加载效果
- ✅ 空状态提示
- ✅ 智能时间格式化

**用户体验优化：**
- 🎨 卡片悬停动画
- ⚡ 防抖处理（滚动事件）
- 🔄 加载状态提示
- 📱 响应式布局

### JobDetail.vue - 岗位详情页

**核心功能：**
- ✅ 岗位完整信息展示
- ✅ 技能标签显示
- ✅ 匹配度进度条（渐变色背景）
- ✅ 福利待遇标签
- ✅ 工作地址显示
- ✅ 基本信息描述列表
- ✅ 返回/投递操作按钮

**视觉设计：**
- 🌈 匹配度渐变色卡片
- 📊 清晰的分区布局
- 🎯 醒目的薪资显示
- 💼 专业的排版风格

## 🚀 使用方法

### 1. 访问岗位列表

```javascript
// 方式1：直接访问
http://localhost:5173/jobs

// 方式2：编程式导航
import { useRouter } from 'vue-router'
const router = useRouter()
router.push('/jobs')
```

### 2. 访问岗位详情

```javascript
// 方式1：直接访问
http://localhost:5173/job/1

// 方式2：编程式导航
router.push(`/job/${jobId}`)
```

### 3. API调用示例

```javascript
import { searchJobs, getJobDetail, getCategoryList } from '@/api/job'

// 搜索岗位
const res = await searchJobs({
  pageNum: 1,
  pageSize: 10,
  keyword: 'Java',
  city: '北京',
  categoryId: 2,
  salaryMin: 10000,
  salaryMax: 20000,
  sortBy: 'created_at',
  sortOrder: 'desc'
})

// 获取岗位详情
const detail = await getJobDetail(1)

// 获取分类列表
const categories = await getCategoryList()
```

## 🎨 样式特点

### 颜色方案
- 主色调：`#409eff`（Element Plus Primary）
- 成功色：`#67c23a`（高匹配度）
- 警告色：`#e6a23c`（中匹配度）
- 危险色：`#f56c6c`（低匹配度、薪资）
- 背景色：`#f5f7fa`（浅灰）

### 交互效果
- 卡片悬停：向上移动2px + 阴影增强
- 按钮点击：缩放反馈
- 滚动条：自定义样式（6px宽度）

### 响应式设计
- 最小高度：`100vh`
- 最大宽度：`900px`（详情页）
- 自适应布局：Flexbox + Grid

## 🔧 技术亮点

### 1. 无限滚动实现
```javascript
// 距离底部100px时触发加载
if (scrollTop + clientHeight >= scrollHeight - 100) {
  if (!noMore.value && !loading.value) {
    pageNum.value++
    loadJobs(true)  // true表示追加数据
  }
}
```

### 2. 防抖处理
```javascript
let scrollTimer = null
const handleScroll = (e) => {
  if (scrollTimer) clearTimeout(scrollTimer)
  scrollTimer = setTimeout(() => {
    // 滚动逻辑
  }, 200)
}
```

### 3. 智能时间格式化
```javascript
// 刚刚、X分钟前、X小时前、X天前、具体日期
const formatTime = (time) => {
  const diff = now - target
  if (diff < minute) return '刚刚'
  if (diff < hour) return Math.floor(diff / minute) + '分钟前'
  // ...
}
```

### 4. 薪资格式化
```javascript
// 10000 -> 1.0W
const formatSalary = (salary) => {
  return salary >= 10000 ? (salary / 10000).toFixed(1) + 'W' : salary
}
```

## 📝 注意事项

1. **路由配置**：已添加到 `router/index.js`，无需额外配置
2. **权限控制**：两个页面都设置为 `requiresAuth: false`，未登录也可浏览
3. **Token传递**：`request.js` 拦截器会自动添加 Token（如果存在）
4. **错误处理**：统一的错误提示（ElMessage）
5. **加载状态**：使用 `v-loading` 指令和骨架屏

## 🎯 后续优化建议

1. **虚拟滚动**：当数据量超过100条时，可使用 `vue-virtual-scroller`
2. **图片懒加载**：如果添加公司Logo，使用 `el-image` 的 `lazy` 属性
3. **缓存策略**：岗位详情可使用 Pinia 缓存，避免重复请求
4. **SEO优化**：添加 meta 标签和结构化数据
5. **PWA支持**：添加 Service Worker 实现离线浏览

## 🔗 相关文档

- [后端API文档](http://localhost:8080/doc.html) - Knife4j接口文档
- [岗位模块技术文档](../../../docs/03-岗位模块技术文档.md)
- [开发计划](../../../docs/10-岗位模块开发计划.md)

---

**创建时间**: 2026-04-15  
**作者**: AI Assistant  
**版本**: v1.0
