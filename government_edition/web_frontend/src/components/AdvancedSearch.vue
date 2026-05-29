<template>
  <el-drawer
    v-model="dialogVisible"
    title="高级搜索"
    direction="rtl"
    size="520px"
    :before-close="handleClose"
    class="advanced-search-drawer"
  >
    <div class="advanced-search-container">
      <!-- 搜索历史记录 -->
      <div v-if="showHistory && searchHistory.length > 0" class="search-history-section">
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
        <div class="history-tags">
          <el-tag
            v-for="(item, index) in searchHistory"
            :key="index"
            class="history-tag"
            closable
            @click="applyHistory(item)"
            @close="removeHistory(index)"
          >
            {{ item.keyword || item.name || '未命名' }}
          </el-tag>
        </div>
      </div>

      <!-- 快速筛选标签 -->
      <div class="quick-filter-section">
        <div class="section-header">
          <span class="section-title">
            <el-icon><Filter /></el-icon>
            快速筛选
          </span>
        </div>
        <div class="quick-tags">
          <el-tag
            v-for="tag in quickFilterTags"
            :key="tag.value"
            :type="selectedQuickFilters.includes(tag.value) ? 'primary' : 'info'"
            class="quick-tag"
            @click="toggleQuickFilter(tag.value)"
          >
            {{ tag.label }}
          </el-tag>
        </div>
      </div>

      <!-- 主要搜索区域 -->
      <div class="main-search-section">
        <div class="section-header">
          <span class="section-title">
            <el-icon><Search /></el-icon>
            关键词搜索
          </span>
        </div>

        <!-- 关键词输入框 -->
        <el-autocomplete
          v-model="searchForm.keyword"
          :fetch-suggestions="querySearch"
          placeholder="输入关键词搜索..."
          :trigger-on-focus="false"
          clearable
          class="keyword-input"
          @select="handleSuggestionSelect"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #default="{ item }">
            <div class="suggestion-item">
              <el-icon class="suggestion-icon"><Document /></el-icon>
              <div class="suggestion-content">
                <div class="suggestion-title">{{ item.value }}</div>
                <div v-if="item.type" class="suggestion-type">{{ item.type }}</div>
              </div>
            </div>
          </template>
        </el-autocomplete>

        <!-- 搜索类型选择 -->
        <div v-if="searchType === 'all'" class="search-type-selector">
          <el-radio-group v-model="searchForm.searchType" size="small">
            <el-radio-button value="case">案件</el-radio-button>
            <el-radio-button value="document">文书</el-radio-button>
          </el-radio-group>
        </div>
      </div>

      <!-- 高级筛选条件 -->
      <div class="advanced-filter-section">
        <div class="section-header">
          <span class="section-title">
            <el-icon><Setting /></el-icon>
            筛选条件
          </span>
          <el-button link type="primary" size="small" @click="resetFilters">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </div>

        <div class="filter-form">
          <!-- 案件类型 -->
          <div v-if="showCaseTypeFilter" class="filter-item">
            <label class="filter-label">案件类型</label>
            <el-select
              v-model="searchForm.caseType"
              placeholder="请选择案件类型"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="item in caseTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 案件阶段 -->
          <div v-if="showCaseTypeFilter" class="filter-item">
            <label class="filter-label">案件阶段</label>
            <el-select
              v-model="searchForm.caseStage"
              placeholder="请选择案件阶段"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="item in caseStageOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 部门 -->
          <div class="filter-item">
            <label class="filter-label">所属部门</label>
            <el-select
              v-model="searchForm.department"
              placeholder="请选择部门"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="item in departmentOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 风险等级 -->
          <div v-if="showRiskLevelFilter" class="filter-item">
            <label class="filter-label">风险等级</label>
            <el-select
              v-model="searchForm.riskLevel"
              placeholder="请选择风险等级"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="item in riskLevelOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 状态 -->
          <div class="filter-item">
            <label class="filter-label">状态</label>
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

          <!-- 日期范围 -->
          <div class="filter-item filter-item-full">
            <label class="filter-label">创建日期</label>
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="filter-date-picker"
            />
          </div>

          <!-- 主办人 -->
          <div class="filter-item">
            <label class="filter-label">主办人</label>
            <el-input
              v-model="searchForm.handler"
              placeholder="请输入主办人"
              clearable
              class="filter-input"
            />
          </div>

          <!-- 关键词标签 -->
          <div class="filter-item filter-item-full">
            <label class="filter-label">附加标签</label>
            <div class="tag-input-wrapper">
              <el-tag
                v-for="(tag, index) in searchForm.tags"
                :key="index"
                closable
                size="small"
                class="custom-tag"
                @close="removeTag(index)"
              >
                {{ tag }}
              </el-tag>
              <el-input
                v-if="tagInputVisible"
                ref="tagInputRef"
                v-model="tagInputValue"
                size="small"
                class="tag-input"
                @keyup.enter="addTag"
                @blur="addTag"
              />
              <el-button v-else size="small" @click="showTagInput">
                <el-icon><Plus /></el-icon>
                添加标签
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 保存的搜索条件 -->
      <div v-if="savedSearches.length > 0" class="saved-search-section">
        <div class="section-header">
          <span class="section-title">
            <el-icon><Star /></el-icon>
            保存的搜索
          </span>
        </div>
        <div class="saved-list">
          <div
            v-for="(item, index) in savedSearches"
            :key="index"
            class="saved-item"
          >
            <div class="saved-item-info" @click="applySavedSearch(item)">
              <el-icon><Document /></el-icon>
              <span class="saved-name">{{ item.name }}</span>
              <span class="saved-count">{{ item.count || 0 }}条结果</span>
            </div>
            <div class="saved-item-actions">
              <el-button link size="small" @click="editSavedSearch(item)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="danger" size="small" @click="deleteSavedSearch(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="drawer-footer">
      <div class="footer-left">
        <el-button @click="showSaveDialog = true">
          <el-icon><FolderAdd /></el-icon>
          保存搜索
        </el-button>
      </div>
      <div class="footer-right">
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </div>

    <!-- 保存搜索对话框 -->
    <el-dialog v-model="showSaveDialog" title="保存搜索条件" width="400px" append-to-body>
      <el-form :model="saveForm" label-width="80px">
        <el-form-item label="搜索名称">
          <el-input v-model="saveForm.name" placeholder="请输入搜索名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSaveDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmSaveSearch">保存</el-button>
      </template>
    </el-dialog>
  </el-drawer>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Clock,
  Delete,
  Filter,
  Search,
  Setting,
  Refresh,
  Star,
  Document,
  Plus,
  Edit,
  FolderAdd
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  searchType: {
    type: String,
    default: 'all',
    validator: (value) => ['case', 'document', 'all'].includes(value)
  }
})

