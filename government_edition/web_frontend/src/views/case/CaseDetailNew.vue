<template>
  <div class="case-detail-page">
    <!-- 顶部案件信息栏 -->
    <div class="case-header">
      <div class="header-left">
        <el-button @click="goBack" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="case-info">
          <span class="case-no">{{ caseData.caseNo || '加载中...' }}</span>
          <span class="case-name">{{ caseData.caseName || '案件详情' }}</span>
        </div>
        <el-tag type="info" size="small">{{ caseTypeName }}</el-tag>
      </div>
      <div class="header-right">
        <el-tag :type="getRiskType(caseData.riskLevel)" effect="dark">
          {{ caseData.riskText }}
        </el-tag>
        <span class="days-left" :class="{ overdue: caseData.daysLeft < 0 }">
          {{ caseData.daysLeft >= 0 ? `剩余 ${caseData.daysLeft} 天` : `已超期 ${Math.abs(caseData.daysLeft)} 天` }}
        </span>
        <el-button size="small" @click="loadCaseDetail" :loading="loading">
          <el-icon><Refresh /></el-icon>
        </el-button>
        <el-dropdown @command="handleMoreAction">
          <el-button size="small">
            更多
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="extension">
                <el-icon><Timer /></el-icon>
                申请延期
              </el-dropdown-item>
              <el-dropdown-item command="export">
                <el-icon><Download /></el-icon>
                导出案件
              </el-dropdown-item>
              <el-dropdown-item command="print">
                <el-icon><Printer /></el-icon>
                打印案件
              </el-dropdown-item>
              <el-dropdown-item command="share">
                <el-icon><Share /></el-icon>
                分享案件
              </el-dropdown-item>
              <el-dropdown-item command="history">
                <el-icon><Clock /></el-icon>
                操作记录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 期限延期信息展示卡片 -->
    <div class="extension-banner" v-if="hasActiveExtension || pendingExtension">
      <div class="extension-info">
        <el-icon size="20"><Timer /></el-icon>
        <div class="extension-text">
          <template v-if="pendingExtension">
            <span class="extension-title">延期申请待审批</span>
            <span class="extension-detail">已申请延长 {{ pendingExtension.extendDays }} 天，等待 {{ pendingExtension.approver }} 审批</span>
          </template>
          <template v-else-if="hasActiveExtension">
            <span class="extension-title">案件期限已延长</span>
            <span class="extension-detail">原期限 {{ originalDeadline }}，已延长 {{ currentExtension.extendDays }} 天，新期限至 {{ newDeadline }}</span>
          </template>
        </div>
      </div>
      <el-button size="small" @click="viewExtensionHistory">查看详情</el-button>
    </div>

    <!-- 三栏主内容区 -->
    <div class="main-content">
      <!-- 左侧：案件流程导航面板 -->
      <aside class="left-sidebar" :class="{ collapsed: leftCollapsed }">
        <div class="sidebar-header">
          <span v-if="!leftCollapsed">案件流程</span>
          <div class="sidebar-header-actions" v-if="!leftCollapsed">
            <el-dropdown trigger="click" @command="handleNodeManagement">
              <el-button text size="small">
                <el-icon><Setting /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="add">
                    <el-icon><Plus /></el-icon>
                    添加流程节点
                  </el-dropdown-item>
                  <el-dropdown-item command="remove">
                    <el-icon><Delete /></el-icon>
                    移除流程节点
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <el-button :icon="leftCollapsed ? 'Expand' : 'Fold'" text @click="leftCollapsed = !leftCollapsed" />
        </div>
        
        <div class="stage-nav" v-if="!leftCollapsed">
          <div 
            v-for="(stage, index) in stageListData" 
            :key="stage.id"
            class="stage-item"
            :class="{ active: currentStageId === stage.id, completed: stage.completed }"
          >
            <!-- 主阶段 -->
            <div class="stage-main" @click="selectStage(stage)">
              <div class="stage-indicator" :style="{ background: stage.color }">
                <el-icon v-if="stage.completed"><Check /></el-icon>
                <span v-else>{{ index + 1 }}</span>
              </div>
              <div class="stage-info">
                <span class="stage-name">{{ stage.name }}</span>
                <span class="stage-count">{{ stage.docCount }}份文书</span>
              </div>
            </div>
            
            <!-- 阶段节点列表 -->
            <div v-if="currentStageId === stage.id && getStageNodes(stage.id).length" class="stage-nodes">
              <div 
                v-for="node in getStageNodes(stage.id)" 
                :key="node.id"
                class="node-item"
              >
                <span class="node-name">{{ node.name }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 折叠状态仅显示图标 -->
        <div v-else class="collapsed-icons">
          <div 
            v-for="(stage, index) in stageListData" 
            :key="stage.id"
            class="collapsed-icon-item"
            :class="{ active: currentStageId === stage.id }"
            :style="{ background: stage.color }"
            @click="selectStage(stage); leftCollapsed = false"
          >
            <el-tooltip :content="stage.name" placement="right">
              <span>{{ index + 1 }}</span>
            </el-tooltip>
          </div>
        </div>
      </aside>

      <!-- 中间：文书展示区 -->
      <main class="center-panel">
        <!-- 工具栏 -->
        <div class="toolbar">
          <div class="toolbar-left">
            <span class="panel-title">{{ currentStageName }} - 文书列表</span>
            <el-tag size="small" type="info">{{ filteredDocuments.length }} 份文书</el-tag>
          </div>
          <div class="toolbar-right">
            <el-input 
              v-model="docSearchKeyword" 
              placeholder="搜索文书" 
              style="width: 200px"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="docStatusFilter" placeholder="状态筛选" style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="未上传" value="not_uploaded" />
              <el-option label="待识别" value="pending" />
              <el-option label="已识别" value="recognized" />
              <el-option label="已确认" value="confirmed" />
            </el-select>
            <el-select v-model="docTypeFilter" placeholder="文书类型" style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="法院出具" value="court" />
              <el-option label="当事人提交" value="party" />
            </el-select>
            <el-button type="primary" plain @click="handleBatchUpload" v-if="selectedDocs.length > 0">
              <el-icon><Upload /></el-icon>
              批量上传({{ selectedDocs.length }})
            </el-button>
            <el-button type="primary" @click="handleAddDocument">
              <el-icon><Plus /></el-icon>
              新增文书
            </el-button>
          </div>
        </div>

        <!-- 文书卡片网格 -->
        <div class="document-grid" v-loading="loadingDocs">
          <!-- 全选操作 -->
          <div class="grid-header" v-if="filteredDocuments.length > 0">
            <el-checkbox 
              v-model="selectAllDocs" 
              :indeterminate="isDocIndeterminate"
              @change="handleSelectAllDocs"
            >
              全选
            </el-checkbox>
            <span class="selected-count" v-if="selectedDocs.length > 0">
              已选择 {{ selectedDocs.length }} 项
            </span>
          </div>

          <div 
            v-for="doc in filteredDocuments" 
            :key="doc.id"
            class="document-card"
            :class="{ selected: selectedDocId === doc.id, checked: selectedDocs.includes(doc.id) }"
            @click="selectDocument(doc)"
          >
            <div class="doc-checkbox" @click.stop>
              <el-checkbox 
                v-model="doc.selected" 
                @change="handleDocSelect(doc)"
              />
            </div>
            <div class="doc-thumbnail">
              <img v-if="doc.thumbnail" :src="doc.thumbnail" alt="" />
              <div v-else class="doc-placeholder">
                <el-icon size="40"><Document /></el-icon>
              </div>
              <div class="doc-status-badge" :class="doc.status">
                {{ getDocStatusText(doc.status) }}
              </div>
              <div class="doc-type-badge" :class="doc.docType">
                {{ doc.docType === 'court' ? '法院' : '当事人' }}
              </div>
            </div>
            <div class="doc-info">
              <span class="doc-name">{{ doc.name }}</span>
              <div class="doc-meta">
                <el-tag size="small" :type="doc.docType === 'court' ? 'primary' : 'warning'" effect="plain">
                  {{ doc.docType === 'court' ? '法院出具' : '当事人提交' }}
                </el-tag>
                <span class="doc-time">{{ doc.uploadTime || '未上传' }}</span>
              </div>
            </div>
            <div class="doc-actions" @click.stop>
              <el-dropdown trigger="click">
                <el-button link size="small">
                  <el-icon><MoreFilled /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handlePreviewDoc(doc)">
                      <el-icon><View /></el-icon>
                      预览
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleDownloadDoc(doc)">
                      <el-icon><Download /></el-icon>
                      下载
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleRenameDoc(doc)">
                      <el-icon><Edit /></el-icon>
                      重命名
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="handleDeleteDoc(doc)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="filteredDocuments.length === 0 && !loadingDocs" class="empty-state">
            <el-icon size="64" color="#c0c4cc"><Document /></el-icon>
            <span>暂无文书</span>
            <el-button type="primary" @click="handleAddDocument">上传文书</el-button>
          </div>
        </div>

        <!-- 文书详情预览抽屉 -->
        <el-drawer
          v-model="previewDrawerVisible"
          title="文书预览"
          direction="rtl"
          size="60%"
        >
          <div v-if="previewDoc" class="doc-preview">
            <div class="preview-header">
              <div class="preview-info">
                <h3>{{ previewDoc.name }}</h3>
                <div class="preview-meta">
                  <el-tag size="small" :type="previewDoc.docType === 'court' ? 'primary' : 'warning'">
                    {{ previewDoc.docType === 'court' ? '法院出具' : '当事人提交' }}
                  </el-tag>
                  <span>上传时间：{{ previewDoc.uploadTime || '-' }}</span>
                </div>
              </div>
              <div class="preview-actions">
                <el-button type="primary" @click="handleAIRecognizeFromPreview">
                  <el-icon><MagicStick /></el-icon>
                  AI识别
                </el-button>
                <el-button @click="handleDownloadDoc(previewDoc)">
                  <el-icon><Download /></el-icon>
                  下载
                </el-button>
              </div>
            </div>
            <div class="preview-content">
              <img v-if="previewDoc.thumbnail" :src="previewDoc.thumbnail" alt="文书预览" class="preview-image" />
              <div v-else class="preview-placeholder">
                <el-icon size="80"><Document /></el-icon>
                <span>暂无预览图</span>
              </div>
            </div>
          </div>
        </el-drawer>
      </main>

      <!-- 右侧：AI识别录入面板 -->
      <aside class="right-sidebar" :class="{ collapsed: rightCollapsed }">
        <div class="sidebar-header">
          <el-button :icon="rightCollapsed ? 'Expand' : 'Fold'" text @click="rightCollapsed = !rightCollapsed" />
          <span v-if="!rightCollapsed">AI智能录入</span>
        </div>

        <div v-if="!rightCollapsed" class="ai-panel-content">
          <!-- 当前文书信息 -->
          <div class="current-doc-info" v-if="selectedDocument">
            <span class="doc-label">当前文书</span>
            <span class="doc-title">{{ selectedDocument.name }}</span>
            <el-tag size="small" :type="selectedDocument.status === 'confirmed' ? 'success' : 'info'">
              {{ getDocStatusText(selectedDocument.status) }}
            </el-tag>
          </div>

          <!-- 上传区域 -->
          <div 
            class="upload-zone" 
            :class="{ 'has-file': uploadFile, 'dragging': isDragging }"
            @drop.prevent="handleDrop"
            @dragover.prevent="isDragging = true"
            @dragleave.prevent="isDragging = false"
            @click="triggerUpload"
          >
            <input 
              ref="fileInputRef" 
              type="file" 
              accept="image/*,.pdf" 
              multiple 
              style="display: none"
              @change="handleFileChange"
            />
            <template v-if="!uploadFile">
              <div class="upload-icon">
                <el-icon size="48"><Plus /></el-icon>
              </div>
              <span class="upload-text">点击或拖拽上传文书</span>
              <span class="upload-hint">支持 JPG/PNG/BMP/PDF</span>
            </template>
            <template v-else>
              <div class="file-preview">
                <img v-if="isImage(uploadFile)" :src="previewUrl" alt="" />
                <div v-else class="pdf-icon">
                  <el-icon size="48"><Document /></el-icon>
                </div>
                <span class="file-name">{{ uploadFile.name }}</span>
                <el-button size="small" @click.stop="clearUpload">清除</el-button>
              </div>
            </template>
          </div>

          <!-- 上传进度 -->
          <div v-if="uploading" class="upload-progress">
            <el-progress :percentage="uploadProgress" :stroke-width="8" status="success" />
            <span>上传中... {{ uploadProgress }}%</span>
          </div>

          <!-- 动态表单 -->
          <div class="dynamic-form" v-if="selectedDocument || uploadFile">
            <div class="form-header">
              <span>表单字段</span>
              <el-button text size="small" @click="resetForm">重置</el-button>
            </div>
            <el-form 
              ref="formRef"
              :model="formData" 
              label-width="100px"
              class="ai-form"
            >
              <el-form-item 
                v-for="field in formFields" 
                :key="field.key"
                :label="field.label"
                :required="field.required"
              >
                <el-input 
                  v-if="field.type === 'text'"
                  v-model="formData[field.key]"
                  :placeholder="field.placeholder"
                />
                <el-input 
                  v-else-if="field.type === 'textarea'"
                  v-model="formData[field.key]"
                  type="textarea"
                  :rows="3"
                  :placeholder="field.placeholder"
                />
                <el-date-picker
                  v-else-if="field.type === 'date'"
                  v-model="formData[field.key]"
                  type="date"
                  placeholder="选择日期"
                  style="width: 100%"
                />
                <el-select 
                  v-else-if="field.type === 'select'"
                  v-model="formData[field.key]"
                  placeholder="请选择"
                  style="width: 100%"
                >
                  <el-option 
                    v-for="opt in field.options" 
                    :key="opt.value" 
                    :label="opt.label" 
                    :value="opt.value" 
                  />
                </el-select>
                <span v-else-if="field.type === 'info'" class="field-info">
                  {{ formData[field.key] || '-' }}
                </span>
              </el-form-item>
            </el-form>
          </div>

          <!-- 表单状态指示 -->
          <div v-if="hasChanges" class="form-changes-indicator">
            <el-icon><Edit /></el-icon>
            表单有未保存的修改
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button 
              type="primary" 
              :loading="recognizing"
              :disabled="!uploadFile || recognizing"
              @click="handleAIRecognize"
            >
              <el-icon v-if="!recognizing"><MagicStick /></el-icon>
              AI智能识别
            </el-button>
            <el-button @click="handleSaveDraft" :disabled="!hasChanges">
              保存草稿
            </el-button>
            <el-button 
              type="success" 
              @click="handleConfirm"
              :disabled="!formData || Object.keys(formData).length === 0"
            >
              确认修改
            </el-button>
          </div>
        </div>
      </aside>
    </div>

    <!-- 新增文书对话框 -->
    <el-dialog v-model="addDocDialogVisible" title="新增文书" width="500px">
      <el-form :model="addDocForm" label-width="100px">
        <el-form-item label="文书名称" required>
          <el-input v-model="addDocForm.name" placeholder="请输入文书名称" />
        </el-form-item>
        <el-form-item label="文书类型" required>
          <el-select v-model="addDocForm.docType" placeholder="请选择文书类型" style="width: 100%">
            <el-option label="法院出具" value="court" />
            <el-option label="当事人提交" value="party" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属阶段" required>
          <el-select v-model="addDocForm.stage" placeholder="请选择所属阶段" style="width: 100%" @change="addDocForm.nodeId = ''">
            <el-option v-for="stage in stageListData" :key="stage.id" :label="stage.name" :value="stage.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联节点">
          <el-select v-model="addDocForm.nodeId" placeholder="可选 - 关联到具体节点" clearable style="width: 100%">
            <el-option v-for="node in getNodesForStage(addDocForm.stage)" :key="node.id" :label="node.name" :value="node.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addDocForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDocDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddDoc">确认添加</el-button>
      </template>
    </el-dialog>

    <!-- 重命名对话框 -->
    <el-dialog v-model="renameDialogVisible" title="重命名文书" width="400px">
      <el-form>
        <el-form-item label="新名称">
          <el-input v-model="newDocName" placeholder="请输入新名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRename">确认</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px">
      <div class="delete-confirm-content">
        <el-icon size="48" color="#f56c6c"><Warning /></el-icon>
        <p>确认删除文书 "{{ currentDeleteDoc?.name }}" 吗？</p>
        <p class="delete-hint">此操作不可恢复，请谨慎操作。</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDeleteDoc">确认删除</el-button>
      </template>
    </el-dialog>

    <!-- 延期申请对话框 -->
    <el-dialog v-model="extensionDialogVisible" title="申请期限延长" width="600px" destroy-on-close>
      <div class="extension-dialog-content">
        <!-- 当前期限信息 -->
        <div class="current-deadline-info">
          <div class="info-item">
            <span class="label">原定期限</span>
            <span class="value">{{ originalDeadline }}</span>
          </div>
          <div class="info-item">
            <span class="label">剩余天数</span>
            <span class="value" :class="{ 'text-danger': caseData.daysLeft <= 3, 'text-warning': caseData.daysLeft > 3 && caseData.daysLeft <= 7 }">
              {{ caseData.daysLeft >= 0 ? `${caseData.daysLeft} 天` : `已超期 ${Math.abs(caseData.daysLeft)} 天` }}
            </span>
          </div>
        </div>

        <!-- 延期类型提示 -->
        <el-alert
          v-if="extensionForm.approvalRequired"
          :title="extensionForm.approvalTip"
          type="warning"
          :closable="false"
          show-icon
          class="approval-alert"
        />

        <el-form ref="extensionFormRef" :model="extensionForm" :rules="extensionRules" label-width="100px">
          <el-form-item label="延期天数" prop="extendDays">
            <el-input-number 
              v-model="extensionForm.extendDays" 
              :min="1" 
              :max="extensionForm.maxExtendDays"
              @change="handleExtendDaysChange"
            />
            <span class="form-tip">最长可延长 {{ extensionForm.maxExtendDays }} 天</span>
          </el-form-item>

          <el-form-item label="延期原因" prop="reason">
            <el-select v-model="extensionForm.reason" placeholder="请选择延期原因" style="width: 100%" @change="handleReasonChange">
              <el-option label="案件复杂，需要补充侦查" value="CASE_COMPLEX" />
              <el-option label="涉案人员众多" value="MANY_PARTIES" />
              <el-option label="需要等待其他案件结果" value="DEPENDENT_CASE" />
              <el-option label="不可抗力因素" value="FORCE_MAJEURE" />
              <el-option label="其他原因" value="OTHER" />
            </el-select>
          </el-form-item>

          <el-form-item label="原因说明" prop="reasonDetail" v-if="extensionForm.reason === 'OTHER'">
            <el-input 
              v-model="extensionForm.reasonDetail" 
              type="textarea" 
              :rows="3" 
              placeholder="请详细说明延期原因"
            />
          </el-form-item>

          <el-form-item label="证明材料" prop="materials">
            <div class="materials-upload">
              <el-upload
                ref="materialsUploadRef"
                :auto-upload="false"
                :file-list="extensionForm.materials"
                :on-change="handleMaterialsChange"
                :on-remove="handleMaterialsRemove"
                multiple
                accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
              >
                <el-button type="primary" plain>
                  <el-icon><Upload /></el-icon>
                  上传证明材料
                </el-button>
              </el-upload>
              <div class="materials-hint">
                <span>支持上传 PDF、图片、Word 文档作为延期证明材料</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="新到期日">
            <span class="new-deadline-preview">
              <el-icon><Calendar /></el-icon>
              {{ newDeadlinePreview }}
            </span>
          </el-form-item>

          <!-- 审批信息（仅当需要审批时显示） -->
          <div v-if="extensionForm.approvalRequired" class="approval-info-section">
            <el-divider>审批信息</el-divider>
            <el-form-item label="审批人">
              <span class="approver-name">{{ extensionForm.approverName }}</span>
              <el-tag size="small" type="info" style="margin-left: 8px">{{ extensionForm.approverRole }}</el-tag>
            </el-form-item>
            <el-form-item label="审批说明">
              <el-input 
                v-model="extensionForm.approvalNote" 
                type="textarea" 
                :rows="2" 
                placeholder="提交后将通知审批人进行审批，请简要说明延期必要性"
              />
            </el-form-item>
          </div>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="extensionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExtension" :loading="submittingExtension">
          提交{{ extensionForm.approvalRequired ? '审批' : '延期' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 延期历史记录对话框 -->
    <el-dialog v-model="extensionHistoryVisible" title="延期记录" width="700px">
      <div class="extension-history-content">
        <el-timeline>
          <el-timeline-item
            v-for="(record, index) in extensionHistory"
            :key="index"
            :type="getTimelineItemType(record.status)"
            :hollow="record.status === 'PENDING'"
          >
            <div class="timeline-item-content">
              <div class="timeline-header">
                <span class="timeline-title">
                  {{ record.action === 'APPLY' ? '申请延期' : record.action === 'APPROVE' ? '审批通过' : record.action === 'REJECT' ? '审批驳回' : '自动延长' }}
                </span>
                <el-tag size="small" :type="getStatusTagType(record.status)">
                  {{ getStatusText(record.status) }}
                </el-tag>
              </div>
              <div class="timeline-body">
                <p v-if="record.extendDays">延长 {{ record.extendDays }} 天</p>
                <p v-if="record.originalDate">原期限：{{ record.originalDate }}</p>
                <p v-if="record.newDate">新期限：{{ record.newDate }}</p>
                <p v-if="record.reason">原因：{{ record.reason }}</p>
                <p v-if="record.approver">审批人：{{ record.approver }}</p>
                <p v-if="record.comment">备注：{{ record.comment }}</p>
              </div>
              <div class="timeline-footer">
                <span class="timeline-time">{{ record.time }}</span>
                <span class="timeline-operator">{{ record.operator }}</span>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-if="extensionHistory.length === 0" description="暂无延期记录" />
      </div>
    </el-dialog>

    <!-- 流程节点管理对话框 -->
    <el-dialog 
      v-model="nodeManagementDialogVisible" 
      :title="nodeManagementMode === 'add' ? '添加流程节点' : '移除流程节点'" 
      width="700px"
      destroy-on-close
    >
      <div class="node-management-content">
        <!-- 阶段筛选 -->
        <div class="filter-bar">
          <el-select v-model="nodeStageFilter" placeholder="筛选阶段" clearable style="width: 150px">
            <el-option v-for="stage in stageListData" :key="stage.id" :label="stage.name" :value="stage.id" />
          </el-select>
          <span class="filter-hint" v-if="nodeManagementMode === 'add'">
            已添加 {{ getAvailableNodes().length - filteredAvailableNodes.length }} / {{ getAvailableNodes().length }} 个节点
          </span>
          <span class="filter-hint" v-else>
            已添加 {{ customNodes.length }} 个自定义节点
          </span>
        </div>

        <!-- 节点选择列表 -->
        <div class="node-list">
          <el-checkbox-group v-model="selectedNodeIds">
            <div 
              v-for="node in filteredAvailableNodes" 
              :key="node.id"
              class="node-select-item"
            >
              <el-checkbox :value="node.id" :label="node.id">
                <div class="node-select-content">
                  <span class="node-select-name">{{ node.name }}</span>
                  <span class="node-select-stage">{{ STAGE_NAMES[node.stage] || node.stage }}</span>
                </div>
              </el-checkbox>
              <el-tag size="small" :color="STAGE_COLORS[node.stage]" effect="dark">
                {{ STAGE_NAMES[node.stage] || node.stage }}
              </el-tag>
            </div>
          </el-checkbox-group>
          <el-empty 
            v-if="filteredAvailableNodes.length === 0" 
            :description="nodeManagementMode === 'add' ? '暂无可添加的节点' : '暂无自定义节点'" 
          />
        </div>

        <!-- 已选数量 -->
        <div class="selection-summary">
          已选择 {{ selectedNodeIds.length }} 个节点
        </div>
      </div>
      <template #footer>
        <el-button @click="nodeManagementDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="nodeManagementMode === 'add' ? confirmAddNodes() : confirmRemoveNodes()"
        >
          确认{{ nodeManagementMode === 'add' ? '添加' : '移除' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getProcessNodes, 
  getStageColor, 
  getStageName, 
  STAGE_COLORS,
  STAGE_NAMES,
  CASE_TYPES,
  CASE_TYPE_NAMES 
} from '@/utils/processConfig'
import { caseApi } from '@/utils/request'

const route = useRoute()
const router = useRouter()

// 案件ID
const caseId = computed(() => route.params.id)

// 案件类型（从API获取）
const caseType = ref('criminal')
const caseTypeName = computed(() => CASE_TYPE_NAMES[caseType.value] || '未知案件')

// 加载状态
const loading = ref(false)
const loadingDocs = ref(false)

// 侧边栏折叠状态
const leftCollapsed = ref(false)
const rightCollapsed = ref(false)

// 案件数据 - 从API获取
const caseData = reactive({
  caseNo: '',
  caseName: '',
  riskLevel: 'high',
  riskText: '高风险',
  daysLeft: 0,
  status: '',
  currentStageCode: ''
})

// 阶段列表数据 - 根据案件类型从配置获取
const stageListData = ref([])

// 自定义流程节点 - 用户可自主增删
const customNodes = ref([])

// 自定义文书 - 用户可自主增删
const customDocuments = ref([])

// ==================== 延期相关数据 ====================

// 延期申请对话框
const extensionDialogVisible = ref(false)
const extensionFormRef = ref(null)
const submittingExtension = ref(false)

// 延期表单数据
const extensionForm = reactive({
  extendDays: 7,
  maxExtendDays: 30,
  reason: '',
  reasonDetail: '',
  materials: [],
  approvalRequired: false,
  approvalTip: '',
  approverName: '',
  approverRole: '',
  approvalNote: ''
})

// 延期表单验证规则
const extensionRules = {
  extendDays: [{ required: true, message: '请输入延期天数', trigger: 'change' }],
  reason: [{ required: true, message: '请选择延期原因', trigger: 'change' }],
  reasonDetail: [{ required: true, message: '请详细说明延期原因', trigger: 'blur' }]
}

// 延期历史记录对话框
const extensionHistoryVisible = ref(false)

// 延期历史记录（演示数据）
const extensionHistory = ref([
  {
    action: 'APPLY',
    status: 'PENDING',
    extendDays: 7,
    originalDate: '2026-05-01',
    newDate: '2026-05-08',
    reason: '案件复杂，需要补充侦查',
    approver: '张处长',
    comment: '因案件涉及多个被告人，需要补充相关证据材料',
    time: '2026-04-24 10:30',
    operator: '李检察官'
  }
])

// 当前生效的延期
const currentExtension = ref(null)
const pendingExtension = ref(null)

// 计算属性：是否有生效的延期
const hasActiveExtension = computed(() => currentExtension.value !== null)

// 原定期限（演示数据）
const originalDeadline = computed(() => {
  if (caseData.daysLeft > 0) {
    const date = new Date()
    date.setDate(date.getDate() + caseData.daysLeft)
    return date.toLocaleDateString('zh-CN')
  }
  return '2026-05-01'
})

// 新到期日预览
const newDeadlinePreview = computed(() => {
  if (extensionForm.extendDays > 0) {
    const date = new Date()
    date.setDate(date.getDate() + caseData.daysLeft + extensionForm.extendDays)
    return date.toLocaleDateString('zh-CN')
  }
  return '-'
})

// 新期限（延期生效后）
const newDeadline = computed(() => {
  if (currentExtension.value) {
    const date = new Date(originalDeadline.value)
    date.setDate(date.getDate() + currentExtension.value.extendDays)
    return date.toLocaleDateString('zh-CN')
  }
  return '-'
})

// 打开延期申请对话框
const openExtensionDialog = () => {
  // 重置表单
  extensionForm.extendDays = Math.min(7, caseData.daysLeft > 0 ? caseData.daysLeft : 7)
  extensionForm.maxExtendDays = 30
  extensionForm.reason = ''
  extensionForm.reasonDetail = ''
  extensionForm.materials = []
  extensionForm.approvalRequired = false
  extensionForm.approvalTip = ''
  extensionForm.approverName = ''
  extensionForm.approverRole = ''
  extensionForm.approvalNote = ''

  // 判断是否需要审批（演示：剩余天数<=3或已超期时需要审批）
  if (caseData.daysLeft <= 3) {
    extensionForm.approvalRequired = true
    extensionForm.approvalTip = '由于案件即将超期/已超期，申请需报请部门负责人审批'
    extensionForm.approverName = '张处长'
    extensionForm.approverRole = '部门负责人'
  } else if (caseData.daysLeft <= 7) {
    extensionForm.approvalRequired = true
    extensionForm.approvalTip = '由于案件剩余期限较短，申请需报请部门负责人审批'
    extensionForm.approverName = '张处长'
    extensionForm.approverRole = '部门负责人'
  }

  // 系统自动延长的提示
  if (caseData.daysLeft > 7) {
    extensionForm.approvalTip = '由于案件剩余期限充足，系统将自动批准延期申请'
  }

  extensionDialogVisible.value = true
}

// 延期天数变化
const handleExtendDaysChange = (val) => {
  if (val > extensionForm.maxExtendDays) {
    extensionForm.extendDays = extensionForm.maxExtendDays
  }
}

// 延期原因变化
const handleReasonChange = (val) => {
  if (val !== 'OTHER') {
    extensionForm.reasonDetail = ''
  }
  // 根据原因自动调整最长可延期天数（演示逻辑）
  if (val === 'CASE_COMPLEX') {
    extensionForm.maxExtendDays = 30
  } else if (val === 'MANY_PARTIES') {
    extensionForm.maxExtendDays = 15
  } else if (val === 'DEPENDENT_CASE') {
    extensionForm.maxExtendDays = 60
  } else if (val === 'FORCE_MAJEURE') {
    extensionForm.maxExtendDays = 30
  } else {
    extensionForm.maxExtendDays = 30
  }
}

// 材料上传变化
const handleMaterialsChange = (file, fileList) => {
  extensionForm.materials = fileList
}

// 材料移除
const handleMaterialsRemove = (file, fileList) => {
  extensionForm.materials = fileList
}

// 提交延期申请
const submitExtension = async () => {
  try {
    await extensionFormRef.value.validate()

    submittingExtension.value = true

    // 模拟提交
    await new Promise(resolve => setTimeout(resolve, 1500))

    if (extensionForm.approvalRequired) {
      // 需要审批的情况
      pendingExtension.value = {
        extendDays: extensionForm.extendDays,
        approver: extensionForm.approverName,
        reason: extensionForm.reason,
        reasonDetail: extensionForm.reasonDetail,
        materials: extensionForm.materials.length,
        approvalNote: extensionForm.approvalNote
      }

      // 添加到历史记录
      extensionHistory.value.unshift({
        action: 'APPLY',
        status: 'PENDING',
        extendDays: extensionForm.extendDays,
        originalDate: originalDeadline.value,
        newDate: newDeadlinePreview.value,
        reason: extensionForm.reason === 'OTHER' ? extensionForm.reasonDetail : getReasonText(extensionForm.reason),
        time: new Date().toLocaleString('zh-CN'),
        operator: '李检察官',
        comment: extensionForm.approvalNote || '延期申请提交，等待审批'
      })

      ElMessage.success('延期申请已提交，等待审批人审批')
    } else {
      // 不需要审批的情况 - 系统自动批准
      currentExtension.value = {
        extendDays: extensionForm.extendDays,
        originalDate: originalDeadline.value,
        newDate: newDeadlinePreview.value,
        reason: extensionForm.reason
      }

      // 更新案件的剩余天数
      caseData.daysLeft = caseData.daysLeft + extensionForm.extendDays

      // 添加到历史记录
      extensionHistory.value.unshift({
        action: 'AUTO_APPROVE',
        status: 'APPROVED',
        extendDays: extensionForm.extendDays,
        originalDate: originalDeadline.value,
        newDate: newDeadlinePreview.value,
        reason: extensionForm.reason === 'OTHER' ? extensionForm.reasonDetail : getReasonText(extensionForm.reason),
        time: new Date().toLocaleString('zh-CN'),
        operator: '系统',
        comment: '系统自动批准延期'
      })

      ElMessage.success('延期申请已通过，案件期限已自动延长')
    }

    extensionDialogVisible.value = false
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    submittingExtension.value = false
  }
}

// 获取原因文本
const getReasonText = (reason) => {
  const map = {
    'CASE_COMPLEX': '案件复杂，需要补充侦查',
    'MANY_PARTIES': '涉案人员众多',
    'DEPENDENT_CASE': '需要等待其他案件结果',
    'FORCE_MAJEURE': '不可抗力因素',
    'OTHER': '其他原因'
  }
  return map[reason] || reason
}

// 查看延期历史
const viewExtensionHistory = () => {
  extensionHistoryVisible.value = true
}

// 获取时间线项目类型
const getTimelineItemType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    'PENDING': '待审批',
    'APPROVED': '已通过',
    'REJECTED': '已驳回'
  }
  return map[status] || status
}

// 加载案件详情
const loadCaseDetail = async () => {
  if (!caseId.value) return
  
  loading.value = true
  try {
    const response = await caseApi.getDetail(caseId.value)
    const data = response.data || response
    
    // 填充案件数据
    caseData.caseNo = data.caseNo || ''
    caseData.caseName = data.caseName || ''
    caseData.status = data.status || ''
    caseData.currentStageCode = data.currentStageCode || ''
    
    // 根据案件类型设置流程
    if (data.caseType) {
      caseType.value = data.caseType
    }
    
    // 计算风险等级和剩余天数（可以根据期限计算）
    caseData.riskLevel = 'medium'
    caseData.riskText = '正常'
    caseData.daysLeft = 15
    
    // 加载流程配置
    loadProcessConfig()
    
    // 如果有当前阶段，自动选中
    if (caseData.currentStageCode) {
      const stage = stageListData.value.find(s => s.id === caseData.currentStageCode)
      if (stage) {
        selectStage(stage)
      }
    }
  } catch (error) {
    console.error('加载案件详情失败:', error)
    ElMessage.error('加载案件详情失败')
    // 使用默认配置
    loadProcessConfig()
  } finally {
    loading.value = false
  }
}

// 加载流程配置
const loadProcessConfig = () => {
  const nodes = getProcessNodes(caseType.value)
  
  // 合并默认节点和自定义节点
  const allNodes = [...nodes, ...customNodes.value]
  
  // 按阶段分组
  const stageMap = {}
  allNodes.forEach(node => {
    if (!stageMap[node.stage]) {
      stageMap[node.stage] = {
        id: node.stage,
        name: STAGE_NAMES[node.stage] || node.stage,
        color: STAGE_COLORS[node.stage] || '#909399',
        completed: false,
        docCount: 0,
        subStages: []
      }
    }
    // 统计文书数量（来自节点配置和自定义文书）
    const nodeDocs = node.documents ? node.documents.length : 0
    const customDocCount = customDocuments.value.filter(d => d.nodeId === node.id).length
    stageMap[node.stage].docCount += nodeDocs + customDocCount
  })
  
  // 转换为数组
  stageListData.value = Object.values(stageMap)
}

// 当前选中的阶段
const currentStageId = ref('')
const currentSubStageId = ref('')

// computed - 使用 stageListData
const currentStageName = computed(() => {
  if (currentStageId.value) {
    const stage = stageListData.value.find(s => s.id === currentStageId.value)
    return stage?.name || '全部'
  }
  return caseTypeName.value + '流程'
})

// 展开的子阶段
const expandedStages = ref([])

// 文书列表 - 根据当前阶段动态显示
const documents = ref([])
const selectedDocs = ref([])

// 当前选中的文书
const selectedDocId = ref(null)
const selectedDocument = computed(() => documents.value.find(d => d.id === selectedDocId.value))

// 文书筛选
const docSearchKeyword = ref('')
const docStatusFilter = ref('')
const docTypeFilter = ref('')

// 全选
const selectAllDocs = ref(false)
const isDocIndeterminate = computed(() => selectedDocs.value.length > 0 && selectedDocs.value.length < filteredDocuments.value.length)

// 根据当前阶段获取文书
const loadDocumentsByStage = () => {
  loadingDocs.value = true
  const nodes = getProcessNodes(caseType.value)
  const allNodes = [...nodes, ...customNodes.value]
  const stageNodes = allNodes.filter(node => node.stage === currentStageId.value)
  
  const docs = []
  stageNodes.forEach((node, nodeIndex) => {
    // 标记是否为自定义节点
    const isCustomNode = node.isCustom || false
    
    // 法院文书（来自节点配置）
    if (node.documents) {
      node.documents.forEach((docName, docIndex) => {
        docs.push({
          id: `${node.id}_court_${docIndex}`,
          name: docName,
          uploadTime: null,
          status: 'not_uploaded',
          thumbnail: null,
          docType: 'court',
          stage: node.stage,
          stageName: node.name,
          nodeId: node.id,
          isCustomNode,
          selected: false
        })
      })
    }
    // 当事人提交文书（来自节点配置）
    if (node.submitDocuments) {
      node.submitDocuments.forEach((docName, docIndex) => {
        docs.push({
          id: `${node.id}_party_${docIndex}`,
          name: docName,
          uploadTime: null,
          status: 'not_uploaded',
          thumbnail: null,
          docType: 'party',
          stage: node.stage,
          stageName: node.name,
          nodeId: node.id,
          isCustomNode,
          selected: false
        })
      })
    }
  })
  
  // 添加自定义文书
  customDocuments.value.forEach((customDoc, index) => {
    if (customDoc.stage === currentStageId.value) {
      docs.push({
        id: `custom_${index}_${customDoc.id}`,
        name: customDoc.name,
        uploadTime: null,
        status: 'not_uploaded',
        thumbnail: null,
        docType: customDoc.docType || 'court',
        stage: customDoc.stage,
        stageName: customDoc.stageName || STAGE_NAMES[customDoc.stage] || customDoc.stage,
        nodeId: customDoc.nodeId,
        isCustomDoc: true,
        selected: false
      })
    }
  })
  
  documents.value = docs
  loadingDocs.value = false
}

const filteredDocuments = computed(() => {
  return documents.value.filter(doc => {
    const matchSearch = !docSearchKeyword.value || doc.name.includes(docSearchKeyword.value)
    const matchStatus = !docStatusFilter.value || doc.status === docStatusFilter.value
    const matchType = !docTypeFilter.value || doc.docType === docTypeFilter.value
    return matchSearch && matchStatus && matchType
  })
})

// 上传相关
const fileInputRef = ref(null)
const uploadFile = ref(null)
const previewUrl = ref('')
const uploading = ref(false)
const uploadProgress = ref(0)
const isDragging = ref(false)

// 表单相关
const formRef = ref(null)
const formData = reactive({})
const formFields = ref([
  { key: 'docNo', label: '文书编号', type: 'text', placeholder: '请输入文书编号', required: true },
  { key: 'docType', label: '文书类型', type: 'select', options: [
    { label: '起诉书', value: 'indictment' },
    { label: '判决书', value: 'judgment' },
    { label: '裁定书', value: 'ruling' }
  ], required: true },
  { key: 'defendant', label: '被告人', type: 'text', placeholder: '请输入被告人姓名', required: true },
  { key: 'crime', label: '罪名', type: 'select', options: [
    { label: '盗窃罪', value: 'theft' },
    { label: '诈骗罪', value: 'fraud' },
    { label: '故意伤害罪', value: 'assault' }
  ], required: true },
  { key: 'caseAmount', label: '涉案金额', type: 'text', placeholder: '请输入涉案金额', required: false },
  { key: 'prosecutor', label: '公诉人', type: 'text', placeholder: '请输入公诉人姓名', required: true },
  { key: 'court', label: '审理法院', type: 'text', placeholder: '请输入审理法院', required: true },
  { key: 'filingDate', label: '立案日期', type: 'date', required: false },
  { key: 'description', label: '案件描述', type: 'textarea', placeholder: '请输入案件描述', required: false }
])

// AI识别状态
const recognizing = ref(false)

// 预览抽屉
const previewDrawerVisible = ref(false)
const previewDoc = ref(null)

// 新增文书对话框
const addDocDialogVisible = ref(false)
const addDocForm = reactive({
  name: '',
  docType: 'court',
  stage: '',
  nodeId: '',
  remark: ''
})

// 重命名对话框
const renameDialogVisible = ref(false)
const newDocName = ref('')
const currentRenameDoc = ref(null)

// 删除对话框
const deleteDialogVisible = ref(false)
const currentDeleteDoc = ref(null)

// 节点管理对话框
const nodeManagementDialogVisible = ref(false)
const nodeManagementMode = ref('add') // 'add' | 'remove'
const availableNodesForSelection = ref([]) // 可选的节点列表
const selectedNodeIds = ref([]) // 已选择的节点ID

// 阶段选择器（用于节点管理）
const nodeStageFilter = ref('')

// 获取可选节点列表（排除已添加的自定义节点）
const getAvailableNodes = () => {
  const allNodes = getProcessNodes(caseType.value)
  const existingCustomNodeIds = customNodes.value.map(n => n.id)
  const existingDefaultNodeIds = allNodes.map(n => n.id)
  const allNodeIds = [...existingDefaultNodeIds, ...existingCustomNodeIds]
  
  // 返回不在案件中的节点
  return allNodes.filter(node => !customNodes.value.some(cn => cn.id === node.id))
}

// 打开节点管理对话框（添加模式）
const openAddNodesDialog = () => {
  nodeManagementMode.value = 'add'
  nodeStageFilter.value = ''
  selectedNodeIds.value = []
  availableNodesForSelection.value = getAvailableNodes()
  nodeManagementDialogVisible.value = true
}

// 打开节点管理对话框（移除模式）
const openRemoveNodesDialog = () => {
  nodeManagementMode.value = 'remove'
  nodeStageFilter.value = ''
  selectedNodeIds.value = []
  availableNodesForSelection.value = [...customNodes.value]
  nodeManagementDialogVisible.value = true
}

// 确认添加节点
const confirmAddNodes = () => {
  const nodesToAdd = availableNodesForSelection.value.filter(node => 
    selectedNodeIds.value.includes(node.id)
  )
  
  if (nodesToAdd.length === 0) {
    ElMessage.warning('请选择要添加的节点')
    return
  }
  
  nodesToAdd.forEach(node => {
    if (!customNodes.value.some(n => n.id === node.id)) {
      customNodes.value.push({ ...node, isCustom: true })
    }
  })
  
  ElMessage.success(`成功添加 ${nodesToAdd.length} 个流程节点`)
  nodeManagementDialogVisible.value = false
  
  // 刷新界面
  loadProcessConfig()
  loadDocumentsByStage()
}

// 确认移除节点
const confirmRemoveNodes = () => {
  if (selectedNodeIds.value.length === 0) {
    ElMessage.warning('请选择要移除的节点')
    return
  }
  
  // 移除选中的节点
  customNodes.value = customNodes.value.filter(node => 
    !selectedNodeIds.value.includes(node.id)
  )
  
  // 同时移除这些节点关联的自定义文书
  customDocuments.value = customDocuments.value.filter(doc => 
    !selectedNodeIds.value.includes(doc.nodeId)
  )
  
  ElMessage.success(`成功移除 ${selectedNodeIds.value.length} 个流程节点`)
  nodeManagementDialogVisible.value = false
  
  // 刷新界面
  loadProcessConfig()
  loadDocumentsByStage()
}

// 过滤可选节点
const filteredAvailableNodes = computed(() => {
  if (!nodeStageFilter.value) {
    return availableNodesForSelection.value
  }
  return availableNodesForSelection.value.filter(node => node.stage === nodeStageFilter.value)
})

// 是否有未保存的修改
const hasChanges = computed(() => {
  return Object.keys(formData).some(key => formData[key] !== '')
})

// 初始化表单数据
const initFormData = () => {
  formFields.value.forEach(field => {
    formData[field.key] = ''
  })
}

// 选择阶段 - 同时加载该阶段的文书
const selectStage = (stage) => {
  currentStageId.value = stage.id
  currentSubStageId.value = ''
  selectedDocId.value = null
  selectedDocs.value = []
  // 加载该阶段的文书
  loadDocumentsByStage()
}

// 切换子阶段展开
const toggleSubStage = (stageId) => {
  const index = expandedStages.value.indexOf(stageId)
  if (index > -1) {
    expandedStages.value.splice(index, 1)
  } else {
    expandedStages.value.push(stageId)
  }
}

// 切换子阶段
const selectSubStage = (stage, sub) => {
  currentStageId.value = stage.id
  currentSubStageId.value = sub.id
}

// 获取某阶段下的节点
const getStageNodes = (stageId) => {
  const nodes = getProcessNodes(caseType.value)
  // 合并默认节点和自定义节点
  const allNodes = [...nodes, ...customNodes.value]
  return allNodes.filter(node => node.stage === stageId)
}

// 选择文书
const selectDocument = (doc) => {
  selectedDocId.value = doc.id
  if (doc.status === 'recognized' || doc.status === 'confirmed') {
    Object.assign(formData, {
      docNo: '〔2026〕J15号',
      docType: 'indictment',
      defendant: '张三',
      crime: 'theft',
      caseAmount: '15000',
      prosecutor: '李检察官',
      court: '北京市朝阳区人民法院',
      filingDate: '2026-04-10'
    })
  } else {
    initFormData()
  }
}

// 文书选择
const handleDocSelect = (doc) => {
  const index = selectedDocs.value.indexOf(doc.id)
  if (index > -1) {
    selectedDocs.value.splice(index, 1)
  } else {
    selectedDocs.value.push(doc.id)
  }
}

const handleSelectAllDocs = (checked) => {
  if (checked) {
    selectedDocs.value = filteredDocuments.value.map(d => d.id)
  } else {
    selectedDocs.value = []
  }
}

// 批量上传
const handleBatchUpload = () => {
  if (selectedDocs.value.length === 0) {
    ElMessage.warning('请先选择要上传的文书')
    return
  }
  ElMessage.info(`已选择 ${selectedDocs.value.length} 份文书进行批量上传`)
}

// 预览文书
const handlePreviewDoc = (doc) => {
  previewDoc.value = doc
  previewDrawerVisible.value = true
}

const handleAIRecognizeFromPreview = () => {
  if (previewDoc.value) {
    selectedDocId.value = previewDoc.value.id
    previewDrawerVisible.value = false
    rightCollapsed.value = false
    handleAIRecognize()
  }
}

// 切换案件类型
const handleChangeCaseType = (type) => {
  caseType.value = type
  loadProcessConfig()
  currentStageId.value = ''
  selectedDocId.value = null
  documents.value = []
  // 重新选中第一个阶段
  if (stageListData.value.length > 0) {
    selectStage(stageListData.value[0])
  }
}

// 获取文书状态文本
const getDocStatusText = (status) => {
  const map = {
    'not_uploaded': '未上传',
    'pending': '待识别',
    'recognized': '已识别',
    'confirmed': '已确认'
  }
  return map[status] || status
}

// 获取风险标签类型
const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

// 文件类型判断
const isImage = (file) => {
  return file.type.startsWith('image/')
}

// 触发上传
const triggerUpload = () => {
  fileInputRef.value?.click()
}

// 拖拽上传
const handleDrop = (e) => {
  isDragging.value = false
  const files = e.dataTransfer.files
  if (files.length > 0) {
    handleFileSelect(files[0])
  }
}

// 文件选择
const handleFileChange = (e) => {
  const files = e.target.files
  if (files.length > 0) {
    handleFileSelect(files[0])
  }
}

const handleFileSelect = (file) => {
  uploadFile.value = file
  if (isImage(file)) {
    previewUrl.value = URL.createObjectURL(file)
  }
}

// 清除上传
const clearUpload = () => {
  uploadFile.value = null
  previewUrl.value = ''
}

// 重置表单
const resetForm = () => {
  ElMessageBox.confirm('确认重置表单？未保存的内容将丢失', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    initFormData()
    uploadFile.value = null
    previewUrl.value = ''
    ElMessage.success('表单已重置')
  }).catch(() => {})
}

// AI识别
const handleAIRecognize = async () => {
  if (!uploadFile.value) {
    ElMessage.warning('请先上传文书')
    return
  }

  recognizing.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    Object.assign(formData, {
      docNo: '〔2026〕J15号',
      docType: 'indictment',
      defendant: '张三',
      crime: 'theft',
      caseAmount: '15000元',
      prosecutor: '李检察官',
      court: '北京市朝阳区人民法院',
      filingDate: '2026-04-10'
    })
    
    // 更新文书状态
    if (selectedDocId.value) {
      const doc = documents.value.find(d => d.id === selectedDocId.value)
      if (doc) {
        doc.status = 'recognized'
        doc.uploadTime = new Date().toLocaleString('zh-CN')
      }
    }
    
    ElMessage.success('AI识别完成，请核对表单内容')
  } catch (error) {
    ElMessage.error('识别失败，请重试')
  } finally {
    recognizing.value = false
  }
}

