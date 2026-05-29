<template>
  <view class="case-library-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-wrapper">
        <text class="search-icon">🔍</text>
        <input
          type="text"
          v-model="searchKeyword"
          placeholder="搜索案例名称、罪名..."
          class="search-input"
          @confirm="handleSearch"
        />
        <text v-if="searchKeyword" class="clear-icon" @click="clearSearch">✕</text>
      </view>
    </view>

    <!-- 筛选标签 -->
    <view class="filter-section">
      <scroll-view class="filter-scroll" scroll-x="true">
        <view class="filter-tags">
          <view
            v-for="item in caseTypeList"
            :key="item.value"
            class="filter-tag"
            :class="{ active: currentType === item.value }"
            @click="switchType(item.value)"
          >
            <text>{{ item.label }}</text>
          </view>
        </view>
      </scroll-view>

      <view class="filter-actions">
        <picker mode="selector" :range="courtLevelOptions" range-key="label" @change="onCourtLevelChange">
          <view class="action-btn">
            <text>{{ currentCourtLevel || '法院级别' }}</text>
            <text class="arrow">▼</text>
          </view>
        </picker>
        <picker mode="selector" :range="difficultyOptions" range-key="label" @change="onDifficultyChange">
          <view class="action-btn">
            <text>{{ currentDifficulty || '难度' }}</text>
            <text class="arrow">▼</text>
          </view>
        </picker>
      </view>
    </view>

    <!-- 排序和统计 -->
    <view class="sort-bar">
      <view class="sort-left">
        <text class="result-count">共 {{ total }} 个案例</text>
      </view>
      <view class="sort-right">
        <text
          class="sort-btn"
          :class="{ active: sortBy === 'default' }"
          @click="changeSort('default')"
        >默认</text>
        <text
          class="sort-btn"
          :class="{ active: sortBy === 'hot' }"
          @click="changeSort('hot')"
        >热度</text>
        <text
          class="sort-btn"
          :class="{ active: sortBy === 'new' }"
          @click="changeSort('new')"
        >最新</text>
      </view>
    </view>

    <!-- 案例列表 -->
    <scroll-view
      class="case-list"
      scroll-y="true"
      @scrolltolower="loadMore"
      refresher-enabled
      @refresherrefresh="onRefresh"
    >
      <view class="list-content">
        <view
          v-for="item in caseList"
          :key="item.id"
          class="case-card"
          @click="goToDetail(item)"
        >
          <!-- 卡片头部 -->
          <view class="card-header">
            <view class="case-type-tag" :class="'type-' + item.caseType">
              {{ getCaseTypeName(item.caseType) }}
            </view>
            <view class="difficulty-badge">
              <text class="difficulty-text">难度</text>
              <view class="difficulty-stars">
                <text v-for="n in 5" :key="n" :class="{ filled: n <= item.difficulty }">★</text>
              </view>
            </view>
          </view>

          <!-- 案件名称 -->
          <view class="case-title">
            <text class="title-text">{{ item.caseName }}</text>
            <text v-if="item.caseNo" class="case-no">{{ item.caseNo }}</text>
          </view>

          <!-- 案件摘要 -->
          <view class="case-summary">
            <view class="summary-item">
              <text class="label">罪名:</text>
              <text class="value">{{ item.crimeType }}</text>
            </view>
            <view class="summary-item">
              <text class="label">审理法院:</text>
              <text class="value">{{ item.court || '待定' }}</text>
            </view>
          </view>

          <!-- 案件详情 -->
          <view class="case-facts">
            <text>{{ item.facts || '案件事实描述...' }}</text>
          </view>

          <!-- 卡片底部 -->
          <view class="card-footer">
            <view class="footer-left">
              <text class="view-count">👁️ {{ item.viewCount || 0 }}</text>
              <text class="discuss-count">💬 {{ item.discussCount || 0 }}</text>
            </view>
            <view class="footer-right">
              <text class="update-time">{{ formatTime(item.createdAt) }}</text>
            </view>
          </view>

          <!-- AI分析标签 -->
          <view v-if="item.hasAIAnalysis" class="ai-badge">
            <text>🤖 AI分析</text>
          </view>

          <!-- 操作按钮 -->
          <view class="action-buttons">
            <view class="action-btn" @click.stop="toggleCollect(item)">
              <text>{{ item.isCollected ? '❤️ 已收藏' : '🤍 收藏' }}</text>
            </view>
            <view class="action-btn primary" @click.stop="analyzeCase(item)">
              <text>🤖 AI分析</text>
            </view>
          </view>
        </view>

        <!-- 加载状态 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
        <view v-else-if="noMoreData" class="no-more">
          <text>没有更多案例了</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { caseLibraryApi } from '@/utils/request'

