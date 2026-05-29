<template>
  <div class="admin-dashboard">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <div class="header-left">
        <h1>{{ isDeptView ? '部门案件看板' : '全院案件看板' }}</h1>
        <el-tag :type="isDeptView ? 'success' : 'primary'" size="large">
          {{ isDeptView ? currentDeptName : '全院视图' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
          style="margin-right: 16px"
        />
        <div class="current-time">{{ currentTime }}</div>
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="top-stats">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card total-cases">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCases }}</div>
              <div class="stat-label">在办案件总数</div>
              <div class="stat-trend up">
                <el-icon><TrendCharts /></el-icon>
                +{{ stats.casesTrend }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning-cases">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.warningCount }}</div>
              <div class="stat-label">预警案件数</div>
              <div class="stat-trend" :class="stats.warningTrend > 0 ? 'down' : 'up'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.warningTrend > 0 ? '+' : '' }}{{ stats.warningTrend }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card overdue-cases">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.overdueCount }}</div>
              <div class="stat-label">超期案件数</div>
              <div class="stat-trend" :class="stats.overdueTrend > 0 ? 'down' : 'up'">
                <el-icon><TrendCharts /></el-icon>
                {{ stats.overdueTrend > 0 ? '+' : '' }}{{ stats.overdueTrend }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card completed-cases">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedCases }}</div>
              <div class="stat-label">本月结案数</div>
              <div class="stat-trend up">
                <el-icon><TrendCharts /></el-icon>
                +{{ stats.completedTrend }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：案件类型分布 + 案件办理进度 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 案件类型分布饼图 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>案件类型分布</span>
              <el-radio-group v-model="caseTypeView" size="small">
                <el-radio-button label="count">数量</el-radio-button>
                <el-radio-button label="trend">趋势</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="caseTypePieRef" style="height: 280px"></div>
          <div class="case-type-legend">
            <div
              v-for="item in caseTypeDistribution"
              :key="item.type"
              class="legend-item"
              @click="handleCaseTypeClick(item)"
            >
              <span class="legend-dot" :style="{ background: item.color }"></span>
              <span class="legend-name">{{ item.type }}</span>
              <span class="legend-count">{{ item.count }}件</span>
              <span class="legend-percent">{{ item.percent }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 案件办理进度（流程节点） -->
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>案件办理进度</span>
              <el-tag type="info">共 {{ stats.totalCases }} 件案件</el-tag>
            </div>
          </template>
          <div class="flow-nodes">
            <div v-for="(node, index) in flowNodes" :key="node.name" class="flow-node-wrapper">
              <div
                class="flow-node"
                :class="{
                  'active': node.count > 0,
                  'warning': node.warningCount > 0,
                  'overdue': node.overdueCount > 0
                }"
              >
                <div class="node-icon">
                  <el-icon><component :is="node.icon" /></el-icon>
                </div>
                <div class="node-info">
                  <div class="node-name">{{ node.name }}</div>
                  <div class="node-count">{{ node.count }}件</div>
                  <div v-if="node.warningCount > 0" class="node-warning">
                    <el-icon><Warning /></el-icon>
                    {{ node.warningCount }}件预警
                  </div>
                  <div v-if="node.overdueCount > 0" class="node-overdue">
                    <el-icon><Clock /></el-icon>
                    {{ node.overdueCount }}件超期
                  </div>
                </div>
              </div>
              <div v-if="index < flowNodes.length - 1" class="flow-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </div>
          <div class="node-legend">
            <span class="legend-item"><span class="dot normal"></span> 正常</span>
            <span class="legend-item"><span class="dot warning"></span> 有预警</span>
            <span class="legend-item"><span class="dot overdue"></span> 有超期</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行：预警/超期案件详情 + 涉案财物概览 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 预警/超期案件列表 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预警/超期案件</span>
              <el-radio-group v-model="warningFilter" size="small">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="warning">预警</el-radio-button>
                <el-radio-button label="overdue">超期</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <el-table :data="filteredWarningCases" style="width: 100%" max-height="320">
            <el-table-column prop="caseNo" label="案件编号" width="130" />
            <el-table-column prop="caseName" label="案件名称" />
            <el-table-column prop="stage" label="当前节点" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="getStageTagType(row.stage)">{{ row.stage }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handler" label="承办人" width="90" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="row.isOverdue ? 'danger' : 'warning'">
                  {{ row.isOverdue ? '超期' : '预警' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="剩余" width="70">
              <template #default="{ row }">
                <span :class="row.remainingDays <= 0 ? 'text-danger' : ''">
                  {{ row.remainingDays }}天
                </span>
              </template>
            </el-table-column>
          </el-table>
          <div class="table-footer">
            <span>共 {{ filteredWarningCases.length }} 条记录</span>
            <el-button link type="primary" @click="handleViewAllWarnings">查看全部</el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 涉案财物概览 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>涉案财物概览</span>
              <div class="asset-total">
                <span class="label">财物总价值：</span>
                <span class="value">¥ {{ formatNumber(assetStats.totalValue) }}</span>
              </div>
            </div>
          </template>

          <!-- 财物状态分布 -->
          <div class="asset-overview">
            <el-row :gutter="16">
              <el-col :span="8">
                <div class="asset-stat-item frozen">
                  <div class="stat-icon"><el-icon><Lock /></el-icon></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ assetStats.frozenCount }}</div>
                    <div class="stat-label">已冻结</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="asset-stat-item seized">
                  <div class="stat-icon"><el-icon><Box /></el-icon></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ assetStats.seizedCount }}</div>
                    <div class="stat-label">已扣押</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="asset-stat-item pending">
                  <div class="stat-icon"><el-icon><Clock /></el-icon></div>
                  <div class="stat-info">
                    <div class="stat-value">{{ assetStats.pendingCount }}</div>
                    <div class="stat-label">待处理</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- 财物类型分布 -->
          <div ref="assetPieRef" style="height: 180px"></div>

          <div class="asset-list">
            <div class="list-title">涉案财物明细</div>
            <div class="asset-item-list">
              <div v-for="asset in topAssets" :key="asset.id" class="asset-item">
                <div class="asset-info">
                  <el-tag size="small" :type="getAssetTagType(asset.status)">{{ asset.status }}</el-tag>
                  <span class="asset-name">{{ asset.name }}</span>
                </div>
                <div class="asset-meta">
                  <span class="asset-case">{{ asset.caseName }}</span>
                  <span class="asset-handler">{{ asset.handler }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第四行：部门案件分布 + 承办人工作量 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 各部门案件分布 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>各部门案件分布</span>
              <el-button link type="primary" @click="handleDeptCompare">部门对比</el-button>
            </div>
          </template>
          <div ref="deptBarRef" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 承办人工作量排名 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>承办人工作量排名</span>
              <el-select v-model="rankType" size="small" style="width: 120px">
                <el-option label="办案数量" value="count" />
                <el-option label="预警数量" value="warning" />
              </el-select>
            </div>
          </template>
          <div class="handler-ranking">
            <div
              v-for="(handler, index) in handlerRanking"
              :key="handler.id"
              class="ranking-item"
              @click="handleHandlerClick(handler)"
            >
              <div class="rank-badge" :class="getRankClass(index)">{{ index + 1 }}</div>
              <div class="handler-avatar">
                <el-avatar :size="36">{{ handler.name.charAt(0) }}</el-avatar>
              </div>
              <div class="handler-info">
                <div class="handler-name">{{ handler.name }}</div>
                <div class="handler-dept">{{ handler.dept }}</div>
              </div>
              <div class="handler-cases">
                <div class="cases-count">{{ handler.caseCount }}件</div>
                <div class="cases-trend" :class="handler.trend >= 0 ? 'up' : 'down'">
                  {{ handler.trend >= 0 ? '+' : '' }}{{ handler.trend }}%
                </div>
              </div>
              <div class="handler-progress">
                <el-progress
                  :percentage="(handler.caseCount / handler.maxCaseCount) * 100"
                  :color="getProgressColor(index)"
                  :stroke-width="6"
                />
              </div>
            </div>
          </div>
          <div class="table-footer">
            <span>Top {{ handlerRanking.length }} 承办人</span>
            <el-button link type="primary" @click="handleViewAllHandlers">查看全部</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第五行：案件结构分析（按北京检察要求） -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card structure-analysis">
          <template #header>
            <div class="card-header">
              <span>案件结构分析</span>
              <el-tag type="success">北京检察办案结构分析重点要求</el-tag>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="structure-card criminal" @click="handleStructureDetail('criminal')">
                <div class="structure-icon">
                  <el-icon><WarningFilled /></el-icon>
                </div>
                <div class="structure-info">
                  <div class="structure-count">{{ structureStats.criminal.count }}</div>
                  <div class="structure-label">刑事案件</div>
                  <div class="structure-percent">{{ structureStats.criminal.percent }}%</div>
                </div>
                <div class="structure-trend">
                  <span :class="structureStats.criminal.trend >= 0 ? 'up' : 'down'">
                    {{ structureStats.criminal.trend >= 0 ? '↑' : '↓' }}
                    {{ Math.abs(structureStats.criminal.trend) }}%
                  </span>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-card civil" @click="handleStructureDetail('civil')">
                <div class="structure-icon">
                  <el-icon><ScaleToOriginal /></el-icon>
                </div>
                <div class="structure-info">
                  <div class="structure-count">{{ structureStats.civil.count }}</div>
                  <div class="structure-label">民事案件</div>
                  <div class="structure-percent">{{ structureStats.civil.percent }}%</div>
                </div>
                <div class="structure-trend">
                  <span :class="structureStats.civil.trend >= 0 ? 'up' : 'down'">
                    {{ structureStats.civil.trend >= 0 ? '↑' : '↓' }}
                    {{ Math.abs(structureStats.civil.trend) }}%
                  </span>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-card administrative" @click="handleStructureDetail('administrative')">
                <div class="structure-icon">
                  <el-icon><House /></el-icon>
                </div>
                <div class="structure-info">
                  <div class="structure-count">{{ structureStats.administrative.count }}</div>
                  <div class="structure-label">行政案件</div>
                  <div class="structure-percent">{{ structureStats.administrative.percent }}%</div>
                </div>
                <div class="structure-trend">
                  <span :class="structureStats.administrative.trend >= 0 ? 'up' : 'down'">
                    {{ structureStats.administrative.trend >= 0 ? '↑' : '↓' }}
                    {{ Math.abs(structureStats.administrative.trend) }}%
                  </span>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-card public-interest" @click="handleStructureDetail('publicInterest')">
                <div class="structure-icon">
                  <el-icon><Sunrise /></el-icon>
                </div>
                <div class="structure-info">
                  <div class="structure-count">{{ structureStats.publicInterest.count }}</div>
                  <div class="structure-label">公益诉讼</div>
                  <div class="structure-percent">{{ structureStats.publicInterest.percent }}%</div>
                </div>
                <div class="structure-trend">
                  <span :class="structureStats.publicInterest.trend >= 0 ? 'up' : 'down'">
                    {{ structureStats.publicInterest.trend >= 0 ? '↑' : '↓' }}
                    {{ Math.abs(structureStats.publicInterest.trend) }}%
                  </span>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="structure-chart">
            <div ref="structurePieRef" style="height: 200px"></div>
            <div ref="structureBarRef" style="height: 200px"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  FolderOpened,
  Warning,
  Clock,
  CircleCheck,
  TrendCharts,
  Refresh,
  Lock,
  Box,
  ArrowRight,
  WarningFilled,
  ScaleToOriginal,
  House,
  Sunrise
} from '@element-plus/icons-vue'

const router = useRouter()

// 视图模式
const isDeptView = ref(false)
const currentDeptName = ref('第一检察部')
const dateRange = ref([])
const currentTime = ref('')
let timeInterval = null

// 统计数据
const stats = reactive({
  totalCases: 348,
  casesTrend: 8.3,
  warningCount: 23,
  warningTrend: -15.2,
  overdueCount: 8,
  overdueTrend: 5.1,
  completedCases: 56,
  completedTrend: 12.5
})

// 案件类型分布
const caseTypeView = ref('count')
const caseTypeDistribution = ref([
  { type: '刑事案件', count: 156, percent: 44.8, color: '#5470c6' },
  { type: '民事案件', count: 98, percent: 28.2, color: '#91cc75' },
  { type: '行政案件', count: 52, percent: 14.9, color: '#fac858' },
  { type: '公益诉讼', count: 42, percent: 12.1, color: '#ee6666' }
])

// 流程节点
const flowNodes = ref([
  { name: '收案', icon: 'FolderOpened', count: 348, warningCount: 5, overdueCount: 0 },
  { name: '立案', icon: 'EditPen', count: 320, warningCount: 8, overdueCount: 1 },
  { name: '审查', icon: 'Document', count: 280, warningCount: 6, overdueCount: 2 },
  { name: '起诉', icon: 'Promotion', count: 220, warningCount: 3, overdueCount: 1 },
  { name: '审判', icon: 'ScaleToOriginal', count: 180, warningCount: 1, overdueCount: 4 },
  { name: '结案', icon: 'CircleCheck', count: 56, warningCount: 0, overdueCount: 0 }
])

// 预警/超期案件
const warningFilter = ref('all')
const warningCases = ref([
  { caseNo: 'CASE2024001', caseName: '张三诉李四合同纠纷案', stage: '审查', handler: '王五', isOverdue: false, remainingDays: 3 },
  { caseNo: 'CASE2024002', caseName: '王五诈骗案', stage: '起诉', handler: '李明', isOverdue: true, remainingDays: -2 },
  { caseNo: 'CASE2024003', caseName: '陈某盗窃案', stage: '立案', handler: '张华', isOverdue: false, remainingDays: 5 },
  { caseNo: 'CASE2024004', caseName: '刘某交通事故案', stage: '审判', handler: '赵军', isOverdue: true, remainingDays: -5 },
  { caseNo: 'CASE2024005', caseName: '孙某劳动争议案', stage: '审查', handler: '王五', isOverdue: false, remainingDays: 2 }
])

const filteredWarningCases = computed(() => {
  if (warningFilter.value === 'all') return warningCases.value
  if (warningFilter.value === 'warning') return warningCases.value.filter(c => !c.isOverdue)
  return warningCases.value.filter(c => c.isOverdue)
})

// 涉案财物
const assetStats = reactive({
  totalValue: 125680000,
  frozenCount: 45,
  seizedCount: 23,
  pendingCount: 18
})

const topAssets = ref([
  { id: 1, name: '银行账户（工商银行）', status: '冻结', caseName: '王五诈骗案', handler: '李明' },
  { id: 2, name: '奥迪A6轿车', status: '扣押', caseName: '陈某盗窃案', handler: '张华' },
  { id: 3, name: '房产（朝阳区）', status: '冻结', caseName: '刘某案', handler: '赵军' },
  { id: 4, name: '银行账户（建设银行）', status: '扣押', caseName: '孙某案', handler: '王五' }
])

// 承办人排名
const rankType = ref('count')
const handlerRanking = ref([
  { id: 1, name: '李明', dept: '第一检察部', caseCount: 28, trend: 12, maxCaseCount: 35 },
  { id: 2, name: '王五', dept: '第二检察部', caseCount: 25, trend: 8, maxCaseCount: 35 },
  { id: 3, name: '张华', dept: '第一检察部', caseCount: 22, trend: -3, maxCaseCount: 35 },
  { id: 4, name: '赵军', dept: '第三检察部', caseCount: 20, trend: 15, maxCaseCount: 35 },
  { id: 5, name: '孙丽', dept: '第二检察部', caseCount: 18, trend: 5, maxCaseCount: 35 }
])

// 案件结构统计
const structureStats = reactive({
  criminal: { count: 156, percent: 44.8, trend: 5.2 },
  civil: { count: 98, percent: 28.2, trend: 3.8 },
  administrative: { count: 52, percent: 14.9, trend: -2.1 },
  publicInterest: { count: 42, percent: 12.1, trend: 8.5 }
})

// 图表引用
const caseTypePieRef = ref(null)
const assetPieRef = ref(null)
const deptBarRef = ref(null)
const structurePieRef = ref(null)
const structureBarRef = ref(null)

let caseTypePieChart = null
let assetPieChart = null
let deptBarChart = null
let structurePieChart = null
let structureBarChart = null

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

// 格式化数字
const formatNumber = (num) => {
  if (typeof num !== 'number') return '0'
  return num.toLocaleString('zh-CN')
}

// 获取阶段标签类型
const getStageTagType = (stage) => {
  const types = {
    '收案': 'info',
    '立案': 'primary',
    '审查': 'warning',
    '起诉': 'danger',
    '审判': 'success',
    '结案': 'success'
  }
  return types[stage] || 'info'
}

// 获取财物标签类型
const getAssetTagType = (status) => {
  const types = {
    '冻结': 'warning',
    '扣押': 'danger',
    '入库': 'info',
    '返还': 'success'
  }
  return types[status] || 'info'
}

// 获取排名样式
const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

// 获取进度条颜色
const getProgressColor = (index) => {
  const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272']
  return colors[index % colors.length]
}

// 初始化图表
const initCharts = () => {
  // 案件类型分布饼图
  if (caseTypePieRef.value) {
    caseTypePieChart = echarts.init(caseTypePieRef.value)
    caseTypePieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c}件 ({d}%)' },
      legend: { show: false },
      series: [{
        name: '案件类型',
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        data: caseTypeDistribution.value.map(item => ({
          value: item.count,
          name: item.type,
          itemStyle: { color: item.color }
        }))
      }]
    })
  }

  // 财物类型分布饼图
  if (assetPieRef.value) {
    assetPieChart = echarts.init(assetPieRef.value)
    assetPieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c}件 ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center', textStyle: { fontSize: 11 } },
      series: [{
        name: '财物类型',
        type: 'pie',
        radius: '55%',
        center: ['35%', '50%'],
        data: [
          { value: 45, name: '资金', itemStyle: { color: '#5470c6' } },
          { value: 23, name: '车辆', itemStyle: { color: '#91cc75' } },
          { value: 18, name: '房产', itemStyle: { color: '#fac858' } },
          { value: 12, name: '贵金属', itemStyle: { color: '#ee6666' } },
          { value: 8, name: '其他', itemStyle: { color: '#73c0de' } }
        ]
      }]
    })
  }

  // 各部门案件分布柱状图
  if (deptBarRef.value) {
    deptBarChart = echarts.init(deptBarRef.value)
    deptBarChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      legend: { data: ['案件数量', '完成率'], bottom: 0 },
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        data: ['第一检察部', '第二检察部', '第三检察部', '第四检察部', '第五检察部']
      },
      yAxis: [
        { type: 'value', name: '案件数', position: 'left' },
        { type: 'value', name: '完成率', position: 'right', min: 0, max: 100 }
      ],
      series: [
        {
          name: '案件数量',
          type: 'bar',
          data: [85, 72, 68, 65, 58],
          itemStyle: { color: '#5470c6' }
        },
        {
          name: '完成率',
          type: 'line',
          yAxisIndex: 1,
          data: [92, 88, 85, 82, 78],
          itemStyle: { color: '#67c23a' },
          lineStyle: { width: 2 },
          smooth: true
        }
      ]
    })
  }

  // 案件结构分布饼图
  if (structurePieRef.value) {
    structurePieChart = echarts.init(structurePieRef.value)
    structurePieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c}件 ({d}%)' },
      series: [{
        name: '案件结构',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '50%'],
        data: [
          { value: 156, name: '刑事案件', itemStyle: { color: '#5470c6' } },
          { value: 98, name: '民事案件', itemStyle: { color: '#91cc75' } },
          { value: 52, name: '行政案件', itemStyle: { color: '#fac858' } },
          { value: 42, name: '公益诉讼', itemStyle: { color: '#ee6666' } }
        ]
      }]
    })
  }

  // 案件结构趋势柱状图
  if (structureBarRef.value) {
    structureBarChart = echarts.init(structureBarRef.value)
    structureBarChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
      yAxis: { type: 'value', name: '案件数' },
      series: [
        {
          name: '刑事案件',
          type: 'bar',
          stack: 'total',
          data: [22, 25, 28, 26, 27, 28],
          itemStyle: { color: '#5470c6' }
        },
        {
          name: '民事案件',
          type: 'bar',
          stack: 'total',
          data: [15, 16, 18, 16, 17, 16],
          itemStyle: { color: '#91cc75' }
        },
        {
          name: '行政案件',
          type: 'bar',
          stack: 'total',
          data: [8, 9, 8, 9, 9, 9],
          itemStyle: { color: '#fac858' }
        },
        {
          name: '公益诉讼',
          type: 'bar',
          stack: 'total',
          data: [5, 6, 7, 7, 8, 9],
          itemStyle: { color: '#ee6666' }
        }
      ]
    })
  }
}

