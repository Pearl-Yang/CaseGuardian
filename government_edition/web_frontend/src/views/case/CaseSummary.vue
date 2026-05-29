<template>
  <div class="case-summary-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>案件AI智能总结评价</h2>
        <span class="case-info-text">{{ caseInfo.caseNo }} - {{ caseInfo.caseName }}</span>
      </div>
      <div class="header-right">
        <el-button @click="refreshSummary" :loading="loading">
          <el-icon><refresh /></el-icon>
          刷新评价
        </el-button>
        <el-button type="primary" @click="generateSummary" :loading="generating" :disabled="hasSummary">
          <el-icon><magic-stick /></el-icon>
          {{ hasSummary ? '重新生成评价' : '生成AI评价' }}
        </el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 评价结果展示 -->
    <div v-else-if="summary" class="summary-content">
      <!-- 综合评分卡片 -->
      <el-row :gutter="20" class="score-cards">
        <el-col :span="6">
          <div class="score-card main-score">
            <div class="score-value">{{ summary.overallScore }}</div>
            <div class="score-label">综合评分</div>
            <div class="score-level" :class="getLevelClass(summary.evaluationLevel)">
              {{ summary.evaluationLevel }}
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-card">
            <div class="score-value">{{ summary.procedureScore }}</div>
            <div class="score-label">程序合规</div>
            <el-progress :percentage="summary.procedureScore" :color="getScoreColor(summary.procedureScore)" :show-text="false" />
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-card">
            <div class="score-value">{{ summary.factScore }}</div>
            <div class="score-label">事实认定</div>
            <el-progress :percentage="summary.factScore" :color="getScoreColor(summary.factScore)" :show-text="false" />
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-card">
            <div class="score-value">{{ summary.lawScore }}</div>
            <div class="score-label">法律适用</div>
            <el-progress :percentage="summary.lawScore" :color="getScoreColor(summary.lawScore)" :show-text="false" />
          </div>
        </el-col>
      </el-row>

      <!-- 文书质量和效率 -->
      <el-row :gutter="20" class="score-cards secondary">
        <el-col :span="8">
          <div class="score-card">
            <div class="score-value">{{ summary.documentScore }}</div>
            <div class="score-label">文书质量</div>
            <el-progress :percentage="summary.documentScore" :color="getScoreColor(summary.documentScore)" :show-text="false" />
          </div>
        </el-col>
        <el-col :span="8">
          <div class="score-card">
            <div class="score-value">{{ summary.efficiencyDays }}天</div>
            <div class="score-label">办理时长</div>
            <div class="efficiency-tag" :class="efficiencyClass">
              {{ efficiencyStatus }}
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="score-card">
            <div class="score-value">{{ summary.complexity }}</div>
            <div class="score-label">案件复杂度</div>
            <el-tag :type="getComplexityType(summary.complexity)">{{ summary.complexity }}</el-tag>
          </div>
        </el-col>
      </el-row>

      <!-- 详细信息卡片 -->
      <el-row :gutter="20" class="detail-cards">
        <!-- 争议焦点 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <el-icon><document /></el-icon>
                <span>争议焦点</span>
              </div>
            </template>
            <div class="focus-list">
              <el-tag
                v-for="(item, index) in disputeFocusList"
                :key="index"
                class="focus-tag"
                type="info"
              >
                {{ item }}
              </el-tag>
            </div>
          </el-card>
        </el-col>

        <!-- 关键证据 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <el-icon><folder /></el-icon>
                <span>关键证据</span>
              </div>
            </template>
            <div class="evidence-list">
              <el-tag
                v-for="(item, index) in evidenceList"
                :key="index"
                class="evidence-tag"
                type="success"
              >
                {{ item }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 适用法条 -->
      <el-card shadow="never" class="laws-card">
        <template #header>
          <div class="card-header">
            <el-icon><collection /></el-icon>
            <span>适用法条</span>
          </div>
        </template>
        <div class="laws-list">
          <el-tag
            v-for="(law, index) in lawsList"
            :key="index"
            class="law-tag"
            effect="plain"
          >
            {{ law }}
          </el-tag>
        </div>
      </el-card>

      <!-- 风险与亮点 -->
      <el-row :gutter="20" class="detail-cards">
        <!-- 识别风险 -->
        <el-col :span="12">
          <el-card shadow="never" class="risk-card">
            <template #header>
              <div class="card-header danger">
                <el-icon><warning /></el-icon>
                <span>风险提示</span>
              </div>
            </template>
            <div v-if="riskPointsList.length > 0" class="risk-list">
              <div v-for="(risk, index) in riskPointsList" :key="index" class="risk-item">
                <el-tag :type="getRiskType(risk.level)" size="small">
                  {{ risk.type }}
                </el-tag>
                <span class="risk-desc">{{ risk.description }}</span>
              </div>
            </div>
            <el-empty v-else description="未发现明显风险" :image-size="60" />
          </el-card>
        </el-col>

        <!-- 办案亮点 -->
        <el-col :span="12">
          <el-card shadow="never" class="highlight-card">
            <template #header>
              <div class="card-header success">
                <el-icon><circle-check /></el-icon>
                <span>办案亮点</span>
              </div>
            </template>
            <div v-if="highlightsList.length > 0" class="highlight-list">
              <div v-for="(highlight, index) in highlightsList" :key="index" class="highlight-item">
                <el-icon><check /></el-icon>
                <span>{{ highlight }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无亮点记录" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 改进建议 -->
      <el-card shadow="never" class="suggestions-card">
        <template #header>
          <div class="card-header warning">
            <el-icon><chat-dot-square /></el-icon>
            <span>改进建议</span>
          </div>
        </template>
        <div class="suggestions-list">
          <el-alert
            v-for="(suggestion, index) in suggestionsList"
            :key="index"
            :title="suggestion"
            type="warning"
            :closable="false"
            show-icon
            class="suggestion-item"
          />
        </div>
      </el-card>

      <!-- AI综合评价摘要 -->
      <el-card shadow="never" class="ai-summary-card">
        <template #header>
          <div class="card-header">
            <el-icon><magic-stick /></el-icon>
            <span>AI综合评价</span>
            <el-tag size="small" type="info">{{ summary.aiModelVersion }}</el-tag>
          </div>
        </template>
        <div class="ai-summary-content">
          <pre>{{ summary.aiSummary }}</pre>
        </div>
        <div class="summary-footer">
          <span class="footer-item">
            <el-icon><user /></el-icon>
            评价人: {{ summary.handlerName }}
          </span>
          <span class="footer-item">
            <el-icon><clock /></el-icon>
            生成时间: {{ formatDateTime(summary.generatedTime) }}
          </span>
        </div>
      </el-card>

      <!-- 同类案件对比 -->
      <el-card shadow="never" class="comparison-card">
        <template #header>
          <div class="card-header">
            <el-icon><data-analysis /></el-icon>
            <span>同类案件对比</span>
          </div>
        </template>
        <div class="comparison-content">
          <div class="comparison-bar">
            <div class="bar-label">本案评分</div>
            <div class="bar-wrapper">
              <div class="bar-fill this-case" :style="{ width: summary.overallScore + '%' }">
                {{ summary.overallScore }}分
              </div>
            </div>
          </div>
          <div class="comparison-bar">
            <div class="bar-label">同类平均</div>
            <div class="bar-wrapper">
              <div class="bar-fill avg-case" :style="{ width: comparisonData.avgScore + '%' }">
                {{ comparisonData.avgScore }}分
              </div>
            </div>
          </div>
          <div class="comparison-result">
            <el-tag :type="comparisonData.diff > 0 ? 'success' : 'warning'">
              {{ comparisonData.rank }}同类案件 {{ Math.abs(comparisonData.diff) }}分
            </el-tag>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 无评价提示 -->
    <el-empty v-else description="暂无AI评价，请点击「生成AI评价」按钮为案件生成智能评价" class="empty-state">
      <template #image>
        <el-icon class="empty-icon"><magic-stick /></el-icon>
      </template>
      <el-button type="primary" @click="generateSummary" :loading="generating">
        生成AI评价
      </el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh,
  MagicStick,
  Document,
  Folder,
  Collection,
  Warning,
  CircleCheck,
  Check,
  ChatDotSquare,
  User,
  Clock,
  DataAnalysis
} from '@element-plus/icons-vue'

const props = defineProps({
  caseId: {
    type: [Number, String],
    required: true
  }
})

const emit = defineEmits(['summary-generated'])

// 状态
const loading = ref(false)
const generating = ref(false)
const caseInfo = ref({
  caseNo: '加载中...',
  caseName: ''
})
const summary = ref(null)

// 计算属性
const hasSummary = computed(() => !!summary.value)

const disputeFocusList = computed(() => {
  if (!summary.value?.disputeFocus) return []
  try {
    return JSON.parse(summary.value.disputeFocus)
  } catch {
    return []
  }
})

const evidenceList = computed(() => {
  if (!summary.value?.keyEvidence) return []
  try {
    return JSON.parse(summary.value.keyEvidence)
  } catch {
    return []
  }
})

const lawsList = computed(() => {
  if (!summary.value?.applicableLaws) return []
  try {
    return JSON.parse(summary.value.applicableLaws)
  } catch {
    return []
  }
})

const riskPointsList = computed(() => {
  if (!summary.value?.riskPoints) return []
  try {
    return JSON.parse(summary.value.riskPoints)
  } catch {
    return []
  }
})

const highlightsList = computed(() => {
  if (!summary.value?.highlights) return []
  try {
    return JSON.parse(summary.value.highlights)
  } catch {
    return []
  }
})

const suggestionsList = computed(() => {
  if (!summary.value?.improvementSuggestions) return []
  try {
    return JSON.parse(summary.value.improvementSuggestions)
  } catch {
    return []
  }
})

const comparisonData = computed(() => {
  if (!summary.value?.comparisonWithPeers) {
    return { avgScore: 78, diff: 0, rank: '暂无数据' }
  }
  try {
    return JSON.parse(summary.value.comparisonWithPeers)
  } catch {
    return { avgScore: 78, diff: 0, rank: '暂无数据' }
  }
})

const efficiencyStatus = computed(() => {
  if (!summary.value?.efficiencyDays) return '未知'
  return summary.value.efficiencyDays <= 30 ? '效率优秀' :
         summary.value.efficiencyDays <= 45 ? '效率良好' :
         summary.value.efficiencyDays <= 60 ? '效率一般' : '效率偏低'
})

const efficiencyClass = computed(() => {
  if (!summary.value?.efficiencyDays) return ''
  return summary.value.efficiencyDays <= 30 ? 'efficiency-excellent' :
         summary.value.efficiencyDays <= 45 ? 'efficiency-good' : 'efficiency-normal'
})

// 方法
const getScoreColor = (score) => {
  if (score >= 85) return '#67C23A'
  if (score >= 70) return '#E6A23C'
  return '#F56C6C'
}

const getLevelClass = (level) => {
  const classMap = {
    '优秀': 'level-excellent',
    '良好': 'level-good',
    '合格': 'level-pass',
    '需改进': 'level-improve'
  }
  return classMap[level] || ''
}

const getComplexityType = (complexity) => {
  const typeMap = {
    '简单': 'success',
    '一般': 'info',
    '复杂': 'warning',
    '疑难': 'danger'
  }
  return typeMap[complexity] || 'info'
}

const getRiskType = (level) => {
  const typeMap = {
    'high': 'danger',
    'medium': 'warning',
    'low': 'info'
  }
  return typeMap[level] || 'info'
}

const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  const date = new Date(datetime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

    // API调用
    const fetchSummary = async () => {
      if (!props.caseId) return

      loading.value = true
      try {
        const response = await fetch(`/case-summary/${props.caseId}`)
    const result = await response.json()

    if (result.success && result.data) {
      summary.value = result.data
      caseInfo.value.caseNo = result.data.caseNo || ''
      caseInfo.value.caseName = result.data.caseName || ''
    } else {
      summary.value = null
      caseInfo.value = { caseNo: `案件${props.caseId}`, caseName: '' }
    }
  } catch (error) {
    console.error('获取案件总结失败:', error)
    summary.value = null
  } finally {
    loading.value = false
  }
}

const generateSummary = async () => {
  if (!props.caseId) return

  try {
    await ElMessageBox.confirm(
      '将为该案件生成AI智能评价，是否继续？',
      '生成AI评价',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    generating.value = true
    const response = await fetch(`/case-summary/generate?caseId=${props.caseId}&handlerId=1`, {
      method: 'POST'
    })
    const result = await response.json()

    if (result.success) {
      summary.value = result.data
      ElMessage.success('AI评价生成成功')
      emit('summary-generated', result.data)
    } else {
      ElMessage.error(result.message || '生成失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('生成评价失败:', error)
      ElMessage.error('生成评价失败')
    }
  } finally {
    generating.value = false
  }
}

const refreshSummary = () => {
  fetchSummary()
}

// 组件挂载时获取数据
onMounted(() => {
  fetchSummary()
})
</script>

<style scoped>
.case-summary-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: white;
  border-radius: 8px;
}

.header-left h2 {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
}

.case-info-text {
  font-size: 14px;
  color: #909399;
}

.header-right {
  display: flex;
  gap: 10px;
}

.loading-container {
  padding: 20px;
  background: white;
  border-radius: 8px;
}

/* 评分卡片 */
.score-cards {
  margin-bottom: 20px;
}

.score-cards.secondary {
  margin-bottom: 30px;
}

.score-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: transform 0.3s, box-shadow 0.3s;
}

.score-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.score-card.main-score {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.score-value {
  font-size: 36px;
  font-weight: bold;
  line-height: 1.2;
}

.score-label {
  font-size: 14px;
  color: #909399;
  margin: 8px 0;
}

.score-card.main-score .score-label {
  color: rgba(255, 255, 255, 0.8);
}

.score-level {
  display: inline-block;
  padding: 4px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.level-excellent { background: #f0f9eb; color: #67c23a; }
.level-good { background: #e8f4fd; color: #409eff; }
.level-pass { background: #fdf6ec; color: #e6a23c; }
.level-improve { background: #fef0f0; color: #f56c6c; }

.main-score .score-level {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.efficiency-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.efficiency-excellent { background: #f0f9eb; color: #67c23a; }
.efficiency-good { background: #e8f4fd; color: #409eff; }
.efficiency-normal { background: #fdf6ec; color: #e6a23c; }

.el-progress {
  margin-top: 10px;
}

/* 详情卡片 */
.detail-cards {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.card-header.danger { color: #f56c6c; }
.card-header.success { color: #67c23a; }
.card-header.warning { color: #e6a23c; }

.focus-list,
.evidence-list,
.laws-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.focus-tag,
.evidence-tag {
  margin: 0;
}

.law-tag {
  margin: 4px;
}

/* 风险与亮点 */
.risk-item,
.highlight-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.risk-item:last-child,
.highlight-item:last-child {
  border-bottom: none;
}

.risk-desc {
  color: #606266;
  font-size: 14px;
}

.highlight-item {
  color: #67c23a;
}

/* 改进建议 */
.suggestions-card {
  margin-bottom: 20px;
}

.suggestion-item {
  margin-bottom: 10px;
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

/* AI摘要 */
.ai-summary-card {
  margin-bottom: 20px;
}

.ai-summary-content {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.ai-summary-content pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
}

.summary-footer {
  display: flex;
  gap: 24px;
  color: #909399;
  font-size: 13px;
}

.footer-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 同类对比 */
.comparison-content {
  padding: 20px;
}

.comparison-bar {
  margin-bottom: 16px;
}

.bar-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.bar-wrapper {
  height: 28px;
  background: #f0f0f0;
  border-radius: 14px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 12px;
  font-size: 13px;
  font-weight: 600;
  color: white;
  border-radius: 14px;
  transition: width 0.6s ease;
}

.bar-fill.this-case {
  background: linear-gradient(90deg, #667eea, #764ba2);
}

.bar-fill.avg-case {
  background: #909399;
}

.comparison-result {
  text-align: center;
  margin-top: 16px;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
  background: white;
  border-radius: 8px;
}

.empty-icon {
  font-size: 64px;
  color: #c0c4cc;
}
</style>
