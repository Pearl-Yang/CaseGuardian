<template>
  <div class="card-fill-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="header-info">
          <span class="case-no">{{ caseData.caseNo }}</span>
          <span class="case-name">案卡回填确认</span>
        </div>
      </div>
      <div class="header-right">
        <el-tag :type="fillStatusTagType" effect="dark">
          {{ fillStatusText }}
        </el-tag>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-container">
      <div class="stats-row">
        <div class="stat-card">
          <div class="stat-icon total">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ totalCards }}</span>
            <span class="stat-label">总案卡项</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon success">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ autoFillCount }}</span>
            <span class="stat-label">已自动回填</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon warning">
            <el-icon><Edit /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ manualFillCount }}</span>
            <span class="stat-label">待人工填</span>
          </div>
        </div>
        <div class="stat-card highlight">
          <div class="stat-icon primary">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ autoFillRate }}%</span>
            <span class="stat-label">回填率</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon info">
            <el-icon><Aim /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ avgConfidence }}%</span>
            <span class="stat-label">预估准确率</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-bar">
      <el-button @click="handleViewDocument">
        <el-icon><View /></el-icon>
        查看原文
      </el-button>
      <el-button @click="handleExportReport">
        <el-icon><Download /></el-icon>
        导出回填报告
      </el-button>
      <el-button type="primary" @click="handleConfirm" :loading="confirming">
        <el-icon><Check /></el-icon>
        一键确认回填
      </el-button>
    </div>

    <!-- 案卡分组列表 -->
    <div class="card-groups">
      <el-collapse v-model="activeGroups">
        <!-- 基础信息 -->
        <el-collapse-item name="basic">
          <template #title>
            <div class="collapse-title">
              <span class="group-name">基础信息</span>
              <el-tag size="small" type="success">{{ groupedCards.basic.cards.length }} 项</el-tag>
            </div>
          </template>
          <el-table :data="groupedCards.basic.cards" border stripe size="small">
            <el-table-column prop="name" label="字段名称" width="180" />
            <el-table-column prop="extractedValue" label="提取值" min-width="200">
              <template #default="{ row }">
                <el-tag
                  v-if="row.confidence >= 0.9"
                  type="success"
                  effect="dark"
                >
                  {{ row.extractedValue || '-' }}
                </el-tag>
                <el-tag
                  v-else-if="row.confidence >= 0.7"
                  type="warning"
                  effect="plain"
                >
                  {{ row.extractedValue || '-' }} ⚠️
                </el-tag>
                <el-tag
                  v-else
                  type="danger"
                  effect="plain"
                >
                  {{ row.extractedValue || '未提取' }} ❗
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.source }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置信度" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleViewSource(row)">
                  <el-icon><View /></el-icon>
                  查看原文
                </el-button>
                <el-button
                  v-if="row.confidence < 0.8"
                  size="small"
                  type="warning"
                  @click="handleCorrect(row)"
                >
                  <el-icon><Edit /></el-icon>
                  修正
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>

        <!-- 当事人信息 -->
        <el-collapse-item name="party">
          <template #title>
            <div class="collapse-title">
              <span class="group-name">当事人信息</span>
              <el-tag size="small" type="success">{{ groupedCards.party.cards.length }} 项</el-tag>
            </div>
          </template>
          <el-table :data="groupedCards.party.cards" border stripe size="small">
            <el-table-column prop="name" label="字段名称" width="180" />
            <el-table-column prop="extractedValue" label="提取值" min-width="200">
              <template #default="{ row }">
                <el-tag
                  v-if="row.confidence >= 0.9"
                  type="success"
                  effect="dark"
                >
                  {{ row.extractedValue || '-' }}
                </el-tag>
                <el-tag
                  v-else-if="row.confidence >= 0.7"
                  type="warning"
                  effect="plain"
                >
                  {{ row.extractedValue || '-' }} ⚠️
                </el-tag>
                <el-tag
                  v-else
                  type="danger"
                  effect="plain"
                >
                  {{ row.extractedValue || '未提取' }} ❗
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.source }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置信度" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleViewSource(row)">
                  <el-icon><View /></el-icon>
                  查看原文
                </el-button>
                <el-button
                  v-if="row.confidence < 0.8"
                  size="small"
                  type="warning"
                  @click="handleCorrect(row)"
                >
                  <el-icon><Edit /></el-icon>
                  修正
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>

        <!-- 案件事实 -->
        <el-collapse-item name="fact">
          <template #title>
            <div class="collapse-title">
              <span class="group-name">案件事实</span>
              <el-tag size="small" type="success">{{ groupedCards.fact.cards.length }} 项</el-tag>
            </div>
          </template>
          <el-table :data="groupedCards.fact.cards" border stripe size="small">
            <el-table-column prop="name" label="字段名称" width="180" />
            <el-table-column prop="extractedValue" label="提取值" min-width="200">
              <template #default="{ row }">
                <el-tag
                  v-if="row.confidence >= 0.9"
                  type="success"
                  effect="dark"
                >
                  {{ row.extractedValue || '-' }}
                </el-tag>
                <el-tag
                  v-else-if="row.confidence >= 0.7"
                  type="warning"
                  effect="plain"
                >
                  {{ row.extractedValue || '-' }} ⚠️
                </el-tag>
                <el-tag
                  v-else
                  type="danger"
                  effect="plain"
                >
                  {{ row.extractedValue || '未提取' }} ❗
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.source }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置信度" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleViewSource(row)">
                  <el-icon><View /></el-icon>
                  查看原文
                </el-button>
                <el-button
                  v-if="row.confidence < 0.8"
                  size="small"
                  type="warning"
                  @click="handleCorrect(row)"
                >
                  <el-icon><Edit /></el-icon>
                  修正
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>

        <!-- 证据信息 -->
        <el-collapse-item name="evidence">
          <template #title>
            <div class="collapse-title">
              <span class="group-name">证据信息</span>
              <el-tag size="small" type="success">{{ groupedCards.evidence.cards.length }} 项</el-tag>
            </div>
          </template>
          <el-table :data="groupedCards.evidence.cards" border stripe size="small">
            <el-table-column prop="name" label="字段名称" width="180" />
            <el-table-column prop="extractedValue" label="提取值" min-width="200">
              <template #default="{ row }">
                <el-tag
                  v-if="row.confidence >= 0.9"
                  type="success"
                  effect="dark"
                >
                  {{ row.extractedValue || '-' }}
                </el-tag>
                <el-tag
                  v-else-if="row.confidence >= 0.7"
                  type="warning"
                  effect="plain"
                >
                  {{ row.extractedValue || '-' }} ⚠️
                </el-tag>
                <el-tag
                  v-else
                  type="danger"
                  effect="plain"
                >
                  {{ row.extractedValue || '未提取' }} ❗
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.source }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置信度" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleViewSource(row)">
                  <el-icon><View /></el-icon>
                  查看原文
                </el-button>
                <el-button
                  v-if="row.confidence < 0.8"
                  size="small"
                  type="warning"
                  @click="handleCorrect(row)"
                >
                  <el-icon><Edit /></el-icon>
                  修正
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>

        <!-- 法律适用 -->
        <el-collapse-item name="legal">
          <template #title>
            <div class="collapse-title">
              <span class="group-name">法律适用</span>
              <el-tag size="small" type="success">{{ groupedCards.legal.cards.length }} 项</el-tag>
            </div>
          </template>
          <el-table :data="groupedCards.legal.cards" border stripe size="small">
            <el-table-column prop="name" label="字段名称" width="180" />
            <el-table-column prop="extractedValue" label="提取值" min-width="200">
              <template #default="{ row }">
                <el-tag
                  v-if="row.confidence >= 0.9"
                  type="success"
                  effect="dark"
                >
                  {{ row.extractedValue || '-' }}
                </el-tag>
                <el-tag
                  v-else-if="row.confidence >= 0.7"
                  type="warning"
                  effect="plain"
                >
                  {{ row.extractedValue || '-' }} ⚠️
                </el-tag>
                <el-tag
                  v-else
                  type="danger"
                  effect="plain"
                >
                  {{ row.extractedValue || '未提取' }} ❗
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.source }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="置信度" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleViewSource(row)">
                  <el-icon><View /></el-icon>
                  查看原文
                </el-button>
                <el-button
                  v-if="row.confidence < 0.8"
                  size="small"
                  type="warning"
                  @click="handleCorrect(row)"
                >
                  <el-icon><Edit /></el-icon>
                  修正
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- 修正弹窗 -->
    <el-dialog
      v-model="correctionDialogVisible"
      title="字段修正"
      width="500px"
    >
      <div class="correction-form">
        <div class="field-info">
          <p class="field-name">{{ currentField.name }}</p>
          <p class="field-code">案卡编码：{{ currentField.code }}</p>
        </div>

        <div class="original-value">
          <span class="label">提取值：</span>
          <el-tag :type="getConfidenceColor(currentField.confidence)">
            {{ currentField.extractedValue || '未提取' }}
          </el-tag>
          <span class="confidence">置信度：{{ Math.round(currentField.confidence * 100) }}%</span>
        </div>

        <el-divider />

        <div class="corrected-section">
          <span class="label">修正后：</span>
          <el-input
            v-model="correctedValue"
            type="textarea"
            :rows="3"
            placeholder="请输入正确的值"
          />
        </div>

        <div class="reason-section">
          <span class="label">修正原因：</span>
          <el-select
            v-model="correctionReason"
            placeholder="请选择修正原因"
            style="width: 100%"
          >
            <el-option label="提取错误" value="wrong_extraction" />
            <el-option label="字段缺失" value="missing_field" />
            <el-option label="格式错误" value="format_error" />
            <el-option label="逻辑错误" value="logic_error" />
            <el-option label="其他" value="other" />
          </el-select>
        </div>

        <div class="reason-detail">
          <span class="label">详细说明：</span>
          <el-input
            v-model="correctionDetail"
            type="textarea"
            :rows="2"
            placeholder="请详细说明修正原因（选填）"
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="correctionDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="submitCorrection"
          :disabled="!correctedValue"
        >
          确认修正
        </el-button>
      </template>
    </el-dialog>

    <!-- 原文对比弹窗 -->
    <el-dialog
      v-model="sourceDialogVisible"
      title="原文定位"
      width="70%"
    >
      <div class="source-viewer">
        <div class="source-toolbar">
          <el-input
            v-model="searchText"
            placeholder="搜索原文内容"
            clearable
            style="width: 300px"
          >
            <template #append>
              <el-button @click="handleSearchInDocument">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
          <el-button @click="handleHighlightPrev">上一个</el-button>
          <el-button @click="handleHighlightNext">下一个</el-button>
        </div>

        <el-scrollbar height="500px" class="document-content">
          <div v-html="highlightedContent" class="text-content"></div>
        </el-scrollbar>

        <el-divider>匹配段落</el-divider>
        <el-card shadow="never">
          <div class="matched-paragraph">
            <strong>字段：{{ currentField.name }}</strong>
            <p>{{ matchedParagraph }}</p>
          </div>
        </el-card>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Document,
  Check,
  Edit,
  Download,
  View,
  Search,
  DataLine,
  Aim
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// 案件数据
const caseData = reactive({
  caseNo: '〔2026〕J15号',
  caseName: '张三盗窃案'
})

