<template>
  <div class="document-editor-container">
    <!-- 左侧：文书列表区域（可折叠） -->
    <div class="document-list-panel" :class="{ collapsed: listPanelCollapsed }">
      <!-- 折叠/展开按钮 -->
      <div class="panel-toggle" @click="toggleListPanel">
        <el-icon>
          <ArrowLeft v-if="!listPanelCollapsed" />
          <ArrowRight v-else />
        </el-icon>
      </div>

      <!-- 列表内容 -->
      <div class="list-content" v-show="!listPanelCollapsed">
        <!-- 搜索区域 -->
        <div class="list-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索文书..."
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </div>

        <!-- 筛选条件 -->
        <div class="list-filters">
          <el-select v-model="filterType" placeholder="文书类型" clearable size="small" @change="handleFilter">
            <el-option label="起诉状" value="petition" />
            <el-option label="答辩状" value="response" />
            <el-option label="证据" value="evidence" />
            <el-option label="判决书" value="judgment" />
            <el-option label="庭审笔录" value="trial_record" />
            <el-option label="调解协议" value="mediation" />
            <el-option label="其他" value="other" />
          </el-select>
          <el-select v-model="filterStatus" placeholder="状态" clearable size="small" @change="handleFilter">
            <el-option label="草稿" value="draft" />
            <el-option label="待审批" value="pending" />
            <el-option label="已审批" value="approved" />
          </el-select>
        </div>

        <!-- 统计信息 -->
        <div class="list-stats">
          <span class="stat-item">共 {{ filteredList.length }} 份文书</span>
        </div>

        <!-- 文书列表 -->
        <div class="document-list" v-loading="loading">
          <div
            v-for="doc in filteredList"
            :key="doc.id"
            class="document-item"
            :class="{ active: currentDocument?.id === doc.id }"
            @click="selectDocument(doc)"
          >
            <div class="doc-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="doc-info">
              <div class="doc-name">{{ doc.documentName }}</div>
              <div class="doc-meta">
                <el-tag size="small" :type="getStatusType(doc.status)">
                  {{ getStatusName(doc.status) }}
                </el-tag>
                <span class="doc-time">{{ formatTime(doc.createTime) }}</span>
              </div>
            </div>
          </div>

          <div v-if="filteredList.length === 0 && !loading" class="empty-list">
            <el-icon size="48"><Document /></el-icon>
            <span>暂无文书</span>
          </div>
        </div>

        <!-- 新建按钮 -->
        <div class="list-footer">
          <el-button type="primary" :icon="Plus" style="width: 100%" @click="handleCreate">
            新建文书
          </el-button>
        </div>
      </div>
    </div>

    <!-- 右侧：文书编辑区域 -->
    <div class="document-editor-panel">
      <!-- 未选择文书时的空状态 -->
      <div v-if="!currentDocument && !isCreating" class="editor-empty">
        <div class="empty-content">
          <el-icon size="80"><DocumentAdd /></el-icon>
          <h3>选择一份文书进行编辑</h3>
          <p>或者点击左侧「新建文书」创建新文书</p>
        </div>
      </div>

      <!-- 编辑器区域 -->
      <div v-else class="editor-main" :class="{ creating: isCreating }">
        <!-- 编辑器工具栏 -->
        <div class="editor-toolbar">
          <div class="toolbar-group">
            <el-button-group>
              <el-tooltip content="保存 (Ctrl+S)" placement="bottom">
                <el-button :icon="Document" @click="handleSave">保存</el-button>
              </el-tooltip>
              <el-tooltip content="另存为" placement="bottom">
                <el-button :icon="Download" @click="handleSaveAs">另存</el-button>
              </el-tooltip>
            </el-button-group>
          </div>

          <div class="toolbar-divider"></div>

          <div class="toolbar-group">
            <el-button-group>
              <el-tooltip content="撤销 (Ctrl+Z)" placement="bottom">
                <el-button :icon="RefreshLeft" :disabled="!canUndo" @click="handleUndo" />
              </el-tooltip>
              <el-tooltip content="重做 (Ctrl+Y)" placement="bottom">
                <el-button :icon="RefreshRight" :disabled="!canRedo" @click="handleRedo" />
              </el-tooltip>
            </el-button-group>
          </div>

          <div class="toolbar-divider"></div>

          <div class="toolbar-group">
            <el-select v-model="currentFont" size="small" style="width: 120px" placeholder="字体">
              <el-option label="宋体" value="SimSun" />
              <el-option label="黑体" value="SimHei" />
              <el-option label="微软雅黑" value="Microsoft YaHei" />
              <el-option label="楷体" value="KaiTi" />
            </el-select>
            <el-select v-model="currentFontSize" size="small" style="width: 80px" placeholder="字号">
              <el-option label="五号" value="10.5pt" />
              <el-option label="小四" value="12pt" />
              <el-option label="四号" value="14pt" />
              <el-option label="小二" value="18pt" />
              <el-option label="二号" value="22pt" />
            </el-select>
          </div>

          <div class="toolbar-divider"></div>

          <div class="toolbar-group">
            <el-button-group>
              <el-tooltip content="加粗 (Ctrl+B)" placement="bottom">
                <el-button :icon="Bolder" :class="{ active: isBold }" @click="toggleBold" />
              </el-tooltip>
              <el-tooltip content="斜体 (Ctrl+I)" placement="bottom">
                <el-button :icon="Cpu" :class="{ active: isItalic }" @click="toggleItalic" />
              </el-tooltip>
              <el-tooltip content="下划线 (Ctrl+U)" placement="bottom">
                <el-button :icon="Link" :class="{ active: isUnderline }" @click="toggleUnderline" />
              </el-tooltip>
            </el-button-group>
          </div>

          <div class="toolbar-divider"></div>

          <div class="toolbar-group">
            <el-button-group>
              <el-tooltip content="左对齐" placement="bottom">
                <el-button :icon="AlignLeft" :class="{ active: align === 'left' }" @click="setAlign('left')" />
              </el-tooltip>
              <el-tooltip content="居中对齐" placement="bottom">
                <el-button :icon="AlignCenter" :class="{ active: align === 'center' }" @click="setAlign('center')" />
              </el-tooltip>
              <el-tooltip content="右对齐" placement="bottom">
                <el-button :icon="AlignRight" :class="{ active: align === 'right' }" @click="setAlign('right')" />
              </el-tooltip>
              <el-tooltip content="两端对齐" placement="bottom">
                <el-button :icon="Justify" :class="{ active: align === 'justify' }" @click="setAlign('justify')" />
              </el-tooltip>
            </el-button-group>
          </div>

          <div class="toolbar-divider"></div>

          <div class="toolbar-group">
            <el-button-group>
              <el-tooltip content="插入编号" placement="bottom">
                <el-button :icon="List" @click="insertNumbering" />
              </el-tooltip>
              <el-tooltip content="项目符号" placement="bottom">
                <el-button :icon="List" @click="insertBullet" />
              </el-tooltip>
            </el-button-group>
          </div>

          <div class="toolbar-spacer"></div>

          <div class="toolbar-group">
            <el-tooltip content="版本历史" placement="bottom">
              <el-button :icon="Clock" @click="showVersionHistory">版本</el-button>
            </el-tooltip>
            <el-tooltip content="导出文档" placement="bottom">
              <el-button :icon="Download" @click="handleExport">导出</el-button>
            </el-tooltip>
          </div>
        </div>

        <!-- 文书信息头部 -->
        <div class="editor-header">
          <div class="header-info">
            <el-input
              v-model="currentDocument.documentName"
              class="doc-title-input"
              placeholder="请输入文书名称"
              :disabled="currentDocument.status === 'approved'"
            />
            <div class="doc-info-row">
              <span class="info-item">
                <el-tag size="small">{{ getDocumentTypeName(currentDocument.documentType) }}</el-tag>
              </span>
              <span class="info-item">
                <el-tag size="small" :type="getStatusType(currentDocument.status)">
                  {{ getStatusName(currentDocument.status) }}
                </el-tag>
              </span>
              <span class="info-item" v-if="currentDocument.currentVersion">
                <el-tag size="small" type="info">V{{ currentDocument.currentVersion }}</el-tag>
              </span>
            </div>
          </div>
          <div class="header-actions">
            <template v-if="isCreating">
              <el-button @click="cancelCreate">取消</el-button>
              <el-button type="primary" @click="confirmCreate">创建</el-button>
            </template>
            <template v-else>
              <el-button v-if="currentDocument.status === 'draft'" @click="handleSaveDraft">保存草稿</el-button>
              <el-button v-if="currentDocument.status === 'draft'" type="primary" @click="handleSubmit">提交审批</el-button>
            </template>
          </div>
        </div>

        <!-- 文档编辑区域 -->
        <div class="editor-content-wrapper">
          <div class="editor-paper" ref="paperRef">
            <div
              ref="editorRef"
              class="editor-content"
              contenteditable="true"
              @input="handleContentChange"
              @keydown="handleKeydown"
              @mouseup="updateFormatState"
              @keyup="updateFormatState"
              v-html="currentDocument.content"
            ></div>
          </div>
        </div>

        <!-- 底部状态栏 -->
        <div class="editor-statusbar">
          <div class="status-left">
            <span class="status-item">
              <el-icon><Document /></el-icon>
              {{ currentDocument.documentName || '未命名文书' }}
            </span>
            <span class="status-item" v-if="currentDocument.documentType">
              {{ getDocumentTypeName(currentDocument.documentType) }}
            </span>
          </div>
          <div class="status-right">
            <span class="status-item">
              <el-icon><Timer /></el-icon>
              {{ currentDocument.lastModified || '未保存' }}
            </span>
            <span class="status-item">
              {{ wordCount }} 字
            </span>
            <span class="status-item auto-save" :class="{ saving: isSaving }">
              {{ isSaving ? '保存中...' : (lastSaveTime ? `已保存 ${lastSaveTime}` : '') }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 版本历史对话框 -->
    <el-dialog v-model="versionDialogVisible" title="版本历史" width="800px">
      <el-table :data="versionHistory" stripe border>
        <el-table-column prop="version" label="版本号" width="100">
          <template #default="{ row }">
            <el-tag type="info">V{{ row.version }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="operation" label="操作" width="120" />
        <el-table-column prop="updateTime" label="时间" width="180" />
        <el-table-column prop="remarks" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewVersion(row)">查看</el-button>
            <el-button link type="success" @click="handleRestoreVersion(row)">恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新建文书对话框 -->
    <el-dialog v-model="createDialogVisible" title="新建文书" width="500px" :close-on-click-modal="false">
      <el-form ref="createFormRef" :model="newDocumentForm" :rules="formRules" label-width="100px">
        <el-form-item label="关联案件" prop="caseId">
          <el-select v-model="newDocumentForm.caseId" placeholder="请选择案件" filterable style="width: 100%">
            <el-option label="张三诉李四合同纠纷" :value="1" />
            <el-option label="王五交通事故案" :value="2" />
            <el-option label="赵六行政处罚案" :value="3" />
            <el-option label="刘七劳动争议案" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="文书类型" prop="documentType">
          <el-select v-model="newDocumentForm.documentType" placeholder="请选择" style="width: 100%">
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
        <el-form-item label="文书名称" prop="documentName">
          <el-input v-model="newDocumentForm.documentName" placeholder="请输入文书名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmCreate">确定创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Plus,
  Document,
  DocumentAdd,
  Download,
  RefreshLeft,
  RefreshRight,
  ArrowLeft,
  ArrowRight,
  Clock,
  Timer,
  List,
  AlignLeft,
  AlignCenter,
  AlignRight,
  Justify,
  Bolder,
  Cpu,
  Link
} from '@element-plus/icons-vue'

const loading = ref(false)
const listPanelCollapsed = ref(false)
const searchKeyword = ref('')
const filterType = ref('')
const filterStatus = ref('')
const currentDocument = ref(null)
const isCreating = ref(false)
const createDialogVisible = ref(false)
const versionDialogVisible = ref(false)
const editorRef = ref(null)
const paperRef = ref(null)
const createFormRef = ref(null)
const isSaving = ref(false)
const lastSaveTime = ref('')

// 新建文书表单
const newDocumentForm = reactive({
  caseId: null,
  documentType: '',
  documentName: ''
})

const formRules = {
  caseId: [{ required: true, message: '请选择关联案件', trigger: 'change' }],
  documentType: [{ required: true, message: '请选择文书类型', trigger: 'change' }],
  documentName: [{ required: true, message: '请输入文书名称', trigger: 'blur' }]
}

// 文书列表数据
const documentList = ref([
  {
    id: 1,
    caseName: '张三诉李四合同纠纷',
    documentName: '民事起诉状',
    documentType: 'petition',
    currentVersion: 2,
    status: 'approved',
    createUserName: '张三',
    createTime: '2024-06-08 10:00',
    lastModified: '2024-06-10 15:30',
    content: `<p style="text-align:center;font-size:18pt;font-weight:bold;">民事起诉状</p>
<p style="text-align:right;">（2024）京民初字第1234号</p>
<p><br></p>
<p><strong>原告：</strong>张三，男，1980年1月1日生，汉族，住北京市朝阳区。</p>
<p><strong>被告：</strong>李四，男，1975年5月10日生，汉族，住北京市海淀区。</p>
<p><br></p>
<p><strong>诉讼请求：</strong></p>
<p>一、判令被告支付货款人民币100万元；</p>
<p>二、判令被告支付违约金人民币20万元；</p>
<p>三、判令被告承担本案全部诉讼费用。</p>
<p><br></p>
<p><strong>事实与理由：</strong></p>
<p>2023年1月1日，原告与被告签订《购销合同》，约定被告向原告购买货物。合同签订后，原告依约交付了全部货物，但被告未按约定支付货款。经多次催要，被告仍拖欠货款至今。</p>
<p><br></p>
<p>此致</p>
<p style="text-align:center;"><strong>北京市朝阳区人民法院</strong></p>
<p style="text-align:right;">具状人：张三</p>
<p style="text-align:right;">2024年6月8日</p>`
  },
  {
    id: 2,
    caseName: '王五交通事故案',
    documentName: '证据清单',
    documentType: 'evidence_list',
    currentVersion: 1,
    status: 'pending',
    createUserName: '李四',
    createTime: '2024-06-09 14:30',
    lastModified: '2024-06-09 14:30',
    content: `<p style="text-align:center;font-size:16pt;font-weight:bold;">证据清单</p>
<p style="text-align:center;">案件：（2024）京交初字第567号</p>
<p><br></p>
<table style="width:100%;border-collapse:collapse;">
<tr style="background:#f5f5f5;"><td style="border:1px solid #ddd;padding:8px;"><strong>序号</strong></td><td style="border:1px solid #ddd;padding:8px;"><strong>证据名称</strong></td><td style="border:1px solid #ddd;padding:8px;"><strong>证明目的</strong></td><td style="border:1px solid #ddd;padding:8px;"><strong>页数</strong></td></tr>
<tr><td style="border:1px solid #ddd;padding:8px;">1</td><td style="border:1px solid #ddd;padding:8px;">道路交通事故认定书</td><td style="border:1px solid #ddd;padding:8px;">证明事故责任划分</td><td style="border:1px solid #ddd;padding:8px;">2</td></tr>
<tr><td style="border:1px solid #ddd;padding:8px;">2</td><td style="border:1px solid #ddd;padding:8px;">医疗费发票</td><td style="border:1px solid #ddd;padding:8px;">证明医疗费用支出</td><td style="border:1px solid #ddd;padding:8px;">15</td></tr>
<tr><td style="border:1px solid #ddd;padding:8px;">3</td><td style="border:1px solid #ddd;padding:8px;">伤残鉴定报告</td><td style="border:1px solid #ddd;padding:8px;">证明伤残等级</td><td style="border:1px solid #ddd;padding:8px;">5</td></tr>
</table>`
  },
  {
    id: 3,
    caseName: '赵六行政处罚案',
    documentName: '答辩状',
    documentType: 'response',
    currentVersion: 1,
    status: 'draft',
    createUserName: '王五',
    createTime: '2024-06-10 09:15',
    lastModified: '2024-06-10 09:15',
    content: `<p style="text-align:center;font-size:18pt;font-weight:bold;">答辩状</p>
<p style="text-align:right;">（2024）京行初字第890号</p>
<p><br></p>
<p><strong>答辩人：</strong>赵六，男，1970年3月15日生，住北京市东城区。</p>
<p><br></p>
<p>就原告不服行政处罚决定一案，答辩人提出如下答辩意见：</p>
<p><br></p>
<p>一、原告所作出的行政处罚决定事实不清、证据不足。</p>
<p><br></p>
<p>二、处罚决定适用法律错误，应当予以撤销。</p>
<p><br></p>
<p>此致</p>
<p style="text-align:center;"><strong>北京市东城区人民法院</strong></p>
<p style="text-align:right;">答辩人：赵六</p>
<p style="text-align:right;">2024年6月10日</p>`
  }
])

// 版本历史
const versionHistory = ref([
  {
    version: 2,
    operator: '张三',
    operation: '修改',
    updateTime: '2024-06-10 15:30',
    remarks: '补充了第三项诉讼请求'
  },
  {
    version: 1,
    operator: '张三',
    operation: '创建',
    updateTime: '2024-06-08 10:00',
    remarks: '初始版本'
  }
])

// 格式化状态
const currentFont = ref('SimSun')
const currentFontSize = ref('10.5pt')
const isBold = ref(false)
const isItalic = ref(false)
const isUnderline = ref(false)
const align = ref('left')
const canUndo = ref(false)
const canRedo = ref(false)

// 计算属性
const filteredList = computed(() => {
  let result = documentList.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(doc =>
      doc.documentName.toLowerCase().includes(keyword) ||
      doc.caseName.toLowerCase().includes(keyword)
    )
  }

  if (filterType.value) {
    result = result.filter(doc => doc.documentType === filterType.value)
  }

  if (filterStatus.value) {
    result = result.filter(doc => doc.status === filterStatus.value)
  }

  return result
})