// 处理窗口大小变化
const handleResize = () => {
  caseTypePieChart?.resize()
  assetPieChart?.resize()
  deptBarChart?.resize()
  structurePieChart?.resize()
  structureBarChart?.resize()
}

// 事件处理
const handleRefresh = () => {
  ElMessage.success('数据已刷新')
  initCharts()
}

const handleDateChange = () => {
  ElMessage.info('日期范围已更新')
}

const handleCaseTypeClick = (item) => {
  ElMessage.info(`查看${item.type}详情`)
  router.push(`/app/case?type=${encodeURIComponent(item.type)}`)
}

const handleViewAllWarnings = () => {
  router.push('/app/warning')
}

const handleViewAllHandlers = () => {
  ElMessage.info('查看全部承办人')
}

const handleDeptCompare = () => {
  ElMessage.info('部门对比分析')
}

const handleHandlerClick = (handler) => {
  ElMessage.info(`查看${handler.name}的案件`)
  router.push(`/app/case?handler=${encodeURIComponent(handler.name)}`)
}

const handleStructureDetail = (type) => {
  const names = {
    criminal: '刑事案件',
    civil: '民事案件',
    administrative: '行政案件',
    publicInterest: '公益诉讼'
  }
  ElMessage.info(`查看${names[type]}详细分析`)
  router.push(`/app/case?type=${encodeURIComponent(names[type])}`)
}

