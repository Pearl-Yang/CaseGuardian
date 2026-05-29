<template>
  <div class="assessment-detail-container" v-loading="loading">
    <!-- 返回按钮 -->
    <div class="page-header">
      <el-button @click="goBack" type="primary" plain>
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
      <div class="header-actions">
        <el-button 
          type="success" 
          @click="submitAssessment" 
          v-if="assessment.status === 'DRAFT'"
        >
          <el-icon><Promotion /></el-icon> 提交考核
        </el-button>
        <el-button 
          type="warning" 
          @click="confirmAssessment" 
          v-if="assessment.status === 'SUBMITTED'"
        >
          <el-icon><Check /></el-icon> 确认考核
        </el-button>
        <el-button 
          type="info" 
          @click="archiveAssessment" 
          v-if="assessment.status === 'CONFIRMED'"
        >
          <el-icon><Folder /></el-icon> 归档考核
        </el-button>
        <el-button @click="exportReport">
          <el-icon><Download /></el-icon> 导出报表
        </el-button>
      </div>
    </div>

    <!-- 基本信息卡片 -->
    <el-card shadow="never" class="info-card">
      <template #header>
        <div class="card-header">
          <span>考核基本信息</span>
          <div>
            <el-tag :type="getStatusType(assessment.status)">
              {{ getStatusDesc(assessment.status) }}
            </el-tag>
            <el-tag :type="getLevelTagType(assessment.level)" style="margin-left: 10px">
              {{ getLevelDesc(assessment.level) }}
            </el-tag>
          </div>
        </div>
      </template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="考核类型">
          {{ getAssessmentTypeDesc(assessment.assessmentType) }}
        </el-descriptions-item>
        <el-descriptions-item label="考核周期">
          {{ assessment.startDate }} 至 {{ assessment.endDate }}
        </el-descriptions-item>
        <el-descriptions-item label="总分">
          <span 
            :style="{
              fontSize: '24px',
              fontWeight: 'bold',
              color: getScoreColor(assessment.totalScore)
            }"
          >
            {{ assessment.totalScore?.toFixed(1) || '0.0' }}
          </span>
        </el-descriptions-item>
        
        <el-descriptions-item label="承办人">
          {{ assessment.handlerName }}
        </el-descriptions-item>
        <el-descriptions-item label="部门">
          {{ assessment.departmentName }}
        </el-descriptions-item>
        <el-descriptions-item label="排名">
          <span v-if="assessment.ranking" style="font-size: 18px; color: #e6a23c; font-weight: bold">
            #{{ assessment.ranking }}
          </span>
          <span v-else>-</span>
        </el-descriptions-item>
        
        <el-descriptions-item label="总案件数">
          {{ assessment.totalCases || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="已结案">
          {{ assessment.completedCases || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="未结案">
          {{ assessment.pendingCases || 0 }}
        </el-descriptions-item>
        
        <el-descriptions-item label="平均效率分" :span="1">
          {{ assessment.avgEfficiencyScore?.toFixed(1) || '0.0' }}
        </el-descriptions-item>
        <el-descriptions-item label="平均质量分" :span="1">
          {{ assessment.avgQualityScore?.toFixed(1) || '0.0' }}
        </el-descriptions-item>
        <el-descriptions-item label="平均合规分" :span="1">
          {{ assessment.avgComplianceScore?.toFixed(1) || '0.0' }}
        </el-descriptions-item>
      </el-descriptions>

      <div v-if="assessment.comment" style="margin-top: 20px">
        <el-divider>考核评语</el-divider>
        <div class="comment-box">{{ assessment.comment }}</div>
      </div>
    </el-card>

    <!-- 考核得分趋势图表 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>考核得分趋势</span>
          </template>
          <div ref="scoreTrendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>案件类型分布</span>
          </template>
          <div ref="caseTypeChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 案件明细表格 -->
    <el-card shadow="never" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>案件明细（共 {{ details.length }} 件）</span>
          <div>
            <el-tag type="success">按时完成: {{ ontimeCount }}</el-tag>
            <el-tag type="danger" style="margin-left: 10px">超期案件: {{ overdueCount }}</el-tag>
          </div>
        </div>
      </template>

      <el-table
        :data="details"
        stripe
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#333' }"
      >
        <el-table-column prop="caseNo" label="案件编号" width="140" />
        
        <el-table-column label="案件名称" min-width="200">
          <template #default="{ row }">
            <el-link 
              type="primary" 
              @click="viewCase(row.caseId)"
              :underline="false"
            >
              {{ row.caseName }}
            </el-link>
          </template>
        </el-table-column>

        <el-table-column prop="caseType" label="案件类型" width="100" />

        <el-table-column label="时间节点" width="120">
          <template #default="{ row }">
            <div style="font-size: 13px">
              <div>立案: {{ formatDate(row.caseStartDate) }}</div>
              <div v-if="row.caseEndDate">结案: {{ formatDate(row.caseEndDate) }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="时效状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="row.isOverdue ? 'danger' : 'success'"
              size="small"
            >
              {{ row.isOverdue ? '超期' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="归档状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getArchiveTagType(row)"
              size="small"
            >
              {{ row.isArchived ? '已归档' : '未归档' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="指标得分" min-width="280">
          <template #default="{ row }">
            <div style="font-size: 13px; line-height: 1.8">
              <div>
                <span style="color: #666">案件数:</span>
                <span style="font-weight: bold; margin-left: 5px">
                  {{ row.caseCountScore?.toFixed(1) || '0.0' }}
                </span>
              </div>
              <div>
                <span style="color: #666">办结率:</span>
                <span style="font-weight: bold; margin-left: 5px">
                  {{ row.completionScore?.toFixed(1) || '0.0' }}
                </span>
              </div>
              <div>
                <span style="color: #666">时效分:</span>
                <span 
                  :style="{
                    fontWeight: 'bold', 
                    marginLeft: '5px',
                    color: row.timeLimitScore >= 18 ? '#67c23a' : '#f56c6c'
                  }"
                >
                  {{ row.timeLimitScore?.toFixed(1) || '0.0' }}
                </span>
              </div>
              <div>
                <span style="color: #666">文书分:</span>
                <span style="font-weight: bold; margin-left: 5px">
                  {{ row.documentScore?.toFixed(1) || '0.0' }}
                </span>
              </div>
              <div>
                <span style="color: #666">归档分:</span>
                <span style="font-weight: bold; margin-left: 5px">
                  {{ row.archiveScore?.toFixed(1) || '0.0' }}
                </span>
              </div>
              <div style="border-top: 1px solid #eee; margin-top: 5px; padding-top: 5px">
                <span style="color: #333; font-weight: bold">总分:</span>
                <span 
                  :style="{
                    fontWeight: 'bold',
                    fontSize: '16px',
                    marginLeft: '5px',
                    color: getScoreColor(row.calculateTotalScore())
                  }"
                >
                  {{ row.calculateTotalScore().toFixed(1) }}
                </span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              text
              @click="viewCase(row.caseId)"
            >
              查看案件
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 底部统计信息 -->
    <el-card shadow="never" style="margin-top: 20px">
      <template #header>
        <span>考核统计分析</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">按时完成率</div>
            <div class="stat-value" :style="{ color: ontimeRate >= 80 ? '#67c23a' : '#f56c6c' }">
              {{ ontimeRate.toFixed(1) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">归档及时率</div>
            <div class="stat-value" :style="{ color: archiveRate >= 80 ? '#67c23a' : '#f56c6c' }">
              {{ archiveRate.toFixed(1) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">办结率</div>
            <div class="stat-value">
              {{ completionRate.toFixed(1) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">超期案件数</div>
            <div class="stat-value" style="color: #f56c6c">
              {{ overdueCount }} 件
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  getAssessmentById,
  getAssessmentDetails,
  submitAssessment as submitAssessmentApi,
  confirmAssessment as confirmAssessmentApi,
  archiveAssessment as archiveAssessmentApi,
  deleteAssessment as deleteAssessmentApi,
  exportAssessmentReport
} from '@/api/assessment'

const route = useRoute()
const router = useRouter()

// 响应式数据
const loading = ref(false)
const assessment = ref({})
const details = ref([])
const scoreTrendChartRef = ref(null)
const caseTypeChartRef = ref(null)

// 图表实例
let scoreTrendChart = null
let caseTypeChart = null

// 计算属性
const ontimeCount = computed(() => {
  return details.value.filter(d => !d.isOverdue).length
})

const overdueCount = computed(() => {
  return details.value.filter(d => d.isOverdue).length
})

const ontimeRate = computed(() => {
  if (details.value.length === 0) return 0
  return (ontimeCount.value / details.value.length) * 100
})

const archiveRate = computed(() => {
  const archived = details.value.filter(d => d.isArchived && !d.isArchiveOverdue).length
  return details.value.length > 0 ? (archived / details.value.length) * 100 : 0
})

const completionRate = computed(() => {
  const completed = details.value.filter(d => d.caseEndDate).length
  return details.value.length > 0 ? (completed / details.value.length) * 100 : 0
})

// 生命周期钩子
onMounted(() => {
  const assessmentId = route.params.id
  if (assessmentId) {
    loadAssessmentDetail(assessmentId)
  }
})

// ==================== 数据加载 ====================

async function loadAssessmentDetail(id) {
  loading.value = true
  try {
    // 并行加载考核基本信息和明细
    const [assessmentRes, detailsRes] = await Promise.all([
      getAssessmentById(id),
      getAssessmentDetails(id)
    ])
    
    assessment.value = assessmentRes.data || {}
    details.value = detailsRes.data || []
    
    // 渲染图表
    nextTick(() => {
      renderCharts()
    })
    
  } catch (error) {
    ElMessage.error('加载考核详情失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// ==================== 图表渲染 ====================

function renderCharts() {
  renderScoreTrendChart()
  renderCaseTypeChart()
}

function renderScoreTrendChart() {
  if (!scoreTrendChartRef.value) return
  
  if (!scoreTrendChart) {
    scoreTrendChart = echarts.init(scoreTrendChartRef.value)
  }

  // 按月份聚合数据
  const monthlyData = {}
  details.value.forEach(detail => {
    const month = detail.caseStartDate ? new Date(detail.caseStartDate).getMonth() + 1 : 1
    if (!monthlyData[month]) {
      monthlyData[month] = []
    }
    monthlyData[month].push(detail)
  })

  const months = []
  const avgScores = []
  const caseCounts = []

  for (let i = 1; i <= 12; i++) {
    if (monthlyData[i] && monthlyData[i].length > 0) {
      months.push(`${i}月`)
      const total = monthlyData[i].reduce((sum, d) => sum + d.calculateTotalScore(), 0)
      avgScores.push((total / monthlyData[i].length).toFixed(1))
      caseCounts.push(monthlyData[i].length)
    }
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['平均得分', '案件数量']
    },
    xAxis: {
      type: 'category',
      data: months
    },
    yAxis: [
      {
        type: 'value',
        name: '得分',
        min: 0,
        max: 100
      },
      {
        type: 'value',
        name: '案件数',
        min: 0
      }
    ],
    series: [
      {
        name: '平均得分',
        type: 'line',
        yAxisIndex: 0,
        data: avgScores,
        smooth: true,
        itemStyle: { color: '#409eff' },
        lineStyle: { width: 3 }
      },
      {
        name: '案件数量',
        type: 'bar',
        yAxisIndex: 1,
        data: caseCounts,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }

  scoreTrendChart.setOption(option)
}

function renderCaseTypeChart() {
  if (!caseTypeChartRef.value) return
  
  if (!caseTypeChart) {
    caseTypeChart = echarts.init(caseTypeChartRef.value)
  }

  // 统计案件类型分布
  const typeCounts = {}
  details.value.forEach(detail => {
    const type = detail.caseType || '未知'
    typeCounts[type] = (typeCounts[type] || 0) + 1
  })

  const data = Object.keys(typeCounts).map(key => ({
    value: typeCounts[key],
    name: key
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}件 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '案件类型分布',
        type: 'pie',
        radius: '60%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  caseTypeChart.setOption(option)
}

// ==================== 操作处理 ====================

function goBack() {
  router.back()
}

async function submitAssessment() {
  try {
    await ElMessageBox.prompt('请输入考核评语', '提交考核', {
      confirmButtonText: '提交',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请输入考核评语'
    }).then(async ({ value }) => {
      await submitAssessmentApi(assessment.value.id, value)
      ElMessage.success('提交成功')
      loadAssessmentDetail(assessment.value.id)
    }).catch(() => {})
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

async function confirmAssessment() {
  try {
    await ElMessageBox.confirm(
      '确认后考核将无法修改，是否确认考核？',
      '确认考核',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await confirmAssessmentApi(assessment.value.id)
    ElMessage.success('确认成功')
    loadAssessmentDetail(assessment.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

async function archiveAssessment() {
  try {
    await ElMessageBox.confirm(
      '归档后考核将锁定不可修改，是否归档？',
      '归档确认',
      {
        confirmButtonText: '归档',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await archiveAssessmentApi(assessment.value.id)
    ElMessage.success('归档成功')
    loadAssessmentDetail(assessment.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归档失败')
    }
  }
}

async function exportReport() {
  try {
    const response = await exportAssessmentReport(assessment.value.id)
    const blob = new Blob([response])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `考核详情_${assessment.value.handlerName}_${assessment.value.year}.txt`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

function viewCase(caseId) {
  // 跳转到案件详情页
  router.push('/app/case-detail-new/' + caseId)
}

// ==================== 辅助方法 ====================

function getAssessmentTypeDesc(type) {
  const types = {
    ANNUAL: '年度考核',
    QUARTERLY: '季度考核',
    MONTHLY: '月度考核'
  }
  return types[type] || type
}

function getLevelDesc(level) {
  const levels = {
    EXCELLENT: '优秀',
    GOOD: '良好',
    QUALIFIED: '合格',
    NEED_IMPROVEMENT: '待改进'
  }
  return levels[level] || level
}

function getLevelTagType(level) {
  const types = {
    EXCELLENT: 'success',
    GOOD: 'warning',
    QUALIFIED: 'info',
    NEED_IMPROVEMENT: 'danger'
  }
  return types[level] || 'info'
}

function getScoreColor(score) {
  if (!score) return '#999'
  if (score >= 90) return '#67c23a'
  if (score >= 75) return '#e6a23c'
  if (score >= 60) return '#409eff'
  return '#f56c6c'
}

function getStatusDesc(status) {
  const statuses = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    CONFIRMED: '已确认',
    ARCHIVED: '已归档'
  }
  return statuses[status] || status
}

function getStatusType(status) {
  const types = {
    DRAFT: 'info',
    SUBMITTED: 'warning',
    CONFIRMED: 'success',
    ARCHIVED: ''
  }
  return types[status] || 'info'
}

function getArchiveTagType(row) {
  if (!row.isArchived) return 'info'
  return row.isArchiveOverdue ? 'danger' : 'success'
}

function formatDate(date) {
  if (!date) return '-'
  return date
}
</script>

<style scoped>
.assessment-detail-container {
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

.header-actions {
  display: flex;
  gap: 10px;
}

.info-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-box {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 6px;
  line-height: 1.6;
  color: #666;
}

.stat-item {
  text-align: center;
  padding: 20px;
}

.stat-item .stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.stat-item .stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

/* 响应式调整 */
.el-card {
  border-radius: 8px;
}

.el-descriptions {
  margin-top: 10px;
}
</style>
