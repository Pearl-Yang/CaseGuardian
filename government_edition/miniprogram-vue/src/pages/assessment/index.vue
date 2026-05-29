<template>
  <view class="page">
    <!-- 功能入口 -->
    <view class="quick-entry">
      <view class="entry-card" bindtap="goTo" data-url="/pages/assessment/self/index">
        <view class="entry-icon self"><text>📝</text></view>
        <view class="entry-info">
          <text class="entry-title">案件自查</text>
          <text class="entry-desc">承办人自主开展案件质量自查</text>
        </view>
        <text class="entry-arrow">›</text>
      </view>
      <view class="entry-card" bindtap="goTo" data-url="/pages/assessment/intelligent/index">
        <view class="entry-icon intelligent"><text>🤖</text></view>
        <view class="entry-info">
          <text class="entry-title">智能评查</text>
          <text class="entry-desc">AI驱动的多维度案件评查</text>
        </view>
        <text class="entry-arrow">›</text>
      </view>
      <view class="entry-card" bindtap="goTo" data-url="/pages/assessment/statistics/index">
        <view class="entry-icon statistics"><text>📊</text></view>
        <view class="entry-info">
          <text class="entry-title">评查统计</text>
          <text class="entry-desc">查看评查结果统计与分析</text>
        </view>
        <text class="entry-arrow">›</text>
      </view>
    </view>

    <!-- 统计概览 -->
    <view class="stats-section">
      <view class="section-title"><text>评查概览</text></view>
      <view class="stats-grid">
        <view class="stat-card">
          <text class="stat-val">{{ stats.total }}</text>
          <text class="stat-lbl">评查总数</text>
        </view>
        <view class="stat-card">
          <text class="stat-val success">{{ stats.excellent }}</text>
          <text class="stat-lbl">优秀</text>
        </view>
        <view class="stat-card">
          <text class="stat-val warning">{{ stats.good }}</text>
          <text class="stat-lbl">良好</text>
        </view>
        <view class="stat-card">
          <text class="stat-val danger">{{ stats.pass }}</text>
          <text class="stat-lbl">合格</text>
        </view>
      </view>
    </view>

    <!-- 筛选 -->
    <view class="filter-section">
      <picker range="{{ years }}" bindchange="onYearChange">
        <view class="filter-item"><text>{{ currentYear }}年 ▼</text></view>
      </picker>
      <picker range="{{ types }}" bindchange="onTypeChange">
        <view class="filter-item"><text>{{ currentType || '考核类型' }} ▼</text></view>
      </picker>
      <picker range="{{ statuses }}" bindchange="onStatusChange">
        <view class="filter-item"><text>{{ currentStatus || '状态' }} ▼</text></view>
      </picker>
    </view>

    <!-- 评查列表 -->
    <scroll-view class="assessment-list" scroll-y="true">
      <view class="assessment-card" wx:for="{{ assessments }}" wx:key="id" bindtap="goToDetail" data-id="{{ item.id }}">
        <view class="card-header">
          <text class="card-title">{{ item.title }}</text>
          <view class="card-result {{ item.resultLevel }}">
            <text>{{ item.resultText }}</text>
          </view>
        </view>
        <view class="card-info">
          <text>评查周期：{{ item.period }}</text>
          <text>承办人：{{ item.handler }}</text>
        </view>
        <view class="card-score">
          <text class="score-label">评查得分</text>
          <text class="score-value {{ item.resultLevel }}">{{ item.score }}分</text>
        </view>
        <view class="card-footer">
          <text class="card-time">{{ item.time }}</text>
          <text class="card-status {{ item.status }}">{{ item.statusText }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentYear: '2026',
      currentType: '',
      currentStatus: '',
      years: ['2026', '2025', '2024', '2023'],
      types: ['全部', '年度考核', '季度考核', '月度考核'],
      statuses: ['全部', '草稿', '已提交', '已确认', '已归档'],
      stats: { total: 128, excellent: 45, good: 62, pass: 21 },
      assessments: [
        { id: 1, title: '2026年第一季度考核', period: '2026 Q1', handler: '李检察官', score: 92, resultLevel: 'excellent', resultText: '优秀', time: '2026-04-15', status: 'completed', statusText: '已完成' },
        { id: 2, title: '2026年第一季度考核', period: '2026 Q1', handler: '王检察官', score: 85, resultLevel: 'good', resultText: '良好', time: '2026-04-14', status: 'completed', statusText: '已完成' },
        { id: 3, title: '2026年第一季度考核', period: '2026 Q1', handler: '赵检察官', score: 78, resultLevel: 'pass', resultText: '合格', time: '2026-04-13', status: 'processing', statusText: '处理中' },
        { id: 4, title: '2025年第四季度考核', period: '2025 Q4', handler: '李检察官', score: 95, resultLevel: 'excellent', resultText: '优秀', time: '2026-01-10', status: 'archived', statusText: '已归档' }
      ]
    }
  },
  methods: {
    onYearChange(e) { this.currentYear = this.years[e.detail.value] },
    onTypeChange(e) { this.currentType = this.types[e.detail.value] === '全部' ? '' : this.types[e.detail.value] },
    onStatusChange(e) { this.currentStatus = this.statuses[e.detail.value] === '全部' ? '' : this.statuses[e.detail.value] },
    goTo(e) { uni.navigateTo({ url: e.currentTarget.dataset.url }) },
    goToDetail(e) { uni.navigateTo({ url: '/pages/assessment/detail/index?id=' + e.currentTarget.dataset.id }) }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.quick-entry { padding: 20rpx }
.entry-card { display: flex; align-items: center; background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.entry-icon { width: 96rpx; height: 96rpx; border-radius: 24rpx; display: flex; align-items: center; justify-content: center; margin-right: 24rpx }
.entry-icon text { font-size: 48rpx }
.entry-icon.self { background: #e8f5e9 }
.entry-icon.intelligent { background: #e3f2fd }
.entry-icon.statistics { background: #fff3e0 }
.entry-info { flex: 1 }
.entry-title { display: block; font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 8rpx }
.entry-desc { display: block; font-size: 24rpx; color: #909399 }
.entry-arrow { font-size: 40rpx; color: #c0c4cc }
.stats-section { padding: 0 20rpx 20rpx }
.section-title { font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 16rpx }
.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16rpx }
.stat-card { background: #fff; border-radius: 16rpx; padding: 24rpx; text-align: center }
.stat-val { display: block; font-size: 40rpx; font-weight: bold; color: #1a365d; margin-bottom: 8rpx }
.stat-val.success { color: #67c23a }
.stat-val.warning { color: #e6a23c }
.stat-val.danger { color: #f56c6c }
.stat-lbl { font-size: 22rpx; color: #909399 }
.filter-section { display: flex; padding: 20rpx; background: #fff; gap: 16rpx }
.filter-item { padding: 16rpx 24rpx; background: #f5f7fa; border-radius: 8rpx }
.filter-item text { font-size: 26rpx; color: #666 }
.assessment-list { height: calc(100vh - 680rpx); padding: 0 20rpx }
.assessment-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.card-title { font-size: 30rpx; font-weight: 600; color: #303133 }
.card-result { padding: 8rpx 20rpx; border-radius: 8rpx; font-size: 24rpx }
.card-result.excellent { background: #f6ffed; color: #67c23a }
.card-result.good { background: #fffbe6; color: #e6a23c }
.card-result.pass { background: #fdf6ec; color: #f56c6c }
.card-info { display: flex; gap: 30rpx; margin-bottom: 16rpx }
.card-info text { font-size: 26rpx; color: #666 }
.card-score { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-top: 1rpx solid #f5f5f5; border-bottom: 1rpx solid #f5f5f5 }
.score-label { font-size: 26rpx; color: #666 }
.score-value { font-size: 36rpx; font-weight: bold }
.score-value.excellent { color: #67c23a }
.score-value.good { color: #e6a23c }
.score-value.pass { color: #f56c6c }
.card-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 16rpx }
.card-time { font-size: 24rpx; color: #909399 }
.card-status { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 22rpx }
.card-status.completed { background: #f6ffed; color: #67c23a }
.card-status.processing { background: #fffbe6; color: #e6a23c }
.card-status.archived { background: #f5f7fa; color: #909399 }
</style>
