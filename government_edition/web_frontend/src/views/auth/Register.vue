<template>
  <div class="register-page">
    <!-- 背景 -->
    <div class="register-bg">
      <div class="bg-gradient"></div>
      <div class="bg-pattern"></div>
    </div>

    <!-- 左侧品牌区域 -->
    <div class="register-brand">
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
          开启智慧<br/>
          <span class="gradient-text">法治新篇章</span>
        </h1>

        <p class="brand-desc">
          加入检管家平台，体验领先的政法智慧解决方案。让执法更规范、服务更便捷、监管更有力。
        </p>

        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-icon">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
            </div>
            <div class="feature-text">
              <span class="feature-title">安全可靠</span>
              <span class="feature-desc">银行级数据安全保障</span>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
              </svg>
            </div>
            <div class="feature-text">
              <span class="feature-title">高效便捷</span>
              <span class="feature-desc">全流程数字化管理</span>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="20" x2="18" y2="10"/>
                <line x1="12" y1="20" x2="12" y2="4"/>
                <line x1="6" y1="20" x2="6" y2="14"/>
              </svg>
            </div>
            <div class="feature-text">
              <span class="feature-title">数据驱动</span>
              <span class="feature-desc">智能分析决策支持</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单 -->
    <div class="register-form-container">
      <div class="register-card">
        <div class="card-header">
          <h2 class="card-title">创建账号</h2>
          <p class="card-subtitle">填写以下信息完成注册</p>
        </div>

        <!-- 注册表单 -->
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          @submit.prevent="handleRegister"
        >
          <div class="form-row">
            <div class="form-item">
              <label class="form-label">用户名</label>
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                size="large"
                maxlength="20"
              />
            </div>
            <div class="form-item">
              <label class="form-label">手机号</label>
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                size="large"
                maxlength="11"
              />
            </div>
          </div>

          <div class="form-item">
            <label class="form-label">密码</label>
            <el-input
              v-model="registerForm.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码（6-20位）"
              size="large"
              @input="checkPasswordStrength"
            >
              <template #suffix>
                <el-icon class="password-toggle" @click="showPassword = !showPassword">
                  <View v-if="showPassword" />
                  <Hide v-else />
                </el-icon>
              </template>
            </el-input>
            <div class="password-strength" v-if="registerForm.password">
              <div class="strength-bars">
                <div class="strength-bar" :class="{ active: passwordStrength.level >= 1, weak: passwordStrength.level === 1 }"></div>
                <div class="strength-bar" :class="{ active: passwordStrength.level >= 2, medium: passwordStrength.level === 2 }"></div>
                <div class="strength-bar" :class="{ active: passwordStrength.level >= 3, strong: passwordStrength.level === 3 }"></div>
              </div>
              <span class="strength-text" :class="passwordStrength.class">{{ passwordStrength.text }}</span>
            </div>
          </div>

          <div class="form-item">
            <label class="form-label">确认密码</label>
            <el-input
              v-model="registerForm.confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              placeholder="请再次输入密码"
              size="large"
            >
              <template #suffix>
                <el-icon class="password-toggle" @click="showConfirmPassword = !showConfirmPassword">
                  <View v-if="showConfirmPassword" />
                  <Hide v-else />
                </el-icon>
              </template>
            </el-input>
          </div>

          <div class="form-item">
            <label class="form-label">验证码</label>
            <div class="code-input">
              <el-input
                v-model="registerForm.code"
                placeholder="请输入验证码"
                size="large"
                maxlength="6"
              />
              <button
                type="button"
                class="code-button"
                :disabled="countdown > 0"
                @click="sendCode"
              >
                {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
              </button>
            </div>
          </div>

          <!-- 角色选择 -->
          <div class="form-item">
            <label class="form-label">选择您的角色</label>
            <div class="role-grid">
              <div
                v-for="role in roles"
                :key="role.value"
                class="role-card"
                :class="{ active: registerForm.role === role.value }"
                @click="registerForm.role = role.value"
              >
                <div class="role-icon" v-html="role.icon"></div>
                <span class="role-name">{{ role.name }}</span>
              </div>
            </div>
          </div>

          <!-- 协议 -->
          <div class="agreement">
            <label class="agreement-label">
              <input type="checkbox" v-model="agreedToTerms" />
              <span class="checkbox-custom"></span>
              <span>我已阅读并同意</span>
              <a href="#" @click.prevent>《用户协议》</a>
              <span>和</span>
              <a href="#" @click.prevent>《隐私政策》</a>
            </label>
          </div>

          <button
            type="submit"
            class="submit-button"
            :class="{ loading: loading }"
            :disabled="loading"
          >
            <span v-if="!loading">立即注册</span>
            <span v-else class="loading-text">注册中...</span>
          </button>
        </el-form>

        <div class="auth-footer">
          已有账号？<router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'
import '@/styles/common.scss'

const router = useRouter()

const registerFormRef = ref(null)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const loading = ref(false)
const countdown = ref(0)
const agreedToTerms = ref(false)

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  code: '',
  role: ''
})