const wordCount = computed(() => {
  if (!currentDocument.value?.content) return 0
  const text = currentDocument.value.content.replace(/<[^>]*>/g, '')
  return text.replace(/\s/g, '').length
})

// 方法
const toggleListPanel = () => {
  listPanelCollapsed.value = !listPanelCollapsed.value
}

const handleSearch = () => {
  // 搜索会在 computed 中自动处理
}

const handleFilter = () => {
  // 筛选会在 computed 中自动处理
}

const selectDocument = (doc) => {
  currentDocument.value = { ...doc }
  isCreating.value = false
  nextTick(() => {
    if (editorRef.value) {
      editorRef.value.innerHTML = doc.content || ''
    }
  })
}

const handleCreate = () => {
  createDialogVisible.value = true
}

const handleConfirmCreate = async () => {
  if (!createFormRef.value) return
  await createFormRef.value.validate((valid) => {
    if (valid) {
      createDialogVisible.value = false
      const newDoc = {
        id: Date.now(),
        caseId: newDocumentForm.caseId,
        caseName: '张三诉李四合同纠纷',
        documentName: newDocumentForm.documentName,
        documentType: newDocumentForm.documentType,
        currentVersion: 1,
        status: 'draft',
        createUserName: '当前用户',
        createTime: new Date().toLocaleString(),
        lastModified: new Date().toLocaleString(),
        content: '<p></p>'
      }
      documentList.value.unshift(newDoc)
      currentDocument.value = newDoc
      isCreating.value = true
      nextTick(() => {
        if (editorRef.value) {
          editorRef.value.innerHTML = '<p></p>'
          editorRef.value.focus()
        }
      })
      ElMessage.success('文书创建成功')
    }
  })
}

