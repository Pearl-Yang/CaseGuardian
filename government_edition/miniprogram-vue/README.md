# 检管家智慧法治平台 - 微信小程序

基于 uni-app 的微信小程序项目，使用 Vue 3 开发，可自动编译生成小程序。

## 项目结构

```
miniprogram-vue/
├── src/
│   ├── pages/              # 页面
│   │   ├── dashboard/      # 数据看板
│   │   ├── knowledge/      # 法律知识库
│   │   ├── case-library/   # 案例库
│   │   ├── competition/     # 知识竞赛
│   │   ├── profile/        # 个人中心
│   │   └── ...
│   ├── static/             # 静态资源
│   │   └── tabbar/         # TabBar图标
│   ├── styles/             # 样式
│   │   ├── variables.scss  # 主题变量
│   │   └── common.scss     # 全局样式
│   ├── App.vue             # 应用入口
│   ├── main.js             # 主入口
│   └── pages.json          # 页面配置
├── package.json            # 依赖配置
├── vite.config.js         # Vite配置
├── project.config.json     # 微信开发者工具配置
├── build.bat              # Windows编译脚本
├── build.sh               # Mac/Linux编译脚本
└── README.md              # 项目说明
```

## 快速开始

### 环境要求

- Node.js >= 16.x
- npm >= 8.x

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
# Windows
npm run dev

# 或使用编译脚本
.\build.bat
```

### 生产构建

```bash
# Windows
npm run build

# 或使用编译脚本
.\build.bat
```

### 在微信开发者工具中打开

1. 构建完成后，打开 `dist/build/mp-weixin` 目录
2. 使用微信开发者工具导入该目录
3. 设置 AppID（或使用测试号）
4. 即可预览和调试

## 功能模块

| 模块 | 说明 |
|------|------|
| 数据看板 | 欢迎页、快捷入口、案件统计 |
| 法律知识库 | 知识分类、搜索、收藏 |
| 案例库 | 案例检索、详情查看 |
| 知识竞赛 | 竞赛列表、排行榜、参赛记录 |
| 个人中心 | 用户信息、设置、退出 |
| 规则配置 | 规则分类、参数配置 |
| 案件管理 | 案件筛选、列表展示 |
| 风险预警 | 预警列表、风险等级筛选 |

## 设计规范

- **主题色**: `#1a365d` (深蓝色)
- **背景色**: `#f5f7fa`
- **成功色**: `#67c23a`
- **警告色**: `#e6a23c`
- **危险色**: `#f56c6c`
- **卡片圆角**: `16rpx`

## 技术栈

- **框架**: uni-app + Vue 3
- **构建工具**: Vite
- **样式**: SCSS
- **状态管理**: Pinia (可选)

## 注意事项

1. TabBar 图标使用 SVG 脚本自动生成，如需自定义请修改 `generate-icons.py`
2. 构建后的微信小程序代码在 `dist/build/mp-weixin` 目录
3. 如需修改 AppID，请在 `project.config.json` 中修改

## 许可证

MIT License
