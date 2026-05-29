<template>
  <div class="dashboard-container handler-dashboard">
    <!-- 顶部标题 -->
    <div class="dashboard-header">
      <h1>案件受理人工作台</h1>
      <div class="header-right">
        <div class="current-time">{{ currentTime }}</div>
        <el-button type="primary" @click="handleQuickAction">
          <el-icon><Plus /></el-icon>
          快捷操作
        </el-button>
      </div>
    </div>

    <!-- 我的案件概览 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card total" @click="handleFilterCases('all')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.totalCases || 0 }}</div>
              <div class="stat-label">我的案件</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card processing" @click="handleFilterCases('processing')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.processing || 0 }}</div>
              <div class="stat-label">办理中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card pending" @click="handleFilterCases('pending')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.pending || 0 }}</div>
              <div class="stat-label">待处理</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card completed" @click="handleFilterCases('completed')">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ myStats.completed || 0 }}</div>
              <div class="stat-label">已结案</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日任务和文书管理 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>今日任务</span>
              <el-badge :value="todayTasks.length" :hidden="todayTasks.length === 0">
                <el-button link type="primary">查看全部</el-button>
              </el-badge>
            </div>
          </template>
          <div class="task-list">
            <div
              v-for="task in todayTasks"
              :key="task.id"
              class="task-item"
              :class="{ urgent: task.urgent }"
            >
              <div class="task-checkbox">
                <el-checkbox v-model="task.done" @change="handleTaskToggle(task)" />
              </div>
              <div class="task-content">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span class="task-case">{{ task.caseName }}</span>
                  <span class="task-deadline">截止: {{ task.deadline }}</span>
                </div>
              </div>
              <div class="task-actions">
                <el-button link type="primary" @click="handleTaskDetail(task)">详情</el-button>
              </div>
            </div>
            <el-empty v-if="todayTasks.length === 0" description="今日暂无任务" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待处理文书</span>
              <el-button link type="primary" @click="handleGoDocuments">全部文书</el-button>
            </div>
          </template>
          <el-table :data="pendingDocuments" style="width: 100%">
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="caseName" label="关联案件" />
            <el-table-column prop="deadline" label="截止日期" width="120" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="getDocStatusType(row.status)">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleEditDoc(row)">
                  {{ row.status === '待审核' ? '审核' : '编辑' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 案件进度和最近活动 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>案件进度跟踪</span>
              <el-button type="primary" size="small" @click="handleNewCase">
                <el-icon><Plus /></el-icon>
                新建案件
              </el-button>
            </div>
          </template>
          <el-table :data="myCases" style="width: 100%">
            <el-table-column prop="caseName" label="案件名称" width="200" />
            <el-table-column prop="caseType" label="案件类型" width="120" />
            <el-table-column prop="progress" label="办理进度" width="200">
              <template #default="{ row }">
                <el-progress :percentage="row.progress" :color="getProgressColor(row.progress)" />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="nextStep" label="下一步" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleCaseDetail(row)">详情</el-button>
                <el-button link type="warning" @click="handleCaseDocument(row)">文书</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>最近活动</span>
          </template>
          <div class="activity-list">
            <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
              <div class="activity-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="activity-content">
                <div class="activity-title">{{ activity.action }}</div>
                <div class="activity-meta">
                  <span>{{ activity.caseName }}</span>
                  <span>{{ activity.time }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 案卡回填工作区 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>案卡回填</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="handleCardFillUpload">
                  <el-icon><Upload /></el-icon>
                  上传文书回填
                </el-button>
                <el-button size="small" @click="handleRefreshCardFill">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>

          <!-- 回填统计 -->
          <div class="card-fill-stats">
            <div class="fill-stat-item">
              <div class="stat-value primary">{{ cardFillStats.total }}</div>
              <div class="stat-label">待回填案件</div>
            </div>
            <div class="fill-stat-item">
              <div class="stat-value warning">{{ cardFillStats.pending }}</div>
              <div class="stat-label">待确认</div>
            </div>
            <div class="fill-stat-item">
              <div class="stat-value success">{{ cardFillStats.completed }}</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="fill-stat-item">
              <div class="stat-value info">{{ cardFillStats.lowConfidence }}</div>
              <div class="stat-label">低置信度</div>
            </div>
          </div>

          <!-- 回填列表 -->
          <el-table :data="cardFillRecords" style="width: 100%" v-loading="cardFillLoading">
            <el-table-column prop="caseName" label="案件名称" width="180" />
            <el-table-column prop="caseNo" label="案件编号" width="140" />
            <el-table-column prop="autoFillCount" label="已回填字段" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="success" size="small">{{ row.autoFillCount }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="pendingFields" label="待确认字段" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.pendingFields > 0" type="warning" size="small">{{ row.pendingFields }}</el-tag>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="accuracy" label="准确率" width="100" align="center">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.accuracy || 0"
                  :color="getAccuracyColor(row.accuracy)"
                  :stroke-width="8"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getCardFillStatusType(row.status)" size="small">
                  {{ getCardFillStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="提交时间" width="160" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleViewCardFill(row)">查看</el-button>
                <el-button
                  v-if="row.status === 'PENDING' || row.status === 'LOW_CONFIDENCE'"
                  link type="warning"
                  size="small"
                  @click="handleConfirmCardFill(row)"
                >
                  确认
                </el-button>
                <el-button link type="info" size="small" @click="handleRejectCardFill(row)">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 案件财物快速查看 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>案件财物信息</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="handleAddAsset">
                  <el-icon><Plus /></el-icon>
                  添加财物
                </el-button>
                <el-button link type="primary" @click="handleGoAssets">财物管理</el-button>
              </div>
            </div>
          </template>

          <!-- 财物统计概览 -->
          <div class="asset-stats-row">
            <div class="asset-stat-card">
              <div class="stat-icon money">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">¥ {{ formatNumber(assetStats.totalValue) }}</div>
                <div class="stat-label">财物总价值</div>
              </div>
            </div>
            <div class="asset-stat-card">
              <div class="stat-icon frozen">
                <el-icon><Lock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ assetStats.frozenCount }}</div>
                <div class="stat-label">已冻结</div>
              </div>
            </div>
            <div class="asset-stat-card">
              <div class="stat-icon seized">
                <el-icon><Box /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ assetStats.seizedCount }}</div>
                <div class="stat-label">已扣押</div>
              </div>
            </div>
            <div class="asset-stat-card">
              <div class="stat-icon expiring">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ assetStats.expiringCount }}</div>
                <div class="stat-label">即将到期</div>
              </div>
            </div>
          </div>

          <el-table :data="caseAssets" style="width: 100%">
            <el-table-column prop="caseName" label="案件" width="180" />
            <el-table-column prop="assetName" label="财物名称" />
            <el-table-column prop="assetType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.assetType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="value" label="价值" width="120" align="right">
              <template #default="{ row }">
                ¥ {{ formatNumber(row.value) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getAssetStatusType(row.status)" size="small">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="storageLocation" label="保管地点" width="150" />
            <el-table-column label="同步状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.syncStatus === 'SYNCED'" type="success" size="small">
                  <el-icon><Check /></el-icon>
                  已同步
                </el-tag>
                <el-tag v-else type="warning" size="small">
                  <el-icon><Clock /></el-icon>
                  待同步
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleAssetDetail(row)">详情</el-button>
                <el-button link type="success" size="small" @click="handleAssetCheckIn(row)">入库</el-button>
                <el-button link type="warning" size="small" @click="handleAssetTransfer(row)">转移</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 同步记录快捷查看 -->
          <div class="sync-records-section" v-if="recentSyncRecords.length > 0">
            <el-divider content-position="left">
              <span class="sync-divider-title">
                <el-icon><Refresh /></el-icon>
                最近同步记录
              </span>
            </el-divider>
            <el-timeline>
              <el-timeline-item
                v-for="(record, index) in recentSyncRecords"
                :key="index"
                :type="getSyncTimelineType(record.operationType)"
                :timestamp="record.syncTime"
                placement="top"
              >
                <el-card shadow="hover" class="sync-record-card">
                  <div class="sync-record-content">
                    <span class="sync-operation">{{ getSyncOperationText(record.operationType) }}</span>
                    <span class="sync-asset-name">{{ record.assetName }}</span>
                    <el-tag size="small" :type="record.syncStatus === 'SYNCED' ? 'success' : 'warning'">
                      {{ record.syncStatus === 'SYNCED' ? '已同步' : '待同步' }}
                    </el-tag>
                  </div>
                  <div class="sync-record-meta">
                    <span>案件: {{ record.caseName }}</span>
                    <span>版本: v{{ record.syncVersion }}</span>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 上传文书回填弹窗 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传文书回填"
      width="600px"
      class="upload-dialog"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="选择案件">
          <el-select
            v-model="uploadForm.caseId"
            filterable
            placeholder="请选择案件"
            style="width: 100%"
          >
            <el-option
              v-for="caseItem in myCases"
              :key="caseItem.id"
              :label="`${caseItem.caseName} (${caseItem.caseNo || caseItem.id})`"
              :value="caseItem.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="上传文书">
          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :limit="10"
            multiple
            accept=".pdf,.doc,.docx,.txt"
            :file-list="uploadForm.fileList"
            @change="handleFileChange"
            @remove="handleFileRemove"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持 PDF、Word、TXT 格式，单个文件不超过 20MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="触发方式">
          <el-radio-group v-model="uploadForm.triggerMode">
            <el-radio label="auto">自动回填</el-radio>
            <el-radio label="manual">手动确认</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUploadSubmit" :loading="uploading">
          上传并回填
        </el-button>
      </template>
    </el-dialog>

    <!-- 案卡确认弹窗 -->
    <el-dialog
      v-model="confirmDialogVisible"
      title="案卡回填确认"
      width="900px"
      class="confirm-dialog"
    >
      <div v-if="confirmingRecord" class="confirm-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="案件名称">{{ confirmingRecord.caseName }}</el-descriptions-item>
          <el-descriptions-item label="案件编号">{{ confirmingRecord.caseNo }}</el-descriptions-item>
          <el-descriptions-item label="已回填字段">{{ confirmingRecord.autoFillCount }}</el-descriptions-item>
          <el-descriptions-item label="待确认字段">
            <el-tag type="warning">{{ confirmingRecord.pendingFields }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="confirm-section">
          <h4>待确认字段列表</h4>
          <el-table :data="confirmingFields" style="width: 100%" max-height="300">
            <el-table-column prop="fieldName" label="字段名称" width="120" />
            <el-table-column prop="extractedValue" label="AI提取值">
              <template #default="{ row }">
                <span class="extracted-value">{{ row.extractedValue || '未提取' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="confidence" label="置信度" width="100" align="center">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round(row.confidence * 100)"
                  :color="getConfidenceColor(row.confidence)"
                  :stroke-width="6"
                  style="width: 80px"
                />
              </template>
            </el-table-column>
            <el-table-column label="修正值" width="150">
              <template #default="{ row }">
                <el-input
                  v-model="row.correctedValue"
                  placeholder="修正值"
                  size="small"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button
                  v-if="row.correctedValue"
                  type="success"
                  size="small"
                  link
                  @click="handleApplyCorrection(row)"
                >
                  应用
                </el-button>
                <el-button
                  v-else
                  type="primary"
                  size="small"
                  link
                  @click="handleAcceptValue(row)"
                >
                  确认
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="confirm-section">
          <h4>确认意见</h4>
          <el-input
            v-model="confirmComment"
            type="textarea"
            :rows="3"
            placeholder="请输入确认意见（可选）"
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="handleRejectRecord">驳回</el-button>
        <el-button type="primary" @click="handleConfirmRecord" :loading="confirming">
          确认回填
        </el-button>
      </template>
    </el-dialog>

    <!-- 财物详情弹窗 -->
    <el-dialog
      v-model="assetDialogVisible"
      :title="assetDialogTitle"
      width="700px"
      class="asset-dialog"
    >
      <el-form v-if="editingAsset" :model="editingAsset" label-width="100px">
        <el-form-item label="财物名称">
          <el-input v-model="editingAsset.assetName" />
        </el-form-item>
        <el-form-item label="财物类型">
          <el-select v-model="editingAsset.assetType" style="width: 100%">
            <el-option label="资金" value="资金" />
            <el-option label="房产" value="房产" />
            <el-option label="车辆" value="车辆" />
            <el-option label="贵金属" value="贵金属" />
            <el-option label="有价证券" value="有价证券" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="editingAsset.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="editingAsset.unit" />
        </el-form-item>
        <el-form-item label="预估价值">
          <el-input-number v-model="editingAsset.estimatedValue" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="实际价值">
          <el-input-number v-model="editingAsset.actualValue" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editingAsset.status" style="width: 100%">
            <el-option label="入库" value="入库" />
            <el-option label="冻结" value="冻结" />
            <el-option label="扣押" value="扣押" />
            <el-option label="返还" value="返还" />
            <el-option label="没收" value="没收" />
            <el-option label="拍卖" value="拍卖" />
          </el-select>
        </el-form-item>
        <el-form-item label="保管人">
          <el-input v-model="editingAsset.custodian" />
        </el-form-item>
        <el-form-item label="存放地点">
          <el-input v-model="editingAsset.storageLocation" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editingAsset.remarks" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="assetDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAsset" :loading="savingAsset">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCaseHandlerData } from '@/api/dashboard'
import { cardFillApi } from '@/api/cardfill'
import { assetApi } from '@/api/assetManagement'
import { assetSyncApi } from '@/api/assetSync'
import {
  Upload,
  Refresh,
  Coin,
  Lock,
  Box,
  UploadFilled,
  Plus,
  Check
} from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)

// 我的案件统计
const myStats = reactive({
  totalCases: 0,
  processing: 0,
  pending: 0,
  completed: 0
})

// 今日任务
const todayTasks = ref([
  {
    id: 1,
    title: '提交张三案起诉状',
    caseName: '张三诉李四合同纠纷',
    deadline: '2024-06-15 17:00',
    urgent: true,
    done: false
  },
  {
    id: 2,
    title: '整理王五案证据清单',
    caseName: '王五交通事故案',
    deadline: '2024-06-16 12:00',
    urgent: false,
    done: false
  },
  {
    id: 3,
    title: '参加赵六案庭审',
    caseName: '赵六行政处罚案',
    deadline: '2024-06-17 09:00',
    urgent: true,
    done: false
  }
])

// 待处理文书
const pendingDocuments = ref([
  {
    id: 1,
    type: '起诉状',
    caseName: '张三诉李四合同纠纷',
    deadline: '2024-06-15',
    status: '待审核'
  },
  {
    id: 2,
    type: '证据清单',
    caseName: '王五交通事故案',
    deadline: '2024-06-16',
    status: '待完善'
  },
  {
    id: 3,
    type: '答辩状',
    caseName: '刘七劳动争议案',
    deadline: '2024-06-18',
    status: '待提交'
  }
])

// 我的案件列表
const myCases = ref([
  {
    id: 1,
    caseName: '张三诉李四合同纠纷',
    caseNo: '〔2024〕民初001号',
    caseType: '民事案件',
    progress: 65,
    status: '办理中',
    nextStep: '等待被告答辩'
  },
  {
    id: 2,
    caseName: '王五交通事故案',
    caseNo: '〔2024〕民初002号',
    caseType: '民事案件',
    progress: 40,
    status: '办理中',
    nextStep: '收集补充证据'
  },
  {
    id: 3,
    caseName: '赵六行政处罚案',
    caseNo: '〔2024〕行初001号',
    caseType: '行政案件',
    progress: 80,
    status: '待开庭',
    nextStep: '准备庭审材料'
  },
  {
    id: 4,
    caseName: '刘七劳动争议案',
    caseNo: '〔2024〕劳仲001号',
    caseType: '民事案件',
    progress: 20,
    status: '待处理',
    nextStep: '送达应诉通知'
  }
])

// 最近活动
const recentActivities = ref([
  {
    id: 1,
    action: '上传了证据材料',
    caseName: '张三诉李四合同纠纷',
    time: '10:30'
  },
  {
    id: 2,
    action: '完成了起诉状编写',
    caseName: '王五交通事故案',
    time: '09:15'
  },
  {
    id: 3,
    action: '收到了法院通知',
    caseName: '赵六行政处罚案',
    time: '昨天 17:45'
  }
])

// 案件财物
const caseAssets = ref([
  {
    id: 1,
    caseId: 1,
    caseName: '张三诉李四合同纠纷',
    assetName: '银行账户（工商银行）',
    assetType: '资金',
    value: 500000,
    status: '冻结',
    storageLocation: '工商银行总行'
  },
  {
    id: 2,
    caseId: 2,
    caseName: '王五交通事故案',
    assetName: '奥迪A6轿车',
    assetType: '车辆',
    value: 350000,
    status: '扣押',
    storageLocation: '交警队停车场'
  },
  {
    id: 3,
    caseId: 3,
    caseName: '陈八诈骗案',
    assetName: '房产（朝阳区）',
    assetType: '房产',
    value: 2500000,
    status: '冻结',
    storageLocation: '朝阳区房产局'
  }
])

// ============ 案卡回填相关 ============
// 回填统计
const cardFillStats = reactive({
  total: 0,
  pending: 0,
  completed: 0,
  lowConfidence: 0
})

// 回填记录列表
const cardFillRecords = ref([])
const cardFillLoading = ref(false)

// 上传弹窗
const uploadDialogVisible = ref(false)
const uploadRef = ref(null)
const uploading = ref(false)
const uploadForm = reactive({
  caseId: null,
  triggerMode: 'auto',
  fileList: []
})

// 确认弹窗
const confirmDialogVisible = ref(false)
const confirming = ref(false)
const confirmingRecord = ref(null)
const confirmingFields = ref([])
const confirmComment = ref('')

// ============ 财物管理相关 ============
// 财物统计
const assetStats = reactive({
  totalValue: 0,
  frozenCount: 0,
  seizedCount: 0,
  expiringCount: 0
})

// 同步记录列表
const recentSyncRecords = ref([])

// 财物弹窗
const assetDialogVisible = ref(false)
const assetDialogTitle = ref('添加财物')
const editingAsset = ref(null)
const savingAsset = ref(false)

// 当前时间
const currentTime = ref('')
let timeInterval = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

// 格式化数字
const formatNumber = (num) => {
  if (typeof num !== 'number') return '0'
  return num.toLocaleString('zh-CN')
}

// 获取文书状态类型
const getDocStatusType = (status) => {
  const map = {
    '待审核': 'warning',
    '待完善': 'info',
    '待提交': 'primary'
  }
  return map[status] || ''
}

// 获取案件状态类型
const getStatusType = (status) => {
  const map = {
    '办理中': 'primary',
    '待处理': 'warning',
    '待开庭': 'success'
  }
  return map[status] || ''
}

// 获取进度条颜色
const getProgressColor = (progress) => {
  if (progress < 30) return '#909399'
  if (progress < 60) return '#e6a23c'
  if (progress < 90) return '#409eff'
  return '#67c23a'
}

// 获取财物状态类型
const getAssetStatusType = (status) => {
  const map = {
    '冻结': 'warning',
    '扣押': 'danger',
    '没收': 'danger',
    '返还': 'success',
    '入库': 'info'
  }
  return map[status] || ''
}

// 获取同步时间线类型
const getSyncTimelineType = (operationType) => {
  const map = {
    'CREATE': 'success',
    'UPDATE': 'primary',
    'DELETE': 'danger',
    'CONFIRM': 'warning'
  }
  return map[operationType] || 'info'
}

// 获取同步操作文本
const getSyncOperationText = (operationType) => {
  const map = {
    'CREATE': '新增',
    'UPDATE': '更新',
    'DELETE': '删除',
    'CONFIRM': '确认'
  }
  return map[operationType] || operationType
}

// 获取准确率颜色
const getAccuracyColor = (accuracy) => {
  if (accuracy >= 90) return '#67c23a'
  if (accuracy >= 70) return '#e6a23c'
  return '#f56c6c'
}

// 获取置信度颜色
const getConfidenceColor = (confidence) => {
  if (confidence >= 0.9) return '#67c23a'
  if (confidence >= 0.7) return '#e6a23c'
  return '#f56c6c'
}

// 获取案卡回填状态类型
const getCardFillStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'LOW_CONFIDENCE': 'danger',
    'CONFIRMED': 'success',
    'REJECTED': 'info'
  }
  return map[status] || ''
}

// 获取案卡回填状态文本
const getCardFillStatusText = (status) => {
  const map = {
    'PENDING': '待确认',
    'LOW_CONFIDENCE': '低置信度',
    'CONFIRMED': '已确认',
    'REJECTED': '已驳回'
  }
  return map[status] || status
}

// ============ 案卡回填相关方法 ============
// 加载案卡回填数据
const loadCardFillData = async () => {
  cardFillLoading.value = true
  try {
    // 获取统计数据
    const statsRes = await cardFillApi.getStatistics()
    if (statsRes.data) {
      Object.assign(cardFillStats, statsRes.data)
    }

    // 获取待审核列表
    const pendingRes = await cardFillApi.getPendingReview()
    if (pendingRes.data) {
      cardFillRecords.value = pendingRes.data.map(item => ({
        ...item,
        caseName: item.caseName || `案件${item.caseId}`,
        caseNo: item.caseNo || '',
        pendingFields: item.pendingFields || 0,
        autoFillCount: item.autoFillCount || 0,
        accuracy: item.accuracy || 0
      }))
    }

    // 如果没有数据，使用示例数据
    if (cardFillRecords.value.length === 0) {
      cardFillRecords.value = [
        {
          id: 1,
          caseId: 1,
          caseName: '张三诉李四合同纠纷',
          caseNo: '〔2024〕民初001号',
          autoFillCount: 28,
          pendingFields: 4,
          accuracy: 92,
          status: 'PENDING',
          createdAt: '2024-06-10 14:30'
        },
        {
          id: 2,
          caseId: 2,
          caseName: '王五交通事故案',
          caseNo: '〔2024〕民初002号',
          autoFillCount: 15,
          pendingFields: 0,
          accuracy: 95,
          status: 'CONFIRMED',
          createdAt: '2024-06-09 10:20'
        },
        {
          id: 3,
          caseId: 3,
          caseName: '赵六行政处罚案',
          caseNo: '〔2024〕行初001号',
          autoFillCount: 20,
          pendingFields: 5,
          accuracy: 78,
          status: 'LOW_CONFIDENCE',
          createdAt: '2024-06-11 09:15'
        }
      ]
    }

    // 更新统计数据
    cardFillStats.total = cardFillRecords.value.length
    cardFillStats.pending = cardFillRecords.value.filter(r => r.status === 'PENDING' || r.status === 'LOW_CONFIDENCE').length
    cardFillStats.completed = cardFillRecords.value.filter(r => r.status === 'CONFIRMED').length
    cardFillStats.lowConfidence = cardFillRecords.value.filter(r => r.status === 'LOW_CONFIDENCE').length

  } catch (error) {
    console.error('加载案卡回填数据失败:', error)
  } finally {
    cardFillLoading.value = false
  }
}

// 打开上传弹窗
const handleCardFillUpload = () => {
  uploadForm.caseId = null
  uploadForm.fileList = []
  uploadForm.triggerMode = 'auto'
  uploadDialogVisible.value = true
}

// 文件变化
const handleFileChange = (file, fileList) => {
  uploadForm.fileList = fileList
}

// 文件移除
const handleFileRemove = (file, fileList) => {
  uploadForm.fileList = fileList
}

// 上传并提交
const handleUploadSubmit = async () => {
  if (!uploadForm.caseId) {
    ElMessage.warning('请选择案件')
    return
  }
  if (uploadForm.fileList.length === 0) {
    ElMessage.warning('请上传文书')
    return
  }

  uploading.value = true
  try {
    const files = uploadForm.fileList.map(f => f.raw)
    await cardFillApi.batchUpload(uploadForm.caseId, files, uploadForm.triggerMode)
    ElMessage.success('文书上传成功，正在回填')
    uploadDialogVisible.value = false
    await loadCardFillData()
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败，请重试')
  } finally {
    uploading.value = false
  }
}

// 刷新回填列表
const handleRefreshCardFill = () => {
  loadCardFillData()
  ElMessage.success('已刷新')
}

// 查看案卡
const handleViewCardFill = (record) => {
  ElMessage.info(`查看案卡: ${record.caseName}`)
  router.push(`/app/cardfill/${record.caseId}`)
}

// 打开确认弹窗
const handleConfirmCardFill = async (record) => {
  confirmingRecord.value = record

  // 模拟获取待确认字段
  confirmingFields.value = [
    { fieldCode: 'basic_001', fieldName: '案件类型', extractedValue: '盗窃案件', confidence: 0.85, correctedValue: '' },
    { fieldCode: 'basic_002', fieldName: '案由', extractedValue: '盗窃罪', confidence: 0.88, correctedValue: '' },
    { fieldCode: 'party_001', fieldName: '嫌疑人年龄', extractedValue: '28岁', confidence: 0.75, correctedValue: '' },
    { fieldCode: 'fact_001', fieldName: '涉案金额', extractedValue: '15000元', confidence: 0.92, correctedValue: '' }
  ]

  confirmDialogVisible.value = true
}

// 接受提取值
const handleAcceptValue = (field) => {
  field.correctedValue = field.extractedValue
  ElMessage.success('已确认该字段')
}

// 应用修正值
const handleApplyCorrection = (field) => {
  ElMessage.success(`已应用修正值: ${field.correctedValue}`)
}

// 确认回填
const handleConfirmRecord = async () => {
  confirming.value = true
  try {
    const corrections = {}
    confirmingFields.value.forEach(f => {
      if (f.correctedValue) {
        corrections[f.fieldCode] = f.correctedValue
      }
    })

    await cardFillApi.batchConfirm(
      [confirmingRecord.value.id],
      'currentUser',
      corrections,
      confirmComment.value
    )

    ElMessage.success('确认成功')
    confirmDialogVisible.value = false
    await loadCardFillData()
  } catch (error) {
    console.error('确认失败:', error)
    ElMessage.error('确认失败，请重试')
  } finally {
    confirming.value = false
  }
}

// 驳回记录
const handleRejectRecord = async () => {
  try {
    await ElMessageBox.confirm('确定要驳回此回填记录吗？', '确认驳回', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await cardFillApi.rejectFill(confirmingRecord.value.id, 'currentUser', '内容需要修正')
    ElMessage.success('已驳回')
    confirmDialogVisible.value = false
    await loadCardFillData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('驳回失败:', error)
    }
  }
}

// ============ 财物管理相关方法 ============
// 加载财物数据
const loadAssetData = async () => {
  try {
    // 获取财物列表
    const listRes = await assetApi.getList()
    if (listRes.data && listRes.data.list) {
      caseAssets.value = listRes.data.list.map(asset => ({
        ...asset,
        caseName: asset.caseName || `案件${asset.caseId}`,
        value: asset.actualValue || asset.estimatedValue || 0,
        syncStatus: asset.syncStatus || 'SYNCED'
      }))
    }

    // 计算统计数据
    assetStats.totalValue = caseAssets.value.reduce((sum, a) => sum + (a.value || 0), 0)
    assetStats.frozenCount = caseAssets.value.filter(a => a.status === '冻结').length
    assetStats.seizedCount = caseAssets.value.filter(a => a.status === '扣押').length
    assetStats.expiringCount = caseAssets.value.filter(a => {
      if (!a.releaseDate) return false
      const days = (new Date(a.releaseDate) - new Date()) / (1000 * 60 * 60 * 24)
      return days > 0 && days <= 7
    }).length

    // 加载最近同步记录
    await loadRecentSyncRecords()

  } catch (error) {
    console.error('加载财物数据失败:', error)
    // 使用示例数据
    if (caseAssets.value.length === 0) {
      assetStats.totalValue = 3350000
      assetStats.frozenCount = 2
      assetStats.seizedCount = 1
      assetStats.expiringCount = 0

      // 示例同步记录
      recentSyncRecords.value = [
        {
          operationType: 'CREATE',
          assetName: '银行账户（工商银行）',
          syncTime: '2024-06-10 14:30',
          syncStatus: 'SYNCED',
          caseName: '张三诉李四合同纠纷',
          syncVersion: 1
        },
        {
          operationType: 'UPDATE',
          assetName: '奥迪A6轿车',
          syncTime: '2024-06-09 10:20',
          syncStatus: 'SYNCED',
          caseName: '王五交通事故案',
          syncVersion: 2
        },
        {
          operationType: 'CONFIRM',
          assetName: '房产（朝阳区）',
          syncTime: '2024-06-08 16:45',
          syncStatus: 'SYNCED',
          caseName: '陈八诈骗案',
          syncVersion: 3
        }
      ]
    }
  }
}

// 加载最近同步记录
const loadRecentSyncRecords = async () => {
  try {
    // 获取当前用户关联案件的同步记录
    const records = []
    for (const asset of caseAssets.value.slice(0, 5)) {
      const historyRes = await assetSyncApi.getSyncHistory(asset.caseId)
      if (historyRes.data && historyRes.data.length > 0) {
        records.push(...historyRes.data.slice(0, 1))
      }
    }
    if (records.length > 0) {
      recentSyncRecords.value = records.sort((a, b) =>
        new Date(b.syncTime) - new Date(a.syncTime)
      ).slice(0, 5)
    }
  } catch (error) {
    console.error('加载同步记录失败:', error)
  }
}

// 打开添加财物弹窗
const handleAddAsset = () => {
  editingAsset.value = {
    id: null,
    caseId: null,
    assetName: '',
    assetType: '资金',
    quantity: 1,
    unit: '个',
    estimatedValue: 0,
    actualValue: 0,
    status: '入库',
    custodian: '',
    storageLocation: '',
    remarks: ''
  }
  assetDialogTitle.value = '添加财物'
  assetDialogVisible.value = true
}

// 查看/编辑财物详情
const handleAssetDetail = (asset) => {
  editingAsset.value = { ...asset }
  assetDialogTitle.value = '财物详情'
  assetDialogVisible.value = true
}

// 财物入库
const handleAssetCheckIn = async (asset) => {
  try {
    await ElMessageBox.confirm('确定要将此财物入库吗？', '财物入库', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })

    await assetApi.checkin(asset.id, {
      checkinTime: new Date().toISOString(),
      storageLocation: asset.storageLocation,
      custodian: asset.custodian
    })

    ElMessage.success('财物入库成功')
    await loadAssetData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('入库失败:', error)
    }
  }
}

