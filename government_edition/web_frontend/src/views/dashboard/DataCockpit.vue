<template>
  <div class="data-cockpit">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="top-stats">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon case">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCases }}</div>
              <div class="stat-label">在办案件</div>
              <div class="stat-trend up">
                <el-icon><TrendCharts /></el-icon>
                +8.3%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon quality">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.qualityRate }}%</div>
              <div class="stat-label">质量合格率</div>
              <div class="stat-trend up">
                <el-icon><TrendCharts /></el-icon>
                +2.1%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon risk">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.warningCount }}</div>
              <div class="stat-label">预警数量</div>
              <div class="stat-trend down">
                <el-icon><TrendCharts /></el-icon>
                -15.2%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon completed">
              <el-icon><Select /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedCases }}</div>
              <div class="stat-label">本月结案</div>
              <div class="stat-trend up">
                <el-icon><TrendCharts /></el-icon>
                +12.5%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 三维度驾驶舱主体 -->
    <el-row :gutter="20" class="cockpit-body">
      <!-- 左侧：案件结构分析（替代学习管理） -->
      <el-col :span="8">
        <el-card class="dimension-card case-structure-dimension" shadow="hover">
          <template #header>
            <div class="dimension-header">
              <span class="dimension-title">
                <el-icon><DataLine /></el-icon>
                案件结构分析
              </span>
              <el-button link type="primary" @click="drillDown('caseStructure')">数据下钻</el-button>
            </div>
          </template>
          
          <!-- 案件类型分布饼图 -->
          <div class="chart-container">
            <div ref="caseTypePieChart" style="height: 220px"></div>
          </div>

          <!-- 案件占比列表 -->
          <div class="case-structure-list">
            <div class="section-title">
              <el-icon><PieChart /></el-icon>
              各类案件占比
            </div>
            <div class="structure-item" v-for="item in caseTypeDistribution" :key="item.type">
              <div class="structure-info">
                <span class="structure-dot" :style="{ background: item.color }"></span>
                <span class="structure-name">{{ item.type }}</span>
              </div>
              <div class="structure-value">
                <span class="structure-count">{{ item.count }}</span>
                <span class="structure-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>

          <!-- 案件趋势 -->
          <div class="chart-container">
            <div ref="caseTrendChart" style="height: 180px"></div>
          </div>
        </el-card>
      </el-col>

      <!-- 中间：案件管理维度 -->
      <el-col :span="8">
        <el-card class="dimension-card case-dimension" shadow="hover">
          <template #header>
            <div class="dimension-header">
              <span class="dimension-title">
                <el-icon><Collection /></el-icon>
                案件管理
              </span>
              <el-button link type="primary" @click="drillDown('case')">数据下钻</el-button>
            </div>
          </template>

          <!-- 案件分配流程图 -->
          <div class="chart-container">
            <div ref="caseFlowChart" style="height: 200px"></div>
          </div>

          <!-- 办案期限管理甘特图 -->
          <div class="chart-container">
            <div ref="caseGanttChart" style="height: 200px"></div>
          </div>

          <!-- 流程节点监控 -->
          <div class="stage-monitoring">
            <div class="section-title">
              <el-icon><Operation /></el-icon>
              流程节点监控
            </div>
            <div class="stage-list">
              <div v-for="stage in caseStages" :key="stage.name" class="stage-item">
                <span class="stage-name">{{ stage.name }}</span>
                <el-progress :percentage="stage.completionRate" :color="getProgressColor(stage.completionRate)" />
                <span class="stage-count">{{ stage.count }}件</span>
              </div>
            </div>
          </div>

          <!-- 案件类型分布饼图 -->
          <div class="chart-container">
            <div ref="caseTypePieChartCenter" style="height: 180px"></div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：质量管理维度 -->
      <el-col :span="8">
        <el-card class="dimension-card quality-dimension" shadow="hover">
          <template #header>
            <div class="dimension-header">
              <span class="dimension-title">
                <el-icon><Medal /></el-icon>
                质量管理
              </span>
              <el-button link type="primary" @click="drillDown('quality')">数据下钻</el-button>
            </div>
          </template>

          <!-- 质量检查评查分布 -->
          <div class="chart-container">
            <div ref="qualityPieChart" style="height: 200px"></div>
          </div>

          <!-- 优秀案例推荐 -->
          <div class="case-recommendations">
            <div class="section-title">
              <el-icon><Star /></el-icon>
              优秀案例推荐
            </div>
            <div class="recommendation-list">
              <div v-for="rec in recommendations" :key="rec.id" class="recommendation-item">
                <div class="rec-rank">{{ rec.rank }}</div>
                <div class="rec-info">
                  <div class="rec-title">{{ rec.title }}</div>
                  <div class="rec-meta">
                    <el-tag size="small" type="success">评分 {{ rec.score }}</el-tag>
                    <span class="rec-views">{{ rec.views }}次浏览</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 检务督察 -->
          <div class="supervision-section">
            <div class="section-title">
              <el-icon><Guide /></el-icon>
              检务督察衔接
            </div>
            <div class="supervision-list">
              <div v-for="item in supervisionItems" :key="item.id" class="supervision-item">
                <div class="supervision-status" :class="item.status"></div>
                <div class="supervision-info">
                  <span class="supervision-title">{{ item.title }}</span>
                  <span class="supervision-time">{{ item.time }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据下钻对话框 -->
    <el-dialog
      v-model="drillDownDialogVisible"
      :title="drillDownTitle"
      width="80%"
      top="5vh"
    >
      <div class="drill-down-content">
        <el-tabs v-model="activeTab" type="border-card">
          <el-tab-pane label="全局总览" name="overview">
            <div class="overview-content">
              <el-row :gutter="20">
                <el-col :span="6" v-for="stat in drillDownStats" :key="stat.label">
                  <div class="stat-card-clickable" @click="jumpToStat(stat)">
                    <el-statistic :title="stat.label" :value="stat.value">
                      <template #prefix>
                        <el-icon><component :is="stat.icon" /></el-icon>
                      </template>
                    </el-statistic>
                  </div>
                </el-col>
              </el-row>
            </div>
          </el-tab-pane>
          <el-tab-pane label="案件结构" name="structure">
            <div class="structure-overview">
              <el-row :gutter="20">
                <el-col :span="12">
                  <div ref="drillDownPieChart" style="height: 300px"></div>
                </el-col>
                <el-col :span="12">
                  <el-table :data="caseStructureTable" style="width: 100%">
                    <el-table-column prop="type" label="案件类型" />
                    <el-table-column prop="count" label="数量" sortable />
                    <el-table-column prop="percent" label="占比" sortable>
                      <template #default="{ row }">
                        <el-progress :percentage="row.percent" :color="getProgressColor(row.percent)" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="trend" label="趋势">
                      <template #default="{ row }">
                        <span :class="row.trend > 0 ? 'trend-up' : 'trend-down'">
                          {{ row.trend > 0 ? '+' : '' }}{{ row.trend }}%
                        </span>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-col>
              </el-row>
            </div>
          </el-tab-pane>
          <el-tab-pane label="案件明细" name="caseList">
            <el-table :data="caseListData" style="width: 100%">
              <el-table-column prop="caseNo" label="案件编号" width="150" />
              <el-table-column prop="title" label="案件标题" />
              <el-table-column prop="type" label="案件类型" width="120" />
              <el-table-column prop="handler" label="承办人" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click="viewCaseDetail(row)">
                    查看
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>

    <!-- 财物同步总览（新增 - 全院视角） -->
    <el-row :gutter="20" class="asset-sync-section">
      <el-col :span="24">
        <el-card shadow="hover" class="asset-sync-card">
          <template #header>
            <div class="asset-sync-header">
              <span class="section-title">
                <el-icon><Coin /></el-icon>
                案件财物同步总览（全院）
              </span>
              <div class="header-actions">
                <el-tag type="info">
                  <el-icon><Clock /></el-icon>
                  最后同步: {{ courtAssetSync.lastSyncTime || '暂无' }}
                </el-tag>
                <el-button type="primary" size="small" @click="handleRefreshCourtAssets">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>

          <!-- 财物统计概览 -->
          <div class="court-asset-stats">
            <div class="court-asset-stat">
              <div class="stat-icon total">
                <el-icon><Box /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ courtAssetSync.totalAssets || 0 }}</div>
                <div class="stat-label">财物总数</div>
              </div>
            </div>
            <div class="court-asset-stat">
              <div class="stat-icon value">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">¥ {{ formatNumber(courtAssetSync.totalValue) }}</div>
                <div class="stat-label">总价值</div>
              </div>
            </div>
            <div class="court-asset-stat">
              <div class="stat-icon frozen">
                <el-icon><Lock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ courtAssetSync.frozenCount || 0 }}</div>
                <div class="stat-label">已冻结</div>
              </div>
            </div>
            <div class="court-asset-stat">
              <div class="stat-icon seized">
                <el-icon><FolderOpened /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ courtAssetSync.seizedCount || 0 }}</div>
                <div class="stat-label">已扣押</div>
              </div>
            </div>
            <div class="court-asset-stat">
              <div class="stat-icon records">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ courtAssetSync.syncRecordsCount || 0 }}</div>
                <div class="stat-label">同步记录</div>
              </div>
            </div>
          </div>

          <!-- 部门财物分布 -->
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
              <div class="chart-container">
                <div ref="courtAssetTypeChart" style="height: 250px"></div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="chart-container">
                <div ref="courtDeptAssetChart" style="height: 250px"></div>
              </div>
            </el-col>
          </el-row>

          <!-- 最近同步记录 -->
          <div class="recent-sync-section">
            <div class="section-header">
              <span class="section-title">
                <el-icon><Refresh /></el-icon>
                最近同步记录
              </span>
              <el-button link type="primary" @click="handleViewAllSyncRecords">查看全部</el-button>
            </div>
            <el-table :data="courtRecentSyncRecords" style="width: 100%">
              <el-table-column prop="syncTime" label="同步时间" width="160" />
              <el-table-column prop="caseName" label="案件" width="180" />
              <el-table-column prop="assetName" label="财物" />
              <el-table-column prop="assetType" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ row.assetType }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="operationType" label="操作" width="80">
                <template #default="{ row }">
                  <el-tag size="small" :type="getSyncOpType(row.operationType)">
                    {{ getSyncOpText(row.operationType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="departmentName" label="部门" width="120" />
              <el-table-column prop="handlerName" label="承办人" width="100" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.syncStatus === 'SYNCED' ? 'success' : 'warning'" size="small">
                    {{ row.syncStatus === 'SYNCED' ? '已同步' : '待同步' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 评审核对（用于月度、季度、年度评审） -->
          <div class="review-verify-section">
            <div class="section-header">
              <span class="section-title">
                <el-icon><Finished /></el-icon>
                评审核对
              </span>
            </div>
            <div class="review-verify-form">
              <el-select v-model="reviewDepartmentId" placeholder="选择部门" size="default" style="width: 200px">
                <el-option label="全部部门" :value="null" />
                <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.name" :value="dept.id" />
              </el-select>
              <el-select v-model="reviewPeriod" placeholder="评审周期" size="default" style="width: 150px">
                <el-option label="月度评审" value="MONTHLY" />
                <el-option label="季度评审" value="QUARTERLY" />
                <el-option label="年度评审" value="YEARLY" />
              </el-select>
              <el-button type="primary" @click="handleBatchVerify">
                <el-icon><Check /></el-icon>
                开始核对
              </el-button>
            </div>

            <!-- 核对结果 -->
            <div v-if="reviewVerifyResult" class="review-result">
              <el-alert
                :title="reviewVerifyResult.mismatchCount === 0 ? '核对完成：所有财物信息一致' : '核对完成：发现不一致'"
                :type="reviewVerifyResult.mismatchCount === 0 ? 'success' : 'warning'"
                :description="`共 ${reviewVerifyResult.totalRecords} 条记录，匹配 ${reviewVerifyResult.matchedCount} 条，不一致 ${reviewVerifyResult.mismatchCount} 条`"
                show-icon
              />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  FolderOpened,
  CircleCheck,
  Warning,
  TrendCharts,
  Collection,
  Operation,
  Medal,
  Star,
  Guide,
  DataLine,
  PieChart,
  Select,
  Coin,
  Box,
  Lock,
  Refresh,
  Clock,
  Document,
  Finished,
  Check
} from '@element-plus/icons-vue'
import { assetSyncApi } from '@/api/assetSync'

const router = useRouter()

// 统计数据
const stats = reactive({
  totalCases: 348,
  qualityRate: 94.2,
  warningCount: 23,
  completedCases: 56
})

// ============ 财物同步相关 ============
// 全院财物同步数据
const courtAssetSync = reactive({
  totalAssets: 0,
  totalValue: 0,
  frozenCount: 0,
  seizedCount: 0,
  syncRecordsCount: 0,
  lastSyncTime: null,
  typeDistribution: {},
  deptDistribution: {}
})

// 部门列表
const departmentList = ref([
  { id: 1, name: '第一检察部' },
  { id: 2, name: '第二检察部' },
  { id: 3, name: '第三检察部' }
])

// 最近同步记录
const courtRecentSyncRecords = ref([])

// 评审核对
const reviewDepartmentId = ref(null)
const reviewPeriod = ref('MONTHLY')
const reviewVerifyResult = ref(null)

// 图表引用
const courtAssetTypeChart = ref(null)
const courtDeptAssetChart = ref(null)

// 案件类型分布
const caseTypeDistribution = ref([
  { type: '刑事案件', count: 156, percent: 44.8, color: '#5470c6' },
  { type: '民事案件', count: 98, percent: 28.2, color: '#91cc75' },
  { type: '行政案件', count: 52, percent: 14.9, color: '#fac858' },
  { type: '执行案件', count: 42, percent: 12.1, color: '#ee6666' }
])

// 案件管理维度数据
const caseStages = ref([
  { name: '收案', completionRate: 95, count: 120 },
  { name: '立案', completionRate: 92, count: 115 },
  { name: '审查', completionRate: 88, count: 110 },
  { name: '起诉', completionRate: 85, count: 105 },
  { name: '审判', completionRate: 80, count: 100 },
  { name: '结案', completionRate: 75, count: 95 }
])

// 质量管理维度数据
const recommendations = ref([
  { id: 1, rank: 1, title: '张三诉李四合同纠纷案', score: 98, views: 1256 },
  { id: 2, rank: 2, title: '王五交通事故责任案', score: 96, views: 1089 },
  { id: 3, rank: 3, title: '陈某诈骗罪案例分析', score: 95, views: 987 },
  { id: 4, rank: 4, title: '刘某劳动争议案', score: 93, views: 856 },
  { id: 5, rank: 5, title: '赵某行政复议案', score: 92, views: 743 }
])

const supervisionItems = ref([
  { id: 1, title: '案件超期预警处理', status: 'success', time: '2小时前' },
  { id: 2, title: '文书不规范整改', status: 'warning', time: '5小时前' },
  { id: 3, title: '证据链不完整核查', status: 'danger', time: '1天前' }
])

// 下钻相关数据
const drillDownDialogVisible = ref(false)
const drillDownTitle = ref('')
const activeTab = ref('overview')
const drillDownStats = ref([
  { label: '总案件数', value: 348, icon: 'FolderOpened', path: '/case' },
  { label: '质量合格率', value: '94.2%', icon: 'CircleCheck', path: '/assessment' },
  { label: '预警数量', value: 23, icon: 'Warning', path: '/warning' },
  { label: '本月结案', value: 56, icon: 'Select', path: '/case' }
])

const caseStructureTable = ref([
  { type: '刑事案件', count: 156, percent: 44.8, trend: 5.2 },
  { type: '民事案件', count: 98, percent: 28.2, trend: 3.8 },
  { type: '行政案件', count: 52, percent: 14.9, trend: -2.1 },
  { type: '执行案件', count: 42, percent: 12.1, trend: 1.5 }
])

const caseListData = ref([
  { caseNo: 'CASE2024001', title: '张三诉李四合同纠纷', type: '民事案件', handler: '王法官', status: '审理中' },
  { caseNo: 'CASE2024002', title: '王五交通事故案', type: '刑事案件', handler: '李法官', status: '待起诉' },
  { caseNo: 'CASE2024003', title: '陈某诈骗罪分析', type: '刑事案件', handler: '张法官', status: '审理中' },
  { caseNo: 'CASE2024004', title: '刘某劳动争议', type: '民事案件', handler: '赵法官', status: '已结案' }
])

// 图表引用
const caseTypePieChart = ref(null)
const caseTrendChart = ref(null)
const caseFlowChart = ref(null)
const caseGanttChart = ref(null)
const caseTypePieChartCenter = ref(null)
const qualityPieChart = ref(null)
const drillDownPieChart = ref(null)

// ============ 财物同步相关方法 ============
// 格式化数字
const formatNumber = (num) => {
  if (typeof num !== 'number') return '0'
  return num.toLocaleString('zh-CN')
}

// 获取同步操作类型颜色
const getSyncOpType = (operationType) => {
  const map = {
    'CREATE': 'success',
    'UPDATE': 'primary',
    'DELETE': 'danger',
    'CONFIRM': 'warning'
  }
  return map[operationType] || 'info'
}

// 获取同步操作文本
const getSyncOpText = (operationType) => {
  const map = {
    'CREATE': '新增',
    'UPDATE': '更新',
    'DELETE': '删除',
    'CONFIRM': '确认'
  }
  return map[operationType] || operationType
}

// 加载全院财物同步数据
const loadCourtAssetSync = async () => {
  try {
    // 获取全院统计
    const courtRes = await assetSyncApi.getCourtStatistics()
    if (courtRes.data) {
      Object.assign(courtAssetSync, courtRes.data)
    }

    // 获取最近同步记录
    const reviewRes = await assetSyncApi.getReviewList({
      startDate: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString()
    })
    if (reviewRes.data) {
      courtRecentSyncRecords.value = reviewRes.data.slice(0, 10)
    }

    // 初始化图表
    initCourtAssetCharts()

  } catch (error) {
    console.error('加载全院财物同步数据失败:', error)
    // 使用示例数据
    courtAssetSync.totalAssets = 156
    courtAssetSync.totalValue = 12500000
    courtAssetSync.frozenCount = 45
    courtAssetSync.seizedCount = 38
    courtAssetSync.syncRecordsCount = 234
    courtAssetSync.lastSyncTime = '2024-06-10 16:30'
    courtAssetSync.typeDistribution = {
      '资金': 52,
      '房产': 28,
      '车辆': 35,
      '其他': 41
    }

    courtRecentSyncRecords.value = [
      {
        syncTime: '2024-06-10 16:30',
        caseName: '张三盗窃案',
        assetName: '银行账户（工商银行）',
        assetType: '资金',
        operationType: 'CREATE',
        departmentName: '第一检察部',
        handlerName: '李检察官',
        syncStatus: 'SYNCED'
      },
      {
        syncTime: '2024-06-10 14:20',
        caseName: '李四诈骗案',
        assetName: '奥迪A6轿车',
        assetType: '车辆',
        operationType: 'UPDATE',
        departmentName: '第二检察部',
        handlerName: '王检察官',
        syncStatus: 'SYNCED'
      },
      {
        syncTime: '2024-06-10 11:15',
        caseName: '王五故意伤害案',
        assetName: '房产（朝阳区）',
        assetType: '房产',
        operationType: 'CONFIRM',
        departmentName: '第一检察部',
        handlerName: '赵检察官',
        syncStatus: 'SYNCED'
      }
    ]
  }
}

// 刷新全院财物
const handleRefreshCourtAssets = () => {
  loadCourtAssetSync()
}

// 查看全部同步记录
const handleViewAllSyncRecords = () => {
  ElMessage.info('跳转到同步记录页面')
  router.push('/app/asset-sync')
}

// 批量核对
const handleBatchVerify = async () => {
  try {
    const deptId = reviewDepartmentId.value || 1 // 默认第一个部门
    const res = await assetSyncApi.batchVerify(deptId, reviewPeriod.value)
    if (res.data) {
      reviewVerifyResult.value = res.data
      ElMessage.success('核对完成')
    }
  } catch (error) {
    console.error('核对失败:', error)
    // 使用示例结果
    reviewVerifyResult.value = {
      departmentId: reviewDepartmentId.value || 1,
      reviewPeriod: reviewPeriod.value,
      totalRecords: 28,
      matchedCount: 26,
      mismatchCount: 2
    }
    ElMessage.warning('发现不一致记录，请检查')
  }
}

// 初始化全院财物图表
const initCourtAssetCharts = () => {
  // 财物类型分布图
  if (courtAssetTypeChart.value) {
    const chart = echarts.init(courtAssetTypeChart.value)
    const typeData = Object.entries(courtAssetSync.typeDistribution || {}).map(([name, value]) => ({
      name,
      value
    }))

    chart.setOption({
      title: {
        text: '财物类型分布',
        left: 'center',
        textStyle: { fontSize: 14 }
      },
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: typeData.length > 0 ? typeData : [
          { name: '资金', value: 52 },
          { name: '房产', value: 28 },
          { name: '车辆', value: 35 },
          { name: '其他', value: 41 }
        ]
      }]
    })
  }

  // 部门财物分布图
  if (courtDeptAssetChart.value) {
    const chart = echarts.init(courtDeptAssetChart.value)
    const deptData = Object.entries(courtAssetSync.deptDistribution || {}).map(([name, value]) => ({
      name,
      value
    }))

    chart.setOption({
      title: {
        text: '部门财物分布',
        left: 'center',
        textStyle: { fontSize: 14 }
      },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: deptData.length > 0 ? deptData.map(d => d.name) : ['第一检察部', '第二检察部', '第三检察部']
      },
      yAxis: { type: 'value', name: '数量' },
      series: [{
        type: 'bar',
        data: deptData.length > 0 ? deptData.map(d => d.value) : [45, 38, 32],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#5470c6' },
            { offset: 1, color: '#91cc75' }
          ])
        }
      }]
    })
  }
}

