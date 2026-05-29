<template>
  <transition name="dropdown-fade">
    <div v-if="visible" class="search-dropdown">
      <!-- 搜索输入区域 -->
      <div class="search-input-area">
        <el-input
          ref="inputRef"
          v-model="keyword"
          :placeholder="placeholder"
          :prefix-icon="Search"
          clearable
          @input="handleInput"
          @keyup.enter="handleSearch"
          @keydown.up.prevent="navigateUp"
          @keydown.down.prevent="navigateDown"
          @keydown.esc="close"
          class="dropdown-input"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <!-- 搜索类型切换 -->
      <div v-if="showTypeSelector" class="type-selector">
        <el-radio-group v-model="searchType" size="small">
          <el-radio-button value="all">
            <el-icon><DataAnalysis /></el-icon>
            全部
          </el-radio-button>
          <el-radio-button value="case">
            <el-icon><FolderOpened /></el-icon>
            案件
          </el-radio-button>
          <el-radio-button value="document">
            <el-icon><Document /></el-icon>
            文书
          </el-radio-button>
          <el-radio-button value="person">
            <el-icon><User /></el-icon>
            人员
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="dropdown-content">
        <!-- 搜索历史 -->
        <div v-if="!keyword && history.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Clock /></el-icon>
              搜索历史
            </span>
            <el-button link type="danger" size="small" @click="clearHistory">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in history"
              :key="'history-' + index"
              class="suggestion-item"
              :class="{ active: currentIndex === index }"
              @click="selectHistory(item)"
              @mouseenter="currentIndex = index"
            >
              <el-icon class="item-icon history-icon"><Clock /></el-icon>
              <span class="item-text">{{ item }}</span>
              <el-icon class="item-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>

        <!-- 热门搜索 -->
        <div v-if="!keyword && hotSearch.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><TrendCharts /></el-icon>
              热门搜索
            </span>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in hotSearch"
              :key="'hot-' + index"
              class="suggestion-item"
              :class="{ active: currentIndex === history.length + index }"
              @click="selectHotSearch(item)"
              @mouseenter="currentIndex = history.length + index"
            >
              <span class="rank-badge" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="item-text">{{ item.text }}</span>
              <span class="hot-tag" v-if="item.hot">热</span>
            </div>
          </div>
        </div>

        <!-- 搜索建议 -->
        <div v-if="keyword && suggestions.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Operation /></el-icon>
              搜索建议
            </span>
            <span class="result-count">{{ suggestions.length }} 个结果</span>
          </div>
          <div class="section-content">
            <div
              v-for="(item, index) in suggestions"
              :key="'suggestion-' + index"
              class="suggestion-item"
              :class="{ active: currentIndex === index }"
              @click="selectSuggestion(item)"
              @mouseenter="currentIndex = index"
            >
              <el-icon class="item-icon" :class="getIconClass(item.type)">
                <component :is="getItemIcon(item.type)" />
              </el-icon>
              <div class="item-content">
                <div class="item-text" v-html="highlightKeyword(item.text)" />
                <div class="item-desc" v-if="item.description">{{ item.description }}</div>
              </div>
              <el-tag v-if="item.type" size="small" :type="getTypeTag(item.type)">
                {{ item.type }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>搜索中...</span>
        </div>

        <!-- 空状态 -->
        <div v-if="keyword && !loading && suggestions.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Search /></el-icon>
          <div class="empty-text">未找到"{{ keyword }}"相关结果</div>
          <div class="empty-hint">尝试其他关键词或调整搜索条件</div>
        </div>

        <!-- 快捷操作 -->
        <div v-if="!keyword" class="quick-actions">
          <div class="action-item" @click="openAdvancedSearch">
            <el-icon><Filter /></el-icon>
            <span>高级搜索</span>
          </div>
          <div class="action-item" @click="openCaseCreate">
            <el-icon><Plus /></el-icon>
            <span>新建案件</span>
          </div>
        </div>
      </div>

      <!-- 底部快捷键提示 -->
      <div class="dropdown-footer">
        <div class="shortcut-hint">
          <kbd>↑</kbd><kbd>↓</kbd> 导航
          <kbd>Enter</kbd> 确认
          <kbd>Esc</kbd> 关闭
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, watch, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search,
  Clock,
  Delete,
  TrendCharts,
  Document,
  FolderOpened,
  User,
  Operation,
  Filter,
  Plus,
  ArrowRight,
  Loading,
  DataAnalysis
} from '@element-plus/icons-vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  placeholder: {
    type: String,
    default: '搜索案件、文书、人员...'
  },
  showTypeSelector: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['search', 'close', 'advanced-search', 'select'])

