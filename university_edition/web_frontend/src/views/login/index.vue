<template>
  <view class="login-container">
    <!-- 背景装饰 -->
    <view class="bg-decoration">
      <view class="circle circle-1"></view>
      <view class="circle circle-2"></view>
      <view class="circle circle-3"></view>
    </view>

    <!-- Logo 区域 -->
    <view class="logo-section">
      <view class="logo-wrapper">
        <text class="logo-text">青朗法治</text>
      </view>
      <text class="slogan">智慧法治平台</text>
    </view>

    <!-- 表单区域 -->
    <view class="form-section">
      <!-- Tab 切换 -->
      <view class="tab-wrapper">
        <view class="tab-item" :class="{ active: isLogin }" @click="switchTab(true)">
          <text>登录</text>
        </view>
        <view class="tab-item" :class="{ active: !isLogin }" @click="switchTab(false)">
          <text>注册</text>
        </view>
        <view class="tab-indicator" :class="{ 'to-right': !isLogin }"></view>
      </view>

      <!-- 登录表单 -->
      <view v-if="isLogin" class="form-content">
        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">👤</text>
            <input
              type="text"
              v-model="loginForm.username"
              placeholder="请输入用户名/手机号"
              class="input-field"
              @input="clearError('username')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">🔒</text>
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="loginForm.password"
              placeholder="请输入密码"
              class="input-field"
              @input="clearError('password')"
            />
            <text class="toggle-password" @click="showPassword = !showPassword">
              {{ showPassword ? '🙈' : '👁️' }}
            </text>
          </view>
        </view>

        <view class="extra-options">
          <checkbox-group @change="rememberChange">
            <label class="remember-label">
              <checkbox :checked="rememberMe" color="#1a365d" style="transform:scale(0.8)" />
              <text>记住我</text>
            </label>
          </checkbox-group>
          <text class="forgot-link">忘记密码？</text>
        </view>

        <view class="error-message" v-if="loginError">
          <text>{{ loginError }}</text>
        </view>

        <button class="submit-btn" @click="handleLogin" :loading="loading" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </view>

      <!-- 注册表单 -->
      <view v-else class="form-content">
        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">👤</text>
            <input
              type="text"
              v-model="registerForm.username"
              placeholder="请输入用户名"
              class="input-field"
              maxlength="20"
              @input="clearError('username')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">📱</text>
            <input
              type="number"
              v-model="registerForm.phone"
              placeholder="请输入手机号"
              class="input-field"
              maxlength="11"
              @input="clearError('phone')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">✉️</text>
            <input
              type="text"
              v-model="registerForm.email"
              placeholder="请输入邮箱（选填）"
              class="input-field"
              @input="clearError('email')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">🎓</text>
            <input
              type="text"
              v-model="registerForm.school"
              placeholder="请输入学校"
              class="input-field"
              @input="clearError('school')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">📚</text>
            <input
              type="text"
              v-model="registerForm.major"
              placeholder="请输入专业"
              class="input-field"
              @input="clearError('major')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">🔒</text>
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="registerForm.password"
              placeholder="请输入密码（6位以上）"
              class="input-field"
              @input="clearError('password')"
            />
            <text class="toggle-password" @click="showPassword = !showPassword">
              {{ showPassword ? '🙈' : '👁️' }}
            </text>
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">🔒</text>
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="registerForm.confirmPassword"
              placeholder="请再次输入密码"
              class="input-field"
              @input="clearError('confirmPassword')"
            />
          </view>
        </view>

        <view class="error-message" v-if="registerError">
          <text>{{ registerError }}</text>
        </view>

        <button class="submit-btn" @click="handleRegister" :loading="loading" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </view>
    </view>

    <!-- 第三方登录 -->
    <view class="third-party-section">
      <view class="divider">
        <view class="divider-line"></view>
        <text class="divider-text">其他登录方式</text>
        <view class="divider-line"></view>
      </view>

      <view class="third-party-icons">
        <view class="third-icon" @click="handleThirdPartyLogin('wechat')">
          <text class="icon-text">💬</text>
          <text class="icon-label">微信</text>
        </view>
        <view class="third-icon" @click="handleThirdPartyLogin('dingtalk')">
          <text class="icon-text">💬</text>
          <text class="icon-label">钉钉</text>
        </view>
        <view class="third-icon" @click="handleThirdPartyLogin('school')">
          <text class="icon-text">🎓</text>
          <text class="icon-label">学校账号</text>
        </view>
      </view>
    </view>

    <!-- 用户协议 -->
    <view class="agreement-section">
      <checkbox-group @change="agreementChange">
        <label class="agreement-label">
          <checkbox :checked="agreedToTerms" color="#1a365d" style="transform:scale(0.8)" />
          <text>我已阅读并同意</text>
        </label>
      </checkbox-group>
      <text class="agreement-link" @click="showAgreement">《用户协议》</text>
      <text class="and-text">和</text>
      <text class="agreement-link" @click="showPrivacy">《隐私政策》</text>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { authApi } from '@/utils/request'