const cancelCreate = () => {
  if (currentDocument.value && isCreating.value) {
    documentList.value = documentList.value.filter(d => d.id !== currentDocument.value.id)
  }
  currentDocument.value = null
  isCreating.value = false
}

const confirmCreate = () => {
  isCreating.value = false
  ElMessage.success('文书创建成功')
}

const handleSave = async () => {
  if (!currentDocument.value) return
  isSaving.value = true
  currentDocument.value.content = editorRef.value?.innerHTML || ''
  currentDocument.value.lastModified = new Date().toLocaleString()

  // 模拟保存
  setTimeout(() => {
    isSaving.value = false
    lastSaveTime.value = '刚刚'
    ElMessage.success('保存成功')
  }, 500)
}

const handleSaveAs = () => {
  ElMessage.info('另存为功能开发中')
}

const handleSaveDraft = async () => {
  isSaving.value = true
  currentDocument.value.content = editorRef.value?.innerHTML || ''
  currentDocument.value.lastModified = new Date().toLocaleString()
  currentDocument.value.status = 'draft'

  setTimeout(() => {
    isSaving.value = false
    lastSaveTime.value = '刚刚'
    ElMessage.success('保存草稿成功')
  }, 500)
}

const handleSubmit = async () => {
  isSaving.value = true
  currentDocument.value.content = editorRef.value?.innerHTML || ''
  currentDocument.value.lastModified = new Date().toLocaleString()
  currentDocument.value.status = 'pending'

  setTimeout(() => {
    isSaving.value = false
    lastSaveTime.value = '刚刚'
    ElMessage.success('提交审批成功')
  }, 500)
}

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
  if (e.ctrlKey && e.key === 'z') {
    handleUndo()
  }
  if (e.ctrlKey && e.key === 'y') {
    handleRedo()
  }
  if (e.ctrlKey && e.key === 'b') {
    e.preventDefault()
    toggleBold()
  }
  if (e.ctrlKey && e.key === 'i') {
    e.preventDefault()
    toggleItalic()
  }
  if (e.ctrlKey && e.key === 'u') {
    e.preventDefault()
    toggleUnderline()
  }
}

