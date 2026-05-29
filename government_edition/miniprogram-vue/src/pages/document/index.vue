<template>
  <view class="page">
    <view class="filter-section">
      <input class="search-input" placeholder="搜索文书..." bindinput="onSearch" />
    </view>

    <view class="stats-row">
      <view class="stat-mini"><text class="val">{{ stats.total }}</text><text class="lbl">全部</text></view>
      <view class="stat-mini"><text class="val draft">{{ stats.draft }}</text><text class="lbl">草稿</text></view>
      <view class="stat-mini"><text class="val pending">{{ stats.pending }}</text><text class="lbl">待审批</text></view>
      <view class="stat-mini"><text class="val approved">{{ stats.approved }}</text><text class="lbl">已审批</text></view>
    </view>

    <scroll-view class="doc-list" scroll-y="true">
      <view class="doc-card" wx:for="{{ documents }}" wx:key="id">
        <view class="doc-header">
          <text class="doc-name">{{ item.name }}</text>
          <view class="doc-type"><text>{{ item.typeName }}</text></view>
        </view>
        <view class="doc-info">
          <text class="doc-case">{{ item.caseName }}</text>
          <text class="doc-time">{{ item.time }}</text>
        </view>
        <view class="doc-footer">
          <view class="doc-version"><text>V{{ item.version }}</text></view>
          <view class="doc-status {{ item.status }}"><text>{{ item.statusText }}</text></view>
          <view class="doc-actions">
            <text class="action">查看</text>
            <text class="action">编辑</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="fab" bindtap="onCreate"><text>+</text></view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      stats: { total: 128, draft: 15, pending: 8, approved: 105 },
      documents: [
        { id: 1, name: '张三盗窃案起诉书', caseName: '张三盗窃案', typeName: '起诉书', type: 'prosecution', version: 2, status: 'approved', statusText: '已审批', time: '2026-04-15' },
        { id: 2, name: '李四案证据清单', caseName: '李四故意伤害案', typeName: '证据', type: 'evidence', version: 1, status: 'pending', statusText: '待审批', time: '2026-04-14' },
        { id: 3, name: '王五案答辩状', caseName: '王五诈骗案', typeName: '答辩状', type: 'response', version: 1, status: 'draft', statusText: '草稿', time: '2026-04-13' },
        { id: 4, name: '赵六案判决书', caseName: '赵六合同纠纷案', typeName: '判决书', type: 'judgment', version: 1, status: 'approved', statusText: '已审批', time: '2026-04-12' }
      ]
    }
  },
  methods: {
    onSearch(e) { this.searchKeyword = e.detail.value },
    onCreate() { uni.showToast({ title: '新建文书', icon: 'none' }) }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.filter-section { padding: 20rpx; background: #fff }
.search-input { height: 72rpx; background: #f5f7fa; border-radius: 36rpx; padding: 0 30rpx; font-size: 28rpx }
.stats-row { display: flex; padding: 20rpx; gap: 16rpx; background: #fff }
.stat-mini { flex: 1; text-align: center; padding: 20rpx; background: #f5f7fa; border-radius: 12rpx }
.stat-mini .val { display: block; font-size: 36rpx; font-weight: bold; color: #1a365d; margin-bottom: 8rpx }
.stat-mini .val.draft { color: #909399 }
.stat-mini .val.pending { color: #e6a23c }
.stat-mini .val.approved { color: #67c23a }
.stat-mini .lbl { font-size: 24rpx; color: #909399 }
.doc-list { height: calc(100vh - 380rpx); padding: 20rpx }
.doc-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.doc-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.doc-name { font-size: 30rpx; font-weight: 600; color: #303133 }
.doc-type { padding: 6rpx 16rpx; background: #e3f2fd; border-radius: 6rpx }
.doc-type text { font-size: 22rpx; color: #409eff }
.doc-info { display: flex; justify-content: space-between; margin-bottom: 16rpx }
.doc-case, .doc-time { font-size: 26rpx; color: #909399 }
.doc-footer { display: flex; align-items: center; gap: 16rpx; padding-top: 16rpx; border-top: 1rpx solid #f5f5f5 }
.doc-version { padding: 6rpx 16rpx; background: #f5f7fa; border-radius: 6rpx }
.doc-version text { font-size: 22rpx; color: #909399 }
.doc-status { padding: 6rpx 16rpx; border-radius: 6rpx }
.doc-status.draft { background: #f5f7fa; color: #909399 }
.doc-status.pending { background: #fffbe6; color: #e6a23c }
.doc-status.approved { background: #f6ffed; color: #67c23a }
.doc-status text { font-size: 22rpx }
.doc-actions { flex: 1; display: flex; justify-content: flex-end; gap: 24rpx }
.doc-actions .action { font-size: 26rpx; color: #409eff }
.fab { position: fixed; bottom: 140rpx; right: 40rpx; width: 100rpx; height: 100rpx; background: linear-gradient(135deg, #1a365d, #2d5a87); border-radius: 50%; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 24rpx rgba(26,54,93,0.4) }
.fab text { font-size: 60rpx; color: #fff; font-weight: 300 }
</style>