// 数据下钻
const drillDown = (dimension) => {
  const titles = {
    caseStructure: '案件结构分析数据下钻',
    case: '案件管理数据下钻',
    quality: '质量管理数据下钻'
  }
  drillDownTitle.value = titles[dimension]
  drillDownDialogVisible.value = true
  activeTab.value = 'overview'
  
  // 延迟初始化下钻图表
  nextTick(() => {
    if (dimension === 'caseStructure' || dimension === 'case') {
      initDrillDownPieChart()
    }
  })
}

// 跳转到相应模块
const jumpToModule = (type) => {
  const routes = {
    case: '/app/case',
    warning: '/app/warning',
    assessment: '/app/assessment',
    document: '/app/document'
  }
  if (routes[type]) {
    router.push(routes[type])
  }
}

// 点击统计卡片跳转到对应模块
const jumpToStat = (stat) => {
  if (stat.path) {
    drillDownDialogVisible.value = false
    router.push(stat.path)
  }
}

// 查看案例详情
const viewCaseDetail = (row) => {
  router.push(`/app/case-detail-new/${row.caseId || row.id}`)
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 70) return '#409eff'
  if (percentage >= 50) return '#e6a23c'
  return '#f56c6c'
}

// 获取状态标签类型
const getStatusType = (status) => {
  const types = {
    '已结案': 'success',
    '审理中': 'primary',
    '待起诉': 'warning',
    '待处理': 'info'
  }
  return types[status] || 'info'
}

