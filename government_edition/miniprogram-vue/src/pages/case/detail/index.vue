<template>
  <view class="page">
    <!-- 案件基本信息 -->
    <view class="case-header-card">
      <view class="case-info">
        <view class="case-type {{ caseInfo.caseType }}"><text>{{ caseInfo.typeName }}</text></view>
        <text class="case-no">{{ caseInfo.caseNo }}</text>
      </view>
      <text class="case-name">{{ caseInfo.caseName }}</text>
      <view class="case-meta">
        <text>办案人：{{ caseInfo.handler }}</text>
        <text>部门：{{ caseInfo.dept }}</text>
      </view>
    </view>

    <!-- 阶段流程 -->
    <view class="stage-section">
      <view class="section-title"><text>案件流程</text></view>
      <view class="stage-timeline">
        <view class="timeline-item {{ item.status }}" wx:for="{{ stages }}" wx:key="index">
          <view class="timeline-marker">
            <view class="marker-dot" wx:if="{{ item.status === 'completed' }}"><text>✓</text></view>
            <view class="marker-dot current" wx:elif="{{ item.status === 'current' }}"><text>{{ index + 1 }}</text></view>
            <view class="marker-dot pending" wx:else></view>
            <view class="timeline-line" wx:if="{{ index < stages.length - 1 }}"></view>
          </view>
          <view class="timeline-content">
            <text class="timeline-title">{{ item.name }}</text>
            <text class="timeline-time" wx:if="{{ item.time }}">{{ item.time }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 案件进度 -->
    <view class="progress-section">
      <view class="section-title"><text>案件进度</text></view>
      <view class="progress-info">
        <view class="progress-bar-large"><view class="progress-fill" style="width:{{ caseInfo.progress }}%"></view></view>
        <text class="progress-text">{{ caseInfo.progress }}%</text>
      </view>
      <view class="deadline-info">
        <text class="deadline-label">剩余期限：</text>
        <text class="deadline-value {{ caseInfo.daysLeft < 0 ? 'danger' : (caseInfo.daysLeft <= 3 ? 'warning' : '') }}">{{ caseInfo.daysLeft >= 0 ? caseInfo.daysLeft + '天' : '已超期' + (-caseInfo.daysLeft) + '天' }}</text>
      </view>
    </view>

    <!-- 涉案财物 -->
    <view class="asset-section">
      <view class="section-header">
        <text class="section-title">涉案财物</text>
        <text class="more-btn">查看全部 ›</text>
      </view>
      <view class="asset-list">
        <view class="asset-item" wx:for="{{ assets }}" wx:key="id">
          <view class="asset-icon"><text>💰</text></view>
          <view class="asset-info">
            <text class="asset-name">{{ item.name }}</text>
            <text class="asset-meta">{{ item.count }}件 · {{ item.status }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 风险预警 -->
    <view class="warning-section">
      <view class="section-header">
        <text class="section-title">风险预警</text>
        <text class="more-btn">查看全部 ›</text>
      </view>
      <view class="warning-list">
        <view class="warning-item level-{{ item.level }}" wx:for="{{ warnings }}" wx:key="id">
          <view class="warning-indicator"></view>
          <view class="warning-content">
            <text class="warning-title">{{ item.title }}</text>
            <text class="warning-desc">{{ item.desc }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 操作按钮 -->
    <view class="action-bar">
      <view class="action-btn secondary"><text>案件全景</text></view>
      <view class="action-btn primary"><text>办理</text></view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      caseInfo: { id: 1, caseNo: '〔2026〕J15号', caseName: '张三盗窃案', caseType: 'criminal', typeName: '刑事', handler: '李检察官', dept: '第一检察部', progress: 65, daysLeft: 5 },
      stages: [
        { name: '立案', time: '2026-04-01', status: 'completed' },
        { name: '审查起诉', time: '2026-04-10', status: 'completed' },
        { name: '提起公诉', time: '', status: 'current' },
        { name: '开庭审理', time: '', status: 'pending' },
        { name: '判决', time: '', status: 'pending' },
        { name: '结案', time: '', status: 'pending' }
      ],
      assets: [
        { id: 1, name: '涉案现金', count: 5000, status: '已入库' },
        { id: 2, name: '手机2部', count: 2, status: '已入库' },
        { id: 3, name: '银行卡', count: 1, status: '待处理' }
      ],
      warnings: [
        { id: 1, title: '证据链不完整', desc: '缺少关键证人证言', level: 'high' },
        { id: 2, title: '文书格式不规范', desc: '起诉书引用法条错误', level: 'medium' }
      ]
    }
  },
  onLoad(e) {
    if (e.id) this.caseInfo.id = e.id
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 140rpx }
.case-header-card { background: linear-gradient(135deg, #1a365d, #2d5a87); padding: 30rpx; margin: 20rpx; border-radius: 16rpx }
.case-info { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.case-type { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 22rpx; color: #fff }
.case-type.criminal { background: rgba(245,108,108,0.3) }
.case-no { font-size: 26rpx; color: rgba(255,255,255,0.8) }
.case-name { display: block; font-size: 36rpx; font-weight: bold; color: #fff; margin-bottom: 16rpx }
.case-meta { display: flex; gap: 30rpx }
.case-meta text { font-size: 24rpx; color: rgba(255,255,255,0.8) }
.stage-section, .progress-section, .asset-section, .warning-section { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 30rpx }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx }
.section-title { font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 20rpx }
.more-btn { font-size: 26rpx; color: #409eff }
.stage-timeline { display: flex; justify-content: space-between }
.timeline-item { display: flex; flex-direction: column; align-items: center; flex: 1 }
.timeline-marker { display: flex; align-items: center }
.marker-dot { width: 48rpx; height: 48rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 22rpx; color: #fff; font-weight: bold }
.marker-dot.current { background: #1a365d }
.marker-dot.completed { background: #67c23a }
.marker-dot.pending { background: #e4e7ed }
.timeline-line { width: 100%; height: 4rpx; background: #e4e7ed; margin: 0 -20rpx }
.timeline-item.completed .timeline-line, .timeline-item.current .timeline-line { background: #67c23a }
.timeline-title { display: block; font-size: 24rpx; color: #666; margin-top: 12rpx; text-align: center }
.timeline-time { display: block; font-size: 20rpx; color: #999; margin-top: 4rpx }
.progress-info { display: flex; align-items: center; gap: 20rpx; margin-bottom: 20rpx }
.progress-bar-large { flex: 1; height: 16rpx; background: #f0f0f0; border-radius: 8rpx; overflow: hidden }
.progress-fill { height: 100%; background: linear-gradient(90deg, #1a365d, #409eff); border-radius: 8rpx }
.progress-text { font-size: 32rpx; font-weight: bold; color: #1a365d }
.deadline-info { display: flex; align-items: center }
.deadline-label { font-size: 26rpx; color: #666 }
.deadline-value { font-size: 26rpx; font-weight: 600; color: #67c23a }
.deadline-value.warning { color: #e6a23c }
.deadline-value.danger { color: #f56c6c }
.asset-list { display: flex; flex-direction: column; gap: 16rpx }
.asset-item { display: flex; align-items: center; padding: 20rpx; background: #f9fafc; border-radius: 12rpx }
.asset-icon { width: 80rpx; height: 80rpx; background: #e8f5e9; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; margin-right: 20rpx }
.asset-icon text { font-size: 40rpx }
.asset-info { display: flex; flex-direction: column }
.asset-name { font-size: 28rpx; font-weight: 500; color: #333; margin-bottom: 8rpx }
.asset-meta { font-size: 24rpx; color: #999 }
.warning-list { display: flex; flex-direction: column; gap: 16rpx }
.warning-item { display: flex; align-items: center; padding: 20rpx; background: #f9fafc; border-radius: 12rpx }
.warning-indicator { width: 8rpx; height: 60rpx; border-radius: 4rpx; margin-right: 20rpx }
.level-high .warning-indicator { background: #f56c6c }
.level-medium .warning-indicator { background: #e6a23c }
.level-low .warning-indicator { background: #67c23a }
.warning-title { display: block; font-size: 28rpx; font-weight: 500; color: #333; margin-bottom: 8rpx }
.warning-desc { font-size: 24rpx; color: #999 }
.action-bar { position: fixed; bottom: 0; left: 0; right: 0; display: flex; padding: 20rpx 30rpx; background: #fff; border-top: 1rpx solid #eee; gap: 20rpx }
.action-btn { flex: 1; height: 88rpx; display: flex; align-items: center; justify-content: center; border-radius: 16rpx; font-size: 30rpx }
.action-btn.secondary { background: #f5f7fa; color: #666 }
.action-btn.primary { background: linear-gradient(135deg, #1a365d, #2d5a87); color: #fff }
</style>
