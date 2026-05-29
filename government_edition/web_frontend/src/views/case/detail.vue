<template>
  <div class="case-detail-container">
    <!-- 顶部导航 -->
    <div class="detail-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/case' }">案件管理</el-breadcrumb-item>
        <el-breadcrumb-item>案件详情</el-breadcrumb-item>
      </el-breadcrumb>
      <el-button @click="goBack">
        <el-icon><back /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 案件基本信息卡片 -->
    <el-card class="case-info-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>案件信息</span>
          <el-tag :type="getStatusType(caseInfo.status)">{{ getStatusText(caseInfo.status) }}</el-tag>
        </div>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="案件编号">{{ caseInfo.caseNo }}</el-descriptions-item>
        <el-descriptions-item label="案件名称">{{ caseInfo.caseName }}</el-descriptions-item>
        <el-descriptions-item label="案件类型">{{ getCaseTypeName(caseInfo.caseType) }}</el-descriptions-item>
        <el-descriptions-item label="当事人">{{ caseInfo.parties }}</el-descriptions-item>
        <el-descriptions-item label="承办人">待定</el-descriptions-item>
        <el-descriptions-item label="立案时间">{{ formatDate(caseInfo.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="案情简介" :span="3">{{ caseInfo.facts }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 文档管理标签页 -->
    <el-tabs v-model="activeTab" class="document-tabs">
      <!-- 文档列表 -->
      <el-tab-pane label="文档列表" name="document-list">
        <div class="tab-content">
          <div class="toolbar">
            <el-button type="primary" @click="showAddDocument">
              <el-icon><plus /></el-icon>
              新增文档
            </el-button>
            <el-button @click="refreshDocuments">
              <el-icon><refresh /></el-icon>
              刷新
            </el-button>
          </div>

          <el-table :data="documents" v-loading="documentsLoading" stripe>
            <el-table-column prop="documentName" label="文档名称" width="200" />
            <el-table-column prop="documentType" label="文档类型" width="120">
              <template #default="{ row }">
                <el-tag>{{ getDocumentTypeName(row.documentType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentVersion" label="当前版本" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="success">V{{ row.currentVersion }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getDocStatusType(row.status)">{{ getDocStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createUserId" label="创建人" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewDocument(row)">查看</el-button>
                <el-button link type="primary" @click="editDocument(row)">编辑</el-button>
                <el-button link type="warning" @click="showVersionHistory(row)">版本历史</el-button>
                <el-button link type="success" @click="showDocumentDiff(row)">对比</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 文档对比 -->
      <el-tab-pane label="文档对比" name="document-diff">
        <div class="tab-content">
          <!-- 对比选择区 -->
          <el-card shadow="never" class="diff-selector">
            <el-row :gutter="20">
              <el-col :span="8">
                <h4>选择文档</h4>
                <el-select v-model="diffDocumentId" placeholder="请选择文档" @change="onDiffDocumentChange">
                  <el-option
                    v-for="doc in documents"
                    :key="doc.id"
                    :label="`${doc.documentName} (V${doc.currentVersion})`"
                    :value="doc.id"
                  />
                </el-select>
              </el-col>
              <el-col :span="16">
                <h4>版本对比选择</h4>
                <div v-if="diffDocumentId">
                  <el-select v-model="diffVersionFrom" placeholder="原始版本">
                    <el-option
                      v-for="v in diffVersions"
                      :key="'from-'+v.versionNumber"
                      :label="`版本 ${v.versionNumber} - ${formatDateTime(v.submitTime)}`"
                      :value="v.versionNumber"
                    />
                  </el-select>
                  <span class="arrow">→</span>
                  <el-select v-model="diffVersionTo" placeholder="目标版本">
                    <el-option
                      v-for="v in diffVersions"
                      :key="'to-'+v.versionNumber"
                      :label="`版本 ${v.versionNumber} - ${formatDateTime(v.submitTime)}`"
                      :value="v.versionNumber"
                    />
                  </el-select>
                  <el-button type="primary" @click="startDiff">开始对比</el-button>
                </div>
                <el-empty v-else description="请先选择文档" />
              </el-col>
            </el-row>
          </el-card>

          <!-- 对比结果显示 -->
          <div v-if="showDiffResult" class="diff-result">
            <DocumentDiff
              :document-id="diffDocumentId"
              :document-name="currentDiffDocument?.documentName"
              :initial-from-version="diffVersionFrom"
              :initial-to-version="diffVersionTo"
              @compare-complete="onCompareComplete"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 时间段对照 -->
      <el-tab-pane label="时间段对照" name="time-range-diff">
        <div class="tab-content">
          <el-alert
            title="时间段对照功能"
            description="选择特定时间段，对比该时间段内提交的所有文档变更，检测可能存在的矛盾"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 20px;"
          />
          
          <el-card shadow="never" class="time-range-selector">
            <el-row :gutter="20">
              <el-col :span="10">
                <el-date-picker
                  v-model="timeRange.start"
                  type="datetime"
                  placeholder="选择开始时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-col>
              <el-col :span="10">
                <el-date-picker
                  v-model="timeRange.end"
                  type="datetime"
                  placeholder="选择结束时间"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-col>
              <el-col :span="4">
                <el-button type="primary" @click="analyzeTimeRange">分析变更</el-button>
              </el-col>
            </el-row>

            <!-- 时间段内的文档变更列表 -->
            <div v-if="timeRangeChanges.length" class="time-range-changes">
              <h4>时间段内文档变更 ({{ timeRangeChanges.length }} 项)</h4>
              <el-timeline>
                <el-timeline-item
                  v-for="change in timeRangeChanges"
                  :key="change.id"
                  :timestamp="formatDateTime(change.submitTime)"
                  placement="top"
                  :type="getChangeTypeTimeline(change.changeType)"
                >
                  <el-card shadow="hover">
                    <h5>{{ change.documentName }} - 版本 {{ change.versionNumber }}</h5>
                    <p><strong>变更类型：</strong>{{ getChangeTypeName(change.changeType) }}</p>
                    <p><strong>提交人：</strong>{{ change.submitUserName }}</p>
                    <p><strong>变更说明：</strong>{{ change.changeSummary || '无' }}</p>
                    <el-button size="small" @click="viewVersionDetail(change)">查看详情</el-button>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </div>
          </el-card>

          <!-- 矛盾检测结果 -->
          <div v-if="showContradictionResult" class="contradiction-result">
            <el-divider content-position="left">
              <el-icon><warning /></el-icon>
              矛盾检测结果
            </el-divider>
            <el-alert
              v-if="contradictionSummary.totalCount === 0"
              title="未检测到明显矛盾"
              type="success"
              :closable="false"
              show-icon
            />
            <template v-else>
              <el-alert
                :title="`检测到 ${contradictionSummary.totalCount} 处潜在矛盾`"
                :type="contradictionSummary.error > 0 ? 'error' : 'warning'"
                :closable="false"
                show-icon
                style="margin-bottom: 20px;"
              >
                <template #default>
                  <div>错误级别：{{ contradictionSummary.error }} | 警告级别：{{ contradictionSummary.warning }} | 提示级别：{{ contradictionSummary.info }}</div>
                </template>
              </el-alert>

              <el-table :data="contradictions" stripe>
                <el-table-column prop="contradictionType" label="矛盾类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getContradictionTypeTag(row.contradictionType)">
                      {{ getContradictionTypeName(row.contradictionType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="severity" label="严重程度" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getSeverityType(row.severity)">
                      {{ getSeverityName(row.severity) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="contradictionContent" label="矛盾内容" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getContradictionStatusType(row.status)">
                      {{ getContradictionStatusName(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                  <template #default="{ row }">
                    <el-button size="small" @click="viewContradictionDetail(row)">查看</el-button>
                    <el-button 
                      v-if="row.status === 'detected'" 
                      size="small" 
                      type="success"
                      @click="resolveContradiction(row)"
                    >解决</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </template>
          </div>
        </div>
      </el-tab-pane>

      <!-- AI智能总结评价 -->
      <el-tab-pane label="AI智能总结" name="ai-summary">
        <div class="tab-content">
          <CaseSummary :case-id="caseInfo.id" @summary-generated="onSummaryGenerated" />
        </div>
      </el-tab-pane>

    </el-tabs>

    <!-- 新增/编辑文档对话框 -->
    <el-dialog
      v-model="documentDialogVisible"
      :title="documentDialogTitle"
      width="70%"
      top="5vh"
    >
      <el-form :model="documentForm" label-width="100px">
        <el-form-item label="文档名称">
          <el-input v-model="documentForm.documentName" placeholder="请输入文档名称" />
        </el-form-item>
        <el-form-item label="文档类型">
          <el-select v-model="documentForm.documentType" placeholder="请选择文档类型">
            <el-option label="起诉状" value="petition" />
            <el-option label="答辩状" value="response" />
            <el-option label="证据" value="evidence" />
            <el-option label="证据清单" value="evidence_list" />
            <el-option label="判决书" value="judgment" />
            <el-option label="庭审笔录" value="trial_record" />
            <el-option label="调解协议" value="mediation" />
            <el-option label="上诉状" value="appeal" />
            <el-option label="其他文书" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档内容">
          <el-input
            v-model="documentForm.content"
            type="textarea"
            :rows="15"
            placeholder="请输入文档内容"
          />
        </el-form-item>
        <el-form-item v-if="isEditDocument" label="变更说明">
          <el-input
            v-model="documentForm.changeSummary"
            type="textarea"
            :rows="2"
            placeholder="请输入本次变更的说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="documentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDocument">
          {{ isEditDocument ? '提交新版本' : '创建文档' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 版本历史对话框 -->
    <el-dialog
      v-model="versionHistoryVisible"
      :title="`${currentDocument?.documentName} - 版本历史`"
      width="80%"
      top="5vh"
    >
      <VersionTimeline
        v-if="versionHistoryVisible"
        :document-id="currentDocument?.id"
        :show-contrast="true"
        @contrast-start="onContrastStart"
        @version-selected="onVersionSelected"
      />
    </el-dialog>

    <!-- 版本详情对话框 -->
    <el-dialog
      v-model="versionDetailVisible"
      :title="`版本 ${currentVersion?.versionNumber} - 详细内容`"
      width="70%"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="版本号">{{ currentVersion?.versionNumber }}</el-descriptions-item>
        <el-descriptions-item label="变更类型">{{ getChangeTypeName(currentVersion?.changeType) }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentVersion?.submitUserName }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(currentVersion?.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="审批状态" :span="2">
          <el-tag :type="getApproveStatusType(currentVersion?.approveStatus)">
            {{ getApproveStatusName(currentVersion?.approveStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="变更摘要" :span="2">{{ currentVersion?.changeSummary || '无' }}</el-descriptions-item>
        <el-descriptions-item label="文档内容" :span="2">
          <el-input
            v-model="currentVersionContent"
            type="textarea"
            :rows="15"
            readonly
          />
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="versionDetailVisible = false">关闭</el-button>
        <el-button type="primary" @click="compareWithLatest">与最新版本对比</el-button>
      </template>
    </el-dialog>

    <!-- 矛盾详情对话框 -->
    <el-dialog
      v-model="contradictionDetailVisible"
      title="矛盾详情"
      width="60%"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="矛盾类型">
          <el-tag>{{ getContradictionTypeName(currentContradiction?.contradictionType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="严重程度">
          <el-tag :type="getSeverityType(currentContradiction?.severity)">
            {{ getSeverityName(currentContradiction?.severity) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="矛盾内容">{{ currentContradiction?.contradictionContent }}</el-descriptions-item>
        <el-descriptions-item label="文档1位置">{{ currentContradiction?.contradictionLocation1 }}</el-descriptions-item>
        <el-descriptions-item label="文档2位置">{{ currentContradiction?.contradictionLocation2 }}</el-descriptions-item>
        <el-descriptions-item label="检测方式">{{ currentContradiction?.detectedBy === 'auto' ? '自动检测' : '手动标注' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getContradictionStatusName(currentContradiction?.status) }}</el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentContradiction?.reviewComment || '无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="contradictionDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Back, Warning, Search } from '@element-plus/icons-vue'
import {
  getCaseDetail
} from '@/api/case'
import {
  getCaseDocuments,
  createDocument,
  submitNewVersion,
  getVersionHistory,
  getVersion,
  getContradictions,
  updateContradictionStatus,
  detectContradictions,
  DOCUMENT_TYPES,
  CHANGE_TYPES,
  APPROVE_STATUS,
  CONTRADICTION_TYPES,
  SEVERITY_LEVELS,
  CONTRADICTION_STATUS
} from '@/api/caseDocumentVersion'
import DocumentDiff from '@/components/DocumentDiff.vue'
import VersionTimeline from '@/components/VersionTimeline.vue'
import CaseSummary from './CaseSummary.vue'

const router = useRouter()
const route = useRoute()

// 状态
const activeTab = ref('document-list')
const caseId = ref(route.params.id || 1)
const caseInfo = ref({})
const documents = ref([])
const documentsLoading = ref(false)
const contradictions = ref([])
const contradictionsLoading = ref(false)
const timeRangeChanges = ref([])

// 文档对话框
const documentDialogVisible = ref(false)
const documentDialogTitle = ref('')
const isEditDocument = ref(false)
const currentDocument = ref(null)
const documentForm = reactive({
  id: null,
  documentName: '',
  documentType: '',
  content: '',
  changeSummary: ''
})

// 版本历史
const versionHistoryVisible = ref(false)
const versionDetailVisible = ref(false)
const currentVersion = ref(null)
const currentVersionContent = ref('')

// 对比
const diffDocumentId = ref(null)
const diffVersions = ref([])
const diffVersionFrom = ref(null)
const diffVersionTo = ref(null)
const showDiffResult = ref(false)
const currentDiffDocument = computed(() => documents.value.find(d => d.id === diffDocumentId.value))

// 时间段对照
const timeRange = reactive({
  start: '',
  end: ''
})
const showContradictionResult = ref(false)
const contradictionSummary = ref({ totalCount: 0, error: 0, warning: 0, info: 0 })

// 矛盾详情
const contradictionDetailVisible = ref(false)
const currentContradiction = ref(null)

// 加载案件信息
const loadCaseInfo = async () => {
  try {
    const res = await getCaseDetail(caseId.value)
    if (res) {
      caseInfo.value = res
    }
  } catch (error) {
    console.error('加载案件信息失败', error)
  }
}

// 加载文档列表
const loadDocuments = async () => {
  documentsLoading.value = true
  try {
    const res = await getCaseDocuments(caseId.value)
    if (res.success) {
      documents.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载文档列表失败')
  } finally {
    documentsLoading.value = false
  }
}

// 刷新文档
const refreshDocuments = () => {
  loadDocuments()
}

// 新增文档
const showAddDocument = () => {
  isEditDocument.value = false
  documentDialogTitle.value = '新增文档'
  Object.assign(documentForm, {
    id: null,
    documentName: '',
    documentType: '',
    content: '',
    changeSummary: ''
  })
  documentDialogVisible.value = true
}

// 编辑文档（提交新版本）
const editDocument = (doc) => {
  isEditDocument.value = true
  documentDialogTitle.value = `编辑文档 - ${doc.documentName}`
  currentDocument.value = doc
  Object.assign(documentForm, {
    id: doc.id,
    documentName: doc.documentName,
    documentType: doc.documentType,
    content: '',
    changeSummary: ''
  })
  documentDialogVisible.value = true
}

// 查看文档
const viewDocument = async (doc) => {
  currentDocument.value = doc
  try {
    const res = await getVersion(doc.id, doc.currentVersion)
    if (res.success) {
      currentVersion.value = res.data
      currentVersionContent.value = res.data.content || ''
      versionDetailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取文档版本失败')
  }
}

// 提交文档
const submitDocument = async () => {
  if (!documentForm.documentName || !documentForm.documentType) {
    ElMessage.warning('请填写完整的文档信息')
    return
  }

  try {
    if (isEditDocument.value) {
      // 提交新版本
      if (!documentForm.content) {
        ElMessage.warning('请输入文档内容')
        return
      }
      await submitNewVersion(documentForm.id, {
        content: documentForm.content,
        changeSummary: documentForm.changeSummary || '文档更新',
        changeType: 'update',
        userId: 1,
        userName: '当前用户'
      })
      ElMessage.success('新版本提交成功')
    } else {
      // 创建文档
      await createDocument({
        caseId: caseId.value,
        documentType: documentForm.documentType,
        documentName: documentForm.documentName,
        content: documentForm.content || '',
        userId: 1,
        userName: '当前用户'
      })
      ElMessage.success('文档创建成功')
    }
    documentDialogVisible.value = false
    loadDocuments()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 显示版本历史
const showVersionHistory = async (doc) => {
  currentDocument.value = doc
  versionHistoryVisible.value = true
}

// 显示文档对比
const showDocumentDiff = (doc) => {
  activeTab.value = 'document-diff'
  diffDocumentId.value = doc.id
  onDiffDocumentChange(doc.id)
}

// 对比文档变化时加载版本列表
const onDiffDocumentChange = async (documentId) => {
  if (!documentId) return
  try {
    const res = await getVersionHistory(documentId)
    if (res.success) {
      diffVersions.value = res.data
      if (res.data.length >= 2) {
        diffVersionFrom.value = res.data[res.data.length - 1].versionNumber
        diffVersionTo.value = res.data[0].versionNumber
      }
    }
  } catch (error) {
    ElMessage.error('加载版本列表失败')
  }
}

// 开始对比
const startDiff = () => {
  if (!diffVersionFrom.value || !diffVersionTo.value) {
    ElMessage.warning('请选择要对比的两个版本')
    return
  }
  if (diffVersionFrom.value === diffVersionTo.value) {
    ElMessage.warning('请选择不同的版本')
    return
  }
  showDiffResult.value = true
}

// 对比完成回调
const onCompareComplete = (result) => {
  console.log('对比完成', result)
}

// 版本选中回调
const onVersionSelected = (version) => {
  console.log('选中的版本', version)
}

// 开始对比回调
const onContrastStart = (data) => {
  diffVersionFrom.value = data.from.versionNumber
  diffVersionTo.value = data.to.versionNumber
  showDiffResult.value = true
  versionHistoryVisible.value = false
}

// 查看版本详情
const viewVersionDetail = async (version) => {
  try {
    const res = await getVersion(version.documentId || currentDocument.value?.id, version.versionNumber)
    if (res.success) {
      currentVersion.value = res.data
      currentVersionContent.value = res.data.content || ''
      versionDetailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取版本详情失败')
  }
}

// 与最新版本对比
const compareWithLatest = () => {
  if (currentDocument.value) {
    diffDocumentId.value = currentDocument.value.id
    onDiffDocumentChange(currentDocument.value.id)
    showDiffResult.value = true
    versionDetailVisible.value = false
    activeTab.value = 'document-diff'
  }
}

// 分析时间段变更
const analyzeTimeRange = async () => {
  if (!timeRange.start || !timeRange.end) {
    ElMessage.warning('请选择时间范围')
    return
  }
  
  ElMessage.info('时间段分析功能开发中...')
  // TODO: 实现时间段分析
}

// 加载矛盾记录
const loadContradictions = async () => {
  contradictionsLoading.value = true
  try {
    const res = await getContradictions(caseId.value)
    if (res.success) {
      contradictions.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载矛盾记录失败')
  } finally {
    contradictionsLoading.value = false
  }
}

// 刷新矛盾记录
const refreshContradictions = () => {
  loadContradictions()
}

// 检测矛盾
const detectContradictionsAction = async () => {
  try {
    ElMessage.info('正在检测矛盾，请稍候...')
    const res = await detectContradictions(caseId.value)
    if (res.success) {
      const data = res.data
      contradictions.value = data.contradictions || []
      contradictionSummary.value = data.severitySummary || { error: 0, warning: 0, info: 0 }
      showContradictionResult.value = true
      ElMessage.success(`检测完成，发现 ${data.totalCount || 0} 处潜在矛盾`)
    }
  } catch (error) {
    ElMessage.error('检测失败')
  }
}

// 查看矛盾详情
const viewContradictionDetail = (row) => {
  currentContradiction.value = row
  contradictionDetailVisible.value = true
}

// 解决矛盾
const resolveContradiction = (row) => {
  ElMessageBox.prompt('请输入解决方案说明', '解决矛盾', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async ({ value }) => {
    try {
      await updateContradictionStatus(row.id, {
        status: 'resolved',
        reviewComment: value
      })
      ElMessage.success('矛盾已解决')
      loadContradictions()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

// 忽略矛盾
const ignoreContradiction = (row) => {
  ElMessageBox.confirm('确认忽略此矛盾记录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await updateContradictionStatus(row.id, {
        status: 'ignored',
        reviewComment: ''
      })
      ElMessage.success('已忽略')
      loadContradictions()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

// 返回列表
const goBack = () => {
  router.push('/app/case')
}

// ============ 辅助方法 ============

const getCaseTypeName = (type) => {
  const types = { civil: '民事案件', criminal: '刑事案件', administrative: '行政案件' }
  return types[type] || type
}

const getStatusType = (status) => {
  const map = { pending: 'info', processing: 'warning', finished: 'success', closed: 'danger' }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = { pending: '待处理', processing: '处理中', finished: '已完成', closed: '已关闭' }
  return map[status] || status
}

const getDocumentTypeName = (type) => DOCUMENT_TYPES[type] || type

const getDocStatusType = (status) => {
  const map = { draft: 'info', pending: 'warning', approved: 'success' }
  return map[status] || ''
}

const getDocStatusText = (status) => {
  const map = { draft: '草稿', pending: '待审批', approved: '已审批' }
  return map[status] || status
}

const getChangeTypeName = (type) => CHANGE_TYPES[type] || type

const getChangeTypeTimeline = (type) => {
  const map = { create: 'success', update: 'primary', amend: 'warning', supplement: 'info' }
  return map[type] || ''
}

const getApproveStatusType = (status) => {
  const map = { approved: 'success', rejected: 'danger', pending: 'warning' }
  return map[status] || ''
}

const getApproveStatusName = (status) => {
  const map = { approved: '已通过', rejected: '已驳回', pending: '待审批' }
  return map[status] || status
}

const getContradictionTypeName = (type) => CONTRADICTION_TYPES[type] || type

const getContradictionTypeTag = (type) => {
  const map = { fact: 'danger', amount: 'warning', date: 'info', party: 'danger', other: '' }
  return map[type] || ''
}

const getSeverityType = (severity) => {
  const map = { error: 'danger', warning: 'warning', info: 'info' }
  return map[severity] || ''
}

const getSeverityName = (severity) => SEVERITY_LEVELS[severity] || severity

const getContradictionStatusType = (status) => {
  const map = { detected: 'warning', reviewed: 'info', resolved: 'success', ignored: 'info' }
  return map[status] || ''
}

const getContradictionStatusName = (status) => CONTRADICTION_STATUS[status] || status

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.substring(0, 10)
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 19)
}

// AI总结评价事件处理
const onSummaryGenerated = (summaryData) => {
  ElMessage.success(`AI评价生成完成，综合评分：${summaryData.overallScore}分`)
}

// 初始化
onMounted(() => {
  loadCaseInfo()
  loadDocuments()
  loadContradictions()
})
</script>

<style scoped>
.case-detail-container {
  padding: 20px;
  background: #f5f7fa;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.case-info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.document-tabs {
  background: white;
  padding: 20px;
  border-radius: 8px;
}

.tab-content {
  min-height: 500px;
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.diff-selector {
  margin-bottom: 20px;
}

.diff-selector h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.arrow {
  margin: 0 10px;
  color: #409eff;
  font-size: 18px;
}

.diff-result {
  margin-top: 20px;
}

.time-range-selector {
  margin-bottom: 20px;
}

.time-range-changes {
  margin-top: 20px;
}

.time-range-changes h4 {
  margin: 0 0 15px 0;
  color: #303133;
}

.contradiction-result {
  margin-top: 20px;
}

.contradiction-result .el-divider {
  margin: 30px 0 20px;
}
</style>
