<template>
  <div class="personal-dashboard">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="user-info">
          <el-avatar :size="48" class="user-avatar">
            {{ currentUser.name?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="user-text">
            <h1>{{ currentUser.name || '承办人' }} 的工作台</h1>
            <span class="user-role">{{ currentUser.dept || '案件承办人' }}</span>
          </div>
        </div>
      </div>
      <div class="header-right">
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
        <el-card shadow="hover" class="stat-card total" @click="handleFilterCases('all')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.totalCases }}</div>
              <div class="stat-label">我的案件</div>
              <div class="stat-action">点击查看</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card pending" @click="handleFilterCases('pending')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.pendingCases }}</div>
              <div class="stat-label">待办案件</div>
              <div class="stat-action stat-action-warning">
                <el-icon><Warning /></el-icon>
                {{ myStats.warningCases }}件预警
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning" @click="handleFilterCases('warning')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.warningCases }}</div>
              <div class="stat-label">预警案件</div>
              <div class="stat-action stat-action-danger">
                <el-icon><Clock /></el-icon>
                {{ myStats.overdueCases }}件超期
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card processing" @click="handleFilterCases('processing')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.processingCases }}</div>
              <div class="stat-label">办理中</div>
              <div class="stat-action">高效推进</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 任务清单（按剩余期限排序） -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover" class="task-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><List /></el-icon>
                任务清单
              </span>
              <div class="header-actions">
                <el-radio-group v-model="taskFilter" size="small">
                  <el-radio-button label="all">全部</el-radio-button>
                  <el-radio-button label="urgent">紧急</el-radio-button>
                  <el-radio-button label="warning">预警</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>

          <!-- 任务列表 -->
          <div class="task-list">
            <div
              v-for="task in filteredTasks"
              :key="task.id"
              class="task-item"
              :class="{
                'urgent': task.urgent,
                'warning': task.warning,
                'overdue': task.overdue
              }"
              @click="handleTaskClick(task)"
            >
              <div class="task-priority">
                <el-tag v-if="task.overdue" type="danger" size="small">超期</el-tag>
                <el-tag v-else-if="task.urgent" type="warning" size="small">紧急</el-tag>
                <el-tag v-else-if="task.warning" size="small">预警</el-tag>
                <el-tag v-else type="info" size="small">正常</el-tag>
              </div>
              <div class="task-content">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span class="task-case">
                    <el-icon><FolderOpened /></el-icon>
                    {{ task.caseName }}
                  </span>
                  <span class="task-node">
                    <el-icon><Operation /></el-icon>
                    {{ task.currentNode }}
                  </span>
                </div>
                <div class="task-next">
                  <el-icon><ArrowRight /></el-icon>
                  下一步：{{ task.nextNode }}
                </div>
              </div>
              <div class="task-deadline">
                <div class="deadline-value" :class="getDeadlineClass(task.remainingDays)">
                  {{ task.remainingDays > 0 ? `剩余 ${task.remainingDays}` : `超期 ${Math.abs(task.remainingDays)}` }}
                </div>
                <div class="deadline-unit">天</div>
              </div>
              <div class="task-actions">
                <el-button type="primary" size="small" @click.stop="handleTaskDetail(task)">
                  办理
                </el-button>
              </div>
            </div>
            <el-empty v-if="filteredTasks.length === 0" description="暂无任务" />
          </div>
        </el-card>

        <!-- 案件进度跟踪 -->
        <el-card shadow="hover" class="progress-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><DataLine /></el-icon>
                案件进度跟踪
              </span>
              <el-button type="primary" size="small" @click="handleNewCase">
                <el-icon><Plus /></el-icon>
                新建案件
              </el-button>
            </div>
          </template>
          <el-table :data="myCases" style="width: 100%" max-height="300">
            <el-table-column prop="caseNo" label="案件编号" width="140" />
            <el-table-column prop="caseName" label="案件名称" />
            <el-table-column prop="caseType" label="案件类型" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.caseType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="progress" label="办理进度" width="150">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.progress"
                  :color="getProgressColor(row.progress)"
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="getStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleCaseDetail(row)">详情</el-button>
                <el-button link type="success" size="small" @click="handleCaseDocument(row)">文书</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧：涉案财物 + 统计图表 -->
      <el-col :span="8">
        <!-- 涉案财物概览 -->
        <el-card shadow="hover" class="asset-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><Box /></el-icon>
                涉案财物
              </span>
              <el-button link type="primary" @click="handleGoAssets">财物管理</el-button>
            </div>
          </template>

          <!-- 财物统计 -->
          <div class="asset-stats">
            <div class="asset-stat-item">
              <div class="stat-value primary">¥ {{ formatNumber(myAssets.totalValue) }}</div>
              <div class="stat-label">财物总价值</div>
            </div>
            <el-row :gutter="12">
              <el-col :span="12">
                <div class="asset-mini-item frozen">
                  <el-icon><Lock /></el-icon>
                  <span>{{ myAssets.frozenCount }} 件已冻结</span>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="asset-mini-item seized">
                  <el-icon><Box /></el-icon>
                  <span>{{ myAssets.seizedCount }} 件已扣押</span>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- 财物状态分布 -->
          <div ref="assetStatusPieRef" style="height: 160px; margin-top: 16px"></div>

          <!-- 财物明细列表 -->
          <div class="asset-list">
            <div v-for="asset in myAssets.list" :key="asset.id" class="asset-item">
              <div class="asset-header">
                <el-tag size="small" :type="getAssetStatusType(asset.status)">
                  {{ asset.status }}
                </el-tag>
                <span class="asset-name">{{ asset.name }}</span>
              </div>
              <div class="asset-meta">
                <span>案件：{{ asset.caseName }}</span>
                <span class="asset-value">¥ {{ formatNumber(asset.value) }}</span>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 案件类型分布 -->
        <el-card shadow="hover" class="type-card" style="margin-top: 20px">
          <template #header>
            <span>案件类型分布</span>
          </template>
          <div ref="caseTypePieRef" style="height: 200px"></div>
          <div class="type-legend">
            <div v-for="item in caseTypeList" :key="item.type" class="legend-item">
              <span class="legend-dot" :style="{ background: item.color }"></span>
              <span class="legend-name">{{ item.type }}</span>
              <span class="legend-count">{{ item.count }}件</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 案件结构分布（符合北京检察要求） -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover" class="structure-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><PieChart /></el-icon>
                我的案件结构分析
              </span>
              <el-tag type="success" size="small">北京检察办案结构分析</el-tag>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="structure-item criminal" @click="handleFilterByType('刑事案件')">
                <div class="structure-icon"><el-icon><WarningFilled /></el-icon></div>
                <div class="structure-info">
                  <div class="structure-count">{{ caseStructure.criminal.count }}</div>
                  <div class="structure-label">刑事案件</div>
                  <el-progress
                    :percentage="caseStructure.criminal.percent"
                    :stroke-width="8"
                    :color="'#667eea'"
                    style="margin-top: 8px"
                  />
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-item civil" @click="handleFilterByType('民事案件')">
                <div class="structure-icon"><el-icon><ScaleToOriginal /></el-icon></div>
                <div class="structure-info">
                  <div class="structure-count">{{ caseStructure.civil.count }}</div>
                  <div class="structure-label">民事案件</div>
                  <el-progress
                    :percentage="caseStructure.civil.percent"
                    :stroke-width="8"
                    :color="'#4facfe'"
                    style="margin-top: 8px"
                  />
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-item administrative" @click="handleFilterByType('行政案件')">
                <div class="structure-icon"><el-icon><House /></el-icon></div>
                <div class="structure-info">
                  <div class="structure-count">{{ caseStructure.administrative.count }}</div>
                  <div class="structure-label">行政案件</div>
                  <el-progress
                    :percentage="caseStructure.administrative.percent"
                    :stroke-width="8"
                    :color="'#43e97b'"
                    style="margin-top: 8px"
                  />
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="structure-item public-interest" @click="handleFilterByType('公益诉讼')">
                <div class="structure-icon"><el-icon><Sunrise /></el-icon></div>
                <div class="structure-info">
                  <div class="structure-count">{{ caseStructure.publicInterest.count }}</div>
                  <div class="structure-label">公益诉讼</div>
                  <el-progress
                    :percentage="caseStructure.publicInterest.percent"
                    :stroke-width="8"
                    :color="'#fa709a'"
                    style="margin-top: 8px"
                  />
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  FolderOpened,
  Clock,
  Warning,
  Loading,
  Refresh,
  List,
  Operation,
  ArrowRight,
  Plus,
  Box,
  Lock,
  DataLine,
  PieChart,
  WarningFilled,
  ScaleToOriginal,
  House,
  Sunrise
} from '@element-plus/icons-vue'

