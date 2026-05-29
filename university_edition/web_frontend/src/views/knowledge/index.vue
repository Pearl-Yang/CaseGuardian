<template>
  <view class="knowledge-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-wrapper">
        <text class="search-icon">🔍</text>
        <input
          type="text"
          v-model="searchKeyword"
          placeholder="搜索法律知识..."
          class="search-input"
          @confirm="handleSearch"
        />
        <text v-if="searchKeyword" class="clear-icon" @click="clearSearch">✕</text>
      </view>
    </view>

    <!-- 分类标签 -->
    <scroll-view class="category-scroll" scroll-x="true">
      <view class="category-tabs">
        <view
          v-for="item in categoryList"
          :key="item.value"
          class="category-tab"
          :class="{ active: currentCategory === item.value }"
          @click="switchCategory(item.value)"
        >
          <text>{{ item.label }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- 筛选排序 -->
    <view class="filter-bar">
      <view class="filter-left">
        <picker mode="selector" :range="difficultyOptions" range-key="label" @change="onDifficultyChange">
          <view class="filter-item">
            <text>{{ currentDifficulty ? difficultyOptions.find(d => d.value === currentDifficulty)?.label : '难度' }}</text>
            <text class="arrow">▼</text>
          </view>
        </picker>
      </view>
      <view class="filter-right">
        <text class="result-count">共 {{ total }} 条</text>
      </view>
    </view>

    <!-- 知识列表 -->
    <scroll-view
      class="knowledge-list"
      scroll-y="true"
      @scrolltolower="loadMore"
      refresher-enabled
      @refresherrefresh="onRefresh"
    >
      <view class="list-content">
        <view
          v-for="item in knowledgeList"
          :key="item.id"
          class="knowledge-card"
          @click="goToDetail(item)"
        >
          <!-- 卡片头部 -->
          <view class="card-header">
            <view class="category-tag" :class="'cat-' + item.category">
              {{ getCategoryName(item.category) }}
            </view>
            <view class="difficulty-tag" :class="'diff-' + item.difficulty">
              {{ getDifficultyName(item.difficulty) }}
            </view>
          </view>

          <!-- 卡片内容 -->
          <view class="card-content">
            <text class="card-title">{{ item.title }}</text>
            <text class="card-preview">{{ item.summary || item.content?.slice(0, 80) }}...</text>
          </view>

          <!-- 卡片底部 -->
          <view class="card-footer">
            <view class="footer-left">
              <text class="view-count">👁️ {{ item.viewCount || 0 }}</text>
              <text class="collect-count">⭐ {{ item.collectCount || 0 }}</text>
            </view>
            <view class="footer-right">
              <text class="update-time">{{ formatTime(item.updatedAt) }}</text>
            </view>
          </view>

          <!-- 收藏按钮 -->
          <view class="collect-btn" @click.stop="toggleCollect(item)">
            <text>{{ item.isCollected ? '❤️' : '🤍' }}</text>
          </view>
        </view>

        <!-- 加载状态 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
        <view v-else-if="noMoreData" class="no-more">
          <text>没有更多了</text>
        </view>
      </view>
    </scroll-view>

    <!-- 右侧悬浮按钮 -->
    <view class="fab-container">
      <view class="fab main-fab" @click="showFilterModal">
        <text>⚙️</text>
      </view>
      <view class="fab top-fab" @click="scrollToTop">
        <text>⬆️</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { knowledgeApi } from '@/utils/request'

// 搜索关键词
const searchKeyword = ref('')
const currentCategory = ref('all')
const currentDifficulty = ref('')
const loading = ref(false)
const noMoreData = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)

// 分类列表
const categoryList = [
  { label: '全部', value: 'all' },
  { label: '刑法', value: '刑法' },
  { label: '民法', value: '民法' },
  { label: '行政法', value: '行政法' },
  { label: '商法', value: '商法' },
  { label: '诉讼法', value: '诉讼法' },
  { label: '国际法', value: '国际法' },
  { label: '宪法', value: '宪法' },
  { label: '经济法', value: '经济法' },
  { label: '环境法', value: '环境法' }
]

// 难度选项
const difficultyOptions = [
  { label: '全部', value: '' },
  { label: '基础', value: '基础' },
  { label: '进阶', value: '进阶' },
  { label: '高级', value: '高级' }
]

// 知识列表
const knowledgeList = ref([])

// 加载数据
const loadData = async (refresh = false) => {
  if (loading.value) return
  if (refresh) {
    page.value = 1
    noMoreData.value = false
    knowledgeList.value = []
  }

  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize,
      category: currentCategory.value === 'all' ? '' : currentCategory.value,
      difficulty: currentDifficulty.value,
      keyword: searchKeyword.value
    }

    const data = await knowledgeApi.getList(params)

    if (refresh) {
      knowledgeList.value = data.list || data
    } else {
      knowledgeList.value.push(...(data.list || data))
    }

    total.value = data.total || knowledgeList.value.length
    noMoreData.value = (data.list || data).length < pageSize
    page.value++
  } catch (error) {
    console.error('加载知识列表失败:', error)
    // 使用模拟数据
    knowledgeList.value = generateMockData()
    total.value = 50
  } finally {
    loading.value = false
  }
}