// 回填状态
const fillStatus = ref('pending')
const confirming = ref(false)

// 响应式数据
const activeGroups = ref(['basic', 'party', 'fact', 'evidence', 'legal'])
const fillData = ref({})
const confidenceMap = ref({})
const documentContent = ref('')

// 修正相关
const correctionDialogVisible = ref(false)
const currentField = ref({})
const correctedValue = ref('')
const correctionReason = ref('')
const correctionDetail = ref('')

// 原文相关
const sourceDialogVisible = ref(false)
const searchText = ref('')
const highlightedContent = ref('')
const matchedParagraph = ref('')

// 统计数据
const totalCards = computed(() => {
  return Object.keys(groupedCards).reduce((sum, key) => sum + groupedCards[key].cards.length, 0)
})

const autoFillCount = computed(() => {
  return Object.keys(fillData.value).filter(key => fillData.value[key]).length
})

const manualFillCount = computed(() => totalCards.value - autoFillCount.value)

const autoFillRate = computed(() => {
  return totalCards.value > 0 ? Math.round((autoFillCount.value / totalCards.value) * 100) : 0
})

const avgConfidence = computed(() => {
  const values = Object.values(confidenceMap.value)
  if (values.length === 0) return 0
  const sum = values.reduce((a, b) => a + b, 0)
  return Math.round((sum / values.length) * 100)
})

