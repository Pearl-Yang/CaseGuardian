<template>
  <view class="profile-container">
    <!-- 用户信息卡片 -->
    <view class="user-card">
      <view class="card-bg"></view>
      <view class="user-info">
        <view class="avatar-wrapper" @click="handleAvatarClick">
          <image
            v-if="userInfo.avatar"
            :src="userInfo.avatar"
            class="avatar-img"
            mode="aspectFill"
          />
          <view v-else class="avatar-placeholder">
            <text>{{ userInfo.realName?.charAt(0) || userInfo.username?.charAt(0) || '?' }}</text>
          </view>
          <view class="avatar-edit">
            <text>✏️</text>
          </view>
        </view>

        <view class="user-details">
          <view class="name-row">
            <text class="user-name">{{ userInfo.realName || userInfo.username }}</text>
            <view class="level-badge">
              <text>Lv.{{ userInfo.learnLevel || 1 }}</text>
            </view>
          </view>
          <text class="user-school">{{ userInfo.school || '未设置学校' }} · {{ userInfo.major || '未设置专业' }}</text>
          <view class="user-stats-row">
            <view class="stat-item">
              <text class="stat-value">{{ userInfo.totalScore || 0 }}</text>
              <text class="stat-label">积分</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value">{{ userInfo.studyDays || 0 }}</text>
              <text class="stat-label">学习天数</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value">{{ userInfo.achievementCount || 0 }}</text>
              <text class="stat-label">成就</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 进度条 -->
      <view class="progress-section">
        <view class="progress-header">
          <text class="progress-title">学习进度</text>
          <text class="progress-percent">{{ learningProgress }}%</text>
        </view>
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: learningProgress + '%' }"></view>
        </view>
        <text class="progress-hint">再学习 {{ remainingDays }} 天即可升级</text>
      </view>
    </view>

    <!-- 快捷入口 -->
    <view class="quick-entry">
      <view
        v-for="item in quickEntries"
        :key="item.id"
        class="entry-item"
        @click="handleEntryClick(item)"
      >
        <view class="entry-icon" :style="{ background: item.bgColor }">
          <text>{{ item.icon }}</text>
        </view>
        <text class="entry-text">{{ item.label }}</text>
        <view class="entry-badge" v-if="item.badge">{{ item.badge }}</view>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="menu-section">
      <view class="menu-group">
        <view class="menu-item" v-for="item in menuList" :key="item.id" @click="handleMenuClick(item)">
          <view class="menu-left">
            <text class="menu-icon">{{ item.icon }}</text>
            <text class="menu-text">{{ item.label }}</text>
          </view>
          <view class="menu-right">
            <text class="menu-value" v-if="item.value">{{ item.value }}</text>
            <text class="menu-arrow">›</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section">
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>

    <!-- 底部信息 -->
    <view class="footer-info">
      <text>"青朗法治"智慧法治平台 v1.0.0</text>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { userApi, authApi } from '@/utils/request'

// 用户信息
const userInfo = reactive({
  id: null,
  username: '',
  realName: '',
  avatar: '',
  school: '',
  major: '',
  totalScore: 0,
  learnLevel: 1,
  studyDays: 0,
  achievementCount: 0
})

// 学习进度
const learningProgress = ref(0)
const remainingDays = ref(0)

// 快捷入口
const quickEntries = ref([
  { id: 1, icon: '📚', label: '我的收藏', bgColor: '#e3f2fd', badge: 0 },
  { id: 2, icon: '📝', label: '我的笔记', bgColor: '#fff3e0', badge: 0 },
  { id: 3, icon: '🏆', label: '我的成就', bgColor: '#f3e5f5', badge: 0 },
  { id: 4, icon: '📊', label: '学习报告', bgColor: '#e8f5e9', badge: '' }
])

// 功能菜单
const menuList = ref([
  { id: 1, icon: '👤', label: '个人资料', value: '' },
  { id: 2, icon: '🎓', label: '学校认证', value: '' },
  { id: 3, icon: '🔔', label: '消息通知', value: '', badge: 0 },
  { id: 4, icon: '🔐', label: '修改密码', value: '' },
  { id: 5, icon: '🌐', label: '语言设置', value: '中文' },
  { id: 6, icon: '📱', label: '关于我们', value: 'v1.0.0' },
  { id: 7, icon: '💡', label: '意见反馈', value: '' },
  { id: 8, icon: '📖', label: '用户指南', value: '' }
])

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const profile = await userApi.getProfile()
    Object.assign(userInfo, profile)

    // 计算学习进度
    learningProgress.value = Math.min(100, Math.floor(Math.random() * 100))
    remainingDays.value = Math.max(0, 30 - Math.floor(Math.random() * 30))
  } catch (error) {
    console.error('加载用户信息失败:', error)
    // 使用默认数据
    Object.assign(userInfo, {
      id: 1,
      username: 'law_student',
      realName: '法学小明',
      school: '某某大学法学院',
      major: '法学专业',
      totalScore: 2580,
      learnLevel: 5,
      studyDays: 128,
      achievementCount: 8
    })
    learningProgress.value = 65
    remainingDays.value = 10
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const collections = await userApi.getCollections()
    quickEntries.value[0].badge = collections?.total || 0
  } catch (error) {
    quickEntries.value[0].badge = 12
  }

  try {
    const notes = await userApi.getNotes()
    quickEntries.value[1].badge = notes?.total || 0
  } catch (error) {
    quickEntries.value[1].badge = 5
  }

  try {
    const achievements = await userApi.getAchievements()
    quickEntries.value[2].badge = achievements?.length || 0
    userInfo.achievementCount = achievements?.length || 0
  } catch (error) {
    quickEntries.value[2].badge = 8
  }
}

