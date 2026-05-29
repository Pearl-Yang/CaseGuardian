<template>
  <view class="page">
    <!-- Tab 切换 -->
    <view class="tab-header">
      <view 
        class="tab-item {{ currentTab === 'list' ? 'active' : '' }}"
        bindtap="onTabChange"
        data-tab="list"
      >
        <text>竞赛列表</text>
      </view>
      <view 
        class="tab-item {{ currentTab === 'records' ? 'active' : '' }}"
        bindtap="onTabChange"
        data-tab="records"
      >
        <text>我的参赛</text>
        <view class="tab-badge" wx:if="{{ recordCount > 0 }}">
          <text>{{ recordCount }}</text>
        </view>
      </view>
      <view 
        class="tab-item {{ currentTab === 'rankings' ? 'active' : '' }}"
        bindtap="onTabChange"
        data-tab="rankings"
      >
        <text>排行榜</text>
      </view>
    </view>

    <!-- 竞赛列表 -->
    <scroll-view 
      wx:if="{{ currentTab === 'list' }}"
      class="content-scroll"
      scroll-y="true"
      bindscrolltolower="onLoadMore"
    >
      <view class="competition-list">
        <view 
          class="competition-card {{ 'status-' + item.status }}"
          wx:for="{{ competitionList }}"
          wx:key="id"
        >
          <view class="status-badge {{ 'status-' + item.status }}">
            <text>{{ getStatusText(item.status) }}</text>
          </view>

          <view class="card-content">
            <view class="card-title-row">
              <text class="card-title">{{ item.title }}</text>
              <view class="type-tag {{ 'type-' + item.type }}">
                <text>{{ getTypeName(item.type) }}</text>
              </view>
            </view>

            <view class="card-info">
              <view class="info-row">
                <text class="info-icon">📅</text>
                <text class="info-text">{{ item.startTime }} - {{ item.endTime }}</text>
              </view>
              <view class="info-row">
                <text class="info-icon">⏱️</text>
                <text class="info-text">限时{{ item.duration }}分钟</text>
              </view>
              <view class="info-row">
                <text class="info-icon">📝</text>
                <text class="info-text">{{ item.questionCount }}道题 · 满分{{ item.totalScore }}分</text>
              </view>
            </view>

            <view class="card-stats">
              <view class="stat-item">
                <text class="stat-value">{{ item.currentParticipants }}</text>
                <text class="stat-label">已报名</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-item">
                <text class="stat-value">{{ item.maxParticipants }}</text>
                <text class="stat-label">总名额</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-item">
                <text class="stat-value">{{ item.passingScore }}</text>
                <text class="stat-label">及格分</text>
              </view>
            </view>
          </view>

          <view class="card-actions">
            <template wx:if="{{ item.status === 'pending' }}">
              <view class="countdown" wx:if="{{ item.startCountdown }}">
                <text class="countdown-label">距开始</text>
                <text class="countdown-value">{{ item.startCountdown }}</text>
              </view>
              <view 
                class="action-btn primary"
                wx:if="{{ !item.hasJoined }}"
                bindtap="onJoin"
                data-id="{{ item.id }}"
              >
                <text>立即报名</text>
              </view>
              <view 
                class="action-btn"
                wx:else
                bindtap="onCancelJoin"
                data-id="{{ item.id }}"
              >
                <text>取消报名</text>
              </view>
            </template>
            <template wx:elif="{{ item.status === 'running' }}">
              <view class="action-btn running" bindtap="onStart" data-id="{{ item.id }}">
                <text>开始答题</text>
              </view>
            </template>
            <template wx:elif="{{ item.status === 'finished' }}">
              <view class="action-btn" bindtap="onViewResult" data-id="{{ item.id }}">
                <text>查看成绩</text>
              </view>
            </template>
          </view>
        </view>

        <view class="loading-more" wx:if="{{ loading }}">
          <text>加载中...</text>
        </view>
        <view class="no-more" wx:if="{{ noMoreData }}">
          <text>没有更多竞赛了</text>
        </view>
      </view>
    </scroll-view>

    <!-- 我的参赛 -->
    <scroll-view 
      wx:if="{{ currentTab === 'records' }}"
      class="content-scroll"
      scroll-y="true"
    >
      <view class="records-content">
        <view class="stats-summary">
          <view class="summary-card">
            <text class="summary-value">{{ myStats.totalCompetitions }}</text>
            <text class="summary-label">参赛次数</text>
          </view>
          <view class="summary-card">
            <text class="summary-value">{{ myStats.totalScore }}</text>
            <text class="summary-label">累计得分</text>
          </view>
          <view class="summary-card">
            <text class="summary-value">{{ myStats.winCount }}</text>
            <text class="summary-label">获奖次数</text>
          </view>
        </view>

        <view class="record-list">
          <view 
            class="record-card"
            wx:for="{{ myRecords }}"
            wx:key="id"
          >
            <view class="record-header">
              <text class="record-title">{{ item.competitionTitle }}</text>
              <view class="record-rank {{ 'rank-' + item.rank }}">
                <text>第{{ item.rank }}名</text>
              </view>
            </view>
            <view class="record-info">
              <view class="info-item">
                <text class="info-label">得分</text>
                <text class="info-value">{{ item.score }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">正确率</text>
                <text class="info-value">{{ item.correctRate }}%</text>
              </view>
              <view class="info-item">
                <text class="info-label">用时</text>
                <text class="info-value">{{ item.timeUsed }}分钟</text>
              </view>
            </view>
            <view class="record-footer">
              <text class="record-time">{{ item.completedAt }}</text>
            </view>
          </view>
        </view>

        <view class="empty-state" wx:if="{{ myRecords.length === 0 }}">
          <text class="empty-icon">📝</text>
          <text class="empty-text">暂无参赛记录</text>
        </view>
      </view>
    </scroll-view>

    <!-- 排行榜 -->
    <scroll-view 
      wx:if="{{ currentTab === 'rankings' }}"
      class="content-scroll"
      scroll-y="true"
    >
      <view class="rankings-content">
        <view class="top-three">
          <view 
            class="top-item {{ 'rank-' + (index + 1) }}"
            wx:for="{{ rankings.slice(0, 3) }}"
            wx:key="userId"
          >
            <view class="rank-medal">
              <text>{{ index + 1 }}</text>
            </view>
            <view class="user-avatar">
              <text>{{ item.userName?.charAt(0) || '?' }}</text>
            </view>
            <text class="user-name">{{ item.userName }}</text>
            <text class="user-score">{{ item.totalScore }}分</text>
          </view>
        </view>

        <view class="ranking-list">
          <view 
            class="ranking-item"
            wx:for="{{ rankings.slice(3) }}"
            wx:key="userId"
          >
            <view class="rank-number">
              <text>{{ index + 4 }}</text>
            </view>
            <view class="user-info">
              <text class="user-name">{{ item.userName }}</text>
              <text class="user-level">Lv.{{ item.level }}</text>
            </view>
            <view class="user-stats">
              <text class="score">{{ item.totalScore }}分</text>
            </view>
          </view>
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
      loading: false,
      noMoreData: false,
      page: 1,
      pageSize: 10,
      recordCount: 0,
      competitionList: [],
      myStats: {
        totalCompetitions: 12,
        totalScore: 1250,
        winCount: 3
      },
      myRecords: [
        { id: 1, competitionTitle: '刑法知识竞赛 第1期', score: 95, correctRate: 95, timeUsed: 25, rank: 1, completedAt: '2026-04-20' },
        { id: 2, competitionTitle: '民法典挑战赛 第2期', score: 88, correctRate: 88, timeUsed: 30, rank: 3, completedAt: '2026-04-18' },
        { id: 3, competitionTitle: '法律精英赛 第1期', score: 92, correctRate: 92, timeUsed: 28, rank: 2, completedAt: '2026-04-15' }
      ],
      rankings: []
    }
  },

  onLoad() {
    this.loadCompetitions(true)
    this.loadRankings()
  },

  methods: {
    onTabChange(e) {
      this.currentTab = e.currentTarget.dataset.tab
    },

    loadCompetitions(refresh = false) {
      if (refresh) {
        this.page = 1
        this.noMoreData = false
        this.competitionList = []
      }
      this.loading = true

      setTimeout(() => {
        const data = this.generateMockCompetitions()
        if (refresh) {
          this.competitionList = data
        } else {
          this.competitionList = [...this.competitionList, ...data]
        }
        this.noMoreData = data.length < this.pageSize
        this.page++
        this.loading = false
      }, 500)
    },

    generateMockCompetitions() {
      const statuses = ['pending', 'running', 'finished']
      const types = ['practice', 'challenge', 'championship']
      return Array.from({ length: this.pageSize }, (_, i) => {
        const status = statuses[i % 3]
        return {
          id: (this.page - 1) * this.pageSize + i + 1,
          title: ['刑法知识竞赛', '民法典挑战赛', '法律精英赛'][i % 3] + ` 第${i + 1}期`,
          type: types[i % 3],
          status,
          startTime: '4/25 09:00',
          endTime: '5/1 18:00',
          duration: [30, 60, 90][i % 3],
          questionCount: [10, 20, 30][i % 3],
          totalScore: 100,
          passingScore: 60,
          currentParticipants: Math.floor(Math.random() * 100) + 20,
          maxParticipants: 200,
          hasJoined: Math.random() > 0.5,
          startCountdown: '2天12小时'
        }
      })
    },

    loadRankings() {
      this.rankings = Array.from({ length: 20 }, (_, i) => ({
        userId: i + 1,
        userName: ['张三', '李四', '王五', '赵六', '钱七'][i % 5] + (i > 4 ? i : ''),
        totalScore: 10000 - i * 300,
        level: 10 - Math.floor(i / 5)
      }))
    },

    onLoadMore() {
      if (!this.noMoreData && !this.loading) {
        this.loadCompetitions()
      }
    },

    onJoin(e) {
      const id = e.currentTarget.dataset.id
      const item = this.competitionList.find(c => c.id === id)
      if (item) {
        item.hasJoined = true
        item.currentParticipants++
        uni.showToast({ title: '报名成功', icon: 'success' })
      }
    },

    onCancelJoin(e) {
      const id = e.currentTarget.dataset.id
      const item = this.competitionList.find(c => c.id === id)
      if (item) {
        item.hasJoined = false
        item.currentParticipants--
        uni.showToast({ title: '已取消报名', icon: 'success' })
      }
    },

    onStart(e) {
      uni.showToast({ title: '开始答题', icon: 'none' })
    },

    onViewResult(e) {
      uni.showToast({ title: '查看成绩', icon: 'none' })
    },

    getStatusText(status) {
      const map = { pending: '报名中', running: '进行中', finished: '已结束' }
      return map[status] || status
    },

    getTypeName(type) {
      const map = { practice: '练习赛', challenge: '挑战赛', championship: '争霸赛' }
      return map[type] || type
    }
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 120rpx;
}