// 初始化下钻饼图
const initDrillDownPieChart = () => {
  if (drillDownPieChart.value) {
    const chart = echarts.init(drillDownPieChart.value)
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
        name: '案件类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {d}%'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: caseTypeDistribution.value.map(item => ({
          value: item.count,
          name: item.type,
          itemStyle: { color: item.color }
        }))
      }]
    })
  }
}

// 初始化图表
const initCharts = () => {
  // 案件类型分布饼图（左侧）
  if (caseTypePieChart.value) {
    const chart = echarts.init(caseTypePieChart.value)
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'center',
        textStyle: { fontSize: 11 }
      },
      series: [{
        name: '案件类型',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['65%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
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
        data: caseTypeDistribution.value
      }]
    })
  }

  // 案件趋势图（左侧）
  if (caseTrendChart.value) {
    const chart = echarts.init(caseTrendChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['案件数量'], bottom: 0 },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月']
      },
      yAxis: {
        type: 'value',
        name: '数量'
      },
      series: [{
        name: '案件数量',
        type: 'line',
        smooth: true,
        data: [45, 52, 48, 60, 55, 68],
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(84, 112, 198, 0.5)' },
              { offset: 1, color: 'rgba(84, 112, 198, 0.1)' }
            ]
          }
        },
        lineStyle: { color: '#5470c6', width: 3 },
        itemStyle: { color: '#5470c6' }
      }]
    })
  }

  // 案件分配流程图（中间）
  if (caseFlowChart.value) {
    const chart = echarts.init(caseFlowChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'funnel',
        left: '10%',
        top: 20,
        bottom: 20,
        width: '80%',
        min: 0,
        max: 100,
        minSize: '0%',
        maxSize: '100%',
        sort: 'descending',
        gap: 2,
        label: { show: true, position: 'inside' },
        labelLine: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 1 },
        emphasis: { label: { fontSize: 16 } },
        data: [
          { value: 100, name: '收案' },
          { value: 80, name: '立案' },
          { value: 60, name: '审查' },
          { value: 40, name: '起诉' },
          { value: 20, name: '审判' }
        ]
      }]
    })
  }

  // 案件类型分布饼图（中间）
  if (caseTypePieChartCenter.value) {
    const chart = echarts.init(caseTypePieChartCenter.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%', left: 'center' },
      series: [{
        type: 'pie',
        radius: '55%',
        center: ['50%', '45%'],
        data: [
          { value: 45, name: '刑事案件' },
          { value: 30, name: '民事案件' },
          { value: 15, name: '行政案件' },
          { value: 10, name: '执行案件' }
        ]
      }]
    })
  }

  // 质量评查分布饼图（右侧）
  if (qualityPieChart.value) {
    const chart = echarts.init(qualityPieChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%', left: 'center' },
      series: [{
        type: 'pie',
        radius: '60%',
        data: [
          { value: 70, name: '合格' },
          { value: 20, name: '良好' },
          { value: 8, name: '优秀' },
          { value: 2, name: '不合格' }
        ]
      }]
    })
  }
}

