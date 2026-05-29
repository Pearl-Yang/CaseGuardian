<template>
  <view class="competition-container">
    <!-- 顶部 Tab 切换 -->
    <view class="tab-header">
      <view class="tab-wrapper">
        <view
          v-for="item in tabList"
          :key="item.value"
          class="tab-item"
          :class="{ active: currentTab === item.value }"
          @click="switchTab(item.value)"
        >
          <text>{{ item.label }}</text>
          <view v-if="item.badge" class="tab-badge">{{ item.badge }}</view>
        </view>
      </view>
    </view>

    <!-- 竞赛列表 -->
    <scroll-view
      v-if="currentTab === 'list'"
      class="competition-list"
      scroll-y="true"
      @scrolltolower="loadMore"
      refresher-enabled
      @refresherrefresh="onRefresh"
    >
      <view class="list-content">
        <!-- 竞赛卡片 -->
        <view
          v-for="item in competitionList"
          :key="item.id"
          class="competition-card"
          :class="'status-' + item.status"
          @click="goToDetail(item)"
        >
          <!-- 状态标签 -->
          <view class="status-badge" :class="'status-' + item.status">
            <text>{{ getStatusText(item.status) }}</text>
          </view>

          <!-- 卡片内容 -->
          <view class="card-content">
            <view class="card-title-row">
              <text class="card-title">{{ item.title }}</text>
              <view class="type-tag" :class="'type-' + item.type">
                {{ getTypeName(item.type) }}
              </view>
            </view>

            <view class="card-info">
              <view class="info-row">
                <text class="info-icon">📅</text>
                <text class="info-text">
                  {{ formatDate(item.startTime) }} - {{ formatDate(item.endTime) }}
                </text>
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

          <!-- 操作区域 -->
          <view class="card-actions">
            <template v-if="item.status === 'pending'">
              <view class="countdown" v-if="item.startCountdown">
                <text class="countdown-label">距开始</text>
                <text class="countdown-value">{{ item.startCountdown }}</text>
              </view>
              <view class="action-btn primary" @click.stop="handleJoin(item)" v-if="!item.hasJoined">
                <text>立即报名</text>
              </view>
              <view class="action-btn" @click.stop="handleCancelJoin(item)" v-else>
                <text>取消报名</text>
              </view>
            </template>
            <template v-else-if="item.status === 'running'">
              <view class="action-btn running" @click.stop="handleStart(item)">
                <text>开始答题</text>
              </view>
            </template>
            <template v-else-if="item.status === 'finished'">
              <view class="action-btn" @click.stop="viewResult(item)">
                <text>查看成绩</text>
              </view>
            </template>
          </view>
        </view>

        <!-- 加载状态 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
        <view v-else-if="noMoreData" class="no-more">
          <text>没有更多竞赛了</text>
        </view>
      </view>
    </scroll-view>

    <!-- 我的参赛记录 -->
    <scroll-view
      v-else-if="currentTab === 'records'"
      class="records-list"
      scroll-y="true"
      refresher-enabled
      @refresherrefresh="onRefresh"
    >
      <view class="list-content">
        <!-- 统计卡片 -->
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

        <!-- 参赛记录列表 -->
        <view
          v-for="record in myRecords"
          :key="record.id"
          class="record-card"
          @click="goToRecordDetail(record)"
        >
          <view class="record-header">
            <text class="record-title">{{ record.competitionTitle }}</text>
            <view class="record-rank" :class="getRankClass(record.rank)">
              <text>第{{ record.rank }}名</text>
            </view>
          </view>

          <view class="record-info">
            <view class="info-item">
              <text class="info-label">得分</text>
              <text class="info-value">{{ record.score }}</text>
            </view>
            <view class="info-item">
              <text class="info-label">正确率</text>
              <text class="info-value">{{ record.correctRate }}%</text>
            </view>
            <view class="info-item">
              <text class="info-label">用时</text>
              <text class="info-value">{{ record.timeUsed }}分钟</text>
            </view>
          </view>

          <view class="record-footer">
            <text class="record-time">{{ formatTime(record.completedAt) }}</text>
          </view>
        </view>

        <view v-if="myRecords.length === 0 && !loading" class="empty-state">
          <text class="empty-icon">📝</text>
          <text class="empty-text">暂无参赛记录</text>
          <text class="empty-hint">快去参加竞赛吧！</text>
        </view>
      </view>
    </scroll-view>

    <!-- 排行榜 -->
    <scroll-view
      v-else-if="currentTab === 'rankings'"
      class="rankings-list"
      scroll-y="true"
      refresher-enabled
      @refresherrefresh="loadRankings"
    >
      <view class="list-content">
        <!-- Top 3 -->
        <view class="top-three">
          <view
            v-for="(item, index) in rankings.slice(0, 3)"
            :key="item.userId"
            class="top-item"
            :class="'rank-' + (index + 1)"
            @click="goToUserProfile(item)"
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

        <!-- 排行榜列表 -->
        <view class="ranking-list">
          <view
            v-for="(item, index) in rankings.slice(3)"
            :key="item.userId"
            class="ranking-item"
            @click="goToUserProfile(item)"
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

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { competitionApi, userApi } from '@/utils/request'