// 财物转移
const handleAssetTransfer = async (asset) => {
  try {
    await ElMessageBox.prompt('请输入转移目标', '财物转移', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '输入转移目标'
    })

    await assetApi.transfer(asset.id, {
      transferTo: '新保管人',
      transferTime: new Date().toISOString()
    })

    ElMessage.success('财物转移成功')
    await loadAssetData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('转移失败:', error)
    }
  }
}

// 保存财物
const handleSaveAsset = async () => {
  savingAsset.value = true
  try {
    if (editingAsset.value.id) {
      await assetApi.update(editingAsset.value.id, editingAsset.value)
      ElMessage.success('更新成功')
    } else {
      await assetApi.create(editingAsset.value)
      ElMessage.success('添加成功')
    }
    assetDialogVisible.value = false
    await loadAssetData()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    savingAsset.value = false
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const data = await getCaseHandlerData()

    if (data.myCaseStats) {
      Object.assign(myStats, data.myCaseStats)
    }

    if (data.todayTasks) {
      // 更新今日任务
    }

    if (data.pendingDocuments) {
      pendingDocuments.value = data.pendingDocuments
    }

    if (data.recentActivities) {
      recentActivities.value = data.recentActivities
    }

    // 加载案卡回填数据
    await loadCardFillData()

    // 加载财物数据
    await loadAssetData()

  } catch (error) {
    console.error('加载数据失败:', error)
    // 使用示例数据
    cardFillStats.total = 3
    cardFillStats.pending = 2
    cardFillStats.completed = 1
    cardFillStats.lowConfidence = 1
  } finally {
    loading.value = false
  }
}

