# 检管家 - 政法单位版 Web端登录注册页面规范

## 1. 概念与愿景

这是一套为"检管家"政法智慧平台设计的登录注册系统。设计追求专业、可信赖、现代的政务风格，同时保持友好和易用。整体视觉呈现应让用户感受到权威性、安全感与科技感的完美融合。

## 登录方式

登录页面支持三种登录方式，通过Tab切换实现：

### 1. 账号密码登录
- 用户名/手机号 + 密码组合
- 支持"记住我"功能
- 支持忘记密码链接
- 密码可见性切换

### 2. 短信验证码登录
- 手机号 + 短信验证码组合
- 验证码按钮60秒倒计时
- 手机号格式验证（11位中国手机号）
- 适用于不记得密码但记得手机号的用户

### 3. 微信扫码登录
- 实时生成真实二维码（使用qrcode库）
- 扫码后手机端确认授权
- 适用于移动端已登录用户
- 二维码有效期3分钟（180秒），超时自动刷新
- 支持扫码状态轮询（每2秒）和回调处理
- 状态流程：pending → scanned → confirmed / expired

## 2. 设计语言

### 美学方向
**政务蓝 + 现代科技风** — 深蓝色渐变背景搭配简洁的白色卡片，营造专业可信赖的政务平台氛围，同时通过精致的动画和光效体现现代科技感。

### 色彩系统
```css
:root {
  /* 主色调 - 政务蓝 */
  --primary-dark: #1a365d;
  --primary: #2563eb;
  --primary-light: #3b82f6;

  /* 辅助色 */
  --accent: #06b6d4;
  --accent-light: #22d3ee;

  /* 背景色 */
  --bg-dark: #0f172a;
  --bg-card: #ffffff;

  /* 文字色 */
  --text-primary: #1e293b;
  --text-secondary: #64748b;
  --text-light: #ffffff;

  /* 功能色 */
  --success: #10b981;
  --warning: #f59e0b;
  --error: #ef4444;

  /* 渐变色 */
  --gradient-primary: linear-gradient(135deg, #1e3a5f 0%, #2563eb 50%, #0ea5e9 100%);
  --gradient-card: linear-gradient(180deg, rgba(255,255,255,0.95) 0%, rgba(255,255,255,1) 100%);
}
```

### 字体
- 主字体：`"Source Han Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif`
- 英文/数字：`"Inter", "Roboto", sans-serif`
- 代码：`"JetBrains Mono", "Fira Code", monospace`

### 间距系统
- 基础单位：4px
- 间距级别：4, 8, 12, 16, 24, 32, 48, 64, 96px
- 卡片圆角：16px（主卡片）、12px（输入框）、8px（按钮）
- 阴影：`0 25px 50px -12px rgba(0, 0, 0, 0.25)`（主卡片）、`0 4px 6px -1px rgba(0, 0, 0, 0.1)`（小元素）

### 动效哲学
- **入场动画**：页面加载时元素从下方渐入（opacity 0→1, translateY 20px→0），持续400ms，ease-out
- **交互反馈**：按钮hover放大1.02倍并加深颜色，input聚焦时边框颜色渐变
- **背景动效**：渐变背景带有微妙的流动感，营造科技氛围
- **状态切换**：登录/注册Tab切换时内容淡入淡出

## 3. 页面结构

### 页面列表
1. **落地页 (Landing.vue)** - `/`
   - 顶部导航栏（Logo + 登录/注册按钮）
   - Hero区域（大标题 + 副标题 + CTA按钮）
   - 功能介绍区域（3-4个核心功能卡片）
   - 底部Footer

2. **登录页 (Login.vue)** - `/login`
   - 左侧：品牌展示区域（Logo + 标语 + 装饰图形）
   - 右侧：登录表单卡片，支持三种登录方式Tab切换
   - 三个登录Tab：账号密码、短信验证码、微信扫码
   - 底部链接（注册、忘记密码）

3. **注册页 (Register.vue)** - `/register`
   - 与登录页布局一致
   - 表单包含：用户名、手机号、密码、确认密码、验证码
   - 用户协议勾选

4. **忘记密码页 (ForgotPassword.vue)** - `/forgot-password`
   - 简洁的三步流程：输入手机号 → 验证验证码 → 设置新密码

### 响应式策略
- **桌面端 (>1024px)**：左右分栏布局，左侧品牌区占40%，右侧表单区占60%
- **平板端 (768-1024px)**：居中单卡片布局
- **移动端 (<768px)**：全宽卡片，简化装饰元素

## 4. 功能与交互

### 落地页
- 导航栏固定在顶部，滚动时添加背景模糊效果
- "立即体验"按钮点击跳转登录页
- "了解更多"按钮锚点到功能区

### 登录页
登录页支持三种登录方式，通过Tab切换：

#### Tab 1: 账号密码登录
- **输入验证**：
  - 用户名：必填，3-20字符
  - 密码：必填，6位以上
- **交互**：
  - 密码可见性切换（眼睛图标）
  - 记住我功能
  - 输入框聚焦时边框高亮
  - 登录按钮loading状态

#### Tab 2: 短信验证码登录
- **输入验证**：
  - 手机号：必填，11位中国手机号格式
  - 验证码：必填，4-6位数字
- **交互**：
  - 验证码按钮60秒倒计时
  - 发送成功显示提示