const fillStatusText = computed(() => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    rejected: '已驳回'
  }
  return map[fillStatus.value] || '待确认'
})

const fillStatusTagType = computed(() => {
  const map = {
    pending: 'warning',
    confirmed: 'success',
    rejected: 'danger'
  }
  return map[fillStatus.value] || 'warning'
})

// 案卡分组数据
const groupedCards = computed(() => ({
  basic: {
    name: '基础信息',
    cards: [
      { code: 'basic_001', name: '案件编号', extractedValue: '〔2026〕J15号', confidence: 0.98, source: '起诉书' },
      { code: 'basic_002', name: '案件名称', extractedValue: '张三盗窃案', confidence: 0.95, source: '起诉书' },
      { code: 'basic_003', name: '案件类型', extractedValue: '盗窃案件', confidence: 0.92, source: '起诉书' },
      { code: 'basic_004', name: '案由', extractedValue: '盗窃罪', confidence: 0.99, source: '起诉书' },
      { code: 'basic_005', name: '受理日期', extractedValue: '2026-04-10', confidence: 0.97, source: '起诉书' },
      { code: 'basic_006', name: '立案日期', extractedValue: '2026-04-12', confidence: 0.96, source: '起诉书' },
      { code: 'basic_007', name: '承办部门', extractedValue: '第一检察部', confidence: 0.94, source: '起诉书' },
      { code: 'basic_008', name: '办案检察官', extractedValue: '李检察官', confidence: 0.93, source: '起诉书' }
    ]
  },
  party: {
    name: '当事人信息',
    cards: [
      { code: 'party_001', name: '犯罪嫌疑人姓名', extractedValue: '张三', confidence: 0.99, source: '起诉书' },
      { code: 'party_002', name: '性别', extractedValue: '男', confidence: 0.98, source: '起诉书' },
      { code: 'party_003', name: '出生日期', extractedValue: '1990-05-15', confidence: 0.95, source: '起诉书' },
      { code: 'party_004', name: '民族', extractedValue: '汉族', confidence: 0.97, source: '起诉书' },
      { code: 'party_005', name: '身份证号', extractedValue: '11010119900515****', confidence: 0.92, source: '起诉书' },
      { code: 'party_006', name: '文化程度', extractedValue: '高中', confidence: 0.88, source: '起诉书' },
      { code: 'party_007', name: '职业', extractedValue: '无业', confidence: 0.85, source: '起诉书' },
      { code: 'party_008', name: '被害人姓名', extractedValue: '李四', confidence: 0.96, source: '起诉书' }
    ]
  },
  fact: {
    name: '案件事实',
    cards: [
      { code: 'fact_001', name: '犯罪时间', extractedValue: '2026年3月15日凌晨', confidence: 0.94, source: '起诉书' },
      { code: 'fact_002', name: '犯罪地点', extractedValue: '北京市朝阳区某商场', confidence: 0.91, source: '起诉书' },
      { code: 'fact_003', name: '犯罪手段', extractedValue: '溜门撬锁', confidence: 0.93, source: '起诉书' },
      { code: 'fact_004', name: '涉案金额', extractedValue: '15,000元', confidence: 0.98, source: '起诉书' },
      { code: 'fact_005', name: '非法所得', extractedValue: '12,000元', confidence: 0.96, source: '起诉书' },
      { code: 'fact_006', name: '作案次数', extractedValue: '3次', confidence: 0.89, source: '起诉书' },
      { code: 'fact_007', name: '共犯人数', extractedValue: '0人', confidence: 0.95, source: '起诉书' }
    ]
  },
  evidence: {
    name: '证据信息',
    cards: [
      { code: 'evidence_001', name: '书证数量', extractedValue: '5份', confidence: 0.92, source: '起诉书' },
      { code: 'evidence_002', name: '证人证言', extractedValue: '2份', confidence: 0.88, source: '起诉书' },
      { code: 'evidence_003', name: '鉴定意见', extractedValue: '1份', confidence: 0.95, source: '起诉书' },
      { code: 'evidence_004', name: '勘验笔录', extractedValue: '2份', confidence: 0.90, source: '起诉书' },
      { code: 'evidence_005', name: '视听资料', extractedValue: '1份', confidence: 0.87, source: '起诉书' }
    ]
  },
  legal: {
    name: '法律适用',
    cards: [
      { code: 'legal_001', name: '指控罪名', extractedValue: '盗窃罪', confidence: 0.99, source: '起诉书' },
      { code: 'legal_002', name: '量刑建议', extractedValue: '有期徒刑1-2年', confidence: 0.85, source: '起诉书' },
      { code: 'legal_003', name: '程序类型', extractedValue: '直诉', confidence: 0.92, source: '起诉书' },
      { code: 'legal_004', name: '适用法条', extractedValue: '《刑法》第264条', confidence: 0.97, source: '起诉书' }
    ]
  }
}))