const router = useRouter()

// 当前用户信息
const currentUser = ref({
  name: '李明',
  dept: '第一检察部'
})

// 当前时间
const currentTime = ref('')
let timeInterval = null

// 我的案件统计
const myStats = reactive({
  totalCases: 28,
  pendingCases: 8,
  warningCases: 5,
  overdueCases: 2,
  processingCases: 15
})

// 任务清单（按剩余期限排序）
const taskFilter = ref('all')
const taskList = ref([
  {
    id: 1,
    title: '提交张三案起诉状',
    caseName: '张三诉李四合同纠纷',
    caseNo: 'CASE2024001',
    currentNode: '审查',
    nextNode: '提交起诉',
    remainingDays: 3,
    urgent: true,
    warning: true,
    overdue: false
  },
  {
    id: 2,
    title: '整理王五案证据清单',
    caseName: '王五交通事故案',
    caseNo: 'CASE2024002',
    currentNode: '立案',
    nextNode: '补充证据',
    remainingDays: 5,
    urgent: false,
    warning: false,
    overdue: false
  },
  {
    id: 3,
    title: '参加赵六案庭审',
    caseName: '赵六行政处罚案',
    caseNo: 'CASE2024003',
    currentNode: '审判',
    nextNode: '出庭',
    remainingDays: -2,
    urgent: true,
    warning: false,
    overdue: true
  },
  {
    id: 4,
    title: '准备刘七案答辩状',
    caseName: '刘七劳动争议案',
    caseNo: 'CASE2024004',
    currentNode: '收案',
    nextNode: '送达通知',
    remainingDays: 7,
    urgent: false,
    warning: false,
    overdue: false
  },
  {
    id: 5,
    title: '整理陈某案卷宗',
    caseName: '陈某盗窃案',
    caseNo: 'CASE2024005',
    currentNode: '审查',
    nextNode: '审查报告',
    remainingDays: 1,
    urgent: true,
    warning: true,
    overdue: false
  },
  {
    id: 6,
    title: '整理周某案证据材料',
    caseName: '周某诈骗案',
    caseNo: 'CASE2024006',
    currentNode: '立案',
    nextNode: '收集证据',
    remainingDays: 10,
    urgent: false,
    warning: false,
    overdue: false
  }
])

