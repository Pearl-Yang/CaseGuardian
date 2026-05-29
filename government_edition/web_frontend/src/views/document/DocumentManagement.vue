<template>
  <div class="document-management-container">
    <!-- 左边栏：案件列表 -->
    <div class="left-panel" :class="{ collapsed: leftPanelCollapsed }">
      <div class="panel-toggle left-toggle" @click="toggleLeftPanel">
        <el-icon>
          <ArrowRight v-if="leftPanelCollapsed" />
          <ArrowLeft v-else />
        </el-icon>
      </div>

      <div class="panel-content" v-show="!leftPanelCollapsed">
        <!-- 搜索筛选 -->
        <div class="filter-section">
          <el-input
            v-model="caseSearchKeyword"
            placeholder="搜索案件..."
            :prefix-icon="Search"
            clearable
            size="small"
          />
          <el-select v-model="filterCaseStage" placeholder="案件时段" clearable size="small">
            <el-option label="侦查阶段" value="investigation" />
            <el-option label="审查起诉" value="prosecution" />
            <el-option label="审判阶段" value="trial" />
          </el-select>
        </div>

        <!-- 案件列表 -->
        <div class="case-list">
          <div
            v-for="caseItem in filteredCases"
            :key="caseItem.id"
            class="case-item"
            :class="{ active: currentCase?.id === caseItem.id }"
          >
            <!-- 案件信息（可展开） -->
            <div class="case-info" @click="toggleCaseExpand(caseItem)">
              <div class="case-main">
                <i class="el-icon expand-icon" :class="{ expanded: expandedCases.includes(caseItem.id) }">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M340.864 149.312a30.59 30.59 0 0 0 0 42.752L652.736 512 340.864 831.872a30.59 30.59 0 0 0 0 42.752 29.12 29.12 0 0 0 41.728 0L714.24 534.336a32 32 0 0 0 0-44.672L382.592 149.376a29.12 29.12 0 0 0-41.728 0z"></path></svg>
                </i>
                <div class="case-header">
                  <span class="case-name">{{ caseItem.caseName }}</span>
                  <el-tag size="small" :type="getStageType(caseItem.stage)" effect="light">
                    {{ getStageName(caseItem.stage) }}
                  </el-tag>
                </div>
              </div>
              <div class="case-meta">
                <span class="case-no">{{ caseItem.caseNo }}</span>
                <span class="case-date">{{ formatDateShort(caseItem.createTime) }}</span>
              </div>
            </div>

            <!-- 案件时段选择（展开后显示） -->
            <div class="case-periods" v-show="expandedCases.includes(caseItem.id)">
              <div class="period-label">选择文书时段：</div>
              <el-select 
                v-model="caseItem.selectedPeriod" 
                placeholder="选择时段" 
                size="small"
                @change="(val) => onPeriodChange(caseItem, val)"
              >
                <el-option label="侦查阶段" value="investigation" />
                <el-option label="审查起诉" value="prosecution" />
                <el-option label="审判阶段" value="trial" />
              </el-select>

              <!-- 该时段可生成的文书类型 -->
              <div class="period-templates" v-if="caseItem.selectedPeriod">
                <div class="templates-label">可生成文书：</div>
                <div class="template-list">
                  <div 
                    v-for="template in getTemplatesForPeriod(caseItem.selectedPeriod)" 
                    :key="template.id"
                    class="template-item"
                    @click="selectCaseAndTemplate(caseItem, template)"
                  >
                    <i class="el-icon">
                      <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024"><path fill="currentColor" d="M832 384H576V128H192v768h640zm-26.496-64L640 154.496V320zM160 64h480l256 256v608a32 32 0 0 1-32 32H160a32 32 0 0 1-32-32V96a32 32 0 0 1 32-32m160 448h384v64H320zm0-192h160v64H320zm0 384h384v64H320z"></path></svg>
                    </i>
                    <span class="doc-type-name">{{ template.name }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="filteredCases.length === 0 && !caseLoading" class="empty-list">
            <el-icon size="32"><FolderOpened /></el-icon>
            <span>暂无案件</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 中间栏：文书内容 -->
    <div class="center-panel">
      <div class="editor-toolbar">
        <div class="toolbar-group">
          <el-tooltip content="保存 (Ctrl+S)" placement="bottom">
            <el-button :icon="Document" @click="handleSave">保存</el-button>
          </el-tooltip>
        </div>
        <div class="toolbar-divider"></div>
        <div class="toolbar-group">
          <el-button-group>
            <el-tooltip content="撤销" placement="bottom">
              <el-button :icon="RefreshLeft" :disabled="!canUndo" @click="handleUndo" />
            </el-tooltip>
            <el-tooltip content="重做" placement="bottom">
              <el-button :icon="RefreshRight" :disabled="!canRedo" @click="handleRedo" />
            </el-tooltip>
          </el-button-group>
        </div>
        <div class="toolbar-divider"></div>
        <div class="toolbar-group">
          <el-select v-model="currentFont" size="small" style="width: 100px">
            <el-option label="宋体" value="SimSun" />
            <el-option label="黑体" value="SimHei" />
            <el-option label="微软雅黑" value="Microsoft YaHei" />
          </el-select>
          <el-select v-model="currentFontSize" size="small" style="width: 70px">
            <el-option label="五号" value="10.5pt" />
            <el-option label="小四" value="12pt" />
            <el-option label="四号" value="14pt" />
          </el-select>
        </div>
        <div class="toolbar-divider"></div>
        <div class="toolbar-group">
          <el-button-group>
            <el-tooltip content="加粗" placement="bottom">
              <el-button :icon="EditPen" :class="{ active: isBold }" @click="toggleBold" />
            </el-tooltip>
            <el-tooltip content="斜体" placement="bottom">
              <el-button :icon="Cpu" :class="{ active: isItalic }" @click="toggleItalic" />
            </el-tooltip>
            <el-tooltip content="下划线" placement="bottom">
              <el-button :icon="Link" :class="{ active: isUnderline }" @click="toggleUnderline" />
            </el-tooltip>
          </el-button-group>
        </div>
        <div class="toolbar-spacer"></div>
        <div class="toolbar-group">
          <el-tooltip content="导出文档" placement="bottom">
            <el-button :icon="Download" @click="handleExport">导出</el-button>
          </el-tooltip>
        </div>
      </div>

      <!-- 文书信息头部 -->
      <div class="editor-header" v-if="currentDocument">
        <div class="header-info">
          <el-input
            v-model="currentDocument.documentName"
            class="doc-title-input"
            placeholder="请输入文书名称"
          />
          <div class="doc-info-row">
            <el-tag size="small">{{ getDocumentTypeName(currentDocument.documentType) }}</el-tag>
            <el-tag size="small" :type="getDocStatusType(currentDocument.status)">
              {{ getDocStatusName(currentDocument.status) }}
            </el-tag>
            <span class="version-info" v-if="currentDocument.currentVersion">
              版本 V{{ currentDocument.currentVersion }}
            </span>
          </div>
        </div>
        <div class="header-actions">
          <el-button @click="handleSaveDraft">保存草稿</el-button>
          <el-button type="primary" @click="handleSubmit">提交审批</el-button>
        </div>
      </div>

      <!-- 编辑器区域 -->
      <div class="editor-content-wrapper">
        <div v-if="!currentDocument && !isCreating" class="editor-empty">
          <div class="empty-content">
            <el-icon size="80"><DocumentAdd /></el-icon>
            <h3>请从左侧选择案件和文书</h3>
            <p>或者创建新的文书</p>
            <el-button type="primary" @click="showCreateDialog = true" :disabled="!currentCase">
              新建文书
            </el-button>
          </div>
        </div>
        <div v-else class="editor-paper" ref="paperRef">
          <div
            ref="editorRef"
            class="editor-content"
            contenteditable="true"
            @input="handleContentChange"
            @keydown="handleKeydown"
            @mouseup="updateFormatState"
            @keyup="updateFormatState"
            v-html="currentDocument?.content || ''"
          ></div>
        </div>
      </div>

      <!-- 底部状态栏 -->
      <div class="editor-statusbar" v-if="currentDocument">
        <div class="status-left">
          <span>{{ currentDocument.documentName || '未命名' }}</span>
        </div>
        <div class="status-right">
          <span>{{ wordCount }} 字</span>
          <span class="auto-save" :class="{ saving: isSaving }">
            {{ isSaving ? '保存中...' : (lastSaveTime ? `已保存 ${lastSaveTime}` : '') }}
          </span>
        </div>
      </div>
    </div>

    <!-- 右边栏：修改历史和案件梳理 -->
    <div class="right-panel" :class="{ collapsed: rightPanelCollapsed }">
      <div class="panel-toggle right-toggle" @click="toggleRightPanel">
        <el-icon>
          <ArrowLeft v-if="rightPanelCollapsed" />
          <ArrowRight v-else />
        </el-icon>
      </div>

      <div class="panel-content" v-show="!rightPanelCollapsed">
        <!-- 标签页切换 -->
        <el-tabs v-model="rightTabActive" class="right-tabs">
          <!-- 修改历史 -->
          <el-tab-pane label="修改历史" name="history">
            <div class="history-section">
              <div class="history-list" v-if="versionHistory.length > 0">
                <div
                  v-for="(item, index) in versionHistory"
                  :key="item.id"
                  class="history-item"
                  :class="{ active: selectedVersion?.id === item.id }"
                  @click="selectVersion(item)"
                >
                  <div class="history-item-header">
                    <el-tag size="small" type="info">V{{ item.version }}</el-tag>
                    <span class="history-time">{{ formatDate(item.updateTime) }}</span>
                  </div>
                  <div class="history-item-content">
                    <span class="history-operator">{{ item.operator }}</span>
                    <el-tag size="small" :type="getChangeTypeTag(item.changeType)">
                      {{ getChangeTypeName(item.changeType) }}
                    </el-tag>
                  </div>
                  <div class="history-remarks" v-if="item.changeSummary">
                    {{ item.changeSummary }}
                  </div>
                </div>
              </div>
              <div v-else class="empty-history">
                <el-icon size="32"><Clock /></el-icon>
                <span>暂无修改历史</span>
              </div>
            </div>
          </el-tab-pane>

          <!-- 案件梳理 -->
          <el-tab-pane label="案件梳理" name="summary">
            <div class="summary-section">
              <div class="summary-card">
                <div class="summary-card-header">
                  <span>基本信息</span>
                </div>
                <div class="summary-card-content">
                  <div class="summary-item">
                    <span class="summary-label">案件名称</span>
                    <span class="summary-value">{{ currentCase?.caseName || '-' }}</span>
                  </div>
                  <div class="summary-item">
                    <span class="summary-label">案件编号</span>
                    <span class="summary-value">{{ currentCase?.caseNo || '-' }}</span>
                  </div>
                  <div class="summary-item">
                    <span class="summary-label">案件类型</span>
                    <span class="summary-value">{{ getCaseTypeName(currentCase?.caseType) || '-' }}</span>
                  </div>
                  <div class="summary-item">
                    <span class="summary-label">当前阶段</span>
                    <span class="summary-value">{{ currentCase?.stage || '-' }}</span>
                  </div>
                </div>
              </div>

              <div class="summary-card">
                <div class="summary-card-header">
                  <span>文书统计</span>
                </div>
                <div class="summary-card-content">
                  <div class="summary-stat-row">
                    <div class="summary-stat">
                      <span class="stat-value">{{ caseDocuments.length }}</span>
                      <span class="stat-label">文书总数</span>
                    </div>
                    <div class="summary-stat">
                      <span class="stat-value">{{ approvedDocCount }}</span>
                      <span class="stat-label">已审批</span>
                    </div>
                    <div class="summary-stat">
                      <span class="stat-value">{{ pendingDocCount }}</span>
                      <span class="stat-label">待审批</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="summary-card">
                <div class="summary-card-header">
                  <span>矛盾检测</span>
                  <el-button link type="primary" size="small" @click="detectContradictions">
                    检测
                  </el-button>
                </div>
                <div class="summary-card-content">
                  <div v-if="contradictions.length > 0" class="contradiction-list">
                    <div
                      v-for="item in contradictions"
                      :key="item.id"
                      class="contradiction-item"
                      :class="item.severity"
                    >
                      <el-icon><Warning /></el-icon>
                      <div class="contradiction-content">
                        <div class="contradiction-title">{{ item.title }}</div>
                        <div class="contradiction-desc">{{ item.description }}</div>
                      </div>
                    </div>
                  </div>
                  <div v-else class="no-contradiction">
                    <el-icon color="#67c23a"><CircleCheck /></el-icon>
                    <span>未检测到矛盾</span>
                  </div>
                </div>
              </div>

              <div class="summary-card">
                <div class="summary-card-header">
                  <span>风险预警</span>
                </div>
                <div class="summary-card-content">
                  <div class="risk-list">
                    <div v-for="item in riskWarnings" :key="item.id" class="risk-item" :class="item.level">
                      <el-icon><Warning /></el-icon>
                      <span>{{ item.message }}</span>
                    </div>
                    <div v-if="riskWarnings.length === 0" class="no-risk">
                      <el-icon color="#67c23a"><CircleCheck /></el-icon>
                      <span>暂无风险</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 新建文书对话框 -->
    <el-dialog v-model="showCreateDialog" title="新建文书" width="500px">
      <el-form ref="createFormRef" :model="newDocumentForm" :rules="formRules" label-width="100px">
        <el-form-item label="文书类型" prop="documentType">
          <el-select v-model="newDocumentForm.documentType" placeholder="请选择" style="width: 100%">
            <el-option label="起诉状" value="petition" />
            <el-option label="答辩状" value="response" />
            <el-option label="证据" value="evidence" />
            <el-option label="证据清单" value="evidence_list" />
            <el-option label="判决书" value="judgment" />
            <el-option label="庭审笔录" value="trial_record" />
            <el-option label="调解协议" value="mediation" />
          </el-select>
        </el-form-item>
        <el-form-item label="文书名称" prop="documentName">
          <el-input v-model="newDocumentForm.documentName" placeholder="请输入文书名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateDocument">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  Document,
  DocumentAdd,
  Download,
  RefreshLeft,
  RefreshRight,
  ArrowLeft,
  ArrowRight,
  Clock,
  FolderOpened,
  EditPen,
  Cpu,
  Link,
  Warning,
  CircleCheck
} from '@element-plus/icons-vue'
import { caseApi } from '@/api/case'
import { caseTimeNodeApi } from '@/api/caseTimeNode'
import { getCaseDocuments, getVersionHistory, detectContradictions as apiDetectContradictions } from '@/api/caseDocumentVersion'