// 生命周期
onMounted(() => {
  const caseId = route.params.id
  if (caseId) {
    caseData.caseNo = caseId
  }
  loadFillData()
})

// 加载回填数据
const loadFillData = () => {
  // 模拟数据
  setTimeout(() => {
    fillData.value = {
      basic_001: '〔2026〕J15号',
      basic_002: '张三盗窃案',
      basic_003: '盗窃案件',
      basic_004: '盗窃罪',
      basic_005: '2026-04-10',
      basic_006: '2026-04-12',
      basic_007: '第一检察部',
      basic_008: '李检察官',
      party_001: '张三',
      party_002: '男',
      party_003: '1990-05-15',
      party_004: '汉族',
      party_005: '11010119900515****',
      party_006: '高中',
      party_007: '无业',
      party_008: '李四',
      fact_001: '2026年3月15日凌晨',
      fact_002: '北京市朝阳区某商场',
      fact_003: '溜门撬锁',
      fact_004: '15,000元',
      fact_005: '12,000元',
      fact_006: '3次',
      fact_007: '0人',
      evidence_001: '5份',
      evidence_002: '2份',
      evidence_003: '1份',
      evidence_004: '2份',
      evidence_005: '1份',
      legal_001: '盗窃罪',
      legal_002: '有期徒刑1-2年',
      legal_003: '直诉',
      legal_004: '《刑法》第264条'
    }
    
    // 模拟置信度
    const allCards = Object.values(groupedCards.value).flatMap(g => g.cards)
    allCards.forEach(card => {
      confidenceMap.value[card.code] = card.confidence
    })
  }, 300)
}