const emit = defineEmits(['search', 'close'])

// 对话框显示状态
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => {
    if (!val) {
      emit('close')
    }
  }
})

// 显示历史记录
const showHistory = ref(true)

// 搜索表单
const searchForm = ref({
  keyword: '',
  searchType: props.searchType === 'all' ? 'case' : props.searchType,
  caseType: '',
  caseStage: '',
  department: '',
  riskLevel: '',
  status: '',
  dateRange: [],
  handler: '',
  tags: []
})

// 保存搜索表单
const saveForm = ref({
  name: ''
})

// 是否显示保存对话框
const showSaveDialog = ref(false)

// 标签输入
const tagInputVisible = ref(false)
const tagInputValue = ref('')
const tagInputRef = ref(null)

// 快速筛选标签
const quickFilterTags = ref([
  { label: '今日新增', value: 'today' },
  { label: '本周', value: 'thisWeek' },
  { label: '本月', value: 'thisMonth' },
  { label: '高风险', value: 'highRisk' },
  { label: '待处理', value: 'pending' },
  { label: '已完成', value: 'completed' }
])

const selectedQuickFilters = ref([])

// 案件类型选项
const caseTypeOptions = [
  { label: '刑事案件', value: 'criminal' },
  { label: '民事案件', value: 'civil' },
  { label: '行政案件', value: 'administrative' },
  { label: '执行案件', value: 'execution' },
  { label: '赔偿案件', value: 'compensation' }
]

// 案件阶段选项
const caseStageOptions = [
  { label: '立案', value: 'filing' },
  { label: '侦查', value: 'investigation' },
  { label: '审查起诉', value: 'prosecution' },
  { label: '审判', value: 'trial' },
  { label: '执行', value: 'execution' },
  { label: '结案', value: 'closed' }
]

// 部门选项
const departmentOptions = ref([
  { label: '第一检察部', value: 'dept1' },
  { label: '第二检察部', value: 'dept2' },
  { label: '第三检察部', value: 'dept3' },
  { label: '第四检察部', value: 'dept4' },
  { label: '综合业务部', value: 'dept5' },
  { label: '办公室', value: 'office' }
])

// 风险等级选项
const riskLevelOptions = [
  { label: '低风险', value: 'low' },
  { label: '中风险', value: 'medium' },
  { label: '高风险', value: 'high' },
  { label: '极高风险', value: 'critical' }
]

