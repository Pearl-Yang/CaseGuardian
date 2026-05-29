<template>
  <div class="version-timeline-container">
    <!-- 版本时间线标题 -->
    <div class="timeline-header">
      <h4>
        <el-icon><clock /></el-icon>
        版本历史
      </h4>
      <el-button 
        v-if="showContrast" 
        type="primary" 
        size="small" 
        @click="startContrast"
        :disabled="!canContrast"
      >
        <el-icon><d-arrow-right /></el-icon>
        开始对比
      </el-button>
    </div>

    <!-- 版本时间线 -->
    <div class="timeline-wrapper">
      <!-- 时间线轴线 -->
      <div class="timeline-line"></div>

      <!-- 版本节点 -->
      <div
        v-for="(version, index) in versions"
        :key="version.id"
        :class="['version-node', getNodeClass(version, index)]"
        @click="selectVersion(version)"
      >
        <!-- 节点标记 -->
        <div class="node-marker">
          <el-badge 
            :value="version.versionNumber" 
            :max="99"
            :type="getNodeBadgeType(version)"
          >
            <div class="node-dot"></div>
          </el-badge>
        </div>

        <!-- 版本信息卡片 -->
        <div class="version-card" :class="{ 'selected': isSelected(version) }">
          <div class="version-header">
            <span class="version-number">版本 {{ version.versionNumber }}</span>
            <el-tag 
              :type="getStatusType(version.approveStatus)" 
              size="small"
            >
              {{ getStatusText(version.approveStatus) }}
            </el-tag>
          </div>

          <div class="version-info">
            <div class="info-row">
              <el-icon><user /></el-icon>
              <span>{{ version.submitUserName }}</span>
            </div>
            <div class="info-row">
              <el-icon><clock /></el-icon>
              <span>{{ formatDateTime(version.submitTime) }}</span>
            </div>
            <div class="info-row">
              <el-icon><document /></el-icon>
              <span>{{ getChangeTypeText(version.changeType) }}</span>
            </div>
          </div>

          <!-- 变更摘要 -->
          <div v-if="version.changeSummary" class="change-summary">
            <span class="summary-label">变更说明：</span>
            <span class="summary-text">{{ version.changeSummary }}</span>
          </div>

          <!-- 操作按钮 -->
          <div class="version-actions">
            <el-button
              size="small"
              text
              @click.stop="viewVersion(version)"
            >
              <el-icon><view /></el-icon>
              查看
            </el-button>
            <el-button
              v-if="version.approveStatus === 'pending'"
              size="small"
              text
              type="primary"
              @click.stop="approveVersion(version)"
            >
              <el-icon><check /></el-icon>
              审批
            </el-button>
            <el-button
              v-if="version.approveStatus === 'pending'"
              size="small"
              text
              type="danger"
              @click.stop="rejectVersion(version)"
            >
              <el-icon><close /></el-icon>
              驳回
            </el-button>
          </div>
        </div>

        <!-- 选中对比标记 -->
        <div v-if="isSelected(version)" class="selection-mark">
          <el-icon><check /></el-icon>
        </div>
      </div>
    </div>

    <!-- 对比面板（对比模式） -->
    <div v-if="showContrast" class="contrast-panel">
      <div class="contrast-header">
        <span>对比模式</span>
        <el-button size="small" @click="cancelContrast">取消对比</el-button>
      </div>
      <div class="contrast-versions">
        <div class="contrast-version">
          <span class="label">版本 {{ selectedFrom?.versionNumber }}</span>
          <span class="date">{{ selectedFrom ? formatDateTime(selectedFrom.submitTime) : '' }}</span>
        </div>
        <div class="contrast-arrow">
          <el-icon><d-arrow-right /></el-icon>
        </div>
        <div class="contrast-version">
          <span class="label">版本 {{ selectedTo?.versionNumber }}</span>
          <span class="date">{{ selectedTo ? formatDateTime(selectedTo.submitTime) : '' }}</span>
        </div>
      </div>
    </div>

    <!-- 版本查看对话框 -->
    <el-dialog
      v-model="showViewDialog"
      :title="`版本 ${currentVersion?.versionNumber} - 详细内容`"
      width="70%"
      top="5vh"
    >
      <div class="version-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="版本号">
            {{ currentVersion?.versionNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ formatDateTime(currentVersion?.submitTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="提交人">
            {{ currentVersion?.submitUserName }}
          </el-descriptions-item>
          <el-descriptions-item label="变更类型">
            {{ getChangeTypeText(currentVersion?.changeType) }}
          </el-descriptions-item>
          <el-descriptions-item label="审批状态" :span="2">
            <el-tag :type="getStatusType(currentVersion?.approveStatus)">
              {{ getStatusText(currentVersion?.approveStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="变更摘要" :span="2">
            {{ currentVersion?.changeSummary || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="文档内容" :span="2">
            <el-input
              v-model="versionContent"
              type="textarea"
              :rows="15"
              readonly
            />
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showViewDialog = false">关闭</el-button>
          <el-button 
            v-if="currentVersion?.approveStatus === 'pending'"
            type="primary" 
            @click="approveVersion(currentVersion); showViewDialog = false"
          >通过</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog
      v-model="showApproveDialog"
      :title="`审批版本 ${approvingVersion?.versionNumber}`"
      width="500px"
    >
      <el-form :model="approveForm" label-width="80px">
        <el-form-item label="审批意见">
          <el-input
            v-model="approveForm.comment"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showApproveDialog = false">取消</el-button>
          <el-button type="danger" @click="submitReject">驳回</el-button>
          <el-button type="primary" @click="submitApprove">通过</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, defineEmits, defineProps } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, User, Document, View, Check, Close, DArrowRight } from '@element-plus/icons-vue'
import {
  getVersionHistory,
  updateApproveStatus
} from '@/api/caseDocumentVersion'

const props = defineProps({
  documentId: {
    type: Number,
    required: true
  },
  showContrast: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['version-selected', 'contrast-start'])

const versions = ref([])
const selectedFrom = ref(null)
const selectedTo = ref(null)
const showViewDialog = ref(false)
const showApproveDialog = ref(false)
const currentVersion = ref(null)
const approvingVersion = ref(null)
const versionContent = ref('')
const approveForm = ref({
  comment: ''
})

// 是否可以对比（选中了两个不同的版本）
const canContrast = computed(() => {
  return selectedFrom.value && selectedTo.value && selectedFrom.value.id !== selectedTo.value.id
})

// 获取版本列表
const fetchVersions = async () => {
  try {
    const res = await getVersionHistory(props.documentId)
    if (res.success) {
      versions.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取版本历史失败')
  }
}

// 选择版本（用于对比）
const selectVersion = (version) => {
  if (props.showContrast) {
    if (!selectedFrom.value || selectedFrom.value.id === version.id) {
      selectedFrom.value = version
    } else if (!selectedTo.value) {
      selectedTo.value = version
    } else {
      selectedFrom.value = version
      selectedTo.value = null
    }
  }
  emit('version-selected', version)
}

// 判断版本是否被选中
const isSelected = (version) => {
  return props.showContrast && (selectedFrom.value?.id === version.id || selectedTo.value?.id === version.id)
}

// 获取节点样式类
const getNodeClass = (version, index) => {
  const classes = ['version-node']
  if (isSelected(version)) classes.push('selected')
  if (index === 0) classes.push('latest')
  return classes
}

// 获取节点徽章类型
const getNodeBadgeType = (version) => {
  switch (version.approveStatus) {
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    case 'pending': return 'warning'
    default: return 'info'
  }
}

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    case 'pending': return 'warning'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'approved': return '已通过'
    case 'rejected': return '已驳回'
    case 'pending': return '待审批'
    default: return '未知'
  }
}

// 获取变更类型文本
const getChangeTypeText = (type) => {
  const types = {
    create: '新建',
    update: '修改',
    amend: '修订',
    supplement: '补充'
  }
  return types[type] || type
}

// 格式化日期时间
const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 19)
}

// 开始对比
const startContrast = () => {
  if (canContrast.value) {
    emit('contrast-start', {
      from: selectedFrom.value,
      to: selectedTo.value
    })
  }
}

// 取消对比
const cancelContrast = () => {
  selectedFrom.value = null
  selectedTo.value = null
}

// 查看��本详情
const viewVersion = async (version) => {
  currentVersion.value = version
  versionContent.value = version.content || ''
  showViewDialog.value = true
}

// 审批版本
const approveVersion = (version) => {
  approvingVersion.value = version
  approveForm.value.comment = ''
  showApproveDialog.value = true
}

// 提交审批
const submitApprove = async () => {
  try {
    await updateApproveStatus(approvingVersion.value.id, {
      approveStatus: 'approved',
      comment: approveForm.value.comment
    })
    ElMessage.success('审批通过')
    showApproveDialog.value = false
    fetchVersions()
  } catch (error) {
    ElMessage.error('审批失败')
  }
}

// 提交驳回
const submitReject = async () => {
  try {
    await ElMessageBox.confirm('确认驳回此版本？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updateApproveStatus(approvingVersion.value.id, {
      approveStatus: 'rejected',
      comment: approveForm.value.comment
    })
    ElMessage.success('已驳回')
    showApproveDialog.value = false
    fetchVersions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('驳回失败')
    }
  }
}

// 暴露方法
defineExpose({
  fetchVersions,
  selectedFrom,
  selectedTo
})

// 初始化
onMounted(() => {
  fetchVersions()
})
</script>

<style scoped>
.version-timeline-container {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.timeline-header h4 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  color: #303133;
}

.timeline-wrapper {
  position: relative;
  padding-left: 40px;
  margin-bottom: 30px;
}

.timeline-line {
  position: absolute;
  left: 15px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #e4e7ed;
}

.version-node {
  position: relative;
  margin-bottom: 30px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.version-node:hover {
  transform: translateX(5px);
}

.version-node.selected {
  transform: translateX(5px);
}

.node-marker {
  position: absolute;
  left: -35px;
  top: 5px;
  z-index: 1;
}

.node-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #fff;
  border: 3px solid #409eff;
  transition: all 0.3s;
}

.version-node:hover .node-dot,
.version-node.selected .node-dot {
  background: #409eff;
  transform: scale(1.2);
}

.version-card {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s ease;
}

.version-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.version-card.selected {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.version-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.version-number {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.version-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.change-summary {
  padding: 8px 12px;
  background: #f5f7fa;
  border-left: 3px solid #409eff;
  border-radius: 4px;
  margin-bottom: 10px;
  font-size: 13px;
}

.summary-label {
  font-weight: bold;
  color: #606266;
  margin-right: 5px;
}

.summary-text {
  color: #303133;
}

.version-actions {
  display: flex;
  gap: 10px;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.contrast-panel {
  background: white;
  border-radius: 8px;
  padding: 20px;
  margin-top: 20px;
  border: 2px solid #409eff;
}

.contrast-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  font-weight: bold;
}

.contrast-versions {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
}

.contrast-version {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px 30px;
  background: #f5f7fa;
  border-radius: 8px;
}

.contrast-version .label {
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.contrast-version .date {
  font-size: 12px;
  color: #909399;
}

.contrast-arrow {
  font-size: 24px;
  color: #409eff;
}

.selection-mark {
  position: absolute;
  right: -20px;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.version-detail {
  margin: 20px 0;
}
</style>
