<template>
  <div class="statistics-container" v-loading="loading">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>承办人考核统计分析</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedYear"
          type="year"
          placeholder="选择年份"
          style="width: 150px"
          @change="handleYearChange"
        />
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon total">
              <el-icon><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalAssessments }}</div>
              <div class="stat-label">考核总次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon avg">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.avgScore }}</div>
              <div class="stat-label">平均得分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon excellent">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.excellentRate }}%</div>
              <div class="stat-label">优良率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon cases">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.avgCases }}</div>
              <div class="stat-label">平均承办案件</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 等级分布和趋势分析 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>考核等级分布</span>
          </template>
          <div ref="levelDistributionChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>年度考核趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 承办人排名列表 -->
    <el-card shadow="never" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>承办人考核排名</span>
          <div class="filter-actions">
            <el-select
              v-model="filterForm.assessmentType"
              placeholder="考核类型"
              clearable
              style="width: 120px"
              @change="loadRanking"
            >
              <el-option label="年度" value="ANNUAL" />
              <el-option label="季度" value="QUARTERLY" />
              <el-option label="月度" value="MONTHLY" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table
        :data="rankingList"
        stripe
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#333' }"
        :default-sort="{ prop: 'avgTotalScore', order: 'descending' }"
      >
        <el-table-column label="排名" width="100">
          <template #default="{ $index }">
            <el-tag 
              :type="getRankType($index + 1)"
              size="large"
              effect="dark"
            >
              {{ $index + 1 }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="承办人" min-width="150">
          <template #default="{ row }">
            <div>
              <div style="font-weight: bold">{{ row.handlerName }}</div>
              <div style="font-size: 12px; color: #999">{{ row.departmentName }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="考核统计" min-width="200">
          <template #default="{ row }">
            <div style="font-size: 13px; line-height: 1.6">
              <div>
                考核次数: {{ row.totalAssessments }}
                <span style="margin-left: 15px">平均案件: {{ row.avgCaseCount }}</span>
              </div>
              <div>
                最高分: {{ row.bestScore }}
                <span style="margin-left: 15px">最低分: {{ row.worstScore }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="平均得分" width="150">
          <template #default="{ row }">
            <div style="text-align: center">
              <div
                :style="{
                  fontSize: '24px',
                  fontWeight: 'bold',
                  color: getScoreColor(row.avgTotalScore)
                }"
              >
                {{ row.avgTotalScore?.toFixed(1) || '0.0' }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="等级分布" min-width="180">
          <template #default="{ row }">
            <div style="display: flex; gap: 5px; flex-wrap: wrap">
              <el-tag type="success" size="small">优秀 {{ row.excellentCount }}</el-tag>
              <el-tag type="warning" size="small">良好 {{ row.goodCount }}</el-tag>
              <el-tag type="info" size="small">合格 {{ row.qualifiedCount }}</el-tag>
              <el-tag type="danger" size="small">待改进 {{ row.needImprovementCount }}</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="viewDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              type="success"
              size="small"
              text
              @click="compareWith(row)"
            >
              对比
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 承办人选择对话框 -->
    <el-dialog
      v-model="compareDialogVisible"
      title="选择对比承办人"
      width="500px"
    >
      <el-form :model="compareForm" label-width="100px">
        <el-form-item label="对比承办人">
          <el-select
            v-model="compareForm.handlerId2"
            placeholder="请选择对比承办人"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="handler in handlerList"
              :key="handler.id"
              :label="handler.realName + ' (' + handler.department + ')'"
              :value="handler.id"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="compareDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="startCompare">开始对比</el-button>
      </template>
    </el-dialog>

    <!-- 对比结果对话框 -->
    <el-dialog
      v-model="compareResultVisible"
      title="考核对比分析"
      width="800px"
    >
      <el-row :gutter="20" v-if="compareResult">
        <el-col :span="12">
          <el-card shadow="never" class="compare-card">
            <template #header>
              <span>{{ compareResult.handler1?.handlerName || '承办人1' }}</span>
            </template>
            <div class="compare-content">
              <div class="compare-item">
                <span class="label">平均得分:</span>
                <span class="value">{{ compareResult.handler1?.avgTotalScore?.toFixed(1) || '-' }}</span>
              </div>
              <div class="compare-item">
                <span class="label">优良率:</span>
                <span class="value">{{ calculateExcellentRate(compareResult.handler1) }}%</span>
              </div>
              <div class="compare-item">
                <span class="label">平均案件数:</span>
                <span class="value">{{ compareResult.handler1?.avgCaseCount?.toFixed(1) || '-' }}</span>
              </div>
              <div class="compare-item">
                <span class="label">优秀次数:</span>
                <span class="value">{{ compareResult.handler1?.excellentCount || 0 }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="never" class="compare-card">
            <template #header>
              <span>{{ compareResult.handler2?.handlerName || '承办人2' }}</span>
            </template>
            <div class="compare-content">
              <div class="compare-item">
                <span class="label">平均得分:</span>
                <span class="value">{{ compareResult.handler2?.avgTotalScore?.toFixed(1) || '-' }}</span>
              </div>
              <div class="compare-item">
                <span class="label">优良率:</span>
                <span class="value">{{ calculateExcellentRate(compareResult.handler2) }}%</span>
              </div>
              <div class="compare-item">
                <span class="label">平均案件数:</span>
                <span class="value">{{ compareResult.handler2?.avgCaseCount?.toFixed(1) || '-' }}</span>
              </div>
              <div class="compare-item">
                <span class="label">优秀次数:</span>
                <span class="value">{{ compareResult.handler2?.excellentCount || 0 }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div v-if="compareResult && compareResult.scoreDifference" style="margin-top: 20px; text-align: center">
        <el-divider>
          得分差距: 
          <span 
            :style="{
              color: compareResult.scoreDifference >= 0 ? '#67c23a' : '#f56c6c',
              fontSize: '20px',
              fontWeight: 'bold'
            }"
          >
            {{ compareResult.scoreDifference > 0 ? '+' : '' }}{{ compareResult.scoreDifference?.toFixed(1) }}
          </span>
        </el-divider>
        <div style="font-size: 14px; color: #666">
          {{ compareResult.betterHandler === compareResult.handler1?.id ? '承办人1' : '承办人2' }} 表现更优
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getHandlerStatistics,
  getDepartmentRanking,
  getTrendAnalysis,
  compareAssessments
} from '@/api/assessment'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const selectedYear = ref(new Date().getFullYear())
const statistics = reactive({
  totalAssessments: 0,
  avgScore: 0,
  excellentRate: 0,
  avgCases: 0
})

const rankingList = ref([])
const handlerList = ref([])

// 筛选
const filterForm = reactive({
  assessmentType: 'QUARTERLY'
})

// 对比相关
const compareDialogVisible = ref(false)
const compareResultVisible = ref(false)
const compareForm = reactive({
  handlerId1: null,
  handlerId2: null
})
const compareResult = ref(null)

// 图表
const levelDistributionChartRef = ref(null)
const trendChartRef = ref(null)
let levelChart = null
let trendChart = null

// 生命周期钩子
onMounted(() => {
  loadStatistics()
  loadRanking()
  loadHandlers()
  nextTick(() => {
    renderCharts()
  })
})

// ==================== 数据加载 ====================

async function loadStatistics() {
  loading.value = true
  try {
    // 模拟统计数据，实际应该从后端API获取
    statistics.totalAssessments = 128
    statistics.avgScore = 82.5
    statistics.excellentRate = 45.3
    statistics.avgCases = 36.8
    
    // 模拟排名列表数据
    rankingList.value = [
      {
        id: 1,
        handlerName: '李法官',
        departmentName: '民事审判庭',
        totalAssessments: 4,
        avgTotalScore: 92.5,
        bestScore: 95.0,
        worstScore: 88.0,
        avgCaseCount: 42.5,
        excellentCount: 3,
        goodCount: 1,
        qualifiedCount: 0,
        needImprovementCount: 0
      },
      {
        id: 2,
        handlerName: '王法官',
        departmentName: '刑事审判庭',
        totalAssessments: 4,
        avgTotalScore: 88.0,
        bestScore: 91.0,
        worstScore: 85.0,
        avgCaseCount: 38.2,
        excellentCount: 2,
        goodCount: 2,
        qualifiedCount: 0,
        needImprovementCount: 0
      },
      {
        id: 3,
        handlerName: '张法官',
        departmentName: '行政审判庭',
        totalAssessments: 4,
        avgTotalScore: 85.5,
        bestScore: 88.0,
        worstScore: 82.0,
        avgCaseCount: 35.0,
        excellentCount: 1,
        goodCount: 3,
        qualifiedCount: 0,
        needImprovementCount: 0
      },
      {
        id: 4,
        handlerName: '刘法官',
        departmentName: '执行局',
        totalAssessments: 4,
        avgTotalScore: 78.2,
        bestScore: 82.0,
        worstScore: 75.0,
        avgCaseCount: 45.0,
        excellentCount: 0,
        goodCount: 3,
        qualifiedCount: 1,
        needImprovementCount: 0
      },
      {
        id: 5,
        handlerName: '陈法官',
        departmentName: '立案庭',
        totalAssessments: 4,
        avgTotalScore: 75.8,
        bestScore: 80.0,
        worstScore: 72.0,
        avgCaseCount: 52.0,
        excellentCount: 0,
        goodCount: 2,
        qualifiedCount: 2,
        needImprovementCount: 0
      }
    ]
  } catch (error) {
    ElMessage.error('加载统计数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

async function loadRanking() {
  // 实际从后端加载
  console.log('加载排名列表，筛选条件:', filterForm)
}

function loadHandlers() {
  // 模拟承办人列表
  handlerList.value = [
    { id: 1, realName: '李法官', department: '民事审判庭' },
    { id: 2, realName: '王法官', department: '刑事审判庭' },
    { id: 3, realName: '张法官', department: '行政审判庭' },
    { id: 4, realName: '刘法官', department: '执行局' },
    { id: 5, realName: '陈法官', department: '立案庭' }
  ]
}

// ==================== 图表渲染 ====================

function renderCharts() {
  renderLevelDistributionChart()
  renderTrendChart()
}

function renderLevelDistributionChart() {
  if (!levelDistributionChartRef.value) return
  
  if (!levelChart) {
    levelChart = echarts.init(levelDistributionChartRef.value)
  }

  const excellent = rankingList.value.reduce((sum, r) => sum + (r.excellentCount || 0), 0)
  const good = rankingList.value.reduce((sum, r) => sum + (r.goodCount || 0), 0)
  const qualified = rankingList.value.reduce((sum, r) => sum + (r.qualifiedCount || 0), 0)
  const needImprove = rankingList.value.reduce((sum, r) => sum + (r.needImprovementCount || 0), 0)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '等级分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: excellent, name: '优秀', itemStyle: { color: '#67c23a' } },
          { value: good, name: '良好', itemStyle: { color: '#e6a23c' } },
          { value: qualified, name: '合格', itemStyle: { color: '#909399' } },
          { value: needImprove, name: '待改进', itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }

  levelChart.setOption(option)
}

function renderTrendChart() {
  if (!trendChartRef.value) return
  
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['第一季度', '第二季度', '第三季度', '第四季度']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['2022年', '2023年', '2024年']
    },
    yAxis: {
      type: 'value',
      min: 60,
      max: 100
    },
    series: [
      {
        name: '第一季度',
        type: 'line',
        data: [78, 82, 85],
        smooth: true,
        lineStyle: { width: 3 },
        itemStyle: { color: '#409eff' }
      },
      {
        name: '第二季度',
        type: 'line',
        data: [80, 85, 88],
        smooth: true,
        lineStyle: { width: 3 },
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '第三季度',
        type: 'line',
        data: [82, 86, 84],
        smooth: true,
        lineStyle: { width: 3 },
        itemStyle: { color: '#e6a23c' }
      },
      {
        name: '第四季度',
        type: 'line',
        data: [85, 88, 92],
        smooth: true,
        lineStyle: { width: 3 },
        itemStyle: { color: '#f56c6c' }
      }
    ]
  }

  trendChart.setOption(option)
}

// ==================== 操作处理 ====================

function handleYearChange() {
  loadStatistics()
  loadRanking()
}

async function refreshData() {
  await loadStatistics()
  loadRanking()
  nextTick(() => {
    renderCharts()
  })
  ElMessage.success('刷新完成')
}

function viewDetail(row) {
  router.push(`/app/assessment/list?handlerId=${row.id}`)
}

function compareWith(row) {
  compareForm.handlerId1 = row.id
  compareForm.handlerId2 = null
  compareResult.value = null
  compareDialogVisible.value = true
}

async function startCompare() {
  if (!compareForm.handlerId2) {
    ElMessage.warning('请选择对比承办人')
    return
  }

  try {
    // 模拟对比结果
    const handler1 = rankingList.value.find(r => r.id === compareForm.handlerId1)
    const handler2 = rankingList.value.find(r => r.id === compareForm.handlerId2)

    compareResult.value = {
      handler1: handler1,
      handler2: handler2,
      scoreDifference: handler1.avgTotalScore - handler2.avgTotalScore,
      betterHandler: handler1.avgTotalScore >= handler2.avgTotalScore ? handler1.id : handler2.id
    }

    compareDialogVisible.value = false
    compareResultVisible.value = true
  } catch (error) {
    ElMessage.error('对比失败')
    console.error(error)
  }
}

// ==================== 辅助方法 ====================

function getRankType(rank) {
  if (rank === 1) return 'warning' // 金色
  if (rank === 2) return 'info' // 银色
  if (rank === 3) return 'danger' // 铜色
  return ''
}

function getScoreColor(score) {
  if (!score) return '#999'
  if (score >= 90) return '#67c23a'
  if (score >= 75) return '#e6a23c'
  if (score >= 60) return '#409eff'
  return '#f56c6c'
}

function calculateExcellentRate(summary) {
  if (!summary || !summary.totalAssessments) return 0
  const excellentAndGood = (summary.excellentCount || 0) + (summary.goodCount || 0)
  return ((excellentAndGood / summary.totalAssessments) * 100).toFixed(1)
}
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stat-cards .el-card {
  border-radius: 12px;
  transition: transform 0.3s;
}

.stat-cards .el-card:hover {
  transform: translateY(-5px);
}

.stat-card .stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 28px;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon.avg {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon.excellent {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-icon.cases {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.stat-info .stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.stat-info .stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-actions {
  display: flex;
  gap: 10px;
}

.compare-card {
  border-radius: 8px;
}

.compare-content {
  padding: 10px 0;
}

.compare-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.compare-item:last-child {
  border-bottom: none;
}

.compare-item .label {
  color: #666;
  font-size: 14px;
}

.compare-item .value {
  font-weight: bold;
  font-size: 16px;
  color: #333;
}

/* 响应式 */
@media (max-width: 768px) {
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 24px;
  }
  
  .stat-info .stat-value {
    font-size: 24px;
  }
}
</style>