const roles = [
  {
    value: 'ADMIN',
    name: '系统管理员',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>'
  },
  {
    value: 'CASE_MANAGER',
    name: '案件管理',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>'
  },
  {
    value: 'DEPT_HEAD',
    name: '部门负责人',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>'
  },
  {
    value: 'CASE_HANDLER',
    name: '承办人',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>'
  }
]

const passwordStrength = reactive({
  level: 0,
  text: '',
  class: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名3-20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码6位数字', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择您的角色', trigger: 'change' }
  ]
}

const checkPasswordStrength = () => {
  const password = registerForm.password
  if (!password) {
    passwordStrength.level = 0
    passwordStrength.text = ''
    return
  }

  let level = 0
  let text = ''
  let className = ''

  const hasLetter = /[a-zA-Z]/.test(password)
  const hasNumber = /\d/.test(password)
  const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(password)
  const isLongEnough = password.length >= 8

  if (isLongEnough && hasLetter && hasNumber) level = 1
  if (level === 1 && (hasSpecial || isLongEnough)) level = 2
  if (level === 2 && hasSpecial && isLongEnough && password.length >= 12) level = 3

  switch (level) {
    case 1:
      text = '弱'
      className = 'weak'
      break
    case 2:
      text = '中'
      className = 'medium'
      break
    case 3:
      text = '强'
      className = 'strong'
      break
    default:
      text = '密码需包含字母和数字'
      className = 'weak'
  }

  passwordStrength.level = level
  passwordStrength.text = text
  passwordStrength.class = className
}

