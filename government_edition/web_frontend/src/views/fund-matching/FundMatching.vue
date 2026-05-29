<template>
  <div class="fund-matching">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card total">
          <div class="stat-icon"><el-icon><Coin /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">¥ {{ formatNumber(statistics.totalAmount || 0) }}</div>
            <div class="stat-label">涉案总金额</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card today">
          <div class="stat-icon"><el-icon><Clock /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.todayCount || 0 }}</div>
            <div class="stat-label">今日到账笔数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card pending">
          <div class="stat-icon"><el-icon><QuestionFilled /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
            <div class="stat-label">待确认</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card unmatched">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.unmatchedCount || 0 }}</div>
            <div class="stat-label">未匹配</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="匹配状态">
          <el-select v-model="searchForm.matchStatus" placeholder="全部" clearable style="width: 150px">
            <el-option label="未匹配" value="UNMATCHED" />
            <el-option label="自动匹配" value="AUTO_MATCHED" />
            <el-option label="人工匹配" value="MANUAL_MATCHED" />
            <el-option label="待确认" value="PENDING_CONFIRM" />
            <el-option label="已确认" value="CONFIRMED" />
          </el-select>
        </el-form-item>
        <el-form-item label="银行">
          <el-select v-model="searchForm.bankCode" placeholder="全部" clearable style="width: 150px">
            <el-option label="工商银行" value="ICBC" />
            <el-option label="农业银行" value="ABC" />
            <el-option label="中国银行" value="BOC" />
            <el-option label="建设银行" value="CCB" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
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

    <!-- 款项列表 -->
    <el-card class="transaction-list-card">
      <template #header>
        <div class="card-header">
          <span>涉案款项管理</span>
          <div>
            <el-button type="success" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="transactionList" v-loading="loading" stripe border>
        <el-table-column prop="transactionNo" label="交易流水号" width="160" />
        <el-table-column prop="bankName" label="银行" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.bankName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="130" align="right">
          <template #default="{ row }">
            <span class="amount">¥ {{ formatNumber(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="accountNo" label="收款账户" width="150" />
        <el-table-column prop="arrivalDate" label="到账时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.arrivalDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="附言/用途" min-width="150" show-overflow-tooltip />
        <el-table-column prop="matchStatus" label="匹配状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getMatchStatusType(row.matchStatus)">
              {{ getMatchStatusName(row.matchStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="matchCaseNo" label="匹配案件" width="150">
          <template #default="{ row }">
            <el-link v-if="row.matchCaseNo" type="primary" @click="goToCase(row.matchCaseId)">
              {{ row.matchCaseNo }}
            </el-link>
            <el-tag v-else-if="row.matchStatus === 'UNMATCHED'" type="danger" size="small">待匹配</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="匹配置信度" width="100">
          <template #default="{ row }">
            <span v-if="row.matchConfidence">
              <el-progress 
                :percentage="Math.round(row.matchConfidence * 100)" 
                :color="getConfidenceColor(row.matchConfidence)"
                :stroke-width="8"
                :show-text="false"
              />
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="['UNMATCHED', 'PENDING_CONFIRM'].includes(row.matchStatus)" 
              link type="success" 
              @click="handleMatch(row)"
            >
              匹配
            </el-button>
            <el-button 
              v-if="row.matchStatus === 'AUTO_MATCHED'" 
              link type="warning" 
              @click="handleConfirm(row)"
            >
              确认
            </el-button>
            <el-button 
              v-if="['AUTO_MATCHED', 'PENDING_CONFIRM'].includes(row.matchStatus)" 
              link type="danger" 
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadTransactions"
        @current-change="loadTransactions"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 款项详情对话框 -->
    <el-dialog v-model="detailVisible" title="款项详情" width="700px">
      <div v-if="currentTransaction" class="transaction-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="交易流水号">{{ currentTransaction.transactionNo }}</el-descriptions-item>
          <el-descriptions-item label="银行">{{ currentTransaction.bankName }}</el-descriptions-item>
          <el-descriptions-item label="金额">
            <span class="amount-large">¥ {{ formatNumber(currentTransaction.amount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="币种">{{ currentTransaction.currency || '人民币' }}</el-descriptions-item>
          <el-descriptions-item label="收款账户">{{ currentTransaction.accountNo }}</el-descriptions-item>
          <el-descriptions-item label="账户名称">{{ currentTransaction.accountName }}</el-descriptions-item>
          <el-descriptions-item label="交易时间">
            {{ formatDateTime(currentTransaction.transactionDate) }}
          </el-descriptions-item>
          <el-descriptions-item label="到账时间">
            {{ formatDateTime(currentTransaction.arrivalDate) }}
          </el-descriptions-item>
          <el-descriptions-item label="用途/附言" :span="2">
            {{ currentTransaction.purpose || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="匹配状态">
            <el-tag :type="getMatchStatusType(currentTransaction.matchStatus)">
              {{ getMatchStatusName(currentTransaction.matchStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="匹配案件">
            <el-link v-if="currentTransaction.matchCaseNo" type="primary">
              {{ currentTransaction.matchCaseNo }}
            </el-link>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="匹配置信度" v-if="currentTransaction.matchConfidence">
            {{ Math.round(currentTransaction.matchConfidence * 100) }}%
          </el-descriptions-item>
          <el-descriptions-item label="匹配关键词" v-if="currentTransaction.matchKeywords">
            {{ currentTransaction.matchKeywords }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 手动匹配对话框 -->
    <el-dialog v-model="matchVisible" title="手动匹配案件" width="600px">
      <el-form :model="matchForm" label-width="100px">
        <el-form-item label="交易流水">
          {{ matchForm.transactionNo }}
        </el-form-item>
        <el-form-item label="金额">
          <span class="amount">¥ {{ formatNumber(matchForm.amount) }}</span>
        </el-form-item>
        <el-form-item label="搜索案件" required>
          <el-input 
            v-model="matchForm.keywords" 
            placeholder="输入案号、当事人姓名等关键词搜索" 
            clearable
            @input="handleSearchCases"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="选择案件" v-if="searchResults.length > 0">
          <el-radio-group v-model="matchForm.selectedCaseId">
            <el-radio 
              v-for="item in searchResults" 
              :key="item.caseId" 
              :label="item.caseId"
              style="display: block; margin-bottom: 8px"
            >
              <span>{{ item.caseNo }}</span>
              <span style="margin-left: 8px; color: #909399">{{ item.caseName }}</span>
              <el-tag v-if="item.defendantName" size="small" style="margin-left: 8px">
                当事人: {{ item.defendantName }}
              </el-tag>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="matchForm.remark" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="matchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMatch" :disabled="!matchForm.selectedCaseId">
          确认匹配
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Clock, QuestionFilled, Warning, Search, Refresh, Download } from '@element-plus/icons-vue'
import { fundMatchingApi } from '@/api/fundMatching'

const router = useRouter()

// 状态
const loading = ref(false)
const transactionList = ref([])
const statistics = ref({})
const detailVisible = ref(false)
const matchVisible = ref(false)
const currentTransaction = ref(null)
const searchResults = ref([])

// 搜索表单
const searchForm = reactive({
  matchStatus: '',
  bankCode: '',
  dateRange: null
})

// 匹配表单
const matchForm = reactive({
  transactionId: null,
  transactionNo: '',
  amount: 0,
  keywords: '',
  selectedCaseId: null,
  remark: ''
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
    statistics.value = {
      totalAmount: 3580000,
      todayCount: 5,
      pendingCount: 8,
      unmatchedCount: 3
    }
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

// 加载款项列表
const loadTransactions = async () => {
  loading.value = true
  try {
    // 模拟数据
    transactionList.value = [
      {
        id: 1,
        transactionNo: 'TXN2026042200001',
        bankCode: 'ICBC',
        bankName: '工商银行',
        accountNo: '6222********1234',
        accountName: 'XX市人民检察院',
        amount: 500000,
        currency: 'CNY',
        transactionDate: '2026-04-22 10:30:00',
        arrivalDate: '2026-04-22 10:31:00',
        purpose: '案号〔2026〕J15号 张三盗窃案涉案款项',
        matchStatus: 'AUTO_MATCHED',
        matchCaseId: 1,
        matchCaseNo: '〔2026〕J15号',
        matchConfidence: 0.85
      },
      {
        id: 2,
        transactionNo: 'TXN2026042200002',
        bankCode: 'ABC',
        bankName: '农业银行',
        accountNo: '6228********5678',
        accountName: 'XX市人民检察院',
        amount: 200000,
        currency: 'CNY',
        transactionDate: '2026-04-22 09:15:00',
        arrivalDate: '2026-04-22 09:16:00',
        purpose: '李四赔偿款',
        matchStatus: 'PENDING_CONFIRM',
        matchConfidence: 0.65
      },
      {
        id: 3,
        transactionNo: 'TXN2026042100003',
        bankCode: 'BOC',
        bankName: '中国银行',
        accountNo: '6217********9012',
        accountName: 'XX市人民检察院',
        amount: 800000,
        currency: 'CNY',
        transactionDate: '2026-04-21 14:20:00',
        arrivalDate: '2026-04-21 14:22:00',
        purpose: '王五诈骗案退赃款',
        matchStatus: 'CONFIRMED',
        matchCaseId: 2,
        matchCaseNo: '〔2026〕J18号',
        matchConfidence: 0.92
      },
      {
        id: 4,
        transactionNo: 'TXN2026042100004',
        bankCode: 'CCB',
        bankName: '建设银行',
        accountNo: '6230********3456',
        accountName: 'XX市人民检察院',
        amount: 150000,
        currency: 'CNY',
        transactionDate: '2026-04-21 11:00:00',
        arrivalDate: '2026-04-21 11:02:00',
        purpose: '',
        matchStatus: 'UNMATCHED'
      },
      {
        id: 5,
        transactionNo: 'TXN2026042000005',
        bankCode: 'ICBC',
        bankName: '工商银行',
        accountNo: '6222********1234',
        accountName: 'XX市人民检察院',
        amount: 300000,
        currency: 'CNY',
        transactionDate: '2026-04-20 16:30:00',
        arrivalDate: '2026-04-20 16:32:00',
        purpose: '案号〔2026〕J20号 赵六合同诈骗案款项',
        matchStatus: 'MANUAL_MATCHED',
        matchCaseId: 3,
        matchCaseNo: '〔2026〕J20号',
        matchConfidence: 1.0
      }
    ]
    pagination.total = 5
  } catch (error) {
    console.error('加载款项失败', error)
    ElMessage.error('加载款项失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadTransactions()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, { matchStatus: '', bankCode: '', dateRange: null })
  loadTransactions()
}

// 导出
const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

// 查看详情
const handleView = (row) => {
  currentTransaction.value = row
  detailVisible.value = true
}

// 匹配
const handleMatch = (row) => {
  matchForm.transactionId = row.id
  matchForm.transactionNo = row.transactionNo
  matchForm.amount = row.amount
  matchForm.keywords = row.purpose || ''
  matchForm.selectedCaseId = null
  matchForm.remark = ''
  searchResults.value = []
  
  if (row.purpose) {
    handleSearchCases()
  }
  
  matchVisible.value = true
}

// 搜索案件
const handleSearchCases = async () => {
  if (!matchForm.keywords || matchForm.keywords.length < 2) {
    searchResults.value = []
    return
  }
  
  // 模拟搜索结果
  searchResults.value = [
    { caseId: 1, caseNo: '〔2026〕J15号', caseName: '张三盗窃案', defendantName: '张三' },
    { caseId: 2, caseNo: '〔2026〕J18号', caseName: '李四故意伤害案', defendantName: '李四' },
    { caseId: 3, caseNo: '〔2026〕J20号', caseName: '赵六合同诈骗案', defendantName: '赵六' }
  ].filter(item => 
    item.caseNo.includes(matchForm.keywords) || 
    item.caseName.includes(matchForm.keywords) ||
    (item.defendantName && item.defendantName.includes(matchForm.keywords))
  )
}

// 提交匹配
const submitMatch = async () => {
  if (!matchForm.selectedCaseId) {
    ElMessage.warning('请选择要匹配的案件')
    return
  }
  try {
    ElMessage.success('匹配成功')
    matchVisible.value = false
    loadTransactions()
    loadStatistics()
  } catch (error) {
    ElMessage.error('匹配失败')
  }
}

// 确认匹配
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确认该自动匹配结果？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('已确认')
    loadTransactions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

// 拒绝匹配
const handleReject = async (row) => {
  try {
    await ElMessageBox.prompt('请输入拒绝原因', '拒绝匹配', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拒绝原因'
    })
    ElMessage.success('已拒绝')
    loadTransactions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 跳转案件
const goToCase = (caseId) => {
  router.push(`/app/case-detail-new/${caseId}`)
}

// 工具函数
const formatNumber = (num) => {
  if (!num) return '0'
  return Number(num).toLocaleString('zh-CN')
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

const getMatchStatusName = (status) => {
  const map = {
    'UNMATCHED': '未匹配',
    'AUTO_MATCHED': '自动匹配',
    'MANUAL_MATCHED': '人工匹配',
    'PENDING_CONFIRM': '待确认',
    'CONFIRMED': '已确认'
  }
  return map[status] || status
}

const getMatchStatusType = (status) => {
  const map = {
    'UNMATCHED': 'danger',
    'AUTO_MATCHED': 'warning',
    'MANUAL_MATCHED': 'primary',
    'PENDING_CONFIRM': 'warning',
    'CONFIRMED': 'success'
  }
  return map[status] || ''
}

const getConfidenceColor = (confidence) => {
  if (confidence >= 0.8) return '#67c23a'
  if (confidence >= 0.5) return '#e6a23c'
  return '#f56c6c'
}

onMounted(() => {
  loadStatistics()
  loadTransactions()
})
</script>

<style scoped>
.fund-matching {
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

.stat-card.total .stat-icon { background: linear-gradient(135deg, #409eff, #67c23a); }
.stat-card.today .stat-icon { background: linear-gradient(135deg, #67c23a, #95d475); }
.stat-card.pending .stat-icon { background: linear-gradient(135deg, #e6a23c, #f56c6c); }
.stat-card.unmatched .stat-icon { background: linear-gradient(135deg, #f56c6c, #ff4d4f); }

.stat-card .stat-value {
  font-size: 24px;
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

.transaction-list-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount {
  font-weight: bold;
  color: #f56c6c;
}

.amount-large {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.text-muted {
  color: #909399;
}

.transaction-detail {
  padding: 10px 0;
}
</style>