// 保存草稿
const handleSaveDraft = () => {
  ElMessage.success('草稿已保存')
}

// 确认修改
const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm('确认提交表单数据？', '确认提交', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const doc = documents.value.find(d => d.id === selectedDocId.value)
    if (doc) {
      doc.status = 'confirmed'
      doc.uploadTime = new Date().toLocaleString('zh-CN')
    }
    
    ElMessage.success('提交成功')
    initFormData()
    uploadFile.value = null
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败')
    }
  }
}

// 新增文书
const handleAddDocument = () => {
  addDocForm.name = ''
  addDocForm.docType = 'court'
  addDocForm.stage = currentStageId.value || ''
  addDocForm.nodeId = ''
  addDocForm.remark = ''
  addDocDialogVisible.value = true
}

const submitAddDoc = () => {
  if (!addDocForm.name) {
    ElMessage.warning('请输入文书名称')
    return
  }
  if (!addDocForm.stage) {
    ElMessage.warning('请选择所属阶段')
    return
  }
  
  // 添加自定义文书
  const newDoc = {
    id: `custom_doc_${Date.now()}`,
    name: addDocForm.name,
    docType: addDocForm.docType,
    stage: addDocForm.stage,
    stageName: STAGE_NAMES[addDocForm.stage] || addDocForm.stage,
    nodeId: addDocForm.nodeId || null,
    remark: addDocForm.remark
  }
  
  customDocuments.value.push(newDoc)
  
  ElMessage.success('文书添加成功')
  addDocDialogVisible.value = false
  
  // 刷新界面
  loadProcessConfig()
  loadDocumentsByStage()
}