const filteredTasks = computed(() => {
  let tasks = [...taskList.value].sort((a, b) => a.remainingDays - b.remainingDays)
  if (taskFilter.value === 'urgent') {
    return tasks.filter(t => t.urgent)
  }
  if (taskFilter.value === 'warning') {
    return tasks.filter(t => t.warning || t.overdue)
  }
  return tasks
})

// 我的案件列表
const myCases = ref([
  { id: 1, caseNo: 'CASE2024001', caseName: '张三诉李四合同纠纷', caseType: '民事', progress: 65, status: '办理中' },
  { id: 2, caseNo: 'CASE2024002', caseName: '王五交通事故案', caseType: '民事', progress: 40, status: '办理中' },
  { id: 3, caseNo: 'CASE2024003', caseName: '赵六行政处罚案', caseType: '行政', progress: 80, status: '待开庭' },
  { id: 4, caseNo: 'CASE2024004', caseName: '刘七劳动争议案', caseType: '民事', progress: 20, status: '待处理' },
  { id: 5, caseNo: 'CASE2024005', caseName: '陈某盗窃案', caseType: '刑事', progress: 55, status: '办理中' },
  { id: 6, caseNo: 'CASE2024006', caseName: '周某诈骗案', caseType: '刑事', progress: 30, status: '办理中' }
])

// 涉案财物
const myAssets = reactive({
  totalValue: 3350000,
  frozenCount: 2,
  seizedCount: 1,
  list: [
    { id: 1, name: '银行账户（工商银行）', status: '冻结', caseName: '张三案', value: 500000 },
    { id: 2, name: '奥迪A6轿车', status: '扣押', caseName: '王五案', value: 350000 },
    { id: 3, name: '房产（朝阳区）', status: '冻结', caseName: '陈某案', value: 2500000 }
  ]
})