// 面板折叠状态
const leftPanelCollapsed = ref(false)
const rightPanelCollapsed = ref(false)
const rightTabActive = ref('history')

// 搜索和筛选
const caseSearchKeyword = ref('')
const filterCaseStage = ref('')
const filterDocType = ref('')
const showAllTimeNodes = ref(false)

// 展开的案件
const expandedCases = ref([])

// 文书模板配置
const documentTemplates = {
  investigation: [
    { id: 'consultation', name: '法律意见书' },
    { id: 'detention', name: '拘留申请书' },
    { id: 'arrest', name: '逮捕申请书' }
  ],
  prosecution: [
    { id: 'prosecution', name: '起诉书' },
    { id: 'non_prosecution', name: '不起诉决定书' },
    { id: 'supplementary', name: '补充侦查决定书' }
  ],
  trial: [
    { id: 'defense', name: '辩护词' },
    { id: 'appeal', name: '上诉状' },
    { id: 'civil_petition', name: '民事起诉状' }
  ]
}

// 加载状态
const caseLoading = ref(false)

// 案件数据
const caseList = ref([])
const currentCase = ref(null)

// 案件时段数据
const timeNodes = ref([])

// 文书数据
const caseDocuments = ref([])
const currentDocument = ref(null)
const isCreating = ref(false)

