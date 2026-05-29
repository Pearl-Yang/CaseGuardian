<template>
  <view class="page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <input 
        class="search-input" 
        placeholder="搜索法律知识..."
        value="{{ searchKeyword }}"
        bindinput="onSearchInput"
        bindconfirm="onSearch"
      />
      <view class="search-btn" bindtap="onSearch">
        <text>搜索</text>
      </view>
    </view>

    <!-- 分类标签 -->
    <scroll-view class="category-scroll" scroll-x="true">
      <view class="category-list">
        <view 
          class="category-item {{ currentCategory === item.value ? 'active' : '' }}"
          wx:for="{{ categories }}"
          wx:key="value"
          bindtap="onCategoryChange"
          data-value="{{ item.value }}"
        >
          <text>{{ item.label }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- 筛选排序 -->
    <view class="filter-bar">
      <picker mode="selector" range="{{ difficulties }}" bindchange="onDifficultyChange">
        <view class="filter-item">
          <text>{{ currentDifficulty || '难度' }}</text>
          <text class="arrow">▼</text>
        </view>
      </picker>
      <text class="result-count">共 {{ total }} 条</text>
    </view>

    <!-- 知识列表 -->
    <scroll-view 
      class="knowledge-list"
      scroll-y="true"
      bindscrolltolower="onLoadMore"
    >
      <view 
        class="knowledge-card"
        wx:for="{{ knowledgeList }}"
        wx:key="id"
        bindtap="goToDetail"
        data-id="{{ item.id }}"
      >
        <view class="card-header">
          <view class="tag {{ getCategoryTagClass(item.category) }}">
            <text>{{ item.category }}</text>
          </view>
          <view class="tag difficulty {{ getDifficultyTagClass(item.difficulty) }}">
            <text>{{ item.difficulty }}</text>
          </view>
        </view>

        <view class="card-content">
          <text class="card-title">{{ item.title }}</text>
          <text class="card-preview">{{ item.summary }}</text>
        </view>

        <view class="card-footer">
          <view class="footer-left">
            <view class="stat-item">
              <text class="icon">👁</text>
              <text>{{ item.viewCount }}</text>
            </view>
            <view class="stat-item">
              <text class="icon">⭐</text>
              <text>{{ item.collectCount }}</text>
            </view>
          </view>
          <view 
            class="collect-btn {{ item.isCollected ? 'active' : '' }}"
            bindtap="onToggleCollect"
            data-id="{{ item.id }}"
          >
            <text>{{ item.isCollected ? '已收藏' : '收藏' }}</text>
          </view>
        </view>
      </view>

      <view class="loading-more" wx:if="{{ loading }}">
        <text>加载中...</text>
      </view>
      <view class="no-more" wx:if="{{ noMoreData }}">
        <text>没有更多了</text>
      </view>
      <view class="empty-state" wx:if="{{ knowledgeList.length === 0 && !loading }}">
        <text class="empty-icon">📚</text>
        <text class="empty-text">暂无数据</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      currentCategory: 'all',
      currentDifficulty: '',
      loading: false,
      noMoreData: false,
      page: 1,
      pageSize: 10,
      total: 50,
      categories: [
        { label: '全部', value: 'all' },
        { label: '刑法', value: '刑法' },
        { label: '民法', value: '民法' },
        { label: '行政法', value: '行政法' },
        { label: '商法', value: '商法' },
        { label: '诉讼法', value: '诉讼法' },
        { label: '宪法', value: '宪法' },
        { label: '经济法', value: '经济法' }
      ],
      difficulties: ['全部', '基础', '进阶', '高级'],
      knowledgeList: []
    }
  },

  onLoad() {
    this.loadData(true)
  },

  methods: {
    onSearchInput(e) {
      this.searchKeyword = e.detail.value
    },

    onSearch() {
      this.loadData(true)
    },

    onCategoryChange(e) {
      this.currentCategory = e.currentTarget.dataset.value
      this.loadData(true)
    },

    onDifficultyChange(e) {
      const index = e.detail.value
      this.currentDifficulty = index === 0 ? '' : this.difficulties[index]
      this.loadData(true)
    },

    loadData(refresh = false) {
      if (this.loading) return
      if (refresh) {
        this.page = 1
        this.noMoreData = false
        this.knowledgeList = []
      }

      this.loading = true

      setTimeout(() => {
        const newData = this.generateMockData()
        if (refresh) {
          this.knowledgeList = newData
        } else {
          this.knowledgeList = [...this.knowledgeList, ...newData]
        }
        this.noMoreData = newData.length < this.pageSize
        this.page++
        this.loading = false
      }, 500)
    },

    generateMockData() {
      const categories = ['刑法', '民法', '行政法', '商法', '诉讼法']
      const difficulties = ['基础', '进阶', '高级']
      const count = this.page === 1 ? 6 : this.pageSize

      return Array.from({ length: count }, (_, i) => ({
        id: (this.page - 1) * this.pageSize + i + 1,
        title: `${categories[i % categories.length]}知识点 ${(this.page - 1) * this.pageSize + i + 1}`,
        category: categories[i % categories.length],
        difficulty: difficulties[i % difficulties.length],
        summary: `这是关于${categories[i % categories.length]}的重要内容，涵盖了相关法律条文和司法解释...`,
        viewCount: Math.floor(Math.random() * 1000),
        collectCount: Math.floor(Math.random() * 100),
        isCollected: Math.random() > 0.7
      }))
    },

    onLoadMore() {
      if (!this.noMoreData && !this.loading) {
        this.loadData()
      }
    },

    goToDetail(e) {
      uni.showToast({ title: '知识详情开发中', icon: 'none' })
    },

    onToggleCollect(e) {
      const id = e.currentTarget.dataset.id
      const item = this.knowledgeList.find(k => k.id === id)
      if (item) {
        item.isCollected = !item.isCollected
        item.collectCount += item.isCollected ? 1 : -1
        uni.showToast({
          title: item.isCollected ? '收藏成功' : '取消收藏',
          icon: 'success'
        })
      }
    },

    getCategoryTagClass(category) {
      const map = {
        '刑法': 'danger',
        '民法': 'primary',
        '行政法': 'success',
        '商法': 'warning',
        '诉讼法': 'info'
      }
      return map[category] || ''
    },

    getDifficultyTagClass(difficulty) {
      const map = {
        '基础': 'info',
        '进阶': 'warning',
        '高级': 'danger'
      }
      return map[difficulty] || ''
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

/* 搜索栏 */
.search-bar {
  display: flex;
  padding: 20rpx 30rpx;
  background: #fff;
}

.search-input {
  flex: 1;
  height: 72rpx;
  background: #f5f7fa;
  border-radius: 36rpx;
  padding: 0 30rpx;
  font-size: 28rpx;
}

.search-btn {
  width: 120rpx;
  height: 72rpx;
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 20rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
  }
}

/* 分类标签 */
.category-scroll {
  white-space: nowrap;
  padding: 20rpx 0;
}

.category-list {
  display: inline-flex;
  padding: 0 20rpx;
}

.category-item {
  display: inline-block;
  padding: 16rpx 32rpx;
  margin: 0 10rpx;
  background: #fff;
  border-radius: 32rpx;
  font-size: 28rpx;
  color: #666;
  
  &.active {
    background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
    color: #fff;
  }
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background: #fff;
  margin-bottom: 20rpx;
}

.filter-item {
  display: flex;
  align-items: center;
  padding: 12rpx 24rpx;
  background: #f5f7fa;
  border-radius: 8rpx;
  
  text {
    font-size: 26rpx;
    color: #666;
  }
  
  .arrow {
    margin-left: 8rpx;
    font-size: 20rpx;
  }
}

.result-count {
  font-size: 26rpx;
  color: #909399;
}

/* 知识列表 */
.knowledge-list {
  height: calc(100vh - 400rpx);
  padding: 0 30rpx;
}

.knowledge-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.tag {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  
  &.danger { background: #fef0f0; color: #f56c6c; }
  &.primary { background: #e6f7ff; color: #1890ff; }
  &.success { background: #f6ffed; color: #52c41a; }
  &.warning { background: #fffbe6; color: #faad14; }
  &.info { background: #f5f7fa; color: #909399; }
}

.card-content {
  margin-bottom: 20rpx;
}

.card-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12rpx;
  line-height: 1.4;
}

.card-preview {
  display: block;
  font-size: 26rpx;
  color: #606266;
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
  padding-top: 20rpx;
  border-top: 1rpx solid #f5f5f5;
}

.footer-left {
  display: flex;
  gap: 30rpx;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  
  .icon {
    font-size: 24rpx;
  }
  
  text {
    font-size: 24rpx;
    color: #909399;
  }
}

.collect-btn {
  padding: 12rpx 24rpx;
  background: #f5f7fa;
  border-radius: 8rpx;
  
  text {
    font-size: 24rpx;
    color: #666;
  }
  
  &.active {
    background: #fffbe6;
    
    text {
      color: #faad14;
    }
  }
}

/* 加载状态 */
.loading-more,
.no-more {
  text-align: center;
  padding: 30rpx;
  
  text {
    font-size: 26rpx;
    color: #909399;
  }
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
  color: #909399;
}
</style>
