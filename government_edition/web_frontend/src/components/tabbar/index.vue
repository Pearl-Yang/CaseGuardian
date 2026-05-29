<template>
  <view class="custom-tabbar">
    <view
      v-for="(item, index) in tabList"
      :key="index"
      class="tabbar-item"
      :class="{ active: currentIndex === index }"
      @click="switchTab(item, index)"
    >
      <view class="icon-wrapper">
        <!-- 根据类型显示不同图标 -->
        <text class="icon-text" :class="'icon-' + item.type">
          {{ getIcon(item.type, currentIndex === index) }}
        </text>
        <!-- 徽章 -->
        <view v-if="item.badge && item.badge > 0" class="badge">
          {{ item.badge > 99 ? '99+' : item.badge }}
        </view>
      </view>
      <text class="tabbar-text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const props = defineProps({
  current: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['change'])

// 当前选中的索引
const currentIndex = computed(() => props.current)

// Tab列表
const tabList = ref([
  { type: 'home', text: '首页', path: '/pages/dashboard/index' },
  { type: 'knowledge', text: '知识', path: '/pages/knowledge/index' },
  { type: 'case', text: '案例', path: '/pages/case-library/index' },
  { type: 'competition', text: '竞赛', path: '/pages/competition/index' },
  { type: 'profile', text: '我的', path: '/pages/profile/index' }
])

// 获取图标
const getIcon = (type, isActive) => {
  const icons = {
    home: isActive ? '🏠' : '🏡',
    knowledge: isActive ? '📚' : '📖',
    case: isActive ? '⚖️' : '📋',
    competition: isActive ? '🏆' : '🎯',
    profile: isActive ? '👤' : '👥'
  }
  return icons[type] || '📌'
}

// 切换Tab
const switchTab = (item, index) => {
  if (currentIndex.value === index) return
  emit('change', index)
  
  uni.switchTab({
    url: item.path,
    fail: () => {
      // 如果switchTab失败，尝试navigateTo
      uni.navigateTo({
        url: item.path
      })
    }
  })
}
</script>

<style scoped>
.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding-bottom: env(safe-area-inset-bottom);
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  z-index: 999;
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  padding: 10rpx 0;
}

.icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-text {
  font-size: 44rpx;
  line-height: 1;
}

.tabbar-text {
  font-size: 22rpx;
  margin-top: 6rpx;
  color: #999999;
}

.tabbar-item.active .tabbar-text {
  color: #1a365d;
  font-weight: 600;
}

.badge {
  position: absolute;
  top: -8rpx;
  right: -16rpx;
  min-width: 32rpx;
  height: 32rpx;
  line-height: 32rpx;
  text-align: center;
  background: #f56c6c;
  color: #ffffff;
  font-size: 18rpx;
  border-radius: 16rpx;
  padding: 0 6rpx;
}
</style>
