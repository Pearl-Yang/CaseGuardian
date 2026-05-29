<template>
  <div class="intelligent-assessment-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>智能评查管理</h2>
        <el-tag type="success" effect="plain">
          <el-icon><Cpu /></el-icon>
          AI 智能驱动
        </el-tag>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="startBatchAssessment">
          <el-icon><Cpu /></el-icon>
          发起智能评查
        </el-button>
        <el-button @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

    <!-- 功能说明卡片 -->
    <div class="intro-card">
      <div class="intro-content">
        <div class="intro-icon">
          <el-icon><MagicStick /></el-icon>
        </div>
        <div class="intro-text">
          <h4>智能评查功能说明</h4>
          <p>系统通过 AI 技术自动对案件进行多维度评查，包括实体合规、程序规范、文书质量、财物管理等。可根据需要配置评查范围、评查强度和评分权重。</p>
        </div>
      </div>
      <div class="intro-stats">
        <div class="stat-item">
          <span class="stat-value">{{ assessmentStats.completedCases }}</span>
          <span class="stat-label">本月已评查</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ assessmentStats.qualityRate }}%</span>
          <span class="stat-label">合格率</span>
        </div>
      </div>
    </div>

    <!-- 评查概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon blue">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ assessmentStats.totalCases }}</div>
              <div class="overview-label">待评查案件</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ assessmentStats.completedCases }}</div>
              <div class="overview-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon orange">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ assessmentStats.processingCases }}</div>
              <div class="overview-label">评查中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon purple">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ assessmentStats.qualityRate }}%</div>
              <div class="overview-label">合格率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 评查功能区 -->
    <el-row :gutter="20">
      <!-- 左侧：评查配置 -->
      <el-col :span="8">
        <el-card shadow="never" class="config-card">
          <template #header>
            <div class="card-header">
              <span>评查配置</span>
              <el-button link type="primary" @click="resetConfig">
                <el-icon><RefreshLeft /></el-icon>
                恢复默认
              </el-button>
            </div>
          </template>
          
          <el-form :model="assessmentConfig" label-width="100px">
            <el-form-item label="评查范围">
              <el-select v-model="assessmentConfig.scope" placeholder="请选择" style="width: 100%">
                <el-option label="全院案件" value="all" />
                <el-option label="本部门案件" value="dept" />
                <el-option label="指定案件" value="specific" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="评查类型">
              <el-checkbox-group v-model="assessmentConfig.types">
                <el-checkbox label="entity">实体评查</el-checkbox>
                <el-checkbox label="procedure">程序评查</el-checkbox>
                <el-checkbox label="document">文书评查</el-checkbox>
                <el-checkbox label="property">财物评查</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="评查强度">
              <el-slider 
                v-model="assessmentConfig.intensity" 
                :marks="intensityMarks"
                :step="1"
                :min="1"
                :max="5"
              />
              <div class="intensity-labels">
                <span>基础</span>
                <span>标准</span>
                <span>严格</span>
              </div>
            </el-form-item>
            
            <el-form-item label="自动评查">
              <el-switch v-model="assessmentConfig.autoAssessment" />
              <span class="config-tip">开启后新结案案件自动进入评查</span>
            </el-form-item>
            
            <el-form-item label="评分权重">
              <div class="weight-config">
                <div class="weight-item">
                  <span>实体方面</span>
                  <el-input-number v-model="assessmentConfig.weights.entity" :min="0" :max="100" size="small" />
                </div>
                <div class="weight-item">
                  <span>程序方面</span>
                  <el-input-number v-model="assessmentConfig.weights.procedure" :min="0" :max="100" size="small" />
                </div>
                <div class="weight-item">
                  <span>文书方面</span>
                  <el-input-number v-model="assessmentConfig.weights.document" :min="0" :max="100" size="small" />
                </div>
                <div class="weight-item">
                  <span>财物方面</span>
                  <el-input-number v-model="assessmentConfig.weights.property" :min="0" :max="100" size="small" />
                </div>
              </div>
              <div class="weight-total" :class="{ error: totalWeight !== 100 }">
                权重合计：{{ totalWeight }}%（需等于100%）
              </div>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 中间：评查任务列表 -->
      <el-col :span="10">
        <el-card shadow="never" class="task-card">
          <template #header>
            <div class="card-header">
              <span>评查任务</span>
              <el-select v-model="taskFilter" size="small" style="width: 120px">
                <el-option label="全部" value="all" />
                <el-option label="待评查" value="pending" />
                <el-option label="评查中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
            </div>
          </template>

          <div class="task-list">
            <div 
              v-for="task in filteredTasks" 
              :key="task.id"
              class="task-item"
              :class="task.status"
              @click="selectTask(task)"
            >
              <div class="task-header">
                <span class="task-name">{{ task.caseName }}</span>
                <el-tag size="small" :type="getStatusType(task.status)">
                  {{ getStatusText(task.status) }}
                </el-tag>
              </div>
              <div class="task-info">
                <span class="task-no">案件编号：{{ task.caseNo }}</span>
                <span class="task-handler">承办人：{{ task.handler }}</span>
              </div>
              <div class="task-progress" v-if="task.status === 'processing'">
                <el-progress :percentage="task.progress" :stroke-width="6" />
                <span class="progress-text">评查进度：{{ task.progress }}%</span>
              </div>
              <div class="task-score" v-if="task.status === 'completed'">
                <span class="score-label">评查得分：</span>
                <span class="score-value" :class="getScoreClass(task.score)">{{ task.score }}分</span>
                <el-tag size="small" :type="getLevelType(task.level)">{{ task.levelText }}</el-tag>
              </div>
            </div>

            <el-empty v-if="filteredTasks.length === 0" description="暂无评查任务" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：评查详情 -->
      <el-col :span="6">
        <el-card shadow="never" class="detail-card">
          <template #header>
            <span>评查详情</span>
          </template>

          <div v-if="selectedTask" class="detail-content">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="案件名称">{{ selectedTask.caseName }}</el-descriptions-item>
              <el-descriptions-item label="案件编号">{{ selectedTask.caseNo }}</el-descriptions-item>
              <el-descriptions-item label="承办人">{{ selectedTask.handler }}</el-descriptions-item>
              <el-descriptions-item label="评查类型">
                <el-tag size="small" v-for="type in selectedTask.types" :key="type" style="margin-right: 4px">
                  {{ getTypeName(type) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="评查时间">{{ selectedTask.assessmentTime }}</el-descriptions-item>
            </el-descriptions>

            <!-- 评查结果 -->
            <div class="result-section" v-if="selectedTask.status === 'completed'">
              <div class="result-title">评查结果</div>
              <div class="result-score">
                <div class="score-circle" :class="getScoreClass(selectedTask.score)">
                  <span class="score-number">{{ selectedTask.score }}</span>
                  <span class="score-unit">分</span>
                </div>
              </div>

              <div class="result-breakdown">
                <div class="breakdown-item" v-for="item in selectedTask.breakdown" :key="item.name">
                  <div class="breakdown-header">
                    <span class="breakdown-name">{{ item.name }}</span>
                    <span class="breakdown-score" :class="getScoreClass(item.score)">{{ item.score }}分</span>
                  </div>
                  <el-progress :percentage="item.percent" :color="getScoreColor(item.score)" :stroke-width="4" />
                </div>
              </div>

              <div class="result-issues">
                <div class="issues-title">
                  <el-icon><Warning /></el-icon>
                  发现问题
                </div>
                <div class="issue-list">
                  <div v-for="issue in selectedTask.issues" :key="issue.id" class="issue-item">
                    <el-tag size="small" :type="getIssueType(issue.level)">{{ issue.levelText }}</el-tag>
                    <span class="issue-text">{{ issue.content }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="detail-actions">
              <el-button type="primary" size="small" @click="viewFullDetail">
                查看完整报告
              </el-button>
              <el-button size="small" @click="reAssess" v-if="selectedTask.status === 'completed'">
                重新评查
              </el-button>
            </div>
          </div>

          <el-empty v-else description="请选择要查看详情的评查任务" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 评查报告弹窗 -->
    <el-dialog
      v-model="reportDialogVisible"
      title="评查报告"
      width="900px"
      top="5vh"
    >
      <div v-if="selectedTask" class="report-content">
        <el-card shadow="never">
          <template #header>
            <div class="report-header">
              <div class="report-title">
                <h3>{{ selectedTask.caseName }}</h3>
                <p>案件编号：{{ selectedTask.caseNo }}</p>
              </div>
              <div class="report-score">
                <div class="score-display">
                  <span class="score-num">{{ selectedTask.score }}</span>
                  <span class="score-unit">分</span>
                </div>
                <el-tag :type="getLevelType(selectedTask.level)" size="large">{{ selectedTask.levelText }}</el-tag>
              </div>
            </div>
          </template>

          <el-tabs v-model="reportTab">
            <el-tab-pane label="评查总览" name="overview">
              <div class="overview-section">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div ref="radarChartRef" style="height: 300px"></div>
                  </el-col>
                  <el-col :span="12">
                    <div class="score-breakdown">
                      <h4>评分明细</h4>
                      <div v-for="item in selectedTask.breakdown" :key="item.name" class="breakdown-row">
                        <span class="breakdown-label">{{ item.name }}</span>
                        <el-progress :percentage="item.percent" :color="getScoreColor(item.score)" :stroke-width="8" style="flex: 1" />
                        <span class="breakdown-value">{{ item.score }}分</span>
                      </div>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
            <el-tab-pane label="问题清单" name="issues">
              <el-table :data="selectedTask.issues" style="width: 100%">
                <el-table-column prop="category" label="类别" width="100" />
                <el-table-column prop="content" label="问题描述" />
                <el-table-column prop="level" label="严重程度" width="100">
                  <template #default="{ row }">
                    <el-tag size="small" :type="getIssueType(row.level)">{{ row.levelText }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="suggestion" label="整改建议" />
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="逐项评查" name="details">
              <div class="assessment-details">
                <div v-for="item in selectedTask.detailItems" :key="item.id" class="detail-item">
                  <div class="detail-header">
                    <span class="detail-name">{{ item.name }}</span>
                    <el-tag size="small" :type="getIssueType(item.level)">{{ item.levelText }}</el-tag>
                  </div>
                  <div class="detail-content">
                    <div class="detail-row">
                      <span class="detail-label">评查标准：</span>
                      <span class="detail-value">{{ item.standard }}</span>
                    </div>
                    <div class="detail-row">
                      <span class="detail-label">检查结果：</span>
                      <span class="detail-value" :class="item.result === 'pass' ? 'text-success' : 'text-warning'">
                        {{ item.resultText }}
                      </span>
                    </div>
                    <div class="detail-row" v-if="item.remark">
                      <span class="detail-label">详细说明：</span>
                      <span class="detail-value">{{ item.remark }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>
      <template #footer>
        <el-button @click="reportDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Cpu,
  Download,
  FolderOpened,
  CircleCheck,
  Clock,
  TrendCharts,
  RefreshLeft,
  Warning,
  MagicStick
} from '@element-plus/icons-vue'

// 统计数据
const assessmentStats = reactive({
  totalCases: 156,
  completedCases: 89,
  processingCases: 12,
  qualityRate: 94.2
})

// 评查配置
const assessmentConfig = reactive({
  scope: 'dept',
  types: ['entity', 'procedure', 'document', 'property'],
  intensity: 3,
  autoAssessment: true,
  weights: {
    entity: 40,
    procedure: 25,
    document: 20,
    property: 15
  }
})

const intensityMarks = {
  1: '基础',
  2: '',
  3: '标准',
  4: '',
  5: '严格'
}

const totalWeight = computed(() => {
  return Object.values(assessmentConfig.weights).reduce((sum, val) => sum + val, 0)
})

// 评查任务
const taskFilter = ref('all')
const tasks = ref([
  {
    id: 1,
    caseName: '张三盗窃案',
    caseNo: 'CASE2026001',
    handler: '李检察官',
    status: 'completed',
    progress: 100,
    score: 92,
    level: 'good',
    levelText: '良好',
    types: ['entity', 'procedure', 'document'],
    assessmentTime: '2026-04-20 14:30',
    breakdown: [
      { name: '实体方面', score: 38, percent: 95 },
      { name: '程序方面', score: 24, percent: 96 },
      { name: '文书方面', score: 18, percent: 90 },
      { name: '财物方面', score: 12, percent: 100 }
    ],
    issues: [
      { id: 1, level: 'minor', levelText: '轻微', content: '起诉书格式略有瑕疵', category: '文书' },
      { id: 2, level: 'minor', levelText: '轻微', content: '证据目录编排序号不规范', category: '程序' }
    ]
  },
  {
    id: 2,
    caseName: '王五故意伤害案',
    caseNo: 'CASE2026002',
    handler: '张检察官',
    status: 'processing',
    progress: 65,
    types: ['entity', 'procedure', 'document'],
    breakdown: []
  },
  {
    id: 3,
    caseName: '李四诈骗案',
    caseNo: 'CASE2026003',
    handler: '王检察官',
    status: 'pending',
    progress: 0,
    types: ['entity', 'procedure']
  },
  {
    id: 4,
    caseName: '赵六交通肇事案',
    caseNo: 'CASE2026004',
    handler: '刘检察官',
    status: 'completed',
    progress: 100,
    score: 85,
    level: 'qualified',
    levelText: '合格',
    types: ['entity', 'procedure', 'document', 'property'],
    assessmentTime: '2026-04-19 10:20',
    breakdown: [
      { name: '实体方面', score: 35, percent: 88 },
      { name: '程序方面', score: 22, percent: 88 },
      { name: '文书方面', score: 16, percent: 80 },
      { name: '财物方面', score: 12, percent: 80 }
    ],
    issues: [
      { id: 1, level: 'general', levelText: '一般', content: '涉案财物登记不完整', category: '财物' },
      { id: 2, level: 'general', levelText: '一般', content: '强制措施审批程序缺失', category: '程序' }
    ]
  },
  {
    id: 5,
    caseName: '陈七合同纠纷案',
    caseNo: 'CASE2026005',
    handler: '周检察官',
    status: 'completed',
    progress: 100,
    score: 98,
    level: 'excellent',
    levelText: '优秀',
    types: ['entity', 'procedure', 'document'],
    assessmentTime: '2026-04-18 16:45',
    breakdown: [
      { name: '实体方面', score: 39, percent: 98 },
      { name: '程序方面', score: 25, percent: 100 },
      { name: '文书方面', score: 20, percent: 100 },
      { name: '财物方面', score: 14, percent: 93 }
    ],
    issues: []
  }
])

const filteredTasks = computed(() => {
  if (taskFilter.value === 'all') return tasks.value
  return tasks.value.filter(t => t.status === taskFilter.value)
})

// 选中任务
const selectedTask = ref(null)
const reportDialogVisible = ref(false)
const reportTab = ref('overview')
const radarChartRef = ref(null)

// 选择任务
const selectTask = (task) => {
  selectedTask.value = task
}

// 获取状态
const getStatusType = (status) => {
  const types = {
    pending: 'info',
    processing: 'warning',
    completed: 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待评查',
    processing: '评查中',
    completed: '已完成'
  }
  return texts[status] || status
}

// 获取评分等级
const getScoreClass = (score) => {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 70) return 'qualified'
  return 'unqualified'
}

const getScoreColor = (score) => {
  if (score >= 90) return '#67c23a'
  if (score >= 80) return '#409eff'
  if (score >= 70) return '#e6a23c'
  return '#f56c6c'
}

const getLevelType = (level) => {
  const types = {
    excellent: 'success',
    good: 'primary',
    qualified: 'warning',
    unqualified: 'danger'
  }
  return types[level] || 'info'
}

const getTypeName = (type) => {
  const names = {
    entity: '实体',
    procedure: '程序',
    document: '文书',
    property: '财物'
  }
  return names[type] || type
}

const getIssueType = (level) => {
  const types = {
    minor: 'info',
    general: 'warning',
    serious: 'danger'
  }
  return types[level] || 'info'
}

// 操作方法
const startBatchAssessment = () => {
  ElMessage.info('正在启动智能评查...')
}

const exportReport = () => {
  ElMessage.success('报告导出成功')
}

const resetConfig = () => {
  Object.assign(assessmentConfig, {
    scope: 'all',
    types: ['entity', 'procedure', 'document', 'property'],
    intensity: 3,
    autoAssessment: true,
    weights: { entity: 40, procedure: 25, document: 20, property: 15 }
  })
  ElMessage.success('已恢复默认配置')
}

const viewFullDetail = () => {
  if (selectedTask.value) {
    reportDialogVisible.value = true
    nextTick(() => {
      initRadarChart()
    })
  }
}

const reAssess = () => {
  ElMessage.info('正在重新评查...')
}

const initRadarChart = () => {
  if (radarChartRef.value && selectedTask.value) {
    const chart = echarts.init(radarChartRef.value)
    const breakdown = selectedTask.value.breakdown || []
    chart.setOption({
      tooltip: {},
      radar: {
        indicator: breakdown.map(item => ({
          name: item.name,
          max: 100
        }))
      },
      series: [{
        type: 'radar',
        data: [{
          value: breakdown.map(item => item.percent),
          name: '评查得分率',
          areaStyle: {
            color: 'rgba(64, 158, 255, 0.3)'
          },
          lineStyle: {
            color: '#409eff'
          },
          itemStyle: {
            color: '#409eff'
          }
        }]
      }]
    })
  }
}

onMounted(() => {
  // 默认选中第一个任务
  if (tasks.value.length > 0) {
    selectedTask.value = tasks.value[0]
  }
})
</script>

<style scoped>
.intelligent-assessment-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header .header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 功能说明卡片 */
.intro-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}

.intro-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.intro-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.intro-text h4 {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 600;
}

.intro-text p {
  margin: 0;
  font-size: 13px;
  opacity: 0.9;
  line-height: 1.5;
  max-width: 500px;
}

.intro-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 12px;
  opacity: 0.85;
}

.overview-row {
  margin-bottom: 20px;
}

.overview-card {
  cursor: pointer;
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-2px);
}