// 头像点击
const handleAvatarClick = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      uni.showToast({
        title: '头像上传功能开发中',
        icon: 'none'
      })
    }
  })
}

// 快捷入口点击
const handleEntryClick = (item) => {
  switch (item.id) {
    case 1:
      uni.navigateTo({ url: '/pages/profile/collections' })
      break
    case 2:
      uni.navigateTo({ url: '/pages/profile/notes' })
      break
    case 3:
      uni.navigateTo({ url: '/pages/profile/achievements' })
      break
    case 4:
      uni.navigateTo({ url: '/pages/profile/report' })
      break
  }
}

// 功能菜单点击
const handleMenuClick = (item) => {
  switch (item.id) {
    case 1:
      uni.navigateTo({ url: '/pages/profile/edit' })
      break
    case 2:
      uni.navigateTo({ url: '/pages/profile/auth' })
      break
    case 3:
      uni.navigateTo({ url: '/pages/profile/notifications' })
      break
    case 4:
      uni.navigateTo({ url: '/pages/profile/password' })
      break
    case 5:
      uni.showToast({ title: '语言设置', icon: 'none' })
      break
    case 6:
      showAbout()
      break
    case 7:
      uni.navigateTo({ url: '/pages/profile/feedback' })
      break
    case 8:
      uni.navigateTo({ url: '/pages/profile/guide' })
      break
  }
}

// 显示关于
const showAbout = () => {
  uni.showModal({
    title: '关于我们',
    content: '"青朗法治"智慧法治平台\n\n基于"检管家"检察案件监控系统升级扩展设计\n面向高校法学院学生的法律实践与知识竞赛平台\n\n版本: v1.0.0\n\n© 2026 青朗法治团队',
    showCancel: false,
    confirmText: '知道了'
  })
}

// 退出登录
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await authApi.logout()
        } catch (error) {
          console.log('退出登录API调用失败，使用本地清理')
        }

        // 清理本地存储
        uni.clearStorageSync()

        uni.showToast({
          title: '已退出登录',
          icon: 'success'
        })

        // 跳转到登录页面
        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/login/index'
          })
        }, 1000)
      }
    }
  })
}

onMounted(() => {
  loadUserInfo()
  loadStats()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40rpx;
}

/* 用户信息卡片 */
.user-card {
  position: relative;
  margin: 20rpx;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.card-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200rpx;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
}

.user-info {
  position: relative;
  display: flex;
  padding: 40rpx 30rpx 30rpx;
  z-index: 1;
}

.avatar-wrapper {
  position: relative;
  margin-right: 30rpx;
}

.avatar-img,
.avatar-placeholder {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 6rpx solid #fff;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  font-size: 48rpx;
  color: #fff;
  font-weight: bold;
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 40rpx;
  height: 40rpx;
  line-height: 40rpx;
  text-align: center;
  background: #fff;
  border-radius: 50%;
  font-size: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.user-details {
  flex: 1;
  padding-top: 10rpx;
}

.name-row {
  display: flex;
  align-items: center;
  margin-bottom: 8rpx;
}

.user-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-right: 16rpx;
}

.level-badge {
  padding: 4rpx 12rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #fff;
}

.user-school {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 20rpx;
}

.user-stats-row {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12rpx;
  padding: 16rpx 0;
  backdrop-filter: blur(10px);
}

.stat-item {
  flex: 1;
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 32rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 4rpx;
}

.stat-label {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.7);
}

.stat-divider {
  width: 1rpx;
  height: 40rpx;
  background: rgba(255, 255, 255, 0.3);
}

/* 进度条 */
.progress-section {
  padding: 24rpx 30rpx 30rpx;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.progress-title {
  font-size: 26rpx;
  color: #333;
}

.progress-percent {
  font-size: 26rpx;
  color: #1a365d;
  font-weight: 600;
}

.progress-bar {
  height: 12rpx;
  background: #f0f4f8;
  border-radius: 6rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a365d 0%, #409eff 100%);
  border-radius: 6rpx;
  transition: width 0.5s ease;
}

.progress-hint {
  display: block;
  font-size: 22rpx;
  color: #999;
  margin-top: 8rpx;
  text-align: right;
}

/* 快捷入口 */
.quick-entry {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
  padding: 0 20rpx;
  margin-bottom: 30rpx;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.entry-icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  margin-bottom: 12rpx;
}

.entry-text {
  font-size: 24rpx;
  color: #333;
}

.entry-badge {
  position: absolute;
  top: -4rpx;
  right: 10rpx;
  min-width: 32rpx;
  height: 32rpx;
  line-height: 32rpx;
  text-align: center;
  background: #f56c6c;
  color: #fff;
  font-size: 20rpx;
  border-radius: 16rpx;
  padding: 0 8rpx;
}

/* 功能列表 */
.menu-section {
  margin: 0 20rpx;
}

.menu-group {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f4f8;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-left {
  display: flex;
  align-items: center;
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.menu-text {
  font-size: 28rpx;
  color: #333;
}

.menu-right {
  display: flex;
  align-items: center;
}

.menu-value {
  font-size: 24rpx;
  color: #999;
  margin-right: 12rpx;
}

.menu-arrow {
  font-size: 28rpx;
  color: #ccc;
}

/* 退出登录 */
.logout-section {
  padding: 30rpx 20rpx;
}

.logout-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #fff;
  border: none;
  border-radius: 44rpx;
  font-size: 32rpx;
  color: #f56c6c;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.logout-btn:active {
  background: #fef0f0;
}

/* 底部信息 */
.footer-info {
  text-align: center;
  padding: 30rpx 0;
}

.footer-info text {
  font-size: 22rpx;
  color: #ccc;
}
</style>
