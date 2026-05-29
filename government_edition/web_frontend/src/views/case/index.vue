<template>
  <div class="case-management-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">案件管理</h2>
        <el-tag type="info">{{ filteredCases.length }} 个案件</el-tag>
      </div>
      <div class="header-right">
        <el-button @click="exportCases">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
        <el-button type="primary" @click="handleCreateCase">
          <el-icon><Plus /></el-icon>
          新建案件
        </el-button>
      </div>
    </div>

    <!-- 案件阶段流程可视化 -->
    <div class="stage-flow-bar">
      <div class="stage-flow">
        <div 
          v-for="(stage, index) in stageList" 
          :key="stage.value"
          class="stage-item"
          :class="{ 
            'active': currentStage === stage.value,
            'completed': isStageCompleted(stage.value)
          }"
          @click="switchStage(stage.value)"
        >
          <div class="stage-indicator" :style="{ background: stage.color }">
            <el-icon v-if="isStageCompleted(stage.value)"><Check /></el-icon>
            <span v-else>{{ index + 1 }}</span>
          </div>
          <span class="stage-label">{{ stage.label }}</span>
          <div v-if="index < stageList.length - 1" class="stage-connector" :class="{ completed: isStageCompleted(stageList[index + 1].value) }"></div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card" :class="{ active: currentDept === '' }" @click="currentDept = ''">
        <div class="stat-icon" style="background: linear-gradient(135deg, #409eff, #67c23a);">
          <el-icon><FolderOpened /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ totalCases }}</span>
          <span class="stat-label">总案件数</span>
        </div>
      </div>
      <div class="stat-card" :class="{ warning: warningCount > 0 }" @click="currentStatus = 'warning'">
        <div class="stat-icon warning">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value warning">{{ warningCount }}</span>
          <span class="stat-label">预警数</span>
        </div>
      </div>
      <div class="stat-card" :class="{ danger: overdueCount > 0 }" @click="currentStatus = 'overdue'">
        <div class="stat-icon danger">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value danger">{{ overdueCount }}</span>
          <span class="stat-label">已超期</span>
        </div>
      </div>
      <div class="stat-card" @click="currentStatus = 'completed'">
        <div class="stat-icon success">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value success">{{ todayComplete }}</span>
          <span class="stat-label">今日办结</span>
        </div>
      </div>
    </div>

    <!-- 筛选工具栏 -->
    <div class="filter-toolbar">
      <div class="filter-left">
        <el-select v-model="currentDept" placeholder="选择部门" clearable style="width: 160px">
          <el-option v-for="dept in departments" :key="dept" :label="dept" :value="dept" />
        </el-select>
        <el-select v-model="currentStatus" placeholder="办理状态" clearable style="width: 120px">
          <el-option label="全部" value="" />
          <el-option label="办理中" value="processing" />
          <el-option label="即将超期" value="warning" />
          <el-option label="已超期" value="overdue" />
          <el-option label="已完成" value="completed" />
        </el-select>
        <el-select v-model="currentCaseType" placeholder="案件类型" clearable style="width: 120px">
          <el-option label="全部" value="" />
          <el-option label="刑事" value="criminal" />
          <el-option label="民事" value="civil" />
          <el-option label="行政" value="administrative" />
        </el-select>
        <el-select v-model="currentRiskLevel" placeholder="风险等级" clearable style="width: 120px">
          <el-option label="全部" value="" />
          <el-option label="高风险" value="high" />
          <el-option label="中风险" value="medium" />
          <el-option label="低风险" value="low" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 240px"
          clearable
        />
      </div>
      <div class="filter-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索案件编号/名称"
          :prefix-icon="Search"
          clearable
          style="width: 240px"
        />
        <el-button @click="advancedSearchVisible = true">
          <el-icon><Filter /></el-icon>
          高级搜索
        </el-button>
        <el-button :icon="Refresh" circle @click="refreshList" :loading="loading" />
      </div>
    </div>

    <!-- 高级搜索面板 -->
    <AdvancedSearch
      :visible="advancedSearchVisible"
      search-type="case"
      @search="handleAdvancedSearch"
      @close="advancedSearchVisible = false"
    />

    <!-- 批量操作栏 -->
    <transition name="slide-fade">
      <div v-if="selectedCases.length > 0" class="batch-actions-bar">
        <div class="batch-info">
          <el-checkbox 
            :indeterminate="isIndeterminate" 
            v-model="checkAll" 
            @change="handleCheckAllChange"
          >
            已选择 {{ selectedCases.length }} 项
          </el-checkbox>
        </div>
        <div class="batch-buttons">
          <el-button size="small" @click="batchAssign">
            <el-icon><User /></el-icon>
            批量分配
          </el-button>
          <el-button size="small" @click="batchExport">
            <el-icon><Download /></el-icon>
            导出选中
          </el-button>
          <el-button size="small" type="danger" @click="batchDelete">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
          <el-button size="small" text @click="clearSelection">
            取消选择
          </el-button>
        </div>
      </div>
    </transition>

    <!-- 案件列表表格 -->
    <div class="case-table-wrapper">
      <el-table 
        ref="tableRef"
        :data="paginatedCases" 
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: '600' }"
        @row-click="handleRowClick"
        @selection-change="handleSelectionChange"
        stripe
      >
        <el-table-column type="selection" width="50" fixed />
        <el-table-column prop="caseNo" label="案件编号" width="160" sortable>
          <template #default="{ row }">
            <span class="case-no">{{ row.caseNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="caseName" label="案件名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="caseType" label="案件类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getCaseTypeTag(row.caseType)">
              {{ getCaseTypeName(row.caseType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stage" label="当前阶段" width="120">
          <template #default="{ row }">
            <el-tag size="small" :style="{ background: getStageColor(row.stage), color: '#fff', border: 'none' }">
              {{ getStageName(row.stage) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150">
          <template #default="{ row }">
            <div class="progress-cell">
              <el-progress 
                :percentage="row.progress" 
                :color="getProgressColor(row.progress)"
                :stroke-width="10"
              />
              <span class="progress-text">{{ row.progress }}%</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getRiskType(row.riskLevel)" effect="plain">
              {{ row.riskText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="办案人" width="100">
          <template #default="{ row }">
            <el-tooltip :content="row.handler" placement="top">
              <span class="handler-name">{{ row.handler }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="部门" width="120" show-overflow-tooltip />
        <el-table-column prop="daysLeft" label="剩余天数" width="120" sortable>
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.daysLeft < 0, 'text-warning': row.daysLeft >= 0 && row.daysLeft <= 3 }">
              {{ row.daysLeft >= 0 ? `${row.daysLeft}天` : `超期${Math.abs(row.daysLeft)}天` }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="handleViewDetail(row)">
              详情
            </el-button>
            <el-button link type="primary" @click.stop="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="danger" @click.stop="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <div class="pagination-info">
        共 {{ total }} 条记录，每页 {{ pageSize }} 条
      </div>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 批量分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="批量分配案件" width="500px">
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="选择办案人">
          <el-select v-model="assignForm.handlerId" placeholder="请选择办案人" style="width: 100%">
            <el-option v-for="user in handlers" :key="user.id" :label="user.name" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分配说明">
          <el-input v-model="assignForm.note" type="textarea" :rows="3" placeholder="请输入分配说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确认分配</el-button>
      </template>
    </el-dialog>

    <!-- 导出选项对话框 -->
    <el-dialog v-model="exportDialogVisible" title="导出案件" width="400px">
      <el-form label-width="100px">
        <el-form-item label="导出范围">
          <el-radio-group v-model="exportOptions.scope">
            <el-radio label="current">当前筛选结果</el-radio>
            <el-radio label="selected">选中项目</el-radio>
            <el-radio label="all">全部案件</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="导出格式">
          <el-radio-group v-model="exportOptions.format">
            <el-radio label="excel">Excel</el-radio>
            <el-radio label="pdf">PDF</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="导出字段">
          <el-checkbox-group v-model="exportOptions.fields">
            <el-checkbox label="caseNo">案件编号</el-checkbox>
            <el-checkbox label="caseName">案件名称</el-checkbox>
            <el-checkbox label="caseType">案件类型</el-checkbox>
            <el-checkbox label="stage">当前阶段</el-checkbox>
            <el-checkbox label="handler">办案人</el-checkbox>
            <el-checkbox label="department">部门</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmExport">确认导出</el-button>
      </template>
    </el-dialog>

    <!-- 新建/编辑案件对话框 -->
    <el-dialog 
      v-model="caseDialogVisible" 
      :title="isEditMode ? '编辑案件' : '新建案件'" 
      width="600px"
    >
      <el-form ref="caseFormRef" :model="caseForm" :rules="caseFormRules" label-width="100px">
        <el-form-item label="案件编号" prop="caseNo">
          <el-input v-model="caseForm.caseNo" placeholder="请输入案件编号" />
        </el-form-item>
        <el-form-item label="案件名称" prop="caseName">
          <el-input v-model="caseForm.caseName" placeholder="请输入案件名称" />
        </el-form-item>
        <el-form-item label="案件类型" prop="caseType">
          <el-select v-model="caseForm.caseType" placeholder="请选择案件类型" style="width: 100%">
            <el-option label="刑事案件" value="criminal" />
            <el-option label="民事案件" value="civil" />
            <el-option label="行政案件" value="administrative" />
          </el-select>
        </el-form-item>
        <el-form-item label="办案人" prop="handler">
          <el-select v-model="caseForm.handler" placeholder="请选择办案人" style="width: 100%">
            <el-option v-for="user in handlers" :key="user.id" :label="user.name" :value="user.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属部门" prop="department">
          <el-select v-model="caseForm.department" placeholder="请选择部门" style="width: 100%">
            <el-option v-for="dept in departments" :key="dept" :label="dept" :value="dept" />
          </el-select>
        </el-form-item>
        <el-form-item label="案件描述">
          <el-input v-model="caseForm.description" type="textarea" :rows="3" placeholder="请输入案件描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="caseDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCaseForm">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Search, Check, FolderOpened, Warning, Clock, CircleCheck,
  Refresh, Download, Delete, User, Filter
} from '@element-plus/icons-vue'
import AdvancedSearch from '@/components/AdvancedSearch.vue'
import dayjs from 'dayjs'

const router = useRouter()

// 加载状态
const loading = ref(false)
const tableRef = ref(null)

// 案件阶段配置
const stageList = [
  { value: 'all', label: '全部', color: '#909399' },
  { value: 'filing', label: '立案', color: '#409eff' },
  { value: 'trial', label: '审理', color: '#67c23a' },
  { value: 'adjudication', label: '裁判', color: '#e6a23c' },
  { value: 'execution', label: '执行', color: '#f56c6c' }
]

const currentStage = ref('all')
const isStageCompleted = (stageValue) => {
  if (currentStage.value === 'all') return false
  const stageOrder = ['filing', 'trial', 'adjudication', 'execution']
  const currentIndex = stageOrder.indexOf(currentStage.value)
  const targetIndex = stageOrder.indexOf(stageValue)
  return targetIndex < currentIndex
}
const switchStage = (stage) => {
  currentStage.value = stage
}

// 筛选条件
const searchKeyword = ref('')
const currentDept = ref('')
const currentStatus = ref('')
const currentCaseType = ref('')
const currentRiskLevel = ref('')
const dateRange = ref(null)
const departments = ['第一检察部', '第二检察部', '第三检察部', '第四检察部', '第五检察部', '第六检察部', '第七检察部']

// 高级搜索
const advancedSearchVisible = ref(false)

const handleAdvancedSearch = (params) => {
  console.log('高级搜索参数:', params)
  if (params.keyword) {
    searchKeyword.value = params.keyword
  }
  if (params.department) {
    currentDept.value = params.department
  }
  if (params.caseType) {
    currentCaseType.value = params.caseType
  }
  if (params.riskLevel) {
    currentRiskLevel.value = params.riskLevel
  }
  if (params.dateRange) {
    dateRange.value = params.dateRange
  }
  advancedSearchVisible.value = false
}

// 分页
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 统计数据
const totalCases = ref(156)
const warningCount = ref(23)
const overdueCount = ref(8)
const todayComplete = ref(5)

// 选中项
const selectedCases = ref([])
const checkAll = ref(false)
const isIndeterminate = computed(() => selectedCases.value.length > 0 && selectedCases.value.length < paginatedCases.value.length)

// 案件数据
const cases = ref([
  {
    id: '20260415-001',
    caseNo: '〔2026〕J15号',
    caseName: '张三盗窃案',
    caseType: 'criminal',
    stage: 'trial',
    stageName: '审理阶段',
    department: '第一检察部',
    handler: '李检察官',
    riskLevel: 'high',
    riskText: '高风险',
    progress: 75,
    daysLeft: 2,
    status: 'processing',
    updateTime: new Date(Date.now() - 1000 * 60 * 60 * 2)
  },
  {
    id: '20260414-023',
    caseNo: '〔2026〕J14号',
    caseName: '李四故意伤害案',
    caseType: 'criminal',
    stage: 'filing',
    stageName: '受理阶段',
    department: '第二检察部',
    handler: '王检察官',
    riskLevel: 'medium',
    riskText: '中风险',
    progress: 25,
    daysLeft: 5,
    status: 'processing',
    updateTime: new Date(Date.now() - 1000 * 60 * 60 * 5)
  },
  {
    id: '20260413-045',
    caseNo: '〔2026〕J13号',
    caseName: '王五诈骗案',
    caseType: 'criminal',
    stage: 'adjudication',
    stageName: '裁判阶段',
    department: '第三检察部',
    handler: '赵检察官',
    riskLevel: 'low',
    riskText: '低风险',
    progress: 60,
    daysLeft: 12,
    status: 'processing',
    updateTime: new Date(Date.now() - 1000 * 60 * 60 * 24)
  },
  {
    id: '20260412-078',
    caseNo: '〔2026〕J12号',
    caseName: '赵六污染环境案',
    caseType: 'administrative',
    stage: 'execution',
    stageName: '执行阶段',
    department: '第四检察部',
    handler: '孙检察官',
    riskLevel: 'high',
    riskText: '高风险',
    progress: 90,
    daysLeft: -1,
    status: 'overdue',
    updateTime: new Date(Date.now() - 1000 * 60 * 60 * 48)
  },
  {
    id: '20260411-032',
    caseNo: '〔2026〕J11号',
    caseName: '周七合同纠纷案',
    caseType: 'civil',
    stage: 'trial',
    stageName: '审理阶段',
    department: '第五检察部',
    handler: '钱检察官',
    riskLevel: 'low',
    riskText: '低风险',
    progress: 40,
    daysLeft: 18,
    status: 'processing',
    updateTime: new Date(Date.now() - 1000 * 60 * 60 * 72)
  }
])

// 办案人列表
const handlers = [
  { id: 1, name: '李检察官' },
  { id: 2, name: '王检察官' },
  { id: 3, name: '赵检察官' },
  { id: 4, name: '孙检察官' },
  { id: 5, name: '钱检察官' }
]

// 筛选后的案件列表
const filteredCases = computed(() => {
  let result = cases.value

  if (currentStage.value !== 'all') {
    result = result.filter(c => c.stage === currentStage.value)
  }

  if (currentDept.value) {
    result = result.filter(c => c.department === currentDept.value)
  }

  if (currentStatus.value) {
    if (currentStatus.value === 'processing') {
      result = result.filter(c => c.daysLeft > 3)
    } else if (currentStatus.value === 'warning') {
      result = result.filter(c => c.daysLeft > 0 && c.daysLeft <= 3)
    } else if (currentStatus.value === 'overdue') {
      result = result.filter(c => c.daysLeft < 0)
    } else if (currentStatus.value === 'completed') {
      result = result.filter(c => c.progress === 100)
    }
  }

  if (currentCaseType.value) {
    result = result.filter(c => c.caseType === currentCaseType.value)
  }

  if (currentRiskLevel.value) {
    result = result.filter(c => c.riskLevel === currentRiskLevel.value)
  }

  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    result = result.filter(c => {
      const updateTime = new Date(c.updateTime)
      return updateTime >= start && updateTime <= end
    })
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(c =>
      c.caseNo.toLowerCase().includes(keyword) ||
      c.caseName.toLowerCase().includes(keyword)
    )
  }

  total.value = result.length
  return result
})

// 分页后的数据
const paginatedCases = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredCases.value.slice(start, end)
})

// 批量分配
const assignDialogVisible = ref(false)
const assignForm = reactive({
  handlerId: '',
  note: ''
})

// 导出
const exportDialogVisible = ref(false)
const exportOptions = reactive({
  scope: 'current',
  format: 'excel',
  fields: ['caseNo', 'caseName', 'caseType', 'stage', 'handler']
})

// 新建/编辑案件
const caseDialogVisible = ref(false)
const isEditMode = ref(false)
const caseFormRef = ref(null)
const caseForm = reactive({
  caseNo: '',
  caseName: '',
  caseType: '',
  stage: '',
  handler: '',
  department: '',
  description: ''
})

const caseFormRules = {
  caseNo: [{ required: true, message: '请输入案件编号', trigger: 'blur' }],
  caseName: [{ required: true, message: '请输入案件名称', trigger: 'blur' }],
  caseType: [{ required: true, message: '请选择案件类型', trigger: 'change' }],
  handler: [{ required: true, message: '请选择办案人', trigger: 'change' }],
  department: [{ required: true, message: '请选择部门', trigger: 'change' }]
}

// 工具函数
const getCaseTypeName = (type) => {
  const map = { criminal: '刑事', civil: '民事', administrative: '行政' }
  return map[type] || type
}

const getCaseTypeTag = (type) => {
  const map = { criminal: 'danger', civil: 'primary', administrative: 'warning' }
  return map[type] || ''
}

const getStageName = (stage) => {
  const map = { filing: '立案', trial: '审理', adjudication: '裁判', execution: '执行' }
  return map[stage] || stage
}

const getStageColor = (stage) => {
  const map = { filing: '#409eff', trial: '#67c23a', adjudication: '#e6a23c', execution: '#f56c6c' }
  return map[stage] || '#909399'
}

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getProgressColor = (progress) => {
  if (progress >= 100) return '#67c23a'
  if (progress >= 60) return '#409eff'
  if (progress >= 30) return '#e6a23c'
  return '#f56c6c'
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 事件处理
const refreshList = () => {
  loading.value = true
  setTimeout(() => {
    ElMessage.success('刷新成功')
    loading.value = false
  }, 1000)
}

const handleSelectionChange = (selection) => {
  selectedCases.value = selection
}

const handleCheckAllChange = (val) => {
  if (val) {
    tableRef.value?.toggleAllSelection()
  } else {
    tableRef.value?.clearSelection()
  }
}

const clearSelection = () => {
  tableRef.value?.clearSelection()
}

const batchAssign = () => {
  if (selectedCases.value.length === 0) {
    ElMessage.warning('请先选择要分配的案件')
    return
  }
  assignDialogVisible.value = true
}

const submitAssign = () => {
  ElMessage.success(`已成功分配 ${selectedCases.value.length} 个案件`)
  assignDialogVisible.value = false
}

const batchExport = () => {
  exportDialogVisible.value = true
}

const batchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确认删除选中的 ${selectedCases.value.length} 个案件吗？此操作不可恢复。`, 
      '批量删除确认', 
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    ElMessage.success('删除成功')
  } catch {}
}

const exportCases = () => {
  exportDialogVisible.value = true
}

const confirmExport = () => {
  ElMessage.success('导出任务已创建，请在下载中心查看')
  exportDialogVisible.value = false
}

const handleRowClick = (row) => {
  router.push('/app/case-detail-new/' + row.id)
}

const handleViewDetail = (row) => {
  router.push('/app/case-detail-new/' + row.id)
}

const handleEdit = (row) => {
  isEditMode.value = true
  Object.assign(caseForm, row)
  caseDialogVisible.value = true
}

const handleCreateCase = () => {
  isEditMode.value = false
  Object.keys(caseForm).forEach(key => caseForm[key] = '')
  caseDialogVisible.value = true
}

const submitCaseForm = async () => {
  try {
    await caseFormRef.value.validate()
    if (isEditMode.value) {
      ElMessage.success('案件更新成功')
    } else {
      ElMessage.success('案件创建成功')
    }
    caseDialogVisible.value = false
  } catch {}
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除案件 "${row.caseName}" 吗？`, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = cases.value.findIndex(c => c.id === row.id)
    if (index > -1) {
      cases.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  } catch {}
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handlePageChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  total.value = filteredCases.value.length
})
</script>

<style scoped>
.case-management-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100%;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-right {
  display: flex;
  gap: 12px;
}

/* 案件阶段流程可视化 */
.stage-flow-bar {
  background: #fff;
  border-radius: 12px;
  padding: 24px 32px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stage-flow {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
}

.stage-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  flex: 1;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 1;
}

.stage-item:hover {
  transform: translateY(-2px);
}

.stage-indicator {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e0e0e0;
  margin-bottom: 8px;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stage-item.active .stage-indicator {
  transform: scale(1.15);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.stage-item.completed .stage-indicator {
  opacity: 0.7;
}

.stage-indicator span {
  font-size: 18px;
  font-weight: bold;
  color: #fff;
}

.stage-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  transition: all 0.3s;
}

.stage-item.active .stage-label {
  color: #333;
  font-weight: 600;
}

.stage-connector {
  position: absolute;
  top: 24px;
  left: calc(50% + 30px);
  width: calc(100% - 60px);
  height: 4px;
  background: #e0e0e0;
  border-radius: 2px;
  z-index: -1;
  transition: all 0.3s;
}

.stage-connector.completed {
  background: linear-gradient(90deg, #67c23a, #67c23a);
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stat-card.active {
  border-color: #409eff;
}

.stat-card.warning {
  border-color: #e6a23c;
}

.stat-card.danger {
  border-color: #f56c6c;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-icon.warning {
  background: linear-gradient(135deg, #e6a23c, #f56c6c);
}

.stat-icon.danger {
  background: linear-gradient(135deg, #f56c6c, #f78985);
}

.stat-icon.success {
  background: linear-gradient(135deg, #67c23a, #95d475);
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-value.warning {
  color: #e6a23c;
}

.stat-value.danger {
  color: #f56c6c;
}

.stat-value.success {
  color: #67c23a;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

/* 筛选工具栏 */
.filter-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.filter-left {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-right {
  display: flex;
  gap: 12px;
}

/* 批量操作栏 */
.batch-actions-bar {
  background: #ecf5ff;
  border: 1px solid #409eff;
  border-radius: 8px;
  padding: 12px 20px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.batch-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.batch-buttons {
  display: flex;
  gap: 8px;
}

.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s ease-in;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(-10px);
  opacity: 0;
}

/* 表格包装 */
.case-table-wrapper {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 16px;
}

.case-no {
  font-family: monospace;
  color: #606266;
}

.progress-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-text {
  font-size: 12px;
  color: #909399;
  min-width: 36px;
}

.handler-name {
  cursor: pointer;
}

.handler-name:hover {
  color: #409eff;
}

.text-danger {
  color: #f56c6c;
  font-weight: 500;
}

.text-warning {
  color: #e6a23c;
  font-weight: 500;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
}

.pagination-info {
  font-size: 14px;
  color: #606266;
}
</style>
