<template>
  <div id="app">
    <ErrorBoundary>
      <router-view v-slot="{ Component, route }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </ErrorBoundary>
    <AIAssistant />
    <LoadingMask :show="appStore.loading" :text="appStore.loadingText" />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useAppStore } from '@/store/app'
import ErrorBoundary from '@/components/ErrorBoundary.vue'
import AIAssistant from '@/components/AIAssistant.vue'
import LoadingMask from '@/components/LoadingMask.vue'

const appStore = useAppStore()

onMounted(() => {
  // 初始化默认通知
  appStore.initDefaultNotifications()
  
  // 注册全局快捷键
  document.addEventListener('keydown', handleGlobalShortcuts)
})

const handleGlobalShortcuts = (e) => {
  // Ctrl/Cmd + K: 打开全局搜索（由 Layout 组件处理）
  // Ctrl/Cmd + R: 刷新当前页面
  if ((e.ctrlKey || e.metaKey) && e.key === 'r') {
    e.preventDefault()
    window.location.reload()
  }
  // Escape: 关闭所有弹窗（由各组件处理）
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  font-size: 14px;
}

#app {
  width: 100%;
  min-height: 100vh;
}

body {
  background-color: #f5f7fa;
  overflow-y: auto;
  overflow-x: hidden;
}

/* 页面过渡动画 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f5f7fa;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #909399;
}

/* 全局选中文本样式 */
::selection {
  background: rgba(64, 158, 255, 0.2);
  color: inherit;
}

/* 禁用选中文本 */
.no-select {
  user-select: none;
}

/* 文本溢出省略号 */
.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-ellipsis-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Flex 工具类 */
.flex {
  display: flex;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 卡片样式 */
.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

/* 动画 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { 
    opacity: 0;
    transform: translateY(20px);
  }
  to { 
    opacity: 1;
    transform: translateY(0);
  }
}

.animate-fade-in {
  animation: fadeIn 0.3s ease;
}

.animate-slide-up {
  animation: slideUp 0.3s ease;
}
</style>
