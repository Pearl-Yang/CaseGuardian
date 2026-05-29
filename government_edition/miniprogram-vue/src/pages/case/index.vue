<template>
  <view class="page">
    <!-- 统计数据卡片 -->
    <view class="stats-cards">
      <view class="stat-card" bindtap="switchStatus" data-status="">
        <view class="stat-icon"><text>📁</text></view>
        <view class="stat-info">
          <text class="stat-val">{{ stats.total }}</text>
          <text class="stat-lbl">总案件数</text>
        </view>
      </view>
      <view class="stat-card warning" bindtap="switchStatus" data-status="warning">
        <view class="stat-icon warning"><text>⚠️</text></view>
        <view class="stat-info">
          <text class="stat-val warning">{{ stats.warnings }}</text>
          <text class="stat-lbl">预警数</text>
        </view>
      </view>
      <view class="stat-card danger" bindtap="switchStatus" data-status="overdue">
        <view class="stat-icon danger"><text>⏰</text></view>
        <view class="stat-info">
          <text class="stat-val danger">{{ stats.overdue }}</text>
          <text class="stat-lbl">已超期</text>
        </view>
      </view>
      <view class="stat-card" bindtap="switchStatus" data-status="completed">
        <view class="stat-icon success"><text>✓</text></view>
        <view class="stat-info">
          <text class="stat-val success">{{ stats.completed }}</text>
          <text class="stat-lbl">今日办结</text>
        </view>
      </view>
    </view>

    <!-- 阶段流程 -->
    <view class="stage-flow">
      <view class="stage-item {{ currentStage === item.value ? 'active' : '' }}" 
            wx:for="{{ stages }}" wx:key="value" bindtap="switchStage" data-value="{{ item.value }}">
        <view class="stage-indicator" style="background: {{ item.color }}">
          <text wx:if="{{ item.completed }}">✓</text>
          <text wx:else>{{ index + 1 }}</text>
        </view>
        <text class="stage-label">{{ item.label }}</text>
      </view>
    </view>

    <!-- 筛选工具栏 -->
    <view class="filter-toolbar">
      <picker range="{{ depts }}" bindchange="onDeptChange">
        <view class="filter-item"><text>{{ currentDept || '选择部门' }} ▼</text></view>
      </picker>
      <picker range="{{ caseTypes }}" bindchange="onTypeChange">
        <view class="filter-item"><text>{{ currentType || '案件类型' }} ▼</text></view>
      </picker>
      <view class="search-box">
        <input placeholder="搜索案件..." bindinput="onSearch" />
      </view>
    </view>

    <!-- 案件列表 -->
    <scroll-view class="case-list" scroll-y="true" bindscrolltolower="onLoadMore">
      <view class="case-card" wx:for="{{ filteredCases }}" wx:key="id" bindtap="goToDetail" data-id="{{ item.id }}">
        <view class="case-header">
          <view class="case-type {{ item.caseType }}"><text>{{ item.typeName }}</text></view>
          <text class="case-no">{{ item.caseNo }}</text>
        </view>
        <text class="case-name">{{ item.caseName }}</text>
        <view class="case-stage">
          <view class="stage-tag" style="background: {{ item.stageColor }}"><text>{{ item.stage }}</text></view>
          <text class="case-progress-text">进度 {{ item.progress }}%</text>
        </view>
        <view class="case-footer">
          <view class="progress-bar"><view class="progress-fill" style="width:{{ item.progress }}%;background:{{ item.stageColor }}"></view></view>
          <view class="case-days {{ item.daysLeft < 0 ? 'danger' : (item.daysLeft <= 3 ? 'warning' : '') }}">
            <text>{{ item.daysLeft >= 0 ? '剩余' + item.daysLeft + '天' : '已超期' + (-item.daysLeft) + '天' }}</text>
          </view>
        </view>
      </view>
      <view class="loading" wx:if="{{ loading }}"><text>加载中...</text></view>
      <view class="no-more" wx:if="{{ noMore }}"><text>没有更多了</text></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentStage: '',
      currentDept: '',
      currentType: '',
      searchKeyword: '',
      currentStatus: '',
      loading: false,
      noMore: false,
      page: 1,
      stages: [
        { value: '', label: '全部', color: '#909399', completed: false },
        { value: 'filing', label: '立案', color: '#409eff', completed: false },
        { value: 'review', label: '审查', color: '#67c23a', completed: false },
        { value: 'trial', label: '起诉', color: '#e6a23c', completed: false },
        { value: 'verdict', label: '判决', color: '#f56c6c', completed: false },
        { value: 'completed', label: '结案', color: '#1a365d', completed: false }
      ],
      depts: ['全部', '第一检察部', '第二检察部', '第三检察部'],
      caseTypes: ['全部', '刑事', '民事', '行政'],
      stats: { total: 45, warnings: 8, overdue: 3, completed: 5 },
      cases: []
    }
  },
  computed: {
    filteredCases() {
      let result = this.cases
      if (this.currentStatus === 'warning') result = result.filter(c => c.daysLeft <= 3 && c.daysLeft >= 0)
      if (this.currentStatus === 'overdue') result = result.filter(c => c.daysLeft < 0)
      if (this.currentStatus === 'completed') result = result.filter(c => c.stage === 'completed')
      if (this.searchKeyword) {
        const kw = this.searchKeyword.toLowerCase()
        result = result.filter(c => c.caseName.toLowerCase().includes(kw) || c.caseNo.toLowerCase().includes(kw))
      }
      return result
    }
  },
  onLoad() { this.loadData() },
  methods: {
    onSearch(e) { this.searchKeyword = e.detail.value },
    onDeptChange(e) { this.currentDept = e.detail.value === 0 ? '' : this.depts[e.detail.value] },
    onTypeChange(e) { this.currentType = e.detail.value === 0 ? '' : this.caseTypes[e.detail.value] },
    switchStage(e) { this.currentStage = e.currentTarget.dataset.value },
    switchStatus(e) { this.currentStatus = e.currentTarget.dataset.status; this.$forceUpdate && this.$forceUpdate() },
    loadData() {
      if (this.loading || this.noMore) return
      this.loading = true
      setTimeout(() => {
        const stages = ['立案', '审查', '起诉', '判决', '结案'], colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#1a365d'], types = ['criminal', 'civil', 'administrative'], typeNames = ['刑事', '民事', '行政']
        const data = Array.from({ length: 10 }, (_, i) => ({
          id: (this.page - 1) * 10 + i + 1,
          caseNo: '〔2026〕J' + (100 - i) + '号',
          caseName: ['张三盗窃案', '李四故意伤害案', '王五诈骗案', '赵六合同纠纷案', '周七行政处罚案', '吴八污染环境案', '郑九非法经营案', '孙十盗窃案', '刘一交通事故案', '陈二劳动争议案'][i % 10],
          caseType: types[i % 3], typeName: typeNames[i % 3],
          stage: stages[i % 5], stageColor: colors[i % 5],
          progress: [20, 35, 50, 65, 80, 100][i % 6],
          daysLeft: [5, 10, 2, 15, -1, 3][i % 6]
        }))
        this.cases = [...this.cases, ...data]
        this.noMore = this.page >= 3
        this.page++
        this.loading = false
      }, 500)
    },
    onLoadMore() { this.loadData() },
    goToDetail(e) { uni.navigateTo({ url: '/pages/case/detail/index?id=' + e.currentTarget.dataset.id }) }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.stats-cards { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20rpx; padding: 20rpx; background: #fff }
.stat-card { background: linear-gradient(135deg, #1a365d, #2d5a87); border-radius: 16rpx; padding: 24rpx; display: flex; align-items: center }
.stat-icon { width: 80rpx; height: 80rpx; border-radius: 20rpx; background: rgba(255,255,255,0.2); display: flex; align-items: center; justify-content: center; margin-right: 16rpx }
.stat-icon text { font-size: 36rpx }
.stat-info { display: flex; flex-direction: column }
.stat-val { font-size: 40rpx; font-weight: bold; color: #fff }
.stat-lbl { font-size: 24rpx; color: rgba(255,255,255,0.8) }
.stage-flow { display: flex; padding: 20rpx; background: #fff; overflow-x: auto }
.stage-item { display: flex; flex-direction: column; align-items: center; flex: 1; min-width: 100rpx }
.stage-indicator { width: 56rpx; height: 56rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-bottom: 8rpx }
.stage-indicator text { font-size: 24rpx; color: #fff; font-weight: bold }
.stage-label { font-size: 22rpx; color: #666 }
.stage-item.active .stage-indicator { box-shadow: 0 0 0 6rpx rgba(26,54,93,0.2) }
.filter-toolbar { display: flex; padding: 20rpx; gap: 16rpx; background: #fff; border-top: 1rpx solid #eee }
.filter-item { padding: 16rpx 24rpx; background: #f5f7fa; border-radius: 8rpx }
.filter-item text { font-size: 26rpx; color: #666 }
.search-box { flex: 1; }
.search-box input { height: 64rpx; background: #f5f7fa; border-radius: 8rpx; padding: 0 20rpx; font-size: 26rpx }
.case-list { height: calc(100vh - 480rpx); padding: 20rpx }
.case-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05) }
.case-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.case-type { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 22rpx; color: #fff }
.case-type.criminal { background: #f56c6c }
.case-type.civil { background: #409eff }
.case-type.administrative { background: #e6a23c }
.case-no { font-size: 24rpx; color: #909399 }
.case-name { display: block; font-size: 30rpx; font-weight: 600; color: #303133; margin-bottom: 16rpx }
.case-stage { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx }
.stage-tag { padding: 6rpx 16rpx; border-radius: 6rpx; font-size: 24rpx; color: #fff }
.case-progress-text { font-size: 24rpx; color: #909399 }
.case-footer { display: flex; justify-content: space-between; align-items: center }
.progress-bar { width: 200rpx; height: 10rpx; background: #f0f0f0; border-radius: 5rpx; overflow: hidden }
.progress-fill { height: 100%; border-radius: 5rpx }
.case-days { font-size: 24rpx; color: #606266 }
.case-days.warning { color: #e6a23c }
.case-days.danger { color: #f56c6c }
.loading, .no-more { text-align: center; padding: 30rpx }
.loading text, .no-more text { font-size: 26rpx; color: #909399 }
</style>