.tab-header {
  display: flex;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 28rpx 0;
  font-size: 28rpx;
  color: #666;
  position: relative;
  
  &.active {
    color: #1a365d;
    font-weight: 600;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60rpx;
      height: 6rpx;
      background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
      border-radius: 3rpx;
    }
  }
}

.tab-badge {
  position: absolute;
  top: 16rpx;
  right: 40rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: #f56c6c;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 20rpx;
    color: #fff;
  }
}

.content-scroll {
  height: calc(100vh - 100rpx);
}

.competition-list,
.records-content,
.rankings-content {
  padding: 20rpx;
}

.competition-card {
  position: relative;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  padding: 8rpx 24rpx;
  font-size: 22rpx;
  color: #fff;
  border-radius: 0 16rpx 0 12rpx;
  
  &.status-pending { background: #67c23a; }
  &.status-running { background: #f56c6c; }
  &.status-finished { background: #909399; }
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.card-title {
  flex: 1;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.type-tag {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 22rpx;
  color: #fff;
  
  &.type-practice { background: #67c23a; }
  &.type-challenge { background: #e6a23c; }
  &.type-championship { background: #f56c6c; }
}

.card-info {
  margin-bottom: 20rpx;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.info-icon {
  font-size: 24rpx;
  margin-right: 12rpx;
}

.info-text {
  font-size: 26rpx;
  color: #666;
}

.card-stats {
  display: flex;
  padding: 16rpx 0;
  border-top: 1rpx solid #eee;
  border-bottom: 1rpx solid #eee;
}

.stat-item {
  flex: 1;
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #1a365d;
  margin-bottom: 4rpx;
}

.stat-label {
  font-size: 22rpx;
  color: #999;
}

.stat-divider {
  width: 1rpx;
  height: 40rpx;
  background: #eee;
}

.card-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 20rpx;
}

.countdown {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.countdown-label {
  font-size: 24rpx;
  color: #999;
}

.countdown-value {
  font-size: 26rpx;
  color: #f56c6c;
  font-weight: 600;
}

.action-btn {
  padding: 16rpx 32rpx;
  background: #f5f7fa;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #666;
  
  &.primary {
    background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
    color: #fff;
  }
  
  &.running {
    background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
    color: #fff;
  }
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.summary-card {
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  border-radius: 12rpx;
  padding: 24rpx;
  text-align: center;
}

.summary-value {
  display: block;
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 8rpx;
}

.summary-label {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.8);
}

.record-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.record-title {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.record-rank {
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  background: #f5f7fa;
  
  &.rank-1 { background: #fef0f0; color: #f56c6c; }
  &.rank-2 { background: #f5f7fa; color: #909399; }
  &.rank-3 { background: #fef9f0; color: #e6a23c; }
}

.record-info {
  display: flex;
  gap: 30rpx;
  margin-bottom: 16rpx;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.info-label {
  font-size: 22rpx;
  color: #999;
  margin-bottom: 4rpx;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
}

.record-footer {
  padding-top: 16rpx;
  border-top: 1rpx solid #eee;
}

.record-time {
  font-size: 22rpx;
  color: #999;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20rpx;
  padding: 40rpx 20rpx;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  border-radius: 16rpx;
  margin-bottom: 20rpx;
}

.top-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  
  &.rank-1 { transform: translateY(-40rpx); }
  &.rank-2 { transform: translateY(-20rpx); }
}

.rank-medal {
  width: 48rpx;
  height: 48rpx;
  line-height: 48rpx;
  text-align: center;
  border-radius: 50%;
  font-size: 24rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 12rpx;
}

.rank-1 .rank-medal { background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%); }
.rank-2 .rank-medal { background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%); }
.rank-3 .rank-medal { background: linear-gradient(135deg, #cd7f32 0%, #b87030 100%); }

.user-avatar {
  width: 80rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  font-size: 36rpx;
  color: #fff;
  margin-bottom: 12rpx;
}

.rank-1 .user-avatar {
  width: 100rpx;
  height: 100rpx;
  line-height: 100rpx;
  font-size: 48rpx;
}

.user-name {
  font-size: 26rpx;
  color: #fff;
  margin-bottom: 4rpx;
}

.user-score {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #fff;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
}

.rank-number {
  width: 48rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 600;
  color: #999;
}

.user-info {
  flex: 1;
  margin-left: 16rpx;
}

.user-info .user-name {
  color: #333;
  font-size: 28rpx;
}

.user-level {
  font-size: 22rpx;
  color: #1a365d;
  background: #f0f4f8;
  padding: 2rpx 8rpx;
  border-radius: 4rpx;
  margin-left: 12rpx;
}

.score {
  font-size: 28rpx;
  font-weight: 600;
  color: #1a365d;
}

.loading-more, .no-more {
  text-align: center;
  padding: 30rpx;
  
  text {
    font-size: 26rpx;
    color: #909399;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 100rpx;
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #909399;
}
</style>
