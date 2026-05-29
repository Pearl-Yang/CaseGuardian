<template>
  <div class="document-verify-v2-container">
    <!-- 左侧案件列表栏 -->
    <div class="case-list-panel" :class="{ collapsed: casePanelCollapsed }">
      <div class="panel-header">
        <h3>案件列表</h3>
        <el-button link @click="casePanelCollapsed = !casePanelCollapsed">
          <el-icon v-if="casePanelCollapsed"><Expand /></el-icon>
          <el-icon v-else><Fold /></el-icon>
        </el-button>
      </div>
      
      <div v-if="!casePanelCollapsed" class="panel-content">
        <!-- 搜索筛选 -->
        <div class="filter-section">
          <el-input
            v-model="caseSearchKeyword"
            placeholder="搜索案件..."
            :prefix-icon="Search"
            clearable
            size="small"
          />
          <el-select v-model="caseStageFilter" placeholder="案件时段" clearable size="small">
            <el-option label="立案" value="filing" />
            <el-option label="侦查" value="investigation" />
            <el-option label="审查起诉" value="prosecution" />
            <el-option label="审判" value="trial" />
            <el-option label="执行" value="execution" />
          </el-select>
        </div>

        <!-- 案件列表 -->
        <div class="case-list">
          <div
            v-for="caseItem in filteredCases"
            :key="caseItem.id"
            class="case-item"
            :class="{ active: selectedCase?.id === caseItem.id }"
          >
            <!-- 案件信息（可展开） -->
            <div class="case-info" @click="toggleCaseExpand(caseItem)">
              <div class="case-main">
                <el-icon class="expand-icon" :class="{ expanded: expandedCases.has(caseItem.id) }">
                  <ArrowRight />
                </el-icon>
                <div class="case-header">
                  <span class="case-name">{{ caseItem.caseName }}</span>
                  <el-tag size="small" :type="getStageTagType(caseItem.stage)">
                    {{ getStageName(caseItem.stage) }}
                  </el-tag>
                </div>
              </div>
              <div class="case-meta">
                <span class="case-no">{{ caseItem.caseNo }}</span>
                <span class="case-date">{{ formatDate(caseItem.createTime) }}</span>
              </div>
            </div>

            <!-- 案件时段选择（展开后显示） -->
            <div v-if="expandedCases.has(caseItem.id)" class="case-periods">
              <div class="period-label">选择文书时段：</div>
              <el-select 
                v-model="caseItem.selectedPeriod" 
                placeholder="请选择时段"
                size="small"
                @change="(period) => selectCasePeriod(caseItem, period)"
              >
                <el-option label="受理阶段" value="filing" />
                <el-option label="侦查阶段" value="investigation" />
                <el-option label="审查起诉" value="prosecution" />
                <el-option label="审判阶段" value="trial" />
                <el-option label="执行阶段" value="execution" />
              </el-select>
            </div>

            <!-- 文书列表（选择时段后显示） -->
            <div v-if="caseItem.showDocuments && caseItem.documents" class="document-list">
              <div
                v-for="doc in caseItem.documents"
                :key="doc.id"
                class="document-item"
                :class="{ active: selectedDocument?.id === doc.id }"
                @click.stop="selectDocument(caseItem, doc)"
              >
                <el-icon><Document /></el-icon>
                <span class="doc-name">{{ doc.name }}</span>
                <el-tag size="small" :type="getDocStatusType(doc.status)">
                  {{ getDocStatusName(doc.status) }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <div v-if="filteredCases.length === 0" class="empty-state">
            <el-icon size="48"><Document /></el-icon>
            <span>暂无案件</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 中间文书内容栏 -->
    <div class="document-content-panel" :class="{ expanded: !showCorrectionPanel }">
      <div class="panel-header">
        <div class="header-left">
          <h3>文书内容</h3>
          <span v-if="selectedDocument" class="doc-title">{{ selectedDocument.name }}</span>
        </div>
        <div class="header-actions">
          <el-button size="small" @click="loadSampleDocument">
            <el-icon><Refresh /></el-icon>
            重置示例
          </el-button>
          <el-button type="primary" size="small" @click="startVerify" :loading="isVerifying">
            <el-icon><MagicStick /></el-icon>
            智能校验
          </el-button>
        </div>
      </div>

      <div class="panel-content">
        <!-- 已选择文书（始终显示） -->
        <div class="document-view">
          <!-- 文书编辑/显示区 -->
          <div class="document-wrapper">
            <!-- 显示模式（带高亮） -->
            <div 
              class="document-display" 
              ref="documentDisplayRef"
              @click="handleDocumentClick"
            >
              <div 
                v-for="(line, lineIndex) in displayLines" 
                :key="lineIndex"
                class="doc-line"
                :class="{ 
                  'has-issue': lineHasIssue(lineIndex + 1),
                  'current-issue': currentHighlightLine === lineIndex + 1
                }"
                :ref="el => setLineRef(el, lineIndex + 1)"
              >
                <span class="line-number">{{ lineIndex + 1 }}</span>
                <span 
                  class="line-content" 
                  v-html="getLineContent(line, lineIndex + 1)"
                ></span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧矫正建议栏 -->
    <div class="correction-panel" :class="{ active: showCorrectionPanel }">
      <div class="panel-header">
        <h3>矫正建议</h3>
        <div class="header-right">
          <el-tag v-if="pendingCorrectionCount > 0" type="warning" size="small">
            {{ pendingCorrectionCount }} 条待处理
          </el-tag>
          <el-button 
            v-if="showCorrectionPanel" 
            link 
            @click="closeCorrectionPanel"
          >
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </div>

      <div v-if="!showCorrectionPanel" class="empty-state">
        <el-icon size="48"><MagicStick /></el-icon>
        <span>点击"智能校验"后显示建议</span>
      </div>

      <div v-else class="panel-content">
        <!-- 统计摘要（按类型分组） -->
        <div class="correction-summary">
          <div class="summary-group">
            <div class="group-title">问题类型</div>
            <div class="group-items">
              <div class="summary-item error" @click="filterCorrections('error')">
                <span class="count">{{ errorCount }}</span>
                <span class="label">错误</span>
              </div>
              <div class="summary-item warning" @click="filterCorrections('warning')">
                <span class="count">{{ warningCount }}</span>
                <span class="label">警告</span>
              </div>
            </div>
          </div>
          <div class="summary-group">
            <div class="group-title">校验维度</div>
            <div class="group-items horizontal">
              <div class="summary-item category" @click="filterByCategory('法条规范')">
                <span class="count">{{ getCategoryCount('法条规范') }}</span>
                <span class="label">法条</span>
              </div>
              <div class="summary-item category" @click="filterByCategory('格式规范')">
                <span class="count">{{ getCategoryCount('格式规范') }}</span>
                <span class="label">格式</span>
              </div>
              <div class="summary-item category" @click="filterByCategory('字段规范')">
                <span class="count">{{ getCategoryCount('字段规范') }}</span>
                <span class="label">字段</span>
              </div>
              <div class="summary-item category conflict" @click="filterByCategory('前后矛盾')">
                <span class="count">{{ getCategoryCount('前后矛盾') }}</span>
                <span class="label">矛盾</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 批量操作 -->
        <div class="batch-actions-bar">
          <el-button size="small" @click="acceptAll" :disabled="pendingCorrectionCount === 0">
            全部接受
          </el-button>
          <el-button size="small" @click="rejectAll" :disabled="pendingCorrectionCount === 0">
            全部忽略
          </el-button>
          <el-button 
            size="small" 
            type="primary" 
            @click="applyAllAccepted"
            :disabled="acceptedCount === 0"
          >
            应用已接受
          </el-button>
        </div>

        <!-- 筛选状态 -->
        <div class="filter-status" v-if="activeFilter || activeCategory">
          <span>
            {{ activeFilter === 'error' ? '筛选：错误' : activeFilter === 'warning' ? '筛选：警告' : '' }}
            {{ activeFilter && activeCategory ? ' | ' : '' }}
            {{ activeCategory ? '维度：' + activeCategory : '' }}
          </span>
          <el-button link size="small" @click="clearFilter">清除筛选</el-button>
        </div>

        <!-- 建议列表 -->
        <div class="correction-list" ref="correctionListRef">
          <div
            v-for="(correction, index) in filteredCorrections"
            :key="index"
            class="correction-item"
            :class="[correction.level, correction.status, { 'is-active': activeCorrectionIndex === index }]"
            :ref="el => setCorrectionRef(el, index)"
            @mouseenter="highlightLine(correction.line)"
            @mouseleave="clearHighlight"
          >
            <!-- 状态标记 -->
            <div class="correction-status-bar" :class="correction.level">
              <span class="status-icon">
                <el-icon v-if="correction.level === 'error'"><CloseBold /></el-icon>
                <el-icon v-else-if="correction.level === 'warning'"><WarnTriangleFilled /></el-icon>
                <el-icon v-else><InfoFilled /></el-icon>
              </span>
              <span class="status-text">
                {{ correction.level === 'error' ? '错误' : correction.level === 'warning' ? '警告' : '提示' }}
              </span>
              <span class="category-badge">{{ correction.category }}</span>
              <el-tag v-if="correction.status === 'accepted'" type="success" size="small">已接受</el-tag>
              <el-tag v-if="correction.status === 'rejected'" type="info" size="small">已忽略</el-tag>
            </div>

            <!-- 位置信息 -->
            <div class="correction-location">
              <span class="location-text">第 {{ correction.line }} 行</span>
              <span v-if="correction.relatedDoc" class="related-doc" @click="showRelatedDoc(correction)">
                <el-icon><Link /></el-icon>
                关联：{{ correction.relatedDoc }}
              </span>
            </div>

            <!-- 问题详情 -->
            <div class="correction-detail">
              <div class="detail-row original">
                <span class="row-label">原文：</span>
                <span class="row-content" v-html="highlightOriginal(correction.original)"></span>
              </div>
              <div class="detail-row suggestion">
                <span class="row-label">建议：</span>
                <span class="row-content" v-html="highlightSuggestion(correction.suggestion)"></span>
              </div>
              <div class="detail-row reason">
                <span class="row-label">依据：</span>
                <span class="row-content">{{ correction.reason }}</span>
              </div>
              <div v-if="correction.conflictInfo" class="conflict-info">
                <el-icon><Warning /></el-icon>
                <span>与"{{ correction.conflictInfo.doc }}"}}第{{ correction.conflictInfo.line }}行内容冲突</span>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="correction-actions">
              <el-button 
                size="small" 
                type="primary" 
                @click="acceptCorrection(index)"
                :disabled="correction.status !== null"
              >
                <el-icon><Check /></el-icon>
                接受
              </el-button>
              <el-button 
                size="small" 
                @click="rejectCorrection(index)"
                :disabled="correction.status !== null"
              >
                <el-icon><Close /></el-icon>
                拒绝
              </el-button>
              <el-button 
                size="small" 
                text 
                @click="scrollToLocation(index)"
                class="location-btn"
              >
                <el-icon><Position /></el-icon>
                定位
              </el-button>
            </div>
          </div>

          <div v-if="filteredCorrections.length === 0" class="empty-state success">
            <el-icon size="48"><CircleCheck /></el-icon>
            <span v-if="corrections.length === 0">文书检查通过！</span>
            <span v-else>没有匹配的问题</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 关联文书弹窗 -->
    <el-dialog
      v-model="showRelatedDialog"
      :title="'文书矛盾对比'"
      width="1000px"
      class="conflict-dialog"
    >
      <div v-if="relatedDocInfo" class="conflict-comparison">
        <!-- 矛盾摘要 -->
        <div class="conflict-summary">
          <el-alert
            :title="'矛盾类型：' + relatedDocInfo.conflictType"
            type="warning"
            :closable="false"
            show-icon
          />
          <div class="conflict-detail">
            <span class="conflict-label">矛盾描述：</span>
            <span class="conflict-text">{{ relatedDocInfo.conflictDescription }}</span>
          </div>
        </div>

        <!-- 左右对比 -->
        <div class="comparison-container">
          <!-- 左侧：当前文书 -->
          <div class="comparison-panel current-doc">
            <div class="panel-header">
              <el-icon><Document /></el-icon>
              <span>{{ relatedDocInfo.currentDocName || '起诉书' }}</span>
              <el-tag size="small" type="primary">当前文书</el-tag>
            </div>
            <div class="panel-content">
              <div class="doc-section">
                <div class="section-label">第 {{ relatedDocInfo.currentLine }} 行内容：</div>
                <div class="section-content" v-html="relatedDocInfo.currentContent"></div>
              </div>
            </div>
          </div>

          <!-- 中间冲突标记 -->
          <div class="conflict-marker">
            <div class="marker-line"></div>
            <div class="marker-icon">
              <el-icon><WarnTriangleFilled /></el-icon>
            </div>
            <div class="marker-line"></div>
          </div>

          <!-- 右侧：关联文书 -->
          <div class="comparison-panel related-doc">
            <div class="panel-header">
              <el-icon><Document /></el-icon>
              <span>{{ relatedDocInfo.relatedDocName }}</span>
              <el-tag size="small" type="info">关联文书</el-tag>
            </div>
            <div class="panel-content">
              <div class="doc-section">
                <div class="section-label">第 {{ relatedDocInfo.relatedLine }} 行内容：</div>
                <div class="section-content" v-html="relatedDocInfo.relatedContent"></div>
              </div>
              <div class="doc-meta">
                <span>文书来源：{{ relatedDocInfo.relatedDocName }}</span>
                <span>阶段：{{ relatedDocInfo.relatedStage }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Document,
  Search,
  Fold,
  Expand,
  Close,
  Check,
  CloseBold,
  WarnTriangleFilled,
  CircleCheck,
  MagicStick,
  Position,
  ArrowRight,
  Loading,
  Refresh,
  Link,
  InfoFilled,
  Warning
} from '@element-plus/icons-vue'

