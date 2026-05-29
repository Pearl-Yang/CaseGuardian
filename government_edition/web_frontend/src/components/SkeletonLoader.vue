<template>
  <div v-if="show" class="skeleton-wrapper" :class="{ absolute: absolute }">
    <!-- 骨架屏动画 -->
    <div v-if="type === 'card'" class="skeleton-card">
      <div class="skeleton-header">
        <el-skeleton-item variant="text" style="width: 60%; height: 20px;" />
        <el-skeleton-item variant="button" style="width: 80px; height: 24px;" />
      </div>
      <div class="skeleton-body">
        <div class="skeleton-row" v-for="i in rows" :key="i">
          <el-skeleton-item variant="text" style="width: 30%; height: 16px;" />
          <el-skeleton-item variant="text" style="width: 50%; height: 16px;" />
          <el-skeleton-item variant="text" style="width: 20%; height: 16px;" />
        </div>
      </div>
    </div>

    <!-- 表单骨架屏 -->
    <div v-else-if="type === 'form'" class="skeleton-form">
      <div class="skeleton-field" v-for="i in rows" :key="i">
        <el-skeleton-item variant="text" style="width: 80px; height: 16px;" />
        <el-skeleton-item variant="input" style="width: 100%; height: 36px;" />
      </div>
    </div>

    <!-- 详情骨架屏 -->
    <div v-else-if="type === 'detail'" class="skeleton-detail">
      <div class="skeleton-header">
        <el-skeleton-item variant="circle" style="width: 80px; height: 80px;" />
        <div class="skeleton-header-info">
          <el-skeleton-item variant="text" style="width: 200px; height: 24px;" />
          <el-skeleton-item variant="text" style="width: 150px; height: 16px;" />
        </div>
      </div>
      <div class="skeleton-content">
        <div class="skeleton-grid" v-for="i in rows" :key="i">
          <el-skeleton-item variant="text" style="width: 100px; height: 16px;" />
          <el-skeleton-item variant="text" style="width: 150px; height: 16px;" />
        </div>
      </div>
    </div>

    <!-- 列表骨架屏 -->
    <div v-else-if="type === 'list'" class="skeleton-list">
      <div class="skeleton-list-item" v-for="i in rows" :key="i">
        <el-skeleton-item variant="image" style="width: 60px; height: 60px;" />
        <div class="skeleton-list-content">
          <el-skeleton-item variant="text" style="width: 60%; height: 18px;" />
          <el-skeleton-item variant="text" style="width: 40%; height: 14px;" />
        </div>
      </div>
    </div>

    <!-- 图表骨架屏 -->
    <div v-else-if="type === 'chart'" class="skeleton-chart">
      <div class="skeleton-chart-header">
        <el-skeleton-item variant="text" style="width: 120px; height: 20px;" />
      </div>
      <div class="skeleton-chart-body">
        <div class="skeleton-bar" v-for="i in 6" :key="i" :style="{ height: Math.random() * 60 + 40 + '%' }"></div>
      </div>
    </div>

    <!-- 默认骨架屏 -->
    <div v-else class="skeleton-default">
      <el-skeleton :rows="rows" animated />
    </div>
  </div>
</template>

<script setup>
defineProps({
  show: {
    type: Boolean,
    default: true
  },
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'card', 'form', 'detail', 'list', 'chart'].includes(value)
  },
  rows: {
    type: Number,
    default: 5
  },
  absolute: {
    type: Boolean,
    default: false
  }
})
</script>

<style scoped>
.skeleton-wrapper {
  padding: 20px;
}

.skeleton-wrapper.absolute {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.9);
  z-index: 100;
}

/* 卡片骨架屏 */
.skeleton-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}

.skeleton-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.skeleton-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-row {
  display: flex;
  gap: 20px;
}

/* 表单骨架屏 */
.skeleton-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.skeleton-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 详情骨架屏 */
.skeleton-detail {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.skeleton-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
}

.skeleton-header-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.skeleton-grid {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 列表骨架屏 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-list-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
}

.skeleton-list-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 图表骨架屏 */
.skeleton-chart {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  height: 300px;
}

.skeleton-chart-header {
  margin-bottom: 20px;
}

.skeleton-chart-body {
  height: calc(100% - 40px);
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding: 0 20px;
}

.skeleton-bar {
  width: 40px;
  background: linear-gradient(180deg, #ebeef5 0%, #f5f7fa 100%);
  border-radius: 4px 4px 0 0;
  animation: skeleton-pulse 1.5s ease-in-out infinite;
}

.skeleton-bar:nth-child(2) { animation-delay: 0.1s; }
.skeleton-bar:nth-child(3) { animation-delay: 0.2s; }
.skeleton-bar:nth-child(4) { animation-delay: 0.3s; }
.skeleton-bar:nth-child(5) { animation-delay: 0.4s; }
.skeleton-bar:nth-child(6) { animation-delay: 0.5s; }

@keyframes skeleton-pulse {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

/* 默认骨架屏 */
.skeleton-default {
  padding: 20px;
}
</style>