// 获取置信度颜色
const getConfidenceColor = (confidence) => {
  if (confidence >= 0.9) return 'success'
  if (confidence >= 0.7) return 'warning'
  return 'danger'
}

// 返回
const goBack = () => {
  router.back()
}

// 查看原文
const handleViewDocument = () => {
  ElMessage.info('查看原文功能开发中')
}

// 导出报告
const handleExportReport = () => {
  ElMessage.success('正在生成回填报告...')
}

// 确认回填
const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm(
      '确认回填后，数据将写入案卡系统，是否继续？',
      '确认回填',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    confirming.value = true
    // 模拟确认
    setTimeout(() => {
      confirming.value = false
      fillStatus.value = 'confirmed'
      ElMessage.success('回填确认成功')
    }, 1000)

  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

// 修正字段
const handleCorrect = (row) => {
  currentField.value = { ...row }
  correctedValue.value = row.extractedValue || ''
  correctionReason.value = ''
  correctionDetail.value = ''
  correctionDialogVisible.value = true
}

// 提交修正
const submitCorrection = () => {
  if (!correctedValue.value) {
    ElMessage.warning('请输入修正后的值')
    return
  }

  // 更新数据
  const groupKey = currentField.value.code.split('_')[0]
  const group = groupedCards.value[groupKey]
  if (group) {
    const card = group.cards.find(c => c.code === currentField.value.code)
    if (card) {
      card.extractedValue = correctedValue.value
      card.confidence = 1.0
      confidenceMap.value[card.code] = 1.0
    }
  }

  correctionDialogVisible.value = false
  ElMessage.success('修正成功')
}

// 查看原文
const handleViewSource = (row) => {
  currentField.value = row
  documentContent.value = `模拟文书内容...\n\n犯罪嫌疑人张三于2026年3月期间，在北京市朝阳区多次实施盗窃行为。\n\n犯罪事实：${row.extractedValue}\n\n（原文内容...）`
  
  matchedParagraph.value = `匹配到字段【${row.name}】：${row.extractedValue}`
  highlightedContent.value = documentContent.value
  
  sourceDialogVisible.value = true
}

// 搜索原文
const handleSearchInDocument = () => {
  if (searchText.value) {
    const regex = new RegExp(`(${searchText.value})`, 'gi')
    highlightedContent.value = documentContent.value.replace(
      regex,
      '<mark style="background-color: #ffeb3b; padding: 2px 4px;">$1</mark>'
    )
  }
}

const handleHighlightPrev = () => {
  ElMessage.info('上一个匹配')
}

const handleHighlightNext = () => {
  ElMessage.info('下一个匹配')
}
</script>

<style scoped lang="scss">
.card-fill-page {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-info {
  display: flex;
  flex-direction: column;
}

.case-no {
  font-size: 14px;
  color: #909399;
  font-family: monospace;
}

.case-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

/* 统计卡片 */
.stats-container {
  padding: 20px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.stats-row {
  display: flex;
  gap: 16px;
}

.stat-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f9fafc;
  border-radius: 12px;

  &.highlight {
    background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
    border: 2px solid #91d5ff;
  }
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;

  &.total {
    background: rgba(64, 158, 255, 0.1);
    color: #409eff;
  }

  &.success {
    background: rgba(103, 194, 58, 0.1);
    color: #67c23a;
  }

  &.warning {
    background: rgba(230, 162, 60, 0.1);
    color: #e6a23c;
  }

  &.primary {
    background: rgba(64, 158, 255, 0.1);
    color: #409eff;
  }

  &.info {
    background: rgba(144, 147, 153, 0.1);
    color: #909399;
  }
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

/* 操作按钮 */
.action-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

/* 案卡分组 */
.card-groups {
  flex: 1;
  padding: 20px 24px;

  :deep(.el-collapse) {
    border: none;
  }

  :deep(.el-collapse-item__header) {
    background: #fff;
    border-radius: 8px;
    padding: 0 16px;
    margin-bottom: 8px;
    height: 56px;
    line-height: 56px;
    border: 1px solid #e4e7ed;
  }

  :deep(.el-collapse-item__wrap) {
    border: none;
    background: transparent;
  }

  :deep(.el-collapse-item__content) {
    padding: 0;
  }

  :deep(.el-table) {
    border-radius: 8px;
  }
}

.collapse-title {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;

  .group-name {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

/* 修正表单 */
.correction-form {
  .field-info {
    margin-bottom: 16px;
    .field-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }
    .field-code {
      font-size: 12px;
      color: #909399;
    }
  }

  .original-value {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 16px;

    .label {
      font-weight: 500;
    }

    .confidence {
      margin-left: auto;
      font-size: 12px;
      color: #666;
    }
  }

  .corrected-section,
  .reason-section,
  .reason-detail {
    margin-bottom: 16px;

    .label {
      display: block;
      font-weight: 500;
      margin-bottom: 8px;
    }
  }
}

/* 原文查看 */
.source-viewer {
  .source-toolbar {
    display: flex;
    gap: 10px;
    margin-bottom: 15px;
  }

  .text-content {
    line-height: 1.8;
    font-size: 14px;
    padding: 16px;
    background: #f9fafc;
    border-radius: 8px;
    white-space: pre-wrap;
  }

  .matched-paragraph {
    strong {
      color: #409eff;
    }
    p {
      margin-top: 10px;
      color: #666;
      line-height: 1.6;
    }
  }
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-row {
    flex-wrap: wrap;
  }

  .stat-card {
    flex: 1 1 calc(33.33% - 16px);
  }
}

@media (max-width: 768px) {
  .stat-card {
    flex: 1 1 calc(50% - 16px);
  }
}
</style>