const isLogin = ref(true)
const loading = ref(false)
const showPassword = ref(false)
const rememberMe = ref(false)
const agreedToTerms = ref(false)

// 登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 注册表单
const registerForm = reactive({
  username: '',
  phone: '',
  email: '',
  school: '',
  major: '',
  password: '',
  confirmPassword: ''
})

// 错误信息
const loginError = ref('')
const registerError = ref('')

// 切换 Tab
const switchTab = (login) => {
  isLogin.value = login
  clearAllErrors()
}

// 清除单个错误
const clearError = (field) => {
  if (isLogin.value) {
    loginError.value = ''
  } else {
    registerError.value = ''
  }
}

// 清除所有错误
const clearAllErrors = () => {
  loginError.value = ''
  registerError.value = ''
}

// 记住我
const rememberChange = (e) => {
  rememberMe.value = e.detail.value.length > 0
}

// 用户协议
const agreementChange = (e) => {
  agreedToTerms.value = e.detail.value.length > 0
}

// 登录处理
const handleLogin = async () => {
  // 表单验证
  if (!loginForm.username.trim()) {
    loginError.value = '请输入用户名'
    return
  }
  if (!loginForm.password.trim()) {
    loginError.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    const result = await authApi.login({
      username: loginForm.username,
      password: loginForm.password
    })

    // 保存 token
    uni.setStorageSync('token', result.token)
    uni.setStorageSync('userInfo', result)

    // 记住我
    if (rememberMe.value) {
      uni.setStorageSync('rememberedUser', loginForm.username)
    } else {
      uni.removeStorageSync('rememberedUser')
    }

    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })

    // 跳转到首页
    setTimeout(() => {
      uni.switchTab({
        url: '/pages/dashboard/index'
      })
    }, 1000)
  } catch (error) {
    loginError.value = error.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}

// 注册处理
const handleRegister = async () => {
  // 表单验证
  if (!registerForm.username.trim()) {
    registerError.value = '请输入用户名'
    return
  }
  if (registerForm.username.length < 3) {
    registerError.value = '用户名至少3个字符'
    return
  }
  if (!registerForm.phone.trim()) {
    registerError.value = '请输入手机号'
    return
  }
  if (!/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    registerError.value = '请输入正确的手机号'
    return
  }
  if (!registerForm.school.trim()) {
    registerError.value = '请输入学校'
    return
  }
  if (!registerForm.major.trim()) {
    registerError.value = '请输入专业'
    return
  }
  if (!registerForm.password.trim()) {
    registerError.value = '请输入密码'
    return
  }
  if (registerForm.password.length < 6) {
    registerError.value = '密码至少6位'
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    registerError.value = '两次密码不一致'
    return
  }
  if (!agreedToTerms.value) {
    registerError.value = '请阅读并同意用户协议和隐私政策'
    return
  }

  loading.value = true
  try {
    const result = await authApi.register({
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.username,
      phone: registerForm.phone,
      email: registerForm.email,
      school: registerForm.school,
      major: registerForm.major
    })

    // 保存 token
    uni.setStorageSync('token', result.token)
    uni.setStorageSync('userInfo', result)

    uni.showToast({
      title: '注册成功',
      icon: 'success'
    })

    // 跳转到首页
    setTimeout(() => {
      uni.switchTab({
        url: '/pages/dashboard/index'
      })
    }, 1000)
  } catch (error) {
    registerError.value = error.message || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 第三方登录
const handleThirdPartyLogin = (type) => {
  uni.showToast({
    title: `${type === 'wechat' ? '微信' : type === 'dingtalk' ? '钉钉' : '学校账号'}登录正在开发中`,
    icon: 'none'
  })
}

// 查看用户协议
const showAgreement = () => {
  uni.navigateTo({
    url: '/pages/agreement/index?type=user'
  })
}

// 查看隐私政策
const showPrivacy = () => {
  uni.navigateTo({
    url: '/pages/agreement/index?type=privacy'
  })
}

// 页面加载时检查记住的用户名
onMounted(() => {
  const rememberedUser = uni.getStorageSync('rememberedUser')
  if (rememberedUser) {
    loginForm.username = rememberedUser
    rememberMe.value = true
  }
})
</script>

<script>
export default {
  data() {
    return {}
  },
  methods: {}
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 50%, #3182ce 100%);
  padding: 60rpx 40rpx;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
}

.circle-1 {
  width: 400rpx;
  height: 400rpx;
  top: -100rpx;
  right: -100rpx;
}

.circle-2 {
  width: 300rpx;
  height: 300rpx;
  bottom: 200rpx;
  left: -150rpx;
}

.circle-3 {
  width: 200rpx;
  height: 200rpx;
  bottom: -50rpx;
  right: 50rpx;
}

/* Logo 区域 */
.logo-section {
  text-align: center;
  margin-bottom: 60rpx;
  position: relative;
  z-index: 1;
}

.logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 160rpx;
  height: 160rpx;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 32rpx;
  margin-bottom: 24rpx;
  backdrop-filter: blur(10px);
}

.logo-text {
  font-size: 44rpx;
  font-weight: bold;
  color: #fff;
  letter-spacing: 4rpx;
}

.slogan {
  display: block;
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
  letter-spacing: 8rpx;
}

/* 表单区域 */
.form-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx 32rpx;
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 1;
}