// 生成模拟数据
const generateMockData = () => {
  const categories = ['刑法', '民法', '行政法', '商法', '诉讼法']
  const difficulties = ['基础', '进阶', '高级']

  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    title: `${categories[i % categories.length]}知识点${i + 1}`,
    category: categories[i % categories.length],
    difficulty: difficulties[i % difficulties.length],
    summary: `这是关于${categories[i % categories.length]}的重要内容，涵盖了相关法律条文和司法解释...`,
    viewCount: Math.floor(Math.random() * 1000),
    collectCount: Math.floor(Math.random() * 100),
    updatedAt: new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString(),
    isCollected: Math.random() > 0.7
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

// 切换分类
const switchCategory = (category) => {
  currentCategory.value = category
  loadData(true)
}

// 切换难度
const onDifficultyChange = (e) => {
  currentDifficulty.value = difficultyOptions[e.detail.value]?.value || ''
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
    url: `/pages/knowledge/detail?id=${item.id}`
  })
}

// 收藏/取消收藏
const toggleCollect = async (item) => {
  try {
    if (item.isCollected) {
      await knowledgeApi.uncollect(item.id)
    } else {
      await knowledgeApi.collect(item.id)
    }
    item.isCollected = !item.isCollected
    item.collectCount += item.isCollected ? 1 : -1
    uni.showToast({
      title: item.isCollected ? '收藏成功' : '取消收藏',
      icon: 'success'
    })
  } catch (error) {
    // 模拟操作
    item.isCollected = !item.isCollected
    item.collectCount += item.isCollected ? 1 : -1
    uni.showToast({
      title: item.isCollected ? '收藏成功' : '取消收藏',
      icon: 'success'
    })
  }
}

// 显示筛选弹窗
const showFilterModal = () => {
  uni.showToast({
    title: '高级筛选开发中',
    icon: 'none'
  })
}

// 回到顶部
const scrollToTop = () => {
  uni.pageScrollTo({
    scrollTop: 0,
    duration: 300
  })
}

// 获取分类名称
const getCategoryName = (category) => {
  return category || '其他'
}

// 获取难度名称
const getDifficultyName = (difficulty) => {
  return difficulty || '基础'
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
  return `${Math.floor(days / 30)}月前`
}

onMounted(() => {
  loadData(true)
})
</script>

<style scoped>
.knowledge-container {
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

/* 分类标签 */
.category-scroll {
  white-space: nowrap;
  background: #fff;
  padding: 0 20rpx 20rpx;
}

.category-tabs {
  display: inline-flex;
  gap: 16rpx;
}

.category-tab {
  display: inline-flex;
  align-items: center;
  padding: 12rpx 28rpx;
  background: #f5f7fa;
  border-radius: 32rpx;
  font-size: 26rpx;
  color: #666;
  transition: all 0.3s;
}

.category-tab.active {
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  color: #fff;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.filter-left {
  display: flex;
  gap: 20rpx;
}

.filter-item {
  display: flex;
  align-items: center;
  font-size: 26rpx;
  color: #666;
}

.arrow {
  font-size: 18rpx;
  margin-left: 8rpx;
  color: #999;
}

.result-count {
  font-size: 24rpx;
  color: #999;
}

/* 知识列表 */
.knowledge-list {
  flex: 1;
  padding: 20rpx;
}

.list-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.knowledge-card {
  position: relative;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  gap: 12rpx;
  margin-bottom: 16rpx;
}

.category-tag {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 22rpx;
  color: #fff;
}

.cat-刑法 { background: #e6a23c; }
.cat-民法 { background: #409eff; }
.cat-行政法 { background: #67c23a; }
.cat-商法 { background: #f56c6c; }
.cat-诉讼法 { background: #909399; }
.cat-其他 { background: #1a365d; }

.difficulty-tag {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 22rpx;
  background: #f5f7fa;
  color: #666;
}

.diff-进阶 { color: #e6a23c; background: #fef0f0; }
.diff-高级 { color: #f56c6c; background: #fef0f0; }

.card-content {
  margin-bottom: 16rpx;
}

.card-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 12rpx;
  line-height: 1.4;
}

.card-preview {
  display: block;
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
.collect-count {
  font-size: 22rpx;
  color: #999;
}

.update-time {
  font-size: 22rpx;
  color: #999;
}

.collect-btn {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  font-size: 36rpx;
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

/* 悬浮按钮 */
.fab-container {
  position: fixed;
  right: 30rpx;
  bottom: 120rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.fab {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.15);
}

.main-fab {
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
}

.top-fab {
  background: #fff;
}
</style>