// ========== 状态定义 ==========

// 面板折叠状态
const casePanelCollapsed = ref(false)
const showCorrectionPanel = ref(false)

// 案件相关
const caseSearchKeyword = ref('')
const caseStageFilter = ref('')

// ========== 示例文书内容（包含多种问题类型） ==========
const sampleProsecutionContent = `起诉书

被告人张某某，男，1985年3月15日生，汉族，初中文化，某某省某某市人，住某某市某某区某某路某某号。因涉嫌盗窃罪，于2026年1月10日被刑事拘留，同年1月17日被逮捕。

本案由某某市公安局侦查终结，以被告人张某某涉嫌盗窃罪，向本院移送审查起诉。本院受理后，已依法告知被告人有权委托辩护人，并依法讯问了被告人，审查了全部案件材料。

经依法审查查明：

2025年12月25日凌晨2时许，被告人张某某在某某市某某区某某商场内，趁商场无人之机，采用撬锁手段进入商场，窃得现金人民币15000余元及香烟等物品若干。赃物已部分追回。

被告人曾于2024年8月因故意伤害罪被判有期徒刑一年，缓刑一年。

上述事实，有被害人陈述、证人证言、现场勘查笔录、鉴定意见等证据证实，被告人亦供认不讳。

综上所述，被告人张某某无视国法，以非法占有为目的，秘密窃取公私财物，数额较大，其行为已触犯《中华人民共和国刑法》第二百六十四条之规定，犯罪事实清楚，证据确实、充分，应当以盗窃罪追究其刑事责任。

根据《中华人民共和国刑事诉讼法》第一百七十六条第一款之规定，提起公诉，请依法判处。

此致

某某市人民检察院

检察员：李某某
2026年2月28日

附注：
1、证据目录一份
2、证人名单一份
3、主要证据复印件一份`

