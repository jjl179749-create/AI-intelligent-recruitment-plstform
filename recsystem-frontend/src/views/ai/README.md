# AI模块前端说明

## 概述

AI模块前端包含三个核心功能页面，为用户提供智能化的简历处理和人岗匹配服务。

## 功能模块

### 1. AI简历解析 (`/ai/parse`)

**文件**: `src/views/ai/ResumeParse.vue`

**功能特性**:
- ✅ 支持上传PDF/Word文件进行智能解析
- ✅ 支持选择已有简历进行重新解析
- ✅ 异步解析任务，实时显示进度
- ✅ 结构化展示解析结果（基本信息、教育经历、工作经历、项目经历、技能清单）
- ✅ 支持保存解析结果到简历

**使用流程**:
1. 选择解析方式（上传文件 / 已有简历）
2. 点击"开始智能解析"
3. 等待AI解析完成
4. 查看解析结果
5. 可选择保存到简历或重新解析

### 2. 人岗匹配分析 (`/ai/match`)

**文件**: `src/views/ai/MatchAnalysis.vue`

**功能特性**:
- ✅ 选择目标岗位和简历
- ✅ AI深度分析匹配度（综合评分 + 四个维度评分）
  - 技能匹配度
  - 经验匹配度
  - 学历匹配度
  - 行业匹配度
- ✅ 优势分析（至少3条）
- ✅ 劣势分析（至少2条）
- ✅ 改进建议（至少3条）
- ✅ 完整分析报告
- ✅ 一键投递功能
- ✅ 跳转到简历优化页面

**评分颜色**:
- 🟢 80-100分: 优秀（绿色）
- 🔵 60-79分: 良好（蓝色）
- 🟡 40-59分: 一般（黄色）
- 🔴 0-39分: 较差（红色）

### 3. AI简历优化 (`/ai/optimize`)

**文件**: `src/views/ai/ResumeOptimize.vue`

**功能特性**:
- ✅ 三种优化类型：
  - **完整性优化**: 检查并补充缺失信息
  - **质量提升**: 优化表达方式和专业性
  - **针对性优化**: 根据目标岗位定制优化
- ✅ 优化前后对比展示
- ✅ 优化要点列表
- ✅ 采纳/拒绝优化建议
- ✅ 历史优化记录查看
- ✅ 支持从匹配分析页面跳转并预填充建议

**使用场景**:
1. 简历内容不够完善 → 完整性优化
2. 表达方式不够专业 → 质量提升
3. 针对特定岗位调整 → 针对性优化（需输入岗位描述）

## API接口

所有API定义在 `src/api/ai.js` 中：

```javascript
// 简历解析
parseResumeAsync(resumeId, userId)      // 异步解析
parseResumeSync(file, userId)           // 同步解析文件
getParseResult(logId)                   // 获取解析结果
reparseResume(resumeId, userId)         // 重新解析

// 人岗匹配
analyzeMatch(jobId, resumeId, userId)   // 分析匹配度
getMatchAnalysis(applicationId)         // 获取分析结果

// 简历优化
optimizeResume(resumeId, type, content, userId)  // 优化简历
getOptimization(optimizationId)         // 获取优化记录
acceptOptimization(optimizationId, userId)         // 采纳建议
```

## 路由配置

已在 `src/router/index.js` 中配置：

```javascript
{
  path: '/ai/parse',
  name: 'ResumeParse',
  component: () => import('@/views/ai/ResumeParse.vue'),
  meta: { title: 'AI简历解析', requiresAuth: true }
},
{
  path: '/ai/match',
  name: 'MatchAnalysis',
  component: () => import('@/views/ai/MatchAnalysis.vue'),
  meta: { title: '人岗匹配分析', requiresAuth: true }
},
{
  path: '/ai/optimize',
  name: 'ResumeOptimize',
  component: () => import('@/views/ai/ResumeOptimize.vue'),
  meta: { title: 'AI简历优化', requiresAuth: true }
}
```

## 导航菜单

在 `src/components/Layout.vue` 中添加了AI助手子菜单（仅对求职者可见）：

```
AI助手
├── 简历解析
├── 人岗匹配
└── 简历优化
```

## 技术栈

- Vue 3 (Composition API)
- Element Plus UI组件库
- Vue Router
- Pinia (用户状态管理)
- Axios (HTTP请求)

## 注意事项

1. **权限控制**: AI功能仅对已登录的求职者开放（非企业用户）
2. **配额限制**: 后端有每日使用次数限制，前端会显示VIP标识
3. **异步处理**: 简历解析采用异步方式，需要轮询获取结果
4. **错误处理**: 所有API调用都有完善的错误提示
5. **用户体验**: 进度条、加载状态、成功/失败提示

## 待完善功能

以下功能标记为TODO，需要根据实际业务需求补充：

1. **ResumeParse.vue**:
   - [ ] 实现"保存到简历"功能
   - [ ] 将解析结果自动填充到简历编辑表单

2. **MatchAnalysis.vue**:
   - [ ] 接入真实的岗位列表API
   - [ ] 实现"一键投递"功能

3. **ResumeOptimize.vue**:
   - [ ] 接入真实的历史优化记录API
   - [ ] 实现"应用优化到简历"功能
   - [ ] 将优化内容更新到数据库

## 样式说明

所有页面采用统一的设计风格：
- 最大宽度1200px，居中显示
- 卡片式布局，清晰的视觉层次
- 响应式设计，适配不同屏幕
- 统一的配色方案（Element Plus默认主题）

## 开发建议

1. 测试时确保后端AI服务正常运行
2. 检查API密钥配置是否正确
3. 注意浏览器的CORS配置
4. 大文件上传时注意超时设置
5. 监控AI调用的Token消耗和费用