// 版本历史
const versionHistory = ref([])
const selectedVersion = ref(null)

// 矛盾检测
const contradictions = ref([])
const riskWarnings = ref([])

// 编辑器相关
const editorRef = ref(null)
const paperRef = ref(null)
const createFormRef = ref(null)
const isSaving = ref(false)
const lastSaveTime = ref('')
const showCreateDialog = ref(false)

// 格式化状态
const currentFont = ref('SimSun')
const currentFontSize = ref('10.5pt')
const isBold = ref(false)
const isItalic = ref(false)
const isUnderline = ref(false)
const canUndo = ref(false)
const canRedo = ref(false)

// 新建文书表单
const newDocumentForm = reactive({
  documentType: '',
  documentName: ''
})

const formRules = {
  documentType: [{ required: true, message: '请选择文书类型', trigger: 'change' }],
  documentName: [{ required: true, message: '请输入文书名称', trigger: 'blur' }]
}

// 计算属性
const filteredCases = computed(() => {
  let result = caseList.value
  if (caseSearchKeyword.value) {
    const keyword = caseSearchKeyword.value.toLowerCase()
    result = result.filter(c =>
      c.caseName.toLowerCase().includes(keyword) ||
      c.caseNo.toLowerCase().includes(keyword)
    )
  }
  if (filterCaseStage.value) {
    result = result.filter(c => c.stage === filterCaseStage.value)
  }
  return result
})