// ========== 案件时间线上的其他文书（用于矛盾检测） ==========
const caseTimelineDocs = {
  investigationReport: {
    id: 'investigation',
    name: '侦查报告',
    stage: '侦查阶段',
    content: `侦查报告

案件编号：〔2026〕K001号

一、案件基本情况
2025年12月25日凌晨2时许，在某某市某某区某某商场内发生一起盗窃案。报案人王某某于当日凌晨3时许报警。

二、侦查经过
公安机关于2025年12月26日立案侦查，同年12月27日对现场进行勘查，于2026年1月5日将犯罪嫌疑人张某某抓获归案。

三、查明事实
经查，被告人张某某于2025年12月25日凌晨2时许，在某某商场内盗取现金12000余元及香烟等物品。

四、涉案金额
涉案金额共计15000余元。`
  },
  prosecutionOpinion: {
    id: 'opinion',
    name: '起诉意见书',
    stage: '审查起诉阶段',
    content: `起诉意见书

被告人张某某，男，1985年3月15日出生，身份证号：110101198503151234。

本案由某某市公安局侦查终结，以被告人张某某涉嫌盗窃罪，于2026年1月20日移送本院审查起诉。

经依法侦查终结认定：
2025年12月25日凌晨，被告人张某某在某某商场内窃取现金共计人民币15000余元。

上述事实清楚，证据确实充分。
根据《中华人民共和国刑法》第二百六十四条，建议提起公诉。`
  }
}

// ========== 案件数据 ==========
const cases = ref([
  { 
    id: 1, 
    caseName: '张某某盗窃案', 
    caseNo: '〔2026〕J001号', 
    stage: 'prosecution', 
    createTime: '2026-03-15', 
    documentCount: 4,
    selectedPeriod: 'prosecution',
    showDocuments: true,
    documents: [
      { id: 101, name: '起诉书', type: 'prosecution', status: 'draft', content: sampleProsecutionContent },
      { id: 102, name: '补充侦查报告', type: 'report', status: 'pending', content: '' },
      { id: 103, name: '量刑建议书', type: 'suggestion', status: 'draft', content: '' },
      { id: 104, name: '羁押必要性审查', type: 'review', status: 'draft', content: '' }
    ]
  },
  { 
    id: 2, 
    caseName: '李某某诈骗案', 
    caseNo: '〔2026〕J002号', 
    stage: 'trial', 
    createTime: '2026-03-10', 
    documentCount: 3,
    selectedPeriod: '',
    showDocuments: false,
    documents: [
      { id: 201, name: '起诉书', type: 'prosecution', status: 'approved', content: '' },
      { id: 202, name: '出庭笔录', type: 'record', status: 'draft', content: '' },
      { id: 203, name: '判决书', type: 'judgment', status: 'pending', content: '' }
    ]
  },
  { 
    id: 3, 
    caseName: '王某某故意伤害案', 
    caseNo: '〔2026〕J003号', 
    stage: 'investigation', 
    createTime: '2026-04-01', 
    documentCount: 2,
    selectedPeriod: '',
    showDocuments: false,
    documents: [
      { id: 301, name: '起诉意见书', type: 'prosecution', status: 'draft', content: '' },
      { id: 302, name: '伤情鉴定报告', type: 'report', status: 'approved', content: '' }
    ]
  }
])

