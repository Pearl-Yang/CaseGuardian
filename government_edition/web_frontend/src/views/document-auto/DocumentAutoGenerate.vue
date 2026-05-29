<template>
  <div class="document-generate-container">
    <!-- 左侧：案件列表和文书模板 -->
    <div class="left-panel">
      <!-- 顶部搜索区域 -->
      <div class="search-section">
        <el-input
          v-model="caseSearchKeyword"
          placeholder="搜索案件..."
          clearable
          @input="handleCaseSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <!-- 案件实例区域 -->
      <div class="case-list">
        <div class="section-title">案件实例</div>
        
        <div
          v-for="caseItem in filteredCaseList"
          :key="caseItem.id"
          class="case-item"
          :class="{ active: selectedCaseId === caseItem.id }"
          @click="handleSelectCase(caseItem)"
        >
          <div class="case-item-header">
            <div class="case-item-info">
              <span class="case-no">{{ caseItem.caseNo }}</span>
              <span class="case-name">{{ caseItem.caseName }}</span>
              <el-tag size="small" :type="caseItem.caseType === '刑事案件' ? 'danger' : caseItem.caseType === '民事案件' ? 'success' : 'warning'">
                {{ caseItem.caseType }}
              </el-tag>
            </div>
            <el-icon class="expand-icon" :class="{ expanded: expandedCases.includes(caseItem.id) }">
              <ArrowRight />
            </el-icon>
          </div>

          <!-- 展开的时段和文档类型 -->
          <div v-if="expandedCases.includes(caseItem.id)" class="case-periods">
            <div
              v-for="period in caseItem.periods"
              :key="period.code"
              class="period-item"
              :class="{ active: selectedPeriod?.caseId === caseItem.id && selectedPeriod?.period === period.code }"
              @click.stop="handleSelectPeriod(caseItem, period)"
            >
              <div class="period-header">
                <span class="period-name">{{ period.name }}</span>
                <el-tag size="small" :type="period.completed ? 'success' : 'warning'">
                  {{ period.completed ? '已完成' : '进行中' }}
                </el-tag>
              </div>
              
              <!-- 该时段的文档类型 -->
              <div class="period-doc-types">
                <div
                  v-for="docType in period.documentTypes"
                  :key="docType.code"
                  class="doc-type-item"
                  :class="{ 
                    active: selectedDocType?.caseId === caseItem.id && 
                             selectedDocType?.period === period.code && 
                             selectedDocType?.docType === docType.code,
                    completed: docType.hasGenerated
                  }"
                  @click.stop="handleSelectDocType(caseItem, period, docType)"
                >
                  <el-icon class="doc-type-icon">
                    <component :is="docType.hasGenerated ? 'Check' : 'Document'" />
                  </el-icon>
                  <span class="doc-type-name">{{ docType.name }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-if="filteredCaseList.length === 0" description="暂无案件" />
      </div>

      <!-- 文书模板库 -->
      <div class="template-library">
        <div class="section-title">文书模板库</div>
        
        <!-- 模板类型筛选 -->
        <div class="template-filter">
          <el-select v-model="templateTypeFilter" placeholder="筛选模板类型" clearable size="small">
            <el-option label="全部" value="" />
            <el-option label="刑事类" value="criminal" />
            <el-option label="民事类" value="civil" />
            <el-option label="行政类" value="administrative" />
            <el-option label="通用类" value="common" />
          </el-select>
        </div>
        
        <!-- 模板列表 -->
        <div class="template-list">
          <div
            v-for="template in filteredTemplates"
            :key="template.id"
            class="template-item"
            :class="{ active: selectedTemplate?.id === template.id }"
            @click="handleSelectTemplate(template)"
          >
            <div class="template-icon" :style="{ background: getTemplateColor(template.category) }">
              <el-icon><Document /></el-icon>
            </div>
            <div class="template-content">
              <span class="template-name">{{ template.templateName }}</span>
              <span class="template-category-tag">{{ template.category }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 中间：文书编辑和预览区 -->
    <div class="center-panel">
      <!-- 当前选择信息 -->
      <div class="current-selection-info" v-if="selectedDocType || selectedTemplate">
        <div class="selection-breadcrumb">
          <template v-if="selectedDocType">
            <span class="breadcrumb-item">{{ currentCaseName }}</span>
            <el-icon><ArrowRight /></el-icon>
            <span class="breadcrumb-item">{{ currentPeriodName }}</span>
            <el-icon><ArrowRight /></el-icon>
            <span class="breadcrumb-item current">{{ currentDocTypeName }}</span>
          </template>
          <template v-else-if="selectedTemplate">
            <span class="breadcrumb-item current">模板: {{ selectedTemplate.templateName }}</span>
          </template>
        </div>
        <div class="selection-actions">
          <el-button type="primary" @click="handleGenerate" :loading="generating">
            <el-icon><MagicStick /></el-icon>
            生成文书
          </el-button>
          <el-button @click="handleSaveDocument" :disabled="!previewContent">
            <el-icon><FolderOpened /></el-icon>
            保存文书
          </el-button>
        </div>
      </div>

      <!-- 变量填写表单 -->
      <div class="variables-section" v-if="selectedTemplate && parsedVariables.length > 0">
        <div class="section-header">
          <span class="section-title">填写文书内容</span>
          <div class="header-actions">
            <el-button type="text" @click="handleAutoFill" :disabled="!selectedCase">
              <el-icon><Refresh /></el-icon>
              自动填充
            </el-button>
            <el-button type="text" @click="handleClearForm">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
        </div>
        
        <el-form :model="formData" label-width="130px" class="variables-form">
          <template v-for="section in parsedVariables" :key="section.name">
            <div class="section-divider">
              <el-icon><FolderOpened /></el-icon>
              {{ section.name }}
            </div>
            
            <div v-for="variable in section.variables" :key="variable.code" class="form-item">
              <el-form-item 
                :label="variable.name" 
                :required="variable.required"
              >
                <!-- 文本输入 -->
                <el-input
                  v-if="variable.type === 'text'"
                  v-model="formData[variable.code]"
                  :placeholder="variable.example || `请输入${variable.name}`"
                  clearable
                />
                
                <!-- 多行文本 -->
                <el-input
                  v-else-if="variable.type === 'textarea'"
                  v-model="formData[variable.code]"
                  type="textarea"
                  :rows="variable.height ? Math.max(4, variable.height / 40) : 5"
                  :placeholder="variable.example || `请输入${variable.name}`"
                />
                
                <!-- 日期选择 -->
                <el-date-picker
                  v-else-if="variable.type === 'date'"
                  v-model="formData[variable.code]"
                  type="date"
                  placeholder="选择日期"
                  format="YYYY年MM月DD日"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
                
                <!-- 数字输入 -->
                <el-input-number
                  v-else-if="variable.type === 'number'"
                  v-model="formData[variable.code]"
                  :min="0"
                  style="width: 100%"
                />
                
                <!-- 下拉选择 -->
                <el-select
                  v-else-if="variable.type === 'select'"
                  v-model="formData[variable.code]"
                  placeholder="请选择"
                  clearable
                  style="width: 100%"
                >
                  <el-option
                    v-for="opt in variable.options"
                    :key="opt"
                    :label="opt"
                    :value="opt"
                  />
                </el-select>
                
                <!-- 说明文字 -->
                <div v-if="variable.description" class="variable-tip">
                  <el-icon><InfoFilled /></el-icon>
                  {{ variable.description }}
                </div>
              </el-form-item>
            </div>
          </template>
        </el-form>
      </div>

      <!-- 模板预览（未选择案件时） -->
      <div class="template-preview-section" v-else-if="selectedTemplate">
        <div class="section-header">
          <span class="section-title">模板预览</span>
        </div>
        <div class="template-preview-content">
          <pre class="template-preview-text">{{ selectedTemplate.content }}</pre>
        </div>
      </div>

      <!-- 文书预览 -->
      <div class="preview-section" v-if="previewContent">
        <div class="section-header">
          <span class="section-title">文书预览</span>
          <div class="preview-actions">
            <el-button type="text" @click="handleCopyContent">
              <el-icon><CopyDocument /></el-icon>
              复制
            </el-button>
            <el-button type="text" @click="handleDownload">
              <el-icon><Download /></el-icon>
              下载
            </el-button>
            <el-button type="text" @click="handlePrint">
              <el-icon><Printer /></el-icon>
              打印
            </el-button>
          </div>
        </div>
        
        <div class="document-preview-wrapper">
          <div class="document-paper">
            <pre class="document-content">{{ previewContent }}</pre>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-if="!selectedDocType && !selectedTemplate">
        <el-icon size="80" color="#c0c4cc"><Document /></el-icon>
        <p>请从左侧选择案件或文书模板</p>
        <p class="hint">选择案件后可选择具体文档类型进行生成</p>
        <p class="hint">或直接选择模板库中的模板进行文书生成</p>
      </div>
    </div>

    <!-- 右侧：参考文档区 -->
    <div class="right-panel">
      <div class="reference-header">
        <span class="panel-title">参考文档</span>
        <el-tag size="small" type="info">{{ referenceDocs.length }} 份</el-tag>
      </div>

      <!-- 参考文档列表 -->
      <div class="reference-list">
        <div
          v-for="doc in referenceDocs"
          :key="doc.id"
          class="reference-item"
          :class="{ active: selectedReferenceDoc?.id === doc.id }"
          @click="handleSelectReferenceDoc(doc)"
        >
          <div class="reference-item-header">
            <el-icon class="doc-icon"><Document /></el-icon>
            <div class="doc-info">
              <span class="doc-name">{{ doc.name }}</span>
              <span class="doc-meta">{{ doc.period }} · {{ doc.updateTime }}</span>
            </div>
          </div>
          <div class="reference-preview" v-if="selectedReferenceDoc?.id === doc.id">
            <pre class="reference-content">{{ doc.content }}</pre>
          </div>
        </div>

        <el-empty v-if="referenceDocs.length === 0" description="暂无参考文档" />
      </div>

      <!-- 参考文档操作 -->
      <div class="reference-actions" v-if="selectedReferenceDoc">
        <el-button type="primary" plain @click="handleUseAsTemplate">
          <el-icon><DocumentCopy /></el-icon>
          引用此文档格式
        </el-button>
        <el-button @click="handleViewFullDoc">
          <el-icon><View /></el-icon>
          查看完整内容
        </el-button>
      </div>
    </div>

    <!-- 文档详情抽屉 -->
    <el-drawer
      v-model="docDetailDrawerVisible"
      :title="selectedReferenceDoc?.name || '文档详情'"
      direction="rtl"
      size="50%"
    >
      <div class="doc-detail-content" v-if="selectedReferenceDoc">
        <div class="doc-detail-meta">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="案件">{{ currentCaseName }}</el-descriptions-item>
            <el-descriptions-item label="时段">{{ selectedReferenceDoc.period }}</el-descriptions-item>
            <el-descriptions-item label="文书类型">{{ selectedReferenceDoc.name }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ selectedReferenceDoc.updateTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="doc-detail-body">
          <pre>{{ selectedReferenceDoc.content }}</pre>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

export default defineComponent({
  name: 'DocumentAutoGenerate',
  
  setup() {
    // 搜索相关
    const caseSearchKeyword = ref('')
    const templateTypeFilter = ref('')
    
    // 案件列表
    const caseList = ref([])
    const selectedCaseId = ref(null)
    const selectedCase = ref(null)
    const expandedCases = ref([])
    
    // 选择状态
    const selectedPeriod = ref(null)
    const selectedDocType = ref(null)
    
    // 模板相关
    const templates = ref([])
    const selectedTemplate = ref(null)
    
    // 表单数据
    const formData = ref({})
    const previewContent = ref('')
    const generating = ref(false)
    
    // 参考文档
    const referenceDocs = ref([])
    const selectedReferenceDoc = ref(null)
    const docDetailDrawerVisible = ref(false)

    // ==================== 演示数据 - 案件实例 ====================
    const demoCaseList = [
      {
        id: 'case_001',
        caseNo: '（2026）京朝刑初字第015号',
        caseName: '张三盗窃罪案',
        caseType: '刑事案件',
        suspect: '张三',
        victim: '李某某、王某某',
        amount: 26000,
        filingDate: '2026-01-20',
        prosecutor: '李检察官',
        periods: [
          {
            code: 'INVESTIGATION',
            name: '侦查阶段',
            completed: true,
            documentTypes: [
              { code: 'DETENTION_RECORD', name: '拘留证', hasGenerated: true },
              { code: 'ARREST_WARRANT', name: '批准逮捕决定书', hasGenerated: true },
              { code: 'SEARCH_RECORD', name: '搜查笔录', hasGenerated: true },
              { code: 'INTERROGATION_RECORD', name: '讯问笔录', hasGenerated: true }
            ]
          },
          {
            code: 'PROSECUTION',
            name: '审查起诉阶段',
            completed: true,
            documentTypes: [
              { code: 'INDICTMENT_OPINION', name: '起诉意见书', hasGenerated: true },
              { code: 'CASE_REVIEW_REPORT', name: '审查报告', hasGenerated: false },
              { code: 'INDICTMENT', name: '起诉书', hasGenerated: false }
            ]
          },
          {
            code: 'TRIAL',
            name: '审判阶段',
            completed: false,
            documentTypes: [
              { code: 'COURT_SUMMONS', name: '出庭通知书', hasGenerated: false },
              { code: 'TRIAL_RECORD', name: '庭审笔录', hasGenerated: false },
              { code: 'CRIMINAL_JUDGMENT', name: '刑事判决书', hasGenerated: false }
            ]
          }
        ]
      },
      {
        id: 'case_002',
        caseNo: '（2026）京朝民初字第089号',
        caseName: '李四合同纠纷案',
        caseType: '民事案件',
        suspect: '北京某某科技有限公司',
        victim: '李四',
        amount: 500000,
        filingDate: '2026-02-01',
        prosecutor: '',
        periods: [
          {
            code: 'FILING',
            name: '受理阶段',
            completed: true,
            documentTypes: [
              { code: 'CASE_FILING', name: '立案登记表', hasGenerated: true },
              { code: 'ACCEPTANCE_NOTICE', name: '受理案件通知书', hasGenerated: true }
            ]
          },
          {
            code: 'TRIAL',
            name: '审理阶段',
            completed: true,
            documentTypes: [
              { code: 'SUMMONS', name: '应诉通知书', hasGenerated: true },
              { code: 'DEFENSE', name: '答辩状', hasGenerated: true },
              { code: 'TRIAL_PREP', name: '庭前准备', hasGenerated: false }
            ]
          },
          {
            code: 'ADJUDICATION',
            name: '裁判阶段',
            completed: false,
            documentTypes: [
              { code: 'CIVIL_JUDGMENT', name: '民事判决书', hasGenerated: false },
              { code: 'APPEAL', name: '上诉状', hasGenerated: false }
            ]
          }
        ]
      },
      {
        id: 'case_003',
        caseNo: '（2026）京朝行初字第023号',
        caseName: '王五行政处罚复议案',
        caseType: '行政案件',
        suspect: '王五',
        victim: '',
        amount: 10000,
        filingDate: '2026-03-01',
        prosecutor: '',
        periods: [
          {
            code: 'FILING',
            name: '受理阶段',
            completed: true,
            documentTypes: [
              { code: 'CASE_FILING', name: '立案审批表', hasGenerated: true },
              { code: 'NOTICE', name: '应诉通知书', hasGenerated: true }
            ]
          },
          {
            code: 'TRIAL',
            name: '审理阶段',
            completed: false,
            documentTypes: [
              { code: 'ADMINISTRATIVE_DEFENSE', name: '行政答辩状', hasGenerated: false },
              { code: 'EVIDENCE_EXCHANGE', name: '证据交换', hasGenerated: false }
            ]
          }
        ]
      }
    ]

    // ==================== 演示数据 - 文书模板（带完整变量定义） ====================
    const demoTemplates = [
      {
        id: 1,
        templateCode: 'INDICTMENT',
        templateName: '刑事起诉书',
        category: '刑事类',
        docType: 'INDICTMENT',
        description: '检察院向法院提起公诉的标准起诉书格式',
        content: `{{courtName}}

起诉书

（{{year}}）{{caseNo}}

被告人信息：
姓名：{{defendantName}}
性别：{{defendantGender}}
年龄：{{defendantAge}}岁
民族：{{defendantEthnicity}}
住址：{{defendantAddress}}

被害人：{{victimName}}

一、犯罪事实
{{crimeFacts}}

二、案发时间地点
案发时间：{{crimeDate}}
案发地点：{{crimeLocation}}

三、涉案金额
涉案金额：{{amount}}元

四、证据清单
{{evidenceList}}

五、本院认为
{{courtOpinion}}

依照《中华人民共和国刑法》第{{legalArticle}}条之规定，提起公诉。

此致
{{courtName}}

{{prosecutor}}
{{prosecutionDate}}

（院印）`,
        variables: JSON.stringify({
          sections: [
            {
              name: '案件基本信息',
              variables: [
                { code: 'courtName', name: '法院名称', type: 'text', required: true, default: '北京市朝阳区人民法院', example: '如：北京市朝阳区人民法院' },
                { code: 'year', name: '年份', type: 'text', required: true, default: '2026', example: '如：2026' },
                { code: 'caseNo', name: '案件编号', type: 'text', required: true, example: '如：（2026）京朝刑初字第015号' }
              ]
            },
            {
              name: '被告人信息',
              variables: [
                { code: 'defendantName', name: '被告人姓名', type: 'text', required: true, example: '请输入被告人姓名' },
                { code: 'defendantGender', name: '性别', type: 'select', required: true, options: ['男', '女'], default: '男' },
                { code: 'defendantAge', name: '年龄', type: 'number', required: true, example: '请输入年龄' },
                { code: 'defendantEthnicity', name: '民族', type: 'text', required: true, default: '汉族', example: '如：汉族' },
                { code: 'defendantAddress', name: '住址', type: 'text', required: true, example: '请输入详细住址' }
              ]
            },
            {
              name: '案件详情',
              variables: [
                { code: 'victimName', name: '被害人', type: 'text', required: true, example: '请输入被害人姓名' },
                { code: 'crimeFacts', name: '犯罪事实', type: 'textarea', required: true, height: 200, description: '详细描述犯罪的时间、地点、手段、结果等', example: '请详细描述犯罪事实...' },
                { code: 'crimeDate', name: '案发时间', type: 'date', required: true },
                { code: 'crimeLocation', name: '案发地点', type: 'text', required: true, example: '请输入案发地点' },
                { code: 'amount', name: '涉案金额(元)', type: 'number', required: true, example: '请输入涉案金额' }
              ]
            },
            {
              name: '证据与法律意见',
              variables: [
                { code: 'evidenceList', name: '证据清单', type: 'textarea', required: true, height: 150, description: '列出主要证据' },
                { code: 'courtOpinion', name: '本院认为', type: 'textarea', required: true, height: 120, description: '阐述法院认定意见' },
                { code: 'legalArticle', name: '法律条文', type: 'text', required: true, default: '264', example: '如：264（盗窃罪）' }
              ]
            },
            {
              name: '署名信息',
              variables: [
                { code: 'prosecutor', name: '公诉人', type: 'text', required: true, example: '检察官：XXX' },
                { code: 'prosecutionDate', name: '起诉日期', type: 'date', required: true }
              ]
            }
          ]
        })
      },
      {
        id: 2,
        templateCode: 'CASE_REVIEW_REPORT',
        templateName: '审查报告',
        category: '刑事类',
        docType: 'CASE_REVIEW_REPORT',
        description: '案件审查过程中使用的详细工作报告',
        content: `案件审查报告

案件编号：{{caseNo}}
审查人：{{reviewer}}
审查日期：{{reviewDate}}

一、案件基本情况
{{caseBasicInfo}}

二、犯罪嫌疑人情况
姓名：{{suspectName}}
涉嫌罪名：{{crimeName}}

三、案件事实认定
{{factFindings}}

四、证据情况分析
{{evidenceAnalysis}}

五、法律适用意见
{{legalOpinion}}

六、处理建议
{{suggestion}}

七、备注事项
{{remarks}}

审查人：{{reviewer}}
{{reviewDate}}`,
        variables: JSON.stringify({
          sections: [
            {
              name: '报告基本信息',
              variables: [
                { code: 'caseNo', name: '案件编号', type: 'text', required: true, example: '如：（2026）京朝刑初字第015号' },
                { code: 'reviewer', name: '审查人', type: 'text', required: true, example: '检察官姓名' },
                { code: 'reviewDate', name: '审查日期', type: 'date', required: true }
              ]
            },
            {
              name: '案件与嫌疑人信息',
              variables: [
                { code: 'caseBasicInfo', name: '案件基本情况', type: 'textarea', required: true, height: 150, description: '简要说明案件来源、受理情况等' },
                { code: 'suspectName', name: '犯罪嫌疑人', type: 'text', required: true },
                { code: 'crimeName', name: '涉嫌罪名', type: 'text', required: true, example: '如：盗窃罪' }
              ]
            },
            {
              name: '审查内容',
              variables: [
                { code: 'factFindings', name: '事实认定', type: 'textarea', required: true, height: 200, description: '经审查认定的案件事实' },
                { code: 'evidenceAnalysis', name: '证据分析', type: 'textarea', required: true, height: 150, description: '对证据的真实性、合法性、关联性分析' },
                { code: 'legalOpinion', name: '法律意见', type: 'textarea', required: true, height: 120, description: '适用的法律条文及理由' }
              ]
            },
            {
              name: '结论与备注',
              variables: [
                { code: 'suggestion', name: '处理建议', type: 'textarea', required: true, height: 100, description: '如：提起公诉、不起诉、退回补充侦查等' },
                { code: 'remarks', name: '备注', type: 'textarea', height: 80, description: '其他需要说明的事项' }
              ]
            }
          ]
        })
      },
      {
        id: 3,
        templateCode: 'CIVIL_JUDGMENT',
        templateName: '民事判决书',
        category: '民事类',
        docType: 'CIVIL_JUDGMENT',
        description: '法院对民事案件作出的正式判决文书',
        content: `{{courtName}}

民事判决书

（{{year}}）{{caseNo}}

原告：{{plaintiffName}}，{{plaintiffInfo}}
委托代理人：{{plaintiffLawyer}}

被告：{{defendantName}}，{{defendantInfo}}
委托代理人：{{defendantLawyer}}

本院受理的{{caseName}}一案，依法组成合议庭，公开开庭进行了审理。现已审理终结。

【原告诉称】
{{plaintiffClaim}}

【被告辩称】
{{defendantDefense}}

【经审理查明】
{{caseFacts}}

【本院认为】
{{courtOpinion}}

综上所述，依照《中华人民共和国民法典》第{{legalArticle}}条之规定，判决如下：
{{judgmentContent}}

如不服本判决，可在判决书送达之日起十五日内，向本院递交上诉状及副本，上诉于{{appellateCourt}}。

审判长：{{judgeName}}
审判员：{{associateJudge1}}
审判员：{{associateJudge2}}

{{judgmentDate}}
（院印）`,
        variables: JSON.stringify({
          sections: [
            {
              name: '案件基本信息',
              variables: [
                { code: 'courtName', name: '法院名称', type: 'text', required: true, default: '北京市朝阳区人民法院' },
                { code: 'year', name: '年份', type: 'text', required: true, default: '2026' },
                { code: 'caseNo', name: '案号', type: 'text', required: true }
              ]
            },
            {
              name: '当事人信息',
              variables: [
                { code: 'plaintiffName', name: '原告姓名', type: 'text', required: true },
                { code: 'plaintiffInfo', name: '原告信息', type: 'text', required: true, description: '如：男，1980年1月1日出生，汉族，住北京市朝阳区' },
                { code: 'plaintiffLawyer', name: '原告代理人', type: 'text', example: '如：张律师（北京市某某律师事务所）' },
                { code: 'defendantName', name: '被告姓名', type: 'text', required: true },
                { code: 'defendantInfo', name: '被告信息', type: 'text', required: true },
                { code: 'defendantLawyer', name: '被告代理人', type: 'text', example: '如：李律师' }
              ]
            },
            {
              name: '案件内容',
              variables: [
                { code: 'caseName', name: '案件名称', type: 'text', required: true, example: '如：李四诉北京某某公司合同纠纷案' },
                { code: 'plaintiffClaim', name: '原告诉称', type: 'textarea', required: true, height: 150, description: '原告的诉讼请求和事实理由' },
                { code: 'defendantDefense', name: '被告辩称', type: 'textarea', required: true, height: 150, description: '被告的答辩意见' },
                { code: 'caseFacts', name: '审理查明', type: 'textarea', required: true, height: 200, description: '法院经审理查明的事实' },
                { code: 'courtOpinion', name: '本院认为', type: 'textarea', required: true, height: 150, description: '法院的裁判理由' }
              ]
            },
            {
              name: '判决结果',
              variables: [
                { code: 'legalArticle', name: '法律条文', type: 'text', required: true, example: '如：第577条（合同违约）' },
                { code: 'judgmentContent', name: '判决内容', type: 'textarea', required: true, height: 120, description: '具体的判决主文' },
                { code: 'appellateCourt', name: '上诉法院', type: 'text', required: true, default: '北京市第三中级人民法院' }
              ]
            },
            {
              name: '署名',
              variables: [
                { code: 'judgeName', name: '审判长', type: 'text', required: true },
                { code: 'associateJudge1', name: '审判员1', type: 'text', required: true },
                { code: 'associateJudge2', name: '审判员2', type: 'text', required: true },
                { code: 'judgmentDate', name: '判决日期', type: 'date', required: true }
              ]
            }
          ]
        })
      },
      {
        id: 4,
        templateCode: 'CRIMINAL_JUDGMENT',
        templateName: '刑事判决书',
        category: '刑事类',
        docType: 'CRIMINAL_JUDGMENT',
        description: '法院对刑事案件被告人作出的正式判决',
        content: `{{courtName}}

刑事判决书

（{{year}}）{{caseNo}}

公诉机关：{{prosecutionAgency}}

被告人：{{defendantName}}，{{defendantGender}}，{{defendantAge}}岁，{{defendantEthnicity}}族，{{defendantAddress}}

辩护人：{{defenseLawyer}}

本院依法组成合议庭，公开开庭审理了{{prosecutionAgency}}指控的{{crimeName}}一案。现已审理终结。

【公诉机关指控】
{{prosecutionContent}}

【被告人辩称】
{{defendantDefense}}

【经审理查明】
{{caseFacts}}

【本院认为】
{{courtOpinion}}

依照《中华人民共和国刑法》第{{legalArticle}}条之规定，判决如下：
{{judgmentContent}}

如不服本判决，可在接到判决书的第二日起十日内，通过本院或者直接向{{appellateCourt}}提出上诉。

审判长：{{judgeName}}
审判员：{{associateJudge1}}
审判员：{{associateJudge2}}

{{judgmentDate}}
（院印）`,
        variables: JSON.stringify({
          sections: [
            {
              name: '案件基本信息',
              variables: [
                { code: 'courtName', name: '法院名称', type: 'text', required: true, default: '北京市朝阳区人民法院' },
                { code: 'year', name: '年份', type: 'text', required: true, default: '2026' },
                { code: 'caseNo', name: '案号', type: 'text', required: true },
                { code: 'prosecutionAgency', name: '公诉机关', type: 'text', required: true, default: '北京市朝阳区人民检察院' }
              ]
            },
            {
              name: '被告人信息',
              variables: [
                { code: 'defendantName', name: '被告人', type: 'text', required: true },
                { code: 'defendantGender', name: '性别', type: 'select', required: true, options: ['男', '女'], default: '男' },
                { code: 'defendantAge', name: '年龄', type: 'number', required: true },
                { code: 'defendantEthnicity', name: '民族', type: 'text', required: true, default: '汉族' },
                { code: 'defendantAddress', name: '住址', type: 'text', required: true },
                { code: 'crimeName', name: '罪名', type: 'text', required: true, example: '如：盗窃罪' },
                { code: 'defenseLawyer', name: '辩护人', type: 'text', example: '如：王律师（北京市某某律师事务所）' }
              ]
            },
            {
              name: '审理内容',
              variables: [
                { code: 'prosecutionContent', name: '公诉机关指控', type: 'textarea', required: true, height: 150 },
                { code: 'defendantDefense', name: '被告人辩称', type: 'textarea', required: true, height: 120 },
                { code: 'caseFacts', name: '审理查明', type: 'textarea', required: true, height: 200 },
                { code: 'courtOpinion', name: '本院认为', type: 'textarea', required: true, height: 150 }
              ]
            },
            {
              name: '判决结果',
              variables: [
                { code: 'legalArticle', name: '法律条文', type: 'text', required: true, example: '如：第264条（盗窃罪）' },
                { code: 'judgmentContent', name: '判决内容', type: 'textarea', required: true, height: 100, description: '具体的刑罚内容' },
                { code: 'appellateCourt', name: '上诉法院', type: 'text', required: true, default: '北京市第三中级人民法院' }
              ]
            },
            {
              name: '署名',
              variables: [
                { code: 'judgeName', name: '审判长', type: 'text', required: true },
                { code: 'associateJudge1', name: '审判员1', type: 'text', required: true },
                { code: 'associateJudge2', name: '审判员2', type: 'text', required: true },
                { code: 'judgmentDate', name: '判决日期', type: 'date', required: true }
              ]
            }
          ]
        })
      },
      {
        id: 5,
        templateCode: 'NOT_PROSECUTION',
        templateName: '不起诉决定书',
        category: '刑事类',
        docType: 'NOT_PROSECUTION',
        description: '检察院作出不起诉决定的法律文书',
        content: `{{courtName}}

不起诉决定书

（{{year}}）{{caseNo}}

被不起诉人：{{suspectName}}，{{suspectGender}}，{{suspectAge}}岁，{{suspectEthnicity}}族，住{{suspectAddress}}

辩护人（委托代理人）：{{defenseLawyer}}

本案由{{prosecutionAgency}}侦查终结，以被不起诉人{{suspectName}}涉嫌{{crimeName}}罪，于{{caseReceiveDate}}移送本院审查起诉。

【经本院依法查明】
{{caseFacts}}

【不起诉理由】
{{notProsecutionReason}}

根据《中华人民共和国刑事诉讼法》第一百七十七条第一款之规定，决定对{{suspectName}}不起诉。

被害人如不服本决定，可以自收到本决定书后七日以内向{{higherProsecutionAgency}}申诉；也可以不经申诉，直接向{{courtName}}提起自诉。

{{prosecutor}}
{{decisionDate}}

（院印）`,
        variables: JSON.stringify({
          sections: [
            {
              name: '案件基本信息',
              variables: [
                { code: 'courtName', name: '检察院名称', type: 'text', required: true, default: '北京市朝阳区人民检察院' },
                { code: 'year', name: '年份', type: 'text', required: true, default: '2026' },
                { code: 'caseNo', name: '案号', type: 'text', required: true },
                { code: 'prosecutionAgency', name: '侦查机关', type: 'text', required: true }
              ]
            },
            {
              name: '被不起诉人信息',
              variables: [
                { code: 'suspectName', name: '被不起诉人', type: 'text', required: true },
                { code: 'suspectGender', name: '性别', type: 'select', required: true, options: ['男', '女'] },
                { code: 'suspectAge', name: '年龄', type: 'number', required: true },
                { code: 'suspectEthnicity', name: '民族', type: 'text', required: true, default: '汉族' },
                { code: 'suspectAddress', name: '住址', type: 'text', required: true },
                { code: 'crimeName', name: '涉嫌罪名', type: 'text', required: true },
                { code: 'defenseLawyer', name: '辩护人', type: 'text', example: '可留空' },
                { code: 'caseReceiveDate', name: '案件受理日期', type: 'date', required: true }
              ]
            },
            {
              name: '不起诉内容',
              variables: [
                { code: 'caseFacts', name: '案件事实', type: 'textarea', required: true, height: 200 },
                { code: 'notProsecutionReason', name: '不起诉理由', type: 'textarea', required: true, height: 150, description: '说明不起诉的具体理由，如情节轻微、证据不足等' }
              ]
            },
            {
              name: '署名',
              variables: [
                { code: 'higherProsecutionAgency', name: '上级检察院', type: 'text', required: true, default: '北京市人民检察院第三分院' },
                { code: 'courtName', name: '同级法院', type: 'text', required: true, default: '北京市朝阳区人民法院' },
                { code: 'prosecutor', name: '承办检察官', type: 'text', required: true },
                { code: 'decisionDate', name: '决定日期', type: 'date', required: true }
              ]
            }
          ]
        })
      },
      {
        id: 6,
        templateCode: 'ADMINISTRATIVE_JUDGMENT',
        templateName: '行政判决书',
        category: '行政类',
        docType: 'ADMINISTRATIVE_JUDGMENT',
        description: '法院对行政诉讼案件作出的判决文书',
        content: `{{courtName}}

行政判决书

（{{year}}）{{caseNo}}

原告：{{plaintiffName}}，{{plaintiffInfo}}
委托代理人：{{plaintiffLawyer}}

被告：{{defendantName}}，{{defendantInfo}}
法定代表人：{{defendantLegalPerson}}

本院受理的{{caseName}}一案，依法组成合议庭，公开开庭进行了审理。现已审理终结。

【原告诉称】
{{plaintiffClaim}}

【被告辩称】
{{defendantDefense}}

【经审理查明】
{{caseFacts}}

【本院认为】
{{courtOpinion}}

综上所述，依照《中华人民共和国行政诉讼法》第{{legalArticle}}条之规定，判决如下：
{{judgmentContent}}

如不服本判决，可在判决书送达之日起十五日内，向本院递交上诉状及副本，上诉于{{appellateCourt}}。

审判长：{{judgeName}}
审判员：{{associateJudge1}}
审判员：{{associateJudge2}}

{{judgmentDate}}
（院印）`,
        variables: JSON.stringify({
          sections: [
            {
              name: '案件基本信息',
              variables: [
                { code: 'courtName', name: '法院名称', type: 'text', required: true, default: '北京市朝阳区人民法院' },
                { code: 'year', name: '年份', type: 'text', required: true, default: '2026' },
                { code: 'caseNo', name: '案号', type: 'text', required: true }
              ]
            },
            {
              name: '当事人信息',
              variables: [
                { code: 'plaintiffName', name: '原告', type: 'text', required: true },
                { code: 'plaintiffInfo', name: '原告信息', type: 'text', required: true },
                { code: 'plaintiffLawyer', name: '原告代理人', type: 'text' },
                { code: 'defendantName', name: '被告（行政机关）', type: 'text', required: true },
                { code: 'defendantInfo', name: '被告地址', type: 'text', required: true },
                { code: 'defendantLegalPerson', name: '法定代表人', type: 'text', required: true }
              ]
            },
            {
              name: '案件内容',
              variables: [
                { code: 'caseName', name: '案件名称', type: 'text', required: true },
                { code: 'plaintiffClaim', name: '原告诉称', type: 'textarea', required: true, height: 150 },
                { code: 'defendantDefense', name: '被告辩称', type: 'textarea', required: true, height: 150 },
                { code: 'caseFacts', name: '审理查明', type: 'textarea', required: true, height: 200 },
                { code: 'courtOpinion', name: '本院认为', type: 'textarea', required: true, height: 150 }
              ]
            },
            {
              name: '判决结果',
              variables: [
                { code: 'legalArticle', name: '法律条文', type: 'text', required: true },
                { code: 'judgmentContent', name: '判决内容', type: 'textarea', required: true, height: 100 },
                { code: 'appellateCourt', name: '上诉法院', type: 'text', required: true }
              ]
            },
            {
              name: '署名',
              variables: [
                { code: 'judgeName', name: '审判长', type: 'text', required: true },
                { code: 'associateJudge1', name: '审判员1', type: 'text', required: true },
                { code: 'associateJudge2', name: '审判员2', type: 'text', required: true },
                { code: 'judgmentDate', name: '判决日期', type: 'date', required: true }
              ]
            }
          ]
        })
      }
    ]

    // ==================== 演示数据 - 参考文档内容 ====================
    const demoReferenceDocs = [
      {
        id: 'ref_001',
        name: '张三盗窃罪案 - 起诉意见书',
        period: '侦查阶段',
        caseId: 'case_001',
        updateTime: '2026-03-15',
        content: `北京市朝阳区人民检察院

起诉意见书

案号：（2026）京朝刑诉意字第015号

被告人张三，男，1988年5月12日出生，汉族，身份证号码：110101198805120012，初中文化，无业，住北京市朝阳区某小区。

被告人因涉嫌盗窃罪，于2026年1月20日被北京市公安局朝阳分局刑事拘留，同年1月23日经本院批准逮捕，现羁押于朝阳区看守所。

经依法侦查终结，认定以下犯罪事实：

2026年1月15日10时许，被告人张三分别在朝阳区某商场内，趁被害人李某某不备，将其放在购物车内的手提包盗走，内有现金人民币15000元及手机一部（价值3000元）。

2026年1月18日14时许，被告人张三在朝阳区另一商场内，以同样方式盗取被害人王某某背包一个，内有现金人民币8000元。

被告人到案后如实供述了上述犯罪事实，认罪态度良好。

综上所述，被告人张三分两次盗窃他人财物，共计价值人民币26000元，数额较大，其行为已触犯《中华人民共和国刑法》第二百六十四条之规定，构成盗窃罪。

根据《中华人民共和国刑事诉讼法》第一百六十二条之规定，将本案移送审查起诉。

此致
北京市朝阳区人民检察院

侦查员：李警官
王警官
2026年3月15日

（附：案卷材料共三册，证据目录一份）`
      },
      {
        id: 'ref_002',
        name: '张三盗窃罪案 - 批准逮捕决定书',
        period: '侦查阶段',
        caseId: 'case_001',
        updateTime: '2026-01-23',
        content: `北京市朝阳区人民检察院

批准逮捕决定书

京朝检批捕〔2026〕15号

北京市公安局朝阳分局：

你局于2026年1月20日以京公朝刑逮字〔2026〕012号文件，提请批准逮捕犯罪嫌疑人张三分涉嫌盗窃罪一案，经本院审查认为：

主要证据：被害人陈述、监控录像、被告人供述等。

批准理由：犯罪嫌疑人张三分涉嫌盗窃罪，有证据证明有犯罪事实，可能判处有期徒刑以上刑罚，采取取保候审尚不足以防止社会危险性，应当予以逮捕。

根据《中华人民共和国刑事诉讼法》第八十一条、第九十条之规定，决定批准逮捕犯罪嫌疑人张三分。

2026年1月23日

（院印）`
      },
      {
        id: 'ref_003',
        name: '李四合同纠纷案 - 答辩状',
        period: '审理阶段',
        caseId: 'case_002',
        updateTime: '2026-02-28',
        content: `答辩状

答辩人（被告）：北京某某科技有限公司
法定代表人：王某某
地址：北京市朝阳区某大厦

委托代理人：赵律师，联系电话：13800138000

针对原告李四诉答辩人合同纠纷一案【案号：（2026）京朝民初字第089号】，答辩人提出如下答辩意见：

一、关于合同效力问题
答辩人认为涉案合同合法有效。合同系双方真实意思表示，不违反法律法规的强制性规定，且原告在签订合同时具有完全民事行为能力。

二、关于原告诉求的反驳
1. 原告主张的违约金数额过高，不符合合同法及相关司法解释的规定，应当予以调整。
2. 原告在履行合同过程中亦存在过错，应当相应减轻答辩人的责任。
3. 答辩人已部分履行了合同义务，原告对此予以否认与事实不符。

三、关于本案事实
（详见附件证据清单）

综上所述，恳请法院依法驳回原告的全部诉讼请求。

此致

北京市朝阳区人民法院

答辩人：北京某某科技有限公司（公章）
法定代表人：王某某（签字）

2026年2月28日

附：证据清单及相关材料若干份`
      }
    ]

    // 计算属性
    const filteredCaseList = computed(() => {
      if (!caseSearchKeyword.value) {
        return caseList.value
      }
      const keyword = caseSearchKeyword.value.toLowerCase()
      return caseList.value.filter(c => 
        c.caseNo.toLowerCase().includes(keyword) || 
        c.caseName.toLowerCase().includes(keyword)
      )
    })

    const filteredTemplates = computed(() => {
      if (!templateTypeFilter.value) {
        return templates.value
      }
      return templates.value.filter(t => t.category === templateTypeFilter.value)
    })

    const currentCaseName = computed(() => {
      return selectedCase.value?.caseName || ''
    })

    const currentPeriodName = computed(() => {
      if (!selectedPeriod.value || !selectedCase.value) return ''
      const period = selectedCase.value.periods.find(p => p.code === selectedPeriod.value.period)
      return period?.name || ''
    })

    const currentDocTypeName = computed(() => {
      if (!selectedDocType.value || !selectedCase.value) return ''
      const period = selectedCase.value.periods.find(p => p.code === selectedDocType.value.period)
      const docType = period?.documentTypes.find(d => d.code === selectedDocType.value.docType)
      return docType?.name || ''
    })

    // 解析变量定义
    const parsedVariables = computed(() => {
      if (!selectedTemplate.value?.variables) {
        return []
      }
      try {
        return JSON.parse(selectedTemplate.value.variables).sections || []
      } catch (e) {
        console.error('解析变量定义失败', e)
        return []
      }
    })

    // 获取模板颜色
    const getTemplateColor = (category) => {
      const colors = {
        '刑事类': 'linear-gradient(135deg, #f56c6c 0%, #e64242 100%)',
        '民事类': 'linear-gradient(135deg, #67c23a 0%, #5daf34 100%)',
        '行政类': 'linear-gradient(135deg, #e6a23c 0%, #d89a2a 100%)',
        '通用类': 'linear-gradient(135deg, #409eff 0%, #3a8ee6 100%)'
      }
      return colors[category] || colors['通用类']
    }

    // 加载数据
    const loadData = () => {
      caseList.value = demoCaseList
      templates.value = demoTemplates
      
      // 自动展开第一个案件
      if (demoCaseList.length > 0) {
        expandedCases.value = [demoCaseList[0].id]
      }
    }

    // 搜索案件
    const handleCaseSearch = () => {}

    // 选择案件
    const handleSelectCase = (caseItem) => {
      selectedCaseId.value = caseItem.id
      selectedCase.value = caseItem
      
      const index = expandedCases.value.indexOf(caseItem.id)
      if (index > -1) {
        expandedCases.value.splice(index, 1)
      } else {
        expandedCases.value.push(caseItem.id)
      }
      
      selectedPeriod.value = null
      selectedDocType.value = null
      selectedTemplate.value = null
      formData.value = {}
      previewContent.value = ''
      
      loadReferenceDocs(caseItem.id)
    }

    // 选择时段
    const handleSelectPeriod = (caseItem, period) => {
      selectedPeriod.value = { caseId: caseItem.id, period: period.code }
      selectedDocType.value = null
      selectedTemplate.value = null
      formData.value = {}
      previewContent.value = ''
    }

    // 选择文档类型
    const handleSelectDocType = (caseItem, period, docType) => {
      selectedDocType.value = { 
        caseId: caseItem.id, 
        period: period.code, 
        docType: docType.code 
      }
      
      // 根据文档类型匹配模板
      const template = templates.value.find(t => t.docType === docType.code)
      if (template) {
        selectedTemplate.value = template
        initFormData(template)
      } else {
        selectedTemplate.value = null
      }
      
      formData.value = {}
      previewContent.value = ''
    }

    // 选择模板（从模板库直接选择）
    const handleSelectTemplate = (template) => {
      selectedTemplate.value = template
      selectedDocType.value = null
      selectedPeriod.value = null
      initFormData(template)
      formData.value = {}
      previewContent.value = ''
    }

    // 初始化表单数据
    const initFormData = (template) => {
      if (!template?.variables) return
      
      try {
        const parsed = JSON.parse(template.variables)
        parsed.sections?.forEach(section => {
          section.variables?.forEach(variable => {
            if (variable.default) {
              formData.value[variable.code] = variable.default
            }
          })
        })
      } catch (e) {
        console.error('解析变量默认值失败', e)
      }
    }

    // 加载参考文档
    const loadReferenceDocs = (caseId) => {
      referenceDocs.value = demoReferenceDocs.filter(d => d.caseId === caseId)
    }

    // 选择参考文档
    const handleSelectReferenceDoc = (doc) => {
      if (selectedReferenceDoc.value?.id === doc.id) {
        selectedReferenceDoc.value = null
      } else {
        selectedReferenceDoc.value = doc
      }
    }

    // 自动填充
    const handleAutoFill = () => {
      if (!selectedCase.value) return
      
      const caseInfo = selectedCase.value
      
      // 通用字段
      Object.assign(formData.value, {
        caseNo: caseInfo.caseNo,
        year: '2026',
        courtName: '北京市朝阳区人民法院',
        suspectName: caseInfo.suspect || '',
        defendantName: caseInfo.suspect || '',
        plaintiffName: caseInfo.victim || '',
        victimName: caseInfo.victim || '',
        crimeFacts: `2026年1月间，被告人在北京市朝阳区某商场内实施盗窃行为，趁被害人不备将其财物盗走。`,
        crimeDate: caseInfo.filingDate || '2026-01-15',
        crimeLocation: '北京市朝阳区某商场',
        amount: caseInfo.amount || 0,
        evidenceList: '1. 被害人陈述\n2. 监控录像\n3. 被告人供述\n4. 物证照片',
        courtOpinion: '被告人行为已构成犯罪，应当依法追究其刑事责任。',
        legalArticle: '264',
        prosecutor: `检察官：${caseInfo.prosecutor || '李检察官'}`,
        prosecutionDate: new Date().toLocaleDateString('zh-CN'),
        reviewer: caseInfo.prosecutor || '王检察官',
        reviewDate: new Date().toLocaleDateString('zh-CN'),
        caseBasicInfo: `${caseInfo.caseName}，涉案金额${caseInfo.amount}元...`,
        factFindings: '经查，被告人于2026年1月间多次实施盗窃行为...',
        evidenceAnalysis: '本案证据确实充分，能够证明被告人实施了犯罪行为...',
        legalOpinion: '被告人行为符合盗窃罪的构成要件...',
        suggestion: '建议提起公诉',
        remarks: '无'
      })
      
      ElMessage.success('已自动填充案件信息')
    }

    // 清空表单
    const handleClearForm = () => {
      formData.value = {}
      previewContent.value = ''
      if (selectedTemplate.value) {
        initFormData(selectedTemplate.value)
      }
      ElMessage.info('表单已清空')
    }

    // 生成文书
    const handleGenerate = () => {
      if (!selectedTemplate.value) {
        ElMessage.warning('请先选择模板')
        return
      }
      
      generating.value = true
      
      setTimeout(() => {
        let content = selectedTemplate.value.content
        
        Object.keys(formData.value).forEach(key => {
          const value = formData.value[key] || ''
          content = content.replace(new RegExp(`{{${key}}}`, 'g'), value)
        })
        
        // 处理未填充的变量
        content = content.replace(/\{\{(\w+)\}\}/g, '【待填写】')
        
        previewContent.value = content
        generating.value = false
        ElMessage.success('文书生成成功')
      }, 1000)
    }

    // 保存文书
    const handleSaveDocument = () => {
      if (!previewContent.value) {
        ElMessage.warning('请先生成文书')
        return
      }
      ElMessage.success('文书保存成功')
    }

    // 复制内容
    const handleCopyContent = async () => {
      if (!previewContent.value) return
      try {
        await navigator.clipboard.writeText(previewContent.value)
        ElMessage.success('已复制到剪贴板')
      } catch (e) {
        ElMessage.error('复制失败')
      }
    }

    // 下载文档
    const handleDownload = () => {
      if (!previewContent.value) return
      const blob = new Blob([previewContent.value], { type: 'text/plain;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `${currentDocTypeName.value || selectedTemplate.value?.templateName || '文书'}.txt`
      link.click()
      URL.revokeObjectURL(url)
      ElMessage.success('文档下载成功')
    }

    // 打印
    const handlePrint = () => {
      if (!previewContent.value) return
      const printWindow = window.open('', '_blank')
      printWindow.document.write(`<html><head><title>打印文书</title><style>body{font-family:SimSun,serif;padding:40px;line-height:2;white-space:pre-wrap;}</style></head><body>${previewContent.value}</body></html>`)
      printWindow.document.close()
      printWindow.print()
    }

    // 引用文档格式
    const handleUseAsTemplate = () => {
      if (!selectedReferenceDoc.value) return
      ElMessage.info('已引用文档格式，请根据实际情况修改内容')
    }

    // 查看完整内容
    const handleViewFullDoc = () => {
      docDetailDrawerVisible.value = true
    }

    // 初始化
    onMounted(() => {
      loadData()
    })

    return {
      // 状态
      caseSearchKeyword,
      templateTypeFilter,
      caseList,
      filteredCaseList,
      filteredTemplates,
      selectedCaseId,
      selectedCase,
      expandedCases,
      selectedPeriod,
      selectedDocType,
      templates,
      selectedTemplate,
      formData,
      previewContent,
      generating,
      referenceDocs,
      selectedReferenceDoc,
      docDetailDrawerVisible,
      
      // 计算属性
      currentCaseName,
      currentPeriodName,
      currentDocTypeName,
      parsedVariables,
      
      // 方法
      getTemplateColor,
      handleCaseSearch,
      handleSelectCase,
      handleSelectPeriod,
      handleSelectDocType,
      handleSelectTemplate,
      handleSelectReferenceDoc,
      handleAutoFill,
      handleClearForm,
      handleGenerate,
      handleSaveDocument,
      handleCopyContent,
      handleDownload,
      handlePrint,
      handleUseAsTemplate,
      handleViewFullDoc
    }
  }
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;700&display=swap');

.document-generate-container {
  display: flex;
  height: 100%;
  margin: -20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  font-family: 'Noto Sans SC', -apple-system, BlinkMacSystemFont, sans-serif;
}

/* 左侧面板 */
.left-panel {
  width: 340px;
  min-width: 340px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.search-section {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.case-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  max-height: 50%;
  border-bottom: 1px solid #e4e7ed;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #409eff;
}

.case-item {
  background: #fafbfc;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
}

.case-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.case-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.05) 0%, rgba(64, 158, 255, 0.1) 100%);
}

.case-item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px;
}

.case-item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.case-no {
  font-size: 11px;
  color: #909399;
  font-family: monospace;
}

.case-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.expand-icon {
  color: #909399;
  transition: transform 0.3s;
  margin-top: 4px;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

.case-periods {
  border-top: 1px solid #e4e7ed;
  background: #fff;
}

.period-item {
  padding: 10px 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.period-item:last-child {
  border-bottom: none;
}

.period-item:hover {
  background: #f5f7fa;
}

.period-item.active {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.08) 0%, rgba(64, 158, 255, 0.12) 100%);
}

.period-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.period-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.period-doc-types {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.doc-type-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #f0f2f5;
  border-radius: 12px;
  font-size: 11px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
}

.doc-type-item:hover {
  background: #e4e7ed;
}

.doc-type-item.active {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
}

.doc-type-item.completed .doc-type-icon {
  color: #67c23a;
}

.doc-type-item.active.completed .doc-type-icon {
  color: #fff;
}

.doc-type-icon {
  font-size: 11px;
}

/* 文书模板库 */
.template-library {
  padding: 16px;
  flex: 1;
  overflow-y: auto;
}

.template-filter {
  margin-bottom: 12px;
}

.template-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.template-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fafbfc;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.template-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.template-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.08) 0%, rgba(64, 158, 255, 0.12) 100%);
}

.template-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  flex-shrink: 0;
}