const sendCode = async () => {
  if (!registerForm.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }

  if (!/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }

  ElMessage.success('验证码已发送')
  countdown.value = 60

  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

const handleRegister = async () => {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  if (!agreedToTerms.value) {
    ElMessage.warning('请阅读并同意用户协议和隐私政策')
    return
  }

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1500))

    const userInfo = {
      username: registerForm.username,
      role: registerForm.role,
      token: 'mock_token_' + Date.now()
    }
    localStorage.setItem('userInfo', JSON.stringify(userInfo))

    // 根据角色跳转到对应首页
    const roleHomeMap = {
      'ADMIN': '/app/case-dashboard/admin',
      'CASE_MANAGER': '/app/case-dashboard/admin',
      'DEPT_HEAD': '/app/case-dashboard/dept-head',
      'CASE_HANDLER': '/app/case-dashboard/case-handler'
    }

    const targetPath = roleHomeMap[registerForm.role] || '/app/dashboard'

    ElMessage.success('注册成功')
    router.push(targetPath)
  } catch (error) {
    ElMessage.error(error.message || '注册失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
$primary: #1e40af;
$primary-light: #2563eb;
$accent: #06b6d4;
$text-primary: #1e293b;
$text-secondary: #64748b;
$text-muted: #94a3b8;

.register-page {
  min-height: 100vh;
  display: flex;
  position: relative;
  background: #0f172a;
}

.register-bg {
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
.register-brand {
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
  max-width: 480px;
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
  font-size: 42px;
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
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
  margin-bottom: 40px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;

  .feature-icon {
    width: 44px;
    height: 44px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $accent;
  }

  .feature-text {
    display: flex;
    flex-direction: column;

    .feature-title {
      font-size: 16px;
      font-weight: 600;
      color: #fff;
    }

    .feature-desc {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.6);
    }
  }
}

// 右侧表单
.register-form-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 1;
  overflow-y: auto;
}

.register-card {
  width: 100%;
  max-width: 480px;
  background: #fff;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);

  @media (max-width: 480px) {
    padding: 32px 24px;
    border-radius: 20px;
  }
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.card-title {
  font-size: 26px;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 8px;
}

.card-subtitle {
  font-size: 14px;
  color: $text-secondary;
}

// 表单
.register-form {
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

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
}

.form-item {
  margin-bottom: 20px;

  .form-label {
    display: block;
    font-size: 14px;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 8px;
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

.password-strength {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;

  .strength-bars {
    display: flex;
    gap: 4px;
    flex: 1;
  }

  .strength-bar {
    height: 4px;
    flex: 1;
    background: #e2e8f0;
    border-radius: 2px;
    transition: background 0.2s;

    &.active {
      &.weak { background: #ef4444; }
      &.medium { background: #f59e0b; }
      &.strong { background: #10b981; }
    }
  }

  .strength-text {
    font-size: 12px;

    &.weak { color: #ef4444; }
    &.medium { color: #f59e0b; }
    &.strong { color: #10b981; }
  }
}

.code-input {
  display: flex;
  gap: 12px;

  :deep(.el-input) {
    flex: 1;
  }

  .code-button {
    flex-shrink: 0;
    width: 120px;
    height: 48px;
    background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.2));
    border: 1.5px solid $primary;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 500;
    color: $primary;
    cursor: pointer;
    transition: all 0.2s;

    &:hover:not(:disabled) {
      background: rgba($primary, 0.15);
    }

    &:disabled {
      color: $text-muted;
      border-color: #e2e8f0;
      background: #f8fafc;
      cursor: not-allowed;
    }
  }
}

.role-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;

  @media (max-width: 480px) {
    grid-template-columns: repeat(2, 1fr);
  }
}

.role-card {
  padding: 16px 12px;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #cbd5e1;
    background: #f1f5f9;
  }

  &.active {
    border-color: $primary;
    background: rgba($primary, 0.05);

    .role-icon {
      color: $primary;
    }

    .role-name {
      color: $primary;
    }
  }

  .role-icon {
    color: $text-secondary;
    margin-bottom: 8px;
    display: flex;
    justify-content: center;
  }

  .role-name {
    font-size: 12px;
    font-weight: 500;
    color: $text-primary;
  }
}

.agreement {
  margin-bottom: 24px;

  .agreement-label {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;
    font-size: 13px;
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
      width: 16px;
      height: 16px;
      border: 2px solid #e2e8f0;
      border-radius: 4px;
      position: relative;
      transition: all 0.2s;

      &::after {
        content: '';
        position: absolute;
        left: 4px;
        top: 1px;
        width: 5px;
        height: 8px;
        border: 2px solid #fff;
        border-top: none;
        border-left: none;
        transform: rotate(45deg) scale(0);
        opacity: 0;
        transition: all 0.2s;
      }
    }

    a {
      color: $primary;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.submit-button {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, $primary 0%, $primary-light 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border: none;
  border-radius: 12px;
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

.auth-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: $text-secondary;

  .login-link {
    color: $primary;
    font-weight: 500;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