.overview-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.overview-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.overview-icon.blue { background: linear-gradient(135deg, #409eff, #79bbff); }
.overview-icon.green { background: linear-gradient(135deg, #67c23a, #95d475); }
.overview-icon.orange { background: linear-gradient(135deg, #e6a23c, #f5c97a); }
.overview-icon.purple { background: linear-gradient(135deg, #909399, #c0c4cc); }

.overview-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 配置卡片 */
.config-card {
  height: fit-content;
  border: 2px solid #e8e8e8;
}

.config-card:hover {
  border-color: #667eea;
}

.config-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f2ff 100%);
  border-bottom: 1px solid #e8e8f0;
}

.config-card :deep(.card-header) {
  color: #667eea;
  font-weight: 600;
}

.config-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.weight-config {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.weight-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.weight-total {
  margin-top: 12px;
  padding: 8px 12px;
  background: #f0f9eb;
  border-radius: 4px;
  font-size: 13px;
  color: #67c23a;
  text-align: center;
}

.weight-total.error {
  background: #fef0f0;
  color: #f56c6c;
}

.intensity-labels {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 任务列表 */
.task-card {
  height: 600px;
  overflow-y: auto;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
  border: 2px solid transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.task-item:hover {
  border-color: #409eff;
}

.task-item.completed {
  border-left: 4px solid #67c23a;
}

.task-item.processing {
  border-left: 4px solid #e6a23c;
}

.task-item.pending {
  border-left: 4px solid #909399;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-name {
  font-weight: 600;
  color: #303133;
}

.task-info {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.task-progress {
  margin-top: 8px;
}

.progress-text {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: block;
}

.task-score {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.score-label {
  font-size: 13px;
  color: #606266;
}

.score-value {
  font-weight: bold;
  font-size: 18px;
}

.score-value.excellent { color: #67c23a; }
.score-value.good { color: #409eff; }
.score-value.qualified { color: #e6a23c; }
.score-value.unqualified { color: #f56c6c; }

/* 详情卡片 */
.detail-card {
  height: 600px;
  overflow-y: auto;
}

.detail-content {
  padding: 12px 0;
}

.result-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.result-score {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.score-circle {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f0f9eb;
}

.score-circle.excellent { background: linear-gradient(135deg, #67c23a, #95d475); color: #fff; }
.score-circle.good { background: linear-gradient(135deg, #409eff, #79bbff); color: #fff; }
.score-circle.qualified { background: linear-gradient(135deg, #e6a23c, #f5c97a); color: #fff; }

.score-number {
  font-size: 36px;
  font-weight: bold;
}

.score-unit {
  font-size: 14px;
}

.result-breakdown {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.breakdown-item {
  padding: 8px 0;
}

.breakdown-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.breakdown-name {
  font-size: 14px;
  color: #606266;
}

.breakdown-score {
  font-size: 14px;
  font-weight: 600;
}

.result-issues {
  margin-top: 16px;
}

.issues-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
  margin-bottom: 12px;
}

.issue-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.issue-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  background: #fff4f0;
  border-radius: 4px;
}

.issue-text {
  font-size: 13px;
  color: #606266;
}

.detail-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 报告弹窗 */
.report-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.report-title h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
}

.report-title p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.report-score {
  text-align: center;
}

.score-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin-bottom: 8px;
}

.score-num {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
}

.score-unit {
  font-size: 18px;
  color: #909399;
  margin-left: 4px;
}

.breakdown-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.breakdown-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.breakdown-value {
  width: 50px;
  text-align: right;
  font-weight: 600;
  color: #409eff;
}

.assessment-details {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-item {
  background: #f9fafc;
  border-radius: 8px;
  padding: 16px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.detail-name {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.detail-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-label {
  width: 90px;
  color: #909399;
}

.detail-value {
  flex: 1;
  color: #606266;
}

.text-success {
  color: #67c23a !important;
}

.text-warning {
  color: #e6a23c !important;
}
</style>
