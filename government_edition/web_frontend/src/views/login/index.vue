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
        <text class="logo-text">检管家</text>
      </view>
      <text class="slogan">智慧法治平台</text>
    </view>

    <!-- 表单区域 -->
    <view class="form-section">
      <!-- 登录方式 Tab 切换 -->
      <view class="login-tabs">
        <view 
          class="login-tab" 
          :class="{ active: loginMethod === 'password' }" 
          @click="switchLoginMethod('password')"
        >
          <text class="tab-icon">🔐</text>
          <text class="tab-text">密码登录</text>
        </view>
        <view 
          class="login-tab" 
          :class="{ active: loginMethod === 'sms' }" 
          @click="switchLoginMethod('sms')"
        >
          <text class="tab-icon">📱</text>
          <text class="tab-text">验证码登录</text>
        </view>
        <view 
          class="login-tab" 
          :class="{ active: loginMethod === 'qrcode' }" 
          @click="switchLoginMethod('qrcode')"
        >
          <text class="tab-icon">💳</text>
          <text class="tab-text">扫码登录</text>
        </view>
      </view>

      <!-- 密码登录 -->
      <view v-if="loginMethod === 'password'" class="form-content">
        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">👤</text>
            <input
              type="text"
              v-model="passwordForm.account"
              placeholder="请输入用户名/手机号"
              class="input-field"
              @input="clearError('password')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">🔒</text>
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="passwordForm.password"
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
          <text class="forgot-link" @click="goToForgotPassword">忘记密码？</text>
        </view>

        <view class="error-message" v-if="loginError">
          <text>{{ loginError }}</text>
        </view>

        <button class="submit-btn" @click="handlePasswordLogin" :loading="loading" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>

        <view class="register-hint">
          <text class="hint-text">还没有账号？</text>
          <text class="register-link" @click="goToRegister">立即注册</text>
        </view>
      </view>

      <!-- 验证码登录 -->
      <view v-if="loginMethod === 'sms'" class="form-content">
        <view class="input-group">
          <view class="input-wrapper">
            <text class="input-icon">📱</text>
            <input
              type="number"
              v-model="smsForm.phone"
              placeholder="请输入手机号"
              class="input-field"
              maxlength="11"
              @input="clearError('sms')"
            />
          </view>
        </view>

        <view class="input-group">
          <view class="input-wrapper sms-input-wrapper">
            <text class="input-icon">🔢</text>
            <input
              type="number"
              v-model="smsForm.code"
              placeholder="请输入验证码"
              class="input-field"
              maxlength="6"
              @input="clearError('sms')"
            />
          </view>
          <view class="sms-code-btn">
            <button 
              class="send-code-btn" 
              :disabled="smsCountdown > 0" 
              @click="sendSmsCode"
              :loading="sendingCode"
            >
              {{ smsCountdown > 0 ? `${smsCountdown}s` : '获取验证码' }}
            </button>
          </view>
        </view>

        <view class="error-message" v-if="loginError">
          <text>{{ loginError }}</text>
        </view>

        <button class="submit-btn" @click="handleSmsLogin" :loading="loading" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>

        <view class="register-hint">
          <text class="hint-text">还没有账号？</text>
          <text class="register-link" @click="goToRegister">立即注册</text>
        </view>
      </view>

      <!-- 扫码登录 -->
      <view v-if="loginMethod === 'qrcode'" class="form-content">
        <view class="qrcode-section">
          <!-- 二维码容器 -->
          <view class="qrcode-wrapper" @click="refreshQrcode">
            <!-- 加载中状态 -->
            <view v-if="qrcodeLoading" class="qrcode-loading">
              <view class="loading-spinner"></view>
              <text class="loading-text">正在生成二维码...</text>
            </view>
            
            <!-- 二维码 -->
            <image 
              v-else-if="qrcodeUrl" 
              :src="qrcodeUrl" 
              class="qrcode-image" 
              mode="aspectFit"
            ></image>
            
            <!-- 过期/失败状态 -->
            <view v-else class="qrcode-expired">
              <text class="expired-icon">🔄</text>
              <text class="expired-text">点击刷新二维码</text>
            </view>
          </view>

          <!-- 二维码说明 -->
          <view class="qrcode-tips">
            <text class="tips-text" v-if="qrcodeStatus === 'pending'">请使用微信扫描二维码登录</text>
            <text class="tips-text" v-else-if="qrcodeStatus === 'scanned'">已扫描，请在手机确认登录</text>
            <text class="tips-text" v-else-if="qrcodeStatus === 'confirmed'">登录成功，正在跳转...</text>
            <text class="tips-text expired" v-else-if="qrcodeStatus === 'expired'">二维码已过期，点击刷新</text>
          </view>

          <!-- 扫码状态指示 -->
          <view class="scan-status" v-if="qrcodeUuid">
            <view class="status-dot" :class="qrcodeStatus"></view>
            <text class="status-text">
              {{ qrcodeStatus === 'pending' ? '等待扫码' : 
                 qrcodeStatus === 'scanned' ? '已扫码待确认' : 
                 qrcodeStatus === 'confirmed' ? '登录成功' : '已过期' }}
            </text>
          </view>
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
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { authApi } from '@/utils/request'