const router = useRouter()

const inputRef = ref(null)
const keyword = ref('')
const searchType = ref('all')
const currentIndex = ref(-1)
const loading = ref(false)
const suggestions = ref([])

// 搜索历史
const history = ref(
  JSON.parse(localStorage.getItem('globalSearchHistory') || '[]')
)

// 热门搜索（模拟数据）
const hotSearch = ref([
  { text: '盗窃罪案件', hot: true },
  { text: '故意伤害罪', hot: true },
  { text: '诈骗罪案件', hot: false },
  { text: '交通肇事罪', hot: false },
  { text: '毒品犯罪案件', hot: true }
])

const totalItems = computed(() => {
  if (!keyword.value) {
    return history.value.length + hotSearch.value.length
  }
  return suggestions.value.length
})

// 监听外部关键词变化
watch(() => props.visible, (newVal) => {
  if (newVal) {
    nextTick(() => {
      inputRef.value?.focus()
    })
    loadHistory()
  } else {
    keyword.value = ''
    suggestions.value = []
    currentIndex.value = -1
  }
})

const loadHistory = () => {
  history.value = JSON.parse(localStorage.getItem('globalSearchHistory') || '[]')
}

const handleInput = async () => {
  currentIndex.value = -1
  if (!keyword.value.trim()) {
    suggestions.value = []
    return
  }

  loading.value = true

  // 模拟API调用延迟
  await new Promise(resolve => setTimeout(resolve, 300))

  // 模拟搜索建议数据
  suggestions.value = generateMockSuggestions(keyword.value)
  loading.value = false
}

const generateMockSuggestions = (kw) => {
  const typeMap = {
    all: ['case', 'document', 'person'],
    case: ['case'],
    document: ['document'],
    person: ['person']
  }

  const types = typeMap[searchType.value] || ['case', 'document', 'person']
  const results = []

  if (types.includes('case')) {
    results.push(
      { text: `${kw}盗窃案`, type: '案件', description: '〔2026〕J15号', id: 'case-1' },
      { text: `${kw}故意伤害案`, type: '案件', description: '〔2026〕J14号', id: 'case-2' },
      { text: `${kw}诈骗案`, type: '案件', description: '〔2026〕J13号', id: 'case-3' }
    )
  }

  if (types.includes('document')) {
    results.push(
      { text: `${kw}起诉书`, type: '文书', description: '刑事案件起诉书标准模板', id: 'doc-1' },
      { text: `${kw}不起诉决定书`, type: '文书', description: '不起诉决定书标准模板', id: 'doc-2' }
    )
  }

  if (types.includes('person')) {
    results.push(
      { text: `${kw}检察官`, type: '人员', description: '第一检察部 - 主办检察官', id: 'user-1' },
      { text: `${kw}书记员`, type: '人员', description: '综合业务部', id: 'user-2' }
    )
  }

  return results
}

const getItemIcon = (type) => {
  const icons = {
    '案件': FolderOpened,
    '文书': Document,
    '人员': User
  }
  return icons[type] || Document
}

const getIconClass = (type) => {
  const classes = {
    '案件': 'case-icon',
    '文书': 'document-icon',
    '人员': 'person-icon'
  }
  return classes[type] || ''
}

const getTypeTag = (type) => {
  const types = {
    '案件': 'primary',
    '文书': 'success',
    '人员': 'warning'
  }
  return types[type] || 'info'
}

const highlightKeyword = (text) => {
  if (!keyword.value || !text) return text
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return text.replace(regex, '<mark class="highlight">$1</mark>')
}

const navigateUp = () => {
  if (totalItems.value === 0) return
  currentIndex.value = currentIndex.value <= 0
    ? totalItems.value - 1
    : currentIndex.value - 1
}

const navigateDown = () => {
  if (totalItems.value === 0) return
  currentIndex.value = (currentIndex.value + 1) % totalItems.value
}

const getItemByIndex = (index) => {
  if (!keyword.value) {
    if (index < history.value.length) {
      return { text: history.value[index], type: 'history' }
    }
    return { ...hotSearch.value[index - history.value.length], type: 'hot' }
  }
  return suggestions.value[index]
}