// 案件类型列表
const caseTypeList = ref([
  { type: '刑事案件', count: 12, percent: 42.9, color: '#667eea' },
  { type: '民事案件', count: 10, percent: 35.7, color: '#4facfe' },
  { type: '行政案件', count: 4, percent: 14.3, color: '#43e97b' },
  { type: '公益诉讼', count: 2, percent: 7.1, color: '#fa709a' }
])

// 案件结构统计
const caseStructure = reactive({
  criminal: { count: 12, percent: 42.9 },
  civil: { count: 10, percent: 35.7 },
  administrative: { count: 4, percent: 14.3 },
  publicInterest: { count: 2, percent: 7.1 }
})

// 图表引用
const assetStatusPieRef = ref(null)
const caseTypePieRef = ref(null)

let assetStatusPieChart = null
let caseTypePieChart = null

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

// 获取截止日期样式
const getDeadlineClass = (remainingDays) => {
  if (remainingDays < 0) return 'danger'
  if (remainingDays <= 3) return 'warning'
  return 'normal'
}

// 获取进度条颜色
const getProgressColor = (progress) => {
  if (progress < 30) return '#909399'
  if (progress < 60) return '#e6a23c'
  if (progress < 90) return '#409eff'
  return '#67c23a'
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    '办理中': 'primary',
    '待处理': 'warning',
    '待开庭': 'success'
  }
  return types[status] || ''
}

// 获取财物状态类型
const getAssetStatusType = (status) => {
  const types = {
    '冻结': 'warning',
    '扣押': 'danger',
    '入库': 'info',
    '返还': 'success'
  }
  return types[status] || 'info'
}

// 初始化图表
const initCharts = () => {
  // 财物状态分布饼图
  if (assetStatusPieRef.value) {
    assetStatusPieChart = echarts.init(assetStatusPieRef.value)
    assetStatusPieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c}件 ({d}%)' },
      legend: { show: false },
      series: [{
        name: '财物状态',
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['50%', '50%'],
        data: [
          { value: 2, name: '冻结', itemStyle: { color: '#667eea' } },
          { value: 1, name: '扣押', itemStyle: { color: '#f5576c' } },
          { value: 1, name: '其他', itemStyle: { color: '#909399' } }
        ]
      }]
    })
  }

  // 案件类型分布饼图
  if (caseTypePieRef.value) {
    caseTypePieChart = echarts.init(caseTypePieRef.value)
    caseTypePieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c}件 ({d}%)' },
      legend: { show: false },
      series: [{
        name: '案件类型',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '50%'],
        data: caseTypeList.value.map(item => ({
          value: item.count,
          name: item.type,
          itemStyle: { color: item.color }
        }))
      }]
    })
  }
}

// 处理窗口大小变化
const handleResize = () => {
  assetStatusPieChart?.resize()
  caseTypePieChart?.resize()
}

// 事件处理
const handleRefresh = () => {
  ElMessage.success('数据已刷新')
  initCharts()
}

const handleFilterCases = (type) => {
  ElMessage.info(`筛选案件：${type}`)
  router.push(`/app/case?filter=${type}`)
}

const handleTaskClick = (task) => {
  ElMessage.info(`查看任务：${task.title}`)
}

const handleTaskDetail = (task) => {
  ElMessage.info(`办理任务：${task.title}`)
  router.push(`/app/case/${task.caseId || task.id}`)
}

const handleCaseDetail = (caseItem) => {
  router.push(`/app/case/${caseItem.id}`)
}

const handleCaseDocument = (caseItem) => {
  ElMessage.info(`案件文书：${caseItem.caseName}`)
  router.push('/app/document-auto')
}

const handleNewCase = () => {
  router.push('/app/case')
}

const handleGoAssets = () => {
  router.push('/app/asset')
}

const handleFilterByType = (type) => {
  ElMessage.info(`筛选${type}`)
  router.push(`/app/case?type=${encodeURIComponent(type)}`)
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
  assetStatusPieChart?.dispose()
  caseTypePieChart?.dispose()
})
</script>