// 登录方式
const loginMethod = ref('password')
const loading = ref(false)
const showPassword = ref(false)
const rememberMe = ref(false)
const agreedToTerms = ref(true)

// 密码登录表单
const passwordForm = reactive({
  account: '',
  password: ''
})

// 短信登录表单
const smsForm = reactive({
  phone: '',
  code: ''
})

// 错误信息
const loginError = ref('')

// 验证码倒计时
const smsCountdown = ref(0)
const sendingCode = ref(false)
let smsTimer = null

// 二维码状态
const qrcodeLoading = ref(false)
const qrcodeUrl = ref('')
const qrcodeUuid = ref('')
const qrcodeStatus = ref('pending')
let qrcodePollingTimer = null

// 切换登录方式
const switchLoginMethod = (method) => {
  loginMethod.value = method
  clearAllErrors()
  
  if (method === 'qrcode') {
    generateQrcode()
  } else {
    stopQrcodePolling()
  }
}

// 清除错误
const clearError = (type) => {
  loginError.value = ''
}

const clearAllErrors = () => {
  loginError.value = ''
}

// 记住我
const rememberChange = (e) => {
  rememberMe.value = e.detail.value.length > 0
}

// 用户协议
const agreementChange = (e) => {
  agreedToTerms.value = e.detail.value.length > 0
}

