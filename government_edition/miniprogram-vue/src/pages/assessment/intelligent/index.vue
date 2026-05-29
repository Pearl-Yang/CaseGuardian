<template>
  <view class="page">
    <view class="notice-section">
      <text class="notice-icon">🤖</text>
      <text class="notice-text">AI智能评查系统将自动分析案件文书、程序合规性等维度</text>
    </view>

    <view class="filter-section">
      <input class="search-input" placeholder="搜索案件..." bindinput="onSearch" />
    </view>

    <scroll-view class="case-list" scroll-y="true">
      <view class="case-card" wx:for="{{ cases }}" wx:key="id" bindtap="selectCase" data-id="{{ item.id }}">
        <view class="case-header">
          <view class="case-type {{ item.caseType }}"><text>{{ item.typeName }}</text></view>
          <text class="case-no">{{ item.caseNo }}</text>
        </view>
        <text class="case-name">{{ item.caseName }}</text>
        <view class="case-footer">
          <text class="case-handler">承办人：{{ item.handler }}</text>
          <view class="ai-badge"><text>AI</text></view>
        </view>
      </view>
    </scroll-view>

    <view class="action-bar" wx:if="{{ selectedCase }}">
      <view class="action-btn primary" bindtap="startAssessment"><text>开始智能评查</text></view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      selectedCase: null,
      cases: [
        { id: 1, caseNo: '〔2026〕J15号', caseName: '张三盗窃案', caseType: 'criminal', typeName: '刑事', handler: '李检察官' },
        { id: 2, caseNo: '〔2026〕J14号', caseName: '李四故意伤害案', caseType: 'criminal', typeName: '刑事', handler: '王检察官' },
        { id: 3, caseNo: '〔2026〕J13号', caseName: '王五诈骗案', caseType: 'civil', typeName: '民事', handler: '赵检察官' }
      ]
    }
  },
  methods: {
    onSearch(e) { this.searchKeyword = e.detail.value },
    selectCase(e) {
      const id = e.currentTarget.dataset.id
      this.selectedCase = this.cases.find(c => c.id === id)
    },
    startAssessment() { uni.showToast({ title: '开始智能评查', icon: 'none' }) }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.notice-section { display: flex; align-items: center; background: linear-gradient(135deg, #667eea, #764ba2); padding: 20rpx 30rpx; gap: 16rpx }
.notice-icon { font-size: 32rpx }
.notice-text { font-size: 26rpx; color: #fff; flex: 1 }
.filter-section { padding: 20rpx; background: #fff }
.search-input { height: 72rpx; background: #f5f7fa; border-radius: 36rpx; padding: 0 30rpx; font-size: 28rpx }
.case-list { height: calc(100vh - 320rpx); padding: 20rpx }
.case-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.case-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.case-type { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 22rpx; color: #fff }
.case-type.criminal { background: #f56c6c }
.case-type.civil { background: #409eff }
.case-no { font-size: 24rpx; color: #909399 }
.case-name { display: block; font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 16rpx }
.case-footer { display: flex; justify-content: space-between; align-items: center }
.case-handler { font-size: 24rpx; color: #909399 }
.ai-badge { background: linear-gradient(135deg, #667eea, #764ba2); padding: 6rpx 16rpx; border-radius: 6rpx }
.ai-badge text { font-size: 22rpx; color: #fff; font-weight: bold }
.action-bar { position: fixed; bottom: 0; left: 0; right: 0; padding: 20rpx 30rpx; background: #fff; border-top: 1rpx solid #eee }
.action-btn { height: 88rpx; display: flex; align-items: center; justify-content: center; border-radius: 16rpx; font-size: 30rpx }
.action-btn.primary { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff }
</style>