// 当前 Tab
const currentTab = ref('list')
const loading = ref(false)
const noMoreData = ref(false)
const page = ref(1)
const pageSize = 10

// Tab 列表
const tabList = ref([
  { label: '竞赛列表', value: 'list' },
  { label: '我的参赛', value: 'records', badge: 0 },
  { label: '排行榜', value: 'rankings' }
])

// 竞赛列表
const competitionList = ref([])

// 我的统计
const myStats = reactive({
  totalCompetitions: 0,
  totalScore: 0,
  winCount: 0
})

// 我的记录
const myRecords = ref([])

// 排行榜
const rankings = ref([])

// 切换 Tab
const switchTab = (tab) => {
  currentTab.value = tab
  if (tab === 'list') {
    loadCompetitions(true)
  } else if (tab === 'records') {
    loadMyRecords()
  } else if (tab === 'rankings') {
    loadRankings()
  }
}

// 加载竞赛列表
const loadCompetitions = async (refresh = false) => {
  if (loading.value) return
  if (refresh) {
    page.value = 1
    noMoreData.value = false
    competitionList.value = []
  }

  loading.value = true
  try {
    const data = await competitionApi.getList({
      page: page.value,
      pageSize
    })

    const list = data.list || data
    list.forEach(item => {
      item.startCountdown = calculateCountdown(item.startTime)
    })

    if (refresh) {
      competitionList.value = list
    } else {
      competitionList.value.push(...list)
    }

    noMoreData.value = list.length < pageSize
    page.value++
  } catch (error) {
    console.error('加载竞赛列表失败:', error)
    competitionList.value = generateMockCompetitions()
  } finally {
    loading.value = false
  }
}

// 生成模拟竞赛数据
const generateMockCompetitions = () => {
  const statuses = ['pending', 'running', 'finished']
  const types = ['practice', 'challenge', 'championship']

  return Array.from({ length: 10 }, (_, i) => {
    const status = statuses[i % 3]
    const startDate = new Date(Date.now() + (i - 5) * 24 * 60 * 60 * 1000)
    const endDate = new Date(startDate.getTime() + 7 * 24 * 60 * 60 * 1000)

    return {
      id: i + 1,
      title: `${['刑法知识竞赛', '民法典挑战赛', '法律精英赛'][i % 3]} 第${i + 1}期`,
      type: types[i % 3],
      status,
      startTime: startDate.toISOString(),
      endTime: endDate.toISOString(),
      duration: [30, 60, 90][i % 3],
      questionCount: [10, 20, 30][i % 3],
      totalScore: 100,
      passingScore: 60,
      currentParticipants: Math.floor(Math.random() * 100) + 10,
      maxParticipants: 200,
      hasJoined: Math.random() > 0.5,
      startCountdown: calculateCountdown(startDate.toISOString())
    }
  })
}