.template-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.template-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
}

.template-category-tag {
  font-size: 11px;
  color: #909399;
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
}

/* 中间面板 */
.center-panel {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 20px;
  overflow-y: auto;
  min-width: 0;
}

.current-selection-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 20px;
  color: #fff;
}

.selection-breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
}

.breadcrumb-item {
  font-size: 14px;
  opacity: 0.9;
}

.breadcrumb-item.current {
  font-weight: 600;
  opacity: 1;
}

.selection-actions {
  display: flex;
  gap: 10px;
}

.variables-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.section-header .section-title {
  margin-bottom: 0;
  border-left: none;
  padding-left: 0;
  font-size: 16px;
  color: #303133;
}

.section-divider {
  font-weight: 600;
  font-size: 14px;
  color: #409eff;
  padding: 12px 0;
  margin-top: 12px;
  border-bottom: 1px dashed #e4e7ed;
  display: flex;
  align-items: center;
  gap: 6px;
}

.variables-form {
  max-height: 400px;
  overflow-y: auto;
}

.variables-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

.variable-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.4;
  display: flex;
  align-items: flex-start;
  gap: 4px;
}

/* 模板预览 */
.template-preview-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  flex: 1;
}

.template-preview-content {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  overflow: auto;
  max-height: 500px;
}