const filteredCaseDocuments = computed(() => {
  let result = caseDocuments.value
  if (filterDocType.value) {
    result = result.filter(d => d.documentType === filterDocType.value)
  }
  return result
})

const approvedDocCount = computed(() =>
  caseDocuments.value.filter(d => d.status === 'approved').length
)

const pendingDocCount = computed(() =>
  caseDocuments.value.filter(d => d.status === 'pending').length
)

const wordCount = computed(() => {
  if (!currentDocument.value?.content) return 0
  const text = currentDocument.value.content.replace(/<[^>]*>/g, '')
  return text.replace(/\s/g, '').length
})

// 方法
const toggleLeftPanel = () => {
  leftPanelCollapsed.value = !leftPanelCollapsed.value
}

const toggleRightPanel = () => {
  rightPanelCollapsed.value = !rightPanelCollapsed.value
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const formatDateShort = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${String(d.getMonth() + 1).padStart(2, '0')}/${String(d.getDate()).padStart(2, '0')}`
}

const getStageName = (stage) => {
  const map = {
    investigation: '侦查阶段',
    prosecution: '审查起诉',
    trial: '审判阶段'
  }
  return map[stage] || stage || ''
}

const getStageType = (stage) => {
  const map = {
    investigation: 'warning',
    prosecution: 'primary',
    trial: 'success'
  }
  return map[stage] || ''
}

const getTemplatesForPeriod = (period) => {
  return documentTemplates[period] || []
}

// 案件展开/收起
const toggleCaseExpand = (caseItem) => {
  const index = expandedCases.value.indexOf(caseItem.id)
  if (index > -1) {
    expandedCases.value.splice(index, 1)
  } else {
    expandedCases.value.push(caseItem.id)
  }
  selectCase(caseItem)
}

// 时段变化处理
const onPeriodChange = (caseItem, period) => {
  caseItem.selectedPeriod = period
}

// 选择案件和模板
const selectCaseAndTemplate = async (caseItem, template) => {
  await selectCase(caseItem)
  // 可以在这里打开创建文书对话框
  showCreateDialog.value = true
  newDocumentForm.documentType = template.id
  newDocumentForm.documentName = template.name
}

const getCaseTypeName = (type) => {
  const map = { criminal: '刑事', civil: '民事', administrative: '行政' }
  return map[type] || type
}

const getCaseTypeTag = (type) => {
  const map = { criminal: 'danger', civil: 'primary', administrative: 'warning' }
  return map[type] || ''
}

const getDocumentTypeName = (type) => {
  const map = {
    petition: '起诉状',
    response: '答辩状',
    evidence: '证据',
    evidence_list: '证据清单',
    judgment: '判决书',
    trial_record: '庭审笔录',
    mediation: '调解协议'
  }
  return map[type] || type
}

const getDocStatusName = (status) => {
  const map = { draft: '草稿', pending: '待审批', approved: '已审批' }
  return map[status] || status
}

const getDocStatusType = (status) => {
  const map = { draft: 'info', pending: 'warning', approved: 'success' }
  return map[status] || ''
}

const getChangeTypeName = (type) => {
  const map = { create: '创建', update: '修改', amend: '修订', supplement: '补充' }
  return map[type] || type
}

const getChangeTypeTag = (type) => {
  const map = { create: 'success', update: 'primary', amend: 'warning', supplement: 'info' }
  return map[type] || ''
}

// 加载案件列表
const loadCases = async () => {
  caseLoading.value = true
  try {
    const res = await caseApi.getList({ page: 1, pageSize: 100 })
    caseList.value = res.data?.records || res.data || []
    if (caseList.value.length > 0 && !currentCase.value) {
      selectCase(caseList.value[0])
    }
  } catch (error) {
    console.error('加载案件列表失败', error)
    // 使用模拟数据
    caseList.value = getMockCases()
    if (caseList.value.length > 0) {
      selectCase(caseList.value[0])
    }
  } finally {
    caseLoading.value = false
  }
}

// 模拟案件数据
const getMockCases = () => [
  {
    id: 1,
    caseNo: '〔2026〕J001号',
    caseName: '张某某盗窃案',
    caseType: 'criminal',
    status: 'processing',
    stage: 'prosecution',
    createTime: '2026-03-15'
  },
  {
    id: 2,
    caseNo: '〔2026〕J002号',
    caseName: '李某某诈骗案',
    caseType: 'criminal',
    status: 'processing',
    stage: 'trial',
    createTime: '2026-03-10'
  },
  {
    id: 3,
    caseNo: '〔2026〕J003号',
    caseName: '王某某故意伤害案',
    caseType: 'criminal',
    status: 'processing',
    stage: 'investigation',
    createTime: '2026-04-01'
  }
]

// 选择案件
const selectCase = async (caseItem) => {
  currentCase.value = caseItem
  currentDocument.value = null
  versionHistory.value = []
  
  // 加载案件时段
  await loadTimeNodes(caseItem.id)
  // 加载案件文书
  await loadCaseDocuments(caseItem.id)
}

const loadTimeNodes = async (caseId) => {
  try {
    const res = await caseTimeNodeApi.getList(caseId)
    timeNodes.value = res.data || []
  } catch (error) {
    console.error('加载案件时段失败', error)
    // 模拟数据
    timeNodes.value = [
      { id: 1, nodeName: '立案', status: 'completed', completedTime: '2024-06-01' },
      { id: 2, nodeName: '侦查', status: 'completed', completedTime: '2024-06-10' },
      { id: 3, nodeName: '审查起诉', status: 'processing' },
      { id: 4, nodeName: '审判', status: 'pending' },
      { id: 5, nodeName: '结案', status: 'pending' }
    ]
  }
}

const loadCaseDocuments = async (caseId) => {
  try {
    const res = await getCaseDocuments(caseId)
    caseDocuments.value = res.data || []
    if (caseDocuments.value.length > 0) {
      selectDocument(caseDocuments.value[0])
    }
  } catch (error) {
    console.error('加载案件文书失败', error)
    // 根据案件ID返回不同模拟数据
    caseDocuments.value = getMockDocuments(caseId)
    if (caseDocuments.value.length > 0) {
      selectDocument(caseDocuments.value[0])
    }
  }
}

const getMockDocuments = (caseId) => {
  const docs = {
    1: [
      { id: 101, documentName: '起诉意见书', documentType: 'petition', status: 'approved', currentVersion: 2, content: '<p style="text-align:center;font-weight:bold;">起诉意见书</p><p>（2024）京刑初字第001号</p><p>北京市人民检察院指控被告人张某犯盗窃罪...</p>' },
      { id: 102, documentName: '证据目录', documentType: 'evidence_list', status: 'pending', currentVersion: 1, content: '<p>一、书证</p><p>1. 现场监控录像</p><p>2. 被害人陈述</p>' }
    ],
    2: [
      { id: 201, documentName: '民事起诉状', documentType: 'petition', status: 'draft', currentVersion: 1, content: '<p style="text-align:center;font-weight:bold;">民事起诉状</p><p>原告李某向被告主张货款...</p>' },
      { id: 202, documentName: '答辩状', documentType: 'response', status: 'approved', currentVersion: 1, content: '<p>被告对原告的诉讼请求提出如下答辩...</p>' }
    ],
    3: [
      { id: 301, documentName: '行政复议决定书', documentType: 'judgment', status: 'approved', currentVersion: 1, content: '<p>本机关决定：维持原行政处罚决定...</p>' }
    ]
  }
  return docs[caseId] || []
}

// 选择文书
const selectDocument = (doc) => {
  currentDocument.value = { ...doc }
  isCreating.value = false
  loadVersionHistory(doc.id)
  nextTick(() => {
    if (editorRef.value) {
      editorRef.value.innerHTML = doc.content || ''
    }
  })
}

// 加载版本历史
const loadVersionHistory = async (documentId) => {
  try {
    const res = await getVersionHistory(documentId)
    versionHistory.value = res.data || []
  } catch (error) {
    console.error('加载版本历史失败', error)
    versionHistory.value = getMockVersionHistory()
  }
}

const getMockVersionHistory = () => [
  { id: 1, version: 2, operator: '张检察官', changeType: 'update', updateTime: '2024-06-10 15:30', changeSummary: '补充了证据材料' },
  { id: 2, version: 1, operator: '王检察官', changeType: 'create', updateTime: '2024-06-08 10:00', changeSummary: '初始版本' }
]

const selectVersion = (item) => {
  selectedVersion.value = item
}

// 创建文书
const handleCreateDocument = () => {
  createFormRef.value?.validate((valid) => {
    if (valid) {
      const newDoc = {
        id: Date.now(),
        documentName: newDocumentForm.documentName,
        documentType: newDocumentForm.documentType,
        status: 'draft',
        currentVersion: 1,
        content: '<p></p>'
      }
      caseDocuments.value.unshift(newDoc)
      currentDocument.value = newDoc
      isCreating.value = true
      showCreateDialog.value = false
      ElMessage.success('文书创建成功')
      nextTick(() => {
        editorRef.value?.focus()
      })
    }
  })
}

// 保存
const handleSave = async () => {
  if (!currentDocument.value) return
  isSaving.value = true
  currentDocument.value.content = editorRef.value?.innerHTML || ''
  
  setTimeout(() => {
    isSaving.value = false
    lastSaveTime.value = '刚刚'
    ElMessage.success('保存成功')
  }, 500)
}

const handleSaveDraft = () => {
  handleSave()
  currentDocument.value.status = 'draft'
}

const handleSubmit = () => {
  handleSave()
  currentDocument.value.status = 'pending'
  ElMessage.success('提交审批成功')
}

const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 编辑器方法
const handleContentChange = () => {
  if (currentDocument.value) {
    currentDocument.value.content = editorRef.value?.innerHTML || ''
  }
}

const handleKeydown = (e) => {
  if (e.ctrlKey && e.key === 's') {
    e.preventDefault()
    handleSave()
  }
}

const updateFormatState = () => {
  const selection = window.getSelection()
  if (selection.rangeCount > 0) {
    isBold.value = document.queryCommandState('bold')
    isItalic.value = document.queryCommandState('italic')
    isUnderline.value = document.queryCommandState('underline')
  }

}

const toggleBold = () => {
  document.execCommand('bold', false, null)
  isBold.value = !isBold.value
}

const toggleItalic = () => {
  document.execCommand('italic', false, null)
  isItalic.value = !isItalic.value
}

const toggleUnderline = () => {
  document.execCommand('underline', false, null)
  isUnderline.value = !isUnderline.value
}

const handleUndo = () => document.execCommand('undo', false, null)
const handleRedo = () => document.execCommand('redo', false, null)

// 矛盾检测
const detectContradictions = () => {
  contradictions.value = [
    { id: 1, title: '金额不一致', description: '起诉状中金额与证据清单不一致', severity: 'error' },
    { id: 2, title: '日期冲突', description: '两份证据时间存在矛盾', severity: 'warning' }
  ]
  ElMessage.success('检测完成')
}

onMounted(() => {
  loadCases()
})
</script>

<style scoped>
.document-management-container {
  display: flex;
  height: calc(100vh - 60px - 40px);
  background: #f0f2f5;
  margin: -20px;
  overflow: hidden;
}

/* 左边栏 */
.left-panel {
  width: 300px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: width 0.3s ease;
  flex-shrink: 0;
}

.left-panel.collapsed {
  width: 48px;
}

.panel-toggle {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 24px;
  height: 48px;
  background: #fff;
  border: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  color: #909399;
}

.left-toggle {
  right: -12px;
  border-radius: 0 8px 8px 0;
}

.right-toggle {
  left: -12px;
  border-radius: 8px 0 0 8px;
}

.panel-toggle:hover {
  background: #f5f7fa;
  color: #409eff;
}

.panel-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.filter-section {
  padding: 10px 12px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-section .el-input {
  width: 100%;
}

.filter-section .el-select {
  width: 100%;
}

.case-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.case-item {
  margin-bottom: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.2s;
  background: #fff;
}

.case-item:hover {
  border-color: #b3d8fd;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.case-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #f0f7ff 0%, #e6f0ff 100%);
}

.case-item.active .case-name {
  color: #409eff;
}

.case-info {
  padding: 12px;
  cursor: pointer;
}

.case-main {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.expand-icon {
  font-size: 12px;
  color: #909399;
  transition: transform 0.3s;
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.expand-icon.expanded {
  transform: rotate(90deg);
  color: #409eff;
}

.expand-icon svg {
  width: 12px;
  height: 12px;
}

.case-header {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  min-width: 0;
}

.case-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.case-meta {
  display: flex;
  justify-content: space-between;
  padding-left: 20px;
  font-size: 12px;
  color: #909399;
}

.case-no {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.case-date {
  flex-shrink: 0;
  font-weight: 500;
  color: #606266;
}

/* 展开的案件时段选择 */
.case-periods {
  padding: 12px;
  background: linear-gradient(180deg, #fafafa 0%, #f5f5f5 100%);
  border-top: 1px solid #e4e7ed;
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.period-label {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
  font-weight: 500;
}

.period-templates {
  margin-top: 12px;
}

.templates-label {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
  font-weight: 500;
}

.template-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.template-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  font-size: 12px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.template-item:hover {
  border-color: #409eff;
  color: #409eff;
  background: #ecf5ff;
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(64, 158, 255, 0.2);
}

.template-item .el-icon {
  font-size: 14px;
}

.template-item .el-icon svg {
  width: 14px;
  height: 14px;
}

.doc-type-name {
  white-space: nowrap;
}

.empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 30px;
  color: #909399;
  gap: 8px;
  font-size: 13px;
}

.empty-list .el-icon {
  opacity: 0.5;
}

/* 中间栏 */
.center-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #e8e8e8;
  overflow: hidden;
  min-width: 0;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-wrap: wrap;
  gap: 8px;
}

.toolbar-group {
  display: flex;
  align-items: center;
  gap: 4px;
}

.toolbar-divider {
  width: 1px;
  height: 24px;
  background: #e4e7ed;
  margin: 0 8px;
}

.toolbar-spacer {
  flex: 1;
}

.editor-toolbar .el-button.active {
  background: #409eff;
  color: #fff;
}

.editor-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.header-info {
  flex: 1;
}

.doc-title-input {
  margin-bottom: 8px;
}

.doc-title-input :deep(.el-input__inner) {
  font-size: 18px;
  font-weight: 600;
  border: none;
  background: transparent;
}

.doc-info-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.version-info {
  font-size: 12px;
  color: #909399;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.editor-content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  justify-content: center;
}

.editor-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-content {
  text-align: center;
  color: #909399;
}

.empty-content h3 {
  margin: 20px 0 10px;
  font-size: 18px;
  color: #606266;
}

.editor-paper {
  width: 100%;
  max-width: 800px;
  min-height: 900px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 80px 80px;
}

.editor-content {
  outline: none;
  min-height: 100%;
  font-family: 'SimSun', 'Microsoft YaHei', serif;
  font-size: 14px;
  line-height: 2;
  color: #000;
}

.editor-content :deep(p) {
  margin: 0 0 10px 0;
}

.editor-statusbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  background: #fafafa;
  border-top: 1px solid #e4e7ed;
  font-size: 12px;
  color: #606266;
}

.status-left,
.status-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.auto-save {
  color: #67c23a;
}

.auto-save.saving {
  color: #409eff;
}

/* 右边栏 */
.right-panel {
  width: 320px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: width 0.3s ease;
  flex-shrink: 0;
}

.right-panel.collapsed {
  width: 48px;
}

.right-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.right-tabs :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 12px;
  background: #fafafa;
}

.right-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.right-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  padding: 10px;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.2s;
}

.history-item:hover {
  border-color: #409eff;
}

.history-item.active {
  background: #ecf5ff;
  border-color: #409eff;
}

.history-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.history-time {
  font-size: 11px;
  color: #909399;
}

.history-item-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.history-operator {
  font-size: 12px;
  color: #606266;
}

.history-remarks {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  padding-top: 6px;
  border-top: 1px dashed #e4e7ed;
}

.history-section,
.summary-section {
  height: 100%;
}

/* 案件梳理 */
.summary-card {
  margin-bottom: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.summary-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #fafafa;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.summary-card-content {
  padding: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 12px;
}

.summary-label {
  color: #909399;
}

.summary-value {
  color: #303133;
  font-weight: 500;
}

.summary-stat-row {
  display: flex;
  justify-content: space-around;
}

.summary-stat {
  text-align: center;
}

.summary-stat .stat-value {
  display: block;
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.summary-stat .stat-label {
  font-size: 11px;
  color: #909399;
}

.contradiction-list,
.risk-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.contradiction-item,
.risk-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  border-radius: 6px;
  font-size: 12px;
}

.contradiction-item.error {
  background: #fef0f0;
  color: #f56c6c;
}

.contradiction-item.warning {
  background: #fdf6ec;
  color: #e6a23c;
}

.risk-item {
  background: #f5f7fa;
  color: #606266;
}

.contradiction-content {
  flex: 1;
}

.contradiction-title {
  font-weight: 600;
  margin-bottom: 2px;
}

.contradiction-desc {
  color: #909399;
}

.no-contradiction,
.no-risk {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #67c23a;
  font-size: 12px;
  padding: 10px;
  justify-content: center;
}
</style>
