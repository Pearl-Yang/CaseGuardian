<template>
  <div class="search-suggestion-wrapper">
    <div class="search-input-container" :class="{ focused: isFocused }">
      <el-icon class="search-icon"><Search /></el-icon>
      <input
        ref="inputRef"
        v-model="keyword"
        :placeholder="placeholder"
        class="search-input"
        @focus="handleFocus"
        @blur="handleBlur"
        @keydown="handleKeydown"
        @input="handleInput"
      />
      <el-icon v-if="keyword" class="clear-icon" @click="clearKeyword">
        <Close />
      </el-icon>
      <div v-if="loading" class="loading-spinner">
        <el-icon class="is-loading"><Loading /></el-icon>
      </div>
    </div>

    <transition name="dropdown-fade">
      <div v-if="showDropdown" class="suggestion-dropdown">
        <!-- 搜索历史 -->
        <div v-if="showHistorySection && history.length > 0" class="dropdown-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Clock /></el-icon>
              搜索历史
            </span>
            <el-button link type="danger" size="small" @click="handleClearHistory">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in history"
              :key="index"
              class="suggestion-item"
              :class="{ active: currentIndex === getHistoryIndex(index) }"
              @mouseenter="currentIndex = getHistoryIndex(index)"
              @click="selectItem(item)"
            >
              <el-icon class="item-icon history-icon"><Clock /></el-icon>
              <span class="item-text" v-html="highlightText(item)" />
            </div>
          </div>
        </div>

        <!-- 热门搜索 -->
        <div v-if="showHotSection && hotSearch.length > 0" class="dropdown-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><TrendCharts /></el-icon>
              热门搜索
            </span>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in hotSearch"
              :key="index"
              class="suggestion-item"
              :class="{ active: currentIndex === getHotIndex(index) }"
              @mouseenter="currentIndex = getHotIndex(index)"
              @click="selectItem(item)"
            >
              <span class="rank-badge" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="item-text" v-html="highlightText(item)" />
            </div>
          </div>
        </div>

        <!-- 搜索建议 -->
        <div v-if="showSuggestionSection && suggestions.length > 0" class="dropdown-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Monitor /></el-icon>
              搜索建议
            </span>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in suggestions"
              :key="index"
              class="suggestion-item"
              :class="{ active: currentIndex === getSuggestionIndex(index) }"
              @mouseenter="currentIndex = getSuggestionIndex(index)"
              @click="selectItem(item)"
            >
              <el-icon class="item-icon"><Document /></el-icon>
              <span class="item-text" v-html="highlightText(getSuggestionText(item))" />
              <span v-if="getSuggestionType(item)" class="item-tag">{{ getSuggestionType(item) }}</span>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="showEmptyState" class="empty-state">
          <el-icon class="empty-icon"><Search /></el-icon>
          <span>未找到相关结果</span>
        </div>

        <!-- 搜索按钮 -->
        <div class="dropdown-footer">
          <el-button type="primary" size="small" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索 "{{ keyword }}"
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import {
  Search,
  Close,
  Loading,
  Clock,
  Delete,
  TrendCharts,
  Document,
  Monitor
} from '@element-plus/icons-vue'