.template-preview-text {
  font-family: 'SimSun', '宋体', serif;
  font-size: 13px;
  line-height: 1.8;
  white-space: pre-wrap;
  color: #606266;
}

.preview-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.preview-actions {
  display: flex;
  gap: 8px;
}

.document-preview-wrapper {
  flex: 1;
  overflow: auto;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-top: 16px;
}

.document-paper {
  background: #fff;
  padding: 48px 56px;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  min-height: 500px;
}

.document-content {
  font-family: 'SimSun', '宋体', 'Noto Serif SC', serif;
  font-size: 14px;
  line-height: 2;
  white-space: pre-wrap;
  word-wrap: break-word;
  color: #333;
  text-align: justify;
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 12px;
  padding: 60px;
  text-align: center;
  color: #909399;
}

.empty-state p {
  margin: 16px 0 8px 0;
  font-size: 16px;
}

.empty-state .hint {
  font-size: 14px;
  color: #c0c4cc;
}

/* 右侧面板 */
.right-panel {
  width: 360px;
  min-width: 360px;
  height: 100%;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.reference-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.reference-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.reference-item {
  background: #fafbfc;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
}

.reference-item:hover {
  border-color: #409eff;
}

.reference-item.active {
  border-color: #409eff;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.05) 0%, rgba(64, 158, 255, 0.1) 100%);
}

.reference-item-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
}