// 状态选项
const statusOptions = [
  { label: '待处理', value: 'pending' },
  { label: '进行中', value: 'processing' },
  { label: '已完成', value: 'completed' },
  { label: '已归档', value: 'archived' },
  { label: '已退回', value: 'rejected' }
]

// 搜索历史
const searchHistory = ref(
  JSON.parse(localStorage.getItem('searchHistory') || '[]')
)

// 保存的搜索
const savedSearches = ref(
  JSON.parse(localStorage.getItem('savedSearches') || '[]')
)

// 搜索建议（模拟数据）
const suggestions = ref([
  { value: '盗窃罪案件', type: '案件' },
  { value: '故意伤害罪', type: '案件' },
  { value: '诈骗罪案件', type: '案件' },
  { value: '交通肇事罪', type: '案件' },
  { value: '毒品犯罪', type: '案件' },
  { value: '起诉意见书', type: '文书' },
  { value: '不起诉决定书', type: '文书' },
  { value: '起诉书', type: '文书' },
  { value: '判决书', type: '文书' },
  { value: '补充侦查报告', type: '文书' }
])

// 是否显示案件类型筛选
const showCaseTypeFilter = computed(() => {
  return props.searchType === 'case' || props.searchType === 'all'
})

// 是否显示风险等级筛选
const showRiskLevelFilter = computed(() => {
  return props.searchType === 'case' || props.searchType === 'all'
})

// 监听搜索类型变化
watch(() => props.searchType, (newVal) => {
  if (newVal !== 'all') {
    searchForm.value.searchType = newVal
  }
})

// 监听快速筛选变化
watch(selectedQuickFilters, (newFilters) => {
  const today = dayjs()
  const thisWeekStart = today.startOf('week')
  const thisWeekEnd = today.endOf('week')
  const thisMonthStart = today.startOf('month')
  const thisMonthEnd = today.endOf('month')

  if (newFilters.includes('today')) {
    searchForm.value.dateRange = [today.format('YYYY-MM-DD'), today.format('YYYY-MM-DD')]
  } else if (newFilters.includes('thisWeek')) {
    searchForm.value.dateRange = [thisWeekStart.format('YYYY-MM-DD'), thisWeekEnd.format('YYYY-MM-DD')]
  } else if (newFilters.includes('thisMonth')) {
    searchForm.value.dateRange = [thisMonthStart.format('YYYY-MM-DD'), thisMonthEnd.format('YYYY-MM-DD')]
  }

  if (newFilters.includes('highRisk')) {
    searchForm.value.riskLevel = 'high'
  }

  if (newFilters.includes('pending')) {
    searchForm.value.status = 'pending'
  } else if (newFilters.includes('completed')) {
    searchForm.value.status = 'completed'
  }
}, { deep: true })

// 查询搜索建议
const querySearch = (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  const filtered = suggestions.value.filter(
    (item) => item.value.toLowerCase().includes(queryString.toLowerCase())
  )
  cb(filtered)
}

// 处理建议选择
const handleSuggestionSelect = (item) => {
  searchForm.value.keyword = item.value
}

// 切换快速筛选
const toggleQuickFilter = (value) => {
  const index = selectedQuickFilters.value.indexOf(value)
  if (index > -1) {
    selectedQuickFilters.value.splice(index, 1)
  } else {
    selectedQuickFilters.value.push(value)
  }
}

// 添加标签
const showTagInput = () => {
  tagInputVisible.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

const addTag = () => {
  if (tagInputValue.value) {
    searchForm.value.tags.push(tagInputValue.value)
    tagInputValue.value = ''
  }
  tagInputVisible.value = false
}

const removeTag = (index) => {
  searchForm.value.tags.splice(index, 1)
}

// 清空历史
const clearHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('searchHistory')
  ElMessage.success('搜索历史已清空')
}

// 删除单条历史
const removeHistory = (index) => {
  searchHistory.value.splice(index, 1)
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
}

// 应用历史搜索
const applyHistory = (item) => {
  if (item.keyword) searchForm.value.keyword = item.keyword
  if (item.caseType) searchForm.value.caseType = item.caseType
  if (item.department) searchForm.value.department = item.department
  if (item.dateRange) searchForm.value.dateRange = item.dateRange
  ElMessage.success('已应用历史搜索条件')
}

// 重置筛选条件
const resetFilters = () => {
  searchForm.value = {
    keyword: '',
    searchType: props.searchType === 'all' ? 'case' : props.searchType,
    caseType: '',
    caseStage: '',
    department: '',
    riskLevel: '',
    status: '',
    dateRange: [],
    handler: '',
    tags: []
  }
  selectedQuickFilters.value = []
  ElMessage.success('筛选条件已重置')
}