// 搜索关键词
const searchKeyword = ref('')
const currentType = ref('all')
const currentCourtLevel = ref('')
const currentDifficulty = ref('')
const sortBy = ref('default')
const loading = ref(false)
const noMoreData = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)

// 案件类型列表
const caseTypeList = [
  { label: '全部', value: 'all' },
  { label: '刑事', value: '刑事' },
  { label: '民事', value: '民事' },
  { label: '行政', value: '行政' },
  { label: '执行', value: '执行' }
]

// 法院级别选项
const courtLevelOptions = [
  { label: '全部', value: '' },
  { label: '基层法院', value: '基层' },
  { label: '中级人民法院', value: '中级' },
  { label: '高级人民法院', value: '高级' },
  { label: '最高人民法院', value: '最高' }
]

// 难度选项
const difficultyOptions = [
  { label: '全部', value: '' },
  { label: '1星', value: '1' },
  { label: '2星', value: '2' },
  { label: '3星', value: '3' },
  { label: '4星', value: '4' },
  { label: '5星', value: '5' }
]

// 案例列表
const caseList = ref([])

// 加载数据
const loadData = async (refresh = false) => {
  if (loading.value) return
  if (refresh) {
    page.value = 1
    noMoreData.value = false
    caseList.value = []
  }

  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize,
      type: currentType.value === 'all' ? '' : currentType.value,
      courtLevel: currentCourtLevel.value,
      difficulty: currentDifficulty.value,
      keyword: searchKeyword.value,
      sort: sortBy.value
    }

    const data = await caseLibraryApi.getList(params)

    if (refresh) {
      caseList.value = data.list || data
    } else {
      caseList.value.push(...(data.list || data))
    }

    total.value = data.total || caseList.value.length
    noMoreData.value = (data.list || data).length < pageSize
    page.value++
  } catch (error) {
    console.error('加载案例列表失败:', error)
    caseList.value = generateMockData()
    total.value = 50
  } finally {
    loading.value = false
  }
}

// 生成模拟数据
const generateMockData = () => {
  const caseTypes = ['刑事', '民事', '行政']
  const crimes = ['盗窃罪', '诈骗罪', '故意伤害罪', '合同纠纷', '侵权责任', '行政诉讼']
  const courts = ['北京市第一中级人民法院', '上海市高级人民法院', '广东省广州市中级人民法院']

  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    caseName: `案件${i + 1}: ${crimes[i % crimes.length]}案`,
    caseType: caseTypes[i % caseTypes.length],
    caseNo: `[2025]${String(i + 1).padStart(4, '0')}号`,
    crimeType: crimes[i % crimes.length],
    court: courts[i % courts.length],
    difficulty: (i % 5) + 1,
    facts: `被告人因${crimes[i % crimes.length]}被依法追究刑事责任。本案涉及重要的法律问题...`,
    viewCount: Math.floor(Math.random() * 500),
    discussCount: Math.floor(Math.random() * 50),
    createdAt: new Date(Date.now() - Math.random() * 60 * 24 * 60 * 60 * 1000).toISOString(),
    hasAIAnalysis: Math.random() > 0.5,
    isCollected: Math.random() > 0.8
  }))
}

// 搜索
const handleSearch = () => {
  loadData(true)
}

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  loadData(true)
}

// 切换案件类型
const switchType = (type) => {
  currentType.value = type
  loadData(true)
}

// 切换法院级别
const onCourtLevelChange = (e) => {
  currentCourtLevel.value = courtLevelOptions[e.detail.value]?.value || ''
  loadData(true)
}

// 切换难度
const onDifficultyChange = (e) => {
  currentDifficulty.value = difficultyOptions[e.detail.value]?.value || ''
  loadData(true)
}

// 切换排序
const changeSort = (sort) => {
  sortBy.value = sort
  loadData(true)
}

// 下拉刷新
const onRefresh = () => {
  loadData(true)
}

// 加载更多
const loadMore = () => {
  if (!noMoreData.value) {
    loadData()
  }
}

// 跳转详情
const goToDetail = (item) => {
  uni.navigateTo({
    url: `/pages/case-library/detail?id=${item.id}`
  })
}

