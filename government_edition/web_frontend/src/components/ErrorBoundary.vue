<template>
  <div class="error-boundary">
    <slot v-if="!hasError"></slot>
    
    <div v-else class="error-container">
      <div class="error-content">
        <div class="error-icon">
          <svg viewBox="0 0 24 24" width="80" height="80" fill="none" stroke="#f56c6c" stroke-width="1.5">
            <circle cx="12" cy="12" r="10" />
            <line x1="12" y1="8" x2="12" y2="12" />
            <line x1="12" y1="16" x2="12.01" y2="16" />
          </svg>
        </div>
        
        <h2 class="error-title">{{ title }}</h2>
        <p class="error-message">{{ message }}</p>
        
        <div class="error-actions">
          <el-button type="primary" @click="handleRetry">
            <el-icon><Refresh /></el-icon>
            重试
          </el-button>
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回上一页
          </el-button>
        </div>

        <!-- 开发环境显示错误详情 -->
        <el-collapse v-if="isDev" class="error-details" v-model="showDetails">
          <el-collapse-item title="错误详情" name="details">
            <pre class="error-stack">{{ errorInfo.stack }}</pre>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onErrorCaptured } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, ArrowLeft } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: '页面出错了'
  },
  message: {
    type: String,
    default: '抱歉，页面加载时遇到了问题，请稍后重试'
  }
})

const router = useRouter()
const hasError = ref(false)
const errorInfo = ref({})
const showDetails = ref(false)
const isDev = import.meta.env.DEV

// 捕获子组件错误
onErrorCaptured((err, instance, info) => {
  console.error('Error captured:', err, info)
  
  hasError.value = true
  errorInfo.value = {
    message: err.message || 'Unknown error',
    stack: err.stack || '',
    info: info
  }
  
  return false // 阻止错误冒泡
})

// 重试
const handleRetry = () => {
  hasError.value = false
  errorInfo.value = {}
  window.location.reload()
}

// 返回上一页
const handleBack = () => {
  router.back()
}
</script>

<style scoped>
.error-boundary {
  height: 100%;
  min-height: 400px;
}

.error-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  min-height: 400px;
}

.error-content {
  text-align: center;
  max-width: 500px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.error-icon {
  margin-bottom: 24px;
}

.error-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.error-message {
  font-size: 14px;
  color: #606266;
  margin: 0 0 24px 0;
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 20px;
}

.error-details {
  text-align: left;
  margin-top: 20px;
}

.error-stack {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  font-size: 12px;
  color: #606266;
  overflow-x: auto;
  max-height: 200px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