const selectedCase = ref(cases.value[0])
const expandedCases = ref(new Set([1]))

// 文书相关
const documentType = ref('prosecution')
const documentContent = ref('')
const selectedDocument = ref({
  id: 101,
  name: '起诉书',
  type: 'prosecution',
  status: 'draft',
  caseId: 1,
  caseName: '张某某盗窃案',
  content: sampleProsecutionContent
})

// 初始化
documentContent.value = sampleProsecutionContent

// 矫正建议相关
const corrections = ref([])
const correctionListRef = ref(null)
const correctionRefs = ref({})
const lineRefs = ref({})
const isVerifying = ref(false)
const activeFilter = ref('')
const activeCategory = ref('')
const activeCorrectionIndex = ref(-1)
const currentHighlightLine = ref(-1)

// 关联文书弹窗
const showRelatedDialog = ref(false)
const relatedDocInfo = ref(null)

// ========== 计算属性 ==========

const filteredCases = computed(() => {
  return cases.value.filter(c => {
    const matchKeyword = !caseSearchKeyword.value || 
      c.caseName.includes(caseSearchKeyword.value) || 
      c.caseNo.includes(caseSearchKeyword.value)
    const matchStage = !caseStageFilter.value || c.stage === caseStageFilter.value
    return matchKeyword && matchStage
  })
})

const displayLines = computed(() => {
  if (!documentContent.value) return []
  return documentContent.value.split('\n')
})

const errorCount = computed(() => corrections.value.filter(c => c.level === 'error' && !c.status).length)
const warningCount = computed(() => corrections.value.filter(c => c.level === 'warning' && !c.status).length)
const passedCount = computed(() => corrections.value.filter(c => c.status === 'accepted').length)
const pendingCorrectionCount = computed(() => corrections.value.filter(c => !c.status).length)
const acceptedCount = computed(() => corrections.value.filter(c => c.status === 'accepted').length)

const filteredCorrections = computed(() => {
  let result = corrections.value
  if (activeFilter.value) {
    result = result.filter(c => c.level === activeFilter.value)
  }
  if (activeCategory.value) {
    result = result.filter(c => c.category === activeCategory.value)
  }
  return result
})

// ========== 方法 ==========

function getStageTagType(stage) {
  const map = {
    filing: '',
    investigation: 'warning',
    prosecution: 'primary',
    trial: 'success',
    execution: 'info'
  }
  return map[stage] || ''
}

function getStageName(stage) {
  const map = {
    filing: '立案',
    investigation: '侦查',
    prosecution: '审查起诉',
    trial: '审判',
    execution: '执行'
  }
  return map[stage] || stage
}

function getDocStatusType(status) {
  const map = {
    draft: 'info',
    pending: 'warning',
    approved: 'success'
  }
  return map[status] || ''
}

function getDocStatusName(status) {
  const map = {
    draft: '草稿',
    pending: '待审',
    approved: '已审'
  }
  return map[status] || status
}

function getCategoryCount(category) {
  return corrections.value.filter(c => c.category === category && !c.status).length
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(5, 10).replace('-', '/')
}

function toggleCaseExpand(caseItem) {
  if (expandedCases.value.has(caseItem.id)) {
    expandedCases.value.delete(caseItem.id)
  } else {
    expandedCases.value.add(caseItem.id)
    if (!caseItem.selectedPeriod) {
      caseItem.selectedPeriod = caseItem.stage
    }
  }
  expandedCases.value = new Set(expandedCases.value)
}

function selectCasePeriod(caseItem, period) {
  caseItem.showDocuments = true
  selectedCase.value = caseItem
}

function selectDocument(caseItem, doc) {
  selectedCase.value = caseItem
  selectedDocument.value = { ...doc, caseId: caseItem.id, caseName: caseItem.caseName }
  documentContent.value = doc.content || ''
  corrections.value = []
  showCorrectionPanel.value = false
  activeFilter.value = ''
  activeCategory.value = ''
}

function loadSampleDocument() {
  documentContent.value = sampleProsecutionContent
  corrections.value = []
  showCorrectionPanel.value = false
  activeFilter.value = ''
  activeCategory.value = ''
  ElMessage.success('已重置为示例起诉书')
}

