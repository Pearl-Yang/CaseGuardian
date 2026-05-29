<template>
  <view class="page">
    <view class="intro-section">
      <text class="intro-icon">🔍</text>
      <view class="intro-text">
        <text class="title">协同监督</text>
        <text class="desc">跨部门协作监督与数据共享</text>
      </view>
    </view>

    <view class="stats-section">
      <view class="stat-card"><text class="val">{{ stats.total }}</text><text class="lbl">监督案件</text></view>
      <view class="stat-card"><text class="val">{{ stats.pending }}</text><text class="lbl">待处理</text></view>
      <view class="stat-card"><text class="val success">{{ stats.completed }}</text><text class="lbl">已完成</text></view>
    </view>

    <view class="tabs">
      <view class="tab {{ currentTab === 'list' ? 'active' : '' }}" bindtap="switchTab" data-tab="list"><text>监督列表</text></view>
      <view class="tab {{ currentTab === 'history' ? 'active' : '' }}" bindtap="switchTab" data-tab="history"><text>历史记录</text></view>
    </view>

    <scroll-view class="content-list" scroll-y="true">
      <view class="case-card" wx:for="{{ cases }}" wx:key="id">
        <view class="case-header">
          <text class="case-no">{{ item.caseNo }}</text>
          <view class="case-status {{ item.statusKey }}"><text>{{ item.status }}</text></view>
        </view>
        <text class="case-name">{{ item.caseName }}</text>
        <view class="case-depts">
          <text>主办：{{ item.mainDept }}</text>
          <text>协办：{{ item.supportDepts }}</text>
        </view>
        <view class="case-footer">
          <text class="case-time">{{ item.time }}</text>
          <text class="case-action">查看详情 ›</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentTab: 'list',
      stats: { total: 28, pending: 8, completed: 20 },
      cases: [
        { id: 1, caseNo: '〔2026〕J15号', caseName: '张三盗窃案', mainDept: '第一检察部', supportDepts: '公安局', status: '处理中', statusKey: 'processing', time: '2026-04-15' },
        { id: 2, caseNo: '〔2026〕J14号', caseName: '李四故意伤害案', mainDept: '第二检察部', supportDepts: '法院、司法局', status: '已完成', statusKey: 'completed', time: '2026-04-10' },
        { id: 3, caseNo: '〔2026〕J13号', caseName: '王五诈骗案', mainDept: '第三检察部', supportDepts: '公安局', status: '待分配', statusKey: 'pending', time: '2026-04-08' }
      ]
    }
  },
  methods: {
    switchTab(e) { this.currentTab = e.currentTarget.dataset.tab }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.intro-section { background: linear-gradient(135deg, #1a365d, #2d5a87); padding: 30rpx; display: flex; align-items: center; gap: 24rpx }
.intro-icon { font-size: 60rpx }
.intro-text .title { display: block; font-size: 32rpx; font-weight: 600; color: #fff; margin-bottom: 8rpx }
.intro-text .desc { display: block; font-size: 24rpx; color: rgba(255,255,255,0.85) }
.stats-section { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16rpx; padding: 20rpx }
.stat-card { background: #fff; border-radius: 16rpx; padding: 24rpx; text-align: center }
.stat-card .val { display: block; font-size: 40rpx; font-weight: bold; color: #1a365d; margin-bottom: 8rpx }
.stat-card .val.success { color: #67c23a }
.stat-card .lbl { font-size: 24rpx; color: #909399 }
.tabs { display: flex; padding: 0 20rpx; background: #fff }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; border-bottom: 4rpx solid transparent }
.tab.active { color: #1a365d; font-weight: 600; border-bottom-color: #1a365d }
.content-list { height: calc(100vh - 480rpx); padding: 20rpx }
.case-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.case-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.case-no { font-size: 26rpx; color: #666 }
.case-status { padding: 6rpx 16rpx; border-radius: 6rpx }
.case-status.processing { background: #fffbe6; color: #e6a23c }
.case-status.completed { background: #f6ffed; color: #67c23a }
.case-status.pending { background: #f5f7fa; color: #909399 }
.case-status text { font-size: 22rpx }
.case-name { display: block; font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 16rpx }
.case-depts { display: flex; flex-direction: column; gap: 8rpx; margin-bottom: 16rpx }
.case-depts text { font-size: 24rpx; color: #909399 }
.case-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 16rpx; border-top: 1rpx solid #f5f5f5 }
.case-time { font-size: 24rpx; color: #909399 }
.case-action { font-size: 26rpx; color: #409eff }
</style>
