<template>
  <view class="page">
    <view class="stats-section">
      <view class="stat-card"><text class="val">{{ stats.total }}</text><text class="lbl">财物总数</text></view>
      <view class="stat-card"><text class="val">{{ stats.stored }}</text><text class="lbl">已入库</text></view>
      <view class="stat-card"><text class="val warning">{{ stats.pending }}</text><text class="lbl">待处理</text></view>
    </view>

    <view class="filter-section">
      <input class="search-input" placeholder="搜索涉案财物..." bindinput="onSearch" />
    </view>

    <scroll-view class="asset-list" scroll-y="true">
      <view class="asset-card" wx:for="{{ assets }}" wx:key="id">
        <view class="asset-header">
          <view class="asset-icon"><text>💰</text></view>
          <view class="asset-info">
            <text class="asset-name">{{ item.name }}</text>
            <text class="asset-case">{{ item.caseName }}</text>
          </view>
          <view class="asset-status {{ item.statusKey }}"><text>{{ item.status }}</text></view>
        </view>
        <view class="asset-details">
          <view class="detail-item"><text class="label">数量</text><text class="value">{{ item.count }}</text></view>
          <view class="detail-item"><text class="label">估值</text><text class="value">¥{{ item.value }}</text></view>
          <view class="detail-item"><text class="label">入库时间</text><text class="value">{{ item.inTime }}</text></view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      stats: { total: 45, stored: 32, pending: 13 },
      assets: [
        { id: 1, name: '涉案现金', caseName: '张三盗窃案', count: 5000, value: 5000, status: '已入库', statusKey: 'stored', inTime: '2026-04-10' },
        { id: 2, name: '手机2部', caseName: '李四故意伤害案', count: 2, value: 3000, status: '已入库', statusKey: 'stored', inTime: '2026-04-08' },
        { id: 3, name: '银行卡', caseName: '王五诈骗案', count: 1, value: 20000, status: '待处理', statusKey: 'pending', inTime: '-' },
        { id: 4, name: '笔记本电脑', caseName: '赵六合同纠纷案', count: 1, value: 8000, status: '已入库', statusKey: 'stored', inTime: '2026-04-05' }
      ]
    }
  },
  methods: {
    onSearch(e) { this.searchKeyword = e.detail.value }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.stats-section { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16rpx; padding: 20rpx; background: linear-gradient(135deg, #1a365d, #2d5a87) }
.stat-card { text-align: center; padding: 24rpx; background: rgba(255,255,255,0.15); border-radius: 16rpx }
.stat-card .val { display: block; font-size: 40rpx; font-weight: bold; color: #fff; margin-bottom: 8rpx }
.stat-card .val.warning { color: #ffd04b }
.stat-card .lbl { font-size: 24rpx; color: rgba(255,255,255,0.8) }
.filter-section { padding: 20rpx; background: #fff }
.search-input { height: 72rpx; background: #f5f7fa; border-radius: 36rpx; padding: 0 30rpx; font-size: 28rpx }
.asset-list { height: calc(100vh - 420rpx); padding: 20rpx }
.asset-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.asset-header { display: flex; align-items: center; margin-bottom: 20rpx }
.asset-icon { width: 80rpx; height: 80rpx; background: #e8f5e9; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; margin-right: 20rpx }
.asset-icon text { font-size: 40rpx }
.asset-info { flex: 1 }
.asset-name { display: block; font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 8rpx }
.asset-case { font-size: 24rpx; color: #909399 }
.asset-status { padding: 8rpx 20rpx; border-radius: 8rpx }
.asset-status.stored { background: #f6ffed; color: #67c23a }
.asset-status.pending { background: #fffbe6; color: #e6a23c }
.asset-status text { font-size: 24rpx }
.asset-details { display: flex; padding: 20rpx 0; border-top: 1rpx solid #f5f5f5 }
.detail-item { flex: 1; text-align: center }
.detail-item .label { display: block; font-size: 22rpx; color: #909399; margin-bottom: 8rpx }
.detail-item .value { font-size: 28rpx; font-weight: 600; color: #303133 }
</style>