// 获取当前阶段可选的节点列表
const getNodesForStage = (stageId) => {
  const allNodes = [...getProcessNodes(caseType.value), ...customNodes.value]
  return allNodes.filter(node => node.stage === stageId)
}

// 下载文书
const handleDownloadDoc = (doc) => {
  ElMessage.success(`正在下载: ${doc.name}`)
}

// 重命名文书
const handleRenameDoc = (doc) => {
  currentRenameDoc.value = doc
  newDocName.value = doc.name
  renameDialogVisible.value = true
}

const submitRename = () => {
  if (!newDocName.value) {
    ElMessage.warning('请输入新名称')
    return
  }
  if (currentRenameDoc.value) {
    currentRenameDoc.value.name = newDocName.value
  }
  ElMessage.success('重命名成功')
  renameDialogVisible.value = false
}

// 删除文书
const handleDeleteDoc = (doc) => {
  currentDeleteDoc.value = doc
  deleteDialogVisible.value = true
}

const confirmDeleteDoc = () => {
  if (currentDeleteDoc.value) {
    // 如果是自定义文书，从 customDocuments 中移除
    if (currentDeleteDoc.value.isCustomDoc) {
      customDocuments.value = customDocuments.value.filter(d => d.id !== currentDeleteDoc.value.id)
    }
    
    documents.value = documents.value.filter(d => d.id !== currentDeleteDoc.value.id)
    if (selectedDocId.value === currentDeleteDoc.value.id) {
      selectedDocId.value = null
    }
  }
  ElMessage.success('删除成功')
  deleteDialogVisible.value = false
  
  // 刷新界面
  loadProcessConfig()
}

