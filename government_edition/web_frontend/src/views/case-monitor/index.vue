<template>
  <div class="case-monitor-container">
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
            <span class="stage-number">{{ index + 1 }}</span>
          </div>
          <span class="stage-label">{{ stage.label }}</span>
          <div v-if="index < stageList.length - 1" class="stage-connector" :class="{ completed: isStageCompleted(stageList[index + 1].value) }"></div>
        </div>
      </div>
    </div>

    <!-- 顶部筛选栏 -->
    <div class="filter-bar">
      <div class="filter-item">
        <el-select v-model="currentDept" placeholder="选择部门" @change="onDepartmentChange">
          <el-option v-for="dept in departments" :key="dept" :label="dept" :value="dept" />
        </el-select>
      </div>
      <div class="filter-item">
        <el-select v-model="currentStatus" placeholder="办理状态" @change="onStatusChange">
          <el-option v-for="status in statusList" :key="status" :label="status" :value="status" />
        </el-select>
      </div>
      <div class="search-box">
        <el-input v-model="searchKeyword" placeholder="搜索案件编号/名称" @input="onSearchInput" clearable />
      </div>
    </div>

    <!-- 统计数据 -->
    <div class="summary-stats">
      <div class="stat-item">
        <span class="stat-num">{{ totalCases }}</span>
        <span class="stat-text">总案件数</span>
      </div>
      <div class="stat-item">
        <span class="stat-num warning">{{ warningCount }}</span>
        <span class="stat-text">预警数</span>
      </div>
      <div class="stat-item">
        <span class="stat-num danger">{{ overdueCount }}</span>
        <span class="stat-text">已超期</span>
      </div>
      <div class="stat-item">
        <span class="stat-num success">{{ todayComplete }}</span>
        <span class="stat-text">今日办结</span>
      </div>
    </div>

    <!-- 案件列表 -->
    <div class="case-list">
      <div class="case-item" v-for="caseItem in filteredCases" :key="caseItem.id"
            @click="goToDetail(caseItem.id)">
        <!-- 案件头部信息 -->
        <div class="case-header">
          <div class="case-title-row">
            <span class="case-id">{{ caseItem.caseNo }}</span>
            <span class="stage-tag" :style="{ background: getStageColor(caseItem.stage) }">
              {{ caseItem.stageName || getStageName(caseItem.stage) }}
            </span>
            <span class="risk-tag" :class="'risk-'+caseItem.riskLevel">{{ caseItem.riskText }}</span>
          </div>
          <span class="case-name">{{ caseItem.caseName }}</span>
        </div>

        <!-- 案件进度条 -->
        <div class="progress-section">
          <div class="progress-bar">
            <div class="progress-fill" :style="{width: caseItem.progress + '%'}"></div>
          </div>
          <span class="progress-text">{{ caseItem.progress }}%</span>
        </div>

        <!-- 流程节点 -->
        <div class="process-nodes">
          <div class="node" v-for="(node, idx) in caseItem.nodes" :key="idx"
                :class="{'completed': node.completed, 'active': node.current, 'pending': !node.completed && !node.current}">
            <div class="node-dot"></div>
            <span class="node-name">{{ node.name }}</span>
            <span class="node-time" v-if="node.time">{{ node.time }}</span>
          </div>
        </div>

        <!-- 案件底部信息 -->
        <div class="case-footer">
          <div class="case-info">
            <span>办案人：{{ caseItem.handler }}</span>
            <span>部门：{{ caseItem.department }}</span>
          </div>
          <div class="case-actions">
            <span class="days-left" :class="{'overdue': caseItem.daysLeft < 0}">
              {{ caseItem.daysLeft >= 0 ? '剩余'+caseItem.daysLeft+'天' : '已超期'+Math.abs(caseItem.daysLeft)+'天' }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="filteredCases.length === 0">
      <span class="empty-icon">📂</span>
      <span class="empty-text">暂无符合条件的案件</span>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 案件阶段配置（根据设计图：受理→审理→裁判→执行）
const stageList = [
  { value: 'all', label: '全部', color: '#909399' },
  { value: 'filing', label: '受理', color: '#409eff' },
  { value: 'trial', label: '审理', color: '#67c23a' },
  { value: 'adjudication', label: '裁判', color: '#e6a23c' },
  { value: 'execution', label: '执行', color: '#f56c6c' }
]

// 当前选中的阶段
const currentStage = ref('all')

// 判断阶段是否已完成
const isStageCompleted = (stageValue) => {
  if (currentStage.value === 'all') return false
  const stageOrder = ['filing', 'trial', 'adjudication', 'execution']
  const currentIndex = stageOrder.indexOf(currentStage.value)
  const targetIndex = stageOrder.indexOf(stageValue)
  return targetIndex < currentIndex
}

// 切换阶段筛选
const switchStage = (stage) => {
  currentStage.value = stage
  updateStats()
}

// 数据定义
const departments = ref(['全部', '第一检察部', '第二检察部', '第三检察部', '第四检察部', '第五检察部', '第六检察部', '第七检察部'])
const statusList = ['全部', '办理中', '即将超期', '已超期', '已完成']
const searchKeyword = ref('')
const currentDept = ref('全部')
const currentStatus = ref('')

// 统计数据
const totalCases = ref(156)
const warningCount = ref(23)
const overdueCount = ref(8)
const todayComplete = ref(5)

// 模拟案件数据（增加案件阶段字段）
const cases = ref([
  {
    id: '20260415-001',
    caseNo: '〔2026〕J15号',
    caseName: '张三盗窃案',
    caseType: '刑事',
    stage: 'trial',  // 当前阶段：审理
    stageName: '审理阶段',
    department: '第一检察部',
    handler: '李检察官',
    riskLevel: 'high',
    riskText: '高风险',
    progress: 75,
    daysLeft: 2,
    nodes: [
      { name: '受理', completed: true, time: '04-10' },
      { name: '审理', completed: true, time: '04-12' },
      { name: '裁判', completed: false, current: true },
      { name: '执行', completed: false }
    ]
  },
  {
    id: '20260414-023',
    caseNo: '〔2026〕J14号',
    caseName: '李四故意伤害案',
    caseType: '刑事',
    stage: 'filing',  // 当前阶段：受理
    stageName: '受理阶段',
    department: '第二检察部',
    handler: '王检察官',
    riskLevel: 'medium',
    riskText: '中风险',
    progress: 25,
    daysLeft: 5,
    nodes: [
      { name: '受理', completed: true, time: '04-08', current: true },
      { name: '审理', completed: false },
      { name: '裁判', completed: false },
      { name: '执行', completed: false }
    ]
  },
  {
    id: '20260413-045',
    caseNo: '〔2026〕J13号',
    caseName: '王五诈骗案',
    caseType: '刑事',
    stage: 'adjudication',  // 当前阶段：裁判
    stageName: '裁判阶段',
    department: '第三检察部',
    handler: '赵检察官',
    riskLevel: 'low',
    riskText: '低风险',
    progress: 60,
    daysLeft: 12,
    nodes: [
      { name: '受理', completed: true, time: '04-05' },
      { name: '审理', completed: true, time: '04-10' },
      { name: '裁判', completed: false, current: true },
      { name: '执行', completed: false }
    ]
  },
  {
    id: '20260412-078',
    caseNo: '〔2026〕J12号',
    caseName: '赵六污染环境案',
    caseType: '刑事',
    stage: 'execution',  // 当前阶段：执行
    stageName: '执行阶段',
    department: '第四检察部',
    handler: '孙检察官',
    riskLevel: 'high',
    riskText: '高风险',
    progress: 90,
    daysLeft: -1,
    nodes: [
      { name: '受理', completed: true, time: '04-01' },
      { name: '审理', completed: true, time: '04-05' },
      { name: '裁判', completed: true, time: '04-10' },
      { name: '执行', completed: false, current: true }
    ]
  },
  {
    id: '20260411-032',
    caseNo: '〔2026〕J11号',
    caseName: '周七非法经营案',
    caseType: '民事',
    stage: 'trial',  // 当前阶段：审理
    stageName: '审理阶段',
    department: '第五检察部',
    handler: '钱检察官',
    riskLevel: 'low',
    riskText: '低风险',
    progress: 40,
    daysLeft: 18,
    nodes: [
      { name: '受理', completed: true, time: '04-03' },
      { name: '审理', completed: false, current: true },
      { name: '裁判', completed: false },
      { name: '执行', completed: false }
    ]
  }
])

// 筛选逻辑
const filteredCases = computed(() => {
  let result = cases.value

  // 按阶段筛选
  if (currentStage.value !== 'all') {
    result = result.filter(c => c.stage === currentStage.value)
  }

  if (currentDept.value !== '全部') {
    result = result.filter(c => c.department === currentDept.value)
  }

  if (currentStatus.value) {
    if (currentStatus.value === '办理中') {
      result = result.filter(c => c.daysLeft > 0)
    } else if (currentStatus.value === '即将超期') {
      result = result.filter(c => c.daysLeft > 0 && c.daysLeft <= 3)
    } else if (currentStatus.value === '已超期') {
      result = result.filter(c => c.daysLeft < 0)
    } else if (currentStatus.value === '已完成') {
      result = result.filter(c => c.progress === 100)
    }
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(c =>
      c.caseNo.toLowerCase().includes(keyword) ||
      c.caseName.toLowerCase().includes(keyword) ||
      c.id.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 事件处理
const onDepartmentChange = () => {
  updateStats()
}

const onStatusChange = () => {
  updateStats()
}

const onSearchInput = () => {
  // 搜索已在computed中自动处理
}

const goToDetail = (caseId) => {
  router.push('/app/case-detail-new/' + caseId)
}

// 获取阶段名称
const getStageName = (stage) => {
  const names = {
    'filing': '受理阶段',
    'trial': '审理阶段',
    'adjudication': '裁判阶段',
    'execution': '执行阶段'
  }
  return names[stage] || stage
}

// 获取阶段颜色
const getStageColor = (stage) => {
  const colors = {
    'filing': '#409eff',
    'trial': '#67c23a',
    'adjudication': '#e6a23c',
    'execution': '#f56c6c'
  }
  return colors[stage] || '#909399'
}

// 生命周期
onMounted(() => {
  updateStats()
})

const updateStats = () => {
  totalCases.value = filteredCases.value.length
  warningCount.value = filteredCases.value.filter(c => c.riskLevel !== 'low' || c.daysLeft <= 3).length
  overdueCount.value = filteredCases.value.filter(c => c.daysLeft < 0).length
  todayComplete.value = 5
}
</script>

<style scoped>
/* 案件阶段流程可视化 */
.stage-flow-bar {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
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

.stage-number {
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

.case-monitor-container {
  min-height: 100vh;
  background: #f0f4f8;
  padding: 20px;
}

/* 筛选栏 */
.filter-bar {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.filter-item {
  flex: 0 0 auto;
}

.search-box {
  flex: 1;
  min-width: 200px;
}

/* 统计区域 */
.summary-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.stat-num {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.stat-num.warning {
  color: #e6a23c;
}

.stat-num.danger {
  color: #f56c6c;
}

.stat-num.success {
  color: #67c23a;
}

.stat-text {
  font-size: 12px;
  color: #999;
  margin-top: 6px;
}

/* 案件列表 */
.case-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.case-item {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: transform 0.2s;
}

.case-item:hover {
  transform: scale(1.01);
}

.case-header {
  margin-bottom: 16px;
}

.case-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.case-id {
  font-size: 14px;
  color: #666;
  font-family: monospace;
}

.stage-tag {
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
  color: #fff;
  font-weight: 500;
  margin-right: 8px;
}

.risk-tag {
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
}

.risk-tag.risk-high {
  background: #fef0f0;
  color: #f56c6c;
}

.risk-tag.risk-medium {
  background: #fdf6ec;
  color: #e6a23c;
}

.risk-tag.risk-low {
  background: #f0f9ff;
  color: #67c23a;
}

.case-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

/* 进度条 */
.progress-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.progress-bar {
  flex: 1;
  height: 12px;
  background: #f0f0f0;
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a365d 0%, #2d5a87 100%);
  border-radius: 6px;
  transition: width 0.3s;
}

.progress-text {
  font-size: 12px;
  color: #666;
  min-width: 40px;
  text-align: right;
}

/* 流程节点 */
.process-nodes {
  display: flex;
  justify-content: space-between;
  padding: 16px 0;
  margin-bottom: 16px;
  position: relative;
}

.node {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  position: relative;
}

.node-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ddd;
  margin-bottom: 6px;
  border: 3px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.node.completed .node-dot {
  background: #67c23a;
}

.node.active .node-dot {
  background: #1a365d;
  box-shadow: 0 0 0 4px rgba(26, 54, 93, 0.2);
}

.node-name {
  font-size: 12px;
  color: #666;
  text-align: center;
  line-height: 1.2;
}

.node.active .node-name {
  color: #1a365d;
  font-weight: 500;
}

.node-time {
  font-size: 10px;
  color: #999;
  margin-top: 4px;
}

/* 案件底部信息 */
.case-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.case-info {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #666;
}

.days-left {
  font-size: 14px;
  font-weight: 500;
  color: #67c23a;
}

.days-left.overdue {
  color: #f56c6c;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 16px;
  color: #999;
}
</style>