onMounted(() => {
  initCharts()
  loadCourtAssetSync()

  // 响应窗口大小变化
  window.addEventListener('resize', () => {
    if (caseTypePieChart.value) echarts.init(caseTypePieChart.value).resize()
    if (caseTrendChart.value) echarts.init(caseTrendChart.value).resize()
    if (caseFlowChart.value) echarts.init(caseFlowChart.value).resize()
    if (caseTypePieChartCenter.value) echarts.init(caseTypePieChartCenter.value).resize()
    if (qualityPieChart.value) echarts.init(qualityPieChart.value).resize()
    if (courtAssetTypeChart.value) echarts.init(courtAssetTypeChart.value).resize()
    if (courtDeptAssetChart.value) echarts.init(courtDeptAssetChart.value).resize()
  })
})
</script>

<style scoped>
.data-cockpit {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.top-stats {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon.case { background: linear-gradient(135deg, #5470c6, #91cc75); }
.stat-icon.quality { background: linear-gradient(135deg, #4facfe, #00f2fe); }
.stat-icon.risk { background: linear-gradient(135deg, #fa709a, #fee140); }
.stat-icon.completed { background: linear-gradient(135deg, #67c23a, #95d475); }

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.stat-trend {
  font-size: 12px;
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 3px;
}

.stat-trend.up { color: #67c23a; }
.stat-trend.down { color: #f56c6c; }

.cockpit-body {
  margin-top: 20px;
}

.dimension-card {
  height: calc(100vh - 280px);
  overflow-y: auto;
}

.dimension-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dimension-title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-container {
  margin: 15px 0;
}

.section-title {
  font-size: 14px;
  font-weight: bold;
  margin: 15px 0 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409eff;
}

/* 案件结构列表 */
.case-structure-list {
  margin-top: 10px;
}

.structure-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.structure-item:last-child {
  border-bottom: none;
}

.structure-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.structure-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.structure-name {
  font-size: 14px;
  color: #333;
}

.structure-value {
  display: flex;
  align-items: center;
  gap: 12px;
}

.structure-count {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.structure-percent {
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.case-structure-dimension {
  border-top: 4px solid #5470c6;
}

/* 推荐列表 */
.recommendation-list,
.stage-list,
.supervision-list {
  max-height: 250px;
  overflow-y: auto;
}

.recommendation-item,
.stage-item,
.supervision-item {
  padding: 10px;
  border-bottom: 1px solid #eee;
}

.recommendation-item:last-child,
.stage-item:last-child,
.supervision-item:last-child {
  border-bottom: none;
}

.rec-info,
.supervision-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.rec-title,
.supervision-title {
  font-size: 14px;
  color: #333;
}

.rec-views,
.supervision-time {
  font-size: 12px;
  color: #999;
}

.rec-rank {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5470c6, #91cc75);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 10px;
}

.rec-info {
  flex: 1;
}

.rec-title {
  font-size: 14px;
  margin-bottom: 5px;
}

.rec-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.supervision-status {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 10px;
}

.supervision-status.success { background: #67c23a; }
.supervision-status.warning { background: #e6a23c; }
.supervision-status.danger { background: #f56c6c; }

.drill-down-content {
  min-height: 500px;
}

.overview-content {
  padding: 20px;
}

.stat-card-clickable {
  cursor: pointer;
  padding: 10px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.stat-card-clickable:hover {
  background-color: #f5f7fa;
}

.structure-overview {
  padding: 20px;
}

.trend-up {
  color: #67c23a;
  font-weight: bold;
}

.trend-down {
  color: #f56c6c;
  font-weight: bold;
}

/* ============ 财物同步样式 ============ */
.asset-sync-section {
  margin-top: 20px;
}

.asset-sync-card {
  border-top: 4px solid #409eff;
}

.asset-sync-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 8px;
    color: #303133;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

.court-asset-stats {
  display: flex;
  gap: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
  border-radius: 10px;
}

.court-asset-stat {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    color: #fff;

    &.total { background: linear-gradient(135deg, #667eea, #764ba2); }
    &.value { background: linear-gradient(135deg, #f093fb, #f5576c); }
    &.frozen { background: linear-gradient(135deg, #4facfe, #00f2fe); }
    &.seized { background: linear-gradient(135deg, #fa709a, #fee140); }
    &.records { background: linear-gradient(135deg, #67c23a, #95d475); }
  }

  .stat-content {
    .stat-value {
      font-size: 22px;
      font-weight: 700;
      color: #303133;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 2px;
    }
  }
}

.recent-sync-section,
.review-verify-section {
  margin-top: 20px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .section-title {
      font-size: 14px;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 8px;
      color: #409eff;
    }
  }
}

.review-verify-form {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
}

.review-result {
  margin-top: 16px;
}
</style>