// 快捷操作
const handleQuickAction = () => {
  ElMessage.info('快捷操作面板')
}

// 案件筛选
const handleFilterCases = (type) => {
  ElMessage.info(`筛选案件：${type}`)
}

// 任务详情
const handleTaskDetail = (task) => {
  ElMessage.info(`查看任务：${task.title}`)
}

// 任务完成切换
const handleTaskToggle = (task) => {
  if (task.done) {
    ElMessage.success('任务已完成')
    todayTasks.value = todayTasks.value.filter(t => t.id !== task.id)
  }
}

// 前往文书管理
const handleGoDocuments = () => {
  router.push('/app/document')
}

// 编辑文书
const handleEditDoc = (doc) => {
  ElMessage.info(`编辑文书：${doc.type}`)
}

// 案件详情
const handleCaseDetail = (caseItem) => {
  ElMessage.info(`查看案件：${caseItem.caseName}`)
}

// 案件文书
const handleCaseDocument = (caseItem) => {
  ElMessage.info(`案件文书：${caseItem.caseName}`)
}

// 新建案件
const handleNewCase = () => {
  router.push('/app/case')
}

// 前往财物管理
const handleGoAssets = () => {
  router.push('/app/asset')
}

// 财物详情
const handleAssetDetailFromList = (asset) => {
  ElMessage.info(`查看财物：${asset.assetName}`)
}