// 加载数据
const loadData = async () => {
  // 模拟加载数据
  updateTime()
  await nextTick()
  initCharts()
}

onMounted(() => {
  loadData()
  timeInterval = setInterval(updateTime, 1000)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  window.removeEventListener('resize', handleResize)
  caseTypePieChart?.dispose()
  assetPieChart?.dispose()
  deptBarChart?.dispose()
  structurePieChart?.dispose()
  structureBarChart?.dispose()
})

watch(caseTypeView, () => {
  nextTick(() => {
    caseTypePieChart?.resize()
  })
})
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.current-time {
  font-size: 14px;
  opacity: 0.9;
  min-width: 180px;
}

.top-stats {
  margin-bottom: 0;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  color: white;
}

.stat-card.total-cases .stat-icon { background: linear-gradient(135deg, #667eea, #764ba2); }
.stat-card.warning-cases .stat-icon { background: linear-gradient(135deg, #fa709a, #fee140); }
.stat-card.overdue-cases .stat-icon { background: linear-gradient(135deg, #f5576c, #ff9a9e); }
.stat-card.completed-cases .stat-icon { background: linear-gradient(135deg, #4facfe, #00f2fe); }

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-trend {
  font-size: 12px;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-trend.up { color: #67c23a; }
.stat-trend.down { color: #f56c6c; }

.chart-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.case-type-legend {
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.legend-item:hover {
  background: #f9f9f9;
  padding-left: 8px;
  border-radius: 4px;
}

.legend-item:last-child {
  border-bottom: none;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 10px;
}

.legend-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.legend-count {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-right: 12px;
}

.legend-percent {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.flow-nodes {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 0;
}

.flow-node-wrapper {
  display: flex;
  align-items: center;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  background: #f5f7fa;
  min-width: 100px;
  transition: all 0.3s;
}

.flow-node.active {
  background: linear-gradient(135deg, #e8f4fd, #d4edfc);
  border: 2px solid #409eff;
}

.flow-node.warning {
  background: linear-gradient(135deg, #fef9e8, #fdf3d6);
  border: 2px solid #e6a23c;
}

.flow-node.overdue {
  background: linear-gradient(135deg, #fde8e8, #fcdada);
  border: 2px solid #f56c6c;
}

.node-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #409eff;
  margin-bottom: 8px;
}

.flow-node.warning .node-icon { color: #e6a23c; }
.flow-node.overdue .node-icon { color: #f56c6c; }

.node-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.node-count {
  font-size: 12px;
  color: #606266;
}

.node-warning,
.node-overdue {
  font-size: 11px;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.node-warning { color: #e6a23c; }
.node-overdue { color: #f56c6c; }

.flow-arrow {
  margin: 0 12px;
  color: #c0c4cc;
  font-size: 20px;
}

.node-legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.node-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #606266;
  border: none;
  padding: 0;
  cursor: default;
}

.node-legend .dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.node-legend .dot.normal { background: #409eff; }
.node-legend .dot.warning { background: #e6a23c; }
.node-legend .dot.overdue { background: #f56c6c; }

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  font-size: 13px;
  color: #909399;
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.asset-total {
  display: flex;
  align-items: center;
  gap: 8px;
}

.asset-total .label {
  font-size: 13px;
  color: #909399;
}

.asset-total .value {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.asset-overview {
  margin-bottom: 16px;
}

.asset-stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 8px;
  transition: all 0.3s;
}

.asset-stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.asset-stat-item .stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.asset-stat-item.frozen .stat-icon { background: linear-gradient(135deg, #667eea, #764ba2); }
.asset-stat-item.seized .stat-icon { background: linear-gradient(135deg, #f5576c, #ff9a9e); }
.asset-stat-item.pending .stat-icon { background: linear-gradient(135deg, #4facfe, #00f2fe); }

.asset-stat-item .stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.asset-stat-item .stat-label {
  font-size: 12px;
  color: #909399;
}

.asset-list {
  margin-top: 16px;
}

.list-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.asset-item-list {
  max-height: 180px;
  overflow-y: auto;
}

.asset-item {
  padding: 10px;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
}

.asset-item:hover {
  background: #f9f9f9;
}

.asset-item:last-child {
  border-bottom: none;
}

.asset-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.asset-name {
  font-size: 13px;
  color: #303133;
}

.asset-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
  padding-left: 52px;
}

.handler-ranking {
  max-height: 280px;
  overflow-y: auto;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.ranking-item:hover {
  background: #f9f9f9;
}

.ranking-item:last-child {
  border-bottom: none;
}

.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #c0c4cc;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 13px;
}

.rank-badge.gold { background: linear-gradient(135deg, #ffd700, #ffb347); }
.rank-badge.silver { background: linear-gradient(135deg, #c0c0c0, #a0a0a0); }
.rank-badge.bronze { background: linear-gradient(135deg, #cd7f32, #b87333); }

.handler-avatar {
  flex-shrink: 0;
}

.handler-info {
  flex: 1;
  min-width: 0;
}

.handler-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.handler-dept {
  font-size: 12px;
  color: #909399;
}

.handler-cases {
  text-align: right;
  min-width: 80px;
}

.cases-count {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.cases-trend {
  font-size: 12px;
}

.cases-trend.up { color: #67c23a; }
.cases-trend.down { color: #f56c6c; }

.handler-progress {
  width: 100px;
}

.structure-analysis .el-col {
  margin-bottom: 16px;
}

.structure-card {
  padding: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 16px;
}

.structure-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.structure-card.criminal { background: linear-gradient(135deg, #667eea, #764ba2); color: white; }
.structure-card.civil { background: linear-gradient(135deg, #4facfe, #00f2fe); color: white; }
.structure-card.administrative { background: linear-gradient(135deg, #43e97b, #38f9d7); color: white; }
.structure-card.public-interest { background: linear-gradient(135deg, #fa709a, #fee140); color: white; }

.structure-icon {
  font-size: 36px;
  opacity: 0.9;
}

.structure-info {
  flex: 1;
}

.structure-count {
  font-size: 28px;
  font-weight: bold;
}

.structure-label {
  font-size: 14px;
  opacity: 0.9;
}

.structure-percent {
  font-size: 12px;
  opacity: 0.8;
  margin-top: 4px;
}

.structure-trend {
  font-size: 14px;
  font-weight: 600;
}

.structure-trend .up { color: #90EE90; }
.structure-trend .down { color: #FFB6C1; }

.structure-chart {
  display: flex;
  gap: 20px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
</style>
