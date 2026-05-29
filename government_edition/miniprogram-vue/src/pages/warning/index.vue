<template>
  <view class="page">
    <view class="level-filter">
      <view class="level-btn {{ currentLevel === 'all' ? 'active' : '' }}" bindtap="onLevel" data-level="all"><text>全部</text></view>
      <view class="level-btn high {{ currentLevel === 'high' ? 'active' : '' }}" bindtap="onLevel" data-level="high"><text>高风险</text></view>
      <view class="level-btn medium {{ currentLevel === 'medium' ? 'active' : '' }}" bindtap="onLevel" data-level="medium"><text>中风险</text></view>
      <view class="level-btn low {{ currentLevel === 'low' ? 'active' : '' }}" bindtap="onLevel" data-level="low"><text>低风险</text></view>
    </view>

    <view class="risk-overview">
      <view class="overview-card high"><text class="val">{{ stats.high }}</text><text class="lbl">高风险</text></view>
      <view class="overview-card medium"><text class="val">{{ stats.medium }}</text><text class="lbl">中风险</text></view>
      <view class="overview-card low"><text class="val">{{ stats.low }}</text><text class="lbl">低风险</text></view>
    </view>

    <scroll-view class="warning-list" scroll-y="true">
      <view class="warning-card level-{{ item.level }}" wx:for="{{ filteredWarnings }}" wx:key="id" bindtap="goToCase" data-id="{{ item.caseId }}">
        <view class="warning-indicator"></view>
        <view class="warning-body">
          <view class="case-info">
            <text class="case-no">{{ item.caseNo }}</text>
            <text class="case-name">{{ item.caseName }}</text>
          </view>
          <view class="warning-content">
            <view class="type"><text class="icon">{{ item.typeIcon }}</text><text>{{ item.type }}</text></view>
            <text class="desc">{{ item.desc }}</text>
          </view>
          <view class="confidence"><view class="bar"><view class="fill" style="width:{{ item.confidence }}%"></view></view><text>AI置信度：{{ item.confidence }}%</text></view>
          <view class="suggestion"><text class="label">建议：</text><text>{{ item.suggestion }}</text></view>
          <view class="warning-footer">
            <text class="time">{{ item.time }}</text>
            <text class="status {{ item.status }}">{{ item.statusText }}</text>
          </view>
        </view>
        <view class="actions" wx:if="{{ item.status === 'pending' }}">
          <view class="action-btn primary" catchtap="onHandle" data-id="{{ item.id }}"><text>处理</text></view>
          <view class="action-btn" catchtap="onDismiss" data-id="{{ item.id }}"><text>忽略</text></view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentLevel: 'all',
      stats: { high: 5, medium: 8, low: 12 },
      warnings: [
        { id: 1, caseId: 1, caseNo: '〔2026〕J15号', caseName: '张三盗窃案', type: '期限预警', typeIcon: '⏰', level: 'high', desc: '案件办理期限剩余2天，存在超期风险', confidence: 95, suggestion: '建议加快审查进度', time: '2026-04-14 10:30', status: 'pending', statusText: '待处理' },
        { id: 2, caseId: 2, caseNo: '〔2026〕J14号', caseName: '李四故意伤害案', type: '文书规范', typeIcon: '📄', level: 'medium', desc: '起诉书引用法条格式不规范', confidence: 88, suggestion: '建议对照模板修正', time: '2026-04-14 09:15', status: 'processing', statusText: '处理中' },
        { id: 3, caseId: 3, caseNo: '〔2026〕J13号', caseName: '王五诈骗案', type: '涉案财物', typeIcon: '💰', level: 'low', desc: '涉案物品标签信息不完整', confidence: 76, suggestion: '建议完善标签信息', time: '2026-04-13 16:20', status: 'completed', statusText: '已完成' },
        { id: 4, caseId: 4, caseNo: '〔2026〕J12号', caseName: '赵六污染环境案', type: '程序异常', typeIcon: '📋', level: 'high', desc: '讯问笔录缺少签名确认', confidence: 92, suggestion: '建议联系相关人员补签', time: '2026-04-12 14:00', status: 'pending', statusText: '待处理' }
      ]
    }
  },
  computed: {
    filteredWarnings() {
      if (this.currentLevel === 'all') return this.warnings
      return this.warnings.filter(w => w.level === this.currentLevel)
    }
  },
  methods: {
    onLevel(e) { this.currentLevel = e.currentTarget.dataset.level; this.$forceUpdate && this.$forceUpdate() },
    goToCase(e) { uni.navigateTo({ url: '/pages/case/detail/index?id=' + e.currentTarget.dataset.id }) },
    onHandle(e) {
      const item = this.warnings.find(w => w.id === e.currentTarget.dataset.id)
      if (item) { item.status = 'processing'; item.statusText = '处理中'; this.$forceUpdate && this.$forceUpdate() }
    },
    onDismiss(e) {
      const item = this.warnings.find(w => w.id === e.currentTarget.dataset.id)
      if (item) { item.status = 'completed'; item.statusText = '已完成'; this.$forceUpdate && this.$forceUpdate() }
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.level-filter { display: flex; gap: 16rpx; padding: 20rpx; background: #fff }
.level-btn { flex: 1; text-align: center; padding: 20rpx 0; border-radius: 12rpx; font-size: 28rpx; color: #666; background: #f5f7fa }
.level-btn.active { color: #fff; font-weight: 600 }
.level-btn.high.active { background: #f56c6c }
.level-btn.medium.active { background: #e6a23c }
.level-btn.low.active { background: #67c23a }
.risk-overview { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20rpx; padding: 20rpx }
.overview-card { background: #fff; border-radius: 16rpx; padding: 30rpx; text-align: center }
.overview-card .val { display: block; font-size: 40rpx; font-weight: bold; margin-bottom: 8rpx }
.overview-card.high .val { color: #f56c6c }
.overview-card.medium .val { color: #e6a23c }
.overview-card.low .val { color: #67c23a }
.overview-card .lbl { font-size: 26rpx; color: #909399 }
.warning-list { height: calc(100vh - 340rpx); padding: 0 20rpx }
.warning-card { position: relative; background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; overflow: hidden }
.warning-indicator { position: absolute; top: 30rpx; right: 30rpx; width: 12rpx; height: 80rpx; border-radius: 6rpx }
.level-high .warning-indicator { background: #f56c6c }
.level-medium .warning-indicator { background: #e6a23c }
.level-low .warning-indicator { background: #67c23a }
.warning-body { padding-right: 30rpx }
.case-info { margin-bottom: 20rpx }
.case-no { font-size: 26rpx; color: #666; margin-right: 16rpx }
.case-name { font-size: 30rpx; font-weight: 600; color: #333 }
.warning-content { background: #f9fafc; border-radius: 12rpx; padding: 20rpx; margin-bottom: 20rpx }
.type { display: flex; align-items: center; margin-bottom: 12rpx }
.type .icon { font-size: 28rpx; margin-right: 12rpx }
.type text { font-size: 28rpx; font-weight: 500; color: #1a365d }
.desc { font-size: 28rpx; color: #333 }
.confidence { margin-bottom: 20rpx }
.bar { height: 12rpx; background: #f0f0f0; border-radius: 6rpx; overflow: hidden; margin-bottom: 8rpx }
.fill { height: 100%; background: linear-gradient(90deg, #1a365d, #409eff); border-radius: 6rpx }
.confidence text { font-size: 24rpx; color: #666 }
.suggestion { background: #fffbf0; border-radius: 8rpx; padding: 16rpx; margin-bottom: 20rpx; border-left: 6rpx solid #e6a23c }
.suggestion text { font-size: 26rpx; color: #666 }
.suggestion .label { color: #e6a23c; font-weight: 500; margin-right: 8rpx }
.warning-footer { display: flex; justify-content: space-between; align-items: center }
.time { font-size: 24rpx; color: #909399 }
.status { padding: 8rpx 20rpx; border-radius: 8rpx; font-size: 24rpx }
.status.pending { background: #fef0f0; color: #f56c6c }
.status.processing { background: #fdf6ec; color: #e6a23c }
.status.completed { background: #f0f9ff; color: #67c23a }
.actions { display: flex; gap: 20rpx; margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #f0f0f0 }
.action-btn { flex: 1; padding: 20rpx; text-align: center; border-radius: 10rpx; font-size: 28rpx; background: #f5f7fa; color: #666 }
.action-btn.primary { background: linear-gradient(135deg, #1a365d, #2d5a87); color: #fff }
</style>
