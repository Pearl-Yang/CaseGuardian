<template>
  <div class="document-diff-container">
    <!-- 标题栏 -->
    <div class="diff-header">
      <h3>{{ documentName }} - 版本对比</h3>
      <div class="diff-info">
        <el-tag :type="getSeverityType(severity)" size="small">
          {{ severityText }}
        </el-tag>
      </div>
    </div>

    <!-- 版本选择栏 -->
    <div class="version-selector">
      <div class="version-item">
        <span class="label">原始版本：</span>
        <el-select v-model="versionFrom" placeholder="选择版本" @change="onVersionChange">
          <el-option
            v-for="v in versions"
            :key="'from-'+v.versionNumber"
            :label="`版本 ${v.versionNumber} - ${formatDate(v.submitTime)} - ${v.submitUserName}`"
            :value="v.versionNumber"
          />
        </el-select>
      </div>
      <div class="version-arrow">→</div>
      <div class="version-item">
        <span class="label">目标版本：</span>
        <el-select v-model="versionTo" placeholder="选择版本" @change="onVersionChange">
          <el-option
            v-for="v in versions"
            :key="'to-'+v.versionNumber"
            :label="`版本 ${v.versionNumber} - ${formatDate(v.submitTime)} - ${v.submitUserName}`"
            :value="v.versionNumber"
          />
        </el-select>
      </div>
      <el-button type="primary" @click="handleCompare" :loading="loading">
        对比
      </el-button>
    </div>

    <!-- 统计摘要 -->
    <div v-if="diffResult" class="diff-summary">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <span class="stat-label">总变更字符数</span>
              <span class="stat-value">{{ summary.totalChanges }}</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <span class="stat-label">新增字符</span>
              <span class="stat-value add">{{ summary.added }}</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <span class="stat-label">删除字符</span>
              <span class="stat-value remove">{{ summary.removed }}</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <span class="stat-label">变更行数</span>
              <span class="stat-value">{{ summary.addedLines + summary.removedLines }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 风险分析 -->
    <div v-if="riskAnalysis && riskAnalysis.warnings && riskAnalysis.warnings.length" class="risk-analysis">
      <el-alert
        :title="`风险等级：${riskAnalysis.riskLevelName}`"
        :type="getRiskLevelType(riskAnalysis.riskLevel)"
        :closable="false"
        show-icon
      >
        <template #default>
          <div v-for="(warning, index) in riskAnalysis.warnings" :key="index" class="risk-item">
            ⚠️ {{ warning }}
          </div>
        </template>
      </el-alert>
    </div>

    <!-- 对比结果展示 -->
    <div v-if="diffResult" class="diff-display">
      <!-- 左右分栏模式 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="diff-panel">
            <div class="panel-header">
              <span>版本 {{ versionFrom }}</span>
              <el-tag size="small">{{ formatDate(fromVersion.submitTime) }}</el-tag>
            </div>
            <div class="diff-content original">
              <div class="diff-text" v-html="renderDiffText(diffResult.segments, 'from')"></div>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="diff-panel">
            <div class="panel-header">
              <span>版本 {{ versionTo }}</span>
              <el-tag size="small">{{ formatDate(toVersion.submitTime) }}</el-tag>
            </div>
            <div class="diff-content modified">
              <div class="diff-text" v-html="renderDiffText(diffResult.segments, 'to')"></div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 统一视图模式 -->
      <div class="unified-view">
        <h4>统一视图</h4>
        <div class="diff-unified">
          <div class="diff-text unified" v-html="renderUnifiedDiff(diffResult.segments)"></div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!diffResult && !loading" description="请选择两个版本进行对比" />

    <!-- 加载中 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading"><loading /></el-icon>
      <span>对比中...</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import {
  getVersionHistory,
  compareAnalysis,
  DOCUMENT_TYPES
} from '@/api/caseDocumentVersion'

const props = defineProps({
  documentId: {
    type: Number,
    required: true
  },
  documentName: {
    type: String,
    default: ''
  },
  initialFromVersion: {
    type: Number,
    default: null
  },
  initialToVersion: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['compare-complete', 'risk-detected'])

const loading = ref(false)
const versions = ref([])
const versionFrom = ref(null)
const versionTo = ref(null)
const diffResult = ref(null)
const fromVersion = ref(null)
const toVersion = ref(null)
const summary = ref({ totalChanges: 0, added: 0, removed: 0, addedLines: 0, removedLines: 0 })
const riskAnalysis = ref(null)

// 获取严重程度文本
const severity = computed(() => {
  if (!riskAnalysis.value) return 'info'
  const level = riskAnalysis.value.riskLevel
  return level === 0 ? 'info' : (level === 1 ? 'warning' : 'error')
})

const severityText = computed(() => {
  if (!riskAnalysis.value) return '低风险'
  const level = riskAnalysis.value.riskLevel
  return level === 0 ? '低风险' : (level === 1 ? '中风险' : '高风险')
})

// 获取版本列表
const fetchVersions = async () => {
  try {
    const res = await getVersionHistory(props.documentId)
    if (res.success) {
      versions.value = res.data
      
      // 自动选择最新两个版本
      if (versions.value.length >= 2) {
        versionFrom.value = versions.value[versions.value.length - 1].versionNumber
        versionTo.value = versions.value[versions.value.length - 2].versionNumber
        
        // 如果传入了初始版本，使用初始版本
        if (props.initialFromVersion && props.initialToVersion) {
          versionFrom.value = props.initialFromVersion
          versionTo.value = props.initialToVersion
        }
        
        handleCompare()
      }
    }
  } catch (error) {
    ElMessage.error('获取版本历史失败')
  }
}

// 执行对比
const handleCompare = async () => {
  if (!versionFrom.value || !versionTo.value) {
    ElMessage.warning('请选择两个版本')
    return
  }

  if (versionFrom.value === versionTo.value) {
    ElMessage.warning('请选择不同的版本')
    return
  }

  loading.value = true
  try {
    const res = await compareAnalysis(props.documentId, versionFrom.value, versionTo.value)
    if (res.success) {
      diffResult.value = res.data
      fromVersion.value = res.data.fromVersion
      toVersion.value = res.data.toVersion
      summary.value = res.data.summary
      riskAnalysis.value = res.data.riskAnalysis || { riskLevel: 0, riskLevelName: '低风险', warnings: [] }
      
      emit('compare-complete', {
        documentId: props.documentId,
        fromVersion: versionFrom.value,
        toVersion: versionTo.value,
        changes: summary.value,
        risk: riskAnalysis.value
      })
    }
  } catch (error) {
    ElMessage.error('对比失败')
  } finally {
    loading.value = false
  }
}

// 版本变更处理
const onVersionChange = () => {
  // 延迟对比，避免频繁请求
  setTimeout(handleCompare, 300)
}

// 渲染对比文本
const renderDiffText = (segments, direction) => {
  return segments.map(segment => {
    const className = direction === 'from' 
      ? (segment.type === 'added' ? 'diff-added' : (segment.type === 'removed' ? 'diff-removed' : 'diff-unchanged'))
      : (segment.type === 'added' ? 'diff-added' : (segment.type === 'removed' ? 'diff-removed' : 'diff-unchanged'))
    
    return `<span class="${className}">${escapeHtml(segment.content)}</span>`
  }).join('')
}

// 渲染统一视图
const renderUnifiedDiff = (segments) => {
  return segments.map(segment => {
    let prefix = ' '
    let className = 'diff-unchanged'
    if (segment.type === 'added') {
      prefix = '+'
      className = 'diff-added'
    } else if (segment.type === 'removed') {
      prefix = '-'
      className = 'diff-removed'
    }
    return `<div class="${className}"><span class="line-prefix">${prefix}</span>${escapeHtml(segment.content)}</div>`
  }).join('')
}

// HTML转义
const escapeHtml = (text) => {
  if (!text) return ''
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 19)
}

// 获取风险等级类型
const getRiskLevelType = (level) => {
  if (level === 2) return 'error'
  if (level === 1) return 'warning'
  return 'info'
}

// 获取严重程度类型
const getSeverityType = (severity) => {
  if (severity === 'error') return 'danger'
  if (severity === 'warning') return 'warning'
  return 'info'
}

onMounted(() => {
  fetchVersions()
})
</script>

<style scoped>
.document-diff-container {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.diff-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.diff-header h3 {
  margin: 0;
  color: #303133;
}

.version-selector {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  padding: 15px;
  background: white;
  border-radius: 8px;
}

.version-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.version-arrow {
  font-size: 20px;
  color: #409eff;
}

.diff-summary {
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-value.add {
  color: #67c23a;
}

.stat-value.remove {
  color: #f56c6c;
}

.risk-analysis {
  margin-bottom: 20px;
}

.risk-item {
  padding: 5px 0;
}

.diff-display {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.diff-panel {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  background: #fafafa;
  border-bottom: 1px solid #e4e7ed;
  font-weight: bold;
}

.diff-content {
  height: 500px;
  overflow-y: auto;
  padding: 15px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.diff-text {
  padding: 5px;
  border-radius: 4px;
}

.diff-unchanged {
  color: #606266;
}

.diff-added {
  background-color: #f0f9eb;
  color: #67c23a;
}

.diff-removed {
  background-color: #fef0f0;
  color: #f56c6c;
  text-decoration: line-through;
}

.diff-unchanged .diff-text,
.diff-added .diff-text,
.diff-removed .diff-text {
  display: block;
  padding: 2px 4px;
}

.unified-view {
  margin-top: 20px;
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
}

.unified-view h4 {
  margin: 0 0 15px 0;
  color: #303133;
}

.diff-unified {
  max-height: 300px;
  overflow-y: auto;
  background: white;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.6;
}

.line-prefix {
  display: inline-block;
  width: 20px;
  font-weight: bold;
  user-select: none;
}

.diff-unified .diff-added {
  background-color: #f0f9eb;
}

.diff-unified .diff-removed {
  background-color: #fef0f0;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #909399;
}

.loading-container .el-icon {
  font-size: 32px;
  margin-bottom: 10px;
}
</style>