async function startVerify() {
  if (!documentContent.value.trim()) {
    ElMessage.warning('请输入文书内容')
    return
  }

  isVerifying.value = true
  corrections.value = []
  showCorrectionPanel.value = true
  activeFilter.value = ''
  activeCategory.value = ''
  activeCorrectionIndex.value = -1

  // 模拟智能校验过程
  await new Promise(resolve => setTimeout(resolve, 2000))

  const results = []
  const lines = documentContent.value.split('\n')

  // ========== 1. 法条规范校验 ==========
  // 1.1 检测不准确的法条引用
  if (documentContent.value.includes('第二百六十四条')) {
    const lineIdx = lines.findIndex(l => l.includes('第二百六十四条'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '法条规范',
      line: lineIdx + 1,
      original: '《中华人民共和国刑法》第二百六十四条',
      suggestion: '《中华人民共和国刑法》第二百六十四条第一款',
      reason: '根据《刑法修正案（十二）》，盗窃罪法条引用应注明具体款次',
      status: null
    })
  }

  // 1.2 检测错误的程序法引用
  if (documentContent.value.includes('第一百七十六条第一款')) {
    const lineIdx = lines.findIndex(l => l.includes('第一百七十六条第一款'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'error',
      category: '法条规范',
      line: lineIdx + 1,
      original: '《中华人民共和国刑事诉讼法》第一百七十六条第一款',
      suggestion: '《中华人民共和国刑事诉讼法》第一百七十六条第一款第（一）项',
      reason: '提起公诉的程序法依据应引用至具体项，以便援引具体法律依据',
      status: null
    })
  }

  // 1.3 检测缺失的法条引用
  if (documentContent.value.includes('应当以盗窃罪追究其刑事责任') && 
      !documentContent.value.includes('《刑法》第六十五条')) {
    const lineIdx = lines.findIndex(l => l.includes('应当以盗窃罪追究其刑事责任'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '法条规范',
      line: lineIdx + 1,
      original: '应当以盗窃罪追究其刑事责任',
      suggestion: '应当以盗窃罪追究其刑事责任。被告人曾于2024年8月因故意伤害罪被判有期徒刑一年，缓刑一年期满。根据《中华人民共和国刑法》第六十五条之规定，系累犯，应当从重处罚。',
      reason: '起诉书遗漏了累犯从重处罚的情节，建议补充完善',
      status: null
    })
  }

  // ========== 2. 格式规范校验 ==========
  // 2.1 金额格式不规范
  if (documentContent.value.includes('00余元')) {
    const lineIdx = lines.findIndex(l => l.includes('00余元'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '格式规范',
      line: lineIdx + 1,
      original: '15000余元',
      suggestion: '15,000余元（或：人民币一万五千元余）',
      reason: '金额表述不规范，应使用标准数字格式或汉字大写形式',
      status: null
    })
  }

  // 2.2 时间格式不规范（使用"同年"）
  if (documentContent.value.includes('同年1月')) {
    const lineIdx = lines.findIndex(l => l.includes('同年1月'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '格式规范',
      line: lineIdx + 1,
      original: '同年1月17日',
      suggestion: '2026年1月17日',
      reason: '时间应使用完整年份，避免产生歧义',
      status: null
    })
  }

  // 2.3 证据列举格式不规范
  if (documentContent.value.includes('被害人陈述、证人证言、现场勘查笔录、鉴定意见等证据')) {
    const lineIdx = lines.findIndex(l => l.includes('被害人陈述、证人证言'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '格式规范',
      line: lineIdx + 1,
      original: '被害人陈述、证人证言、现场勘查笔录、鉴定意见等证据证实',
      suggestion: '被害人王某某陈述、证人李某某证言、现场勘查笔录、涉案财物价格鉴定意见等证据证实',
      reason: '证据列举应列明具体证据名称和证据来源，避免"等"字概括',
      status: null
    })
  }

  // ========== 3. 字段规范校验 ==========
  // 3.1 法律用语不规范
  if (documentContent.value.includes('窃得')) {
    const lineIdx = lines.findIndex(l => l.includes('窃得'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'error',
      category: '字段规范',
      line: lineIdx + 1,
      original: '窃得现金人民币15000余元',
      suggestion: '盗取现金人民币15,000余元',
      reason: '"窃得"应为"盗取"，法律文书中应使用规范用语',
      status: null
    })
  }

  // 3.2 口语化表述
  if (documentContent.value.includes('趁商场无人之机')) {
    const lineIdx = lines.findIndex(l => l.includes('趁商场无人之机'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '字段规范',
      line: lineIdx + 1,
      original: '趁商场无人之机',
      suggestion: '趁工作人员不备之机',
      reason: '表述口语化，应使用更加规范的法律用语',
      status: null
    })
  }

  // 3.3 用语不准确
  if (documentContent.value.includes('供认不讳')) {
    const lineIdx = lines.findIndex(l => l.includes('供认不讳'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '字段规范',
      line: lineIdx + 1,
      original: '被告人亦供认不讳',
      suggestion: '被告人均供认属实',
      reason: '"供认不讳"表述不够准确，应为"供认属实"',
      status: null
    })
  }

  // 3.4 缺少必备要素
  if (documentContent.value.includes('住某某市某某区某某路某某号') && 
      !documentContent.value.includes('职业')) {
    const lineIdx = lines.findIndex(l => l.includes('住某某市某某区某某路某某号'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '字段规范',
      line: lineIdx + 1,
      original: '住某某市某某区某某路某某号',
      suggestion: '住某某市某某区某某路某某号，职业：无业',
      reason: '自然人基本情况应包含职业信息',
      status: null
    })
  }

  // ========== 4. 前后矛盾检测 ==========
  // 4.1 涉案金额矛盾（起诉书15000，侦查报告12000）
  if (documentContent.value.includes('15000余元')) {
    const lineIdx = lines.findIndex(l => l.includes('15000余元'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'error',
      category: '前后矛盾',
      line: lineIdx + 1,
      original: '窃得现金人民币15000余元',
      suggestion: '窃得现金人民币12000余元',
      reason: '与"侦查报告"中的涉案金额不一致，侦查报告记载为12000余元，请核实',
      relatedDoc: '侦查报告',
      conflictInfo: {
        doc: '侦查报告',
        line: 15,
        content: '被告人张某某于2025年12月25日凌晨2时许，在某某商场内盗取现金共计人民币12000余元。'
      },
      status: null
    })
  }

  // 4.2 时间矛盾
  const arrestDateMatch = documentContent.value.match(/(\d{4})年\d月\d日.*?逮捕/)
  if (arrestDateMatch) {
    const prosecutionYear = arrestDateMatch[1]
    const investigationContent = caseTimelineDocs.investigationReport.content
    const investigationDateMatch = investigationContent.match(/(\d{4})年\d月\d日.*?抓获/)
    
    if (investigationDateMatch) {
      // 检查日期逻辑
      const reportLine = lines.findIndex(l => l.includes('被逮捕'))
      results.push({
        id: Date.now() + Math.random(),
        level: 'warning',
        category: '前后矛盾',
        line: reportLine + 1,
        original: '同年1月17日被逮捕',
        suggestion: '2026年1月15日被逮捕',
        reason: '根据"起诉意见书"，被告人在侦查期间认罪认罚，建议核实逮捕日期的准确性',
        relatedDoc: '起诉意见书',
        conflictInfo: {
          doc: '起诉意见书',
          line: 3,
          content: '于2026年1月5日将犯罪嫌疑人张某某抓获归案，同月15日经检察院批准逮捕。'
        },
        status: null
      })
    }
  }

  // 4.3 被告人前科矛盾
  if (documentContent.value.includes('曾于2024年8月因故意伤害罪')) {
    const opinionContent = caseTimelineDocs.prosecutionOpinion.content
    if (opinionContent.includes('前科')) {
      const lineIdx = lines.findIndex(l => l.includes('曾于2024年8月因故意伤害罪'))
      results.push({
        id: Date.now() + Math.random(),
        level: 'warning',
        category: '前后矛盾',
        line: lineIdx + 1,
        original: '被告人曾于2024年8月因故意伤害罪被判有期徒刑一年，缓刑一年',
        suggestion: '被告人曾于2023年8月因故意伤害罪被判有期徒刑一年，缓刑一年（缓刑期至2024年8月届满）',
        reason: '与起诉意见书记载的被告人前科信息存在时间差异，请核实后统一',
        relatedDoc: '起诉意见书',
        conflictInfo: {
          doc: '起诉意见书',
          line: 6,
          content: '被告人张某某，男，1985年3月15日出生。被告人曾于2023年8月因故意伤害罪被判有期徒刑一年，缓刑一年。'
        },
        status: null
      })
    }
  }

  // 4.4 法律适用矛盾
  if (documentContent.value.includes('第二百六十四条之规定') && 
      documentContent.value.includes('累犯')) {
    const lineIdx = lines.findIndex(l => l.includes('犯罪事实清楚'))
    results.push({
      id: Date.now() + Math.random(),
      level: 'warning',
      category: '前后矛盾',
      line: lineIdx + 1,
      original: '犯罪事实清楚，证据确实、充分',
      suggestion: '犯罪事实清楚，证据确实、充分，构成累犯',
      reason: '起诉书认定了累犯情节，但未在结论中明确表述，建议补充完善',
      relatedDoc: '量刑建议书（建议）',
      status: null
    })
  }

  // 按行号排序
  results.sort((a, b) => a.line - b.line)
  
  corrections.value = results
  isVerifying.value = false

  if (results.length === 0) {
    ElMessage.success('文书校验通过！')
  } else {
    ElMessage.warning(`发现 ${results.length} 处问题，请查看并处理`)
  }
}

