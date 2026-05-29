<template>
  <div class="document-verify-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>文书智能校验</h2>
      <div class="header-actions">
        <el-button type="primary" @click="showUploadDialog = true">
          <el-icon><Upload /></el-icon>
          上传文书
        </el-button>
        <el-button @click="loadSampleDocument">
          <el-icon><Document /></el-icon>
          加载示例
        </el-button>
      </div>
    </div>

    <!-- 文书内容编辑区 -->
    <div class="editor-section">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>文书内容</span>
            <div class="header-tools">
              <el-select v-model="documentType" placeholder="选择文书类型" size="small" style="width: 150px">
                <el-option label="起诉书" value="prosecution" />
                <el-option label="讯问笔录" value="interrogation" />
                <el-option label="决定书" value="decision" />
                <el-option label="调查报告" value="report" />
              </el-select>
              <el-button type="primary" size="small" @click="startVerify">
                <el-icon><Search /></el-icon>
                开始校验
              </el-button>
            </div>
          </div>
        </template>
        <div class="editor-wrapper">
          <el-input
            v-model="documentContent"
            type="textarea"
            :rows="15"
            placeholder="请输入或粘贴文书内容，系统将自动进行智能校验..."
            class="document-editor"
            @input="onContentChange"
          />
          
          <!-- WPS AI 风格悬浮校验窗口 -->
          <Transition name="float-panel">
            <div v-if="showFloatPanel && pendingIssues.length > 0" class="ai-float-panel">
              <div class="float-header">
                <div class="float-title">
                  <el-icon class="ai-icon"><MagicStick /></el-icon>
                  <span>AI 智能校对</span>
                  <el-tag v-if="mandatoryErrorCount > 0" size="small" type="danger" style="margin-left: 8px">
                    <el-icon><Lock /></el-icon>
                    强制校验
                  </el-tag>
                  <el-tag v-else-if="promptWarningCount > 0" size="small" type="warning" style="margin-left: 8px">
                    提示校验
                  </el-tag>
                </div>
                <div class="float-actions">
                  <span class="issue-counter">{{ currentIssueIndex + 1 }}/{{ pendingIssues.length }}</span>
                  <el-button link @click="prevIssue" :disabled="currentIssueIndex === 0">
                    <el-icon><ArrowUp /></el-icon>
                  </el-button>
                  <el-button link @click="nextIssue" :disabled="currentIssueIndex >= pendingIssues.length - 1">
                    <el-icon><ArrowDown /></el-icon>
                  </el-button>
                  <el-button link @click="closeFloatPanel">
                    <el-icon><Close /></el-icon>
                  </el-button>
                </div>
              </div>
              
              <div class="float-content" v-if="currentIssue">
                <div class="issue-location">
                  <span class="location-tag">第{{ currentIssue.line }}行 第{{ currentIssue.col }}列</span>
                  <span class="category-tag" :class="currentIssue.verifyType">
                    {{ currentIssue.verifyType === 'mandatory' ? '强制校验' : '提示校验' }}
                  </span>
                  <el-tag v-if="currentIssue.verifyType === 'mandatory'" size="small" type="danger">
                    {{ currentIssue.category }}
                  </el-tag>
                  <el-tag v-else size="small" type="warning">
                    {{ currentIssue.category }}
                  </el-tag>
                </div>
                
                <!-- 强制校验警告 -->
                <div v-if="currentIssue.verifyType === 'mandatory'" class="mandatory-warning">
                  <el-icon><WarningFilled /></el-icon>
                  <span>此为强制校验项，不修正将无法提交文书</span>
                </div>
                
                <div class="issue-detail">
                  <div class="detail-row">
                    <span class="detail-label">问题：</span>
                    <span class="detail-problem">{{ currentIssue.problem }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">原文：</span>
                    <span class="detail-original">{{ currentIssue.original }}</span>
                  </div>
                  <div class="detail-row highlight">
                    <span class="detail-label">建议：</span>
                    <span class="detail-suggestion">{{ currentIssue.suggestion }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">依据：</span>
                    <span class="detail-reason">{{ currentIssue.reason }}</span>
                  </div>
                </div>
                
                <div class="float-footer">
                  <el-button v-if="currentIssue.verifyType === 'mandatory'" type="danger" size="small" @click="acceptCurrentIssue">
                    <el-icon><Key /></el-icon>
                    确认修正
                  </el-button>
                  <el-button v-else type="primary" size="small" @click="acceptCurrentIssue">
                    <el-icon><Check /></el-icon>
                    接受
                  </el-button>
                  <el-button v-if="currentIssue.verifyType === 'prompt'" size="small" @click="ignoreCurrentIssue">
                    <el-icon><Close /></el-icon>
                    忽略
                  </el-button>
                  <el-button size="small" text @click="showIssueDetail">
                    详情
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
              </div>
              
              <!-- 批量操作工具条 -->
              <div class="float-toolbar">
                <el-button size="small" @click="acceptAllIssues">
                  <el-icon><Select /></el-icon>
                  全部接受
                </el-button>
                <el-button size="small" @click="ignoreAllPromptIssues" :disabled="mandatoryErrorCount > 0">
                  <el-icon><CloseBold /></el-icon>
                  忽略提示项
                </el-button>
                <el-button size="small" type="primary" @click="applyAndClose">
                  <el-icon><Check /></el-icon>
                  应用并关闭
                </el-button>
              </div>
            </div>
          </Transition>
        </div>
      </el-card>
    </div>

    <!-- 校验结果区域 -->
    <div class="results-section" v-if="verifyResults.length > 0 || isVerifying">
      <el-row :gutter="20">
        <!-- 校验摘要 -->
        <el-col :span="8">
          <el-card shadow="never" class="summary-card">
            <template #header>
              <span>校验摘要</span>
            </template>
            <div class="summary-content">
              <div class="summary-item">
                <div class="summary-icon mandatory">
                  <el-icon><Lock /></el-icon>
                </div>
                <div class="summary-info">
                  <div class="summary-value">{{ mandatoryErrorCount }}</div>
                  <div class="summary-label">强制校验</div>
                </div>
              </div>
              <div class="summary-item">
                <div class="summary-icon prompt">
                  <el-icon><WarnTriangleFilled /></el-icon>
                </div>
                <div class="summary-info">
                  <div class="summary-value">{{ promptWarningCount }}</div>
                  <div class="summary-label">提示校验</div>
                </div>
              </div>
              <div class="summary-item">
                <div class="summary-icon success">
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="summary-info">
                  <div class="summary-value">{{ passedCount }}</div>
                  <div class="summary-label">已修正</div>
                </div>
              </div>
            </div>
            <div class="summary-progress">
              <el-progress
                :percentage="passRate"
                :color="getProgressColor(passRate)"
                :stroke-width="10"
              />
              <span class="pass-rate-text">通过率 {{ passRate }}%</span>
            </div>
            
            <!-- 提交状态 -->
            <div class="submit-status" :class="{ 'can-submit': canSubmit, 'cannot-submit': !canSubmit }">
              <div class="status-icon">
                <el-icon v-if="canSubmit"><CircleCheck /></el-icon>
                <el-icon v-else><Lock /></el-icon>
              </div>
              <div class="status-text">
                <span v-if="canSubmit">文书可提交</span>
                <span v-else>存在强制校验未修正 ({{ mandatoryErrorCount }}项)</span>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 问题列表 -->
        <el-col :span="16">
          <el-card shadow="never" class="results-card">
            <template #header>
              <div class="card-header">
                <span>问题清单</span>
                <div class="filter-tools">
                  <el-radio-group v-model="filterType" size="small">
                    <el-radio-button label="all">全部</el-radio-button>
                    <el-radio-button label="mandatory">
                      <el-icon><Lock /></el-icon> 强制校验
                    </el-radio-button>
                    <el-radio-button label="prompt">提示校验</el-radio-button>
                  </el-radio-group>
                </div>
              </div>
            </template>

            <!-- 校验中状态 -->
            <div v-if="isVerifying" class="verifying-status">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在智能校验中，请稍候...</span>
            </div>

            <!-- 问题列表 -->
            <div v-else class="issues-list">
              <div v-if="filteredResults.length === 0" class="no-issues">
                <el-icon size="48" color="#67c23a"><CircleCheck /></el-icon>
                <span>恭喜！文书检查通过，暂无问题</span>
              </div>
              
              <!-- 强制校验区域 -->
              <div v-if="mandatoryIssues.length > 0" class="issues-section mandatory-section">
                <div class="section-header">
                  <el-icon><Lock /></el-icon>
                  <span>强制校验</span>
                  <el-tag type="danger" size="small">{{ mandatoryIssues.length }} 项</el-tag>
                  <span class="section-desc">以下问题必须修正，否则无法提交文书</span>
                </div>
                <div
                  v-for="(item, index) in mandatoryIssues"
                  :key="'mandatory-' + index"
                  class="issue-item mandatory"
                >
                  <div class="issue-header">
                    <div class="issue-badge mandatory">
                      <el-icon><Lock /></el-icon>
                      <span>强制校验</span>
                    </div>
                    <span class="issue-category">{{ item.category }}</span>
                    <span class="issue-location">第{{ item.line }}行，第{{ item.col }}列</span>
                  </div>

                  <div class="issue-content">
                    <div class="issue-problem">
                      <span class="label">问题：</span>
                      <span class="text">{{ item.problem }}</span>
                    </div>
                    <div class="issue-original">
                      <span class="label">原文：</span>
                      <span class="text" v-html="highlightText(item.original)"></span>
                    </div>
                    <div class="issue-suggestion">
                      <span class="label">建议：</span>
                      <span class="text" v-html="highlightText(item.suggestion)"></span>
                    </div>
                    <div class="issue-reason">
                      <span class="label">依据：</span>
                      <span class="text">{{ item.reason }}</span>
                    </div>
                  </div>

                  <!-- 校对操作 -->
                  <div class="issue-actions">
                    <div class="suggestion-preview">
                      <span class="preview-label">一键修正：</span>
                      <el-tag size="small" type="danger">{{ item.suggestion }}</el-tag>
                    </div>
                    <div class="action-buttons">
                      <el-button size="small" type="danger" @click="applyFix(item, index, 'mandatory')">
                        <el-icon><Check /></el-icon>
                        接受修正
                      </el-button>
                      <el-button size="small" type="warning" text @click="showDetail(item)">
                        详情
                      </el-button>
                    </div>
                  </div>

                  <!-- 状态标记 -->
                  <div class="issue-status" v-if="item.status">
                    <el-tag :type="item.status === 'accepted' ? 'success' : 'info'" size="small">
                      {{ item.status === 'accepted' ? '已修正' : '已忽略' }}
                    </el-tag>
                  </div>
                </div>
              </div>
              
              <!-- 提示校验区域 -->
              <div v-if="promptIssues.length > 0" class="issues-section prompt-section">
                <div class="section-header">
                  <el-icon><WarnTriangleFilled /></el-icon>
                  <span>提示校验</span>
                  <el-tag type="warning" size="small">{{ promptIssues.length }} 项</el-tag>
                  <span class="section-desc">以下问题为轻微瑕疵，不修正可继续提交</span>
                </div>
                <div
                  v-for="(item, index) in promptIssues"
                  :key="'prompt-' + index"
                  class="issue-item prompt"
                >
                  <div class="issue-header">
                    <div class="issue-badge prompt">
                      <el-icon><WarnTriangleFilled /></el-icon>
                      <span>提示校验</span>
                    </div>
                    <span class="issue-category">{{ item.category }}</span>
                    <span class="issue-location">第{{ item.line }}行，第{{ item.col }}列</span>
                  </div>

                  <div class="issue-content">
                    <div class="issue-problem">
                      <span class="label">问题：</span>
                      <span class="text">{{ item.problem }}</span>
                    </div>
                    <div class="issue-original">
                      <span class="label">原文：</span>
                      <span class="text" v-html="highlightText(item.original)"></span>
                    </div>
                    <div class="issue-suggestion">
                      <span class="label">建议：</span>
                      <span class="text" v-html="highlightText(item.suggestion)"></span>
                    </div>
                    <div class="issue-reason">
                      <span class="label">依据：</span>
                      <span class="text">{{ item.reason }}</span>
                    </div>
                  </div>

                  <!-- 校对操作 -->
                  <div class="issue-actions">
                    <div class="suggestion-preview">
                      <span class="preview-label">一键修正：</span>
                      <el-tag size="small" type="info">{{ item.suggestion }}</el-tag>
                    </div>
                    <div class="action-buttons">
                      <el-button size="small" type="primary" @click="applyFix(item, index, 'prompt')">
                        <el-icon><Check /></el-icon>
                        接受
                      </el-button>
                      <el-button size="small" @click="rejectFix(item, index, 'prompt')">
                        <el-icon><Close /></el-icon>
                        忽略
                      </el-button>
                      <el-button size="small" type="warning" text @click="showDetail(item)">
                        详情
                      </el-button>
                    </div>
                  </div>

                  <!-- 状态标记 -->
                  <div class="issue-status" v-if="item.status">
                    <el-tag :type="item.status === 'accepted' ? 'success' : 'info'" size="small">
                      {{ item.status === 'accepted' ? '已接受' : '已忽略' }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 批量操作栏 -->
    <div class="batch-actions" v-if="verifyResults.length > 0 && !isVerifying">
      <el-card shadow="never">
        <div class="batch-content">
          <div class="batch-info">
            <span class="mandatory-count">
              <el-icon><Lock /></el-icon>
              强制校验：<strong>{{ mandatoryErrorCount }}</strong> 项
            </span>
            <span class="prompt-count">
              <el-icon><WarnTriangleFilled /></el-icon>
              提示校验：<strong>{{ promptWarningCount }}</strong> 项
            </span>
            <span>已处理：<strong class="success-text">{{ processedCount }}</strong> 项</span>
          </div>
          <div class="batch-buttons">
            <el-button type="primary" @click="submitDocument" :disabled="!canSubmit">
              <el-icon v-if="canSubmit"><Check /></el-icon>
              <el-icon v-else><Lock /></el-icon>
              {{ canSubmit ? '提交文书' : '存在强制校验未修正' }}
            </el-button>
            <el-button @click="resetAll" :disabled="pendingCount === verifyResults.length">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 上传对话框 -->
    <el-dialog v-model="showUploadDialog" title="上传文书" width="500px">
      <el-upload
        ref="uploadRef"
        class="upload-demo"
        drag
        :auto-upload="false"
        :limit="1"
        accept=".txt,.doc,.docx,.pdf"
        :on-change="handleFileChange"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .txt, .doc, .docx, .pdf 格式文件
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmUpload">确认上传</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="问题详情" width="600px">
      <div v-if="currentDetail" class="detail-content">
        <el-alert
          v-if="currentDetail.verifyType === 'mandatory'"
          title="强制校验项"
          type="error"
          :description="'此问题属于强制校验范畴，不修正将无法提交文书。'"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-alert
          v-else
          title="提示校验项"
          type="warning"
          :description="'此问题属于提示校验范畴，不修正可继续提交。'"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-descriptions :column="1" border>
          <el-descriptions-item label="校验类型">
            <el-tag :type="currentDetail.verifyType === 'mandatory' ? 'danger' : 'warning'">
              {{ currentDetail.verifyType === 'mandatory' ? '强制校验' : '提示校验' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="问题分类">{{ currentDetail.category }}</el-descriptions-item>
          <el-descriptions-item label="问题描述">{{ currentDetail.problem }}</el-descriptions-item>
          <el-descriptions-item label="位置">第{{ currentDetail.line }}行，第{{ currentDetail.col }}列</el-descriptions-item>
          <el-descriptions-item label="原文">{{ currentDetail.original }}</el-descriptions-item>
          <el-descriptions-item label="建议修改">{{ currentDetail.suggestion }}</el-descriptions-item>
          <el-descriptions-item label="问题原因">{{ currentDetail.reason }}</el-descriptions-item>
          <el-descriptions-item label="规范依据">
            <span v-if="currentDetail.rule">{{ currentDetail.rule }}</span>
            <span v-else class="no-rule">暂无规范依据</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button v-if="currentDetail?.verifyType === 'mandatory'" type="primary" @click="applyFromDetail">接受修正</el-button>
        <el-button v-else type="primary" @click="applyFromDetail">接受</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Upload,
  Document,
  Search,
  CloseBold,
  WarnTriangleFilled,
  CircleCheck,
  Check,
  Close,
  Loading,
  RefreshLeft,
  UploadFilled,
  MagicStick,
  ArrowUp,
  ArrowDown,
  Select,
  ArrowRight,
  Lock,
  WarningFilled,
  Key
} from '@element-plus/icons-vue'

// 状态
const documentContent = ref('')
const documentType = ref('prosecution')
const isVerifying = ref(false)
const verifyResults = ref([])
const filterType = ref('all')
const showUploadDialog = ref(false)
const showDetailDialog = ref(false)
const currentDetail = ref(null)
const uploadRef = ref(null)
const uploadedFile = ref(null)

// 悬浮窗相关状态
const showFloatPanel = ref(false)
const currentIssueIndex = ref(0)
const floatPanelTimer = ref(null)

// 待处理的问题列表
const pendingIssues = computed(() => {
  return verifyResults.value.filter(r => !r.status)
})

// 当前显示的问题
const currentIssue = computed(() => {
  return pendingIssues.value[currentIssueIndex.value]
})

// 强制校验统计
const mandatoryErrorCount = computed(() => 
  verifyResults.value.filter(r => r.verifyType === 'mandatory' && !r.status).length
)

// 提示校验统计
const promptWarningCount = computed(() => 
  verifyResults.value.filter(r => r.verifyType === 'prompt' && !r.status).length
)

// 已修正统计
const passedCount = computed(() => 
  verifyResults.value.filter(r => r.status === 'accepted').length
)

// 通过率
const passRate = computed(() => {
  if (verifyResults.value.length === 0) return 100
  const total = verifyResults.value.length
  const resolved = verifyResults.value.filter(r => r.status).length
  return Math.round((resolved / total) * 100)
})

// 是否可以提交
const canSubmit = computed(() => mandatoryErrorCount.value === 0)

// 待处理/已接受/已忽略数量
const pendingCount = computed(() => verifyResults.value.filter(r => !r.status).length)
const processedCount = computed(() => verifyResults.value.filter(r => r.status).length)

// 分离强制校验和提示校验
const mandatoryIssues = computed(() => 
  verifyResults.value.filter(r => r.verifyType === 'mandatory')
)

const promptIssues = computed(() => 
  verifyResults.value.filter(r => r.verifyType === 'prompt')
)

// 过滤后的结果
const filteredResults = computed(() => {
  if (filterType.value === 'all') return verifyResults.value
  return verifyResults.value.filter(r => r.verifyType === filterType.value)
})

// 加载示例文书
const loadSampleDocument = () => {
  documentContent.value = `起诉书

被告人张某某，男，1985年3月15日生，汉族，初中文化，某某省某某市人，住某某市某某区某某路某某号。因涉嫌盗窃罪，于2026年1月10日被刑事拘留，同年1月17日被逮捕。

本案由某某市公安局侦查终结，以被告人张某某涉嫌盗窃罪，向本院移送审查起诉。本院受理后，已依法告知被告人有权委托辩护人，并依法讯问了被告人，审查了全部案件材料。

经依法审查查明：

2025年12月25日凌晨2时许，被告人张某某在某某市某某区某某商场内，趁商场无人之机，采用撬锁手段进入商场，窃得现金人民币15000余元及香烟等物品若干。赃物已部分追回。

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
  ElMessage.success('已加载示例起诉书')
}

// 强制校验规则
const mandatoryRules = [
  { pattern: /缺少.{0,20}要素/, category: '核心要素遗漏', problem: '文书核心要素缺失', reason: '文书缺少必要的核心要素，将影响案件质量和法律效力' },
  { pattern: /缺少.{0,10}章/, category: '审批程序缺失', problem: '缺少必要的审批盖章', reason: '文书缺少审批程序或公章，程序不合法' },
  { pattern: /引用.{0,5}错误/, category: '法条严重错误', problem: '法律条款引用错误', reason: '法条引用错误将导致适用法律不当' },
  { pattern: /缺少.{0,10}被告人/, category: '当事人信息缺失', problem: '被告人信息不完整', reason: '缺少被告人基本信息' },
  { pattern: /缺少.{0,10}检察院/, category: '机关信息缺失', problem: '检察院名称缺失', reason: '文书缺少管辖检察院名称' },
  { pattern: /缺少.{0,10}日期/, category: '关键信息缺失', problem: '日期信息缺失', reason: '缺少文书关键日期' }
]

// 开始校验
const startVerify = async () => {
  if (!documentContent.value.trim()) {
    ElMessage.warning('请输入文书内容')
    return
  }

  isVerifying.value = true
  verifyResults.value = []

  // 模拟智能校验过程
  await new Promise(resolve => setTimeout(resolve, 2000))

  const results = []
  const lines = documentContent.value.split('\n')
  const content = documentContent.value

  // 强制校验项检查
  // 1. 核心要素遗漏 - 缺少当事人信息
  if (!content.includes('被告人') || !content.includes('男') && !content.includes('女')) {
    const lineIdx = lines.findIndex(l => l.includes('起诉书'))
    results.push({
      verifyType: 'mandatory',
      category: '核心要素遗漏',
      problem: '被告人基本信息不完整',
      line: lineIdx + 1,
      col: 1,
      original: '（被告人信息不完整）',
      suggestion: '补充完整被告人信息：姓名、性别、出生日期、民族、籍贯、住址',
      reason: '刑事起诉书必须包含被告人完整的基本信息',
      rule: '《人民检察院刑事诉讼法律文书格式样本》',
      status: null
    })
  }

  // 2. 审批程序缺失 - 缺少检察院名称
  if (!content.includes('人民检察院') && !content.includes('检察院')) {
    const lineIdx = lines.findIndex(l => l.includes('此致'))
    results.push({
      verifyType: 'mandatory',
      category: '审批程序缺失',
      problem: '缺少管辖检察院名称',
      line: lineIdx + 1,
      col: 1,
      original: '此致\n\n某某市人民检察院',
      suggestion: '此致\n某某市人民检察院',
      reason: '起诉书必须写明管辖检察院名称',
      rule: '《刑事诉讼法》第一百五十二条',
      status: null
    })
  }

  // 3. 法条严重错误 - 法条格式错误
  if (content.includes('第二百六十四条之规定')) {
    const lineIdx = lines.findIndex(l => l.includes('第二百六十四条'))
    results.push({
      verifyType: 'mandatory',
      category: '法条引用错误',
      problem: '盗窃罪法条引用格式不规范',
      line: lineIdx + 1,
      col: content.indexOf('第二百六十四条') + 1,
      original: '《中华人民共和国刑法》第二百六十四条之规定',
      suggestion: '《中华人民共和国刑法》第二百六十四条',
      reason: '法条引用不应使用"之规定"后缀，应直接引用条款号',
      rule: '《法律文书引用法规规范》',
      status: null
    })
  }

  // 4. 关键信息缺失 - 金额格式不规范
  if (content.includes('15000余元') || content.includes('00余元')) {
    const lineIdx = lines.findIndex(l => l.includes('00余元'))
    results.push({
      verifyType: 'mandatory',
      category: '关键信息缺失',
      problem: '金额表述不符合财务规范',
      line: lineIdx + 1,
      col: lines[lineIdx]?.indexOf('00余元') + 1 || 1,
      original: '15000余元',
      suggestion: '15,000元（或：人民币一万五千元）',
      reason: '金额应使用标准数字格式，明确币种',
      rule: '《检察机关公文格式规范》',
      status: null
    })
  }

  // 提示校验项检查
  // 1. 时间表述不规范
  if (content.includes('同年')) {
    const lineIdx = lines.findIndex(l => l.includes('同年'))
    results.push({
      verifyType: 'prompt',
      category: '时间表述',
      problem: '时间应使用完整年份',
      line: lineIdx + 1,
      col: lines[lineIdx]?.indexOf('同年') + 1 || 1,
      original: '同年1月17日',
      suggestion: '2026年1月17日',
      reason: '时间应使用完整年份，避免歧义',
      rule: '《检察机关法律文书规范》',
      status: null
    })
  }

  // 2. 语言表述问题
  if (content.includes('趁商场无人之机')) {
    const lineIdx = lines.findIndex(l => l.includes('趁商场无人之机'))
    results.push({
      verifyType: 'prompt',
      category: '表述规范',
      problem: '语言表述略显口语化',
      line: lineIdx + 1,
      col: 1,
      original: '趁商场无人之机',
      suggestion: '趁工作人员不备之机',
      reason: '"趁...之机"表述不够严谨',
      rule: '《起诉书撰写规范》',
      status: null
    })
  }

  // 3. 用语规范问题
  if (content.includes('供认不讳')) {
    const lineIdx = lines.findIndex(l => l.includes('供认不讳'))
    results.push({
      verifyType: 'prompt',
      category: '法律用语',
      problem: '用语表述不够准确',
      line: lineIdx + 1,
      col: lines[lineIdx]?.indexOf('供认不讳') + 1 || 1,
      original: '被告人亦供认不讳',
      suggestion: '被告人均供认属实',
      reason: '"供认不讳"表述略显绝对化',
      rule: '《起诉书格式规范》',
      status: null
    })
  }

  // 4. 格式微调
  if (content.includes('附注：')) {
    const lineIdx = lines.findIndex(l => l.includes('附注：'))
    results.push({
      verifyType: 'prompt',
      category: '格式规范',
      problem: '附注部分格式需调整',
      line: lineIdx + 1,
      col: 1,
      original: '附注：',
      suggestion: '附：',
      reason: '"附注"应改为"附"，更符合文书规范',
      rule: '《法律文书格式规范》',
      status: null
    })
  }

  // 5. 数字格式建议
  if (content.includes('一二三') || content.includes('三份') && !content.includes('3')) {
    const lineIdx = lines.findIndex(l => l.match(/一.*份/) || l.match(/三.*份/))
    if (lineIdx >= 0) {
      results.push({
        verifyType: 'prompt',
        category: '数字格式',
        problem: '建议使用阿拉伯数字',
        line: lineIdx + 1,
        col: 1,
        original: content.match(/一二三|三份/)?.[0] || '一、二、三',
        suggestion: '1、2、3 或 一、二、三',
        reason: '序号格式应统一',
        rule: '《公文格式规范》',
        status: null
      })
    }
  }

  verifyResults.value = results
  isVerifying.value = false

  if (results.length === 0) {
    ElMessage.success('文书校验通过！')
  } else {
    const mandatoryCount = results.filter(r => r.verifyType === 'mandatory').length
    const promptCount = results.filter(r => r.verifyType === 'prompt').length
    
    let msg = `发现 ${results.length} 处问题`
    if (mandatoryCount > 0) {
      msg += `（强制校验 ${mandatoryCount} 项，提示校验 ${promptCount} 项）`
      ElMessage.error(msg + '，请先修正强制校验项')
    } else {
      msg += `（提示校验 ${promptCount} 项）`
      ElMessage.warning(msg)
    }
    
    // 自动显示悬浮窗
    showFloatPanel.value = true
    currentIssueIndex.value = 0
  }
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  if (percentage >= 40) return '#f56c6c'
  return '#909399'
}

// 高亮显示文本
const highlightText = (text) => {
  if (!text) return ''
  return `<span style="color: #409eff; font-weight: bold;">${text}</span>`
}

// 接受修正（强制校验需要确认）
const applyFix = (item, index, type) => {
  if (item.verifyType === 'mandatory') {
    ElMessageBox.confirm(
      `确定接受以下强制校验修正吗？\n\n问题：${item.problem}\n修正内容：${item.original} → ${item.suggestion}\n\n此为强制校验项，修正后将确保文书符合规范。`,
      '强制校验修正确认',
      {
        confirmButtonText: '确认修正',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    ).then(() => {
      item.status = 'accepted'
      ElMessage.success('已接受强制校验修正')
    }).catch(() => {})
  } else {
    item.status = 'accepted'
    ElMessage.success('已接受此修正建议')
  }
}

// 拒绝修正
const rejectFix = (item, index, type) => {
  item.status = 'rejected'
  ElMessage.info('已忽略此问题')
}

// 查看详情
const showDetail = (item) => {
  currentDetail.value = item
  showDetailDialog.value = true
}

// 从详情应用修改（强制校验需要确认）
const applyFromDetail = () => {
  if (currentDetail.value) {
    const item = currentDetail.value
    if (item.verifyType === 'mandatory') {
      ElMessageBox.confirm(
        `确定接受以下强制校验修正吗？\n\n问题：${item.problem}\n修正内容：${item.original} → ${item.suggestion}\n\n此为强制校验项，修正后将确保文书符合规范要求。`,
        '强制校验修确定确认',
        {
          confirmButtonText: '确认修正',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        item.status = 'accepted'
        showDetailDialog.value = false
        ElMessage.success('已接受强制校验修正')
      }).catch(() => {})
    } else {
      item.status = 'accepted'
      showDetailDialog.value = false
      ElMessage.success('已接受此修正建议')
    }
  }
}

// 提交文书
const submitDocument = () => {
  if (!canSubmit.value) {
    ElMessage.error('存在强制校验项未修正，无法提交')
    return
  }
  ElMessageBox.confirm(
    `确定要提交文书吗？\n强制校验：0 项（已全部修正）\n提示校验：${promptWarningCount.value} 项`,
    '确认提交',
    {
      confirmButtonText: '确认提交',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(() => {
    ElMessage.success('文书提交成功！')
  }).catch(() => {})
}

// 重置所有
const resetAll = () => {
  verifyResults.value.forEach(r => {
    r.status = null
  })
  ElMessage.info('已重置所有校验结果')
}

// 处理文件上传
const handleFileChange = (file) => {
  uploadedFile.value = file
  const reader = new FileReader()
  reader.onload = (e) => {
    documentContent.value = e.target?.result || ''
    ElMessage.success('文件内容已加载')
  }
  reader.readAsText(file.raw)
}

// 确认上传
const confirmUpload = () => {
  if (uploadedFile.value) {
    showUploadDialog.value = false
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.warning('请先选择文件')
  }
}

// 内容变化时关闭悬浮窗
const onContentChange = () => {
  if (floatPanelTimer.value) {
    clearTimeout(floatPanelTimer.value)
  }
  floatPanelTimer.value = setTimeout(() => {
    showFloatPanel.value = false
  }, 2000)
}

// 关闭悬浮窗
const closeFloatPanel = () => {
  showFloatPanel.value = false
  currentIssueIndex.value = 0
}

// 上一条
const prevIssue = () => {
  if (currentIssueIndex.value > 0) {
    currentIssueIndex.value--
  }
}

// 下一条
const nextIssue = () => {
  if (currentIssueIndex.value < pendingIssues.value.length - 1) {
    currentIssueIndex.value++
  }
}

// 接受当前问题（强制校验需要确认）
const acceptCurrentIssue = () => {
  if (currentIssue.value) {
    const item = currentIssue.value
    if (item.verifyType === 'mandatory') {
      ElMessageBox.confirm(
        `确定接受以下强制校验修正吗？\n\n问题：${item.problem}\n修正内容：${item.original} → ${item.suggestion}\n\n此为强制校验项，修正后将确保文书符合规范。`,
        '强制校验修正确认',
        {
          confirmButtonText: '确认修正',
          cancelButtonText: '取消',
          type: 'warning',
          dangerouslyUseHTMLString: true
        }
      ).then(() => {
        item.status = 'accepted'
        ElMessage.success('已接受强制校验修正')
        if (pendingIssues.value.length > 0) {
          currentIssueIndex.value = Math.min(currentIssueIndex.value, pendingIssues.value.length - 1)
        }
        if (pendingIssues.value.length === 0) {
          showFloatPanel.value = false
        }
      }).catch(() => {})
    } else {
      item.status = 'accepted'
      ElMessage.success('已接受此修正建议')
      if (pendingIssues.value.length > 0) {
        currentIssueIndex.value = Math.min(currentIssueIndex.value, pendingIssues.value.length - 1)
      }
      if (pendingIssues.value.length === 0) {
        showFloatPanel.value = false
      }
    }
  }
}

// 忽略当前问题（仅提示校验可忽略）
const ignoreCurrentIssue = () => {
  if (currentIssue.value) {
    if (currentIssue.value.verifyType === 'mandatory') {
      ElMessage.warning('强制校验项不能忽略，必须修正')
      return
    }
    currentIssue.value.status = 'rejected'
    ElMessage.info('已忽略此问题')
    if (pendingIssues.value.length > 0) {
      currentIssueIndex.value = Math.min(currentIssueIndex.value, pendingIssues.value.length - 1)
    }
    if (pendingIssues.value.length === 0) {
      showFloatPanel.value = false
    }
  }
}

// 显示问题详情
const showIssueDetail = () => {
  if (currentIssue.value) {
    showDetailDialog.value = true
  }
}

// 全部接受（强制校验需要确认）
const acceptAllIssues = () => {
  const mandatoryIssues = pendingIssues.value.filter(issue => issue.verifyType === 'mandatory')
  const promptIssues = pendingIssues.value.filter(issue => issue.verifyType === 'prompt')
  
  if (mandatoryIssues.length > 0) {
    // 显示强制校验修正确认对话框
    const issuesList = mandatoryIssues.map((item, idx) => 
      `<li style="text-align:left;margin-bottom:8px;">
        <strong>${idx + 1}. ${item.problem}</strong><br/>
        <span style="color:#f56c6c;text-decoration:line-through;">${item.original}</span> → 
        <span style="color:#67c23a;">${item.suggestion}</span>
      </li>`
    ).join('')
    
    ElMessageBox.confirm(
      `<div style="text-align:left;">
        <p style="margin-bottom:10px;">确定接受以下 <strong>${mandatoryIssues.length} 项强制校验</strong> 修正吗？</p>
        <ul style="margin:0;padding-left:20px;">${issuesList}</ul>
        ${promptIssues.length > 0 ? `<p style="margin-top:15px;">同时将接受 <strong>${promptIssues.length} 项提示校验</strong> 修正。</p>` : ''}
        <p style="margin-top:15px;color:#909399;font-size:12px;">此为强制校验项，修正后将确保文书符合规范要求。</p>
      </div>`,
      '批量强制校验修正确认',
      {
        confirmButtonText: '确认全部修正',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    ).then(() => {
      pendingIssues.value.forEach(issue => {
        issue.status = 'accepted'
      })
      ElMessage.success(`已接受全部 ${pendingIssues.value.length} 处修正建议`)
      showFloatPanel.value = false
    }).catch(() => {})
  } else {
    // 只有提示校验时直接接受
    pendingIssues.value.forEach(issue => {
      issue.status = 'accepted'
    })
    ElMessage.success(`已接受全部 ${pendingIssues.value.length} 处修正建议`)
    showFloatPanel.value = false
  }
}

// 全部忽略（仅提示校验）
const ignoreAllPromptIssues = () => {
  const promptIssues = pendingIssues.value.filter(issue => issue.verifyType === 'prompt')
  const mandatoryCount = pendingIssues.value.filter(issue => issue.verifyType === 'mandatory').length
  
  if (mandatoryCount > 0) {
    ElMessage.error('存在强制校验项未修正，不能批量忽略')
    return
  }
  
  promptIssues.forEach(issue => {
    issue.status = 'rejected'
  })
  ElMessage.info(`已忽略 ${promptIssues.length} 处提示校验项`)
  showFloatPanel.value = false
}

// 应用并关闭
const applyAndClose = () => {
  // 检查是否有强制校验项
  const hasMandatory = pendingIssues.value.some(issue => issue.verifyType === 'mandatory')
  
  if (hasMandatory) {
    // 强制校验需要确认
    acceptAllIssues()
  } else {
    // 只有提示校验直接接受
    pendingIssues.value.forEach(issue => {
      issue.status = 'accepted'
    })
    ElMessage.success(`已接受全部 ${pendingIssues.value.length} 处修正建议`)
    showFloatPanel.value = false
  }
}
</script>

<style scoped>
.document-verify-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-tools {
  display: flex;
  gap: 12px;
  align-items: center;
}

.editor-section {
  margin-bottom: 20px;
}

.editor-wrapper {
  margin-top: 12px;
  position: relative;
}

.document-editor :deep(.el-textarea__inner) {
  font-family: 'SimSun', '宋体', serif;
  font-size: 15px;
  line-height: 1.8;
  resize: vertical;
  padding-bottom: 200px; /* 为悬浮窗留出空间 */
}

/* AI 悬浮校验面板 */
.ai-float-panel {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 520px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15), 0 0 1px rgba(0, 0, 0, 0.1);
  z-index: 100;
  overflow: hidden;
}

.float-panel-enter-active,
.float-panel-leave-active {
  transition: all 0.3s ease;
}

.float-panel-enter-from,
.float-panel-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(20px);
}

.float-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.float-title {
  display: flex;
  align-items: center;
  font-weight: 600;
  font-size: 15px;
}

.ai-icon {
  margin-right: 8px;
  font-size: 18px;
}

.float-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.issue-counter {
  font-size: 13px;
  opacity: 0.9;
  margin-right: 8px;
}

.float-actions .el-button {
  color: #fff;
  opacity: 0.9;
}

.float-actions .el-button:hover {
  opacity: 1;
  background: rgba(255, 255, 255, 0.2);
}

.float-content {
  padding: 16px;
}

.issue-location {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.location-tag {
  background: #f0f2f5;
  color: #606266;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.category-tag {
  background: #ecf5ff;
  color: #409eff;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.category-tag.mandatory {
  background: #fde2e2;
  color: #f56c6c;
  border: 1px solid #f5c6c6;
}

.category-tag.prompt {
  background: #fdf6ec;
  color: #e6a23c;
  border: 1px solid #faecd8;
}

/* 强制校验警告 */
.mandatory-warning {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 6px;
  margin-bottom: 12px;
  color: #f56c6c;
  font-size: 13px;
  font-weight: 500;
}

.detail-problem {
  color: #f56c6c;
  font-weight: 500;
}

.issue-detail {
  background: #f8f9fb;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.detail-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 13px;
  line-height: 1.6;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-label {
  color: #909399;
  width: 50px;
  flex-shrink: 0;
}

.detail-original {
  color: #f56c6c;
  text-decoration: line-through;
  flex: 1;
}

.detail-suggestion {
  color: #67c23a;
  font-weight: 500;
  flex: 1;
}

.detail-reason {
  color: #606266;
  flex: 1;
}

.issue-detail .detail-row.highlight {
  background: #f0f9eb;
  margin: 8px -12px;
  padding: 8px 12px;
  border-radius: 4px;
}

.float-footer {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.float-toolbar {
  display: flex;
  justify-content: space-between;
  padding: 10px 16px;
  background: #f5f7fa;
  border-top: 1px solid #ebeef5;
}

/* 校验结果区域 */
.results-section {
  margin-bottom: 20px;
}

.summary-card {
  height: 100%;
}

.summary-content {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.summary-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.summary-icon.mandatory {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.summary-icon.prompt {
  background: linear-gradient(135deg, #e6a23c, #f5c97a);
}

.summary-icon.success {
  background: linear-gradient(135deg, #67c23a, #95d475);
}

.summary-info {
  text-align: center;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.summary-label {
  font-size: 12px;
  color: #909399;
}

.summary-progress {
  text-align: center;
  margin-bottom: 16px;
}

.pass-rate-text {
  display: block;
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

/* 提交状态 */
.submit-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
}

.submit-status.can-submit {
  background: linear-gradient(135deg, #e6f7ed, #d4f5e4);
  color: #67c23a;
  border: 1px solid #c8e6cb;
}

.submit-status.cannot-submit {
  background: linear-gradient(135deg, #fef0f0, #fde2e2);
  color: #f56c6c;
  border: 1px solid #f5c6c6;
}

.submit-status .status-icon {
  font-size: 20px;
}

.results-card {
  min-height: 400px;
}

.filter-tools {
  display: flex;
  gap: 8px;
}

.verifying-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  gap: 16px;
  color: #606266;
  font-size: 16px;
}

.verifying-status .el-icon {
  font-size: 48px;
  color: #409eff;
}

.no-issues {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  gap: 16px;
  color: #67c23a;
  font-size: 16px;
}

/* 问题列表 */
.issues-list {
  max-height: 500px;
  overflow-y: auto;
}

.issue-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  position: relative;
  transition: all 0.2s;
}

.issue-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.issue-item.mandatory {
  border-left: 4px solid #f56c6c;
}

.issue-item.prompt {
  border-left: 4px solid #e6a23c;
}

.issue-item.mandatory .issue-badge.mandatory {
  background: #fef0f0;
  color: #f56c6c;
  border-color: #fde2e2;
}

.issue-item.prompt .issue-badge.prompt {
  background: #fdf6ec;
  color: #e6a23c;
  border-color: #faecd8;
}

.issue-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.issue-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid;
  font-size: 12px;
  font-weight: 600;
}

.issue-category {
  font-size: 13px;
  color: #606266;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
}

.issue-location {
  font-size: 12px;
  color: #909399;
  margin-left: auto;
}

.issue-content {
  margin-bottom: 12px;
}

.issue-problem {
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.6;
  padding: 8px 12px;
  background: #fef0f0;
  border-radius: 4px;
  border-left: 3px solid #f56c6c;
}

.issue-item.prompt .issue-problem {
  background: #fdf6ec;
  border-left-color: #e6a23c;
}

.issue-original,
.issue-suggestion,
.issue-reason {
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.6;
}

.label {
  color: #909399;
  font-weight: 500;
}

.text {
  color: #303133;
}

.issue-suggestion .text {
  color: #67c23a;
}

/* 问题区域分组 */
.issues-section {
  margin-bottom: 20px;
}

.issues-section:last-child {
  margin-bottom: 0;
}

.issues-section .section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 8px;
  margin-bottom: 12px;
  font-weight: 600;
}

.mandatory-section .section-header {
  background: #fef0f0;
  color: #f56c6c;
}

.prompt-section .section-header {
  background: #fdf6ec;
  color: #e6a23c;
}

.section-desc {
  font-size: 12px;
  font-weight: normal;
  color: #909399;
  margin-left: auto;
}

.issue-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px dashed #ebeef5;
}

.suggestion-preview {
  display: flex;
  align-items: center;
  gap: 8px;
}

.preview-label {
  font-size: 12px;
  color: #909399;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.issue-status {
  position: absolute;
  top: 12px;
  right: 12px;
}

/* 批量操作栏 */
.batch-actions {
  position: sticky;
  bottom: 20px;
}

.batch-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.batch-info {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #606266;
}

.mandatory-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #f56c6c;
}

.prompt-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #e6a23c;
}

.success-text {
  color: #67c23a;
}

.info-text {
  color: #909399;
}

.batch-buttons {
  display: flex;
  gap: 12px;
}

/* 详情对话框 */
.detail-content {
  padding: 12px 0;
}

.no-rule {
  color: #c0c4cc;
  font-style: italic;
}

/* 上传 */
.upload-demo {
  text-align: center;
  padding: 20px 0;
}

.el-upload__tip {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}
</style>