// 处理搜索
const handleSearch = () => {
  const params = {
    ...searchForm.value,
    quickFilters: selectedQuickFilters.value
  }

  // 添加到历史记录
  if (searchForm.value.keyword) {
    const historyItem = {
      keyword: searchForm.value.keyword,
      caseType: searchForm.value.caseType,
      department: searchForm.value.department,
      dateRange: searchForm.value.dateRange,
      time: new Date().toISOString()
    }

    // 去重添加
    const exists = searchHistory.value.find(
      (h) => h.keyword === searchForm.value.keyword
    )
    if (!exists) {
      searchHistory.value.unshift(historyItem)
      if (searchHistory.value.length > 10) {
        searchHistory.value.pop()
      }
      localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
    }
  }

  emit('search', params)
  dialogVisible.value = false
}

// 处理重置
const handleReset = () => {
  resetFilters()
}

// 确认保存搜索
const confirmSaveSearch = () => {
  if (!saveForm.value.name) {
    ElMessage.warning('请输入搜索名称')
    return
  }

  const savedItem = {
    name: saveForm.value.name,
    params: { ...searchForm.value },
    quickFilters: [...selectedQuickFilters.value],
    count: 0,
    time: new Date().toISOString()
  }

  savedSearches.value.unshift(savedItem)
  localStorage.setItem('savedSearches', JSON.stringify(savedSearches.value))

  saveForm.value.name = ''
  showSaveDialog.value = false
  ElMessage.success('搜索条件已保存')
}

// 应用保存的搜索
const applySavedSearch = (item) => {
  if (item.params) {
    Object.assign(searchForm.value, item.params)
  }
  if (item.quickFilters) {
    selectedQuickFilters.value = [...item.quickFilters]
  }
  ElMessage.success('已应用保存的搜索条件')
}

// 编辑保存的搜索
const editSavedSearch = (item) => {
  saveForm.value.name = item.name
  showSaveDialog.value = true
}

// 删除保存的搜索
const deleteSavedSearch = (index) => {
  savedSearches.value.splice(index, 1)
  localStorage.setItem('savedSearches', JSON.stringify(savedSearches.value))
  ElMessage.success('已删除保存的搜索')
}

// 关闭抽屉
const handleClose = () => {
  emit('close')
}
</script>

<style scoped>
.advanced-search-container {
  height: 100%;
  overflow-y: auto;
  padding: 0 0 80px 0;
}

/* 通用区块样式 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

/* 搜索历史 */
.search-history-section {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.history-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.history-tag:hover {
  transform: translateY(-1px);
}

/* 快速筛选 */
.quick-filter-section {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.quick-tag:hover {
  transform: translateY(-1px);
}

/* 主要搜索区域 */
.main-search-section {
  padding: 16px;
  background: white;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.keyword-input {
  width: 100%;
}

.search-type-selector {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

/* 高级筛选 */
.advanced-filter-section {
  padding: 16px;
  background: white;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-item-full {
  grid-column: 1 / -1;
}

.filter-label {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.filter-select,
.filter-input,
.filter-date-picker {
  width: 100%;
}

.tag-input-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-height: 32px;
}

.custom-tag {
  margin-right: 0;
}

.tag-input {
  width: 120px;
}

/* 保存的搜索 */
.saved-search-section {
  padding: 16px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.saved-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.saved-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  transition: all 0.2s;
}

.saved-item:hover {
  background: #ecf5ff;
}

.saved-item-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex: 1;
}

.saved-item-info .el-icon {
  color: #409eff;
}

.saved-name {
  font-size: 14px;
  color: #303133;
}

.saved-count {
  font-size: 12px;
  color: #909399;
  margin-left: auto;
  margin-right: 12px;
}

.saved-item-actions {
  display: flex;
  gap: 4px;
}

/* 搜索建议 */
.suggestion-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 0;
}

.suggestion-icon {
  font-size: 16px;
  color: #409eff;
}

.suggestion-content {
  display: flex;
  flex-direction: column;
}

.suggestion-title {
  font-size: 14px;
  color: #303133;
}

.suggestion-type {
  font-size: 12px;
  color: #909399;
}

/* 抽屉底部 */
.drawer-footer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px 20px;
  background: white;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-right {
  display: flex;
  gap: 12px;
}
</style>

<style>
.advanced-search-drawer .el-drawer__body {
  padding: 0;
  overflow: hidden;
}
</style>
