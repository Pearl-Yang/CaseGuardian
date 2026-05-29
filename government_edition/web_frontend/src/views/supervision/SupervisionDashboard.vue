<template>
  <div class="supervision-dashboard">
    <!-- 权限范围提示 -->
    <div class="scope-notice" v-if="currentScope">
      <el-alert :type="scopeNoticeType" :closable="false" show-icon>
        <template #title>
          <span class="scope-label">
            <el-icon><DataAnalysis /></el-icon>
            当前查看范围：
          </span>
          <el-tag :type="scopeTagType" size="small" effect="dark">
            {{ currentScopeText }}
          </el-tag>
          <span class="scope-desc" v-if="currentUserInfo.department">
            {{ currentUserInfo.department }}
          </span>
        </template>
      </el-alert>
    </div>

    <!-- 预警统计 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card normal">
          <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.normal || 0 }}</div>
            <div class="stat-label">正常案件</div>
          </div>
          <div class="stat-indicator green"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card attention">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.attention || 0 }}</div>
            <div class="stat-label">需关注</div>
          </div>
          <div class="stat-indicator yellow"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card warning">
          <div class="stat-icon"><el-icon><WarningFilled /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.warning || 0 }}</div>
            <div class="stat-label">警告</div>
          </div>
          <div class="stat-indicator orange"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card overdue">
          <div class="stat-icon"><el-icon><CircleClose /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.overdue || 0 }}</div>
            <div class="stat-label">超期/危急</div>
          </div>
          <div class="stat-indicator red"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 阶段统计 -->
    <el-row :gutter="20" class="stage-stat-row">
      <el-col :span="8">
        <div class="stage-card police">
          <div class="stage-header">
            <el-icon><OfficeBuilding /></el-icon>
            <span>公安侦查阶段</span>
          </div>
          <div class="stage-stats">
            <div class="stage-stat">
              <span class="label">在办</span>
              <span class="value">{{ stageStats.police.processing || 0 }}</span>
            </div>
            <div class="stage-stat">
              <span class="label">即将超期</span>
              <span class="value warning">{{ stageStats.police.expiring || 0 }}</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stage-card prosecution">
          <div class="stage-header">
            <el-icon><Reading /></el-icon>
            <span>检察院审查阶段</span>
          </div>
          <div class="stage-stats">
            <div class="stage-stat">
              <span class="label">在办</span>
              <span class="value">{{ stageStats.prosecution.processing || 0 }}</span>
            </div>
            <div class="stage-stat">
              <span class="label">即将超期</span>
              <span class="value warning">{{ stageStats.prosecution.expiring || 0 }}</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stage-card court">
          <div class="stage-header">
            <el-icon><School /></el-icon>
            <span>法院审判阶段</span>
          </div>
          <div class="stage-stats">
            <div class="stage-stat">
              <span class="label">在办</span>
              <span class="value">{{ stageStats.court.processing || 0 }}</span>
            </div>
            <div class="stage-stat">
              <span class="label">即将超期</span>
              <span class="value warning">{{ stageStats.court.expiring || 0 }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <!-- 数据范围选择（部门负责人和院领导可见） -->
        <el-form-item label="数据范围" v-if="canViewAll || canViewDept">
          <el-select v-model="searchForm.dataScope" placeholder="全部" clearable style="width: 130px" @change="handleScopeChange">
            <el-option label="本部门" value="dept" v-if="canViewDept" />
            <el-option label="全院" value="all" v-if="canViewAll" />
            <el-option label="我的案件" value="my" />
          </el-select>
        </el-form-item>

        <!-- 部门筛选 -->
        <el-form-item label="所属部门" v-if="searchForm.dataScope === 'all' && canViewAll">
          <el-select v-model="searchForm.departmentId" placeholder="全部部门" clearable style="width: 150px" @change="handleSearch">
            <el-option 
              v-for="dept in departmentList" 
              :key="dept.id" 
              :label="dept.name" 
              :value="dept.id" 
            />
          </el-select>
        </el-form-item>

        <!-- 受理人筛选 -->
        <el-form-item label="受理人" v-if="searchForm.dataScope !== 'my' && (canViewAll || canViewDept)">
          <el-select v-model="searchForm.handlerId" placeholder="全部" clearable filterable style="width: 130px" @change="handleSearch">
            <el-option 
              v-for="handler in handlerList" 
              :key="handler.id" 
              :label="handler.name" 
              :value="handler.id" 
            />
          </el-select>
        </el-form-item>

        <!-- 预警级别 -->
        <el-form-item label="预警级别">
          <el-select v-model="searchForm.warningLevel" placeholder="全部" clearable style="width: 120px" @change="handleSearch">
            <el-option label="绿色" value="GREEN" />
            <el-option label="黄色" value="YELLOW" />
            <el-option label="橙色" value="ORANGE" />
            <el-option label="红色" value="RED" />
          </el-select>
        </el-form-item>

        <!-- 快速筛选 -->
        <el-form-item label="快速筛选">
          <el-radio-group v-model="quickFilter" size="small" @change="handleQuickFilter">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="RED">
              <span class="radio-btn-danger">危急</span>
            </el-radio-button>
            <el-radio-button label="ORANGE">
              <span class="radio-btn-warning">警告</span>
            </el-radio-button>
            <el-radio-button label="YELLOW">
              <span class="radio-btn-attention">关注</span>
            </el-radio-button>
            <el-radio-button label="SUPERVISED">督办中</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <!-- 案件类型 -->
        <el-form-item label="案件类型">
          <el-select v-model="searchForm.caseType" placeholder="全部" clearable style="width: 120px" @change="handleSearch">
            <el-option label="刑事案件" value="CRIMINAL" />
            <el-option label="民事案件" value="CIVIL" />
            <el-option label="行政案件" value="ADMINISTRATIVE" />
          </el-select>
        </el-form-item>

        <!-- 整体状态 -->
        <el-form-item label="整体状态">
          <el-select v-model="searchForm.overallStatus" placeholder="全部" clearable style="width: 120px" @change="handleSearch">
            <el-option label="正常" value="NORMAL" />
            <el-option label="关注" value="ATTENTION" />
            <el-option label="警告" value="WARNING" />
            <el-option label="超期" value="OVERDUE" />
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
          <el-button type="success" @click="handleRefreshWarning">
            <el-icon><Refresh /></el-icon>
            刷新预警
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 案件列表 -->
    <el-card class="case-list-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>协同监督案件</span>
            <el-tag type="info" size="small" v-if="pagination.total > 0">
              共 {{ pagination.total }} 件
            </el-tag>
          </div>
          <div>
            <el-button type="primary" size="small" @click="handleCreate" v-if="canCreate">
              <el-icon><Plus /></el-icon>
              添加监督
            </el-button>
            <el-button type="warning" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="caseList" v-loading="loading" stripe border>
        <el-table-column prop="caseNo" label="案件编号" width="150" fixed />
        <el-table-column prop="caseName" label="案件名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="caseType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getCaseTypeName(row.caseType) }}</el-tag>
          </template>
        </el-table-column>
        <!-- 受理人 -->
        <el-table-column prop="handlerName" label="受理人" width="100" v-if="canViewDept">
          <template #default="{ row }">
            <span>{{ row.handlerName || '-' }}</span>
          </template>
        </el-table-column>
        <!-- 部门 -->
        <el-table-column prop="departmentName" label="所属部门" width="120" v-if="canViewAll && searchForm.dataScope === 'all'">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.departmentName || '-' }}</el-tag>
          </template>
        </el-table-column>
        <!-- 公安阶段 -->
        <el-table-column label="公安侦查" width="140">
          <template #default="{ row }">
            <div class="stage-progress">
              <el-progress 
                :percentage="row.policeProgress || 0" 
                :color="getWarningColor(row.policeStatus)"
                :status="getProgressStatus(row.policeStatus)"
                :stroke-width="10"
              />
              <span class="deadline" v-if="row.policeInvestigationEndDate">
                {{ formatDate(row.policeInvestigationEndDate) }}
              </span>
            </div>
          </template>
        </el-table-column>
        <!-- 检察院阶段 -->
        <el-table-column label="检察院审查" width="140">
          <template #default="{ row }">
            <div class="stage-progress">
              <el-progress 
                :percentage="row.prosecutionProgress || 0" 
                :color="getWarningColor(row.prosecutionStatus)"
                :status="getProgressStatus(row.prosecutionStatus)"
                :stroke-width="10"
              />
              <span class="deadline" v-if="row.prosecutionProsecutionDeadline">
                {{ formatDate(row.prosecutionProsecutionDeadline) }}
              </span>
            </div>
          </template>
        </el-table-column>
        <!-- 法院阶段 -->
        <el-table-column label="法院审判" width="140">
          <template #default="{ row }">
            <div class="stage-progress">
              <el-progress 
                :percentage="row.courtProgress || 0" 
                :color="getWarningColor(row.courtStatus)"
                :status="getProgressStatus(row.courtStatus)"
                :stroke-width="10"
              />
              <span class="deadline" v-if="row.courtTrialDeadline">
                {{ formatDate(row.courtTrialDeadline) }}
              </span>
            </div>
          </template>
        </el-table-column>
        <!-- 预警级别 -->
        <el-table-column prop="warningLevel" label="预警" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getWarningTagType(row.warningLevel)">
              {{ getWarningName(row.warningLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 督办状态 -->
        <el-table-column label="督办" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isSupervised" size="small" type="danger">
              督办中
            </el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <!-- 操作 -->
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">详情</el-button>
            <el-button link type="warning" @click="handleViewTimeline(row)">时间轴</el-button>
            <el-button v-if="canSupervise && !row.isSupervised" link type="danger" @click="handleSupervise(row)">督办</el-button>
            <el-button v-else-if="canSupervise && row.isSupervised" link type="success" @click="handleEndSupervise(row)">结束督办</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadCases"
        @current-change="loadCases"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 规则配置提示卡片 -->
    <el-card class="rule-tip-card" v-if="activeRules.length > 0">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Cpu /></el-icon>
            规则引擎预警配置
          </span>
          <el-button link type="primary" @click="handleGoRules">
            <el-icon><Setting /></el-icon>
            前往规则配置
          </el-button>
        </div>
      </template>
      <div class="rule-tags">
        <el-tag 
          v-for="rule in activeRules" 
          :key="rule.id" 
          :type="getRuleTagType(rule.riskLevel)"
          size="small"
          effect="plain"
          class="rule-tag"
        >
          <el-icon><Timer /></el-icon>
          {{ rule.name }}：{{ getRuleDescription(rule) }}
        </el-tag>
      </div>
    </el-card>

    <!-- 时间轴详情对话框 -->
    <el-dialog v-model="timelineVisible" title="公检法协同办案时间轴" width="900px">
      <div v-if="currentCase" class="timeline-detail">
        <el-descriptions :column="3" border class="case-info">
          <el-descriptions-item label="案件编号">{{ currentCase.caseNo }}</el-descriptions-item>
          <el-descriptions-item label="案件名称">{{ currentCase.caseName }}</el-descriptions-item>
          <el-descriptions-item label="预警级别">
            <el-tag :type="getWarningTagType(currentCase.warningLevel)">
              {{ getWarningName(currentCase.warningLevel) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 全流程时间轴 -->
        <div class="full-timeline">
          <!-- 公安阶段 -->
          <div class="timeline-stage police">
            <div class="stage-title">
              <el-icon><OfficeBuilding /></el-icon>
              <span>公安侦查阶段</span>
            </div>
            <el-timeline>
              <el-timeline-item 
                v-for="node in getStageNodes('POLICE')" 
                :key="node.id"
                :type="getNodeType(node)"
                :hollow="node.status === 'PENDING'"
                :timestamp="formatDate(node.scheduledEndDate)"
                placement="top"
              >
                <div class="node-card" :class="{ 'node-warning': node.warningLevel !== 'GREEN' }">
                  <div class="node-header">
                    <span class="node-name">{{ node.nodeName }}</span>
                    <el-tag v-if="node.isCritical" size="small" type="danger">关键</el-tag>
                  </div>
                  <div class="node-info">
                    <span>计划：{{ formatDate(node.scheduledStartDate) }} - {{ formatDate(node.scheduledEndDate) }}</span>
                  </div>
                  <div class="node-status">
                    <el-tag size="small" :type="getStatusTagType(node.status)">
                      {{ getStatusName(node.status) }}
                    </el-tag>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>

          <!-- 检察院阶段 -->
          <div class="timeline-stage prosecution">
            <div class="stage-title">
              <el-icon><Reading /></el-icon>
              <span>检察院审查阶段</span>
            </div>
            <el-timeline>
              <el-timeline-item 
                v-for="node in getStageNodes('PROSECUTION')" 
                :key="node.id"
                :type="getNodeType(node)"
                :hollow="node.status === 'PENDING'"
                :timestamp="formatDate(node.scheduledEndDate)"
                placement="top"
              >
                <div class="node-card" :class="{ 'node-warning': node.warningLevel !== 'GREEN' }">
                  <div class="node-header">
                    <span class="node-name">{{ node.nodeName }}</span>
                    <el-tag v-if="node.isCritical" size="small" type="danger">关键</el-tag>
                  </div>
                  <div class="node-info">
                    <span>计划：{{ formatDate(node.scheduledStartDate) }} - {{ formatDate(node.scheduledEndDate) }}</span>
                  </div>
                  <div class="node-status">
                    <el-tag size="small" :type="getStatusTagType(node.status)">
                      {{ getStatusName(node.status) }}
                    </el-tag>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>

          <!-- 法院阶段 -->
          <div class="timeline-stage court">
            <div class="stage-title">
              <el-icon><School /></el-icon>
              <span>法院审判阶段</span>
            </div>
            <el-timeline>
              <el-timeline-item 
                v-for="node in getStageNodes('TRIAL')" 
                :key="node.id"
                :type="getNodeType(node)"
                :hollow="node.status === 'PENDING'"
                :timestamp="formatDate(node.scheduledEndDate)"
                placement="top"
              >
                <div class="node-card" :class="{ 'node-warning': node.warningLevel !== 'GREEN' }">
                  <div class="node-header">
                    <span class="node-name">{{ node.nodeName }}</span>
                    <el-tag v-if="node.isCritical" size="small" type="danger">关键</el-tag>
                  </div>
                  <div class="node-info">
                    <span>计划：{{ formatDate(node.scheduledStartDate) }} - {{ formatDate(node.scheduledEndDate) }}</span>
                  </div>
                  <div class="node-status">
                    <el-tag size="small" :type="getStatusTagType(node.status)">
                      {{ getStatusName(node.status) }}
                    </el-tag>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 督办对话框 -->
    <el-dialog v-model="superviseVisible" title="发起督办" width="500px">
      <el-form :model="superviseForm" label-width="100px">
        <el-form-item label="案件">
          {{ superviseForm.caseName }}
        </el-form-item>
        <el-form-item label="督办说明" required>
          <el-input v-model="superviseForm.note" type="textarea" :rows="4" placeholder="请输入督办原因和说明..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="superviseVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSupervise">确认督办</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  CircleCheck, Warning, WarningFilled, CircleClose,
  OfficeBuilding, Reading, School, Search, Refresh, Plus,
  Download, DataAnalysis, Cpu, Timer
} from '@element-plus/icons-vue'
import { supervisionApi } from '@/api/supervision'
import { ruleApi } from '@/api/rule'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 用户信息
const currentUserInfo = computed(() => {
  const info = userStore.userInfo || {}
  return {
    id: info.userId || info.id,
    name: info.realName || info.username || '用户',
    role: info.role || 'handler', // handler, dept_head, court_leader
    department: info.department || info.departmentName || '',
    departmentId: info.departmentId
  }
})

// 权限控制
const canViewAll = computed(() => currentUserInfo.value.role === 'court_leader' || currentUserInfo.value.role === 'admin')
const canViewDept = computed(() => currentUserInfo.value.role === 'dept_head' || canViewAll.value)
const canSupervise = computed(() => canViewDept.value)
const canCreate = computed(() => canViewDept.value)

// 当前数据范围
const currentScope = computed(() => {
  if (currentUserInfo.value.role === 'handler') return 'my'
  if (canViewAll.value) return 'all'
  if (canViewDept.value) return 'dept'
  return 'my'
})

const currentScopeText = computed(() => {
  const scope = currentScope.value
  if (scope === 'my') return '我的案件'
  if (scope === 'dept') return '本部门'
  if (scope === 'all') return '全院'
  return ''
})

const scopeNoticeType = computed(() => {
  const scope = currentScope.value
  if (scope === 'my') return 'info'
  if (scope === 'dept') return 'warning'
  if (scope === 'all') return 'success'
  return 'info'
})

const scopeTagType = computed(() => {
  const scope = currentScope.value
  if (scope === 'my') return 'info'
  if (scope === 'dept') return 'warning'
  if (scope === 'all') return 'success'
  return 'info'
})

// 状态
const loading = ref(false)
const caseList = ref([])
const statistics = ref({})
const stageStats = ref({
  police: { processing: 0, expiring: 0 },
  prosecution: { processing: 0, expiring: 0 },
  court: { processing: 0, expiring: 0 }
})
const timelineVisible = ref(false)
const superviseVisible = ref(false)
const currentCase = ref(null)
const currentTimelineNodes = ref([])

// 部门列表
const departmentList = ref([
  { id: 1, name: '第一检察部' },
  { id: 2, name: '第二检察部' },
  { id: 3, name: '第三检察部' },
  { id: 4, name: '第四检察部' },
  { id: 5, name: '第五检察部' }
])

// 受理人列表
const handlerList = ref([
  { id: 1, name: '张检察官' },
  { id: 2, name: '李检察官' },
  { id: 3, name: '王检察官' },
  { id: 4, name: '赵检察官' }
])

// 活动规则
const activeRules = ref([])

// 快速筛选
const quickFilter = ref('')

// 搜索表单
const searchForm = reactive({
  dataScope: currentScope.value,
  departmentId: '',
  handlerId: '',
  warningLevel: '',
  caseType: '',
  overallStatus: ''
})

// 督办表单
const superviseForm = reactive({
  caseId: null,
  caseName: '',
  note: ''
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载活动规则
const loadActiveRules = async () => {
  try {
    // 从规则引擎获取启用的期限规则
    const res = await ruleApi.getList({ category: 'deadline', enabled: true })
    if (res?.data) {
      activeRules.value = res.data.slice(0, 4) // 最多显示4条
    }
  } catch (error) {
    console.error('加载规则失败', error)
    // 使用模拟规则
    activeRules.value = [
      { id: 1, name: '案件超期预警', riskLevel: 'high', params: [{ key: 'days', value: 3 }] },
      { id: 2, name: '退查重报提醒', riskLevel: 'medium', params: [{ key: 'hours', value: 24 }] }
    ]
  }
}

// 获取规则描述
const getRuleDescription = (rule) => {
  const days = rule.params?.find(p => p.key === 'days')?.value
  const hours = rule.params?.find(p => p.key === 'hours')?.value
  if (days) return `提前${days}天预警`
  if (hours) return `${hours}小时内提醒`
  return '按配置触发'
}

// 获取规则标签类型
const getRuleTagType = (riskLevel) => {
  const map = { 'high': 'danger', 'medium': 'warning', 'low': 'info' }
  return map[riskLevel] || 'info'
}

// 前往规则配置
const handleGoRules = () => {
  router.push('/app/rules')
}

// 处理数据范围变化
const handleScopeChange = (val) => {
  if (val === 'my') {
    searchForm.handlerId = currentUserInfo.value.id
    searchForm.departmentId = ''
  } else if (val === 'dept') {
    searchForm.handlerId = ''
    searchForm.departmentId = currentUserInfo.value.departmentId
  } else {
    searchForm.handlerId = ''
    searchForm.departmentId = ''
  }
  handleSearch()
}

// 快速筛选
const handleQuickFilter = (val) => {
  if (val === 'SUPERVISED') {
    searchForm.warningLevel = ''
    searchForm.overallStatus = 'SUPERVISED'
  } else {
    searchForm.warningLevel = val
    searchForm.overallStatus = ''
  }
  handleSearch()
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 根据数据范围获取统计
    const params = {
      dataScope: searchForm.dataScope,
      departmentId: searchForm.departmentId,
      handlerId: searchForm.handlerId || currentUserInfo.value.id
    }
    
    const res = await supervisionApi.getStatistics(params)
    if (res?.data) {
      statistics.value = res.data
      stageStats.value = res.data.stageStats || stageStats.value
    } else {
      // 模拟数据
      statistics.value = {
        normal: 45,
        attention: 12,
        warning: 8,
        overdue: 3
      }
      stageStats.value = {
        police: { processing: 23, expiring: 5 },
        prosecution: { processing: 18, expiring: 3 },
        court: { processing: 15, expiring: 4 }
      }
    }
  } catch (error) {
    console.error('加载统计失败', error)
    // 使用模拟数据
    statistics.value = {
      normal: 45,
      attention: 12,
      warning: 8,
      overdue: 3
    }
    stageStats.value = {
      police: { processing: 23, expiring: 5 },
      prosecution: { processing: 18, expiring: 3 },
      court: { processing: 15, expiring: 4 }
    }
  }
}

// 加载案件列表
const loadCases = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      dataScope: searchForm.dataScope,
      departmentId: searchForm.departmentId,
      handlerId: searchForm.handlerId || (searchForm.dataScope === 'my' ? currentUserInfo.value.id : ''),
      warningLevel: searchForm.warningLevel,
      caseType: searchForm.caseType,
      overallStatus: searchForm.overallStatus
    }
    
    const res = await supervisionApi.getCaseList(params)
    if (res?.data) {
      caseList.value = res.data.list || []
      pagination.total = res.data.total || 0
    } else {
      // 模拟数据
      caseList.value = [
        {
          id: 1,
          caseNo: '〔2026〕J15号',
          caseName: '张三盗窃案',
          caseType: 'CRIMINAL',
          handlerName: '李检察官',
          departmentName: '第一检察部',
          policeStatus: 'PROCESSING',
          policeProgress: 80,
          policeInvestigationEndDate: '2026-04-25',
          prosecutionStatus: 'PROCESSING',
          prosecutionProgress: 50,
          prosecutionProsecutionDeadline: '2026-05-01',
          courtStatus: 'PENDING',
          courtProgress: 0,
          courtTrialDeadline: '2026-05-15',
          warningLevel: 'YELLOW',
          isSupervised: false
        },
        {
          id: 2,
          caseNo: '〔2026〕J18号',
          caseName: '李四故意伤害案',
          caseType: 'CRIMINAL',
          handlerName: '王检察官',
          departmentName: '第二检察部',
          policeStatus: 'COMPLETED',
          policeProgress: 100,
          prosecutionStatus: 'PROCESSING',
          prosecutionProgress: 60,
          prosecutionProsecutionDeadline: '2026-04-28',
          courtStatus: 'PROCESSING',
          courtProgress: 30,
          courtTrialDeadline: '2026-04-26',
          warningLevel: 'RED',
          isSupervised: true
        },
        {
          id: 3,
          caseNo: '〔2026〕J20号',
          caseName: '王五诈骗案',
          caseType: 'CRIMINAL',
          handlerName: '赵检察官',
          departmentName: '第一检察部',
          policeStatus: 'COMPLETED',
          policeProgress: 100,
          prosecutionStatus: 'COMPLETED',
          prosecutionProgress: 100,
          courtStatus: 'PROCESSING',
          courtProgress: 70,
          courtTrialDeadline: '2026-05-10',
          warningLevel: 'GREEN',
          isSupervised: false
        }
      ]
      pagination.total = 3
    }
  } catch (error) {
    console.error('加载案件失败', error)
    ElMessage.error('加载案件失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadCases()
  loadStatistics()
}

// 重置
const handleReset = () => {
  searchForm.dataScope = currentScope.value
  searchForm.departmentId = ''
  searchForm.handlerId = ''
  searchForm.warningLevel = ''
  searchForm.caseType = ''
  searchForm.overallStatus = ''
  quickFilter.value = ''
  handleSearch()
}

// 刷新预警
const handleRefreshWarning = async () => {
  try {
    await supervisionApi.calculateWarning()
    ElMessage.success('预警状态已刷新')
    loadCases()
    loadStatistics()
  } catch (error) {
    ElMessage.error('刷新失败')
  }
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

// 创建监督案件
const handleCreate = () => {
  ElMessage.info('添加监督功能开发中')
}

// 查看详情
const handleViewDetail = (row) => {
  router.push(`/app/case-detail-new/${row.caseId || row.id}`)
}

// 查看时间轴
const handleViewTimeline = async (row) => {
  currentCase.value = row
  try {
    const res = await supervisionApi.getTimeline(row.id)
    if (res?.data) {
      currentTimelineNodes.value = res.data
    } else {
      // 模拟时间轴数据
      currentTimelineNodes.value = [
        { id: 1, stageType: 'POLICE', nodeName: '立案', status: 'COMPLETED', scheduledStartDate: '2026-03-01', scheduledEndDate: '2026-03-01', isCritical: 1, warningLevel: 'GREEN' },
        { id: 2, stageType: 'POLICE', nodeName: '侦查羁押期限', status: 'PROCESSING', scheduledStartDate: '2026-03-01', scheduledEndDate: row.policeInvestigationEndDate, isCritical: 1, warningLevel: row.warningLevel },
        { id: 3, stageType: 'PROSECUTION', nodeName: '批准逮捕', status: row.prosecutionProgress > 0 ? 'COMPLETED' : 'PENDING', scheduledStartDate: '2026-03-20', scheduledEndDate: '2026-03-25', isCritical: 0, warningLevel: 'GREEN' },
        { id: 4, stageType: 'PROSECUTION', nodeName: '审查起诉', status: 'PROCESSING', scheduledStartDate: '2026-04-01', scheduledEndDate: row.prosecutionProsecutionDeadline, isCritical: 1, warningLevel: row.warningLevel },
        { id: 5, stageType: 'TRIAL', nodeName: '立案', status: row.courtProgress > 0 ? 'PROCESSING' : 'PENDING', scheduledStartDate: '2026-04-15', scheduledEndDate: '2026-04-15', isCritical: 0, warningLevel: 'GREEN' },
        { id: 6, stageType: 'TRIAL', nodeName: '开庭', status: row.courtProgress >= 30 ? 'COMPLETED' : 'PENDING', scheduledStartDate: '2026-04-20', scheduledEndDate: '2026-04-20', isCritical: 1, warningLevel: 'GREEN' },
        { id: 7, stageType: 'TRIAL', nodeName: '审理期限', status: 'PROCESSING', scheduledStartDate: '2026-04-20', scheduledEndDate: row.courtTrialDeadline, isCritical: 1, warningLevel: row.warningLevel }
      ]
    }
  } catch (error) {
    // 模拟时间轴数据
    currentTimelineNodes.value = [
      { id: 1, stageType: 'POLICE', nodeName: '立案', status: 'COMPLETED', scheduledStartDate: '2026-03-01', scheduledEndDate: '2026-03-01', isCritical: 1, warningLevel: 'GREEN' },
      { id: 2, stageType: 'POLICE', nodeName: '侦查羁押期限', status: 'PROCESSING', scheduledStartDate: '2026-03-01', scheduledEndDate: row.policeInvestigationEndDate, isCritical: 1, warningLevel: row.warningLevel },
      { id: 3, stageType: 'PROSECUTION', nodeName: '批准逮捕', status: row.prosecutionProgress > 0 ? 'COMPLETED' : 'PENDING', scheduledStartDate: '2026-03-20', scheduledEndDate: '2026-03-25', isCritical: 0, warningLevel: 'GREEN' },
      { id: 4, stageType: 'PROSECUTION', nodeName: '审查起诉', status: 'PROCESSING', scheduledStartDate: '2026-04-01', scheduledEndDate: row.prosecutionProsecutionDeadline, isCritical: 1, warningLevel: row.warningLevel },
      { id: 5, stageType: 'TRIAL', nodeName: '立案', status: row.courtProgress > 0 ? 'PROCESSING' : 'PENDING', scheduledStartDate: '2026-04-15', scheduledEndDate: '2026-04-15', isCritical: 0, warningLevel: 'GREEN' },
      { id: 6, stageType: 'TRIAL', nodeName: '开庭', status: row.courtProgress >= 30 ? 'COMPLETED' : 'PENDING', scheduledStartDate: '2026-04-20', scheduledEndDate: '2026-04-20', isCritical: 1, warningLevel: 'GREEN' },
      { id: 7, stageType: 'TRIAL', nodeName: '审理期限', status: 'PROCESSING', scheduledStartDate: '2026-04-20', scheduledEndDate: row.courtTrialDeadline, isCritical: 1, warningLevel: row.warningLevel }
    ]
  }
  timelineVisible.value = true
}

// 发起督办
const handleSupervise = (row) => {
  superviseForm.caseId = row.id
  superviseForm.caseName = `${row.caseNo} - ${row.caseName}`
  superviseForm.note = ''
  superviseVisible.value = true
}

// 提交督办
const submitSupervise = async () => {
  if (!superviseForm.note.trim()) {
    ElMessage.warning('请输入督办说明')
    return
  }
  try {
    await supervisionApi.startSupervision(superviseForm.caseId, superviseForm.note)
    ElMessage.success('督办已发起')
    superviseVisible.value = false
    loadCases()
  } catch (error) {
    ElMessage.error('督办失败')
  }
}

// 结束督办
const handleEndSupervise = async (row) => {
  try {
    await ElMessageBox.confirm('确认结束对该案件的督办？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await supervisionApi.endSupervision(row.id)
    ElMessage.success('督办已结束')
    loadCases()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 获取阶段节点
const getStageNodes = (stageType) => {
  return currentTimelineNodes.value.filter(n => n.stageType === stageType)
}

// 工具函数
const getCaseTypeName = (type) => {
  const map = { 'CRIMINAL': '刑事', 'CIVIL': '民事', 'ADMINISTRATIVE': '行政' }
  return map[type] || type
}

const getWarningName = (level) => {
  const map = { 'GREEN': '正常', 'YELLOW': '关注', 'ORANGE': '警告', 'RED': '危急' }
  return map[level] || level
}

const getWarningTagType = (level) => {
  const map = { 'GREEN': 'success', 'YELLOW': 'warning', 'ORANGE': 'warning', 'RED': 'danger' }
  return map[level] || ''
}

const getWarningColor = (status) => {
  if (status === 'COMPLETED') return '#67c23a'
  if (status === 'OVERDUE') return '#f56c6c'
  return '#e6a23c'
}

const getProgressStatus = (status) => {
  if (status === 'COMPLETED') return 'success'
  if (status === 'OVERDUE') return 'exception'
  return null
}

const getNodeType = (node) => {
  if (node.status === 'COMPLETED') return 'success'
  if (node.warningLevel === 'RED') return 'danger'
  if (node.warningLevel === 'ORANGE') return 'warning'
  if (node.warningLevel === 'YELLOW') return 'primary'
  return 'info'
}

const getStatusName = (status) => {
  const map = { 'PENDING': '待开始', 'PROCESSING': '进行中', 'COMPLETED': '已完成', 'OVERDUE': '已超期' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { 'PENDING': 'info', 'PROCESSING': 'primary', 'COMPLETED': 'success', 'OVERDUE': 'danger' }
  return map[status] || ''
}

const formatDate = (date) => {
  if (!date) return '-'
  return date
}

onMounted(() => {
  // 初始化数据范围
  searchForm.dataScope = currentScope.value
  if (currentScope.value === 'my') {
    searchForm.handlerId = currentUserInfo.value.id
  } else if (currentScope.value === 'dept') {
    searchForm.departmentId = currentUserInfo.value.departmentId
  }
  
  loadStatistics()
  loadCases()
  loadActiveRules()
})
</script>

<style scoped>
.supervision-dashboard {
  padding: 0;
}

.stat-row, .stage-stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  position: relative;
  overflow: hidden;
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

.stat-card.normal .stat-icon { background: linear-gradient(135deg, #67c23a, #95d475); }
.stat-card.attention .stat-icon { background: linear-gradient(135deg, #e6a23c, #f56c6c); }
.stat-card.warning .stat-icon { background: linear-gradient(135deg, #f56c6c, #e6a23c); }
.stat-card.overdue .stat-icon { background: linear-gradient(135deg, #f56c6c, #bfa); }

.stat-card .stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-indicator {
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 6px;
}

.stat-indicator.green { background: #67c23a; }
.stat-indicator.yellow { background: #e6a23c; }
.stat-indicator.orange { background: #f56c6c; }
.stat-indicator.red { background: #ff4d4f; }

.stage-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stage-card .stage-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 16px;
  font-weight: 500;
}

.stage-card.police .stage-header { color: #409eff; }
.stage-card.prosecution .stage-header { color: #67c23a; }
.stage-card.court .stage-header { color: #e6a23c; }

.stage-card .stage-stats {
  display: flex;
  gap: 24px;
}

.stage-card .stage-stat .label {
  font-size: 12px;
  color: #909399;
}

.stage-card .stage-stat .value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stage-card .stage-stat .value.warning {
  color: #f56c6c;
}

.filter-card {
  margin-bottom: 20px;
}

.case-list-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stage-progress {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stage-progress .deadline {
  font-size: 11px;
  color: #909399;
}

.text-muted {
  color: #909399;
}

/* 权限范围提示 */
.scope-notice {
  margin-bottom: 16px;
}

.scope-notice .el-alert {
  padding: 12px 16px;
  border-radius: 8px;
}

.scope-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-right: 10px;
  color: #606266;
  font-weight: 500;
}

.scope-desc {
  margin-left: 12px;
  color: #909399;
  font-size: 13px;
}

/* 快速筛选按钮样式 */
.radio-btn-danger {
  color: #f56c6c;
  font-weight: 500;
}

.radio-btn-warning {
  color: #e6a23c;
  font-weight: 500;
}

.radio-btn-attention {
  color: #f5d341;
  font-weight: 500;
}

.case-list-card .header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 规则配置提示卡片 */
.rule-tip-card {
  margin-top: 20px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e6f0ff 100%);
  border: 1px solid #d0e8ff;
}

.rule-tip-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rule-tip-card .card-header span {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #409eff;
}

.rule-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.rule-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stage-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.node-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.timeline-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.timeline-detail .case-info {
  margin-bottom: 20px;
}

.full-timeline {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.timeline-stage {
  background: #fafafa;
  border-radius: 8px;
  padding: 16px;
}

.timeline-stage .stage-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 14px;
  font-weight: 500;
}

.timeline-stage.police .stage-title { color: #409eff; }
.timeline-stage.prosecution .stage-title { color: #67c23a; }
.timeline-stage.court .stage-title { color: #e6a23c; }

.node-card {
  background: #fff;
  border-radius: 6px;
  padding: 12px;
  border-left: 3px solid #dcdfe6;
}

.node-card.node-warning {
  border-left-color: #f56c6c;
  background: #fef0f0;
}

.node-card .node-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.node-card .node-name {
  font-weight: 500;
}

.node-card .node-info {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}
</style>
