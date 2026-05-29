<template>
  <div class="login-page">
    <!-- 背景 -->
    <div class="login-bg">
      <div class="bg-gradient"></div>
      <div class="bg-pattern"></div>
    </div>

    <!-- 左侧品牌区域 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <div class="logo-icon">
            <svg width="36" height="36" viewBox="0 0 32 32" fill="none">
              <path d="M16 2L4 8v16l12 6 12-6V8L16 2z" fill="white" fill-opacity="0.9"/>
              <path d="M16 6l-8 4v10l8 4 8-4V10l-8-4z" fill="white" fill-opacity="0.3"/>
              <circle cx="16" cy="16" r="4" fill="white"/>
            </svg>
          </div>
          <span class="logo-text">检管家</span>
        </div>

        <h1 class="brand-title">
          智慧法治<br/>
          <span class="gradient-text">赋能政法工作</span>
        </h1>

        <p class="brand-desc">
          打造高效的政法单位案件管理系统<br/>
          实现案件全流程智慧化管理
        </p>

        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-check">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
            </div>
            <span>全流程数字化管理</span>
          </div>
          <div class="feature-item">
            <div class="feature-check">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
            </div>
            <span>AI智能辅助办案</span>
          </div>
          <div class="feature-item">
            <div class="feature-check">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
            </div>
            <span>数据驱动决策</span>
          </div>
        </div>

        <div class="brand-stats">
          <div class="stat-item">
            <div class="stat-value">1000<span class="stat-plus">+</span></div>
            <div class="stat-label">政法单位</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">50000<span class="stat-plus">+</span></div>
            <div class="stat-label">案件管理</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-container">
      <div class="login-card">
        <div class="card-header">
          <h2 class="card-title">欢迎回来</h2>
          <p class="card-subtitle">请选择登录方式继续使用检管家</p>
        </div>

        <!-- 登录方式切换 -->
        <div class="login-tabs">
          <button
            v-for="tab in loginTabs"
            :key="tab.key"
            :class="['tab-btn', { active: activeTab === tab.key }]"
            @click="switchTab(tab.key)"
          >
            <component :is="tab.icon" />
            <span>{{ tab.label }}</span>
          </button>
        </div>

        <!-- 账号密码登录 -->
        <div v-show="activeTab === 'password'" class="tab-content">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            class="login-form"
            @submit.prevent="handlePasswordLogin"
          >
            <div class="form-item">
              <label class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                用户名 / 手机号
              </label>
              <el-input
                v-model="passwordForm.username"
                placeholder="请输入用户名或手机号"
                size="large"
                clearable
                @keyup.enter="handlePasswordLogin"
              >
                <template #prefix>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                </template>
              </el-input>
            </div>

            <div class="form-item">
              <label class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                密码
              </label>
              <el-input
                v-model="passwordForm.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入密码"
                size="large"
                @keyup.enter="handlePasswordLogin"
              >
                <template #prefix>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </template>
                <template #suffix>
                  <el-icon class="password-toggle" @click="showPassword = !showPassword">
                    <View v-if="showPassword" />
                    <Hide v-else />
                  </el-icon>
                </template>
              </el-input>
            </div>

            <div class="form-options">
              <label class="remember-me">
                <input type="checkbox" v-model="rememberMe" />
                <span class="checkbox-custom"></span>
                <span>记住我</span>
              </label>
              <router-link to="/forgot-password" class="forgot-link">忘记密码？</router-link>
            </div>

            <div v-if="loginError" class="error-tip">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="8" x2="12" y2="12"/>
                <line x1="12" y1="16" x2="12.01" y2="16"/>
              </svg>
              <span>{{ loginError }}</span>
            </div>

            <button
              type="submit"
              class="submit-button"
              :class="{ loading: loading }"
              :disabled="loading"
            >
              <span v-if="!loading">登 录</span>
              <span v-else class="loading-text">登录中...</span>
            </button>
          </el-form>
        </div>

        <!-- 手机验证码登录 -->
        <div v-show="activeTab === 'sms'" class="tab-content">
          <el-form
            ref="smsFormRef"
            :model="smsForm"
            :rules="smsRules"
            class="login-form"
            @submit.prevent="handleSmsLogin"
          >
            <div class="form-item">
              <label class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="5" y="2" width="14" height="20" rx="2" ry="2"/>
                  <line x1="12" y1="18" x2="12.01" y2="18"/>
                </svg>
                手机号
              </label>
              <el-input
                v-model="smsForm.phone"
                placeholder="请输入手机号"
                size="large"
                maxlength="11"
                clearable
                @keyup.enter="handleSmsLogin"
              >
                <template #prefix>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="5" y="2" width="14" height="20" rx="2" ry="2"/>
                    <line x1="12" y1="18" x2="12.01" y2="18"/>
                  </svg>
                </template>
              </el-input>
            </div>

            <div class="form-item">
              <label class="form-label">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                验证码
              </label>
              <div class="code-input-wrapper">
                <el-input
                  v-model="smsForm.code"
                  placeholder="请输入验证码"
                  size="large"
                  maxlength="6"
                  @keyup.enter="handleSmsLogin"
                >
                  <template #prefix>
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                  </template>
                </el-input>
                <button
                  type="button"
                  class="send-code-btn"
                  :disabled="countdown > 0 || sendingCode"
                  @click="handleSendCode"
                >
                  {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                </button>
              </div>
            </div>

            <div v-if="loginError" class="error-tip">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="8" x2="12" y2="12"/>
                <line x1="12" y1="16" x2="12.01" y2="16"/>
              </svg>
              <span>{{ loginError }}</span>
            </div>

            <button
              type="submit"
              class="submit-button"
              :class="{ loading: loading }"
              :disabled="loading"
            >
              <span v-if="!loading">验 证 登 录</span>
              <span v-else class="loading-text">登录中...</span>
            </button>
          </el-form>
        </div>

        <!-- 微信扫码登录 -->
        <div v-show="activeTab === 'wechat'" class="tab-content">
          <div class="wechat-login-wrapper">
            <!-- 二维码区域 -->
            <div class="qrcode-area">
              <div v-if="qrcodeLoading" class="qrcode-loading">
                <div class="loading-spinner"></div>
                <span>正在生成二维码...</span>
              </div>
              <div v-else-if="qrcodeError" class="qrcode-error">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <circle cx="12" cy="12" r="10"/>
                  <line x1="15" y1="9" x2="9" y2="15"/>
                  <line x1="9" y1="9" x2="15" y2="15"/>
                </svg>
                <span>{{ qrcodeError }}</span>
                <button class="retry-btn" @click="initQrCode">重新获取</button>
              </div>
              <div v-else class="qrcode-container">
                <div class="qrcode-wrapper">
                  <canvas ref="qrcodeCanvas" class="qrcode-canvas"></canvas>
                </div>
                <div v-if="qrStatus === 'scanned'" class="qrcode-status">
                  <div class="status-icon scanning">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="20 6 9 17 4 12"/>
                    </svg>
                  </div>
                  <span>已扫描，请在手机确认登录</span>
                </div>
                <div v-else-if="qrStatus === 'confirmed'" class="qrcode-status success">
                  <div class="status-icon success">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="20 6 9 17 4 12"/>
                    </svg>
                  </div>
                  <span>登录成功</span>
                </div>
                <div v-else class="qrcode-tip">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="5" y="2" width="14" height="20" rx="2" ry="2"/>
                    <line x1="12" y1="18" x2="12.01" y2="18"/>
                  </svg>
                  <span>请使用微信扫码登录</span>
                </div>
              </div>
            </div>

            <!-- 微信图标 -->
            <div class="wechat-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor">
                <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.047c.134 0 .24-.11.24-.245 0-.06-.024-.12-.04-.177l-.327-1.233a.582.582 0 0 1-.023-.156.49.49 0 0 1 .201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-6.656-6.088V8.87c-.135-.004-.272-.012-.407-.012zm-2.53 3.274c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.97-.982zm4.844 0c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.969-.982z"/>
              </svg>
            </div>

            <p class="wechat-tip">微信扫码 安全便捷</p>
          </div>
        </div>

        <!-- 注册链接 -->
        <div class="auth-footer">
          还没有账号？<router-link to="/register" class="register-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, shallowRef, h } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'

let QRCode = null

// 动态加载qrcode库
const loadQrcode = async () => {
  if (QRCode) return QRCode
  try {
    const module = await import('qrcode')
    QRCode = module.default || module
    return QRCode
  } catch (error) {
    console.warn('qrcode库加载失败，微信扫码功能暂时不可用:', error.message)
    return null
  }
}

const router = useRouter()

// 登录方式配置
const loginTabs = [
  {
    key: 'password',
    label: '密码登录',
    icon: shallowRef({
      render: () => h('svg', {
        width: 18,
        height: 18,
        viewBox: '0 0 24 24',
        fill: 'none',
        stroke: 'currentColor',
        'stroke-width': 2
      }, [
        h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
        h('path', { d: 'M7 11V7a5 5 0 0 1 10 0v4' })
      ])
    })
  },
  {
    key: 'sms',
    label: '验证码登录',
    icon: shallowRef({
      render: () => h('svg', {
        width: 18,
        height: 18,
        viewBox: '0 0 24 24',
        fill: 'none',
        stroke: 'currentColor',
        'stroke-width': 2
      }, [
        h('rect', { x: 5, y: 2, width: 14, height: 20, rx: 2, ry: 2 }),
        h('line', { x1: 12, y1: 18, x2: 12.01, y2: 18 })
      ])
    })
  },
  {
    key: 'wechat',
    label: '微信登录',
    icon: shallowRef({
      render: () => h('svg', {
        width: 18,
        height: 18,
        viewBox: '0 0 24 24',
        fill: 'currentColor'
      }, [
        h('path', { d: 'M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348z' })
      ])
    })
  }
]

const activeTab = ref('password')
const loading = ref(false)
const showPassword = ref(false)
const rememberMe = ref(false)
const loginError = ref('')

// 密码登录表单
const passwordFormRef = ref(null)
const passwordForm = reactive({
  username: '',
  password: ''
})

const passwordRules = {
  username: [
    { required: true, message: '请输入用户名或手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

// 短信登录表单
const smsFormRef = ref(null)
const smsForm = reactive({
  phone: '',
  code: ''
})

const smsRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

// 验证码倒计时
const countdown = ref(0)
const sendingCode = ref(false)
let countdownTimer = null

// 微信二维码相关
const qrcodeCanvas = ref(null)
const qrcodeLoading = ref(false)
const qrcodeError = ref('')
const qrStatus = ref('') // waiting | scanned | confirmed | expired
let qrcodeId = ''
let statusCheckTimer = null

// 切换登录方式
const switchTab = (key) => {
  activeTab.value = key
  loginError.value = ''
  clearQrCodeStatus()

  if (key === 'wechat') {
    initQrCode()
  }
}

// 清除二维码状态
const clearQrCodeStatus = () => {
  if (qrcodeId && !qrStatus.value) {
    authApi.closeWxQrCode(qrcodeId).catch(() => {})
  }
  qrcodeId = ''
  qrStatus.value = ''
  qrcodeError.value = ''
  if (statusCheckTimer) {
    clearInterval(statusCheckTimer)
    statusCheckTimer = null
  }
}

// 初始化微信二维码
const initQrCode = async () => {
  qrcodeLoading.value = true
  qrcodeError.value = ''
  qrStatus.value = ''
  clearQrCodeStatus()

  try {
    const QRLib = await loadQrcode()
    if (!QRLib) {
      qrcodeError.value = '二维码生成库未安装，微信登录暂时不可用'
      return
    }

    // 生成模拟的二维码URL
    const qrcodeId = 'qr_' + Date.now()
    const mockQrUrl = `https://login.example.com/wx?appid=wx123456&state=${qrcodeId}&redirect=https://app.example.com/callback`
    
    // 生成二维码
    await QRLib.toCanvas(qrcodeCanvas.value, mockQrUrl, {
      width: 180,
      margin: 2,
      color: {
        dark: '#000000',
        light: '#ffffff'
      }
    })

    // 开始轮询二维码状态（模拟）
    startQrStatusCheck()
  } catch (error) {
    console.error('获取二维码失败:', error)
    qrcodeError.value = '获取二维码失败，请稍后重试'
    ElMessage.error('获取二维码失败')
  } finally {
    qrcodeLoading.value = false
  }
}

// 轮询二维码状态
const startQrStatusCheck = () => {
  if (statusCheckTimer) {
    clearInterval(statusCheckTimer)
  }

  // 模拟二维码状态变化
  let mockStatusCount = 0
  
  statusCheckTimer = setInterval(async () => {
    if (!qrcodeId) {
      clearInterval(statusCheckTimer)
      return
    }

    mockStatusCount++
    
    // 模拟状态变化：waiting -> scanned -> confirmed
    if (mockStatusCount === 2) {
      qrStatus.value = 'scanned'
    } else if (mockStatusCount === 4) {
      qrStatus.value = 'confirmed'
      clearInterval(statusCheckTimer)
      // 模拟登录成功
      handleLoginSuccess({
        token: 'mock_wechat_token_' + Date.now(),
        userInfo: {
          nickname: '法治先锋',
          avatar: ''
        }
      })
    }
  }, 2000)
}

// 密码登录
const handlePasswordLogin = async () => {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  loginError.value = ''

  try {
    // 模拟登录
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    if (passwordForm.username === 'admin' && passwordForm.password === '123456') {
      handleLoginSuccess({
        token: 'mock_token_' + Date.now(),
        userInfo: {
          username: passwordForm.username,
          nickname: '管理员'
        }
      })
    } else {
      loginError.value = '用户名或密码错误'
    }
  } catch (error) {
    console.error('登录失败:', error)
    loginError.value = error.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}

// 发送验证码
const handleSendCode = async () => {
  if (!smsForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }

  if (!/^1[3-9]\d{9}$/.test(smsForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }

  sendingCode.value = true

  try {
    // 模拟发送验证码
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('验证码已发送')

    // 开始倒计时
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.message || '发送验证码失败')
  } finally {
    sendingCode.value = false
  }
}

// 验证码登录
const handleSmsLogin = async () => {
  const valid = await smsFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  loginError.value = ''

  try {
    // 模拟短信登录
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    if (smsForm.code === '123456') {
      handleLoginSuccess({
        token: 'mock_sms_token_' + Date.now(),
        userInfo: {
          phone: smsForm.phone,
          nickname: '用户' + smsForm.phone.slice(-4)
        }
      })
    } else {
      loginError.value = '验证码错误'
    }
  } catch (error) {
    console.error('登录失败:', error)
    loginError.value = error.message || '登录失败，请检查验证码'
  } finally {
    loading.value = false
  }
}

// 处理登录成功
const handleLoginSuccess = (data) => {
  // 保存用户信息
  localStorage.setItem('userInfo', JSON.stringify(data.userInfo || data))
  localStorage.setItem('token', data.token)

  // 记住我
  if (rememberMe.value) {
    localStorage.setItem('rememberedUser', passwordForm.username)
  } else {
    localStorage.removeItem('rememberedUser')
  }

  ElMessage.success('登录成功')
  router.push('/app/dashboard')
}

// 页面加载
onMounted(() => {
  // 恢复记住的用户名
  const rememberedUser = localStorage.getItem('rememberedUser')
  if (rememberedUser) {
    passwordForm.username = rememberedUser
    rememberMe.value = true
  }
})

// 页面卸载
onUnmounted(() => {
  // 清除定时器
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  if (statusCheckTimer) {
    clearInterval(statusCheckTimer)
  }
  // 关闭二维码
  if (qrcodeId) {
    authApi.closeWxQrCode(qrcodeId).catch(() => {})
  }
})
</script>

<style lang="scss" scoped>
$primary: #1e40af;
$primary-light: #2563eb;
$accent: #06b6d4;
$text-primary: #1e293b;
$text-secondary: #64748b;
$text-muted: #94a3b8;
$success: #10b981;
$error: #ef4444;

.login-page {
  min-height: 100vh;
  display: flex;
  position: relative;
  background: #0f172a;
}

// 背景
.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;

  .bg-gradient {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #0c4a6e 100%);
  }

  .bg-pattern {
    position: absolute;
    inset: 0;
    background-image: 
      radial-gradient(circle at 20% 50%, rgba(37, 99, 235, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 80% 80%, rgba(6, 182, 212, 0.1) 0%, transparent 40%);
  }
}

// 左侧品牌
.login-brand {
  flex: 0 0 50%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 60px;
  position: relative;
  z-index: 1;

  @media (max-width: 1024px) {
    display: none;
  }
}

.brand-content {
  max-width: 520px;
  padding-right: 60px;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 48px;

  .logo-icon {
    width: 56px;
    height: 56px;
    background: linear-gradient(135deg, $primary 0%, $primary-light 100%);
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8px 20px rgba($primary, 0.3);
  }

  .logo-text {
    font-size: 28px;
    font-weight: 700;
    color: #fff;
    letter-spacing: 2px;
  }
}

.brand-title {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
  margin-bottom: 24px;

  .gradient-text {
    background: linear-gradient(135deg, #60a5fa, #22d3ee);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
}

.brand-desc {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
  margin-bottom: 40px;
}

.brand-features {
  margin-bottom: 48px;

  .feature-item {
    display: flex;
    align-items: center;
    gap: 12px;
    color: rgba(255, 255, 255, 0.9);
    font-size: 16px;
    margin-bottom: 16px;

    .feature-check {
      width: 24px;
      height: 24px;
      background: rgba($accent, 0.2);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $accent;
    }
  }
}

.brand-stats {
  display: flex;
  align-items: center;
  gap: 32px;

  .stat-item {
    .stat-value {
      font-size: 32px;
      font-weight: 700;
      color: #fff;

      .stat-plus {
        color: $accent;
      }
    }

    .stat-label {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.6);
    }
  }

  .stat-divider {
    width: 1px;
    height: 40px;
    background: rgba(255, 255, 255, 0.2);
  }
}

// 右侧表单
.login-form-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 1;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);

  @media (max-width: 480px) {
    padding: 32px 24px;
    border-radius: 20px;
  }
}

.card-header {
  text-align: center;
  margin-bottom: 28px;
}

.card-title {
  font-size: 28px;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 8px;
}

.card-subtitle {
  font-size: 15px;
  color: $text-secondary;
}

// 登录方式切换
.login-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 28px;
  background: #f1f5f9;
  padding: 6px;
  border-radius: 12px;

  .tab-btn {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 10px 12px;
    background: transparent;
    border: none;
    border-radius: 8px;
    font-size: 13px;
    font-weight: 500;
    color: $text-secondary;
    cursor: pointer;
    transition: all 0.2s;

    svg {
      flex-shrink: 0;
    }

    &:hover {
      color: $text-primary;
    }

    &.active {
      background: #fff;
      color: $primary;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }
  }
}

// Tab 内容
.tab-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 表单
.login-form {
  :deep(.el-input__wrapper) {
    padding: 4px 16px;
    height: 48px;
    border-radius: 10px;
    box-shadow: none;
    border: 1.5px solid #e2e8f0;
    transition: all 0.2s;

    &:hover {
      border-color: #cbd5e1;
    }

    &.is-focus {
      border-color: $primary;
      box-shadow: 0 0 0 3px rgba($primary, 0.1);
    }
  }

  :deep(.el-input__inner) {
    font-size: 15px;
  }
}

.form-item {
  margin-bottom: 20px;

  .form-label {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 10px;

    svg {
      color: $text-muted;
    }
  }

  .password-toggle {
    cursor: pointer;
    color: $text-muted;
    transition: color 0.2s;

    &:hover {
      color: $primary;
    }
  }
}

// 验证码输入框
.code-input-wrapper {
  display: flex;
  gap: 12px;

  :deep(.el-input) {
    flex: 1;
  }

  .send-code-btn {
    flex-shrink: 0;
    width: 110px;
    height: 48px;
    background: #f1f5f9;
    border: 1.5px solid #e2e8f0;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 500;
    color: $primary;
    cursor: pointer;
    transition: all 0.2s;

    &:hover:not(:disabled) {
      background: rgba($primary, 0.08);
      border-color: $primary;
    }

    &:disabled {
      color: $text-muted;
      cursor: not-allowed;
    }
  }
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: $text-secondary;
  cursor: pointer;

  input[type="checkbox"] {
    display: none;

    &:checked + .checkbox-custom {
      background: $primary;
      border-color: $primary;

      &::after {
        opacity: 1;
        transform: scale(1);
      }
    }
  }

  .checkbox-custom {
    width: 18px;
    height: 18px;
    border: 2px solid #e2e8f0;
    border-radius: 4px;
    position: relative;
    transition: all 0.2s;

    &::after {
      content: '';
      position: absolute;
      left: 5px;
      top: 2px;
      width: 5px;
      height: 9px;
      border: 2px solid #fff;
      border-top: none;
      border-left: none;
      transform: rotate(45deg) scale(0);
      opacity: 0;
      transition: all 0.2s;
    }
  }
}

.forgot-link {
  font-size: 14px;
  color: $primary;
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}

// 错误提示
.error-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fef2f2;
  border-radius: 8px;
  margin-bottom: 16px;
  color: $error;
  font-size: 13px;

  svg {
    flex-shrink: 0;
  }
}

.submit-button {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, $primary 0%, $primary-light 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 14px rgba($primary, 0.35);

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba($primary, 0.4);
  }

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }

  &.loading {
    background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
    box-shadow: none;
  }
}

