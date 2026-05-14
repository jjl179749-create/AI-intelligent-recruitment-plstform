# AI智能招聘系统 - 前端

基于 Vue 3 + Vite + Element Plus 构建的前端项目

## 📦 技术栈

- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **Element Plus** - Vue 3组件库
- **Vue Router** - 官方路由管理器
- **Pinia** - Vue状态管理
- **Axios** - HTTP客户端

## 🚀 快速开始

### 1. 安装依赖

```bash
cd recsystem-frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

## 📁 项目结构

```
recsystem-frontend/
├── src/
│   ├── api/              # API接口封装
│   │   └── user.js       # 用户相关API
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Register.vue  # 注册页
│   │   ├── Profile.vue   # 个人中心
│   │   └── ChangePassword.vue  # 修改密码
│   ├── router/           # 路由配置
│   │   └── index.js
│   ├── stores/           # Pinia状态管理
│   │   └── user.js       # 用户状态
│   ├── utils/            # 工具函数
│   │   └── request.js    # Axios封装
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html
├── package.json
├── vite.config.js        # Vite配置
└── jsconfig.json         # JS配置（路径别名）
```

## 🔧 功能模块

### 用户模块

- ✅ 用户注册
- ✅ 用户登录
- ✅ 退出登录
- ✅ 获取用户信息
- ✅ 更新用户信息（昵称、邮箱、手机号、头像）
- ✅ 修改密码
- ✅ Token自动管理
- ✅ 路由守卫（登录验证）

## 🌐 API代理配置

在 `vite.config.js` 中已配置代理：

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',  // 后端地址
      changeOrigin: true
    }
  }
}
```

确保后端服务运行在 `http://localhost:8080`

## 📝 使用说明

### 1. 注册账号

访问 http://localhost:3000/register

- 输入手机号或邮箱
- 设置密码（8-20位，包含大小写字母和数字）
- 选择用户类型（求职者/企业HR）
- 可选填写昵称

### 2. 登录系统

访问 http://localhost:3000/login

- 输入用户名和密码
- 登录成功后自动跳转到个人中心

### 3. 个人中心

访问 http://localhost:3000/profile

- 查看和编辑个人信息
- 修改昵称、邮箱、手机号、头像
- 点击"修改密码"按钮修改密码

### 4. 修改密码

访问 http://localhost:3000/change-password

- 输入旧密码
- 设置新密码
- 确认新密码
- 修改成功后需要重新登录

## 🔐 Token管理

- Token存储在 `localStorage` 中
- 请求时自动在Header中添加 `Authorization: Bearer <token>`
- Token过期或无效时自动跳转到登录页
- 退出登录时清除Token

## 🎨 UI组件

使用 Element Plus 组件库，已配置中文语言包。

主要使用的组件：
- el-card - 卡片容器
- el-form - 表单
- el-input - 输入框
- el-button - 按钮
- el-message - 消息提示
- el-tabs - 标签页
- el-tag - 标签

## 🛠️ 开发建议

### 添加新页面

1. 在 `src/views/` 创建Vue组件
2. 在 `src/router/index.js` 添加路由配置
3. 如需API调用，在 `src/api/` 添加接口封装

### 添加新API

1. 在 `src/api/` 创建对应的JS文件
2. 使用 `request` 工具发送HTTP请求
3. 在组件中导入并调用

### 状态管理

使用 Pinia 管理全局状态，参考 `src/stores/user.js`

## ⚠️ 注意事项

1. 确保后端服务已启动（http://localhost:8080）
2. 首次使用需要先注册账号
3. 修改密码后需要重新登录
4. Token有效期为7天

## 📄 License

MIT