<style scoped>
.personal-dashboard {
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

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  background: rgba(255, 255, 255, 0.2);
  border: 3px solid rgba(255, 255, 255, 0.3);
  font-size: 20px;
  font-weight: bold;
}

.user-text h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
}

.user-role {
  font-size: 14px;
  opacity: 0.85;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.current-time {
  font-size: 14px;
  opacity: 0.9;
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
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-card.total .stat-icon { background: linear-gradient(135deg, #667eea, #764ba2); }
.stat-card.pending .stat-icon { background: linear-gradient(135deg, #4facfe, #00f2fe); }
.stat-card.warning .stat-icon { background: linear-gradient(135deg, #fa709a, #fee140); }
.stat-card.processing .stat-icon { background: linear-gradient(135deg, #43e97b, #38f9d7); }

.stat-value {
  font-size: 30px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-action {
  font-size: 12px;
  color: #67c23a;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-action-warning {
  color: #e6a23c;
}

.stat-action-danger {
  color: #f56c6c;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.task-list {
  max-height: 450px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  margin-bottom: 12px;
  background: #f9f9f9;
  border-radius: 10px;
  border-left: 4px solid #67c23a;
  cursor: pointer;
  transition: all 0.3s;
}

.task-item:hover {
  background: #f0f0f0;
  transform: translateX(5px);
}

.task-item.warning {
  border-left-color: #e6a23c;
  background: #fdf6ec;
}

.task-item.urgent {
  border-left-color: #f56c6c;
}

.task-item.overdue {
  border-left-color: #f56c6c;
  background: #fef0f0;
}

.task-priority {
  flex-shrink: 0;
}

.task-content {
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.task-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
}

.task-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.task-next {
  font-size: 12px;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.task-deadline {
  text-align: center;
  padding: 8px 16px;
  background: white;
  border-radius: 8px;
  min-width: 80px;
}

.deadline-value {
  font-size: 18px;
  font-weight: bold;
}

.deadline-value.normal { color: #67c23a; }
.deadline-value.warning { color: #e6a23c; }
.deadline-value.danger { color: #f56c6c; }

.deadline-unit {
  font-size: 12px;
  color: #909399;
}

.task-actions {
  flex-shrink: 0;
}

.asset-card,
.progress-card,
.type-card,
.structure-card {
  height: 100%;
}

.asset-stats {
  margin-bottom: 8px;
}

.asset-stat-item {
  text-align: center;
  padding: 12px;
  background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
  border-radius: 10px;
  margin-bottom: 12px;
}

.asset-stat-item .stat-value {
  font-size: 22px;
  font-weight: bold;
}

.asset-stat-item .stat-value.primary {
  color: #409eff;
}

.asset-stat-item .stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.asset-mini-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px;
  background: #f9f9f9;
  border-radius: 8px;
  font-size: 12px;
  color: #606266;
}

.asset-mini-item.frozen {
  background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
  color: #409eff;
}

.asset-mini-item.seized {
  background: linear-gradient(135deg, #fff7f7, #ffe6e6);
  color: #f56c6c;
}

.asset-list {
  margin-top: 16px;
  max-height: 180px;
  overflow-y: auto;
}

.asset-item {
  padding: 10px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.asset-item:hover {
  background: #f9f9f9;
}

.asset-item:last-child {
  border-bottom: none;
}

.asset-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.asset-name {
  font-size: 13px;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.asset-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  padding-left: 52px;
}

.asset-value {
  font-weight: 600;
  color: #f56c6c;
}

.type-legend {
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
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
  font-size: 13px;
  color: #606266;
}

.legend-count {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.structure-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.structure-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.structure-item.criminal { background: linear-gradient(135deg, #667eea, #764ba2); color: white; }
.structure-item.civil { background: linear-gradient(135deg, #4facfe, #00f2fe); color: white; }
.structure-item.administrative { background: linear-gradient(135deg, #43e97b, #38f9d7); color: white; }
.structure-item.public-interest { background: linear-gradient(135deg, #fa709a, #fee140); color: white; }

.structure-icon {
  font-size: 32px;
  opacity: 0.9;
}

.structure-info {
  flex: 1;
}

.structure-count {
  font-size: 26px;
  font-weight: bold;
}

.structure-label {
  font-size: 13px;
  opacity: 0.9;
}
</style>
