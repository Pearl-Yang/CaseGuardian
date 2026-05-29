<template>
  <div class="case-detail-container">
    <!-- 案件基本信息卡片 -->
    <div class="info-card">
      <div class="card-header">
        <span class="card-title">案件基本信息</span>
        <span class="risk-badge" :class="'risk-'+caseData.riskLevel">{{ caseData.riskText }}</span>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">案件编号</span>
          <span class="info-value">{{ caseData.caseNo }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">案件名称</span>
          <span class="info-value">{{ caseData.caseName }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">承办部门</span>
          <span class="info-value">{{ caseData.department }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">办案检察官</span>
          <span class="info-value">{{ caseData.handler }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">案件受理日期</span>
          <span class="info-value">{{ caseData.acceptDate }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">法定办结期限</span>
          <span class="info-value">{{ caseData.deadline }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">剩余天数</span>
          <span class="info-value" :class="{'overdue': caseData.daysLeft < 0}">
            {{ caseData.daysLeft >= 0 ? caseData.daysLeft + '天' : '已超期' + Math.abs(caseData.daysLeft) + '天' }}
          </span>
        </div>
        <div class="info-item">
          <span class="info-label">当前进度</span>
          <span class="info-value">{{ caseData.progress }}%</span>
        </div>
      </div>
    </div>

    <!-- 流程节点时间线 -->
    <div class="timeline-card">
      <div class="card-header">
        <span class="card-title">流程节点追踪</span>
      </div>
      <div class="timeline">
        <div class="timeline-item" v-for="(node, index) in caseData.nodes" :key="index"
              :class="{'completed': node.completed, 'active': node.current, 'pending': !node.completed && !node.current}">
          <div class="timeline-dot"></div>
          <div class="timeline-line" v-if="index < caseData.nodes.length - 1"></div>
          <div class="timeline-content">
            <div class="node-header">
              <span class="node-name">{{ node.name }}</span>
              <span class="node-status" v-if="node.current">进行中</span>
            </div>
            <span class="node-time" v-if="node.time">{{ node.time }}</span>
            <span class="node-desc" v-if="node.description">{{ node.description }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 智能预警记录 -->
    <div class="warning-card">
      <div class="card-header">
        <span class="card-title">预警记录</span>
        <span class="warning-count">共{{ caseData.warnings.length }}条</span>
      </div>

      <div class="warning-list">
        <div class="warning-item" v-for="warning in caseData.warnings" :key="warning.id">
          <div class="warning-header">
            <div class="warning-type">
              <span class="type-icon">{{ warning.typeIcon }}</span>
              <span class="type-name">{{ warning.type }}</span>
            </div>
            <span class="warning-level" :class="'level-'+warning.level">{{ warning.levelText }}</span>
          </div>
          <span class="warning-desc">{{ warning.description }}</span>
          <div class="confidence-bar">
            <div class="confidence-fill" :style="{width: warning.confidence + '%'}"></div>
          </div>
          <span class="confidence-text">AI置信度：{{ warning.confidence }}%</span>
          <div class="warning-footer">
            <span class="warning-time">{{ warning.time }}</span>
            <span class="warning-status" :class="warning.status">{{ warning.statusText }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 涉案财物信息 -->
    <div class="property-card">
      <div class="card-header">
        <span class="card-title">涉案财物</span>
      </div>
      <div class="property-list">
        <div class="property-item" v-for="item in caseData.property" :key="item.id">
          <div class="property-info">
            <span class="property-name">{{ item.name }}</span>
            <span class="property-desc">数量：{{ item.quantity }} | 状态：{{ item.status }}</span>
          </div>
          <span class="property-status" :class="item.abnormal ? 'abnormal' : 'normal'">
            {{ item.abnormal ? '异常' : '正常' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 相关文书 -->
    <div class="document-card">
      <div class="card-header">
        <span class="card-title">相关文书</span>
        <button class="mini-btn" @click="goToCardDetail">
          <span class="icon">📋</span>
          <span>案卡详情</span>
        </button>
      </div>
      <div class="document-list">
        <div class="document-item" v-for="doc in caseData.documents" :key="doc.id"
              @click="viewDocument(doc)">
          <span class="doc-icon">📄</span>
          <div class="doc-info">
            <span class="doc-name">{{ doc.name }}</span>
            <span class="doc-time">生成时间：{{ doc.createTime }}</span>
          </div>
          <span class="doc-status" :class="doc.checked ? 'checked' : 'unchecked'">
            {{ doc.checked ? '已审核' : '待审核' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 案卡回填状态卡片 -->
    <div class="card-fill-status-card" v-if="cardFillStatus.show">
      <div class="card-header">
        <span class="card-title">案卡自动回填</span>
        <span class="fill-badge" :class="cardFillStatus.statusClass">
          {{ cardFillStatus.statusText }}
        </span>
      </div>

      <!-- 回填进度展示 -->
      <div class="fill-progress">
        <div class="progress-stats">
          <div class="stat-item">
            <span class="stat-value success">{{ cardFillStatus.autoFillCount }}</span>
            <span class="stat-label">已自动回填</span>
          </div>
          <div class="stat-divider">/</div>
          <div class="stat-item">
            <span class="stat-value">{{ cardFillStatus.totalCount }}</span>
            <span class="stat-label">总案卡项</span>
          </div>
          <div class="stat-item rate">
            <span class="stat-value primary">{{ cardFillStatus.fillRate }}%</span>
            <span class="stat-label">回填率</span>
          </div>
        </div>

        <div class="progress-bar">
          <div class="progress-fill" :style="{width: cardFillStatus.fillRate + '%'}"></div>
        </div>
      </div>

      <!-- 回填来源文书 -->
      <div class="fill-source" v-if="cardFillStatus.sourceDocs && cardFillStatus.sourceDocs.length > 0">
        <span class="source-label">数据来源：</span>
        <div class="source-tags">
          <span class="source-tag" v-for="doc in cardFillStatus.sourceDocs" :key="doc.id">
            {{ doc.type }}
          </span>
        </div>
      </div>

      <!-- 低置信度预警 -->
      <div class="low-confidence-warning" v-if="cardFillStatus.lowConfidenceCount > 0">
        <span class="warning-icon">⚠️</span>
        <span class="warning-text">有 {{ cardFillStatus.lowConfidenceCount }} 个字段置信度较低，请重点核对</span>
      </div>

      <!-- 操作按钮 -->
      <div class="fill-actions">
        <button class="fill-btn secondary" @click="goToCardDetail">
          <span>案卡详情</span>
        </button>
        <button class="fill-btn outline" @click="goToCardFill">
          <span>回填确认</span>
        </button>
        <button class="fill-btn primary" @click="confirmCardFill" v-if="cardFillStatus.status === 'pending'">
          <span>一键确认</span>
        </button>
        <button class="fill-btn warning" @click="reFillCard" v-if="cardFillStatus.status === 'confirmed'">
          <span>重新回填</span>
        </button>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-bar">
      <button class="action-btn" @click="handleAction('urgent')">
        <span>加急处理</span>
      </button>
      <button class="action-btn primary" @click="handleAction('detail')">
        <span>查看详细流程</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const caseData = reactive({
  caseNo: '',
  caseName: '',
  department: '',
  handler: '',
  acceptDate: '',
  deadline: '',
  daysLeft: 0,
  progress: 0,
  riskLevel: 'high',
  riskText: '高风险',
  nodes: [],
  warnings: [],
  property: [],
  documents: []
})

// 案卡回填状态
const cardFillStatus = reactive({
  show: false,
  status: 'pending',
  statusText: '待回填',
  statusClass: '',
  autoFillCount: 0,
  totalCount: 178,
  fillRate: 0,
  lowConfidenceCount: 0,
  sourceDocs: []
})

onMounted(() => {
  const caseId = route.query.id
  loadCaseDetail(caseId)
  loadCardFillStatus(caseId)
})

const loadCaseDetail = (caseId) => {
  Object.assign(caseData, {
    caseNo: '〔2026〕J15号',
    caseName: '张三涉嫌盗窃案',
    department: '第一检察部',
    handler: '李检察官',
    acceptDate: '2026-04-10',
    deadline: '2026-04-17',
    daysLeft: 2,
    progress: 75,
    riskLevel: 'high',
    riskText: '高风险',
    nodes: [
      { name: '案件受理', completed: true, time: '04-10 09:30', description: '接收公安机关移送案件' },
      { name: '审查逮捕', completed: true, time: '04-12 14:00', description: '批准逮捕决定' },
      { name: '审查起诉', completed: true, time: '04-13 16:20', description: '完成审查报告' },
      { name: '提起公诉', completed: false, current: true, description: '准备起诉书' },
      { name: '出庭支持公诉', completed: false, description: '待定' },
      { name: '判决执行', completed: false, description: '待定' },
      { name: '归档', completed: false, description: '待定' }
    ],
    warnings: [
      {
        id: 1,
        type: '期限预警',
        typeIcon: '⏰',
        level: 'high',
        levelText: '高风险',
        description: '案件办理期限剩余2天，存在超期风险',
        confidence: 95,
        time: '2026-04-14 10:30',
        status: 'pending',
        statusText: '待处理'
      },
      {
        id: 2,
        type: '文书规范',
        typeIcon: '📄',
        level: 'medium',
        levelText: '中风险',
        description: '起诉书格式需进一步规范',
        confidence: 82,
        time: '2026-04-13 09:15',
        status: 'completed',
        statusText: '已完成'
      }
    ],
    property: [
      { id: 1, name: '涉案手机1部', quantity: '1台', status: '已查封', abnormal: false },
      { id: 2, name: '现金人民币', quantity: '5,280元', status: '已扣押', abnormal: false },
      { id: 3, name: '盗窃物品', quantity: '12件', status: '已入库', abnormal: true }
    ],
    documents: [
      { id: 1, name: '受案登记表', createTime: '2026-04-10 09:30', checked: true },
      { id: 2, name: '批准逮捕决定书', createTime: '2026-04-12 14:00', checked: true },
      { id: 3, name: '起诉书', createTime: '2026-04-13 16:20', checked: false },
      { id: 4, name: '审查报告', createTime: '2026-04-13 16:20', checked: true }
    ]
  })
}

const loadCardFillStatus = async (caseId) => {
  try {
    Object.assign(cardFillStatus, {
      show: true,
      status: 'pending',
      statusText: '待审核',
      statusClass: 'status-pending',
      autoFillCount: 173,
      totalCount: 178,
      fillRate: 97,
      lowConfidenceCount: 3,
      sourceDocs: [
        { id: 1, type: '起诉书' },
        { id: 2, type: '判决书' }
      ]
    })
  } catch (error) {
    console.error('加载回填状态失败:', error)
    Object.assign(cardFillStatus, {
      show: true,
      status: 'not_started',
      statusText: '未回填',
      statusClass: 'status-not-started',
      autoFillCount: 0,
      totalCount: 178,
      fillRate: 0,
      lowConfidenceCount: 0,
      sourceDocs: []
    })
  }
}

const goToCardDetail = () => {
  const caseId = caseData.caseNo || route.query.id
  router.push({ path: `/app/case/${caseId}/card-detail` })
}

const goToCardFill = () => {
  const caseId = caseData.caseNo || route.query.id
  router.push({ path: `/app/case/${caseId}/card-fill` })
}

const confirmCardFill = async () => {
  try {
    await ElMessageBox.confirm('确认回填后，数据将写入案卡系统，是否继续？', '确认回填', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    cardFillStatus.status = 'confirmed'
    cardFillStatus.statusText = '已确认'
    cardFillStatus.statusClass = 'status-confirmed'
    ElMessage.success('回填成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('回填失败')
    }
  }
}

const reFillCard = async () => {
  try {
    await ElMessageBox.confirm('将使用最新文书重新执行回填，原数据将被覆盖，是否继续？', '重新回填', {
      confirmButtonText: '重新回填',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.info('重新回填任务已启动')
    loadCardFillStatus(caseData.caseNo)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const viewDocument = (doc) => {
  ElMessage.info(doc.checked ? '文书已审核' : '文书待审核')
}

const handleAction = (action) => {
  if (action === 'urgent') {
    ElMessageBox.confirm('确认将该案件设为加急？系统将提升预警频率。', '加急处理', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      ElMessage.success('已设为加急')
    }).catch(() => {})
  } else if (action === 'detail') {
    ElMessage.info('功能开发中')
  }
}
</script>

<style scoped>
.case-detail-container {
  min-height: 100vh;
  background: #f0f4f8;
  padding: 20px;
  padding-bottom: 120px;
}

/* 通用卡片样式 */
.info-card, .timeline-card, .warning-card, .property-card, .document-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.warning-count {
  font-size: 14px;
  color: #999;
}

/* 风险标识 */
.risk-badge {
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 14px;
}

.risk-badge.risk-high {
  background: #fef0f0;
  color: #f56c6c;
}

.risk-badge.risk-medium {
  background: #fdf6ec;
  color: #e6a23c;
}

.risk-badge.risk-low {
  background: #f0f9ff;
  color: #67c23a;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.info-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 6px;
}

.info-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.info-value.overdue {
  color: #f56c6c;
}

/* 时间线 */
.timeline {
  position: relative;
}

.timeline-item {
  display: flex;
  position: relative;
  padding-left: 40px;
  padding-bottom: 32px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: 0;
  top: 6px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #ddd;
  border: 4px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.timeline-line {
  position: absolute;
  left: 11px;
  top: 24px;
  bottom: -8px;
  width: 2px;
  background: #e0e0e0;
}

.timeline-item.completed .timeline-dot {
  background: #67c23a;
}

.timeline-item.active .timeline-dot {
  background: #1a365d;
  box-shadow: 0 0 0 4px rgba(26, 54, 93, 0.2);
}

.timeline-item.completed .timeline-line {
  background: #67c23a;
}

.timeline-content {
  flex: 1;
}

.node-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.node-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.node-status {
  padding: 4px 12px;
  background: #1a365d;
  color: #fff;
  border-radius: 6px;
  font-size: 12px;
}

.node-time {
  font-size: 12px;
  color: #999;
}

.node-desc {
  font-size: 14px;
  color: #666;
  margin-top: 6px;
}

/* 预警列表 */
.warning-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.warning-type {
  display: flex;
  align-items: center;
  gap: 8px;
}

.type-icon {
  font-size: 16px;
}

.type-name {
  font-size: 14px;
  color: #1a365d;
  font-weight: 500;
}

.warning-level {
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
}

.warning-level.level-high {
  background: #fef0f0;
  color: #f56c6c;
}

.warning-level.level-medium {
  background: #fdf6ec;
  color: #e6a23c;
}

.warning-level.level-low {
  background: #f0f9ff;
  color: #67c23a;
}

.warning-desc {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 12px;
}

.confidence-bar {
  height: 10px;
  background: #f0f0f0;
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 6px;
}

.confidence-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a365d, #409eff);
  border-radius: 5px;
}

.confidence-text {
  font-size: 12px;
  color: #666;
}

.warning-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.warning-time {
  font-size: 12px;
  color: #999;
}

.warning-status {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 6px;
}

.warning-status.pending {
  background: #fef0f0;
  color: #f56c6c;
}

.warning-status.processing {
  background: #fdf6ec;
  color: #e6a23c;
}

.warning-status.completed {
  background: #f0f9ff;
  color: #67c23a;
}

/* 财物列表 */
.property-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.property-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f9fafc;
  border-radius: 12px;
}

.property-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.property-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.property-desc {
  font-size: 12px;
  color: #999;
}

.property-status {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
}

.property-status.normal {
  background: #f0f9ff;
  color: #67c23a;
}

.property-status.abnormal {
  background: #fef0f0;
  color: #f56c6c;
}

/* 文书列表 */
.document-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.document-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f9fafc;
  border-radius: 12px;
  cursor: pointer;
}

.doc-icon {
  font-size: 24px;
  margin-right: 16px;
}

.doc-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.doc-name {
  font-size: 14px;
  color: #333;
}

.doc-time {
  font-size: 12px;
  color: #999;
}

.doc-status {
  font-size: 12px;
  padding: 6px 12px;
  border-radius: 6px;
}

.doc-status.checked {
  background: #f0f9ff;
  color: #67c23a;
}

.doc-status.unchecked {
  background: #fdf6ec;
  color: #e6a23c;
}

/* 操作栏 */
.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #fff;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.05);
}

.action-btn {
  flex: 1;
  padding: 24px 0;
  border-radius: 12px;
  font-size: 14px;
  border: none;
  background: #f5f7fa;
  color: #666;
  cursor: pointer;
}

.action-btn.primary {
  background: #1a365d;
  color: #fff;
}

/* 案卡回填状态卡片 */
.card-fill-status-card {
  background: linear-gradient(135deg, #f0f9ff 0%, #e6f7ff 100%);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.1);
  border: 2px solid #bae7ff;
}

.card-fill-status-card .fill-badge {
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.card-fill-status-card .fill-badge.status-pending {
  background: #fdf6ec;
  color: #e6a23c;
}

.card-fill-status-card .fill-badge.status-confirmed {
  background: #f0f9ff;
  color: #67c23a;
}

.card-fill-status-card .fill-badge.status-not-started {
  background: #f0f0f0;
  color: #909399;
}

.card-fill-status-card .fill-progress {
  margin-top: 20px;
}

.card-fill-status-card .progress-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  margin-bottom: 16px;
}

.card-fill-status-card .stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.card-fill-status-card .stat-value {
  font-size: 18px;
  font-weight: bold;
}

.card-fill-status-card .stat-value.success {
  color: #67c23a;
}

.card-fill-status-card .stat-value.primary {
  color: #409eff;
}

.card-fill-status-card .stat-label {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

.card-fill-status-card .stat-item.rate {
  background: #e6f7ff;
  padding: 8px 20px;
  border-radius: 20px;
}

.card-fill-status-card .stat-divider {
  font-size: 16px;
  color: #999;
}

.card-fill-status-card .progress-bar {
  height: 12px;
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #d9d9d9;
}

.card-fill-status-card .progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #409eff);
  border-radius: 6px;
  transition: width 0.3s ease;
}

.card-fill-status-card .fill-source {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-fill-status-card .source-label {
  font-size: 14px;
  color: #666;
}

.card-fill-status-card .source-tags {
  display: flex;
  gap: 8px;
}

.card-fill-status-card .source-tag {
  padding: 4px 12px;
  background: #fff;
  border: 1px solid #91d5ff;
  border-radius: 6px;
  font-size: 12px;
  color: #409eff;
}

.card-fill-status-card .low-confidence-warning {
  margin-top: 16px;
  padding: 12px 16px;
  background: #fef0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-fill-status-card .warning-icon {
  font-size: 16px;
}

.card-fill-status-card .warning-text {
  font-size: 14px;
  color: #f56c6c;
}

.card-fill-status-card .fill-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
}

.card-fill-status-card .fill-btn {
  flex: 1;
  padding: 20px 0;
  border-radius: 12px;
  font-size: 14px;
  border: none;
  cursor: pointer;
}

.card-fill-status-card .fill-btn.primary {
  background: #1a365d;
  color: #fff;
}

.card-fill-status-card .fill-btn.secondary {
  background: #fff;
  color: #409eff;
  border: 2px solid #409eff;
}

.card-fill-status-card .fill-btn.warning {
  background: #fdf6ec;
  color: #e6a23c;
}

.card-fill-status-card .fill-btn.outline {
  background: #fff;
  color: #409eff;
  border: 2px solid #409eff;
}

/* 案卡回填入口按钮 */
.mini-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #e6f7ff;
  border: 2px solid #91d5ff;
  border-radius: 20px;
  font-size: 14px;
  color: #409eff;
  transition: all 0.3s;
  cursor: pointer;
}

.mini-btn .icon {
  font-size: 16px;
}
</style>