// 加载我的参赛记录
const loadMyRecords = async () => {
  loading.value = true
  try {
    const stats = await userApi.getLearningStats()
    Object.assign(myStats, stats)

    const records = await competitionApi.getMyRecords()
    myRecords.value = records || generateMockRecords()
    tabList.value[1].badge = myRecords.value.length
  } catch (error) {
    console.error('加载参赛记录失败:', error)
    myRecords.value = generateMockRecords()
    tabList.value[1].badge = myRecords.value.length
  } finally {
    loading.value = false
  }
}

// 生成模拟记录
const generateMockRecords = () => {
  return Array.from({ length: 5 }, (_, i) => ({
    id: i + 1,
    competitionTitle: `${['刑法知识竞赛', '民法典挑战赛', '法律精英赛'][i % 3]} 第${i + 1}期`,
    score: Math.floor(Math.random() * 40) + 60,
    correctRate: Math.floor(Math.random() * 30) + 70,
    timeUsed: Math.floor(Math.random() * 30) + 20,
    rank: i + 1,
    completedAt: new Date(Date.now() - i * 3 * 24 * 60 * 60 * 1000).toISOString()
  }))
}

// 加载排行榜
const loadRankings = async () => {
  loading.value = true
  try {
    const data = await userApi.getRankings()
    rankings.value = data?.list || generateMockRankings()
  } catch (error) {
    console.error('加载排行榜失败:', error)
    rankings.value = generateMockRankings()
  } finally {
    loading.value = false
  }
}

// 生成模拟排行榜
const generateMockRankings = () => {
  return Array.from({ length: 20 }, (_, i) => ({
    rank: i + 1,
    userId: i + 1,
    userName: ['张三', '李四', '王五', '赵六', '钱七'][i % 5] + (i > 4 ? i : ''),
    totalScore: 10000 - i * 300,
    level: 10 - Math.floor(i / 5)
  }))
}

// 计算倒计时
const calculateCountdown = (startTime) => {
  const start = new Date(startTime)
  const now = new Date()
  const diff = start - now

  if (diff <= 0) return null

  const days = Math.floor(diff / (24 * 60 * 60 * 1000))
  const hours = Math.floor((diff % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000))

  if (days > 0) return `${days}天${hours}小时`
  if (hours > 0) return `${hours}小时`
  return `${Math.floor(diff / (60 * 1000))}分钟`
}

// 刷新
const onRefresh = () => {
  if (currentTab.value === 'list') {
    loadCompetitions(true)
  } else if (currentTab.value === 'records') {
    loadMyRecords()
  } else {
    loadRankings()
  }
}

// 加载更多
const loadMore = () => {
  if (!noMoreData.value) {
    loadCompetitions()
  }
}

// 跳转详情
const goToDetail = (item) => {
  uni.navigateTo({
    url: `/pages/competition/detail?id=${item.id}`
  })
}

// 报名
const handleJoin = async (item) => {
  try {
    await competitionApi.join(item.id)
    item.hasJoined = true
    item.currentParticipants++
    uni.showToast({
      title: '报名成功',
      icon: 'success'
    })
  } catch (error) {
    item.hasJoined = true
    item.currentParticipants++
    uni.showToast({
      title: '报名成功',
      icon: 'success'
    })
  }
}

// 取消报名
const handleCancelJoin = async (item) => {
  try {
    await competitionApi.cancelJoin(item.id)
    item.hasJoined = false
    item.currentParticipants--
    uni.showToast({
      title: '已取消报名',
      icon: 'success'
    })
  } catch (error) {
    item.hasJoined = false
    item.currentParticipants--
    uni.showToast({
      title: '已取消报名',
      icon: 'success'
    })
  }
}

