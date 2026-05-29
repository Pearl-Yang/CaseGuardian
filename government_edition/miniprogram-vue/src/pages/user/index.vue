<template>
  <view class="page">
    <view class="filter-section">
      <input class="search-input" placeholder="搜索用户..." bindinput="onSearch" />
    </view>

    <view class="stats-row">
      <view class="stat-mini"><text class="val">{{ stats.total }}</text><text class="lbl">总用户</text></view>
      <view class="stat-mini"><text class="val">{{ stats.online }}</text><text class="lbl">在线</text></view>
      <view class="stat-mini"><text class="val">{{ stats.admin }}</text><text class="lbl">管理员</text></view>
    </view>

    <scroll-view class="user-list" scroll-y="true">
      <view class="user-card" wx:for="{{ users }}" wx:key="id">
        <view class="user-avatar"><text>{{ item.name.charAt(0) }}</text></view>
        <view class="user-info">
          <view class="user-header">
            <text class="user-name">{{ item.name }}</text>
            <view class="user-role {{ item.roleKey }}"><text>{{ item.role }}</text></view>
          </view>
          <text class="user-dept">{{ item.dept }}</text>
          <text class="user-phone">{{ item.phone }}</text>
        </view>
        <view class="user-actions">
          <text class="action">编辑</text>
          <text class="action danger">删除</text>
        </view>
      </view>
    </scroll-view>

    <view class="fab" bindtap="onAdd"><text>+</text></view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      stats: { total: 45, online: 12, admin: 5 },
      users: [
        { id: 1, name: '李检察官', role: '管理员', roleKey: 'admin', dept: '第一检察部', phone: '138****0001' },
        { id: 2, name: '王检察官', role: '承办人', roleKey: 'handler', dept: '第一检察部', phone: '138****0002' },
        { id: 3, name: '赵检察官', role: '部门负责人', roleKey: 'deptHead', dept: '第二检察部', phone: '138****0003' },
        { id: 4, name: '钱检察官', role: '承办人', roleKey: 'handler', dept: '第三检察部', phone: '138****0004' }
      ]
    }
  },
  methods: {
    onSearch(e) { this.searchKeyword = e.detail.value },
    onAdd() { uni.showToast({ title: '新增用户', icon: 'none' }) }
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
.stat-mini .lbl { font-size: 24rpx; color: #909399 }
.user-list { height: calc(100vh - 380rpx); padding: 20rpx }
.user-card { display: flex; align-items: center; background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.user-avatar { width: 100rpx; height: 100rpx; background: linear-gradient(135deg, #1a365d, #2d5a87); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-right: 24rpx }
.user-avatar text { font-size: 40rpx; color: #fff; font-weight: bold }
.user-info { flex: 1 }
.user-header { display: flex; align-items: center; gap: 16rpx; margin-bottom: 8rpx }
.user-name { font-size: 30rpx; font-weight: 600; color: #303133 }
.user-role { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 22rpx }
.user-role.admin { background: #fef0f0; color: #f56c6c }
.user-role.deptHead { background: #fffbe6; color: #e6a23c }
.user-role.handler { background: #e6f7ff; color: #1890ff }
.user-dept, .user-phone { display: block; font-size: 24rpx; color: #909399 }
.user-actions { display: flex; flex-direction: column; gap: 12rpx }
.user-actions .action { font-size: 26rpx; color: #409eff; text-align: right }
.user-actions .action.danger { color: #f56c6c }
.fab { position: fixed; bottom: 140rpx; right: 40rpx; width: 100rpx; height: 100rpx; background: linear-gradient(135deg, #1a365d, #2d5a87); border-radius: 50%; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 24rpx rgba(26,54,93,0.4) }
.fab text { font-size: 60rpx; color: #fff; font-weight: 300 }
</style>
