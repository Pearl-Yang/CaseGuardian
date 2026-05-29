<template>
  <div class="risk-warning-container">
    <!-- 风险等级筛选 -->
    <div class="level-filter">
      <div class="level-btn" :class="{'active': currentLevel === 'all'}" @click="setLevel('all')">全部</div>
      <div class="level-btn high" :class="{'active': currentLevel === 'high'}" @click="setLevel('high')">高风险</div>
      <div class="level-btn medium" :class="{'active': currentLevel === 'medium'}" @click="setLevel('medium')">中风险</div>
      <div class="level-btn low" :class="{'active': currentLevel === 'low'}" @click="setLevel('low')">低风险</div>
    </div>

    <!-- 统计概览 -->
    <div class="risk-overview">
      <div class="overview-card high">
        <span class="overview-num">{{ highRiskCount }}</span>
        <span class="overview-label">高风险</span>
      </div>
      <div class="overview-card medium">
        <span class="overview-num">{{ mediumRiskCount }}</span>
        <span class="overview-label">中风险</span>
      </div>
      <div class="overview-card low">
        <span class="overview-num">{{ lowRiskCount }}</span>
        <span class="overview-label">低风险</span>
      </div>
    </div>

    <!-- 智能预警列表 -->
    <div class="warning-list">
      <div class="list-header">
        <span class="list-title">智能预警列表</span>
        <span class="list-count">共{{ filteredWarnings.length }}条</span>
      </div>

      <div class="warning-card" v-for="warning in filteredWarnings" :key="warning.id"
            @click="goToDetail(warning)">
        <!-- 风险标识 -->
        <div class="risk-indicator" :class="'level-'+warning.level"></div>

        <div class="warning-body">
          <!-- 案件信息 -->
          <div class="case-info">
            <span class="case-no">{{ warning.caseNo }}</span>
            <span class="case-name">{{ warning.caseName }}</span>
          </div>

          <!-- 预警内容 -->
          <div class="warning-content">
            <div class="warning-type">
              <span class="type-icon">{{ warning.typeIcon }}</span>
              <span class="type-name">{{ warning.type }}</span>
            </div>
            <span class="warning-desc">{{ warning.description }}</span>
          </div>

          <!-- 置信度 -->
          <div class="confidence-section">
            <div class="confidence-bar">
              <div class="confidence-fill" :style="{width: warning.confidence + '%'}"></div>
            </div>
            <span class="confidence-text">AI置信度：{{ warning.confidence }}%</span>
          </div>

          <!-- 建议措施 -->
          <div class="suggestion-section">
            <span class="suggestion-label">处理建议：</span>
            <span class="suggestion-text">{{ warning.suggestion }}</span>
          </div>

          <!-- 底部信息 -->
          <div class="warning-footer">
            <div class="time-info">
              <span class="time-label">预警时间：</span>
              <span class="time-value">{{ warning.warningTime }}</span>
            </div>
            <span class="status-badge" :class="warning.status">
              {{ warning.statusText }}
            </span>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons" v-if="warning.status === 'pending'">
            <button class="btn-handle" @click.stop="handleWarning(warning.id, 'processing')">标记处理</button>
            <button class="btn-dismiss" @click.stop="handleWarning(warning.id, 'dismiss')">忽略</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="filteredWarnings.length === 0">
      <span class="empty-icon">✅</span>
      <span class="empty-text">暂无预警信息</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 当前筛选等级
const currentLevel = ref('all')

// 统计数据
const highRiskCount = ref(18)
const mediumRiskCount = ref(27)
const lowRiskCount = ref(42)

// 预警类型映射
const warningTypes = {
  deadline: { icon: '⏰', name: '期限预警' },
  document: { icon: '📄', name: '文书规范' },
  property: { icon: '💰', name: '涉案财物' },
  procedure: { icon: '📋', name: '程序异常' },
  legal: { icon: '⚖️', name: '法律适用' }
}

// 模拟预警数据
const warnings = ref([
  {
    id: 1,
    caseNo: '〔2026〕J15号',
    caseName: '张三涉嫌盗窃案',
    caseId: '20260415-001',
    type: '期限预警',
    typeKey: 'deadline',
    typeIcon: '⏰',
    level: 'high',
    description: '案件办理期限剩余2天，存在超期风险',
    confidence: 95,
    suggestion: '建议加快审查进度，必要时申请延长办案期限',
    warningTime: '2026-04-14 10:30',
    status: 'pending',
    statusText: '待处理'
  },
  {
    id: 2,
    caseNo: '〔2026〕J14号',
    caseName: '李四故意伤害案',
    caseId: '20260414-023',
    type: '文书规范',
    typeKey: 'document',
    typeIcon: '📄',
    level: 'medium',
    description: '起诉书引用法条格式不规范，存在引用错误',
    confidence: 88,
    suggestion: '建议对照《人民检察院刑事诉讼文书模板》进行修正',
    warningTime: '2026-04-14 09:15',
    status: 'processing',
    statusText: '处理中'
  },
  {
    id: 3,
    caseNo: '〔2026〕J13号',
    caseName: '王五诈骗案',
    caseId: '20260413-045',
    type: '涉案财物',
    typeKey: 'property',
    typeIcon: '💰',
    level: 'low',
    description: '涉案物品标签信息不完整（缺少物品编号）',
    confidence: 76,
    suggestion: '建议补充完善财物标签信息，确保台账准确',
    warningTime: '2026-04-13 16:20',
    status: 'completed',
    statusText: '已完成'
  },
  {
    id: 4,
    caseNo: '〔2026〕J12号',
    caseName: '赵六污染环境案',
    caseId: '20260412-078',
    type: '程序异常',
    typeKey: 'procedure',
    typeIcon: '📋',
    level: 'high',
    description: '讯问笔录缺少犯罪嫌疑人签名确认',
    confidence: 92,
    suggestion: '建议立即联系嫌疑人补签，确保程序合法',
    warningTime: '2026-04-12 14:00',
    status: 'pending',
    statusText: '待处理'
  },
  {
    id: 5,
    caseNo: '〔2026〕J11号',
    caseName: '周七非法经营案',
    caseId: '20260411-032',
    type: '法律适用',
    typeKey: 'legal',
    typeIcon: '⚖️',
    level: 'medium',
    description: '案件定性存在争议，建议法律适用进一步研讨',
    confidence: 85,
    suggestion: '建议召开检察官联席会议讨论，统一法律适用标准',
    warningTime: '2026-04-11 11:30',
    status: 'pending',
    statusText: '待处理'
  }
])