function onContentChange() {
  corrections.value = []
  showCorrectionPanel.value = false
  activeFilter.value = ''
  activeCategory.value = ''
}

function lineHasIssue(lineNumber) {
  return corrections.value.some(c => c.line === lineNumber && !c.status)
}

function getLineContent(line, lineNumber) {
  if (!line) return ''
  
  const lineCorrections = corrections.value.filter(c => c.line === lineNumber)
  
  if (lineCorrections.length === 0) {
    return escapeHtml(line)
  }
  
  let result = line
  const sortedCorrections = [...lineCorrections].sort((a, b) => b.original.length - a.original.length)
  
  sortedCorrections.forEach(correction => {
    const escapedOriginal = escapeHtml(correction.original)
    const escapedSuggestion = escapeHtml(correction.suggestion)
    
    if (correction.status === 'accepted') {
      result = result.replace(
        correction.original, 
        `<span class="corrected-text" data-correction-id="${correction.id}">${escapedSuggestion}</span>`
      )
    } else if (correction.status === 'rejected') {
      result = result.replace(
        correction.original,
        `<span class="rejected-text">${escapedOriginal}</span>`
      )
    } else {
      const className = correction.level === 'error' ? 'issue-text error' : 'issue-text warning'
      const categoryIcon = correction.category === '前后矛盾' ? '🔗' : ''
      result = result.replace(
        correction.original,
        `<span class="${className}" data-correction-id="${correction.id}" data-line="${lineNumber}">${escapedOriginal}${categoryIcon}</span>`
      )
    }
  })
  
  return result
}

function escapeHtml(text) {
  if (!text) return ''
  const div = document.createElement('div')
  div.textContent = text
  return div.innerHTML
}

function handleDocumentClick(event) {
  const target = event.target.closest('.issue-text')
  if (target) {
    const lineNumber = parseInt(target.dataset.line)
    if (lineNumber) {
      const correctionIndex = corrections.value.findIndex(c => c.line === lineNumber && !c.status)
      if (correctionIndex !== -1) {
        scrollCorrectionToView(correctionIndex)
        activeCorrectionIndex.value = correctionIndex
      }
    }
  }
}

function setCorrectionRef(el, index) {
  if (el) {
    correctionRefs.value[index] = el
  }
}

function setLineRef(el, lineNumber) {
  if (el) {
    lineRefs.value[lineNumber] = el
  }
}

function scrollToLocation(index) {
  const correction = filteredCorrections.value[index]
  if (!correction) return
  
  nextTick(() => {
    const el = correctionRefs.value[index]
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' })
      activeCorrectionIndex.value = index
    }
  })
  
  nextTick(() => {
    const el = lineRefs.value[correction.line]
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' })
      el.classList.add('flash-highlight')
      setTimeout(() => {
        el.classList.remove('flash-highlight')
      }, 1500)
    }
  })
  
  ElMessage.info(`已定位到第 ${correction.line} 行`)
}

function scrollCorrectionToView(index) {
  nextTick(() => {
    const el = correctionRefs.value[index]
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' })
    }
  })
}

function highlightLine(lineNumber) {
  currentHighlightLine.value = lineNumber
}

function clearHighlight() {
  currentHighlightLine.value = -1
}

function filterCorrections(type) {
  activeFilter.value = activeFilter.value === type ? '' : type
  activeCategory.value = ''
}

function filterByCategory(category) {
  activeCategory.value = activeCategory.value === category ? '' : category
  activeFilter.value = ''
}

