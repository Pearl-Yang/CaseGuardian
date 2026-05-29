<template>
  <view class="page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <input 
        class="search-input" 
        placeholder="搜索案例..."
        value="{{ searchKeyword }}"
        bindinput="onSearchInput"
      />
      <view class="search-btn" bindtap="onSearch">
        <text>搜索</text>
      </view>
    </view>

    <!-- 筛选条件 -->
    <view class="filter-section">
      <picker mode="selector" range="{{ caseTypes }}" bindchange="onCaseTypeChange">
        <view class="filter-item">
          <text>{{ currentCaseType || '案件类型' }}</text>
          <text class="arrow">▼</text>
        </view>
      </picker>
      <picker mode="selector" range="{{ caseYears }}" bindchange="onYearChange">
        <view class="filter-item">
          <text>{{ currentYear || '年份' }}</text>
          <text class="arrow">▼</text>
        </view>
      </picker>
      <view class="filter-item" bindtap="onShowMore">
        <text>更多筛选</text>
      </view>
    </view>

    <!-- 案例列表 -->
    <scroll-view 
      class="case-list"
      scroll-y="true"
      bindscrolltolower="onLoadMore"
    >
      <view 
        class="case-card"
        wx:for="{{ caseList }}"
        wx:key="id"
        bindtap="goToDetail"
        data-id="{{ item.id }}"
      >
        <view class="case-header">
          <view class="case-type {{ item.caseType }}">
            <text>{{ getCaseTypeName(item.caseType) }}</text>
          </view>
          <text class="case-year">{{ item.year }}</text>
        </view>

        <view class="case-title">
          <text>{{ item.title }}</text>
        </view>

        <view class="case-summary">
          <text>{{ item.summary }}</text>
        </view>

        <view class="case-footer">
          <view class="case-tags">
            <text class="tag" wx:for="{{ item.tags }}" wx:key="index">{{ item }}</text>
          </view>
          <view class="case-stats">
            <text class="stat-item">👁 {{ item.viewCount }}</text>
            <text class="stat-item">⭐ {{ item.favoriteCount }}</text>
          </view>
        </view>
      </view>

      <view class="loading-more" wx:if="{{ loading }}">
        <text>加载中...</text>
      </view>
      <view class="no-more" wx:if="{{ noMoreData }}">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchKeyword: '',
      currentCaseType: '',
      currentYear: '',
      loading: false,
      noMoreData: false,
      page: 1,
      pageSize: 10,
      caseTypes: ['全部', '刑事', '民事', '行政', '商事'],
      caseYears: ['全部', '2026', '2025', '2024', '2023'],
      caseList: []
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

    onCaseTypeChange(e) {
      const index = e.detail.value
      this.currentCaseType = index === 0 ? '' : this.caseTypes[index]
      this.loadData(true)
    },

    onYearChange(e) {
      const index = e.detail.value
      this.currentYear = index === 0 ? '' : this.caseYears[index]
      this.loadData(true)
    },

    onShowMore() {
      uni.showToast({ title: '更多筛选开发中', icon: 'none' })
    },

    loadData(refresh = false) {
      if (this.loading) return
      if (refresh) {
        this.page = 1
        this.noMoreData = false
        this.caseList = []
      }

      this.loading = true

      setTimeout(() => {
        const newData = this.generateMockData()
        if (refresh) {
          this.caseList = newData
        } else {
          this.caseList = [...this.caseList, ...newData]
        }
        this.noMoreData = newData.length < this.pageSize
        this.page++
        this.loading = false
      }, 500)
    },

    generateMockData() {
      const types = ['刑事', '民事', '行政', '商事']
      const tagOptions = ['盗窃', '诈骗', '合同纠纷', '侵权', '劳动争议', '交通事故']
      const count = this.page === 1 ? 5 : this.pageSize

      return Array.from({ length: count }, (_, i) => {
        const type = types[Math.floor(Math.random() * types.length)]
        return {
          id: (this.page - 1) * this.pageSize + i + 1,
          title: `${type}案例：XXX案`,
          caseType: type === '刑事' ? 'criminal' : type === '民事' ? 'civil' : 'administrative',
          year: String(2026 - Math.floor(Math.random() * 3)),
          summary: `本案涉及${type}纠纷，经法院审理后作出判决...`,
          tags: tagOptions.slice(0, Math.floor(Math.random() * 3) + 1),
          viewCount: Math.floor(Math.random() * 1000),
          favoriteCount: Math.floor(Math.random() * 100)
        }
      })
    },

    onLoadMore() {
      if (!this.noMoreData && !this.loading) {
        this.loadData()
      }
    },

    goToDetail(e) {
      uni.showToast({ title: '案例详情开发中', icon: 'none' })
    },

    getCaseTypeName(type) {
      const map = { criminal: '刑事', civil: '民事', administrative: '行政' }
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

.filter-section {
  display: flex;
  padding: 20rpx 30rpx;
  background: #fff;
  gap: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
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

.case-list {
  height: calc(100vh - 300rpx);
  padding: 20rpx 30rpx;
}

.case-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.case-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.case-type {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #fff;
  
  &.criminal { background: #f56c6c; }
  &.civil { background: #409eff; }
  &.administrative { background: #e6a23c; }
}

.case-year {
  font-size: 26rpx;
  color: #909399;
}

.case-title {
  margin-bottom: 16rpx;
  
  text {
    font-size: 32rpx;
    font-weight: 600;
    color: #303133;
    line-height: 1.4;
  }
}

.case-summary {
  margin-bottom: 20rpx;
  
  text {
    font-size: 26rpx;
    color: #606266;
    line-height: 1.6;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
}

.case-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
  border-top: 1rpx solid #f5f5f5;
}

.case-tags {
  display: flex;
  gap: 12rpx;
  
  .tag {
    padding: 6rpx 16rpx;
    background: #f5f7fa;
    border-radius: 4rpx;
    font-size: 22rpx;
    color: #909399;
  }
}

.case-stats {
  display: flex;
  gap: 20rpx;
  
  .stat-item {
    font-size: 24rpx;
    color: #909399;
  }
}

.loading-more, .no-more {
  text-align: center;
  padding: 30rpx;
  
  text {
    font-size: 26rpx;
    color: #909399;
  }
}
</style>
