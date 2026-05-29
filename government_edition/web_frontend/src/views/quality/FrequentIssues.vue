<template>
  <div class="frequent-issues-container">
    <!-- 页面标题区 -->
    <div class="page-header">
      <div class="header-left">
        <h1>多发问题分析</h1>
        <p class="header-desc">多维度统计分析质量问题，追踪问题趋势，为质量改进提供数据支撑</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
        <el-button @click="refreshData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <!-- 筛选条件面板 -->
    <el-card class="filter-panel" shadow="never">
      <div class="filter-grid">
        <div class="filter-item">
          <label>统计周期</label>
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleFilterChange"
          />
        </div>
        <div class="filter-item">
          <label>部门</label>
          <el-select v-model="filterForm.deptId" placeholder="全部部门" clearable @change="handleFilterChange">
            <el-option label="全部部门" :value="null" />
            <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>案件类型</label>
          <el-select v-model="filterForm.caseType" placeholder="全部类型" clearable @change="handleFilterChange">
            <el-option label="全部类型" :value="null" />
            <el-option label="民事案件" value="CIVIL" />
            <el-option label="刑事案件" value="CRIMINAL" />
            <el-option label="行政案件" value="ADMINISTRATIVE" />
            <el-option label="执行案件" value="EXECUTION" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>问题等级</label>
          <el-select v-model="filterForm.issueLevel" placeholder="全部等级" clearable @change="handleFilterChange">
            <el-option label="全部等级" :value="null" />
            <el-option label="严重" value="critical" />
            <el-option label="主要" value="major" />
            <el-option label="次要" value="minor" />
            <el-option label="提示" value="info" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>最低发生次数</label>
          <el-input-number
            v-model="filterForm.minOccurrence"
            :min="1"
            :max="100"
            @change="handleFilterChange"
          />
        </div>
        <div class="filter-actions">
          <el-button type="text" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
    </el-card>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="12" animated />
    </div>

    <!-- 数据展示区域 -->
    <div v-else class="content-area">
      <!-- 核心指标卡片 -->
      <el-row :gutter="20" class="stat-cards">
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card critical">
            <div class="stat-header">
              <div class="stat-icon">
                <el-icon><WarnTriangleFilled /></el-icon>
              </div>
              <div class="stat-trend down">
                <el-icon><Top /></el-icon>
                <span>12%</span>
              </div>
            </div>
            <div class="stat-value">{{ statistics.criticalCount || 0 }}</div>
            <div class="stat-label">严重问题</div>
            <div class="stat-footer">
              <span class="stat-compare">较上月 <span class="down">减少 3</span></span>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card major">
            <div class="stat-header">
              <div class="stat-icon">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="stat-trend up">
                <el-icon><Top /></el-icon>
                <span>5%</span>
              </div>
            </div>
            <div class="stat-value">{{ statistics.majorCount || 0 }}</div>
            <div class="stat-label">主要问题</div>
            <div class="stat-footer">
              <span class="stat-compare">较上月 <span class="up">增加 2</span></span>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card resolution">
            <div class="stat-header">
              <div class="stat-icon">
                <el-icon><CircleCheckFilled /></el-icon>
              </div>
              <div class="stat-trend up">
                <el-icon><Top /></el-icon>
                <span>8%</span>
              </div>
            </div>
            <div class="stat-value">{{ statistics.resolutionRate || 0 }}%</div>
            <div class="stat-label">问题解决率</div>
            <div class="stat-footer">
              <span class="stat-compare">较上月 <span class="up">提升 8%</span></span>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card cases">
            <div class="stat-header">
              <div class="stat-icon">
                <el-icon><FolderOpened /></el-icon>
              </div>
              <div class="stat-trend down">
                <el-icon><Top /></el-icon>
                <span>3%</span>
              </div>
            </div>
            <div class="stat-value">{{ statistics.totalCaseCount || 0 }}</div>
            <div class="stat-label">涉及案件总数</div>
            <div class="stat-footer">
              <span class="stat-compare">平均每案 <span>{{ statistics.avgIssuesPerCase || 0 }}</span> 个问题</span>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 图表分析区域 -->
      <el-row :gutter="20" class="chart-row">
        <!-- 问题趋势图 -->
        <el-col :xs="24" :lg="16">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <div class="card-header">
                <el-icon><TrendCharts /></el-icon>
                <span>问题发生趋势</span>
                <div class="card-actions">
                  <el-radio-group v-model="trendPeriod" size="small" @change="handlePeriodChange">
                    <el-radio-button label="week">本周</el-radio-button>
                    <el-radio-button label="month">本月</el-radio-button>
                    <el-radio-button label="quarter">本季度</el-radio-button>
                  </el-radio-group>
                </div>
              </div>
            </template>
            <div ref="trendChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
        <!-- 问题等级分布 -->
        <el-col :xs="24" :lg="8">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <div class="card-header">
                <el-icon><PieChart /></el-icon>
                <span>等级分布</span>
              </div>
            </template>
            <div ref="levelChartRef" style="height: 300px"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="chart-row">
        <!-- 问题类别分布 -->
        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <div class="card-header">
                <el-icon><DataAnalysis /></el-icon>
                <span>问题类别分布</span>
              </div>
            </template>
            <div ref="categoryChartRef" style="height: 280px"></div>
          </el-card>
        </el-col>
        <!-- 部门问题统计 -->
        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="chart-card">
            <template #header>
              <div class="card-header">
                <el-icon><OfficeBuilding /></el-icon>
                <span>部门问题统计</span>
              </div>
            </template>
            <div ref="deptChartRef" style="height: 280px"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 问题处理状态 -->
      <el-card shadow="never" class="status-card">
        <template #header>
          <div class="card-header">
            <el-icon><List /></el-icon>
            <span>问题处理状态分布</span>
          </div>
        </template>
        <div class="status-grid">
          <div class="status-item" v-for="item in statusDistribution" :key="item.status">
            <div class="status-bar" :style="{ width: item.percentage + '%', background: item.color }"></div>
            <div class="status-info">
              <span class="status-label">{{ item.label }}</span>
              <span class="status-count">{{ item.count }}</span>
              <span class="status-percent">{{ item.percentage }}%</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 高频问题列表 -->
      <el-card shadow="never" class="issue-list-card">
        <template #header>
          <div class="card-header">
            <el-icon><DocumentCopy /></el-icon>
            <span>高频问题清单</span>
            <span class="issue-count-badge">共 {{ issueList.length }} 条问题</span>
            <div class="card-actions">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索问题描述..."
                :prefix-icon="Search"
                clearable
                style="width: 200px"
                size="small"
              />
            </div>
          </div>
        </template>

        <el-table :data="filteredIssueList" stripe style="width: 100%">
          <el-table-column type="index" label="排名" width="70" align="center">
            <template #default="{ $index }">
              <div class="rank-badge" :class="getRankClass($index)">{{ $index + 1 }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="issueCode" label="问题编码" width="120" />
          <el-table-column prop="issueDescription" label="问题描述" min-width="280">
            <template #default="{ row }">
              <div class="issue-desc-cell">
                <span class="issue-desc">{{ row.issueDescription }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="issueLevel" label="等级" width="90" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getLevelTagType(row.issueLevel)" effect="dark">
                {{ getLevelText(row.issueLevel) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="issueCategory" label="类别" width="120">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.issueCategory || '其他' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="occurrenceCount" label="发生次数" width="100" sortable align="center">
            <template #default="{ row }">
              <span class="occurrence-count">
                <el-icon><Warning /></el-icon>
                {{ row.occurrenceCount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="caseCount" label="涉及案件" width="100" sortable align="center" />
          <el-table-column prop="percentage" label="占比" width="80" align="center">
            <template #default="{ row }">
              <el-progress
                :percentage="row.percentage || 0"
                :stroke-width="6"
                :show-text="false"
                :color="getLevelColor(row.issueLevel)"
              />
              <span class="percent-text">{{ row.percentage || 0 }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="resolutionRate" label="解决率" width="100" align="center">
            <template #default="{ row }">
              <el-progress
                type="circle"
                :percentage="row.resolutionRate || 0"
                :width="36"
                :stroke-width="3"
                :color="getResolutionColor(row.resolutionRate)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="lastOccurrenceTime" label="最近发生" width="120" align="center">
            <template #default="{ row }">
              <span class="last-date">{{ formatDate(row.lastOccurrenceTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" size="small" link @click="viewTypicalCases(row)">
                典型案例
              </el-button>
              <el-button type="primary" size="small" link @click="viewIssueDetail(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 问题详情对话框 -->
      <el-dialog
        v-model="detailDialogVisible"
        :title="currentIssue?.issueDescription || '问题详情'"
        width="1000px"
        top="5vh"
        class="detail-dialog"
      >
        <div class="detail-content">
          <!-- 问题基本信息 -->
          <div class="detail-section">
            <div class="section-title">
              <el-icon><InfoFilled /></el-icon>
              基本信息
            </div>
            <el-descriptions :column="3" border class="issue-descriptions">
              <el-descriptions-item label="问题编码">
                <el-tag type="info">{{ currentIssue?.issueCode }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="问题等级">
                <el-tag :type="getLevelTagType(currentIssue?.issueLevel)" effect="dark">
                  {{ getLevelText(currentIssue?.issueLevel) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="问题类别">
                {{ currentIssue?.issueCategory || '其他' }}
              </el-descriptions-item>
              <el-descriptions-item label="发生次数">
                <span class="highlight-value">{{ currentIssue?.occurrenceCount }}</span> 次
              </el-descriptions-item>
              <el-descriptions-item label="涉及案件数">
                <span class="highlight-value">{{ currentIssue?.caseCount }}</span> 件
              </el-descriptions-item>
              <el-descriptions-item label="占比">
                <el-progress
                  :percentage="currentIssue?.percentage || 0"
                  :stroke-width="8"
                  :show-text="true"
                  style="width: 120px"
                />
              </el-descriptions-item>
              <el-descriptions-item label="法律依据" :span="3">
                <div class="legal-basis">{{ currentIssue?.legalBasis || '暂无明确法律依据' }}</div>
              </el-descriptions-item>
              <el-descriptions-item label="整改建议" :span="3">
                <div class="suggestion">{{ currentIssue?.suggestion || '暂无整改建议' }}</div>
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 统计数据 -->
          <div class="detail-section">
            <div class="section-title">
              <el-icon><DataLine /></el-icon>
              统计分析
            </div>
            <el-row :gutter="20">
              <el-col :span="8">
                <div class="mini-stat">
                  <div class="mini-stat-value">{{ currentIssue?.avgResolutionDays || 0 }}</div>
                  <div class="mini-stat-label">平均解决天数</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="mini-stat">
                  <div class="mini-stat-value">{{ currentIssue?.resolutionRate || 0 }}%</div>
                  <div class="mini-stat-label">问题解决率</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="mini-stat">
                  <div class="mini-stat-value">{{ currentIssue?.recurrenceRate || 0 }}%</div>
                  <div class="mini-stat-label">复发率</div>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- 典型案例列表 -->
          <div class="detail-section">
            <div class="section-title">
              <el-icon><Collection /></el-icon>
              典型案例
              <span class="section-hint">点击查看详情</span>
            </div>
            <el-table :data="typicalCases" stripe style="width: 100%">
              <el-table-column prop="caseName" label="案件名称" min-width="200">
                <template #default="{ row }">
                  <el-link type="primary" @click="viewCaseDetail(row)">{{ row.caseName }}</el-link>
                </template>
              </el-table-column>
              <el-table-column prop="caseNo" label="案号" width="160" />
              <el-table-column prop="caseType" label="案件类型" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ getCaseTypeText(row.caseType) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="deptName" label="所属部门" width="120" />
              <el-table-column prop="qualityScore" label="质量评分" width="100" align="center">
                <template #default="{ row }">
                  <el-rate
                    v-model="row.qualityScore"
                    disabled
                    :max="10"
                    :show-score="true"
                    :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="issueStatus" label="问题状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag size="small" :type="getStatusTagType(row.issueStatus)">
                    {{ getStatusText(row.issueStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="发现时间" width="120" align="center">
                <template #default="{ row }">
                  {{ formatDate(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Download,
  Refresh,
  WarnTriangleFilled,
  WarningFilled,
  CircleCheckFilled,
  FolderOpened,
  TrendCharts,
  PieChart,
  DataAnalysis,
  OfficeBuilding,
  List,
  DocumentCopy,
  Search,
  Top,
  InfoFilled,
  DataLine,
  Collection,
  Warning
} from '@element-plus/icons-vue'
import { getFrequentIssuesSummary, getFrequentIssuesList, getTypicalCases } from '@/api/frequentIssue'

const router = useRouter()

// 加载状态
const loading = ref(false)

// 搜索关键词
const searchKeyword = ref('')

// 趋势周期
const trendPeriod = ref('month')

// 筛选表单
const filterForm = reactive({
  dateRange: [],
  deptId: null,
  caseType: null,
  issueLevel: null,
  minOccurrence: 2
})

// 部门列表
const deptList = ref([
  { id: 1, name: '第一检察部' },
  { id: 2, name: '第二检察部' },
  { id: 3, name: '第三检察部' },
  { id: 4, name: '第四检察部' },
  { id: 5, name: '第五检察部' }
])

// 统计数据
const statistics = reactive({
  criticalCount: 0,
  majorCount: 0,
  minorCount: 0,
  totalCaseCount: 0,
  resolutionRate: 0,
  avgIssuesPerCase: 0
})

// 问题列表
const issueList = ref([])

// 状态分布数据
const statusDistribution = ref([
  { status: 'OPEN', label: '待处理', count: 0, percentage: 0, color: '#f56c6c' },
  { status: 'IN_PROGRESS', label: '处理中', count: 0, percentage: 0, color: '#e6a23c' },
  { status: 'RESOLVED', label: '已解决', count: 0, percentage: 0, color: '#67c23a' },
  { status: 'IGNORED', label: '已忽略', count: 0, percentage: 0, color: '#909399' },
  { status: 'CLOSED', label: '已关闭', count: 0, percentage: 0, color: '#409eff' }
])

// 图表引用
const trendChartRef = ref(null)
const levelChartRef = ref(null)
const categoryChartRef = ref(null)
const deptChartRef = ref(null)

// 详情对话框
const detailDialogVisible = ref(false)
const currentIssue = ref(null)
const typicalCases = ref([])

// 过滤后的问题列表
const filteredIssueList = computed(() => {
  if (!searchKeyword.value) return issueList.value
  return issueList.value.filter(item =>
    item.issueDescription?.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
    item.issueCode?.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

// 获取汇总数据
const fetchSummaryData = async () => {
  try {
    const params = {
      startDate: filterForm.dateRange?.[0] || null,
      endDate: filterForm.dateRange?.[1] || null,
      deptId: filterForm.deptId,
      caseType: filterForm.caseType
    }
    const res = await getFrequentIssuesSummary(params)
    if (res.code === 200 && res.data) {
      updateStatistics(res.data)
      issueList.value = res.data.frequentIssues || []
      updateStatusDistribution(res.data.statusDistribution || [])

      nextTick(() => {
        renderTrendChart(res.data.trendData || generateMockTrendData())
        renderLevelChart(res.data.levelDistribution || generateMockLevelData())
        renderCategoryChart(res.data.categoryDistribution || generateMockCategoryData())
        renderDeptChart(res.data.deptDistribution || generateMockDeptData())
      })
    } else {
      // API 返回非成功状态，使用模拟数据
      loadMockData()
    }
  } catch (error) {
    console.warn('获取汇总数据失败，使用模拟数据:', error)
    // API 调用失败时使用模拟数据作为演示
    loadMockData()
  }
}

// 加载模拟数据
const loadMockData = () => {
  statistics.criticalCount = 18
  statistics.majorCount = 42
  statistics.minorCount = 67
  statistics.totalCaseCount = 156
  statistics.resolutionRate = 76
  statistics.avgIssuesPerCase = 3.2

  issueList.value = generateMockIssueList()

  statusDistribution.value = [
    { status: 'OPEN', label: '待处理', count: 23, percentage: 18, color: '#f56c6c' },
    { status: 'IN_PROGRESS', label: '处理中', count: 35, percentage: 27, color: '#e6a23c' },
    { status: 'RESOLVED', label: '已解决', count: 58, percentage: 45, color: '#67c23a' },
    { status: 'IGNORED', label: '已忽略', count: 8, percentage: 6, color: '#909399' },
    { status: 'CLOSED', label: '已关闭', count: 5, percentage: 4, color: '#409eff' }
  ]

  nextTick(() => {
    renderTrendChart(generateMockTrendData())
    renderLevelChart(generateMockLevelData())
    renderCategoryChart(generateMockCategoryData())
    renderDeptChart(generateMockDeptData())
  })
}

// 生成模拟问题列表
const generateMockIssueList = () => [
  {
    issueCode: 'QI-001',
    issueDescription: '案卡信息填写不完整，缺少关键要素',
    issueLevel: 'critical',
    issueCategory: '案卡规范',
    occurrenceCount: 45,
    caseCount: 38,
    percentage: 12.5,
    resolutionRate: 82,
    lastOccurrenceTime: '2026-04-20',
    legalBasis: '《人民检察院案件管理工作规定》第三十二条',
    suggestion: '加强对案卡填写的培训，完善案卡必填项校验功能'
  },
  {
    issueCode: 'QI-002',
    issueDescription: '法律文书格式不规范，引用法条不准确',
    issueLevel: 'major',
    issueCategory: '文书规范',
    occurrenceCount: 38,
    caseCount: 32,
    percentage: 10.6,
    resolutionRate: 75,
    lastOccurrenceTime: '2026-04-18',
    legalBasis: '《人民检察院法律文书格式样本》',
    suggestion: '提供文书模板，建立法条自动引用功能'
  },
  {
    issueCode: 'QI-003',
    issueDescription: '案件超期办理，未在规定时限内完成',
    issueLevel: 'critical',
    issueCategory: '时限管理',
    occurrenceCount: 32,
    caseCount: 32,
    percentage: 8.9,
    resolutionRate: 68,
    lastOccurrenceTime: '2026-04-22',
    legalBasis: '《刑事诉讼法》第一百七十二条',
    suggestion: '设置办案期限预警，建立自动提醒机制'
  },
  {
    issueCode: 'QI-004',
    issueDescription: '证据材料收集不全面，关键证据缺失',
    issueLevel: 'critical',
    issueCategory: '证据材料',
    occurrenceCount: 28,
    caseCount: 25,
    percentage: 7.8,
    resolutionRate: 71,
    lastOccurrenceTime: '2026-04-19',
    legalBasis: '《刑事诉讼法》第五十条',
    suggestion: '制定证据收集清单，完善证据审查标准'
  },
  {
    issueCode: 'QI-005',
    issueDescription: '案件讨论记录不规范，缺少关键意见',
    issueLevel: 'major',
    issueCategory: '程序合规',
    occurrenceCount: 25,
    caseCount: 22,
    percentage: 6.9,
    resolutionRate: 88,
    lastOccurrenceTime: '2026-04-17',
    legalBasis: '《人民检察院案件管理工作规定》第二十八条',
    suggestion: '规范案件讨论记录格式，建立模板机制'
  },
  {
    issueCode: 'QI-006',
    issueDescription: '涉案财物处理不及时，保管不规范',
    issueLevel: 'major',
    issueCategory: '财物管理',
    occurrenceCount: 22,
    caseCount: 20,
    percentage: 6.1,
    resolutionRate: 65,
    lastOccurrenceTime: '2026-04-21',
    legalBasis: '《人民检察院涉案财物管理规定》',
    suggestion: '建立财物处置台账，定期清理检查机制'
  },
  {
    issueCode: 'QI-007',
    issueDescription: '案件信息公开不及时，信息填写错误',
    issueLevel: 'minor',
    issueCategory: '信息公开',
    occurrenceCount: 18,
    caseCount: 18,
    percentage: 5.0,
    resolutionRate: 95,
    lastOccurrenceTime: '2026-04-15',
    legalBasis: '《人民检察院案件信息公开工作规定》',
    suggestion: '优化信息公开流程，增加自动校验功能'
  },
  {
    issueCode: 'QI-008',
    issueDescription: '程序性审批不完整，缺少必要的审批环节',
    issueLevel: 'major',
    issueCategory: '程序合规',
    occurrenceCount: 16,
    caseCount: 15,
    percentage: 4.4,
    resolutionRate: 78,
    lastOccurrenceTime: '2026-04-16',
    legalBasis: '《人民检察院办案组织设置及运行办法》',
    suggestion: '完善审批流程清单，设置流程节点提醒'
  },
  {
    issueCode: 'QI-009',
    issueDescription: '涉案人员信息录入错误，身份核实不严',
    issueLevel: 'minor',
    issueCategory: '信息准确',
    occurrenceCount: 14,
    caseCount: 14,
    percentage: 3.9,
    resolutionRate: 92,
    lastOccurrenceTime: '2026-04-14',
    legalBasis: '《人民检察院案件管理工作规定》第十五条',
    suggestion: '加强信息核对培训，与公安户籍系统对接'
  },
  {
    issueCode: 'QI-010',
    issueDescription: '归档材料不齐全，卷宗装订不规范',
    issueLevel: 'minor',
    issueCategory: '档案管理',
    occurrenceCount: 12,
    caseCount: 12,
    percentage: 3.3,
    resolutionRate: 96,
    lastOccurrenceTime: '2026-04-13',
    legalBasis: '《人民检察院诉讼档案管理办法》',
    suggestion: '制定归档检查清单，定期开展归档质量评查'
  }
]

// 更新统计数据
const updateStatistics = (data) => {
  const levelMap = {}
  if (data.levelDistribution) {
    data.levelDistribution.forEach(item => {
      levelMap[item.level] = item.count
    })
  }

  statistics.criticalCount = levelMap['critical'] || 0
  statistics.majorCount = levelMap['major'] || 0
  statistics.minorCount = (levelMap['minor'] || 0) + (levelMap['info'] || 0)
  statistics.totalCaseCount = data.frequentIssues?.reduce((sum, item) => sum + (item.caseCount || 0), 0) || 0
  statistics.resolutionRate = data.resolutionRate || 0
  statistics.avgIssuesPerCase = data.avgIssuesPerCase || 0
}

// 更新状态分布
const updateStatusDistribution = (data) => {
  const total = data.reduce((sum, item) => sum + item.count, 0)
  const statusMap = {
    OPEN: { label: '待处理', color: '#f56c6c' },
    IN_PROGRESS: { label: '处理中', color: '#e6a23c' },
    RESOLVED: { label: '已解决', color: '#67c23a' },
    IGNORED: { label: '已忽略', color: '#909399' },
    CLOSED: { label: '已关闭', color: '#409eff' }
  }

  statusDistribution.value = data.map(item => ({
    ...item,
    label: statusMap[item.status]?.label || item.status,
    color: statusMap[item.status]?.color || '#909399',
    percentage: total > 0 ? Math.round((item.count / total) * 100) : 0
  }))
}

// 生成模拟趋势数据
const generateMockTrendData = () => {
  const days = 30
  const data = []
  for (let i = 0; i < days; i++) {
    const date = new Date()
    date.setDate(date.getDate() - (days - 1 - i))
    data.push({
      date: date.toISOString().split('T')[0],
      critical: Math.floor(Math.random() * 5) + 1,
      major: Math.floor(Math.random() * 10) + 3,
      minor: Math.floor(Math.random() * 15) + 5
    })
  }
  return data
}

// 生成模拟类别数据
const generateMockCategoryData = () => [
  { category: '程序合规', count: 45 },
  { category: '证据材料', count: 32 },
  { category: '文书规范', count: 38 },
  { category: '时限管理', count: 32 },
  { category: '案卡规范', count: 45 },
  { category: '财物管理', count: 22 },
  { category: '信息公开', count: 18 },
  { category: '档案管理', count: 12 },
  { category: '其他', count: 16 }
]

// 生成模拟等级分布数据
const generateMockLevelData = () => [
  { level: 'critical', count: 18 },
  { level: 'major', count: 42 },
  { level: 'minor', count: 67 },
  { level: 'info', count: 23 }
]

// 生成模拟部门数据
const generateMockDeptData = () => [
  { deptName: '第一检察部', critical: 5, major: 12, minor: 18 },
  { deptName: '第二检察部', critical: 3, major: 8, minor: 15 },
  { deptName: '第三检察部', critical: 7, major: 15, minor: 22 },
  { deptName: '第四检察部', critical: 2, major: 6, minor: 10 },
  { deptName: '第五检察部', critical: 4, major: 10, minor: 14 }
]

// 渲染趋势图
const renderTrendChart = (data) => {
  if (!trendChartRef.value) return
  const chart = echarts.init(trendChartRef.value)

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['严重', '主要', '次要'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      top: '10%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.date),
      boundaryGap: false,
      axisLabel: {
        interval: 6,
        rotate: 0,
        formatter: (value) => value.substring(5)
      }
    },
    yAxis: {
      type: 'value',
      name: '问题数量'
    },
    series: [
      {
        name: '严重',
        type: 'line',
        data: data.map(item => item.critical),
        smooth: true,
        lineStyle: { width: 2 },
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#f56c6c' }
      },
      {
        name: '主要',
        type: 'line',
        data: data.map(item => item.major),
        smooth: true,
        lineStyle: { width: 2 },
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#e6a23c' }
      },
      {
        name: '次要',
        type: 'line',
        data: data.map(item => item.minor),
        smooth: true,
        lineStyle: { width: 2 },
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#409eff' }
      }
    ]
  })
}

// 渲染等级分布图
const renderLevelChart = (data) => {
  if (!levelChartRef.value) return
  const chart = echarts.init(levelChartRef.value)

  const levelMap = {
    critical: '严重',
    major: '主要',
    minor: '次要',
    info: '提示'
  }

  const chartData = data.map(item => ({
    name: levelMap[item.level] || item.level,
    value: item.count
  }))

  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      itemWidth: 12,
      itemHeight: 12
    },
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold'
        }
      },
      data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1 }],
      color: ['#f56c6c', '#e6a23c', '#409eff', '#909399']
    }]
  })
}

// 渲染类别分布图
const renderCategoryChart = (data) => {
  if (!categoryChartRef.value) return
  const chart = echarts.init(categoryChartRef.value)

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.category),
      axisLabel: {
        interval: 0,
        rotate: 0,
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      name: '问题数'
    },
    series: [{
      type: 'bar',
      data: data.map((item, index) => ({
        value: item.count,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#66b1ff' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      })),
      barWidth: '50%',
      label: {
        show: true,
        position: 'top',
        fontSize: 11
      }
    }]
  })
}

// 渲染部门分布图
const renderDeptChart = (data) => {
  if (!deptChartRef.value) return
  const chart = echarts.init(deptChartRef.value)

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['严重', '主要', '次要'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.deptName),
      axisLabel: {
        interval: 0,
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      name: '问题数'
    },
    series: [
      {
        name: '严重',
        type: 'bar',
        data: data.map(item => item.critical),
        stack: 'total',
        itemStyle: { color: '#f56c6c' },
        barWidth: '40%'
      },
      {
        name: '主要',
        type: 'bar',
        data: data.map(item => item.major),
        stack: 'total',
        itemStyle: { color: '#e6a23c' }
      },
      {
        name: '次要',
        type: 'bar',
        data: data.map(item => item.minor),
        stack: 'total',
        itemStyle: { color: '#409eff' }
      }
    ]
  })
}

// 导出报告
const exportReport = async () => {
  try {
    await ElMessageBox.confirm('确认导出当前筛选条件下的问题报告？', '导出报告', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('报告导出功能开发中...')
  } catch {
    // 用户取消
  }
}

// 刷新数据
const refreshData = async () => {
  loading.value = true
  try {
    await fetchSummaryData()
    ElMessage.success('数据刷新成功')
  } finally {
    loading.value = false
  }
}

// 筛选条件变化
const handleFilterChange = () => {
  fetchSummaryData()
}

// 重置筛选
const resetFilters = () => {
  filterForm.dateRange = []
  filterForm.deptId = null
  filterForm.caseType = null
  filterForm.issueLevel = null
  filterForm.minOccurrence = 2
  fetchSummaryData()
}

// 周期变化
const handlePeriodChange = () => {
  fetchSummaryData()
}

// 查看典型案例
const viewTypicalCases = async (row) => {
  currentIssue.value = row
  detailDialogVisible.value = true

  try {
    const res = await getTypicalCases({ issueCode: row.issueCode, limit: 10 })
    if (res.code === 200) {
      typicalCases.value = res.data || []
    }
  } catch (error) {
    console.error('获取典型案例失败:', error)
    typicalCases.value = []
  }
}

// 查看问题详情
const viewIssueDetail = (row) => {
  viewTypicalCases(row)
}

// 查看案件详情
const viewCaseDetail = (row) => {
  router.push({
    path: '/case/detail',
    query: { id: row.caseId }
  })
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 获取问题等级文本
const getLevelText = (level) => {
  const map = { critical: '严重', major: '主要', minor: '次要', info: '提示' }
  return map[level] || level || '未知'
}

// 获取问题等级标签类型
const getLevelTagType = (level) => {
  const map = { critical: 'danger', major: 'warning', minor: 'info', info: '' }
  return map[level] || ''
}

// 获取问题等级颜色
const getLevelColor = (level) => {
  const map = { critical: '#f56c6c', major: '#e6a23c', minor: '#409eff', info: '#909399' }
  return map[level] || '#909399'
}

// 获取排名样式类
const getRankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return ''
}

// 获取案件类型文本
const getCaseTypeText = (type) => {
  const map = { CIVIL: '民事', CRIMINAL: '刑事', ADMINISTRATIVE: '行政', EXECUTION: '执行' }
  return map[type] || type || '-'
}

// 获取解决率颜色
const getResolutionColor = (rate) => {
  if (rate >= 80) return '#67c23a'
  if (rate >= 50) return '#e6a23c'
  return '#f56c6c'
}

// 获取问题状态文本
const getStatusText = (status) => {
  const map = { OPEN: '待处理', IN_PROGRESS: '处理中', RESOLVED: '已解决', IGNORED: '已忽略', CLOSED: '已关闭' }
  return map[status] || status || '-'
}

// 获取问题状态标签类型
const getStatusTagType = (status) => {
  const map = { OPEN: 'danger', IN_PROGRESS: 'warning', RESOLVED: 'success', IGNORED: 'info', CLOSED: '' }
  return map[status] || ''
}

// 组件挂载
onMounted(() => {
  fetchSummaryData()

  window.addEventListener('resize', () => {
    const charts = [trendChartRef.value, levelChartRef.value, categoryChartRef.value, deptChartRef.value]
    charts.forEach(chartRef => {
      if (chartRef) echarts.getInstanceByDom(chartRef)?.resize()
    })
  })
})
</script>

<style scoped>
.frequent-issues-container {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border-radius: 12px;
  color: #fff;
}

.page-header h1 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.header-actions .el-button {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
}

.header-actions .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 筛选面板 */
.filter-panel {
  margin-bottom: 20px;
  border-radius: 12px;
}

.filter-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-end;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-item label {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.filter-actions {
  margin-left: auto;
}

/* 加载状态 */
.loading-container {
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  margin-bottom: 20px;
}

/* 内容区域 */
.content-area {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 统计卡片 */
.stat-cards .el-col {
  margin-bottom: 16px;
}

.stat-card {
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
}

.stat-card.critical::before { background: linear-gradient(90deg, #f56c6c, #e04040); }
.stat-card.major::before { background: linear-gradient(90deg, #e6a23c, #d4900f); }
.stat-card.resolution::before { background: linear-gradient(90deg, #67c23a, #4caf50); }
.stat-card.cases::before { background: linear-gradient(90deg, #409eff, #337ecc); }

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
}

.stat-card.critical .stat-icon { background: linear-gradient(135deg, #f56c6c, #e04040); }
.stat-card.major .stat-icon { background: linear-gradient(135deg, #e6a23c, #d4900f); }
.stat-card.resolution .stat-icon { background: linear-gradient(135deg, #67c23a, #4caf50); }
.stat-card.cases .stat-icon { background: linear-gradient(135deg, #409eff, #337ecc); }

.stat-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
}

.stat-trend.up {
  color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
}

.stat-trend.down {
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.1);
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 12px;
}

.stat-footer {
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.stat-compare {
  font-size: 12px;
  color: #909399;
}

.stat-compare .up { color: #67c23a; font-weight: 600; }
.stat-compare .down { color: #f56c6c; font-weight: 600; }

/* 图表区域 */
.chart-card {
  border-radius: 12px;
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 15px;
}

.card-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 状态卡片 */
.status-card {
  border-radius: 12px;
}

.status-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-item {
  position: relative;
}

.status-bar {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  opacity: 0.15;
  border-radius: 8px;
  transition: width 0.5s ease;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  background: #fafafa;
  border-radius: 8px;
  position: relative;
  z-index: 1;
}

.status-label {
  font-weight: 500;
  min-width: 80px;
}

.status-count {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  min-width: 60px;
}

.status-percent {
  font-size: 14px;
  color: #909399;
  margin-left: auto;
}

/* 问题列表卡片 */
.issue-list-card {
  border-radius: 12px;
}

.issue-count-badge {
  margin-left: 12px;
  padding: 2px 10px;
  background: #f0f2f5;
  border-radius: 10px;
  font-size: 12px;
  color: #909399;
  font-weight: normal;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  font-weight: 600;
  font-size: 12px;
  background: #f0f2f5;
  color: #606266;
}

.rank-badge.rank-gold {
  background: linear-gradient(135deg, #ffd700, #ffb800);
  color: #fff;
}

.rank-badge.rank-silver {
  background: linear-gradient(135deg, #c0c0c0, #a8a8a8);
  color: #fff;
}

.rank-badge.rank-bronze {
  background: linear-gradient(135deg, #cd7f32, #b8690f);
  color: #fff;
}

.issue-desc-cell {
  display: flex;
  align-items: center;
}

.issue-desc {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.occurrence-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 600;
  color: #e6a23c;
}

.percent-text {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.last-date {
  font-size: 13px;
  color: #606266;
}

/* 详情对话框 */
.detail-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
  padding: 16px 20px;
  margin: 0;
}

.detail-dialog :deep(.el-dialog__title) {
  color: #fff;
}

.detail-dialog :deep(.el-dialog__close) {
  color: #fff;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-section {
  background: #fafbfc;
  border-radius: 12px;
  padding: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.section-title .el-icon {
  color: #409eff;
}

.section-hint {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
  margin-left: 8px;
}

.issue-descriptions {
  margin-bottom: 0;
}

.highlight-value {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
}

.legal-basis,
.suggestion {
  padding: 12px;
  background: #fff;
  border-radius: 6px;
  border-left: 3px solid #409eff;
  color: #606266;
  line-height: 1.6;
}

.mini-stat {
  text-align: center;
  padding: 20px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.mini-stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 8px;
}

.mini-stat-label {
  font-size: 13px;
  color: #909399;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .frequent-issues-container {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .filter-grid {
    flex-direction: column;
  }

  .filter-actions {
    margin-left: 0;
  }

  .stat-card {
    padding: 16px;
  }

  .stat-value {
    font-size: 26px;
  }
}
</style>
