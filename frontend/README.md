# 配置管理后台前端项目

## 项目介绍

这是一个基于Vue 3 + Vite + Element Plus开发的配置管理后台系统，与后端配置管理接口配套使用，提供可视化、组件化的PC端操作界面。

### 核心功能

- **配置元数据管理**：定义配置的结构和约束
- **配置实例管理**：管理具体的配置数据
- **JSON数据编辑**：支持JSON格式的配置数据编辑和格式化
- **搜索和筛选**：快速查找配置项
- **分页功能**：高效处理大量配置数据
- **响应式布局**：适配不同屏幕尺寸

## 技术栈

- **前端框架**：Vue 3
- **构建工具**：Vite
- **UI组件库**：Element Plus
- **路由**：Vue Router
- **HTTP客户端**：Axios
- **图标**：Element Plus Icons

## 项目结构

```
frontend/
├── public/             # 静态资源
├── src/
│   ├── assets/         # 资源文件
│   ├── components/      # 组件
│   ├── views/           # 页面
│   │   ├── config/      # 配置管理页面
│   │   ├── HomeView.vue  # 首页
│   │   └── NotFoundView.vue  # 404页面
│   ├── router/          # 路由配置
│   ├── api/             # API服务
│   ├── utils/           # 工具函数
│   ├── store/           # 状态管理
│   ├── App.vue          # 根组件
│   └── main.js          # 入口文件
├── index.html           # HTML模板
├── package.json         # 项目配置
├── vite.config.js       # Vite配置
└── README.md            # 项目说明
```

## 快速开始

### 1. 安装依赖

```bash
# 进入前端项目目录
cd frontend

# 安装依赖
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

开发服务器默认运行在 `http://localhost:3000`

### 3. 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist` 目录

## 配置说明

### 后端API配置

在 `vite.config.js` 中配置后端API代理：

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (path) => path
    }
  }
}
```

### 环境变量

项目支持通过 `.env` 文件配置环境变量，例如：

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=配置管理后台
```

## 使用指南

### 配置元数据管理

1. **创建配置元数据**：点击"创建配置元数据"按钮，填写配置编码、名称、分类、状态、描述和数据结构
2. **编辑配置元数据**：点击列表中的"编辑"按钮，修改配置元数据信息
3. **删除配置元数据**：点击列表中的"删除"按钮，确认后删除配置元数据
4. **搜索和筛选**：使用搜索框和筛选器快速查找配置元数据

### 配置实例管理

1. **创建配置实例**：点击"创建配置实例"按钮，选择配置元数据，填写实例名称、状态、描述和配置数据
2. **编辑配置实例**：点击列表中的"编辑"按钮，修改配置实例信息
3. **删除配置实例**：点击列表中的"删除"按钮，确认后删除配置实例
4. **JSON编辑**：点击"可视化编辑"按钮，使用JSON编辑器编辑配置数据

### JSON编辑器

- **格式化**：点击"格式化"按钮，自动格式化JSON数据
- **语法验证**：保存时自动验证JSON语法
- **实时编辑**：支持实时编辑和预览

## 浏览器兼容性

- Chrome (推荐)
- Firefox
- Safari
- Edge

## 开发规范

### 代码风格

- 使用ESLint进行代码检查
- 遵循Vue 3 Composition API规范
- 使用Prettier进行代码格式化

### 命名规范

- **组件名**：使用PascalCase
- **变量名**：使用camelCase
- **常量名**：使用UPPER_CASE
- **文件命名**：使用kebab-case或PascalCase

### 提交规范

- 使用Conventional Commits规范
- 提交信息格式：`<type>: <description>`
- 常见type：feat, fix, docs, style, refactor, test, chore

## 常见问题

### 1. 后端API连接失败

**解决方案**：
- 检查后端服务是否运行
- 检查 `vite.config.js` 中的代理配置
- 检查网络连接

### 2. JSON格式错误

**解决方案**：
- 使用JSON编辑器的格式化功能
- 检查JSON语法，确保所有括号和引号匹配
- 参考JSON模板格式

### 3. 页面加载缓慢

**解决方案**：
- 检查网络连接
- 优化配置数据大小
- 使用分页功能减少一次性加载的数据量

## 联系方式

如有问题或建议，欢迎联系我们：

- 邮箱：contact@example.com
- 电话：123-4567-8910

## 版本历史

- v1.0.0 (2026-02-08)：初始版本，完成核心功能开发