function clearFilter() {
  activeFilter.value = ''
  activeCategory.value = ''
}

function closeCorrectionPanel() {
  showCorrectionPanel.value = false
  activeFilter.value = ''
  activeCategory.value = ''
}

function acceptCorrection(index) {
  const correction = filteredCorrections.value[index]
  const originalIndex = corrections.value.findIndex(c => c.id === correction.id)
  if (originalIndex !== -1) {
    corrections.value[originalIndex].status = 'accepted'
    ElMessage.success('已接受此修正建议')
  }
}

function rejectCorrection(index) {
  const correction = filteredCorrections.value[index]
  const originalIndex = corrections.value.findIndex(c => c.id === correction.id)
  if (originalIndex !== -1) {
    corrections.value[originalIndex].status = 'rejected'
    ElMessage.info('已拒绝此修正建议')
  }
}

function acceptAll() {
  corrections.value.forEach(c => {
    if (!c.status) c.status = 'accepted'
  })
  ElMessage.success('已接受全部修正建议')
}

function rejectAll() {
  corrections.value.forEach(c => {
    if (!c.status) c.status = 'rejected'
  })
  ElMessage.info('已拒绝全部修正建议')
}

function applyAllAccepted() {
  const accepted = corrections.value.filter(c => c.status === 'accepted')
  if (accepted.length === 0) {
    ElMessage.warning('没有已接受的修正')
    return
  }
  
  let content = documentContent.value
  const sortedAccepted = [...accepted].sort((a, b) => b.original.length - a.original.length)
  
  sortedAccepted.forEach(correction => {
    const regex = new RegExp(escapeRegExp(correction.original), 'g')
    content = content.replace(regex, correction.suggestion)
  })
  
  documentContent.value = content
  corrections.value = []
  showCorrectionPanel.value = false
  ElMessage.success(`已应用 ${accepted.length} 处修正`)
}

function escapeRegExp(string) {
  return string.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

function highlightOriginal(text) {
  if (!text) return ''
  return `<span class="highlight-original">${escapeHtml(text)}</span>`
}

function highlightSuggestion(text) {
  if (!text) return ''
  return `<span class="highlight-suggestion">${escapeHtml(text)}</span>`
}

function showRelatedDoc(correction) {
  if (correction.conflictInfo) {
    // 构建冲突对比信息
    relatedDocInfo.value = {
      conflictType: getConflictTypeName(correction.category),
      conflictDescription: correction.reason,
      currentDocName: '起诉书',
      currentLine: correction.line,
      currentContent: `<span class="conflict-highlight">${escapeHtml(correction.original)}</span>`,
      relatedDocName: correction.conflictInfo.doc,
      relatedStage: correction.relatedDoc === '侦查报告' ? '侦查阶段' :
                    correction.relatedDoc === '起诉意见书' ? '审查起诉阶段' : '其他阶段',
      relatedLine: correction.conflictInfo.line,
      relatedContent: `<span class="conflict-highlight">${escapeHtml(correction.conflictInfo.content)}</span>`
    }
    showRelatedDialog.value = true
  }
}

function getConflictTypeName(category) {
  const map = {
    '前后矛盾': '文书内容冲突',
    '法条规范': '法律依据问题',
    '格式规范': '格式不统一',
    '字段规范': '信息填写问题'
  }
  return map[category] || category
}
</script>

<style scoped>
.document-verify-v2-container {
  display: flex;
  height: calc(100vh - 84px);
  background: #f5f7fa;
  overflow: hidden;
}

/* ========== 通用面板样式 ========== */
.case-list-panel,
.document-content-panel,
.correction-panel {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-right: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  background: #fff;
  flex-shrink: 0;
}

.panel-header .header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.panel-header .header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.panel-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 200px;
  color: #909399;
  gap: 12px;
}

.empty-state.success {
  color: #67c23a;
}

/* ========== 左侧案件列表栏 ========== */
.case-list-panel {
  width: 320px;
  flex-shrink: 0;
}

.case-list-panel.collapsed {
  width: 60px;
}

.case-list-panel.collapsed .panel-header h3,
.case-list-panel.collapsed .filter-section,
.case-list-panel.collapsed .case-list {
  display: none;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.case-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.case-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.2s;
}

.case-item:hover {
  border-color: #c0c4cc;
}

.case-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.case-info {
  padding: 12px;
  cursor: pointer;
}

