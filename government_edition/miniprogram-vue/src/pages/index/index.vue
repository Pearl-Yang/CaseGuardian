<template>
  <view class="page">
    <!-- 顶部欢迎区 -->
    <view class="welcome-section">
      <view class="user-info">
        <view class="avatar"><text>{{ userInfo.name?.charAt(0) || '用' }}</text></view>
        <view class="user-text">
          <text class="greeting">{{ greeting }}</text>
          <text class="name">{{ userInfo.name || '用户' }}</text>
        </view>
      </view>
    </view>

    <!-- 快捷功能入口 -->
    <view class="quick-entry-section">
      <view class="section-title"><text>快捷功能</text></view>
      <view class="quick-entry-grid">
        <view class="entry-item" bindtap="goToPage" data-url="/pages/dashboard/index">
          <view class="entry-icon" style="background:#e8f5e9"><text>📊</text></view>
          <text class="entry-name">数据看板</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/case/index">
          <view class="entry-icon" style="background:#e3f2fd"><text>📁</text></view>
          <text class="entry-name">案件管理</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/warning/index">
          <view class="entry-icon" style="background:#fff3e0"><text>⚠️</text></view>
          <text class="entry-name">风险预警</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/rule/index">
          <view class="entry-icon" style="background:#f3e5f5"><text>⚙️</text></view>
          <text class="entry-name">规则配置</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/assessment/index">
          <view class="entry-icon" style="background:#e8f0fe"><text>📋</text></view>
          <text class="entry-name">质量评查</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/document/index">
          <view class="entry-icon" style="background:#fff8e1"><text>📄</text></view>
          <text class="entry-name">文书管理</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/asset/index">
          <view class="entry-icon" style="background:#e0f7fa"><text>💰</text></view>
          <text class="entry-name">财物管理</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/supervision/index">
          <view class="entry-icon" style="background:#fce4ec"><text>🔍</text></view>
          <text class="entry-name">协同监督</text>
        </view>
      </view>
    </view>

    <!-- 今日概览 -->
    <view class="stats-overview">
      <view class="section-title"><text>今日概览</text></view>
      <view class="stats-grid">
        <view class="stat-card">
          <view class="stat-icon" style="background:#e8f5e9"><text>📁</text></view>
          <view class="stat-info">
            <text class="stat-value">{{ stats.totalCases }}</text>
            <text class="stat-label">总案件数</text>
          </view>
        </view>
        <view class="stat-card">
          <view class="stat-icon warning"><text>⚠️</text></view>
          <view class="stat-info">
            <text class="stat-value warning">{{ stats.warnings }}</text>
            <text class="stat-label">预警数</text>
          </view>
        </view>
        <view class="stat-card">
          <view class="stat-icon danger"><text>⏰</text></view>
          <view class="stat-info">
            <text class="stat-value danger">{{ stats.overdue }}</text>
            <text class="stat-label">已超期</text>
          </view>
        </view>
        <view class="stat-card">
          <view class="stat-icon success"><text>✓</text></view>
          <view class="stat-info">
            <text class="stat-value success">{{ stats.completed }}</text>
            <text class="stat-label">今日办结</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 待办任务 -->
    <view class="todo-section">
      <view class="section-header">
        <text class="section-title">待办任务</text>
        <text class="more-btn">查看全部 ›</text>
      </view>
      <view class="todo-list">
        <view class="todo-item" wx:for="{{ todos }}" wx:key="id">
          <view class="todo-icon {{ item.type }}">
            <text>{{ item.typeIcon }}</text>
          </view>
          <view class="todo-content">
            <text class="todo-title">{{ item.title }}</text>
            <text class="todo-time">{{ item.time }}</text>
          </view>
          <view class="todo-action">
            <text>处理</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 最新预警 -->
    <view class="warning-section">
      <view class="section-header">
        <text class="section-title">风险预警</text>
        <text class="more-btn" bindtap="goToPage" data-url="/pages/warning/index">查看全部 ›</text>
      </view>
      <view class="warning-list">
        <view class="warning-item level-{{ item.level }}" wx:for="{{ recentWarnings }}" wx:key="id">
          <view class="warning-indicator"></view>
          <view class="warning-content">
            <text class="warning-title">{{ item.title }}</text>
            <text class="warning-desc">{{ item.desc }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: { name: '李检察官' },
      greeting: '上午好',
      stats: { totalCases: 45, warnings: 8, overdue: 3, completed: 5 },
      todos: [
        { id: 1, title: '张三盗窃案 - 补充证据材料', time: '今天 14:00', type: 'case', typeIcon: '📁' },
        { id: 2, title: '李四案 - 文书审批', time: '今天 16:00', type: 'document', typeIcon: '📄' },
        { id: 3, title: '王五案 - 超期预警处理', time: '紧急', type: 'warning', typeIcon: '⚠️' }
      ],
      recentWarnings: [
        { id: 1, title: '案件即将超期', desc: '张三盗窃案剩余2天', level: 'high' },
        { id: 2, title: '文书格式不规范', desc: '起诉书引用法条错误', level: 'medium' },
        { id: 3, title: '涉案财物异常', desc: '物品标签信息不完整', level: 'low' }
      ]
    }
  },
  onLoad() {
    const h = new Date().getHours()
    if (h < 6) this.greeting = '凌晨好'
    else if (h < 9) this.greeting = '早上好'
    else if (h < 12) this.greeting = '上午好'
    else if (h < 14) this.greeting = '中午好'
    else if (h < 18) this.greeting = '下午好'
    else this.greeting = '晚上好'
  },
  methods: {
    goToPage(e) {
      uni.switchTab({ url: e.currentTarget.dataset.url })
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.welcome-section { background: linear-gradient(135deg, #1a365d, #2d5a87); padding: 40rpx 30rpx 80rpx }
.user-info { display: flex; align-items: center }
.avatar { width: 100rpx; height: 100rpx; background: rgba(255,255,255,0.2); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-right: 20rpx }
.avatar text { font-size: 40rpx; color: #fff; font-weight: bold }
.user-text { display: flex; flex-direction: column }
.greeting { font-size: 28rpx; color: rgba(255,255,255,0.8); margin-bottom: 8rpx }
.name { font-size: 36rpx; color: #fff; font-weight: bold }
.quick-entry-section { padding: 30rpx; margin-top: -50rpx }
.section-title { font-size: 32rpx; font-weight: 600; color: #303133; margin-bottom: 24rpx }
.quick-entry-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20rpx; background: #fff; border-radius: 16rpx; padding: 30rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.05) }
.entry-item { display: flex; flex-direction: column; align-items: center }
.entry-icon { width: 96rpx; height: 96rpx; border-radius: 24rpx; display: flex; align-items: center; justify-content: center; margin-bottom: 12rpx }
.entry-icon text { font-size: 48rpx }
.entry-name { font-size: 24rpx; color: #606266 }
.stats-overview { padding: 0 30rpx 30rpx }
.stats-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20rpx }
.stat-card { background: #fff; border-radius: 16rpx; padding: 24rpx; display: flex; align-items: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.stat-icon { width: 80rpx; height: 80rpx; border-radius: 20rpx; display: flex; align-items: center; justify-content: center; margin-right: 20rpx }
.stat-icon text { font-size: 36rpx }
.stat-icon.warning { background: #fff3e0 }
.stat-icon.danger { background: #fff1f0 }
.stat-icon.success { background: #f6ffed }
.stat-info { display: flex; flex-direction: column }
.stat-value { font-size: 40rpx; font-weight: bold; color: #1a365d }
.stat-value.warning { color: #e6a23c }
.stat-value.danger { color: #f56c6c }
.stat-value.success { color: #67c23a }
.stat-label { font-size: 24rpx; color: #909399 }
.todo-section, .warning-section { padding: 0 30rpx 30rpx }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx }
.more-btn { font-size: 26rpx; color: #409eff }
.todo-list { background: #fff; border-radius: 16rpx; padding: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.todo-item { display: flex; align-items: center; padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5 }
.todo-item:last-child { border-bottom: none }
.todo-icon { width: 64rpx; height: 64rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; margin-right: 20rpx }
.todo-icon text { font-size: 32rpx }
.todo-icon.case { background: #e3f2fd }
.todo-icon.document { background: #fff3e0 }
.todo-icon.warning { background: #fff1f0 }
.todo-content { flex: 1 }
.todo-title { display: block; font-size: 28rpx; color: #303133; margin-bottom: 8rpx }
.todo-time { font-size: 24rpx; color: #909399 }
.todo-action { padding: 12rpx 24rpx; background: linear-gradient(135deg, #1a365d, #2d5a87); border-radius: 8rpx }
.todo-action text { font-size: 24rpx; color: #fff }
.warning-list { background: #fff; border-radius: 16rpx; padding: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.warning-item { display: flex; align-items: center; padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5 }
.warning-item:last-child { border-bottom: none }
.warning-indicator { width: 8rpx; height: 60rpx; border-radius: 4rpx; margin-right: 20rpx }
.level-high .warning-indicator { background: #f56c6c }
.level-medium .warning-indicator { background: #e6a23c }
.level-low .warning-indicator { background: #67c23a }
.warning-content { flex: 1 }
.warning-title { display: block; font-size: 28rpx; font-weight: 600; color: #303133; margin-bottom: 8rpx }
.warning-desc { font-size: 24rpx; color: #909399 }
</style>