#### Tab 3: 微信扫码登录
- **二维码生成**：
  - 调用后端接口实时生成真实二维码（使用qrcode库）
  - 二维码内容包含唯一标识和场景值
  - 有效期3分钟（180秒），超时自动刷新
- **状态轮询**：
  - 每2秒轮询一次扫码状态
  - 状态：pending（待扫码）、scanned（已扫码待确认）、confirmed（已确认）、expired（已过期）
- **交互**：
  - 扫码成功显示用户头像和昵称
  - 点击确认按钮完成登录
  - 支持刷新二维码
  - 倒计时进度条显示剩余时间

- **错误处理**：
  - 验证失败显示inline错误提示
  - API错误显示顶部消息提示

### 注册页
- **输入验证**：
  - 用户名：必填，3-20字符，中文/字母/数字
  - 手机号：必填，11位中国手机号格式
  - 密码：必填，6-20位，包含字母和数字
  - 确认密码：必填，需与密码一致
  - 验证码：必填，6位数字
- **交互**：
  - 验证码按钮60秒倒计时
  - 密码强度实时显示
  - 协议链接新窗口打开
- **提交**：显示loading，禁止重复提交

### 忘记密码
- **步骤指示器**：三步骤可视化进度
- **验证码**：60秒倒计时，可重发
- **密码重置**：新密码 + 确认密码，需一致

## 5. 组件清单

### NavBar 导航栏
- **状态**：默认（透明背景）、滚动（白色背景+阴影）
- **内容**：Logo、导航链接、登录/注册按钮

### AuthCard 认证卡片
- **状态**：登录态、注册态、加载中
- **内容**：标题、表单区域、第三方登录、底部链接

### FormInput 输入框
- **状态**：默认、聚焦、错误、禁用、成功
- **变体**：普通文本、密码（带切换）、验证码（带按钮）

### SubmitButton 提交按钮
- **状态**：默认、hover、loading、disabled
- **变体**：主按钮（蓝色渐变）、次要按钮（描边）

### LoginTabs 登录方式Tab
- **状态**：账号密码、短信验证码、微信扫码
- **切换动画**：淡入淡出切换
- **内容**：三个Tab按钮，带图标和标签

### StepIndicator 步骤指示器
- **状态**：已完成、进行中、未开始
- **内容**：圆形数字 + 连接线 + 文字标签

### MessageTip 消息提示
- **变体**：success（绿色）、warning（黄色）、error（红色）、info（蓝色）
- **位置**：顶部居中，3秒后自动消失

### QrCodeDisplay 二维码展示
- **状态**：loading（加载中）、pending（待扫码）、scanned（已扫码）、confirmed（已确认）、expired（已过期）
- **内容**：二维码canvas、状态提示、倒计时、刷新按钮、用户信息

## 6. 技术方案

### 技术栈
- **框架**：Vue 3 + Composition API + `<script setup>`
- **UI库**：Element Plus
- **构建工具**：Vite
- **样式**：SCSS + CSS变量
- **二维码生成**：qrcode

### 文件结构
```
src/
├── views/
│   ├── landing/
│   │   └── index.vue          # 落地页
│   ├── auth/
│   │   ├── Login.vue          # 登录页
│   │   ├── Register.vue      # 注册页
│   │   └── ForgotPassword.vue # 忘记密码
│   └── ...
├── router/
│   └── index.js              # 路由配置
├── styles/
│   ├── variables.scss        # 全局变量
│   └── common.scss           # 公共样式
└── utils/
    └── auth.js               # 认证相关工具函数
```

### API接口（Mock）
```javascript
// ========== 登录相关接口 ==========

// 1. 账号密码登录
POST /api/auth/login
Body: { username, password }
Response: { token, userInfo }

// 2. 短信验证码登录
// 2.1 发送验证码
POST /api/auth/send-login-code
Body: { phone }
Response: { success: true, expireSeconds: 60 }

// 2.2 验证码登录
POST /api/auth/sms-login
Body: { phone, code }
Response: { token, userInfo }

// 3. 微信扫码登录
// 3.1 获取二维码
GET /api/auth/wx/qrcode
Response: { qrcodeId, qrcodeUrl, expireSeconds: 180 }

// 3.2 轮询扫码状态
GET /api/auth/wx/qrcode/status?qrcodeId=xxx
Response: { status: 'pending' | 'scanned' | 'confirmed' | 'expired', userInfo? }

// ========== 其他认证接口 ==========

// 注册
POST /api/auth/register
Body: { username, phone, password, code }
Response: { token, userInfo }

// 发送验证码（注册/忘记密码）
POST /api/auth/send-code
Body: { phone, type: 'register' | 'forgot' }
Response: { success: true }

// 验证验证码
POST /api/auth/verify-code
Body: { phone, code }
Response: { valid: true }

// 重置密码
POST /api/auth/reset-password
Body: { phone, password }
Response: { success: true }
```

### 路由配置
```javascript
{
  path: '/',
  component: () => import('@/views/landing/index.vue'),
  meta: { title: '检管家 - 政法智慧平台' }
},
{
  path: '/login',
  component: () => import('@/views/auth/Login.vue'),
  meta: { title: '登录', guest: true }
},
{
  path: '/register',
  component: () => import('@/views/auth/Register.vue'),
  meta: { title: '注册', guest: true }
},
{
  path: '/forgot-password',
  component: () => import('@/views/auth/ForgotPassword.vue'),
  meta: { title: '忘记密码', guest: true }
}
```