// 筛选后的预警列表
const filteredWarnings = computed(() => {
  if (currentLevel.value === 'all') {
    return warnings.value
  }
  return warnings.value.filter(w => w.level === currentLevel.value)
})

// 切换风险等级筛选
const setLevel = (level) => {
  currentLevel.value = level
}

// 跳转到案件详情
const goToDetail = (warning) => {
  router.push('/app/case-detail-new/' + warning.caseId)
}

// 处理预警（标记处理/忽略）
const handleWarning = (warningId, action) => {
  const warning = warnings.value.find(w => w.id === warningId)
  if (warning) {
    if (action === 'processing') {
      warning.status = 'processing'
      warning.statusText = '处理中'
    } else if (action === 'dismiss') {
      warning.status = 'completed'
      warning.statusText = '已忽略'
    }
    ElMessage.success(action === 'processing' ? '已标记处理' : '已忽略')
  }
}

// 生命周期
onMounted(() => {
  // 可在此处从后端加载预警数据
})
</script>

<style scoped>
.risk-warning-container {
  min-height: 100vh;
  background: #f0f4f8;
  padding: 20px;
}

/* 风险等级筛选 */
.level-filter {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.level-btn {
  flex: 1;
  text-align: center;
  padding: 16px 0;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  background: #f5f7fa;
  transition: all 0.2s;
  cursor: pointer;
}

.level-btn.active {
  color: #fff;
  font-weight: 600;
}

.level-btn.high.active {
  background: #f56c6c;
}

.level-btn.medium.active {
  background: #e6a23c;
}

.level-btn.low.active {
  background: #67c23a;
}

/* 统计概览 */
.risk-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.overview-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.overview-num {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.overview-card.high .overview-num {
  color: #f56c6c;
}

.overview-card.medium .overview-num {
  color: #e6a23c;
}

.overview-card.low .overview-num {
  color: #67c23a;
}

.overview-label {
  font-size: 14px;
  color: #999;
}

/* 预警列表 */
.warning-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.list-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.list-count {
  font-size: 14px;
  color: #999;
}

.warning-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  position: relative;
  border-left: 6px solid #ddd;
  cursor: pointer;
  transition: transform 0.2s;
}

.warning-card:hover {
  transform: scale(1.01);
}

.risk-indicator {
  position: absolute;
  top: 24px;
  right: 24px;
  width: 12px;
  height: 60px;
  border-radius: 6px;
}

.risk-indicator.level-high {
  background: #f56c6c;
}

.risk-indicator.level-medium {
  background: #e6a23c;
}

.risk-indicator.level-low {
  background: #67c23a;
}

.warning-body {
  padding-right: 20px;
}

/* 案件信息 */
.case-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.case-no {
  font-size: 14px;
  color: #666;
  font-family: monospace;
}

.case-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

/* 预警内容 */
.warning-content {
  background: #f9fafc;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.warning-type {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.type-icon {
  font-size: 16px;
}

.type-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a365d;
}

.warning-desc {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
}

/* 置信度 */
.confidence-section {
  margin-bottom: 16px;
}

.confidence-bar {
  height: 12px;
  background: #f0f0f0;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 6px;
}

.confidence-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a365d 0%, #409eff 100%);
  border-radius: 6px;
  transition: width 0.3s;
}

.confidence-text {
  font-size: 12px;
  color: #666;
}

/* 建议措施 */
.suggestion-section {
  background: #fffbf0;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
  border-left: 4px solid #e6a23c;
}

.suggestion-label {
  font-size: 14px;
  color: #e6a23c;
  font-weight: 500;
}

.suggestion-text {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 底部信息 */
.warning-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-info {
  display: flex;
  font-size: 12px;
}

.time-label {
  color: #999;
}

.time-value {
  color: #666;
}

.status-badge {
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 12px;
}

.status-badge.pending {
  background: #fef0f0;
  color: #f56c6c;
}

.status-badge.processing {
  background: #fdf6ec;
  color: #e6a23c;
}

.status-badge.completed {
  background: #f0f9ff;
  color: #67c23a;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.btn-handle, .btn-dismiss {
  flex: 1;
  padding: 16px 0;
  border-radius: 8px;
  font-size: 14px;
  border: none;
  cursor: pointer;
}

.btn-handle {
  background: #1a365d;
  color: #fff;
}

.btn-dismiss {
  background: #f5f7fa;
  color: #666;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100px 0;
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