// 收藏/取消收藏
const toggleCollect = async (item) => {
  try {
    if (item.isCollected) {
      await caseLibraryApi.uncollect(item.id)
    } else {
      await caseLibraryApi.collect(item.id)
    }
    item.isCollected = !item.isCollected
  } catch (error) {
    item.isCollected = !item.isCollected
  }
  uni.showToast({
    title: item.isCollected ? '收藏成功' : '取消收藏',
    icon: 'success'
  })
}

// AI分析
const analyzeCase = async (item) => {
  uni.navigateTo({
    url: `/pages/case-library/analyze?id=${item.id}`
  })
}

// 获取案件类型名称
const getCaseTypeName = (type) => {
  return type || '其他'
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
  if (days < 30) return `${Math.floor(days / 7)}周前`
  if (days < 365) return `${Math.floor(days / 30)}月前`
  return `${Math.floor(days / 365)}年前`
}

onMounted(() => {
  loadData(true)
})
</script>

<style scoped>
.case-library-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f7fa;
}

/* 搜索栏 */
.search-bar {
  padding: 20rpx 30rpx;
  background: #fff;
}

.search-wrapper {
  display: flex;
  align-items: center;
  background: #f5f7fa;
  border-radius: 44rpx;
  padding: 0 30rpx;
  height: 72rpx;
}

.search-icon {
  font-size: 28rpx;
  margin-right: 16rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
}

.clear-icon {
  font-size: 24rpx;
  color: #999;
  padding: 10rpx;
}

/* 筛选区域 */
.filter-section {
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.filter-scroll {
  white-space: nowrap;
  padding: 20rpx 20rpx 0;
}

.filter-tags {
  display: inline-flex;
  gap: 16rpx;
}

.filter-tag {
  display: inline-flex;
  align-items: center;
  padding: 12rpx 28rpx;
  background: #f5f7fa;
  border-radius: 32rpx;
  font-size: 26rpx;
  color: #666;
  transition: all 0.3s;
}

.filter-tag.active {
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  color: #fff;
}

.filter-actions {
  display: flex;
  padding: 16rpx 20rpx 20rpx;
  gap: 20rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  padding: 10rpx 20rpx;
  background: #f5f7fa;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #666;
}

.arrow {
  font-size: 18rpx;
  margin-left: 8rpx;
  color: #999;
}

/* 排序栏 */
.sort-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 30rpx;
  background: #fff;
}

.result-count {
  font-size: 24rpx;
  color: #999;
}

.sort-right {
  display: flex;
  gap: 20rpx;
}

.sort-btn {
  font-size: 24rpx;
  color: #999;
  padding: 8rpx 16rpx;
}

.sort-btn.active {
  color: #f56c6c;
  font-weight: 600;
}

/* 案例列表 */
.case-list {
  flex: 1;
  padding: 20rpx;
}

.list-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.case-card {
  position: relative;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.case-type-tag {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #fff;
}

.type-刑事 { background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%); }
.type-民事 { background: linear-gradient(135deg, #409eff 0%, #67c23a 100%); }
.type-行政 { background: linear-gradient(135deg, #909399 0%, #1a365d 100%); }
.type-其他 { background: #666; }

.difficulty-badge {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.difficulty-text {
  font-size: 22rpx;
  color: #999;
}

.difficulty-stars {
  color: #e6a23c;
  font-size: 20rpx;
}

.difficulty-stars text:not(.filled) {
  color: #ddd;
}

.case-title {
  margin-bottom: 16rpx;
}

.title-text {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.case-no {
  font-size: 24rpx;
  color: #999;
}

.case-summary {
  display: flex;
  gap: 30rpx;
  margin-bottom: 16rpx;
  padding: 16rpx;
  background: #f9fafc;
  border-radius: 8rpx;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.label {
  font-size: 24rpx;
  color: #999;
}

.value {
  font-size: 24rpx;
  color: #333;
  font-weight: 500;
}

.case-facts {
  margin-bottom: 16rpx;
}

.case-facts text {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-left {
  display: flex;
  gap: 20rpx;
}

.view-count,
.discuss-count {
  font-size: 22rpx;
  color: #999;
}

.update-time {
  font-size: 22rpx;
  color: #999;
}

.ai-badge {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  padding: 6rpx 16rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #fff;
}

.action-buttons {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #eee;
}

.action-btn {
  flex: 1;
  text-align: center;
  padding: 16rpx;
  background: #f5f7fa;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #666;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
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