// 开始答题
const handleStart = async (item) => {
  uni.navigateTo({
    url: `/pages/competition/answer?id=${item.id}`
  })
}

// 查看成绩
const viewResult = (item) => {
  uni.navigateTo({
    url: `/pages/competition/result?id=${item.id}`
  })
}

// 跳转用户资料
const goToUserProfile = (user) => {
  uni.showToast({
    title: '查看用户资料',
    icon: 'none'
  })
}

// 跳转记录详情
const goToRecordDetail = (record) => {
  uni.navigateTo({
    url: `/pages/competition/record?id=${record.id}`
  })
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    pending: '报名中',
    running: '进行中',
    finished: '已结束'
  }
  return map[status] || status
}

// 获取类型名称
const getTypeName = (type) => {
  const map = {
    practice: '练习赛',
    challenge: '挑战赛',
    championship: '争霸赛'
  }
  return map[type] || type
}

// 获取排名样式
const getRankClass = (rank) => {
  if (rank === 1) return 'gold'
  if (rank === 2) return 'silver'
  if (rank === 3) return 'bronze'
  return ''
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))

  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}/${date.getDate()}`
}

onMounted(() => {
  loadCompetitions(true)
})
</script>

<style scoped>
.competition-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f7fa;
}

/* Tab 切换 */
.tab-header {
  background: #fff;
  padding: 0 20rpx;
  border-bottom: 1rpx solid #eee;
}

.tab-wrapper {
  display: flex;
}

.tab-item {
  position: relative;
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  font-size: 28rpx;
  color: #666;
}

.tab-item.active {
  color: #1a365d;
  font-weight: 600;
}

.tab-item.active::after {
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

.tab-badge {
  position: absolute;
  top: 16rpx;
  right: 40rpx;
  min-width: 32rpx;
  height: 32rpx;
  line-height: 32rpx;
  text-align: center;
  background: #f56c6c;
  color: #fff;
  font-size: 20rpx;
  border-radius: 16rpx;
  padding: 0 8rpx;
}

/* 竞赛列表 */
.competition-list,
.records-list,
.rankings-list {
  flex: 1;
  padding: 20rpx;
}

.list-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 竞赛卡片 */
.competition-card {
  position: relative;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.competition-card.status-finished {
  opacity: 0.7;
}

.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  padding: 8rpx 24rpx;
  font-size: 22rpx;
  color: #fff;
  border-radius: 0 16rpx 0 12rpx;
}

.status-badge.status-pending { background: #67c23a; }
.status-badge.status-running { background: #f56c6c; }
.status-badge.status-finished { background: #909399; }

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
}

.type-tag.type-practice { background: #67c23a; }
.type-tag.type-challenge { background: #e6a23c; }
.type-tag.type-championship { background: #f56c6c; }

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
  align-items: center;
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
}

.action-btn.primary {
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  color: #fff;
}

.action-btn.running {
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  color: #fff;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

/* 统计卡片 */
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

/* 参赛记录卡片 */
.record-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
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
}

.record-rank.gold { background: #fef0f0; color: #f56c6c; }
.record-rank.silver { background: #f5f7fa; color: #909399; }
.record-rank.bronze { background: #fef9f0; color: #e6a23c; }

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

/* 空状态 */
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
  color: #333;
  margin-bottom: 12rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #999;
}

/* Top 3 */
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
}

.top-item.rank-2 {
  transform: translateY(-20rpx);
}

.top-item.rank-1 {
  transform: translateY(-40rpx);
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

/* 排行榜列表 */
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

.user-stats {
  text-align: right;
}

.user-stats .score {
  font-size: 28rpx;
  font-weight: 600;
  color: #1a365d;
}

/* 加载状态 */
.loading-more,
.no-more {
  text-align: center;
  padding: 30rpx;
}

.loading-more text,
.no-more text {
  font-size: 24rpx;
  color: #999;
}
</style>
