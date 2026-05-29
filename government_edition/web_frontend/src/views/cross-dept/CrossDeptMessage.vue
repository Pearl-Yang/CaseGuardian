<template>
  <div class="cross-dept-message">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card pending">
          <div class="stat-icon"><el-icon><Message /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.pending || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card received">
          <div class="stat-icon"><el-icon><Bell /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.received || 0 }}</div>
            <div class="stat-label">今日接收</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card confirmed">
          <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.confirmed || 0 }}</div>
            <div class="stat-label">已确认</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card police">
          <div class="stat-icon"><el-icon><OfficeBuilding /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.fromPolice || 0 }}</div>
            <div class="stat-label">公安消息</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="消息状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已接收" value="RECEIVED" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已回复" value="REPLIED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源单位">
          <el-select v-model="searchForm.sourceOrgType" placeholder="全部" clearable style="width: 150px">
            <el-option label="公安机关" value="POLICE" />
            <el-option label="人民法院" value="COURT" />
          </el-select>
        </el-form-item>
        <el-form-item label="消息类型">
          <el-select v-model="searchForm.messageType" placeholder="全部" clearable style="width: 180px">
            <el-option label="撤案通知" value="CASE_WITHDRAWN" />
            <el-option label="终止侦查通知" value="INVESTIGATION_TERMINATED" />
            <el-option label="重新移送审查" value="CASE_RESUBMITTED" />
            <el-option label="延期审理通知" value="TRIAL_POSTPONED" />
            <el-option label="中止审理通知" value="TRIAL_SUSPENDED" />
            <el-option label="裁判生效通知" value="JUDGMENT_EFFECTIVE" />
            <el-option label="开庭时间变更" value="TRIAL_DATE_CHANGED" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="searchForm.priority" placeholder="全部" clearable style="width: 120px">
            <el-option label="紧急" value="URGENT" />
            <el-option label="高" value="HIGH" />
            <el-option label="普通" value="NORMAL" />
            <el-option label="低" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 消息列表 -->
    <el-card class="message-list-card">
      <template #header>
        <div class="card-header">
          <span>跨部门消息</span>
          <el-tag type="info">仅接收案件状态类告知信息，不访问内部数据</el-tag>
        </div>
      </template>

      <el-table :data="messageList" v-loading="loading" stripe border>
        <el-table-column prop="messageNo" label="消息编号" width="150" />
        <el-table-column label="来源单位" width="120">
          <template #default="{ row }">
            <el-tag :type="row.sourceOrgType === 'POLICE' ? 'danger' : 'warning'">
              {{ row.sourceOrgType === 'POLICE' ? '公安机关' : '人民法院' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="messageTitle" label="消息标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="messageType" label="类型" width="140">
          <template #default="{ row }">
            {{ getMessageTypeName(row.messageType) }}
          </template>
        </el-table-column>
        <el-table-column prop="caseNo" label="关联案件" width="150">
          <template #default="{ row }">
            <el-link v-if="row.caseNo" type="primary" @click="goToCase(row.caseId)">
              {{ row.caseNo }}
            </el-link>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getPriorityType(row.priority)">
              {{ getPriorityName(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiveTime" label="接收时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.receiveTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 'RECEIVED'" link type="success" @click="handleConfirm(row)">确认</el-button>
            <el-button v-if="row.needReply" link type="warning" @click="handleReply(row)">回复</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadMessages"
        @current-change="loadMessages"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 消息详情对话框 -->
    <el-dialog v-model="detailVisible" title="消息详情" width="700px">
      <div v-if="currentMessage" class="message-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="消息编号">{{ currentMessage.messageNo }}</el-descriptions-item>
          <el-descriptions-item label="消息类型">
            {{ getMessageTypeName(currentMessage.messageType) }}
          </el-descriptions-item>
          <el-descriptions-item label="来源单位">
            {{ currentMessage.sourceOrgName }}
          </el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag size="small" :type="getPriorityType(currentMessage.priority)">
              {{ getPriorityName(currentMessage.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="关联案件" :span="2">
            <el-link v-if="currentMessage.caseNo" type="primary" @click="goToCase(currentMessage.caseId)">
              {{ currentMessage.caseNo }} - {{ currentMessage.caseName }}
            </el-link>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="接收时间" :span="2">
            {{ formatDateTime(currentMessage.receiveTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag size="small" :type="getStatusType(currentMessage.status)">
              {{ getStatusName(currentMessage.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="确认人" v-if="currentMessage.confirmUserName">
            {{ currentMessage.confirmUserName }}
          </el-descriptions-item>
          <el-descriptions-item label="消息内容" :span="2">
            <div class="message-content">{{ currentMessage.messageContent }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="回复内容" :span="2" v-if="currentMessage.replyContent">
            <div class="reply-content">{{ currentMessage.replyContent }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="currentMessage?.status === 'RECEIVED'" type="success" @click="handleConfirm(currentMessage)">
          确认收到
        </el-button>
        <el-button v-if="currentMessage?.needReply" type="primary" @click="handleReply(currentMessage)">
          回复
        </el-button>
      </template>
    </el-dialog>

    <!-- 回复对话框 -->
    <el-dialog v-model="replyVisible" title="回复消息" width="500px">
      <el-form :model="replyForm" label-width="100px">
        <el-form-item label="消息标题">
          {{ replyForm.messageTitle }}
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input v-model="replyForm.content" type="textarea" :rows="6" placeholder="请输入回复内容..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Message, Bell, CircleCheck, OfficeBuilding, Search, Refresh } from '@element-plus/icons-vue'
import { crossDeptMessageApi } from '@/api/crossDeptMessage'

const router = useRouter()

// 状态
const loading = ref(false)
const messageList = ref([])
const statistics = ref({})
const detailVisible = ref(false)
const replyVisible = ref(false)
const currentMessage = ref(null)

// 搜索表单
const searchForm = reactive({
  status: '',
  sourceOrgType: '',
  messageType: '',
  priority: ''
})

// 回复表单
const replyForm = reactive({
  messageId: null,
  messageTitle: '',
  content: ''
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 模拟数据
    statistics.value = {
      pending: 5,
      received: 12,
      confirmed: 89,
      fromPolice: 45
    }
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

// 加载消息列表
const loadMessages = async () => {
  loading.value = true
  try {
    // 模拟数据
    messageList.value = [
      {
        id: 1,
        messageNo: 'POL20260422001',
        sourceOrgType: 'POLICE',
        sourceOrgName: 'XX市公安局',
        messageType: 'CASE_WITHDRAWN',
        messageTitle: '关于张三盗窃案的撤案通知',
        messageContent: '经审查，张三盗窃案因证据不足，不符合起诉条件，现决定撤销此案。请贵院知悉。',
        caseNo: '〔2026〕J15号',
        caseName: '张三盗窃案',
        caseId: 1,
        priority: 'HIGH',
        status: 'RECEIVED',
        receiveTime: '2026-04-22 09:30:00',
        needReply: true
      },
      {
        id: 2,
        messageNo: 'CRT20260421005',
        sourceOrgType: 'COURT',
        sourceOrgName: 'XX市中级人民法院',
        messageType: 'TRIAL_POSTPONED',
        messageTitle: '关于李四故意伤害案延期审理的通知',
        messageContent: '因合议庭组成人员调整，现决定延期审理李四故意伤害案，开庭时间另行通知。',
        caseNo: '〔2026〕J18号',
        caseName: '李四故意伤害案',
        caseId: 2,
        priority: 'URGENT',
        status: 'CONFIRMED',
        receiveTime: '2026-04-21 14:20:00',
        confirmUserName: '王检察官',
        needReply: true
      },
      {
        id: 3,
        messageNo: 'CRT20260420003',
        sourceOrgType: 'COURT',
        sourceOrgName: 'XX市中级人民法院',
        messageType: 'JUDGMENT_EFFECTIVE',
        messageTitle: '王五诈骗案判决生效通知',
        messageContent: '王五诈骗案判决已于2026年4月20日生效，请贵院及时跟进执行事宜。',
        caseNo: '〔2026〕J12号',
        caseName: '王五诈骗案',
        caseId: 3,
        priority: 'NORMAL',
        status: 'REPLIED',
        receiveTime: '2026-04-20 16:45:00',
        replyContent: '已收到通知，我部门将及时跟进执行。',
        needReply: false
      }
    ]
    pagination.total = 3
  } catch (error) {
    console.error('加载消息失败', error)
    ElMessage.error('加载消息失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadMessages()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    status: '',
    sourceOrgType: '',
    messageType: '',
    priority: ''
  })
  loadMessages()
}

// 查看详情
const handleView = (row) => {
  currentMessage.value = row
  detailVisible.value = true
}

// 确认消息
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确认收到该消息？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('已确认')
    loadMessages()
    loadStatistics()
    detailVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

// 回复
const handleReply = (row) => {
  replyForm.messageId = row.id
  replyForm.messageTitle = row.messageTitle
  replyForm.content = ''
  detailVisible.value = false
  replyVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyForm.content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    ElMessage.success('回复已提交')
    replyVisible.value = false
    loadMessages()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

// 跳转案件
const goToCase = (caseId) => {
  router.push(`/app/case-detail-new/${caseId}`)
}

// 工具函数
const getMessageTypeName = (type) => {
  const map = {
    'CASE_WITHDRAWN': '撤案通知',
    'INVESTIGATION_TERMINATED': '终止侦查通知',
    'CASE_RESUBMITTED': '重新移送审查',
    'TRIAL_POSTPONED': '延期审理通知',
    'TRIAL_SUSPENDED': '中止审理通知',
    'JUDGMENT_EFFECTIVE': '裁判生效通知',
    'TRIAL_DATE_CHANGED': '开庭时间变更',
    'HEARING_SCHEDULED': '开庭安排通知'
  }
  return map[type] || type
}

const getPriorityName = (priority) => {
  const map = { 'URGENT': '紧急', 'HIGH': '高', 'NORMAL': '普通', 'LOW': '低' }
  return map[priority] || priority
}

const getPriorityType = (priority) => {
  const map = { 'URGENT': 'danger', 'HIGH': 'warning', 'NORMAL': '', 'LOW': 'info' }
  return map[priority] || ''
}

const getStatusName = (status) => {
  const map = {
    'PENDING': '待处理',
    'RECEIVED': '已接收',
    'CONFIRMED': '已确认',
    'REPLIED': '已回复',
    'ARCHIVED': '已归档'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'info',
    'RECEIVED': 'warning',
    'CONFIRMED': 'success',
    'REPLIED': 'success',
    'ARCHIVED': 'info'
  }
  return map[status] || ''
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadStatistics()
  loadMessages()
})
</script>

<style scoped>
.cross-dept-message {
  padding: 0;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stat-card .stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  margin-right: 16px;
}

.stat-card.pending .stat-icon { background: linear-gradient(135deg, #f56c6c, #e6a23c); }
.stat-card.received .stat-icon { background: linear-gradient(135deg, #409eff, #67c23a); }
.stat-card.confirmed .stat-icon { background: linear-gradient(135deg, #67c23a, #95d475); }
.stat-card.police .stat-icon { background: linear-gradient(135deg, #909399, #c0c4cc); }

.stat-card .stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.filter-card {
  margin-bottom: 20px;
}

.message-list-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-detail {
  padding: 10px 0;
}

.message-content,
.reply-content {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.text-muted {
  color: #909399;
}
</style>
