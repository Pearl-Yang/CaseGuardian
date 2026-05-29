<template>
  <div class="card-fill-triple-layout">
    <!-- 左侧：案件列表 -->
    <aside class="case-list-panel">
      <div class="panel-header">
        <h3 class="panel-title">案件列表</h3>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索案件"
          prefix-icon="Search"
          clearable
          size="small"
        />
      </div>
      <div class="case-list">
        <div
          v-for="caseItem in filteredCaseList"
          :key="caseItem.id"
          class="case-item"
          :class="{ active: selectedCaseId === caseItem.id }"
          @click="handleSelectCase(caseItem)"
        >
          <div class="case-item-header">
            <span class="case-no">{{ caseItem.caseNo }}</span>
            <el-tag
              :type="getStatusType(caseItem.status)"
              size="small"
              effect="dark"
            >
              {{ getStatusText(caseItem.status) }}
            </el-tag>
          </div>
          <div class="case-item-name">{{ caseItem.caseName }}</div>
          <div class="case-item-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ caseItem.suspect }}
            </span>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ caseItem.date }}
            </span>
          </div>
          <div class="case-item-progress">
            <div class="progress-info">
              <span>回填进度</span>
              <span class="progress-value">{{ caseItem.fillRate }}%</span>
            </div>
            <el-progress
              :percentage="caseItem.fillRate"
              :color="getProgressColor(caseItem.fillRate)"
              :show-text="false"
              :stroke-width="4"
            />
          </div>
        </div>
        <el-empty v-if="filteredCaseList.length === 0" description="暂无案件" />
      </div>
    </aside>

    <!-- 中间：案卡显示 -->
    <main class="card-display-panel">
      <div class="panel-header">
        <h3 class="panel-title">案卡信息</h3>
        <div class="header-actions">
          <el-button size="small" @click="handleExportCard">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </div>

      <div class="card-content" v-if="selectedCase">
        <!-- 统计卡片 -->
        <div class="stats-row">
          <div class="stat-card mini">
            <span class="stat-value">{{ selectedCase.totalFields }}</span>
            <span class="stat-label">总字段</span>
          </div>
          <div class="stat-card mini success">
            <span class="stat-value">{{ selectedCase.filledFields }}</span>
            <span class="stat-label">已回填</span>
          </div>
          <div class="stat-card mini warning">
            <span class="stat-value">{{ selectedCase.pendingFields }}</span>
            <span class="stat-label">待补充</span>
          </div>
          <div class="stat-card mini">
            <span class="stat-value">{{ selectedCase.accuracy }}%</span>
            <span class="stat-label">准确率</span>
          </div>
        </div>

        <!-- Tab切换 -->
        <el-tabs v-model="activeTab" class="card-tabs">
          <el-tab-pane label="基础信息" name="basic">
            <div class="field-grid">
              <div class="field-item">
                <span class="field-label">案件编号</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.caseNo }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">案件名称</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.caseName }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">案件类型</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.caseType }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">案由</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.cause }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">受理日期</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.acceptDate }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">立案日期</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.filingDate }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">承办部门</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.department }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">办案检察官</span>
                <span class="field-value">{{ selectedCase.cardData.basic?.prosecutor }}</span>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="当事人信息" name="party">
            <div class="field-grid">
              <div class="field-item">
                <span class="field-label">嫌疑人姓名</span>
                <span class="field-value">{{ selectedCase.cardData.party?.suspectName }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">性别</span>
                <span class="field-value">{{ selectedCase.cardData.party?.gender }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">出生日期</span>
                <span class="field-value">{{ selectedCase.cardData.party?.birthDate }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">民族</span>
                <span class="field-value">{{ selectedCase.cardData.party?.ethnicity }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">身份证号</span>
                <span class="field-value">{{ selectedCase.cardData.party?.idCard }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">文化程度</span>
                <span class="field-value">{{ selectedCase.cardData.party?.education }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">职业</span>
                <span class="field-value">{{ selectedCase.cardData.party?.occupation }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">被害人</span>
                <span class="field-value">{{ selectedCase.cardData.party?.victimName }}</span>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="案件事实" name="fact">
            <div class="field-grid">
              <div class="field-item full-width">
                <span class="field-label">犯罪时间</span>
                <span class="field-value">{{ selectedCase.cardData.fact?.crimeTime }}</span>
              </div>
              <div class="field-item full-width">
                <span class="field-label">犯罪地点</span>
                <span class="field-value">{{ selectedCase.cardData.fact?.crimeLocation }}</span>
              </div>
              <div class="field-item full-width">
                <span class="field-label">犯罪手段</span>
                <span class="field-value">{{ selectedCase.cardData.fact?.method }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">涉案金额</span>
                <span class="field-value highlight">{{ selectedCase.cardData.fact?.amount }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">作案次数</span>
                <span class="field-value">{{ selectedCase.cardData.fact?.times }}</span>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="证据信息" name="evidence">
            <div class="field-grid">
              <div class="field-item">
                <span class="field-label">书证数量</span>
                <span class="field-value">{{ selectedCase.cardData.evidence?.documentCount }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">证人证言</span>
                <span class="field-value">{{ selectedCase.cardData.evidence?.witnessStatements }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">鉴定意见</span>
                <span class="field-value">{{ selectedCase.cardData.evidence?.expertOpinions }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">勘验笔录</span>
                <span class="field-value">{{ selectedCase.cardData.evidence?.inspectionRecords }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">视听资料</span>
                <span class="field-value">{{ selectedCase.cardData.evidence?.audioVideo }}</span>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="法律适用" name="legal">
            <div class="field-grid">
              <div class="field-item full-width">
                <span class="field-label">指控罪名</span>
                <span class="field-value">{{ selectedCase.cardData.legal?.charge }}</span>
              </div>
              <div class="field-item full-width">
                <span class="field-label">量刑建议</span>
                <span class="field-value">{{ selectedCase.cardData.legal?.sentencing }}</span>
              </div>
              <div class="field-item full-width">
                <span class="field-label">适用法条</span>
                <span class="field-value">{{ selectedCase.cardData.legal?.applicableLaw }}</span>
              </div>
              <div class="field-item">
                <span class="field-label">程序类型</span>
                <span class="field-value">{{ selectedCase.cardData.legal?.procedureType }}</span>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <el-empty v-else description="请选择案件" />
    </main>

    <!-- 右侧：AI生成确认 -->
    <aside class="ai-confirm-panel">
      <div class="panel-header">
        <h3 class="panel-title">AI生成确认</h3>
        <el-tag v-if="selectedCase" :type="aiStatusType" effect="dark" size="small">
          {{ aiStatusText }}
        </el-tag>
      </div>

      <div class="ai-content" v-if="selectedCase">
        <!-- AI处理状态 -->
        <div class="ai-status-card">
          <div class="status-icon" :class="aiStatusClass">
            <el-icon v-if="isAiProcessing"><Loading /></el-icon>
            <el-icon v-else-if="isAiCompleted"><Check /></el-icon>
            <el-icon v-else><Clock /></el-icon>
          </div>
          <div class="status-info">
            <span class="status-title">{{ aiStatusTitle }}</span>
            <span class="status-desc">{{ aiStatusDesc }}</span>
          </div>
        </div>

        <!-- 待确认字段列表 -->
        <div class="confirm-section">
          <div class="section-title">
            <span>待确认字段</span>
            <el-badge :value="pendingConfirmFields.length" type="warning" />
          </div>
          <div class="field-list">
            <div
              v-for="field in pendingConfirmFields"
              :key="field.code"
              class="field-item"
              :class="{ selected: selectedField?.code === field.code }"
              @click="handleSelectField(field)"
            >
              <div class="field-header">
                <span class="field-name">{{ field.name }}</span>
                <el-tag :type="getConfidenceType(field.confidence)" size="small">
                  {{ Math.round(field.confidence * 100) }}%
                </el-tag>
              </div>
              <div class="field-value">
                <span class="value-text">{{ field.extractedValue || '未提取' }}</span>
              </div>
              <div class="field-source">
                <el-icon><Link /></el-icon>
                {{ field.source }}
              </div>
            </div>
            <el-empty v-if="pendingConfirmFields.length === 0" description="暂无待确认字段" />
          </div>
        </div>

        <!-- 字段详情 -->
        <div class="field-detail-section" v-if="selectedField">
          <div class="section-title">字段详情</div>
          <div class="detail-card">
            <div class="detail-row">
              <span class="detail-label">字段名称</span>
              <span class="detail-value">{{ selectedField.name }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">字段编码</span>
              <span class="detail-value code">{{ selectedField.code }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">AI提取值</span>
              <span class="detail-value">
                <el-tag type="warning">{{ selectedField.extractedValue || '未提取' }}</el-tag>
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">置信度</span>
              <span class="detail-value">
                <el-progress
                  :percentage="Math.round(selectedField.confidence * 100)"
                  :color="getConfidenceColor(selectedField.confidence)"
                  :stroke-width="6"
                  style="width: 100px"
                />
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">数据来源</span>
              <span class="detail-value">{{ selectedField.source }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="handleConfirmAll" :loading="confirming">
            <el-icon><Check /></el-icon>
            全部确认回填
          </el-button>
          <el-button size="large" @click="handleViewSource">
            <el-icon><View /></el-icon>
            查看原文
          </el-button>
        </div>

        <!-- 确认日志 -->
        <div class="confirm-log">
          <div class="section-title">确认记录</div>
          <div class="log-list">
            <div v-for="(log, index) in confirmLogs" :key="index" class="log-item">
              <div class="log-icon success">
                <el-icon><Check /></el-icon>
              </div>
              <div class="log-content">
                <span class="log-text">{{ log.field }} - 已确认</span>
                <span class="log-time">{{ log.time }}</span>
              </div>
            </div>
            <el-empty v-if="confirmLogs.length === 0" description="暂无确认记录" :image-size="60" />
          </div>
        </div>
      </div>

      <el-empty v-else description="请先选择案件" />

      <!-- 导出确认弹窗 -->
      <el-dialog
        v-model="exportDialogVisible"
        title="导出案卡"
        width="500px"
        class="export-dialog"
      >
        <div class="export-preview">
          <div class="preview-header">
            <el-icon class="file-icon"><Document /></el-icon>
            <div class="file-info">
              <span class="file-name">{{ exportFileName }}</span>
              <span class="file-type">{{ exportFileType }}</span>
            </div>
          </div>

          <el-divider />

          <div class="export-info">
            <div class="info-row">
              <span class="info-label">
                <el-icon><Document /></el-icon>
                案件信息
              </span>
              <span class="info-value">{{ selectedCase?.caseNo }} {{ selectedCase?.caseName }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">
                <el-icon><Collection /></el-icon>
                导出字段
              </span>
              <span class="info-value">{{ selectedCase?.totalFields }} 个字段</span>
            </div>
            <div class="info-row">
              <span class="info-label">
                <el-icon><Check /></el-icon>
                已回填
              </span>
              <span class="info-value success">{{ selectedCase?.filledFields }} 个</span>
            </div>
            <div class="info-row">
              <span class="info-label">
                <el-icon><Warning /></el-icon>
                待补充
              </span>
              <span class="info-value warning">{{ selectedCase?.pendingFields }} 个</span>
            </div>
            <div class="info-row">
              <span class="info-label">
                <el-icon><DataLine /></el-icon>
                文件格式
              </span>
              <span class="info-value">
                <el-radio-group v-model="exportFormat" size="small">
                  <el-radio-button label="json">JSON</el-radio-button>
                  <el-radio-button label="excel">Excel</el-radio-button>
                  <el-radio-button label="word">Word</el-radio-button>
                </el-radio-group>
              </span>
            </div>
          </div>

          <el-alert
            v-if="selectedCase?.pendingFields > 0"
            :title="`仍有 ${selectedCase?.pendingFields} 个字段未回填，是否继续导出？`"
            type="warning"
            show-icon
            :closable="false"
            style="margin-top: 16px;"
          />
        </div>

        <template #footer>
          <div class="dialog-footer">
            <el-button @click="exportDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="confirmExport" :loading="exporting">
              <el-icon><Download /></el-icon>
              确认导出
            </el-button>
          </div>
        </template>
      </el-dialog>
    </aside>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search,
  User,
  Clock,
  Download,
  Check,
  View,
  Link,
  Loading,
  Document,
  Collection,
  Warning,
  DataLine
} from '@element-plus/icons-vue'

const router = useRouter()

// 搜索
const searchKeyword = ref('')
const activeTab = ref('basic')

// 选中的案件和字段
const selectedCaseId = ref(null)
const selectedField = ref(null)

// 确认状态
const confirming = ref(false)
const confirmLogs = ref([])

// 导出相关
const exportDialogVisible = ref(false)
const exportFormat = ref('json')
const exporting = ref(false)

const exportFileName = computed(() => {
  if (!selectedCase.value) return '案卡导出'
  const date = new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')
  return `${selectedCase.value.caseName}_${date}`
})

const exportFileType = computed(() => {
  const typeMap = { json: 'JSON 格式', excel: 'Excel 格式', word: 'Word 格式' }
  return typeMap[exportFormat.value] || 'JSON 格式'
})

const handleExportCard = () => {
  if (!selectedCase.value) {
    ElMessage.warning('请先选择案件')
    return
  }
  exportDialogVisible.value = true
}

const confirmExport = async () => {
  exporting.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1500))
    exportDialogVisible.value = false
    ElMessage.success(`案卡已导出为 ${exportFileType.value}`)
  } finally {
    exporting.value = false
  }
}

// 案件列表数据
const caseList = ref([
  {
    id: 1,
    caseNo: '〔2026〕J001号',
    caseName: '张三盗窃案',
    suspect: '张三',
    date: '2026-04-15',
    status: 'pending',
    fillRate: 85,
    totalFields: 32,
    filledFields: 27,
    pendingFields: 5,
    accuracy: 94,
    cardData: {
      basic: {
        caseNo: '〔2026〕J001号',
        caseName: '张三盗窃案',
        caseType: '盗窃案件',
        cause: '盗窃罪',
        acceptDate: '2026-04-10',
        filingDate: '2026-04-12',
        department: '第一检察部',
        prosecutor: '李检察官'
      },
      party: {
        suspectName: '张三',
        gender: '男',
        birthDate: '1990-05-15',
        ethnicity: '汉族',
        idCard: '11010119900515****',
        education: '高中',
        occupation: '无业',
        victimName: '李四'
      },
      fact: {
        crimeTime: '2026年3月15日凌晨',
        crimeLocation: '北京市朝阳区某商场',
        method: '溜门撬锁',
        amount: '15,000元',
        times: '3次'
      },
      evidence: {
        documentCount: '5份',
        witnessStatements: '2份',
        expertOpinions: '1份',
        inspectionRecords: '2份',
        audioVideo: '1份'
      },
      legal: {
        charge: '盗窃罪',
        sentencing: '有期徒刑1-2年',
        applicableLaw: '《刑法》第264条',
        procedureType: '直诉'
      }
    }
  },
  {
    id: 2,
    caseNo: '〔2026〕J002号',
    caseName: '李四诈骗案',
    suspect: '李四',
    date: '2026-04-14',
    status: 'processing',
    fillRate: 60,
    totalFields: 32,
    filledFields: 19,
    pendingFields: 13,
    accuracy: 88,
    cardData: {
      basic: {
        caseNo: '〔2026〕J002号',
        caseName: '李四诈骗案',
        caseType: '诈骗案件',
        cause: '诈骗罪',
        acceptDate: '2026-04-08',
        filingDate: '2026-04-10',
        department: '第二检察部',
        prosecutor: '王检察官'
      },
      party: {
        suspectName: '李四',
        gender: '男',
        birthDate: '1985-08-20',
        ethnicity: '汉族',
        idCard: '11010119850820****',
        education: '大专',
        occupation: '个体经营',
        victimName: '王五'
      },
      fact: {
        crimeTime: '2026年2月期间',
        crimeLocation: '北京市海淀区',
        method: '虚构事实',
        amount: '50,000元',
        times: '1次'
      },
      evidence: {
        documentCount: '8份',
        witnessStatements: '3份',
        expertOpinions: '1份',
        inspectionRecords: '1份',
        audioVideo: '2份'
      },
      legal: {
        charge: '诈骗罪',
        sentencing: '有期徒刑3-5年',
        applicableLaw: '《刑法》第266条',
        procedureType: '直诉'
      }
    }
  },
  {
    id: 3,
    caseNo: '〔2026〕J003号',
    caseName: '王五故意伤害案',
    suspect: '王五',
    date: '2026-04-13',
    status: 'completed',
    fillRate: 100,
    totalFields: 32,
    filledFields: 32,
    pendingFields: 0,
    accuracy: 98,
    cardData: {
      basic: {
        caseNo: '〔2026〕J003号',
        caseName: '王五故意伤害案',
        caseType: '伤害案件',
        cause: '故意伤害罪',
        acceptDate: '2026-04-05',
        filingDate: '2026-04-07',
        department: '第一检察部',
        prosecutor: '赵检察官'
      },
      party: {
        suspectName: '王五',
        gender: '男',
        birthDate: '1992-03-10',
        ethnicity: '汉族',
        idCard: '11010119920310****',
        education: '本科',
        occupation: '公司职员',
        victimName: '赵六'
      },
      fact: {
        crimeTime: '2026年3月20日',
        crimeLocation: '北京市东城区',
        method: '拳打脚踢',
        amount: '-',
        times: '1次'
      },
      evidence: {
        documentCount: '6份',
        witnessStatements: '4份',
        expertOpinions: '2份',
        inspectionRecords: '3份',
        audioVideo: '1份'
      },
      legal: {
        charge: '故意伤害罪',
        sentencing: '有期徒刑6个月-1年',
        applicableLaw: '《刑法》第234条',
        procedureType: '直诉'
      }
    }
  }
])

// AI提取的待确认字段
const aiExtractedFields = ref([
  { code: 'basic_001', name: '案件编号', extractedValue: '〔2026〕J001号', confidence: 0.98, source: '起诉书' },
  { code: 'basic_002', name: '案件名称', extractedValue: '张三盗窃案', confidence: 0.95, source: '起诉书' },
  { code: 'basic_003', name: '案件类型', extractedValue: '盗窃案件', confidence: 0.92, source: '起诉书' },
  { code: 'party_001', name: '嫌疑人姓名', extractedValue: '张三', confidence: 0.99, source: '起诉书' },
  { code: 'party_002', name: '性别', extractedValue: '男', confidence: 0.98, source: '起诉书' },
  { code: 'fact_001', name: '涉案金额', extractedValue: '15,000元', confidence: 0.85, source: '起诉书' },
  { code: 'fact_002', name: '犯罪时间', extractedValue: '2026年3月15日凌晨', confidence: 0.88, source: '起诉书' }
])

// 计算属性
const filteredCaseList = computed(() => {
  if (!searchKeyword.value) return caseList.value
  const keyword = searchKeyword.value.toLowerCase()
  return caseList.value.filter(
    item =>
      item.caseNo.toLowerCase().includes(keyword) ||
      item.caseName.toLowerCase().includes(keyword) ||
      item.suspect.toLowerCase().includes(keyword)
  )
})

const selectedCase = computed(() => {
  return caseList.value.find(item => item.id === selectedCaseId.value)
})

const isAiProcessing = computed(() => selectedCase.value?.status === 'processing')
const isAiCompleted = computed(() => selectedCase.value?.status === 'completed')

const aiStatusType = computed(() => {
  if (isAiProcessing.value) return 'warning'
  if (isAiCompleted.value) return 'success'
  return 'info'
})

const aiStatusText = computed(() => {
  if (isAiProcessing.value) return '处理中'
  if (isAiCompleted.value) return '已完成'
  return '待处理'
})

const aiStatusClass = computed(() => {
  if (isAiProcessing.value) return 'processing'
  if (isAiCompleted.value) return 'success'
  return 'pending'
})

const aiStatusTitle = computed(() => {
  if (isAiProcessing.value) return 'AI正在提取'
  if (isAiCompleted.value) return 'AI提取完成'
  return '等待AI处理'
})

const aiStatusDesc = computed(() => {
  if (isAiProcessing.value) return '正在从文档中提取案卡信息...'
  if (isAiCompleted.value) return `已提取${selectedCase.value?.filledFields}个字段`
  return '点击开始按钮进行AI提取'
})

const pendingConfirmFields = computed(() => {
  return aiExtractedFields.value.filter(field => field.confidence < 0.95)
})

// 方法
const handleSelectCase = (caseItem) => {
  selectedCaseId.value = caseItem.id
  selectedField.value = null
}

const handleSelectField = (field) => {
  selectedField.value = field
}

const handleConfirmAll = async () => {
  confirming.value = true
  setTimeout(() => {
    confirming.value = false
    confirmLogs.value = [
      { field: '案件编号', time: '刚刚' },
      { field: '案件名称', time: '刚刚' },
      { field: '嫌疑人姓名', time: '刚刚' }
    ]
    ElMessage.success('已确认回填')
  }, 1500)
}

const handleViewSource = () => {
  if (selectedField.value) {
    ElMessage.info(`查看${selectedField.value.name}的原文定位`)
  }
}

const getStatusType = (status) => {
  const map = { pending: 'warning', processing: '', completed: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { pending: '待回填', processing: '回填中', completed: '已完成' }
  return map[status] || status
}

const getProgressColor = (rate) => {
  if (rate >= 90) return '#67c23a'
  if (rate >= 60) return '#e6a23c'
  return '#f56c6c'
}

const getConfidenceType = (confidence) => {
  if (confidence >= 0.9) return 'success'
  if (confidence >= 0.7) return 'warning'
  return 'danger'
}

const getConfidenceColor = (confidence) => {
  if (confidence >= 0.9) return '#67c23a'
  if (confidence >= 0.7) return '#e6a23c'
  return '#f56c6c'
}

// 初始化
onMounted(() => {
  if (caseList.value.length > 0) {
    handleSelectCase(caseList.value[0])
  }
})
</script>

<style scoped lang="scss">
.card-fill-triple-layout {
  display: flex;
  height: calc(100vh - 60px);
  background: #f5f7fa;
  overflow: hidden;
}

// 通用面板样式
.case-list-panel,
.card-display-panel,
.ai-confirm-panel {
  display: flex;
  flex-direction: column;
  background: #fff;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
}

.panel-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

// 左侧：案件列表
.case-list-panel {
  width: 320px;
  border-right: 1px solid #e4e7ed;

  .panel-header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
}

.case-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.case-item {
  padding: 14px;
  background: #f9fafc;
  border: 2px solid transparent;
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: #f0f2f5;
    transform: translateY(-2px);
  }

  &.active {
    border-color: #409eff;
    background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
  }
}

.case-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;

  .case-no {
    font-family: monospace;
    font-size: 13px;
    color: #606266;
  }
}

.case-item-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.case-item-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;

  .meta-item {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #909399;
  }
}

.case-item-progress {
  .progress-info {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #606266;
    margin-bottom: 4px;

    .progress-value {
      font-weight: 600;
      color: #409eff;
    }
  }
}

// 中间：案卡显示
.card-display-panel {
  flex: 1;
  border-right: 1px solid #e4e7ed;

  .card-content {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
  }
}

.stats-row {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.stat-card {
  &.mini {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 14px;
    background: #f9fafc;
    border-radius: 10px;
    border: 1px solid #ebeef5;

    &.success {
      background: linear-gradient(135deg, #f0f9ff, #ecf5ff);
      border-color: #91d5ff;
    }

    &.warning {
      background: linear-gradient(135deg, #fff8e6, #ffefd9);
      border-color: #ffd591;
    }

    .stat-value {
      font-size: 22px;
      font-weight: 700;
      color: #303133;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.card-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 16px;
  }
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.field-item {
  display: flex;
  flex-direction: column;
  padding: 14px;
  background: #f9fafc;
  border-radius: 8px;
  border: 1px solid #ebeef5;

  &.full-width {
    grid-column: span 2;
  }

  .field-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 6px;
  }

  .field-value {
    font-size: 14px;
    font-weight: 500;
    color: #303133;

    &.highlight {
      color: #f56c6c;
      font-weight: 600;
    }
  }
}

// 右侧：AI生成确认
.ai-confirm-panel {
  width: 380px;

  .ai-content {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
  }
}

.ai-status-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
  border-radius: 10px;
  margin-bottom: 16px;

  .status-icon {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    background: #fff;
    color: #409eff;

    &.success {
      color: #67c23a;
    }

    &.processing {
      color: #e6a23c;
      animation: rotate 1.5s linear infinite;
    }

    &.pending {
      color: #909399;
    }
  }

  .status-info {
    display: flex;
    flex-direction: column;

    .status-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
    }

    .status-desc {
      font-size: 12px;
      color: #909399;
      margin-top: 2px;
    }
  }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.confirm-section {
  margin-bottom: 16px;

  .section-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
  }
}

.field-list {
  max-height: 280px;
  overflow-y: auto;
}

.field-item {
  padding: 12px;
  background: #f9fafc;
  border: 2px solid transparent;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: #f0f2f5;
  }

  &.selected {
    border-color: #409eff;
    background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
  }

  .field-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;

    .field-name {
      font-size: 13px;
      font-weight: 500;
      color: #303133;
    }
  }

  .field-value {
    margin-bottom: 6px;

    .value-text {
      font-size: 14px;
      font-weight: 600;
      color: #606266;
    }
  }

  .field-source {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 11px;
    color: #909399;
  }
}

.field-detail-section {
  margin-bottom: 16px;

  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
  }
}

.detail-card {
  padding: 14px;
  background: #f9fafc;
  border-radius: 10px;

  .detail-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
    border-bottom: 1px dashed #e4e7ed;

    &:last-child {
      border-bottom: none;
    }

    .detail-label {
      font-size: 12px;
      color: #909399;
    }

    .detail-value {
      font-size: 13px;
      font-weight: 500;
      color: #303133;

      &.code {
        font-family: monospace;
        color: #606266;
      }
    }
  }
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;

  .el-button {
    width: 100%;
  }
}

.confirm-log {
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
  }
}

.log-list {
  max-height: 200px;
  overflow-y: auto;
}

.log-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  .log-icon {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;

    &.success {
      background: rgba(103, 194, 58, 0.1);
      color: #67c23a;
    }
  }

  .log-content {
    display: flex;
    flex-direction: column;

    .log-text {
      font-size: 13px;
      color: #606266;
    }

    .log-time {
      font-size: 11px;
      color: #909399;
    }
  }
}
</style>

<style scoped lang="scss">
/* 导出弹窗样式 */
.export-preview {
  .preview-header {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
    border-radius: 10px;
    margin-bottom: 16px;

    .file-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      background: #fff;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #409eff;
      box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
    }

    .file-info {
      display: flex;
      flex-direction: column;

      .file-name {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }

      .file-type {
        font-size: 13px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .export-info {
    .info-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px dashed #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      .info-label {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: #606266;

        .el-icon {
          color: #909399;
        }
      }

      .info-value {
        font-size: 13px;
        font-weight: 500;
        color: #303133;

        &.success {
          color: #67c23a;
        }

        &.warning {
          color: #e6a23c;
        }
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