const selectCurrentItem = () => {
  if (currentIndex.value < 0) return
  const item = getItemByIndex(currentIndex.value)
  if (!keyword.value) {
    if (item.type === 'history') {
      selectHistory(item.text)
    } else {
      selectHotSearch(item)
    }
  } else {
    selectSuggestion(item)
  }
}

const selectHistory = (text) => {
  keyword.value = text
  handleSearch()
}

const selectHotSearch = (item) => {
  keyword.value = item.text
  handleSearch()
}

const selectSuggestion = (item) => {
  // 保存到历史
  saveToHistory(item.text)

  // 导航到对应页面
  if (item.type === '案件') {
    router.push(`/app/case-detail-new/${item.id}`)
  } else if (item.type === '文书') {
    router.push('/app/document')
  } else if (item.type === '人员') {
    router.push('/app/user')
  }

  emit('select', item)
  close()
}

const saveToHistory = (text) => {
  if (!text) return

  // 去重
  const filtered = history.value.filter(h => h !== text)
  history.value = [text, ...filtered].slice(0, 10)
  localStorage.setItem('globalSearchHistory', JSON.stringify(history.value))
}

const clearHistory = () => {
  history.value = []
  localStorage.removeItem('globalSearchHistory')
}

const handleSearch = () => {
  if (currentIndex.value >= 0) {
    selectCurrentItem()
    return
  }

  if (!keyword.value.trim()) return

  // 保存到历史
  saveToHistory(keyword.value)

  emit('search', {
    keyword: keyword.value,
    type: searchType.value
  })
}

const openAdvancedSearch = () => {
  emit('advanced-search')
  close()
}

const openCaseCreate = () => {
  router.push('/app/case')
  close()
}

const close = () => {
  emit('close')
}

// 暴露方法
defineExpose({
  focus: () => inputRef.value?.focus(),
  clear: () => {
    keyword.value = ''
    suggestions.value = []
  }
})
</script>

<style scoped>
.search-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  left: 50%;
  transform: translateX(-50%);
  width: 600px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  z-index: 2000;
  overflow: hidden;
}

.search-input-area {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.dropdown-input {
  width: 100%;
}

.dropdown-input :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.type-selector {
  padding: 0 16px 12px;
  border-bottom: 1px solid #ebeef5;
}

.type-selector :deep(.el-radio-button) {
  margin-right: 4px;
}

.type-selector :deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 4px;
}

.dropdown-content {
  max-height: 400px;
  overflow-y: auto;
}

.section {
  padding: 12px 0;
  border-bottom: 1px solid #f5f7fa;
}

.section:last-child {
  border-bottom: none;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px 8px;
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

.result-count {
  font-size: 12px;
  color: #409eff;
}

.section-content {
  padding: 0 8px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  margin: 2px 0;
  border-radius: 8px;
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

.case-icon {
  color: #409eff;
}

.document-icon {
  color: #67c23a;
}

.person-icon {
  color: #e6a23c;
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-text {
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

.item-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.item-arrow {
  font-size: 12px;
  color: #c0c4cc;
  margin-left: 8px;
  opacity: 0;
  transition: opacity 0.2s;
}

.suggestion-item:hover .item-arrow,
.suggestion-item.active .item-arrow {
  opacity: 1;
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

.hot-tag {
  font-size: 10px;
  color: #fff;
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
  padding: 2px 6px;
  border-radius: 4px;
  margin-left: auto;
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 32px;
  color: #909399;
}

.loading-state .el-icon {
  font-size: 20px;
  color: #409eff;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.empty-hint {
  font-size: 13px;
  color: #909399;
}

.quick-actions {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #f5f7fa;
}

.action-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #606266;
  transition: all 0.2s;
}

.action-item:hover {
  background: #ecf5ff;
  color: #409eff;
}

.dropdown-footer {
  padding: 10px 16px;
  background: #fafafa;
  border-top: 1px solid #ebeef5;
}

.shortcut-hint {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

kbd {
  display: inline-block;
  padding: 2px 6px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 11px;
  font-family: monospace;
  margin-right: 4px;
}

/* 过渡动画 */
.dropdown-fade-enter-active,
.dropdown-fade-leave-active {
  transition: all 0.2s ease;
}

.dropdown-fade-enter-from,
.dropdown-fade-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(-8px);
}

/* 滚动条 */
.dropdown-content::-webkit-scrollbar {
  width: 6px;
}

.dropdown-content::-webkit-scrollbar-track {
  background: #f5f7fa;
}

.dropdown-content::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}
</style>