// 跳转到财物管理页面
const handleGoToAssetManagement = () => {
  router.push('/app/asset')
}

onMounted(() => {
  loadData()
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  color: white;
}

.dashboard-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.current-time {
  font-size: 16px;
  opacity: 0.9;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card .stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-card .stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-card.total .stat-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card.processing .stat-icon { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-card.pending .stat-icon { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stat-card.completed .stat-icon { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-card .stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #666;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-list {
  max-height: 400px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #eee;
  transition: background 0.3s;
}

.task-item:hover {
  background: #f9f9f9;
}

.task-item.urgent {
  background: #fef0f0;
}

.task-item.urgent:hover {
  background: #fee;
}

.task-checkbox {
  margin-right: 15px;
}

.task-content {
  flex: 1;
}

.task-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.task-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #999;
}

.activity-list {
  max-height: 400px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.activity-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  color: #666;
}

.activity-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.activity-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #999;
}

// 案卡回填样式
.card-fill-stats {
  display: flex;
  gap: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f0f9ff, #e6f7ff);
  border-radius: 10px;
  margin-bottom: 16px;
}

.fill-stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);

  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: #303133;

    &.primary { color: #409eff; }
    &.warning { color: #e6a23c; }
    &.success { color: #67c23a; }
    &.info { color: #909399; }
  }

  .stat-label {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.text-muted {
  color: #c0c4cc;
}

.confirm-content {
  .confirm-section {
    margin-top: 20px;

    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #303133;
    }
  }

  .extracted-value {
    font-weight: 500;
    color: #409eff;
  }
}

// 财物管理样式
.asset-stats-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.asset-stat-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    color: #fff;

    &.money { background: linear-gradient(135deg, #667eea, #764ba2); }
    &.frozen { background: linear-gradient(135deg, #f093fb, #f5576c); }
    &.seized { background: linear-gradient(135deg, #fa709a, #fee140); }
    &.expiring { background: linear-gradient(135deg, #4facfe, #00f2fe); }
  }

  .stat-content {
    .stat-value {
      font-size: 20px;
      font-weight: 700;
      color: #303133;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 2px;
    }
  }
}

// 弹窗样式
.upload-dialog,
.confirm-dialog,
.asset-dialog {
  .el-dialog__body {
    padding: 20px;
  }
}

// 同步记录样式
.sync-records-section {
  margin-top: 16px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
}

.sync-divider-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.sync-record-card {
  .sync-record-content {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;

    .sync-operation {
      font-weight: 600;
      color: #409eff;
    }

    .sync-asset-name {
      flex: 1;
      color: #303133;
    }
  }

  .sync-record-meta {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: #909399;
  }
}
</style>