// 密码登录
const handlePasswordLogin = async () => {
  if (!passwordForm.account.trim()) {
    loginError.value = '请输入用户名/手机号'
    return
  }
  if (!passwordForm.password.trim()) {
    loginError.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    const result = await authApi.loginByPassword({
      account: passwordForm.account,
      password: passwordForm.password
    })

    handleLoginSuccess(result)
  } catch (error) {
    loginError.value = error.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}

// 发送短信验证码
const sendSmsCode = async () => {
  if (!smsForm.phone.trim()) {
    loginError.value = '请输入手机号'
    return
  }
  if (!/^1[3-9]\d{9}$/.test(smsForm.phone)) {
    loginError.value = '请输入正确的手机号'
    return
  }

  sendingCode.value = true
  try {
    await authApi.sendLoginSmsCode({
      phone: smsForm.phone
    })

    uni.showToast({
      title: '验证码已发送',
      icon: 'success'
    })

    // 开始倒计时
    smsCountdown.value = 60
    smsTimer = setInterval(() => {
      smsCountdown.value--
      if (smsCountdown.value <= 0) {
        clearInterval(smsTimer)
        smsTimer = null
      }
    }, 1000)
  } catch (error) {
    loginError.value = error.message || '验证码发送失败'
  } finally {
    sendingCode.value = false
  }
}

// 短信登录
const handleSmsLogin = async () => {
  if (!smsForm.phone.trim()) {
    loginError.value = '请输入手机号'
    return
  }
  if (!smsForm.code.trim()) {
    loginError.value = '请输入验证码'
    return
  }
  if (!/^\d{6}$/.test(smsForm.code)) {
    loginError.value = '验证码为6位数字'
    return
  }

  loading.value = true
  try {
    const result = await authApi.loginBySms({
      phone: smsForm.phone,
      code: smsForm.code
    })

    handleLoginSuccess(result)
  } catch (error) {
    loginError.value = error.message || '登录失败，验证码错误或已过期'
  } finally {
    loading.value = false
  }
}

// 生成二维码
const generateQrcode = async () => {
  qrcodeLoading.value = true
  qrcodeUrl.value = ''
  qrcodeUuid.value = ''
  qrcodeStatus.value = 'pending'

  try {
    const result = await authApi.getLoginQrcode()
    qrcodeUuid.value = result.uuid
    qrcodeUrl.value = result.qrcodeUrl
    
    // 开始轮询二维码状态
    startQrcodePolling()
  } catch (error) {
    console.error('生成二维码失败:', error)
    qrcodeStatus.value = 'expired'
  } finally {
    qrcodeLoading.value = false
  }
}

// 刷新二维码
const refreshQrcode = () => {
  if (qrcodeStatus.value === 'expired' || !qrcodeUrl.value) {
    generateQrcode()
  }
}

// 开始轮询二维码状态
const startQrcodePolling = () => {
  stopQrcodePolling()
  
  qrcodePollingTimer = setInterval(async () => {
    if (!qrcodeUuid.value) return
    
    try {
      const result = await authApi.getQrcodeStatus(qrcodeUuid.value)
      
      if (result.status === 'scanned') {
        qrcodeStatus.value = 'scanned'
      } else if (result.status === 'confirmed') {
        qrcodeStatus.value = 'confirmed'
        stopQrcodePolling()
        
        // 登录成功
        handleLoginSuccess(result)
      } else if (result.status === 'expired') {
        qrcodeStatus.value = 'expired'
        qrcodeUrl.value = ''
        stopQrcodePolling()
      }
    } catch (error) {
      console.error('轮询二维码状态失败:', error)
    }
  }, 2000)
}

// 停止轮询
const stopQrcodePolling = () => {
  if (qrcodePollingTimer) {
    clearInterval(qrcodePollingTimer)
    qrcodePollingTimer = null
  }
}

// 处理登录成功
const handleLoginSuccess = (result) => {
  // 保存 token
  uni.setStorageSync('token', result.token)
  uni.setStorageSync('userInfo', result.userInfo || result)

  // 记住我
  if (rememberMe.value) {
    uni.setStorageSync('rememberedUser', passwordForm.account || smsForm.phone)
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
}

// 跳转到注册页面
const goToRegister = () => {
  uni.navigateTo({
    url: '/pages/login/register'
  })
}

// 跳转到忘记密码页面
const goToForgotPassword = () => {
  uni.navigateTo({
    url: '/pages/login/forgot-password'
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

// 页面加载
onMounted(() => {
  const rememberedUser = uni.getStorageSync('rememberedUser')
  if (rememberedUser) {
    passwordForm.account = rememberedUser
    rememberMe.value = true
  }
})

// 页面卸载
onUnmounted(() => {
  // 清理定时器
  if (smsTimer) {
    clearInterval(smsTimer)
  }
  stopQrcodePolling()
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
  margin-bottom: 50rpx;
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

/* 登录方式 Tab */
.login-tabs {
  display: flex;
  justify-content: space-between;
  margin-bottom: 40rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #eee;
}

.login-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;
  opacity: 0.5;
  transition: all 0.3s;
}

.login-tab.active {
  opacity: 1;
}

.login-tab.active .tab-text {
  color: #1a365d;
  font-weight: 600;
}

.tab-icon {
  font-size: 40rpx;
  margin-bottom: 8rpx;
}

.tab-text {
  font-size: 24rpx;
  color: #666;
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

.sms-input-wrapper {
  flex: 1;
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

/* 验证码按钮 */
.sms-code-btn {
  margin-left: 20rpx;
}

.send-code-btn {
  width: 200rpx;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  color: #fff;
  font-size: 24rpx;
  border: none;
  border-radius: 12rpx;
  padding: 0;
}

.send-code-btn[disabled] {
  background: #ccc;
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

/* 注册提示 */
.register-hint {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 32rpx;
  font-size: 24rpx;
}

.hint-text {
  color: #999;
}

.register-link {
  color: #1a365d;
  font-weight: 600;
  margin-left: 8rpx;
}

/* 二维码区域 */
.qrcode-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
}

.qrcode-wrapper {
  width: 400rpx;
  height: 400rpx;
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.qrcode-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.loading-spinner {
  width: 80rpx;
  height: 80rpx;
  border: 4rpx solid #f3f3f3;
  border-top: 4rpx solid #1a365d;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 20rpx;
  font-size: 24rpx;
  color: #999;
}

.qrcode-image {
  width: 360rpx;
  height: 360rpx;
}

.qrcode-expired {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.expired-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.expired-text {
  font-size: 26rpx;
  color: #666;
}

/* 二维码提示 */
.qrcode-tips {
  margin-top: 32rpx;
  text-align: center;
}

.tips-text {
  font-size: 28rpx;
  color: #666;
}

.tips-text.expired {
  color: #f56c6c;
}

/* 扫码状态 */
.scan-status {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
  padding: 12rpx 24rpx;
  background: #f5f7fa;
  border-radius: 30rpx;
}

.status-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  margin-right: 12rpx;
  background: #ccc;
}

.status-dot.pending {
  background: #e6a23c;
  animation: pulse 1.5s infinite;
}

.status-dot.scanned {
  background: #409eff;
  animation: pulse 1s infinite;
}

.status-dot.confirmed {
  background: #67c23a;
}

.status-dot.expired {
  background: #f56c6c;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-text {
  font-size: 24rpx;
  color: #666;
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