.case-main {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.expand-icon {
  margin-top: 2px;
  transition: transform 0.2s;
  color: #909399;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

.case-header {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.case-name {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.case-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  padding-left: 20px;
}

.case-periods {
  padding: 8px 12px 12px;
  background: #f5f7fa;
  border-top: 1px dashed #ebeef5;
}

.period-label {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
}

.document-list {
  border-top: 1px dashed #ebeef5;
  padding: 8px 0;
  background: #fafafa;
}

.document-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.document-item:hover {
  background: #ecf5ff;
}

.document-item.active {
  background: #409eff;
  color: #fff;
}

.document-item.active .el-tag {
  margin-left: auto;
}

.doc-name {
  font-size: 13px;
  flex: 1;
}

/* ========== 中间文书内容栏 ========== */
.document-content-panel {
  flex: 1;
  min-width: 0;
}

.document-content-panel.expanded {
  border-right: 1px solid #ebeef5;
}

.doc-title {
  font-size: 13px;
  color: #909399;
  font-weight: normal;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.document-wrapper {
  position: relative;
}

.document-display {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  font-family: 'SimSun', '宋体', serif;
  font-size: 15px;
  line-height: 1.8;
  overflow-y: auto;
  max-height: calc(100vh - 160px);
}

.doc-line {
  display: flex;
  padding: 2px 16px 2px 0;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
}

.doc-line:hover {
  background: #fafafa;
}

.doc-line.has-issue {
  background: #fffbf0;
}

.doc-line.current-issue {
  background: #e6f7ff;
  outline: 2px solid #1890ff;
  outline-offset: -2px;
}

.doc-line.flash-highlight {
  animation: flash 0.5s ease-in-out 3;
}

@keyframes flash {
  0%, 100% { background: #fff9c4; }
  50% { background: #fff59d; }
}

.line-number {
  width: 50px;
  text-align: right;
  padding-right: 12px;
  color: #c0c4cc;
  user-select: none;
  flex-shrink: 0;
  border-right: 1px solid #ebeef5;
  margin-right: 12px;
}

.line-content {
  flex: 1;
  white-space: pre-wrap;
  word-break: break-all;
}

.line-content :deep(.issue-text) {
  background: #fef0f0;
  color: #f56c6c;
  padding: 1px 2px;
  border-radius: 2px;
  cursor: pointer;
  text-decoration: underline;
  text-decoration-style: wavy;
  text-decoration-color: #f56c6c;
}

.line-content :deep(.issue-text.warning) {
  background: #fdf6ec;
  color: #e6a23c;
  text-decoration-color: #e6a23c;
}

.line-content :deep(.corrected-text) {
  background: #f0f9eb;
  color: #67c23a;
  padding: 1px 2px;
  border-radius: 2px;
}

.line-content :deep(.rejected-text) {
  color: #c0c4cc;
}

/* ========== 右侧矫正建议栏 ========== */
.correction-panel {
  width: 0;
  overflow: hidden;
  border-right: none;
}

.correction-panel.active {
  width: 480px;
  border-right: 1px solid #ebeef5;
}

.correction-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.summary-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.group-title {
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

.group-items {
  display: flex;
  justify-content: space-around;
}

.group-items.horizontal {
  display: flex;
  justify-content: space-between;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.2s;
}

.summary-item:hover {
  background: rgba(0, 0, 0, 0.05);
}

.summary-item .count {
  font-size: 24px;
  font-weight: bold;
}

.summary-item .label {
  font-size: 12px;
  color: #909399;
}

.summary-item.error .count { color: #f56c6c; }
.summary-item.warning .count { color: #e6a23c; }
.summary-item.success .count { color: #67c23a; }

.summary-item.category {
  flex: 1;
  padding: 6px 8px;
}

.summary-item.category .count {
  font-size: 18px;
}

.summary-item.category .label {
  font-size: 11px;
}

.summary-item.category.conflict .count {
  color: #9c27b0;
}

.batch-actions-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.filter-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #409eff;
}

.correction-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.correction-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.2s;
  cursor: default;
}

.correction-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.correction-item.is-active {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.correction-item.error { border-left: 4px solid #f56c6c; }
.correction-item.warning { border-left: 4px solid #e6a23c; }
.correction-item.accepted { opacity: 0.7; background: #f0f9eb; }
.correction-item.rejected { opacity: 0.5; background: #f5f7fa; }

.correction-status-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 12px;
  font-weight: 600;
  flex-wrap: wrap;
}

.correction-status-bar.error { color: #f56c6c; }
.correction-status-bar.warning { color: #e6a23c; }

.category-badge {
  background: #f0f2f5;
  color: #606266;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  margin-left: auto;
}

.correction-location {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.location-text {
  font-size: 12px;
  color: #606266;
}

.related-doc {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #409eff;
  cursor: pointer;
}

.related-doc:hover {
  text-decoration: underline;
}

.correction-detail {
  margin-bottom: 10px;
}

.detail-row {
  display: flex;
  margin-bottom: 6px;
  font-size: 13px;
  line-height: 1.5;
}

.row-label {
  color: #909399;
  flex-shrink: 0;
  width: 45px;
}

.row-content {
  flex: 1;
  color: #303133;
}

.detail-row.original :deep(.highlight-original) {
  color: #f56c6c;
  text-decoration: line-through;
}

.detail-row.suggestion :deep(.highlight-suggestion) {
  color: #67c23a;
  font-weight: 500;
}

.detail-row.reason {
  font-size: 12px;
  color: #909399;
}

.conflict-info {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 8px;
  padding: 8px;
  background: #fdf6f6;
  border-radius: 4px;
  font-size: 12px;
  color: #9c27b0;
}

.conflict-info .el-icon {
  margin-top: 2px;
}

.correction-actions {
  display: flex;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px dashed #ebeef5;
}

.location-btn {
  margin-left: auto;
}

/* ========== 关联文书对比弹窗 ========== */
:deep(.conflict-dialog) {
  --el-dialog-border-radius: 12px;
}

.conflict-comparison {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.conflict-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.conflict-detail {
  display: flex;
  gap: 8px;
  font-size: 14px;
}

.conflict-label {
  color: #606266;
  flex-shrink: 0;
}

.conflict-text {
  color: #303133;
}

.comparison-container {
  display: flex;
  gap: 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  min-height: 280px;
}

.comparison-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.comparison-panel.current-doc {
  border-right: none;
}

.comparison-panel .panel-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #ecf5ff;
  border-bottom: 1px solid #dcdfe6;
  font-weight: 600;
  font-size: 14px;
}

.comparison-panel.current-doc .panel-header {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
}

.comparison-panel .panel-content {
  flex: 1;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.doc-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.section-label {
  font-size: 12px;
  color: #909399;
}

.section-content {
  font-family: 'SimSun', 'SimSun', '宋体', serif;
  font-size: 14px;
  line-height: 1.8;
  padding: 12px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #ebeef5;
  white-space: pre-wrap;
}

.section-content :deep(.conflict-highlight) {
  background: #fef0f0;
  color: #f56c6c;
  padding: 2px 4px;
  border-radius: 3px;
  font-weight: 600;
  border-bottom: 2px solid #f56c6c;
}

.doc-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  padding-top: 8px;
  border-top: 1px dashed #ebeef5;
  margin-top: auto;
}

/* 中间冲突标记 */
.conflict-marker {
  width: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fffbf0;
  border-left: 1px dashed #e6a23c;
  border-right: 1px dashed #e6a23c;
  position: relative;
}

.marker-line {
  width: 2px;
  flex: 1;
  background: linear-gradient(to bottom, transparent, #e6a23c, transparent);
}

.marker-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e6a23c;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.4);
  position: relative;
}

.marker-icon::before {
  content: '冲突';
  position: absolute;
  font-size: 10px;
  font-weight: 600;
  white-space: nowrap;
}
</style>