// 更多操作
const handleMoreAction = (command) => {
  switch (command) {
    case 'extension':
      openExtensionDialog()
      break
    case 'export':
      ElMessage.info('导出案件功能开发中')
      break
    case 'print':
      ElMessage.info('打印案件功能开发中')
      break
    case 'share':
      ElMessage.info('分享案件功能开发中')
      break
    case 'history':
      ElMessage.info('操作记录功能开发中')
      break
  }
}

// 节点管理操作
const handleNodeManagement = (command) => {
  if (command === 'add') {
    openAddNodesDialog()
  } else if (command === 'remove') {
    openRemoveNodesDialog()
  }
}

// 返回
const goBack = () => {
  router.back()
}

// 点击其他地方关闭右键菜单
const handleClickOutside = () => {}

onMounted(() => {
  // 加载案件详情
  loadCaseDetail()
  initFormData()
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.case-detail-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
  overflow: hidden;
}

/* 顶部案件信息栏 */
.case-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

/* 延期信息展示横幅 */
.extension-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 24px;
  background: linear-gradient(135deg, #e8f4fd, #f0f9ff);
  border-bottom: 1px solid #d0e8f7;
}

.extension-info {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #409eff;
}

.extension-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.extension-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.extension-detail {
  font-size: 12px;
  color: #606266;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.case-info {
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

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.days-left {
  font-size: 14px;
  color: #67c23a;
  font-weight: 500;
}

.days-left.overdue {
  color: #f56c6c;
}

/* 三栏主内容区 */
.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
  min-height: 0;
}

/* 左侧边栏 */
.left-sidebar {
  width: 280px;
  min-width: 280px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  transition: width 0.3s, min-width 0.3s;
  overflow: hidden;
}

.left-sidebar.collapsed {
  width: 72px;
  min-width: 72px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  font-weight: 600;
  color: #303133;
}

.stage-nav {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  min-height: 0;
}

.stage-item {
  margin-bottom: 8px;
}

.stage-main {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.stage-main:hover {
  background: #f5f7fa;
}

.stage-item.active .stage-main {
  background: linear-gradient(135deg, #ecf5ff, #f0f9ff);
  border: 1px solid #409eff;
}

.stage-indicator {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.stage-info {
  flex: 1;
  margin-left: 12px;
  display: flex;
  flex-direction: column;
}

.stage-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.stage-count {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.expand-icon {
  color: #909399;
  transition: transform 0.3s;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

.stage-nodes {
  margin-left: 44px;
  margin-top: 4px;
  padding: 8px;
  background: #fafafa;
  border-radius: 6px;
}

.node-item {
  padding: 6px 8px;
  font-size: 12px;
  color: #606266;
  border-left: 2px solid #e4e7ed;
  margin-bottom: 4px;
}

.node-item:last-child {
  margin-bottom: 0;
}

.collapsed-icons {
  padding: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.collapsed-icon-item {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  opacity: 0.7;
  transition: all 0.2s;
}

.collapsed-icon-item:hover,
.collapsed-icon-item.active {
  opacity: 1;
  transform: scale(1.1);
}

/* 中间主面板 */
.center-panel {
  flex: 1;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 20px;
  overflow: hidden;
  background: #f5f7fa;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-shrink: 0;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.document-grid {
  flex: 1;
  overflow-y: auto;
  padding: 4px;
  min-height: 200px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.grid-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
}

.selected-count {
  font-size: 14px;
  color: #409eff;
}

.document-card {
  display: inline-block;
  width: 180px;
  margin-right: 16px;
  margin-bottom: 16px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
  position: relative;
}

.document-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.document-card.selected {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
}

.document-card.checked {
  border-color: #67c23a;
}

.doc-checkbox {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 10;
  opacity: 0;
  transition: opacity 0.2s;
}

.document-card:hover .doc-checkbox,
.document-card.checked .doc-checkbox {
  opacity: 1;
}

.doc-thumbnail {
  height: 120px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.doc-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.doc-placeholder {
  color: #c0c4cc;
}

.doc-status-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.doc-status-badge.not_uploaded { background: #909399; }
.doc-status-badge.pending { background: #e6a23c; }
.doc-status-badge.recognized { background: #409eff; }
.doc-status-badge.confirmed { background: #67c23a; }

.doc-type-badge {
  position: absolute;
  bottom: 8px;
  left: 8px;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
  color: #fff;
}

.doc-type-badge.court { background: rgba(64, 158, 255, 0.8); }
.doc-type-badge.party { background: rgba(230, 162, 60, 0.8); }

.doc-info {
  padding: 12px;
}

.doc-name {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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

.doc-actions {
  position: absolute;
  top: 8px;
  right: 32px;
  opacity: 0;
  transition: opacity 0.2s;
}

.document-card:hover .doc-actions {
  opacity: 1;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
  gap: 16px;
}

/* 文书预览抽屉 */
.doc-preview {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
  margin-bottom: 16px;
}

.preview-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
}

.preview-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #606266;
}

.preview-actions {
  display: flex;
  gap: 8px;
}

.preview-content {
  flex: 1;
  overflow: auto;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: #909399;
}

/* 右侧边栏 */
.right-sidebar {
  width: 400px;
  min-width: 400px;
  height: 100%;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  transition: width 0.3s, min-width 0.3s;
  overflow: hidden;
}

.right-sidebar.collapsed {
  width: 48px;
  min-width: 48px;
}

.right-sidebar .sidebar-header {
  justify-content: flex-start;
  gap: 8px;
}

.ai-panel-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow-y: auto;
  min-height: 0;
}

.current-doc-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.doc-label {
  font-size: 12px;
  color: #909399;
}

.doc-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  flex: 1;
  margin: 0 8px;
}

.upload-zone {
  border: 2px dashed #dcdfe6;
  border-radius: 12px;
  padding: 32px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  min-height: 160px;
  margin-bottom: 16px;
}

.upload-zone:hover {
  border-color: #409eff;
  background: #f5f7fa;
}

.upload-zone.has-file {
  border-style: solid;
  border-color: #67c23a;
}

.upload-zone.dragging {
  border-color: #409eff;
  background: #ecf5ff;
}

.upload-icon {
  color: #c0c4cc;
  margin-bottom: 12px;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.upload-hint {
  font-size: 12px;
  color: #909399;
}

.file-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.file-preview img {
  max-width: 100%;
  max-height: 120px;
  border-radius: 8px;
}

.pdf-icon {
  color: #f56c6c;
}

.file-name {
  font-size: 12px;
  color: #606266;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-progress {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.upload-progress span {
  font-size: 12px;
  color: #909399;
}

.dynamic-form {
  flex: 1;
  margin-bottom: 16px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.ai-form {
  background: #fafafa;
  padding: 16px;
  border-radius: 8px;
}

.field-info {
  font-size: 14px;
  color: #606266;
}

.form-changes-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #fef0f0;
  color: #f56c6c;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 12px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.action-buttons .el-button {
  width: 100%;
}

/* 删除确认 */
.delete-confirm-content {
  text-align: center;
  padding: 20px;
}

.delete-confirm-content p {
  margin: 16px 0 0 0;
  font-size: 16px;
  color: #303133;
}

.delete-hint {
  font-size: 14px;
  color: #909399;
}

/* 延期申请对话框样式 */
.extension-dialog-content {
  padding: 8px 0;
}

.current-deadline-info {
  display: flex;
  gap: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 12px;
  color: #909399;
}

.info-item .value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.approval-alert {
  margin-bottom: 20px;
}

.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}

.materials-upload {
  width: 100%;
}

.materials-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.new-deadline-preview {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #67c23a;
}

.approval-info-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e4e7ed;
}

.approver-name {
  font-weight: 600;
  color: #303133;
}

/* 延期历史记录对话框样式 */
.extension-history-content {
  max-height: 500px;
  overflow-y: auto;
  padding: 16px 0;
}

.timeline-item-content {
  padding-bottom: 8px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.timeline-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.timeline-body {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.timeline-body p {
  margin: 4px 0;
}

.timeline-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.timeline-operator {
  color: #409eff;
}

/* 节点管理对话框样式 */
.sidebar-header-actions {
  margin-left: auto;
}

.node-management-content {
  max-height: 500px;
  display: flex;
  flex-direction: column;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.filter-hint {
  font-size: 12px;
  color: #909399;
  margin-left: auto;
}

.node-list {
  flex: 1;
  overflow-y: auto;
  max-height: 400px;
  padding: 8px 0;
}

.node-select-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  margin: 4px 0;
  border-radius: 8px;
  transition: background 0.2s;
}

.node-select-item:hover {
  background: #f5f7fa;
}

.node-select-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.node-select-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.node-select-stage {
  font-size: 12px;
  color: #909399;
}

.selection-summary {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #eee;
  font-size: 14px;
  color: #606266;
  text-align: right;
}
</style>
