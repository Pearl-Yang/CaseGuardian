<template>
  <div class="forgot-page">
    <!-- 背景 -->
    <div class="forgot-bg">
      <div class="bg-gradient"></div>
      <div class="bg-pattern"></div>
    </div>

    <!-- 左侧品牌区域 -->
    <div class="forgot-brand">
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
          找回您的<br/>
          <span class="gradient-text">账号密码</span>
        </h1>

        <p class="brand-desc">
          我们会帮助您重置密码。请按照步骤提示操作，整个过程安全快捷，只需几分钟即可完成。
        </p>

        <div class="brand-tips">
          <div class="tip-item">
            <div class="tip-icon">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </div>
            <span>密码安全加密传输</span>
          </div>
          <div class="tip-item">
            <div class="tip-icon">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
            </div>
            <span>多重身份验证保护</span>
          </div>
          <div class="tip-item">
            <div class="tip-icon">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
            </div>
            <span>操作简便快捷</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧表单 -->
    <div class="forgot-form-container">
      <div class="forgot-card">
        <div class="card-header">
          <h2 class="card-title">重置密码</h2>
          <p class="card-subtitle">通过手机号验证身份</p>
        </div>

        <!-- 步骤指示器 -->
        <div class="steps">
          <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
            <div class="step-num">
              <svg v-if="currentStep > 1" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              <span v-else>1</span>
            </div>
            <span class="step-text">验证手机</span>
          </div>
          <div class="step-line" :class="{ active: currentStep > 1 }"></div>
          <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
            <div class="step-num">
              <svg v-if="currentStep > 2" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              <span v-else>2</span>
            </div>
            <span class="step-text">设置密码</span>
          </div>
          <div class="step-line" :class="{ active: currentStep > 2 }"></div>
          <div class="step" :class="{ active: currentStep >= 3 }">
            <div class="step-num">
              <span>3</span>
            </div>
            <span class="step-text">完成</span>
          </div>
        </div>

        <!-- 步骤1 -->
        <div v-if="currentStep === 1" class="step-content">
          <el-form
            ref="step1FormRef"
            :model="step1Form"
            :rules="step1Rules"
            @submit.prevent="handleVerifyPhone"
          >
            <div class="form-item">
              <label class="form-label">手机号</label>
              <el-input
                v-model="step1Form.phone"
                placeholder="请输入注册的手机号"
                size="large"
              >
                <template #prefix>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
                  </svg>
                </template>
              </el-input>
            </div>

            <button
              type="submit"
              class="submit-button"
              :class="{ loading: loading }"
              :disabled="loading"
            >
              <span v-if="!loading">下一步</span>
              <span v-else class="loading-text">验证中...</span>
            </button>
          </el-form>
        </div>

        <!-- 步骤2 -->
        <div v-if="currentStep === 2" class="step-content">
          <div class="code-tip">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>验证码已发送至 <strong>{{ maskedPhone }}</strong></span>
          </div>

          <el-form
            ref="step2FormRef"
            :model="step2Form"
            :rules="step2Rules"
            @submit.prevent="handleVerifyCode"
          >
            <div class="form-item">
              <label class="form-label">验证码</label>
              <div class="code-input">
                <el-input
                  v-model="step2Form.code"
                  placeholder="请输入6位验证码"
                  size="large"
                  maxlength="6"
                />
                <button type="button" class="resend-btn" :disabled="countdown > 0" @click="resendCode">
                  {{ countdown > 0 ? `${countdown}s` : '重发' }}
                </button>
              </div>
            </div>

            <div class="button-row">
              <button type="button" class="back-btn" @click="goBack">返回</button>
              <button
                type="submit"
                class="submit-button"
                :class="{ loading: loading }"
                :disabled="loading"
              >
                <span v-if="!loading">验证并继续</span>
                <span v-else class="loading-text">验证中...</span>
              </button>
            </div>
          </el-form>
        </div>

        <!-- 步骤3 -->
        <div v-if="currentStep === 3" class="step-content">
          <div class="success-tip">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>身份验证成功，请设置新密码</span>
          </div>

          <el-form
            ref="step3FormRef"
            :model="step3Form"
            :rules="step3Rules"
            @submit.prevent="handleResetPassword"
          >
            <div class="form-item">
              <label class="form-label">新密码</label>
              <el-input
                v-model="step3Form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入新密码（6-20位）"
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
              <div class="password-strength" v-if="step3Form.password">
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
                v-model="step3Form.confirmPassword"
                :type="showConfirmPassword ? 'text' : 'password'"
                placeholder="请再次输入新密码"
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

            <div class="button-row">
              <button type="button" class="back-btn" @click="goBack">返回</button>
              <button
                type="submit"
                class="submit-button"
                :class="{ loading: loading }"
                :disabled="loading"
              >
                <span v-if="!loading">确认重置</span>
                <span v-else class="loading-text">重置中...</span>
              </button>
            </div>
          </el-form>
        </div>

        <!-- 步骤4: 成功 -->
        <div v-if="currentStep === 4" class="step-content success-content">
          <div class="success-icon">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
          </div>
          <h3 class="success-title">密码重置成功</h3>
          <p class="success-desc">您的密码已成功重置，请使用新密码登录</p>
          <button class="submit-button" @click="goToLogin">立即登录</button>
        </div>

        <div class="auth-footer" v-if="currentStep < 4">
          想起密码了？<router-link to="/login">返回登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'
import '@/styles/common.scss'

const router = useRouter()

