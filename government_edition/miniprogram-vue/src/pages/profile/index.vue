<template>
  <view class="page">
    <view class="user-card">
      <view class="user-bg"></view>
      <view class="user-info">
        <view class="avatar"><text>{{ userInfo.name?.charAt(0) || '用' }}</text></view>
        <view class="user-details">
          <view class="name-row">
            <text class="name">{{ userInfo.name || '用户' }}</text>
            <view class="level"><text>Lv.{{ userInfo.level || 1 }}</text></view>
          </view>
          <text class="dept">{{ userInfo.dept || '未设置部门' }}</text>
          <text class="role">{{ userInfo.roleName || '普通用户' }}</text>
        </view>
      </view>
    </view>

    <view class="quick-entry">
      <view class="entry-item" wx:for="{{ entries }}" wx:key="id" bindtap="onEntry" data-id="{{ item.id }}">
        <view class="entry-icon" style="background:{{ item.color }}"><text>{{ item.icon }}</text></view>
        <text class="entry-text">{{ item.label }}</text>
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item" wx:for="{{ menuList }}" wx:key="id" bindtap="onMenu" data-id="{{ item.id }}">
        <view class="menu-left">
          <text class="menu-icon">{{ item.icon }}</text>
          <text class="menu-text">{{ item.label }}</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <view class="logout-section">
      <button class="logout-btn" bindtap="onLogout">退出登录</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: { name: '李检察官', dept: '第一检察部', role: 'CASE_HANDLER', roleName: '承办人', level: 5 },
      entries: [
        { id: 1, icon: '📊', label: '我的数据', color: '#e3f2fd' },
        { id: 2, icon: '📚', label: '我的收藏', color: '#e8f5e9' },
        { id: 3, icon: '📝', label: '我的笔记', color: '#fff3e0' },
        { id: 4, icon: '🏆', label: '我的成就', color: '#f3e5f5' }
      ],
      menuList: [
        { id: 1, icon: '👤', label: '个人资料' },
        { id: 2, icon: '🔔', label: '消息通知', badge: '3' },
        { id: 3, icon: '🔐', label: '修改密码' },
        { id: 4, icon: '🌐', label: '界面设置' },
        { id: 5, icon: '📱', label: '关于我们' },
        { id: 6, icon: '💡', label: '意见反馈' }
      ]
    }
  },
  methods: {
    onEntry(e) { uni.showToast({ title: '功能开发中', icon: 'none' }) },
    onMenu(e) {
      const id = e.currentTarget.dataset.id
      if (id === 5) {
        uni.showModal({ title: '关于我们', content: '检管家智慧法治平台 v1.0.0\n\n面向政法单位的智能法律服务平台', showCancel: false })
      } else {
        uni.showToast({ title: '功能开发中', icon: 'none' })
      }
    },
    onLogout() {
      uni.showModal({ title: '提示', content: '确定要退出登录吗？', success: (res) => {
        if (res.confirm) uni.reLaunch({ url: '/pages/index/index' })
      }})
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.user-card { position: relative; background: linear-gradient(135deg, #1a365d, #2d5a87); padding: 40rpx 30rpx 80rpx }
.user-bg { position: absolute; top: 0; left: 0; right: 0; height: 200rpx; background: linear-gradient(135deg, #667eea, #764ba2); opacity: 0.3 }
.user-info { position: relative; z-index: 1; display: flex; align-items: center }
.avatar { width: 140rpx; height: 140rpx; background: rgba(255,255,255,0.2); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-right: 30rpx; border: 4rpx solid rgba(255,255,255,0.3) }
.avatar text { font-size: 56rpx; color: #fff; font-weight: bold }
.user-details { flex: 1 }
.name-row { display: flex; align-items: center; margin-bottom: 12rpx }
.name { font-size: 40rpx; font-weight: bold; color: #fff; margin-right: 16rpx }
.level { background: rgba(255,255,255,0.2); padding: 6rpx 16rpx; border-radius: 20rpx }
.level text { font-size: 22rpx; color: #fff }
.dept, .role { display: block; font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx }
.quick-entry { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20rpx; padding: 30rpx; margin-top: -50rpx }
.entry-item { display: flex; flex-direction: column; align-items: center; background: #fff; border-radius: 16rpx; padding: 30rpx 20rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.05) }
.entry-icon { width: 80rpx; height: 80rpx; border-radius: 20rpx; display: flex; align-items: center; justify-content: center; margin-bottom: 16rpx }
.entry-icon text { font-size: 40rpx }
.entry-text { font-size: 24rpx; color: #606266 }
.menu-section { margin: 0 30rpx 30rpx; background: #fff; border-radius: 16rpx; overflow: hidden }
.menu-item { display: flex; justify-content: space-between; align-items: center; padding: 32rpx 30rpx; border-bottom: 1rpx solid #f5f5f5 }
.menu-item:last-child { border-bottom: none }
.menu-left { display: flex; align-items: center }
.menu-icon { font-size: 36rpx; margin-right: 20rpx }
.menu-text { font-size: 30rpx; color: #303133 }
.menu-arrow { font-size: 32rpx; color: #c0c4cc }
.logout-section { padding: 0 30rpx }
.logout-btn { width: 100%; height: 88rpx; background: #fff; border-radius: 16rpx; font-size: 32rpx; color: #f56c6c; display: flex; align-items: center; justify-content: center; border: none }
.logout-btn::after { border: none }
</style>