/* Tab 切换 */
.tab-wrapper {
  display: flex;
  position: relative;
  margin-bottom: 40rpx;
  background: #f5f7fa;
  border-radius: 12rpx;
  padding: 6rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  font-size: 28rpx;
  color: #666;
  z-index: 2;
  transition: color 0.3s;
}

.tab-item.active {
  color: #1a365d;
  font-weight: 600;
}

.tab-indicator {
  position: absolute;
  top: 6rpx;
  left: 6rpx;
  width: calc(50% - 6rpx);
  height: calc(100% - 12rpx);
  background: #fff;
  border-radius: 8rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.tab-indicator.to-right {
  transform: translateX(100%);
}

/* 输入框组 */
.form-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.input-group {
  margin-bottom: 24rpx;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: #f5f7fa;
  border-radius: 12rpx;
  padding: 0 24rpx;
  height: 88rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.input-wrapper:focus-within {
  background: #fff;
  border-color: #1a365d;
}

.input-icon {
  font-size: 32rpx;
  margin-right: 16rpx;
}

.input-field {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.toggle-password {
  font-size: 32rpx;
  padding: 10rpx;
}

/* 额外选项 */
.extra-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.remember-label {
  display: flex;
  align-items: center;
  font-size: 24rpx;
  color: #666;
}

.forgot-link {
  font-size: 24rpx;
  color: #1a365d;
}

/* 错误信息 */
.error-message {
  background: #fef0f0;
  padding: 16rpx 24rpx;
  border-radius: 8rpx;
  margin-bottom: 24rpx;
  text-align: center;
}

.error-message text {
  font-size: 24rpx;
  color: #f56c6c;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
  border-radius: 44rpx;
  box-shadow: 0 8rpx 24rpx rgba(26, 54, 93, 0.3);
}

.submit-btn:active {
  transform: scale(0.98);
}

.submit-btn[loading],
.submit-btn[disabled] {
  opacity: 0.7;
}

/* 第三方登录 */
.third-party-section {
  margin-top: 48rpx;
  position: relative;
  z-index: 1;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 32rpx;
}

.divider-line {
  flex: 1;
  height: 1rpx;
  background: rgba(255, 255, 255, 0.3);
}

.divider-text {
  padding: 0 24rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.6);
}

.third-party-icons {
  display: flex;
  justify-content: center;
  gap: 60rpx;
}

.third-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.icon-text {
  width: 80rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  font-size: 40rpx;
  margin-bottom: 12rpx;
  backdrop-filter: blur(10px);
}

.icon-label {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.8);
}

/* 用户协议 */
.agreement-section {
  position: absolute;
  bottom: 40rpx;
  left: 40rpx;
  right: 40rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
  z-index: 1;
}

.agreement-label {
  display: flex;
  align-items: center;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.7);
}

.agreement-link {
  font-size: 22rpx;
  color: #ffd700;
  text-decoration: underline;
}

.and-text {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 8rpx;
}
</style>
