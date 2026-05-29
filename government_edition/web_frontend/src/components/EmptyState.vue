<template>
  <div class="empty-state">
    <div class="empty-icon" :class="type">
      <el-icon v-if="type === 'data'"><FolderOpened /></el-icon>
      <el-icon v-else-if="type === 'search'"><Search /></el-icon>
      <el-icon v-else-if="type === 'notification'"><Bell /></el-icon>
      <el-icon v-else-if="type === 'chart'"><DataAnalysis /></el-icon>
      <el-icon v-else-if="type === 'document'"><Document /></el-icon>
      <el-icon v-else><Box /></el-icon>
    </div>
    
    <div class="empty-content">
      <h3 class="empty-title">{{ title }}</h3>
      <p class="empty-description">{{ description }}</p>
      
      <div v-if="$slots.action" class="empty-action">
        <slot name="action"></slot>
      </div>
      <div v-else-if="showButton" class="empty-action">
        <el-button v-if="buttonText" type="primary" @click="handleAction">
          {{ buttonText }}
        </el-button>
        <el-button v-if="showRefresh" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div v-if="quickActions && quickActions.length > 0" class="quick-tips">
      <span class="tips-label">您可以：</span>
      <div class="tips-list">
        <el-tag 
          v-for="(tip, index) in quickActions" 
          :key="index"
          size="small"
          effect="plain"
          class="tip-item"
          @click="handleTipClick(tip)"
        >
          {{ tip.label }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { FolderOpened, Search, Bell, DataAnalysis, Document, Box, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: '暂无数据'
  },
  description: {
    type: String,
    default: '当前没有相关数据，请稍后再试'
  },
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'data', 'search', 'notification', 'chart', 'document'].includes(value)
  },
  buttonText: {
    type: String,
    default: ''
  },
  showButton: {
    type: Boolean,
    default: true
  },
  showRefresh: {
    type: Boolean,
    default: true
  },
  quickActions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['action', 'refresh', 'tip'])

const handleAction = () => {
  emit('action')
}

const handleRefresh = () => {
  emit('refresh')
  window.location.reload()
}

const handleTipClick = (tip) => {
  emit('tip', tip)
  if (tip.path) {
    window.location.href = tip.path
  }
  if (tip.action) {
    tip.action()
  }
}
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
  background: #fff;
  border-radius: 12px;
  min-height: 300px;
}

.empty-icon {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  color: #909399;
  font-size: 48px;
}

.empty-icon.data {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  color: #409eff;
}

.empty-icon.search {
  background: linear-gradient(135deg, #fdf6ec 0%, #f5e6d3 100%);
  color: #e6a23c;
}

.empty-icon.notification {
  background: linear-gradient(135deg, #f0f9ff 0%, #d9f0ff 100%);
  color: #909399;
}

.empty-icon.chart {
  background: linear-gradient(135deg, #f0f9eb 0%, #d9f0d9 100%);
  color: #67c23a;
}

.empty-icon.document {
  background: linear-gradient(135deg, #f4f4f5 0%, #e9e9eb 100%);
  color: #606266;
}

.empty-content {
  text-align: center;
  max-width: 400px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.empty-description {
  font-size: 14px;
  color: #909399;
  margin: 0 0 24px 0;
  line-height: 1.6;
}

.empty-action {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.quick-tips {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px dashed #e4e7ed;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.tips-label {
  font-size: 12px;
  color: #909399;
}

.tips-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
}

.tip-item {
  cursor: pointer;
  transition: all 0.2s;
}

.tip-item:hover {
  transform: translateY(-2px);
}
</style>