const updateFormatState = () => {
  const selection = window.getSelection()
  if (selection.rangeCount > 0) {
    const range = selection.getRangeAt(0)
    const parent = range.commonAncestorContainer.parentElement
    if (parent) {
      isBold.value = document.queryCommandState('bold')
      isItalic.value = document.queryCommandState('italic')
      isUnderline.value = document.queryCommandState('underline')
    }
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

const setAlign = (alignment) => {
  align.value = alignment
  document.execCommand('justify' + alignment.charAt(0).toUpperCase() + alignment.slice(1), false, null)
}

const insertNumbering = () => {
  document.execCommand('insertOrderedList', false, null)
}

const insertBullet = () => {
  document.execCommand('insertUnorderedList', false, null)
}

const handleUndo = () => {
  document.execCommand('undo', false, null)
}

const handleRedo = () => {
  document.execCommand('redo', false, null)
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const showVersionHistory = () => {
  versionDialogVisible.value = true
}

const handleViewVersion = (row) => {
  ElMessage.info(`查看版本 V${row.version}`)
}

const handleRestoreVersion = async (row) => {
  try {
    await ElMessageBox.confirm(`确认恢复到版本 V${row.version}？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('恢复成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('恢复失败')
    }
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return date.toLocaleDateString()
}

const getDocumentTypeName = (type) => {
  const map = {
    'petition': '起诉状',
    'response': '答辩状',
    'evidence': '证据',
    'evidence_list': '证据清单',
    'judgment': '判决书',
    'trial_record': '庭审笔录',
    'mediation': '调解协议',
    'appeal': '上诉状',
    'other': '其他文书'
  }
  return map[type] || type
}

const getStatusName = (status) => {
  const map = {
    'draft': '草稿',
    'pending': '待审批',
    'approved': '已审批'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'draft': 'info',
    'pending': 'warning',
    'approved': 'success'
  }
  return map[status] || ''
}

onMounted(() => {
  // 默认选中第一个文书
  if (documentList.value.length > 0) {
    selectDocument(documentList.value[0])
  }
})
</script>

<style scoped>
.document-editor-container {
  display: flex;
  height: calc(100vh - 60px - 40px);
  background: #f0f2f5;
  margin: -20px;
  overflow: hidden;
}

/* 左侧文书列表面板 */
.document-list-panel {
  width: 320px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: width 0.3s ease;
  flex-shrink: 0;
}

.document-list-panel.collapsed {
  width: 48px;
}

.panel-toggle {
  position: absolute;
  right: -12px;
  top: 50%;
  transform: translateY(-50%);
  width: 24px;
  height: 48px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 0 8px 8px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  color: #909399;
  transition: all 0.2s;
}

.panel-toggle:hover {
  background: #f5f7fa;
  color: #409eff;
}

.list-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.list-search {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.list-filters {
  padding: 12px 16px;
  display: flex;
  gap: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.list-stats {
  padding: 8px 16px;
  font-size: 12px;
  color: #909399;
  background: #fafafa;
}

.document-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.document-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
}

.document-item:hover {
  background: #f5f7fa;
}

.document-item.active {
  background: #ecf5ff;
  border: 1px solid #b3d8fd;
}

.doc-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.doc-info {
  flex: 1;
  min-width: 0;
}

.doc-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.doc-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.doc-time {
  font-size: 12px;
  color: #909399;
}

.empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
  gap: 12px;
}

.list-footer {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 右侧编辑器面板 */
.document-editor-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #e8e8e8;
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
  font-size: 20px;
  color: #606266;
}

.empty-content p {
  font-size: 14px;
}

.editor-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 编辑器工具栏 */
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
  border-color: #409eff;
}

/* 编辑器头部 */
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
  padding: 0;
}

.doc-title-input :deep(.el-input__inner:focus) {
  border-bottom: 2px solid #409eff;
}

.doc-info-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

/* 编辑内容区域 */
.editor-content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  justify-content: center;
}

.editor-paper {
  width: 100%;
  max-width: 800px;
  min-height: 1056px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 96px 96px;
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

.editor-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
}

.editor-content :deep(table td),
.editor-content :deep(table th) {
  border: 1px solid #000;
  padding: 8px;
}

/* 状态栏 */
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

.status-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.auto-save {
  color: #67c23a;
}

.auto-save.saving {
  color: #409eff;
}

/* 对话框样式优化 */
:deep(.el-dialog__body) {
  padding: 20px;
}
</style>
