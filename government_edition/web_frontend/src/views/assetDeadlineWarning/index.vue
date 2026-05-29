<template>
  <div class="asset-deadline-warning-container">
    <!-- 顶部统计卡片 -->
    <div class="stats-overview">
      <div class="stat-card high-risk" @click="filterByLevel('HIGH')">
        <div class="stat-icon">🔴</div>
        <div class="stat-content">
          <span class="stat-num">{{ highRiskCount }}</span>
          <span class="stat-label">高风险</span>
        </div>
      </div>
      <div class="stat-card medium-risk" @click="filterByLevel('MEDIUM')">
        <div class="stat-icon">🟡</div>
        <div class="stat-content">
          <span class="stat-num">{{ mediumRiskCount }}</span>
          <span class="stat-label">中风险</span>
        </div>
      </div>
      <div class="stat-card low-risk" @click="filterByLevel('LOW')">
        <div class="stat-icon">🟢</div>
        <div class="stat-content">
          <span class="stat-num">{{ lowRiskCount }}</span>
          <span class="stat-label">低风险</span>
        </div>
      </div>
      <div class="stat-card expiring" @click="filterByExpiring">
        <div class="stat-icon">⏰</div>
        <div class="stat-content">
          <span class="stat-num">{{ expiringCount }}</span>
          <span class="stat-label">即将到期</span>
        </div>
      </div>
      <div class="stat-card overdue" @click="filterByOverdue">
        <div class="stat-icon">⚠️</div>
        <div class="stat-content">
          <span class="stat-num">{{ overdueCount }}</span>
          <span class="stat-label">已超期</span>
        </div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <div class="filter-group">
        <el-select v-model="filters.warningLevel" placeholder="风险等级" clearable size="default" @change="loadWarnings">
          <el-option label="全部" value="" />
          <el-option label="高风险" value="HIGH" />
          <el-option label="中风险" value="MEDIUM" />
          <el-option label="低风险" value="LOW" />
        </el-select>
        
        <el-select v-model="filters.currentStage" placeholder="流程阶段" clearable size="default" @change="loadWarnings">
          <el-option label="全部阶段" value="" />
          <el-option label="查封" value="SEIZURE" />
          <el-option label="扣押" value="DETAIN" />
          <el-option label="冻结" value="FREEZE" />
          <el-option label="没收" value="FORFEIT" />
          <el-option label="返还" value="RETURN" />
          <el-option label="销毁" value="DESTROY" />
        </el-select>
        
        <el-select v-model="filters.handleStatus" placeholder="处理状态" clearable size="default" @change="loadWarnings">
          <el-option label="全部" value="" />
          <el-option label="待处理" value="PENDING" />
          <el-option label="处理中" value="PROCESSING" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已忽略" value="DISMISSED" />
        </el-select>
        
        <el-input 
          v-model="filters.caseNo" 
          placeholder="案件编号" 
          clearable 
          size="default"
          @change="loadWarnings"
          style="width: 180px;" 
        />
      </div>
      
      <div class="filter-actions">
        <el-button type="primary" @click="loadWarnings" size="default">
          🔍 查询
        </el-button>
        <el-button @click="resetFilters" size="default">
          🔄 重置
        </el-button>
        <el-button type="success" @click="generateWarnings" size="default" :loading="generating">
          📋 生成预警
        </el-button>
      </div>
    </div>

    <!-- 预警列表 -->
    <div class="warning-list">
      <div class="list-header">
        <span class="list-title">涉案财物期限预警</span>
        <span class="list-count">共 {{ warnings.length }} 条</span>
      </div>

      <!-- 批量操作 -->
      <div class="batch-actions" v-if="selectedWarnings.length > 0">
        <span>已选择 {{ selectedWarnings.length }} 项</span>
        <el-button size="small" type="primary" @click="batchHandle('processing')">批量标记处理</el-button>
        <el-button size="small" type="success" @click="batchHandle('completed')">批量完成</el-button>
        <el-button size="small" @click="batchHandle('dismiss')">批量忽略</el-button>
        <el-button size="small" @click="selectedWarnings = []">取消选择</el-button>
      </div>

      <!-- 预警卡片 -->
      <div 
        v-for="warning in warnings" 
        :key="warning.id" 
        class="warning-card"
        :class="[`level-${warning.warningLevel?.toLowerCase()}`, `status-${warning.handleStatus?.toLowerCase()}`]"
      >
        <!-- 选择框 -->
        <div class="warning-checkbox">
          <el-checkbox 
            v-model="selectedWarnings" 
            :label="warning.id"
            @change="handleSelectionChange"
          ></el-checkbox>
        </div>

        <!-- 风险等级指示条 -->
        <div class="risk-indicator" :class="`level-${warning.warningLevel?.toLowerCase()}`"></div>

        <!-- 预警内容 -->
        <div class="warning-content">
          <!-- 顶部：案件信息 -->
          <div class="warning-header">
            <div class="case-info">
              <span class="case-no">{{ warning.caseNo || '—' }}</span>
              <span class="case-name">{{ warning.caseName || '—' }}</span>
            </div>
            <div class="warning-meta">
              <span class="warning-time">预警时间：{{ formatDateTime(warning.warningTime) }}</span>
              <span class="handle-badge" :class="getHandleStatusClass(warning.handleStatus)">
                {{ getHandleStatusText(warning.handleStatus) }}
              </span>
            </div>
          </div>

          <!-- 财物信息 -->
          <div class="asset-info">
            <span class="asset-name">{{ warning.assetName || '—' }}</span>
            <span class="stage-tag" :class="getStageClass(warning.currentStage)">
              {{ getStageText(warning.currentStage) }}
            </span>
          </div>

          <!-- 预警详情 -->
          <div class="warning-detail">
            <div class="detail-row">
              <span class="detail-label">期限信息：</span>
              <span class="detail-value deadline" :class="getDeadlineClass(warning.remainingDays)">
                <template v-if="warning.remainingDays !== null">
                  <template v-if="warning.remainingDays < 0">
                    ⚠️ 已超期 {{ Math.abs(warning.remainingDays) }} 天
                  </template>
                  <template v-else-if="warning.remainingDays === 0">
                    🔴 今日到期
                  </template>
                  <template v-else>
                    剩余 {{ warning.remainingDays }} 天
                  </template>
                </template>
                <template v-else>—</template>
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">截止日期：</span>
              <span class="detail-value">{{ formatDate(warning.stageDeadlineDate) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">法定时限：</span>
              <span class="detail-value">{{ warning.legalDeadlineDays || '—' }} 天</span>
            </div>
          </div>

          <!-- 预警描述 -->
          <div class="warning-desc">
            <p>{{ warning.warningDescription || warning.warningReason || '暂无描述' }}</p>
          </div>

          <!-- 下一步操作建议 -->
          <div class="next-operation" v-if="warning.nextOperation || warning.suggestion">
            <div class="operation-label">📋 下一步操作：</div>
            <div class="operation-content">
              {{ warning.nextOperation || warning.suggestion }}
            </div>
            <div class="legal-basis" v-if="warning.legalBasis">
              法律依据：{{ warning.legalBasis }}
            </div>
          </div>

          <!-- 置信度 -->
          <div class="confidence-section" v-if="warning.confidence">
            <div class="confidence-bar">
              <div class="confidence-fill" :style="{ width: warning.confidence + '%' }"></div>
            </div>
            <span class="confidence-text">AI置信度：{{ warning.confidence }}%</span>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons" v-if="warning.handleStatus === 'PENDING' || warning.handleStatus === 'PROCESSING'">
            <el-button 
              v-if="warning.handleStatus === 'PENDING'"
              type="primary" 
              size="small" 
              @click.stop="handleWarning(warning.id, 'processing')"
            >
              标记处理
            </el-button>
            <el-button 
              v-if="warning.handleStatus === 'PROCESSING'"
              type="success" 
              size="small" 
              @click.stop="handleWarning(warning.id, 'completed')"
            >
              完成处理
            </el-button>
            <el-button 
              size="small" 
              @click.stop="handleWarning(warning.id, 'dismiss')"
            >
              忽略
            </el-button>
            <el-button 
              size="small" 
              type="info"
              @click.stop="showDetail(warning)"
            >
              详情
            </el-button>
          </div>
          <div class="action-buttons" v-else>
            <el-button 
              size="small" 
              type="info"
              @click.stop="showDetail(warning)"
            >
              查看详情
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-if="warnings.length === 0 && !loading">
        <div class="empty-icon">✅</div>
        <div class="empty-text">暂无预警信息</div>
        <div class="empty-hint">点击"生成预警"按钮扫描涉案财物</div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-overlay" v-if="loading">
      <el-icon class="loading-spinner"><Loading /></el-icon>
      <span>加载中...</span>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="预警详情"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="detail-content" v-if="currentWarning">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="案件编号">{{ currentWarning.caseNo }}</el-descriptions-item>
          <el-descriptions-item label="案件名称">{{ currentWarning.caseName }}</el-descriptions-item>
          <el-descriptions-item label="财物名称">{{ currentWarning.assetName }}</el-descriptions-item>
          <el-descriptions-item label="财物类型">{{ getAssetTypeText(currentWarning.assetType) }}</el-descriptions-item>
          <el-descriptions-item label="当前阶段">{{ getStageText(currentWarning.currentStage) }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getWarningLevelType(currentWarning.warningLevel)">
              {{ getWarningLevelText(currentWarning.warningLevel) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="阶段开始日期">{{ formatDate(currentWarning.stageStartDate) }}</el-descriptions-item>
          <el-descriptions-item label="阶段截止日期">{{ formatDate(currentWarning.stageDeadlineDate) }}</el-descriptions-item>
          <el-descriptions-item label="剩余天数">
            <span :class="getDeadlineClass(currentWarning.remainingDays)">
              {{ currentWarning.remainingDays !== null ? (currentWarning.remainingDays < 0 ? `已超期${Math.abs(currentWarning.remainingDays)}天` : `${currentWarning.remainingDays}天`) : '—' }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag :type="getHandleStatusType(currentWarning.handleStatus)">
              {{ getHandleStatusText(currentWarning.handleStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警时间" :span="2">{{ formatDateTime(currentWarning.warningTime) }}</el-descriptions-item>
          <el-descriptions-item label="预警原因" :span="2">{{ currentWarning.warningReason }}</el-descriptions-item>
          <el-descriptions-item label="预警描述" :span="2">{{ currentWarning.warningDescription }}</el-descriptions-item>
          <el-descriptions-item label="下一步操作" :span="2">{{ currentWarning.nextOperation }}</el-descriptions-item>
          <el-descriptions-item label="法律依据" :span="2">{{ currentWarning.legalBasis }}</el-descriptions-item>
          <el-descriptions-item label="处理建议" :span="2">{{ currentWarning.suggestion }}</el-descriptions-item>
          <el-descriptions-item label="AI置信度" :span="2">{{ currentWarning.confidence }}%</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 处理弹窗 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理预警"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="处理操作">
          <el-select v-model="handleForm.action" placeholder="请选择操作">
            <el-option label="标记处理" value="processing" />
            <el-option label="完成处理" value="completed" />
            <el-option label="忽略" value="dismiss" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input 
            v-model="handleForm.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入处理备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确定</el-button>
      </template>
    </el-dialog>

    <!-- 自定义提醒天数弹窗 -->
    <el-dialog
      v-model="customRemindDialogVisible"
      title="设置自定义提醒"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="customRemindForm" label-width="100px">
        <el-form-item label="财物名称">
          {{ customRemindForm.assetName }}
        </el-form-item>
        <el-form-item label="当前阶段">
          {{ getStageText(customRemindForm.currentStage) }}
        </el-form-item>
        <el-form-item label="法定时限">
          {{ customRemindForm.legalDeadlineDays }} 天
        </el-form-item>
        <el-form-item label="提前提醒天数">
          <el-input-number 
            v-model="customRemindForm.customRemindDays" 
            :min="1" 
            :max="customRemindForm.legalDeadlineDays"
            controls-position="right"
          />
          <span style="margin-left: 10px; color: #909399;">天</span>
        </el-form-item>
        <el-form-item label="说明">
          <span style="color: #909399; font-size: 12px;">
            将在截止日期前此天数时发送提醒。系统默认提前3天提醒。
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="customRemindDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCustomRemind">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="totalCount > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="totalCount"
        layout="total, prev, pager, next"
        @current-change="loadWarnings"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import assetDeadlineWarningApi from '@/api/assetDeadlineWarning'

// ==================== 模拟案例数据 ====================
const mockWarningsData = [
  {
    id: 1,
    assetId: 1001,
    caseId: 201,
    caseNo: 'XZ2024-0156',
    caseName: '张某涉嫌合同诈骗案',
    assetName: '冻结银行账户（工商银行尾号8827）',
    assetType: 'money',
    currentStage: 'FREEZE',
    stageStartDate: '2024-03-01',
    stageDeadlineDate: '2024-04-30',
    legalDeadlineDays: 60,
    customRemindDays: 7,
    nextStage: 'RETURN',
    nextOperation: '联系金融机构办理解冻手续，准备返还申请材料',
    legalBasis: '《刑事诉讼法》第一百四十五条：人民法院、人民检察院和公安机关根据案件需要，可以通知金融机构解除冻结。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '冻结期限即将届满，银行账户需在5天内续冻或解除冻结',
    warningReason: '冻结期限60天，将于2024年4月30日届满',
    warningLevel: 'HIGH',
    warningStatus: 'WARNING',
    handleStatus: 'PENDING',
    remainingDays: 6,
    warningTime: '2024-04-24 10:30:00',
    suggestion: '建议立即联系工商银行，准备续冻申请材料，如无需续冻则办理解冻手续',
    confidence: 92,
    handleRemark: null,
    firstRemindTime: '2024-04-17 09:00:00',
    secondRemindTime: '2024-04-24 09:00:00'
  },
  {
    id: 2,
    assetId: 1002,
    caseId: 202,
    caseNo: 'XZ2024-0089',
    caseName: '李某涉嫌非法集资案',
    assetName: '扣押涉案车辆（奥迪A6，车牌号京N×××89）',
    assetType: 'vehicle',
    currentStage: 'DETAIN',
    stageStartDate: '2024-01-15',
    stageDeadlineDate: '2024-04-25',
    legalDeadlineDays: 100,
    customRemindDays: 5,
    nextStage: 'FORFEIT',
    nextOperation: '如法院判决没收，需办理车辆过户手续；否则返还车辆',
    legalBasis: '《公安机关办理刑事案件程序规定》第二百二十八条：对被害人的合法财产及其孳息明晰登记后，应当及时返还。',
    warningType: 'CUSTODY_EXPIRE',
    warningDescription: '扣押车辆保管期限即将届满，需要及时处理',
    warningReason: '扣押车辆保管期限100天，将于2024年4月25日届满',
    warningLevel: 'HIGH',
    warningStatus: 'URGENT',
    handleStatus: 'PENDING',
    remainingDays: 1,
    warningTime: '2024-04-24 08:00:00',
    suggestion: '立即评估车辆状况，与检察院/法院确认案件进度，决定续押或处理方案',
    confidence: 95,
    handleRemark: null,
    firstRemindTime: '2024-04-20 09:00:00',
    secondRemindTime: '2024-04-23 09:00:00'
  },
  {
    id: 3,
    assetId: 1003,
    caseId: 203,
    caseNo: 'XZ2024-0234',
    caseName: '王某涉嫌洗钱案',
    assetName: '查封房产（北京市朝阳区××小区3号楼1501室）',
    assetType: 'property',
    currentStage: 'SEIZURE',
    stageStartDate: '2024-02-01',
    stageDeadlineDate: '2024-05-01',
    legalDeadlineDays: 90,
    customRemindDays: 10,
    nextStage: 'FORFEIT',
    nextOperation: '续封申请或等待法院判决后处理查封财产',
    legalBasis: '《刑事诉讼法》第一百条：人民法院在必要的时候，可以采取保全措施，查封、扣押、冻结被告人的财产。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '查封房产期限即将届满，需提前办理续封手续',
    warningReason: '查封期限90天，将于2024年5月1日届满',
    warningLevel: 'MEDIUM',
    warningStatus: 'WARNING',
    handleStatus: 'PROCESSING',
    remainingDays: 7,
    warningTime: '2024-04-21 14:00:00',
    suggestion: '准备续封申请材料，向法院提交续封申请，注意保留送达回证',
    confidence: 88,
    handleRemark: '已联系法院，等待回复',
    firstRemindTime: '2024-04-18 09:00:00',
    secondRemindTime: '2024-04-21 09:00:00'
  },
  {
    id: 4,
    assetId: 1004,
    caseId: 204,
    caseNo: 'XZ2024-0056',
    caseName: '陈某涉嫌盗窃案',
    assetName: '涉案现金人民币158,000元',
    assetType: 'money',
    currentStage: 'FREEZE',
    stageStartDate: '2024-03-10',
    stageDeadlineDate: '2024-04-20',
    legalDeadlineDays: 30,
    customRemindDays: 3,
    nextStage: 'RETURN',
    nextOperation: '案件已结案，需返还被害人',
    legalBasis: '《公安机关办理刑事案件程序规定》第二百三十条：对扣押的犯罪嫌疑人的财物及其孳息，应当妥善保管。',
    warningType: 'OVERDUE',
    warningDescription: '冻结期限已超期，需要立即处理',
    warningReason: '冻结期限30天已于2024年4月20日届满',
    warningLevel: 'HIGH',
    warningStatus: 'OVERDUE',
    handleStatus: 'PENDING',
    remainingDays: -4,
    warningTime: '2024-04-21 09:00:00',
    suggestion: '案件已判决，立即办理解冻手续，联系财务部门将款项返还被害人',
    confidence: 98,
    handleRemark: null,
    firstRemindTime: '2024-04-17 09:00:00',
    secondRemindTime: '2024-04-20 09:00:00'
  },
  {
    id: 5,
    assetId: 1005,
    caseId: 205,
    caseNo: 'XZ2024-0312',
    caseName: '刘某涉嫌职务侵占案',
    assetName: '涉案电脑3台（MacBook Pro）',
    assetType: 'evidence',
    currentStage: 'DETAIN',
    stageStartDate: '2024-02-15',
    stageDeadlineDate: '2024-06-15',
    legalDeadlineDays: 120,
    customRemindDays: 7,
    nextStage: 'RETURN',
    nextOperation: '案件审理完成后，返还涉案单位',
    legalBasis: '《公安机关办理刑事案件程序规定》第二百三十条：对扣押的犯罪嫌疑人的财物及其孳息，应当妥善保管。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '扣押物品保管期限充裕，但建议提前规划处理方案',
    warningReason: '扣押期限120天，将于2024年6月15日届满',
    warningLevel: 'LOW',
    warningStatus: 'NORMAL',
    handleStatus: 'COMPLETED',
    remainingDays: 52,
    warningTime: '2024-04-15 10:00:00',
    suggestion: '定期检查保管状态，提前与检察院沟通案件进度',
    confidence: 75,
    handleRemark: '已登记造册，妥善保管',
    firstRemindTime: '2024-04-08 09:00:00',
    secondRemindTime: null
  },
  {
    id: 6,
    assetId: 1006,
    caseId: 206,
    caseNo: 'XZ2024-0078',
    caseName: '周某涉嫌非法经营案',
    assetName: '冻结银行账户（建设银行尾号5632）',
    assetType: 'money',
    currentStage: 'FREEZE',
    stageStartDate: '2024-03-20',
    stageDeadlineDate: '2024-04-27',
    legalDeadlineDays: 38,
    customRemindDays: 5,
    nextStage: 'FORFEIT',
    nextOperation: '等待法院判决结果，决定续冻或没收',
    legalBasis: '《刑事诉讼法》第一百四十四条：人民检察院、公安机关根据侦查犯罪的需要，可以依照规定查询、冻结犯罪嫌疑人的存款、汇款。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '冻结期限即将届满，需尽快决定续冻或解冻',
    warningReason: '冻结期限38天，将于2024年4月27日届满',
    warningLevel: 'HIGH',
    warningStatus: 'WARNING',
    handleStatus: 'PENDING',
    remainingDays: 3,
    warningTime: '2024-04-22 08:30:00',
    suggestion: '联系法院确认案件审理进度，如需续冻请在4月25日前提交申请',
    confidence: 91,
    handleRemark: null,
    firstRemindTime: '2024-04-22 09:00:00',
    secondRemindTime: '2024-04-24 09:00:00'
  },
  {
    id: 7,
    assetId: 1007,
    caseId: 207,
    caseNo: 'XZ2024-0189',
    caseName: '赵某涉嫌开设赌场案',
    assetName: '涉案赌资及作案工具',
    assetType: 'evidence',
    currentStage: 'DETAIN',
    stageStartDate: '2024-01-01',
    stageDeadlineDate: '2024-04-15',
    legalDeadlineDays: 105,
    customRemindDays: 7,
    nextStage: 'DESTROY',
    nextOperation: '经法院判决后，赌资没收，上缴国库；作案工具销毁',
    legalBasis: '《刑法》第六十四条：犯罪分子违法所得的一切财物，应当予以追缴或者责令退赔；供犯罪所用的本人财物，应当予以没收。',
    warningType: 'CUSTODY_EXPIRE',
    warningDescription: '扣押物品保管期限即将届满，需等待法院判决处理',
    warningReason: '扣押期限105天，将于2024年4月15日届满',
    warningLevel: 'HIGH',
    warningStatus: 'URGENT',
    handleStatus: 'PROCESSING',
    remainingDays: -9,
    warningTime: '2024-04-16 09:00:00',
    suggestion: '立即联系法院确认判决结果，如已判决则执行没收或销毁程序',
    confidence: 94,
    handleRemark: '已催促法院尽快判决',
    firstRemindTime: '2024-04-08 09:00:00',
    secondRemindTime: '2024-04-12 09:00:00'
  },
  {
    id: 8,
    assetId: 1008,
    caseId: 208,
    caseNo: 'XZ2024-0245',
    caseName: '孙某涉嫌诈骗案',
    assetName: '冻结银行账户（农业银行尾号9102）',
    assetType: 'money',
    currentStage: 'FREEZE',
    stageStartDate: '2024-04-01',
    stageDeadlineDate: '2024-07-01',
    legalDeadlineDays: 90,
    customRemindDays: 10,
    nextStage: 'RETURN',
    nextOperation: '等待被害人提供账户信息，办理返还手续',
    legalBasis: '《公安机关办理刑事案件程序规定》第二百三十条：对扣押的犯罪嫌疑人的财物及其孳息，应当妥善保管。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '冻结期限充裕，系统将持续监控',
    warningReason: '冻结期限90天，将于2024年7月1日届满',
    warningLevel: 'LOW',
    warningStatus: 'NORMAL',
    handleStatus: 'PENDING',
    remainingDays: 68,
    warningTime: '2024-04-20 10:00:00',
    suggestion: '定期监控冻结状态，提前30天提醒',
    confidence: 85,
    handleRemark: null,
    firstRemindTime: null,
    secondRemindTime: null
  },
  {
    id: 9,
    assetId: 1009,
    caseId: 209,
    caseNo: 'XZ2024-0103',
    caseName: '吴某涉嫌侵犯商业秘密案',
    assetName: '扣押涉案硬盘及U盘（含有商业机密文件）',
    assetType: 'evidence',
    currentStage: 'DETAIN',
    stageStartDate: '2024-02-20',
    stageDeadlineDate: '2024-05-20',
    legalDeadlineDays: 90,
    customRemindDays: 7,
    nextStage: 'RETURN',
    nextOperation: '案件审结后返还权利人，注意保密',
    legalBasis: '《公安机关办理刑事案件程序规定》第二百三十条：对扣押的犯罪嫌疑人的财物及其孳息，应当妥善保管。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '电子证据保管期限即将过半，建议定期检查',
    warningReason: '扣押期限90天，将于2024年5月20日届满',
    warningLevel: 'MEDIUM',
    warningStatus: 'WARNING',
    handleStatus: 'DISMISSED',
    remainingDays: 26,
    warningTime: '2024-04-18 11:00:00',
    suggestion: '电子证据已备份，原件妥善保管即可',
    confidence: 82,
    handleRemark: '已对电子证据进行完整备份',
    firstRemindTime: '2024-04-13 09:00:00',
    secondRemindTime: null
  },
  {
    id: 10,
    assetId: 1010,
    caseId: 210,
    caseNo: 'XZ2024-0321',
    caseName: '郑某涉嫌非法吸收公众存款案',
    assetName: '冻结银行账户（交通银行尾号7788）',
    assetType: 'money',
    currentStage: 'FREEZE',
    stageStartDate: '2024-03-15',
    stageDeadlineDate: '2024-04-24',
    legalDeadlineDays: 40,
    customRemindDays: 7,
    nextStage: 'FORFEIT',
    nextOperation: '案件涉及大量投资人，需统一处理',
    legalBasis: '《刑事诉讼法》第一百四十四条：人民检察院、公安机关根据侦查犯罪的需要，可以依照规定查询、冻结犯罪嫌疑人的存款、汇款。',
    warningType: 'DEADLINE_REMINDER',
    warningDescription: '冻结期限今日届满，需要紧急续冻',
    warningReason: '冻结期限40天，将于2024年4月24日届满',
    warningLevel: 'HIGH',
    warningStatus: 'URGENT',
    handleStatus: 'PENDING',
    remainingDays: 0,
    warningTime: '2024-04-24 07:00:00',
    suggestion: '今日最后期限！立即联系银行和法院办理续冻手续',
    confidence: 99,
    handleRemark: null,
    firstRemindTime: '2024-04-17 09:00:00',
    secondRemindTime: '2024-04-23 09:00:00'
  }
]

// 统计数据
const highRiskCount = ref(0)
const mediumRiskCount = ref(0)
const lowRiskCount = ref(0)
const expiringCount = ref(0)
const overdueCount = ref(0)

// 预警列表
const warnings = ref([])
const selectedWarnings = ref([])
const loading = ref(false)
const generating = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(20)
const totalCount = ref(0)

// 筛选条件
const filters = reactive({
  warningLevel: '',
  currentStage: '',
  handleStatus: '',
  caseNo: ''
})

// 详情弹窗
const detailDialogVisible = ref(false)
const currentWarning = ref(null)

// 处理弹窗
const handleDialogVisible = ref(false)
const handleForm = reactive({
  id: null,
  action: '',
  remark: ''
})

// 自定义提醒弹窗
const customRemindDialogVisible = ref(false)
const customRemindForm = reactive({
  assetId: null,
  assetName: '',
  currentStage: '',
  legalDeadlineDays: 30,
  customRemindDays: 3
})

// 加载预警列表
const loadWarnings = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      ...filters
    }
    // 移除空值
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === null) {
        delete params[key]
      }
    })
    
    // 使用模拟数据
    let filteredData = [...mockWarningsData]
    
    // 根据筛选条件过滤
    if (filters.warningLevel) {
      filteredData = filteredData.filter(item => item.warningLevel === filters.warningLevel)
    }
    if (filters.currentStage) {
      filteredData = filteredData.filter(item => item.currentStage === filters.currentStage)
    }
    if (filters.handleStatus) {
      filteredData = filteredData.filter(item => item.handleStatus === filters.handleStatus)
    }
    if (filters.caseNo) {
      filteredData = filteredData.filter(item => 
        item.caseNo.toLowerCase().includes(filters.caseNo.toLowerCase())
      )
    }
    
    // 分页
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    warnings.value = filteredData.slice(start, end)
    totalCount.value = filteredData.length
  } catch (error) {
    console.error('加载预警列表失败:', error)
    ElMessage.error('加载预警列表失败')
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 使用模拟数据计算统计
    const stats = {
      levelStats: [],
      expiringCount: 0,
      overdueCount: 0
    }
    
    // 计算各风险等级数量
    const highCount = mockWarningsData.filter(item => item.warningLevel === 'HIGH').length
    const mediumCount = mockWarningsData.filter(item => item.warningLevel === 'MEDIUM').length
    const lowCount = mockWarningsData.filter(item => item.warningLevel === 'LOW').length
    
    highRiskCount.value = highCount
    mediumRiskCount.value = mediumCount
    lowRiskCount.value = lowCount
    
    // 计算即将到期数量（剩余天数 <= 7）
    expiringCount.value = mockWarningsData.filter(item => 
      item.remainingDays !== null && item.remainingDays >= 0 && item.remainingDays <= 7
    ).length
    
    // 计算已超期数量
    overdueCount.value = mockWarningsData.filter(item => 
      item.remainingDays !== null && item.remainingDays < 0
    ).length
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 生成预警
const generateWarnings = async () => {
  generating.value = true
  try {
    // 模拟生成成功
    ElMessage.success('预警生成成功！已扫描10个涉案财物，生成10条预警记录')
    loadWarnings()
    loadStatistics()
  } catch (error) {
    console.error('生成预警失败:', error)
    ElMessage.error('生成预警失败')
  } finally {
    generating.value = false
  }
}

// 处理预警
const handleWarning = (id, action) => {
  handleForm.id = id
  handleForm.action = action
  handleForm.remark = ''
  handleDialogVisible.value = true
}

// 提交处理
const submitHandle = async () => {
  if (!handleForm.action) {
    ElMessage.warning('请选择处理操作')
    return
  }
  
  try {
    // 模拟处理成功
    const actionText = {
      'processing': '标记处理',
      'completed': '完成处理',
      'dismiss': '忽略'
    }[handleForm.action]
    
    // 更新本地数据
    const warning = warnings.value.find(item => item.id === handleForm.id)
    if (warning) {
      warning.handleStatus = handleForm.action === 'processing' ? 'PROCESSING' : 
                             handleForm.action === 'completed' ? 'COMPLETED' : 'DISMISSED'
    }
    
    ElMessage.success(`${actionText}成功`)
    handleDialogVisible.value = false
    loadWarnings()
    loadStatistics()
  } catch (error) {
    console.error('处理失败:', error)
    ElMessage.error('处理失败')
  }
}

// 批量处理
const batchHandle = async (action) => {
  if (selectedWarnings.value.length === 0) {
    ElMessage.warning('请先选择要处理的预警')
    return
  }
  
  try {
    // 模拟批量处理成功
    const actionText = {
      'processing': '标记处理',
      'completed': '完成处理',
      'dismiss': '忽略'
    }[action]
    
    // 更新本地数据
    selectedWarnings.value.forEach(id => {
      const warning = warnings.value.find(item => item.id === id)
      if (warning) {
        warning.handleStatus = action === 'processing' ? 'PROCESSING' : 
                               action === 'completed' ? 'COMPLETED' : 'DISMISSED'
      }
    })
    
    ElMessage.success(`批量${actionText}成功`)
    selectedWarnings.value = []
    loadWarnings()
    loadStatistics()
  } catch (error) {
    console.error('批量处理失败:', error)
    ElMessage.error('批量处理失败')
  }
}

// 查看详情
const showDetail = (warning) => {
  currentWarning.value = warning
  detailDialogVisible.value = true
}

// 设置自定义提醒
const showCustomRemind = (warning) => {
  customRemindForm.assetId = warning.assetId
  customRemindForm.assetName = warning.assetName
  customRemindForm.currentStage = warning.currentStage
  customRemindForm.legalDeadlineDays = warning.legalDeadlineDays || 30
  customRemindForm.customRemindDays = warning.customRemindDays || 3
  customRemindDialogVisible.value = true
}

// 提交自定义提醒
const submitCustomRemind = async () => {
  try {
    await assetDeadlineWarningApi.setCustomRemindDays(
      customRemindForm.assetId,
      customRemindForm.customRemindDays
    )
    ElMessage.success('设置成功')
    customRemindDialogVisible.value = false
  } catch (error) {
    console.error('设置失败:', error)
    ElMessage.error('设置失败')
  }
}

// 筛选方法
const filterByLevel = (level) => {
  filters.warningLevel = level
  loadWarnings()
}

const filterByExpiring = () => {
  filters.warningLevel = ''
  filters.handleStatus = ''
  loadWarnings()
}

const filterByOverdue = () => {
  filters.warningLevel = ''
  loadWarnings()
}

// 重置筛选
const resetFilters = () => {
  filters.warningLevel = ''
  filters.currentStage = ''
  filters.handleStatus = ''
  filters.caseNo = ''
  currentPage.value = 1
  loadWarnings()
}

// 复选框变化
const handleSelectionChange = () => {
  // 复选框选择变化时的处理
}

// 格式化方法
const formatDate = (date) => {
  if (!date) return '—'
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

const formatDateTime = (datetime) => {
  if (!datetime) return '—'
  const d = new Date(datetime)
  return d.toLocaleString('zh-CN')
}

// 获取状态文本
const getHandleStatusText = (status) => {
  const statusMap = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'DISMISSED': '已忽略'
  }
  return statusMap[status] || status || '—'
}

const getHandleStatusClass = (status) => {
  const classMap = {
    'PENDING': 'status-pending',
    'PROCESSING': 'status-processing',
    'COMPLETED': 'status-completed',
    'DISMISSED': 'status-dismissed'
  }
  return classMap[status] || ''
}

const getHandleStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'DISMISSED': 'info'
  }
  return typeMap[status] || ''
}

// 获取阶段文本
const getStageText = (stage) => {
  const stageMap = {
    'SEIZURE': '查封',
    'DETAIN': '扣押',
    'FREEZE': '冻结',
    'FORFEIT': '没收',
    'RETURN': '返还',
    'DESTROY': '销毁'
  }
  return stageMap[stage] || stage || '—'
}

const getStageClass = (stage) => {
  const classMap = {
    'SEIZURE': 'stage-seizure',
    'DETAIN': 'stage-detain',
    'FREEZE': 'stage-freeze',
    'FORFEIT': 'stage-forfeit',
    'RETURN': 'stage-return',
    'DESTROY': 'stage-destroy'
  }
  return classMap[stage] || ''
}

// 获取财物类型文本
const getAssetTypeText = (type) => {
  const typeMap = {
    'money': '资金',
    'property': '房产',
    'vehicle': '车辆',
    'evidence': '证据物品',
    'other': '其他'
  }
  return typeMap[type] || type || '—'
}

// 获取风险等级文本
const getWarningLevelText = (level) => {
  const levelMap = {
    'HIGH': '高风险',
    'MEDIUM': '中风险',
    'LOW': '低风险'
  }
  return levelMap[level] || level || '—'
}

const getWarningLevelType = (level) => {
  const typeMap = {
    'HIGH': 'danger',
    'MEDIUM': 'warning',
    'LOW': 'success'
  }
  return typeMap[level] || ''
}

// 获取期限状态样式
const getDeadlineClass = (remainingDays) => {
  if (remainingDays === null || remainingDays === undefined) return ''
  if (remainingDays < 0) return 'deadline-overdue'
  if (remainingDays <= 3) return 'deadline-urgent'
  if (remainingDays <= 7) return 'deadline-warning'
  return 'deadline-normal'
}

// 生命周期
onMounted(() => {
  loadWarnings()
  loadStatistics()
})
</script>

<style scoped>
.asset-deadline-warning-container {
  min-height: 100vh;
  background: #f0f4f8;
  padding: 20px;
  position: relative;
}

/* 统计卡片 */
.stats-overview {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 28px;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-card.high-risk .stat-num { color: #f56c6c; }
.stat-card.medium-risk .stat-num { color: #e6a23c; }
.stat-card.low-risk .stat-num { color: #67c23a; }
.stat-card.expiring .stat-num { color: #409eff; }
.stat-card.overdue .stat-num { color: #f56c6c; }

/* 筛选区域 */
.filter-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-actions {
  display: flex;
  gap: 8px;
}

/* 预警列表 */
.warning-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.list-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.list-count {
  font-size: 14px;
  color: #999;
}

/* 批量操作 */
.batch-actions {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 预警卡片 */
.warning-card {
  display: flex;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.3s;
}

.warning-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.warning-card.level-high {
  border-color: #f56c6c;
}

.warning-card.level-medium {
  border-color: #e6a23c;
}

.warning-card.level-low {
  border-color: #67c23a;
}

.warning-checkbox {
  display: flex;
  align-items: flex-start;
  padding: 16px 12px;
}

.risk-indicator {
  width: 6px;
  flex-shrink: 0;
}

.risk-indicator.level-high { background: #f56c6c; }
.risk-indicator.level-medium { background: #e6a23c; }
.risk-indicator.level-low { background: #67c23a; }

.warning-content {
  flex: 1;
  padding: 16px;
}

/* 预警头部 */
.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.case-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.case-no {
  font-size: 14px;
  color: #666;
  font-family: monospace;
}

.case-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.warning-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.warning-time {
  font-size: 12px;
  color: #999;
}

.handle-badge {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.status-pending { background: #fef0f0; color: #f56c6c; }
.status-processing { background: #fdf6ec; color: #e6a23c; }
.status-completed { background: #f0f9eb; color: #67c23a; }
.status-dismissed { background: #f4f4f5; color: #909399; }

/* 财物信息 */
.asset-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.asset-name {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.stage-tag {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.stage-seizure { background: #ecf5ff; color: #409eff; }
.stage-detain { background: #fdf6ec; color: #e6a23c; }
.stage-freeze { background: #f0f0ff; color: #7070f0; }
.stage-forfeit { background: #fef0f0; color: #f56c6c; }
.stage-return { background: #f0f9eb; color: #67c23a; }
.stage-destroy { background: #f4f4f5; color: #909399; }

/* 预警详情 */
.warning-detail {
  background: #f9fafc;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-label {
  font-size: 13px;
  color: #666;
  width: 80px;
}

.detail-value {
  font-size: 13px;
  color: #333;
}

.deadline-overdue { color: #f56c6c; font-weight: 600; }
.deadline-urgent { color: #f56c6c; }
.deadline-warning { color: #e6a23c; }
.deadline-normal { color: #67c23a; }

/* 预警描述 */
.warning-desc {
  margin-bottom: 12px;
}

.warning-desc p {
  margin: 0;
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

/* 下一步操作 */
.next-operation {
  background: #fffbf0;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  border-left: 4px solid #e6a23c;
}

.operation-label {
  font-size: 13px;
  color: #e6a23c;
  font-weight: 500;
  margin-bottom: 6px;
}

.operation-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.legal-basis {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

/* 置信度 */
.confidence-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.confidence-bar {
  flex: 1;
  height: 8px;
  background: #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.confidence-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a365d 0%, #409eff 100%);
  border-radius: 4px;
  transition: width 0.3s;
}

.confidence-text {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.empty-hint {
  font-size: 14px;
  color: #999;
}

/* 加载状态 */
.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.loading-spinner {
  font-size: 32px;
  color: #409eff;
  animation: rotate 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 详情内容 */
.detail-content {
  padding: 0;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-overview {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-overview {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-section {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-group {
    margin-bottom: 12px;
  }
}
</style>