.loading-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  &::before {
    content: '';
    width: 16px;
    height: 16px;
    border: 2px solid rgba(255, 255, 255, 0.3);
    border-top-color: #fff;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

// 微信扫码登录
.wechat-login-wrapper {
  text-align: center;
  padding: 20px 0;
}

.qrcode-area {
  margin-bottom: 24px;
}

.qrcode-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 180px;
  color: $text-muted;

  .loading-spinner {
    width: 40px;
    height: 40px;
    border: 3px solid #e2e8f0;
    border-top-color: $primary;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
    margin-bottom: 12px;
  }

  span {
    font-size: 14px;
  }
}

.qrcode-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 180px;
  color: $text-muted;

  svg {
    margin-bottom: 12px;
    color: $error;
  }

  span {
    font-size: 14px;
    margin-bottom: 16px;
  }

  .retry-btn {
    padding: 8px 20px;
    background: $primary;
    color: #fff;
    border: none;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      background: $primary-light;
    }
  }
}

.qrcode-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.qrcode-wrapper {
  padding: 16px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);

  .qrcode-canvas {
    display: block;
    width: 180px !important;
    height: 180px !important;
  }
}

.qrcode-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 16px;
  color: $text-secondary;
  font-size: 13px;

  svg {
    color: $success;
  }
}

.qrcode-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 16px;

  .status-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 8px;

    &.scanning {
      background: rgba($accent, 0.1);
      color: $accent;
      animation: pulse 1.5s ease-in-out infinite;
    }

    &.success {
      background: rgba($success, 0.1);
      color: $success;
    }
  }

  span {
    font-size: 13px;
    color: $text-secondary;
  }

  &.success span {
    color: $success;
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.wechat-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 12px;
  background: #07c160;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.wechat-tip {
  font-size: 14px;
  color: $text-muted;
}

.auth-footer {
  text-align: center;
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid #f1f5f9;
  font-size: 14px;
  color: $text-secondary;

  .register-link {
    color: $primary;
    font-weight: 500;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