const props = defineProps({
  placeholder: {
    type: String,
    default: '搜索...'
  },
  suggestions: {
    type: Array,
    default: () => []
  },
  history: {
    type: Array,
    default: () => []
  },
  hotSearch: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['search', 'input', 'clearHistory'])

const inputRef = ref(null)
const keyword = ref('')
const isFocused = ref(false)
const currentIndex = ref(-1)

const historyCount = computed(() => props.history.length)
const hotCount = computed(() => props.hotSearch.length)
const suggestionCount = computed(() => props.suggestions.length)

const showHistorySection = computed(() => {
  return !keyword.value && historyCount.value > 0
})

const showHotSection = computed(() => {
  return !keyword.value && hotCount.value > 0
})

const showSuggestionSection = computed(() => {
  return keyword.value && suggestionCount.value > 0
})

const showEmptyState = computed(() => {
  return keyword.value && suggestionCount.value === 0 && !props.loading
})

const showDropdown = computed(() => {
  return isFocused.value && (
    showHistorySection.value ||
    showHotSection.value ||
    showSuggestionSection.value ||
    showEmptyState.value
  )
})

const totalItems = computed(() => {
  if (!keyword.value) {
    return historyCount.value + hotCount.value
  }
  return suggestionCount.value
})

const getHistoryIndex = (index) => index
const getHotIndex = (index) => historyCount.value + index
const getSuggestionIndex = (index) => index

const getSuggestionText = (item) => {
  if (typeof item === 'string') return item
  return item.value || item.text || item.name || ''
}

const getSuggestionType = (item) => {
  if (typeof item === 'object') return item.type || null
  return null
}

const highlightText = (text) => {
  if (!keyword.value || !text) return text
  const str = String(text)
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return str.replace(regex, '<mark class="highlight">$1</mark>')
}

const handleFocus = () => {
  isFocused.value = true
  currentIndex.value = -1
}

const handleBlur = () => {
  setTimeout(() => {
    isFocused.value = false
    currentIndex.value = -1
  }, 200)
}

const handleInput = () => {
  currentIndex.value = -1
  emit('input', keyword.value)
}

const handleKeydown = (e) => {
  if (!showDropdown.value) return

  switch (e.key) {
    case 'ArrowDown':
      e.preventDefault()
      currentIndex.value = (currentIndex.value + 1) % totalItems.value
      scrollToActive()
      break
    case 'ArrowUp':
      e.preventDefault()
      currentIndex.value = currentIndex.value <= 0
        ? totalItems.value - 1
        : currentIndex.value - 1
      scrollToActive()
      break
    case 'Enter':
      e.preventDefault()
      if (currentIndex.value >= 0) {
        selectCurrentItem()
      } else if (keyword.value) {
        handleSearch()
      }
      break
    case 'Escape':
      e.preventDefault()
      isFocused.value = false
      inputRef.value?.blur()
      break
  }
}

const scrollToActive = () => {
  nextTick(() => {
    const activeItem = document.querySelector('.suggestion-item.active')
    activeItem?.scrollIntoView({ block: 'nearest', behavior: 'smooth' })
  })
}

const getItemByIndex = (index) => {
  if (index < 0 || index >= totalItems.value) return null

  if (!keyword.value) {
    if (index < historyCount.value) {
      return props.history[index]
    }
    return props.hotSearch[index - historyCount.value]
  }
  return props.suggestions[index]
}

const selectCurrentItem = () => {
  const item = getItemByIndex(currentIndex.value)
  if (item) {
    selectItem(item)
  }
}

const selectItem = (item) => {
  const text = getSuggestionText(item)
  keyword.value = text
  emit('search', text)
  isFocused.value = false
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const handleSearch = () => {
  if (keyword.value) {
    emit('search', keyword.value)
    isFocused.value = false
  }
}

const handleClearHistory = () => {
  emit('clearHistory')
}

const clearKeyword = () => {
  keyword.value = ''
  emit('input', '')
  inputRef.value?.focus()
}

const focus = () => {
  inputRef.value?.focus()
}

defineExpose({ focus })
</script>

<style scoped>
.search-suggestion-wrapper {
  position: relative;
  width: 100%;
}

.search-input-container {
  display: flex;
  align-items: center;
  padding: 10px 14px;
  background: #fff;
  border: 2px solid #dcdfe6;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.search-input-container:hover {
  border-color: #c0c4cc;
}

.search-input-container.focused {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.search-icon {
  font-size: 18px;
  color: #909399;
  margin-right: 10px;
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  color: #303133;
  background: transparent;
}

.search-input::placeholder {
  color: #909399;
}

.clear-icon {
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  transition: all 0.2s;
  flex-shrink: 0;
}

.clear-icon:hover {
  color: #606266;
  background: #f5f7fa;
}

.loading-spinner {
  display: flex;
  align-items: center;
  margin-left: 8px;
}

.loading-spinner .el-icon {
  font-size: 16px;
  color: #409eff;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.suggestion-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
  z-index: 1000;
  overflow: hidden;
  max-height: 400px;
  overflow-y: auto;
}

.dropdown-section {
  padding: 8px 0;
  border-bottom: 1px solid #f5f7fa;
}

.dropdown-section:last-of-type {
  border-bottom: none;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.section-content {
  padding: 0 8px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  margin: 2px 0;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.suggestion-item:hover,
.suggestion-item.active {
  background: #f5f7fa;
}

.suggestion-item.active {
  background: #ecf5ff;
}

.item-icon {
  font-size: 16px;
  color: #909399;
  margin-right: 10px;
  flex-shrink: 0;
}

.history-icon {
  color: #e6a23c;
}

.item-text {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.highlight) {
  color: #409eff;
  font-weight: 600;
  background: transparent;
}

.item-tag {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
  margin-left: 8px;
  flex-shrink: 0;
}

.rank-badge {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #909399;
  background: #f5f7fa;
  border-radius: 4px;
  margin-right: 10px;
  flex-shrink: 0;
}

.rank-badge.top {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  color: #fff;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  color: #909399;
}

.empty-icon {
  font-size: 32px;
  margin-bottom: 8px;
  opacity: 0.5;
}

.dropdown-footer {
  display: flex;
  justify-content: center;
  padding: 12px 16px;
  background: #fafafa;
  border-top: 1px solid #f5f7fa;
}

/* 过渡动画 */
.dropdown-fade-enter-active,
.dropdown-fade-leave-active {
  transition: all 0.2s ease;
}

.dropdown-fade-enter-from,
.dropdown-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* 滚动条样式 */
.suggestion-dropdown::-webkit-scrollbar {
  width: 6px;
}

.suggestion-dropdown::-webkit-scrollbar-track {
  background: #f5f7fa;
}

.suggestion-dropdown::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}

.suggestion-dropdown::-webkit-scrollbar-thumb:hover {
  background: #909399;
}
</style>
