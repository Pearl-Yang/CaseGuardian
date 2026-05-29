<template>
  <div class="assessment-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>案件质量评查</h2>
        <p class="header-subtitle">Comprehensive Case Quality Assessment</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showGenerateDialog" class="primary-btn" v-if="canGenerate">
          <el-icon><Plus /></el-icon> 生成考核
        </el-button>
        <el-button @click="batchGenerate" class="secondary-btn" v-if="canGenerate">
          <el-icon><Calendar /></el-icon> 批量生成
        </el-button>
        <el-button @click="refreshData" class="icon-btn">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 数据统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-primary">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><DocumentChecked /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalAssessments }}</div>
          <div class="stat-label">累计评查</div>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>+12.5%</span>
        </div>
      </div>

      <div class="stat-card stat-success">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.completed }}</div>
          <div class="stat-label">已完成</div>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>+8.3%</span>
        </div>
      </div>

      <div class="stat-card stat-warning">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.pending }}</div>
          <div class="stat-label">待评查</div>
        </div>
        <div class="stat-trend down">
          <el-icon><Bottom /></el-icon>
          <span>-5.2%</span>
        </div>
      </div>

      <div class="stat-card stat-info">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.avgScore }}</div>
          <div class="stat-label">平均得分</div>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>+3.1</span>
        </div>
      </div>
    </div>

    <!-- 快捷功能入口 -->
    <div class="quick-entry-section">
      <div class="section-header">
        <h3>评查功能</h3>
        <span class="section-tag">Quick Access</span>
      </div>
      <div class="quick-entry-cards">
        <div class="quick-entry-card card-intelligent" @click="$router.push('/app/assessment/intelligent')">
          <div class="card-glow"></div>
          <div class="card-icon-wrapper">
            <el-icon class="card-icon"><Cpu /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">智能评查</div>
            <div class="card-desc">AI驱动的多维度案件评查</div>
          </div>
          <div class="card-badge">AI</div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>

        <div class="quick-entry-card card-self" @click="$router.push('/app/assessment/self')">
          <div class="card-glow"></div>
          <div class="card-icon-wrapper">
            <el-icon class="card-icon"><Edit /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">案件自查</div>
            <div class="card-desc">承办人自主开展案件质量自查</div>
          </div>
          <div class="card-badge">自查</div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>

        <div class="quick-entry-card card-statistics" @click="$router.push('/app/assessment/statistics')">
          <div class="card-glow"></div>
          <div class="card-icon-wrapper">
            <el-icon class="card-icon"><DataAnalysis /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">评查统计</div>
            <div class="card-desc">查看评查结果统计与分析</div>
          </div>
          <div class="card-badge">统计</div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-section">
      <div class="filter-left">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="承办人">
            <el-select
              v-model="filterForm.handlerId"
              placeholder="选择承办人"
              clearable
              class="filter-select"
            >
              <el-option
                v-for="handler in handlerList"
                :key="handler.id"
                :label="handler.realName"
                :value="handler.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="考核类型">
            <el-select
              v-model="filterForm.assessmentType"
              placeholder="选择类型"
              clearable
              class="filter-select"
            >
              <el-option label="年度考核" value="ANNUAL" />
              <el-option label="季度考核" value="QUARTERLY" />
              <el-option label="月度考核" value="MONTHLY" />
            </el-select>
          </el-form-item>

          <el-form-item label="时间范围">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              class="filter-date"
            />
          </el-form-item>

          <el-form-item label="状态">
            <el-select
              v-model="filterForm.status"
              placeholder="选择状态"
              clearable
              class="filter-select"
            >
              <el-option label="草稿" value="DRAFT" />
              <el-option label="已提交" value="SUBMITTED" />
              <el-option label="已确认" value="CONFIRMED" />
              <el-option label="已归档" value="ARCHIVED" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <div class="filter-right">
        <el-button type="primary" @click="handleSearch" class="search-btn">
          <el-icon><Search /></el-icon> 查询
        </el-button>
        <el-button @click="resetFilter" class="reset-btn">重置</el-button>
      </div>
    </div>

    <!-- 考核列表表格 -->
    <div class="table-section">
      <div class="table-header">
        <h3>考核列表</h3>
        <div class="table-actions">
          <el-button size="small" @click="exportData">
            <el-icon><Download /></el-icon> 导出
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="assessmentList"
        stripe
        class="assessment-table"
        :header-cell-style="{ background: '#fafafa', color: '#666', fontWeight: '600' }"
      >
        <el-table-column prop="id" label="编号" width="100">
          <template #default="{ row }">
            <span class="id-tag">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="考核周期" min-width="180">
          <template #default="{ row }">
            <div class="period-cell">
              <el-tag :type="getTypeTagType(row.assessmentType)" size="small">
                {{ getAssessmentTypeDesc(row.assessmentType) }}
              </el-tag>
              <span class="period-time">{{ row.year }}年
                <span v-if="row.quarter">Q{{ row.quarter }}</span>
                <span v-else-if="row.month">{{ row.month }}月</span>
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="承办人" min-width="160">
          <template #default="{ row }">
            <div class="handler-cell">
              <el-avatar :size="32" class="handler-avatar">
                {{ row.handlerName?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="handler-info">
                <span class="handler-name">{{ row.handlerName }}</span>
                <span class="handler-dept">{{ row.departmentName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="案件统计" min-width="150">
          <template #default="{ row }">
            <div class="case-stats">
              <div class="stat-item">
                <span class="stat-num">{{ row.totalCases || 0 }}</span>
                <span class="stat-name">总案件</span>
              </div>
              <div class="stat-item success">
                <span class="stat-num">{{ row.completedCases || 0 }}</span>
                <span class="stat-name">已结</span>
              </div>
              <div class="stat-item warning">
                <span class="stat-num">{{ row.pendingCases || 0 }}</span>
                <span class="stat-name">待结</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="考核得分" width="160">
          <template #default="{ row }">
            <div v-if="row.totalScore !== null" class="score-cell">
              <div class="score-ring" :style="{ '--score': row.totalScore }">
                <svg viewBox="0 0 36 36" class="circular-chart">
                  <path class="circle-bg" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
                  <path class="circle" :stroke="getScoreColor(row.totalScore)" stroke-dasharray="85, 100" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
                </svg>
                <span class="score-value">{{ row.totalScore.toFixed(1) }}</span>
              </div>
              <el-tag :type="getLevelTagType(row.level)" size="small">
                {{ getLevelDesc(row.level) }}
              </el-tag>
            </div>
            <span v-else class="no-score">待评查</span>
          </template>
        </el-table-column>

        <el-table-column label="排名" width="80" align="center">
          <template #default="{ row }">
            <span v-if="row.ranking" :class="['rank-tag', getRankClass(row.ranking)]">
              #{{ row.ranking }}
            </span>
            <span v-else class="no-rank">-</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" class="status-tag">
              {{ getStatusDesc(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip content="查看详情" placement="top">
                <el-button type="primary" circle size="small" @click="viewDetail(row)">
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="提交" placement="top" v-if="row.status === 'DRAFT'">
                <el-button type="success" circle size="small" @click="submitAssessment(row)">
                  <el-icon><Promotion /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="导出报告" placement="top">
                <el-button type="info" circle size="small" @click="exportReport(row)">
                  <el-icon><Download /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top" v-if="row.status === 'DRAFT'">
                <el-button type="danger" circle size="small" @click="deleteAssessment(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>

    <!-- 生成考核对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成考核"
      width="500px"
      class="generate-dialog"
    >
      <el-form :model="generateForm" label-position="top">
        <el-form-item label="考核类型" required>
          <el-radio-group v-model="generateForm.assessmentType" class="type-radio">
            <el-radio value="ANNUAL">年度考核</el-radio>
            <el-radio value="QUARTERLY">季度考核</el-radio>
            <el-radio value="MONTHLY">月度考核</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="承办人" required>
          <el-select
            v-model="generateForm.handlerId"
            placeholder="请选择承办人"
            style="width: 100%"
            filterable
            :disabled="!canGenerate"
          >
            <el-option
              v-for="handler in availableHandlers"
              :key="handler.id"
              :label="handler.realName + ' (' + handler.department + ')'"
              :value="handler.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="考核年份" required>
          <el-date-picker
            v-model="generateForm.year"
            type="year"
            placeholder="选择年份"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item v-if="generateForm.assessmentType === 'QUARTERLY'" label="考核季度">
          <el-select v-model="generateForm.quarter" style="width: 100%">
            <el-option :label="'第一季度 (1-3月)'" :value="1" />
            <el-option :label="'第二季度 (4-6月)'" :value="2" />
            <el-option :label="'第三季度 (7-9月)'" :value="3" />
            <el-option :label="'第四季度 (10-12月)'" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="generateForm.assessmentType === 'MONTHLY'" label="考核月份">
          <el-select v-model="generateForm.month" placeholder="选择月份" style="width: 100%">
            <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m" />
          </el-select>
        </el-form-item>

        <el-form-item label="考核说明">
          <el-input v-model="generateForm.comment" type="textarea" :rows="3" placeholder="请输入考核说明或评语" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGenerate">生成考核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAssessmentList,
  generateAssessment,
  batchGenerateAssessments,
  submitAssessment as submitAssessmentApi,
  deleteAssessment as deleteAssessmentApi,
  exportAssessmentReport
} from '@/api/assessment'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const assessmentList = ref([])
const handlerList = ref([])
const generateDialogVisible = ref(false)

// 当前用户信息
const currentUser = ref(null)

// 统计数据
const stats = ref({
  totalAssessments: 156,
  completed: 128,
  pending: 28,
  avgScore: 87.5
})

// 筛选表单
const filterForm = reactive({
  handlerId: null,
  assessmentType: '',
  dateRange: null,
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 生成表单
const generateForm = reactive({
  assessmentType: 'QUARTERLY',
  handlerId: null,
  year: new Date().getFullYear(),
  quarter: Math.ceil((new Date().getMonth() + 1) / 3),
  month: new Date().getMonth() + 1,
  comment: ''
})

// ==================== 权限控制 ====================

// 角色说明：
// CASE_HANDLER: 承办人 - 只能生成自己的考核，可以查看全院公示的考核报告
// DEPT_HEAD: 部门负责人 - 可以生成本部门所有承办人的考核
// CASE_MANAGER: 案件管理部门 - 可以生成全院考核
// ADMIN: 管理员 - 拥有所有权限

const userRole = computed(() => currentUser.value?.role || '')

const canGenerate = computed(() => {
  // 承办人只能生成自己的，部门负责人和案件管理部门可以生成他人的
  return ['DEPT_HEAD', 'CASE_MANAGER', 'ADMIN'].includes(userRole.value)
})

const canGenerateAll = computed(() => {
  // 只有案件管理部门和管理员可以生成全院考核
  return ['CASE_MANAGER', 'ADMIN'].includes(userRole.value)
})

const canViewAllAssessments = computed(() => {
  // 所有人都可以查看公示的考核报告
  return true
})

const myHandlerId = computed(() => currentUser.value?.id || null)

// 获取可选择的承办人列表（根据角色）
const availableHandlers = computed(() => {
  if (canGenerateAll.value) {
    // 案件管理部门/管理员：可以看到所有人
    return handlerList.value
  } else if (canGenerate.value) {
    // 部门负责人：可以看到本部门的人
    return handlerList.value.filter(h => h.departmentId === currentUser.value?.departmentId)
  } else {
    // 承办人：只能看到自己
    return handlerList.value.filter(h => h.id === currentUser.value?.id)
  }
})

// 生命周期钩子
onMounted(() => {
  initCurrentUser()
  loadAssessments()
  loadHandlers()
})

function initCurrentUser() {
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    try {
      currentUser.value = JSON.parse(userInfo)
    } catch (e) {
      console.error('解析用户信息失败', e)
    }
  }
}

// ==================== 数据加载 ====================

async function loadAssessments() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...filterForm
    }

    // 承办人只能查看自己或公示的报告
    if (!canGenerate.value) {
      params.handlerId = myHandlerId.value
    }

    const response = await getAssessmentList(params)
    assessmentList.value = response.data?.list || []
    pagination.total = response.data?.total || 0
  } catch (error) {
    // 使用模拟数据 - 展示全院公示的报告
    assessmentList.value = [
      { id: 1, assessmentType: 'QUARTERLY', year: 2026, quarter: 1, handlerName: '李法官', departmentName: '刑事审判庭', totalCases: 45, completedCases: 38, pendingCases: 7, totalScore: 92.5, level: 'EXCELLENT', ranking: 1, status: 'CONFIRMED' },
      { id: 2, assessmentType: 'QUARTERLY', year: 2026, quarter: 1, handlerName: '王法官', departmentName: '民事审判庭', totalCases: 52, completedCases: 45, pendingCases: 7, totalScore: 88.3, level: 'GOOD', ranking: 2, status: 'CONFIRMED' },
      { id: 3, assessmentType: 'QUARTERLY', year: 2026, quarter: 1, handlerName: '张法官', departmentName: '行政审判庭', totalCases: 38, completedCases: 30, pendingCases: 8, totalScore: 85.0, level: 'GOOD', ranking: 3, status: 'SUBMITTED' },
      { id: 4, assessmentType: 'MONTHLY', year: 2026, quarter: null, month: 3, handlerName: '刘法官', departmentName: '执行局', totalCases: 25, completedCases: 20, pendingCases: 5, totalScore: null, level: null, ranking: null, status: 'DRAFT' },
      { id: 5, assessmentType: 'ANNUAL', year: 2025, quarter: null, month: null, handlerName: '陈法官', departmentName: '立案庭', totalCases: 180, completedCases: 175, pendingCases: 5, totalScore: 95.0, level: 'EXCELLENT', ranking: 1, status: 'ARCHIVED' }
    ]
    pagination.total = 5
  } finally {
    loading.value = false
  }
}

async function loadHandlers() {
  // 根据角色加载不同的承办人列表
  if (canGenerateAll.value) {
    // 案件管理部门/管理员：加载所有人
    handlerList.value = [
      { id: 1, realName: '李法官', department: '刑事审判庭', departmentId: 1 },
      { id: 2, realName: '王法官', department: '民事审判庭', departmentId: 2 },
      { id: 3, realName: '张法官', department: '行政审判庭', departmentId: 3 },
      { id: 4, realName: '刘法官', department: '执行局', departmentId: 4 },
      { id: 5, realName: '陈法官', department: '立案庭', departmentId: 5 }
    ]
  } else if (canGenerate.value) {
    // 部门负责人：加载本部门的人
    handlerList.value = [
      { id: 1, realName: '李法官', department: '刑事审判庭', departmentId: 1 },
      { id: 6, realName: '赵法官', department: '刑事审判庭', departmentId: 1 }
    ]
  } else {
    // 承办人：只有自己
    handlerList.value = [
      { id: currentUser.value?.id || 1, realName: currentUser.value?.realName || '当前用户', department: currentUser.value?.department || '本部门', departmentId: currentUser.value?.departmentId }
    ]
  }
}

// ==================== 操作处理 ====================

function handleSearch() {
  pagination.page = 1
  loadAssessments()
}

function resetFilter() {
  Object.assign(filterForm, {
    handlerId: null,
    assessmentType: '',
    dateRange: null,
    status: ''
  })
  handleSearch()
}

function showGenerateDialog() {
  generateForm.year = new Date().getFullYear()
  generateForm.quarter = Math.ceil((new Date().getMonth() + 1) / 3)
  generateForm.month = new Date().getMonth() + 1
  // 承办人默认选中自己
  if (!canGenerate.value) {
    generateForm.handlerId = myHandlerId.value
  }
  generateDialogVisible.value = true
}

async function handleGenerate() {
  if (!generateForm.handlerId || !generateForm.year) {
    ElMessage.warning('请选择承办人和年份')
    return
  }

  // 承办人只能生成自己的
  if (!canGenerate.value && generateForm.handlerId !== myHandlerId.value) {
    ElMessage.error('您只能生成自己的考核报告')
    return
  }

  ElMessage.success('考核生成成功')
  generateDialogVisible.value = false
  loadAssessments()
}

async function batchGenerate() {
  try {
    await ElMessageBox.confirm(
      canGenerateAll.value
        ? '批量生成将为本年度所有承办人生成季度考核，是否继续？'
        : '批量生成将为本年度本部门所有承办人生成季度考核，是否继续？',
      '批量生成',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    ElMessage.success('批量生成成功')
    loadAssessments()
  } catch (e) {}
}

async function submitAssessment(row) {
  // 承办人只能提交自己的
  if (!canGenerate.value && row.handlerId !== myHandlerId.value) {
    ElMessage.error('您只能提交自己的考核')
    return
  }

  try {
    await ElMessageBox.confirm('确定提交该考核吗？', '提交确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('提交成功')
    loadAssessments()
  } catch (e) {}
}

async function deleteAssessment(row) {
  // 承办人只能删除自己的
  if (!canGenerate.value && row.handlerId !== myHandlerId.value) {
    ElMessage.error('您只能删除自己的考核')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除该考核记录吗？此操作不可恢复！', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    loadAssessments()
  } catch (e) {}
}

function viewDetail(row) {
  router.push(`/app/assessment/detail/${row.id}`)
}

function exportReport(row) {
  ElMessage.success('报告导出中...')
}

function exportData() {
  ElMessage.success('数据导出中...')
}

async function refreshData() {
  await loadAssessments()
  ElMessage.success('刷新完成')
}

// ==================== 辅助方法 ====================

function getAssessmentTypeDesc(type) {
  const types = { ANNUAL: '年度', QUARTERLY: '季度', MONTHLY: '月度' }
  return types[type] || type
}

function getTypeTagType(type) {
  const types = { ANNUAL: 'primary', QUARTERLY: 'success', MONTHLY: 'warning' }
  return types[type] || 'info'
}

function getLevelDesc(level) {
  const levels = { EXCELLENT: '优秀', GOOD: '良好', QUALIFIED: '合格', NEED_IMPROVEMENT: '待改进' }
  return levels[level] || level
}

function getLevelTagType(level) {
  const types = { EXCELLENT: 'success', GOOD: 'warning', QUALIFIED: 'info', NEED_IMPROVEMENT: 'danger' }
  return types[level] || 'info'
}

function getScoreColor(score) {
  if (score >= 90) return '#67c23a'
  if (score >= 75) return '#e6a23c'
  if (score >= 60) return '#409eff'
  return '#f56c6c'
}

function getStatusDesc(status) {
  const statuses = { DRAFT: '草稿', SUBMITTED: '已提交', CONFIRMED: '已确认', ARCHIVED: '已归档' }
  return statuses[status] || status
}

function getStatusType(status) {
  const types = { DRAFT: 'info', SUBMITTED: 'warning', CONFIRMED: 'success', ARCHIVED: '' }
  return types[status] || 'info'
}

function getRankClass(rank) {
  if (rank === 1) return 'rank-gold'
  if (rank === 2) return 'rank-silver'
  if (rank === 3) return 'rank-bronze'
  return ''
}
</script>

<style scoped>
.assessment-container {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  min-height: calc(100vh - 84px);
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left h2 {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 4px 0;
  letter-spacing: 1px;
}

.header-subtitle {
  font-size: 13px;
  color: #909399;
  margin: 0;
  letter-spacing: 0.5px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.primary-btn {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border: none;
  font-weight: 500;
}

.secondary-btn {
  background: #fff;
  border: 1px solid #dcdfe6;
}

.icon-btn {
  padding: 8px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-primary .stat-icon-wrapper { background: linear-gradient(135deg, #ecf5ff, #d9ecff); }
.stat-primary .stat-icon { color: #409eff; }

.stat-success .stat-icon-wrapper { background: linear-gradient(135deg, #f0f9eb, #e1f3d8); }
.stat-success .stat-icon { color: #67c23a; }

.stat-warning .stat-icon-wrapper { background: linear-gradient(135deg, #fdf6ec, #faecd8); }
.stat-warning .stat-icon { color: #e6a23c; }

.stat-info .stat-icon-wrapper { background: linear-gradient(135deg, #f4f4f5, #e9e9eb); }
.stat-info .stat-icon { color: #909399; }

.stat-icon { font-size: 28px; }

.stat-content { flex: 1; }

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-trend {
  position: absolute;
  top: 16px;
  right: 16px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
}

.stat-trend.up {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-trend.down {
  background: #fef0f0;
  color: #f56c6c;
}

/* 快捷功能 */
.quick-entry-section {
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.section-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.section-tag {
  font-size: 11px;
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 8px;
  border-radius: 10px;
  letter-spacing: 0.5px;
}

.quick-entry-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.quick-entry-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.quick-entry-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.quick-entry-card .card-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 0;
}

.quick-entry-card:hover .card-glow { opacity: 0.05; }
.card-intelligent .card-glow { background: linear-gradient(135deg, #667eea, #764ba2); }
.card-self .card-glow { background: linear-gradient(135deg, #f093fb, #f5576c); }
.card-statistics .card-glow { background: linear-gradient(135deg, #4facfe, #00f2fe); }

.card-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.card-intelligent .card-icon-wrapper { background: linear-gradient(135deg, #667eea, #764ba2); }
.card-self .card-icon-wrapper { background: linear-gradient(135deg, #f093fb, #f5576c); }
.card-statistics .card-icon-wrapper { background: linear-gradient(135deg, #4facfe, #00f2fe); }

.card-icon { font-size: 26px; color: #fff; }

.card-info { flex: 1; position: relative; z-index: 1; }

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.card-desc {
  font-size: 13px;
  color: #909399;
}

.card-badge {
  position: absolute;
  top: 12px;
  right: 40px;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 8px;
  background: #fff;
  color: #666;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.card-arrow {
  font-size: 20px;
  color: #c0c4cc;
  transition: transform 0.3s ease;
  position: relative;
  z-index: 1;
}

.quick-entry-card:hover .card-arrow { transform: translateX(4px); color: #409eff; }

/* 筛选区域 */
.filter-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.filter-select { width: 150px; }
.filter-date { width: 240px; }

.filter-right {
  display: flex;
  gap: 12px;
}

.search-btn {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border: none;
}

.reset-btn {
  background: #fff;
  border: 1px solid #dcdfe6;
}

/* 表格区域 */
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.assessment-table {
  border-radius: 8px;
  overflow: hidden;
}

.id-tag {
  font-weight: 600;
  color: #409eff;
}

.period-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.period-time {
  color: #666;
  font-size: 13px;
}

.handler-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.handler-avatar {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  font-weight: 600;
}

.handler-info {
  display: flex;
  flex-direction: column;
}

.handler-name {
  font-weight: 500;
  color: #1a1a2e;
}

.handler-dept {
  font-size: 12px;
  color: #909399;
}

.case-stats {
  display: flex;
  gap: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-weight: 600;
  color: #1a1a2e;
  font-size: 14px;
}

.stat-name {
  font-size: 11px;
  color: #909399;
}

.stat-item.success .stat-num { color: #67c23a; }
.stat-item.warning .stat-num { color: #e6a23c; }

.score-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.score-ring {
  width: 44px;
  height: 44px;
  position: relative;
}

.circular-chart {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.circle-bg {
  fill: none;
  stroke: #eee;
  stroke-width: 3;
}

.circle {
  fill: none;
  stroke-width: 3;
  stroke-linecap: round;
  transition: stroke-dasharray 0.5s ease;
}

.score-value {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 12px;
  font-weight: 700;
  color: #1a1a2e;
}

.no-score {
  color: #c0c4cc;
  font-size: 13px;
}

.rank-tag {
  font-weight: 700;
  font-size: 14px;
  padding: 4px 10px;
  border-radius: 12px;
  background: #f4f4f5;
  color: #666;
}

.rank-gold { background: linear-gradient(135deg, #ffd700, #ffed4a); color: #996600; }
.rank-silver { background: linear-gradient(135deg, #c0c0c0, #e8e8e8); color: #666; }
.rank-bronze { background: linear-gradient(135deg, #cd7f32, #daa06d); color: #fff; }

.no-rank { color: #c0c4cc; }

.status-tag { font-weight: 500; }

.action-buttons {
  display: flex;
  gap: 6px;
  justify-content: center;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 对话框 */
.generate-dialog :deep(.el-dialog) {
  border-radius: 16px;
}

.type-radio {
  display: flex;
  gap: 16px;
}

@media (max-width: 1200px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .quick-entry-cards { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: 1fr; }
  .quick-entry-cards { grid-template-columns: 1fr; }
  .filter-section { flex-direction: column; gap: 16px; }
}
</style>