.doc-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}

.doc-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.doc-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.doc-meta {
  font-size: 12px;
  color: #909399;
}

.reference-preview {
  padding: 12px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
  max-height: 200px;
  overflow: auto;
}

.reference-content {
  font-family: 'SimSun', '宋体', serif;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  color: #606266;
}

.reference-actions {
  padding: 16px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  gap: 10px;
}

.reference-actions .el-button {
  flex: 1;
}

/* 文档详情抽屉 */
.doc-detail-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.doc-detail-meta {
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 20px;
}

.doc-detail-body {
  flex: 1;
  overflow: auto;
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.doc-detail-body pre {
  font-family: 'SimSun', '宋体', serif;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  color: #333;
}

/* 滚动条美化 */
.left-panel::-webkit-scrollbar,
.center-panel::-webkit-scrollbar,
.right-panel::-webkit-scrollbar,
.reference-list::-webkit-scrollbar,
.reference-preview::-webkit-scrollbar,
.variables-form::-webkit-scrollbar {
  width: 6px;
}

.left-panel::-webkit-scrollbar-track,
.center-panel::-webkit-scrollbar-track,
.right-panel::-webkit-scrollbar-track,
.reference-list::-webkit-scrollbar-track,
.reference-preview::-webkit-scrollbar-track,
.variables-form::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.left-panel::-webkit-scrollbar-thumb,
.center-panel::-webkit-scrollbar-thumb,
.right-panel::-webkit-scrollbar-thumb,
.reference-list::-webkit-scrollbar-thumb,
.reference-preview::-webkit-scrollbar-thumb,
.variables-form::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.left-panel::-webkit-scrollbar-thumb:hover,
.center-panel::-webkit-scrollbar-thumb:hover,
.right-panel::-webkit-scrollbar-thumb:hover,
.reference-list::-webkit-scrollbar-thumb:hover,
.reference-preview::-webkit-scrollbar-thumb:hover,
.variables-form::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