const currentStep = ref(1)
const loading = ref(false)
const countdown = ref(0)
const step1FormRef = ref(null)
const step2FormRef = ref(null)
const step3FormRef = ref(null)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const step1Form = reactive({ phone: '' })
const step2Form = reactive({ code: '' })
const step3Form = reactive({ password: '', confirmPassword: '' })

const passwordStrength = reactive({
  level: 0,
  text: '',
  class: ''
})

const maskedPhone = computed(() => {
  const phone = step1Form.phone
  if (phone.length >= 11) {
    return phone.substring(0, 3) + '****' + phone.substring(7)
  }
  return phone
})

const step1Rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const step2Rules = {
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码6位数字', trigger: 'blur' }
  ]
}

const step3Rules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== step3Form.password) {
          callback(new Error('两次密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const checkPasswordStrength = () => {
  const password = step3Form.password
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
    case 1: text = '弱'; className = 'weak'; break
    case 2: text = '中'; className = 'medium'; break
    case 3: text = '强'; className = 'strong'; break
    default: text = '密码需包含字母和数字'; className = 'weak'
  }

  passwordStrength.level = level
  passwordStrength.text = text
  passwordStrength.class = className
}

const sendCode = async () => {
  if (!step1Form.phone || !/^1[3-9]\d{9}$/.test(step1Form.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return false
  }

  ElMessage.success('验证码已发送')
  countdown.value = 60

  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)

  return true
}

const resendCode = () => {
  sendCode()
}

const handleVerifyPhone = async () => {
  const valid = await step1FormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    await sendCode()
    currentStep.value = 2
  } catch (error) {
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleVerifyCode = async () => {
  const valid = await step2FormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1000))
    currentStep.value = 3
  } catch (error) {
    ElMessage.error('验证码错误')
  } finally {
    loading.value = false
  }
}

const handleResetPassword = async () => {
  const valid = await step3FormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1500))
    currentStep.value = 4
    ElMessage.success('密码重置成功')
  } catch (error) {
    ElMessage.error('密码重置失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  if (currentStep.value > 1) currentStep.value--
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
$primary: #1e40af;
$primary-light: #2563eb;
$accent: #06b6d4;
$text-primary: #1e293b;
$text-secondary: #64748b;
$text-muted: #94a3b8;

.forgot-page {
  min-height: 100vh;
  display: flex;
  position: relative;
  background: #0f172a;
}

.forgot-bg {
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
.forgot-brand {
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
  font-size: 17px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
  margin-bottom: 48px;
}

.brand-tips {
  display: flex;
  flex-direction: column;
  gap: 20px;

  .tip-item {
    display: flex;
    align-items: center;
    gap: 14px;
    color: rgba(255, 255, 255, 0.9);
    font-size: 15px;

    .tip-icon {
      width: 40px;
      height: 40px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $accent;
    }
  }
}

// 右侧表单
.forgot-form-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 1;
}

.forgot-card {
  width: 100%;
  max-width: 440px;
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

// 步骤指示器
.steps {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  padding: 0 20px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;

  .step-num {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: #e2e8f0;
    color: $text-muted;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: 600;
    transition: all 0.3s;
  }

  .step-text {
    font-size: 12px;
    color: $text-muted;
    transition: all 0.3s;
  }

  &.active {
    .step-num {
      background: $primary;
      color: #fff;
    }

    .step-text {
      color: $primary;
      font-weight: 500;
    }
  }

  &.completed {
    .step-num {
      background: #10b981;
      color: #fff;
    }
  }
}

.step-line {
  width: 50px;
  height: 2px;
  background: #e2e8f0;
  margin: 0 8px;
  margin-bottom: 24px;
  transition: background 0.3s;

  &.active {
    background: #10b981;
  }
}

// 表单
.step-content {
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

.code-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #f0fdf4;
  color: #166534;
  padding: 12px 16px;
  border-radius: 10px;
  margin-bottom: 24px;
  font-size: 14px;

  svg {
    color: #10b981;
    flex-shrink: 0;
  }

  strong {
    color: #166534;
  }
}

.code-input {
  display: flex;
  gap: 12px;

  :deep(.el-input) {
    flex: 1;
  }

  .resend-btn {
    flex-shrink: 0;
    width: 80px;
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

.button-row {
  display: flex;
  gap: 12px;
}

.back-btn {
  flex: 1;
  height: 48px;
  background: #f8fafc;
  border: 1.5px solid #e2e8f0;
  border-radius: 10px;
  color: $text-secondary;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: #f1f5f9;
    border-color: #cbd5e1;
  }
}

.submit-button {
  flex: 2;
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

// 成功状态
.success-content {
  text-align: center;
  padding: 20px 0;

  .success-icon {
    width: 80px;
    height: 80px;
    background: #d1fae5;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    color: #10b981;
  }

  .success-title {
    font-size: 24px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 12px;
  }

  .success-desc {
    font-size: 14px;
    color: $text-secondary;
    margin-bottom: 32px;
  }

  .submit-button {
    flex: none;
    width: auto;
    padding: 0 48px;
  }
}

.success-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #d1fae5;
  color: #065f46;
  padding: 12px 16px;
  border-radius: 10px;
  margin-bottom: 24px;
  font-size: 14px;

  svg {
    color: #10b981;
    flex-shrink: 0;
  }
}

.auth-footer {
  text-align: center;
  margin-top: 32px;
  font-size: 14px;
  color: $text-secondary;

  a {
    color: $primary;
    font-weight: 500;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
