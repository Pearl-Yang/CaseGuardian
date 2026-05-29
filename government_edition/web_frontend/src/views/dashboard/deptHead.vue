<template>
  <div class="dashboard-container dept-head-dashboard">
    <!-- 顶部标题 -->
    <div class="dashboard-header">
      <h1>部门负责人数据大屏</h1>
      <div class="current-time">{{ currentTime }}</div>
    </div>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon cases">
              <el-icon><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCases || 0 }}</div>
              <div class="stat-label">在办案件总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon handlers">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.handlerCount || 0 }}</div>
              <div class="stat-label">案件受理人</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon warnings">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.warningCount || 0 }}</div>
              <div class="stat-label">风险预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon documents">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.documentsInReview || 0 }}</div>
              <div class="stat-label">待审核文书</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：部门和案件统计 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>各部门案件办理情况</span>
          </template>
          <div ref="deptChartRef" style="height: 400px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>案件状态分布</span>
          </template>
          <div ref="statusPieRef" style="height: 400px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行：人员和资产 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>财物管理概览</span>
          </template>
          <div class="asset-overview">
            <el-row :gutter="20">
              <el-col :span="8" v-for="item in assetSummary" :key="item.type">
                <div class="asset-item">
                  <div class="asset-type">{{ item.typeName }}</div>
                  <div class="asset-count">{{ item.count }} 项</div>
                  <div class="asset-value">¥ {{ formatNumber(item.value) }}</div>
                </div>
              </el-col>
            </el-row>
            <div class="asset-total">
              财物总价值：<span class="total-value">¥ {{ formatNumber(totalAssetValue) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>人员配置情况</span>
          </template>
          <div ref="userChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第四行：案件实例列表 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="case-list-header">
              <span>案件实例</span>
              <el-button type="primary" size="small" @click="handleAddCase">
                <el-icon><Plus /></el-icon> 新增案件
              </el-button>
            </div>
          </template>
          <el-table :data="caseList" style="width: 100%" stripe>
            <el-table-column prop="caseNo" label="案件编号" width="140" />
            <el-table-column prop="caseName" label="案件名称" min-width="200" />
            <el-table-column prop="caseType" label="案件类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getCaseTypeTag(row.caseType)">{{ row.caseType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="parties" label="当事人" width="150" show-overflow-tooltip />
            <el-table-column prop="acceptDate" label="受理日期" width="120" />
            <el-table-column prop="status" label="当前状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handler" label="承办人员" width="100" />
            <el-table-column prop="progress" label="进度" width="180">
              <template #default="{ row }">
                <el-progress :percentage="row.progress" :color="getProgressColor(row.progress)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewCase(row)">查看</el-button>
                <el-button link type="success" @click="handleEditCase(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteCase(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="totalCases"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第五行：待办事项 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>待办事项提醒</span>
          </template>
          <el-table :data="pendingTasks" style="width: 100%">
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="row.type === 'urgent' ? 'danger' : 'warning'">
                  {{ row.type === 'urgent' ? '紧急' : '待办' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="事项" />
            <el-table-column prop="responsible" label="责任人" width="120" />
            <el-table-column prop="deadline" label="截止时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'pending' ? 'warning' : 'info'">
                  {{ row.status === 'pending' ? '待处理' : '处理中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleTaskDetail(row)">查看</el-button>
                <el-button link type="success" @click="handleTaskComplete(row)">完成</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 案件列表数据
const caseList = ref([
  {
    caseNo: '2026-001',
    caseName: '张三诉李四民间借贷纠纷案',
    caseType: '民事纠纷',
    parties: '张三（原告）/ 李四（被告）',
    acceptDate: '2026-03-15',
    status: '办理中',
    handler: '王法官',
    progress: 65
  },
  {
    caseNo: '2026-002',
    caseName: '甲公司与乙公司合同违约纠纷',
    caseType: '合同纠纷',
    parties: '甲公司（原告）/ 乙公司（被告）',
    acceptDate: '2026-03-20',
    status: '办理中',
    handler: '李法官',
    progress: 45
  },
  {
    caseNo: '2026-003',
    caseName: '王五盗窃罪刑事案件',
    caseType: '刑事案件',
    parties: '检察院（公诉方）/ 王五（被告）',
    acceptDate: '2026-04-01',
    status: '待审核',
    handler: '张法官',
    progress: 30
  },
  {
    caseNo: '2026-004',
    caseName: '赵某与孙某离婚纠纷案',
    caseType: '婚姻家庭',
    parties: '赵某（原告）/ 孙某（被告）',
    acceptDate: '2026-04-05',
    status: '办理中',
    handler: '周法官',
    progress: 80
  },
  {
    caseNo: '2026-005',
    caseName: '周某工伤赔偿纠纷',
    caseType: '劳动争议',
    parties: '周某（原告）/ XX公司（被告）',
    acceptDate: '2026-04-10',
    status: '待审核',
    handler: '刘法官',
    progress: 20
  },
  {
    caseNo: '2026-006',
    caseName: '刘某交通事故责任纠纷',
    caseType: '侵权纠纷',
    parties: '刘某（原告）/ 陈某/保险公司（被告）',
    acceptDate: '2026-04-12',
    status: '办理中',
    handler: '王法官',
    progress: 55
  },
  {
    caseNo: '2026-007',
    caseName: '杨某房屋买卖合同纠纷',
    caseType: '合同纠纷',
    parties: '杨某（原告）/ 房产中介公司（被告）',
    acceptDate: '2026-04-15',
    status: '已结案',
    handler: '李法官',
    progress: 100
  },
  {
    caseNo: '2026-008',
    caseName: '郑某医疗损害责任纠纷',
    caseType: '侵权纠纷',
    parties: '郑某（原告）/ 市人民医院（被告）',
    acceptDate: '2026-04-18',
    status: '办理中',
    handler: '张法官',
    progress: 40
  },
  {
    caseNo: '2026-009',
    caseName: '吴某行政诉讼案件',
    caseType: '行政诉讼',
    parties: '吴某（原告）/ 区市场监管局（被告）',
    acceptDate: '2026-04-20',
    status: '办理中',
    handler: '周法官',
    progress: 35
  },
  {
    caseNo: '2026-010',
    caseName: '冯某继承权纠纷',
    caseType: '婚姻家庭',
    parties: '冯某等（原告）/ 冯某某（被告）',
    acceptDate: '2026-04-22',
    status: '已结案',
    handler: '刘法官',
    progress: 100
  }
])

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const totalCases = ref(caseList.value.length)

const loading = ref(false)

// 统计数据
const stats = reactive({
  totalCases: 0,
  handlerCount: 0,
  warningCount: 0,
  documentsInReview: 0
})

// 财物汇总
const assetSummary = ref([])
const totalAssetValue = ref(0)

// 待办事项
const pendingTasks = ref([
  {
    type: 'urgent',
    title: '紧急案件：张三诉李四合同纠纷需在3天内提交答辩状',
    responsible: '王五',
    deadline: '2024-06-15 17:00',
    status: 'pending'
  },
  {
    type: 'urgent',
    title: '财物查封到期提醒：王六房产即将解封',
    responsible: '赵七',
    deadline: '2024-06-18 09:00',
    status: 'pending'
  },
  {
    type: 'normal',
    title: '月度报告需在5天内提交',
    responsible: '孙八',
    deadline: '2024-06-20 18:00',
    status: 'processing'
  },
  {
    type: 'normal',
    title: '新员工培训安排',
    responsible: '周九',
    deadline: '2024-06-25 14:00',
    status: 'pending'
  }
])

// ��表实例
const deptChartRef = ref(null)
const statusPieRef = ref(null)
const userChartRef = ref(null)

let deptChart = null
let statusPieChart = null
let userChart = null

// 当前时间
const currentTime = ref('')

// 更新时间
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

// 任务详情
const handleTaskDetail = (row) => {
  ElMessage.info(`查看任务：${row.title}`)
}

// 完成任务
const handleTaskComplete = (row) => {
  ElMessage.success('任务已完成')
  pendingTasks.value = pendingTasks.value.filter(t => t !== row)
}

// 案件类型标签颜色
const getCaseTypeTag = (type) => {
  const typeMap = {
    '民事纠纷': 'primary',
    '刑事案件': 'danger',
    '合同纠纷': 'success',
    '婚姻家庭': 'warning',
    '劳动争议': 'info',
    '侵权纠纷': '',
    '行政诉讼': 'warning'
  }
  return typeMap[type] || ''
}

// 案件状态标签颜色
const getStatusTag = (status) => {
  const statusMap = {
    '办理中': 'primary',
    '待审核': 'warning',
    '已结案': 'success',
    '已归档': 'info'
  }
  return statusMap[status] || ''
}

// 进度条颜色
const getProgressColor = (percentage) => {
  if (percentage < 30) return '#909399'
  if (percentage < 60) return '#e6a23c'
  if (percentage < 90) return '#409eff'
  return '#67c23a'
}

// 新增案件
const handleAddCase = () => {
  ElMessage.info('新增案件功能开发中')
}

// 查看案件
const handleViewCase = (row) => {
  ElMessage.info(`查看案件：${row.caseName}`)
}

// 编辑案件
const handleEditCase = (row) => {
  ElMessage.info(`编辑案件：${row.caseName}`)
}

// 删除案件
const handleDeleteCase = (row) => {
  ElMessageBox.confirm(`确定要删除案件「${row.caseName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    caseList.value = caseList.value.filter(item => item.caseNo !== row.caseNo)
    totalCases.value = caseList.value.length
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 分页大小改变
const handleSizeChange = (val) => {
  pageSize.value = val
  ElMessage.info(`每页 ${val} 条`)
}

// 页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  ElMessage.info(`跳转到第 ${val} 页`)
}

// 加载数据（演示模式：使用本地数据）
const loadData = () => {
  // 使用本地演示数据
  stats.totalCases = caseList.value.length
  stats.handlerCount = 8
  stats.warningCount = 2
  stats.documentsInReview = 3

  // 财物演示数据
  assetSummary.value = [
    { typeName: '银行存款', count: 5, value: 1250000 },
    { typeName: '房产', count: 3, value: 3800000 },
    { typeName: '车辆', count: 2, value: 680000 },
    { typeName: '其他财物', count: 8, value: 420000 }
  ]
  totalAssetValue.value = 6150000

  // 初始化图表（使用演示数据）
  initCharts()
}

// 初始化图表（使用演示数据）
const initCharts = () => {
  // 各部门案件统计柱状图
  if (deptChartRef.value) {
    deptChart = echarts.init(deptChartRef.value)
    const deptNames = ['民事庭', '刑事庭', '行政庭', '执行局', '立案庭']
    const caseCounts = [25, 18, 12, 15, 8]
    const completionRates = [85, 72, 90, 65, 95]

    deptChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['案件数', '完成率(%)']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: deptNames
      },
      yAxis: [
        {
          type: 'value',
          name: '案件数',
          position: 'left'
        },
        {
          type: 'value',
          name: '完成率',
          position: 'right',
          min: 0,
          max: 100
        }
      ],
      series: [
        {
          name: '案件数',
          type: 'bar',
          data: caseCounts,
          itemStyle: { color: '#409EFF' }
        },
        {
          name: '完成率(%)',
          type: 'line',
          yAxisIndex: 1,
          data: completionRates,
          itemStyle: { color: '#67C23A' }
        }
      ]
    })
  }

  // 案件状态饼图
  if (statusPieRef.value) {
    statusPieChart = echarts.init(statusPieRef.value)
    const statusData = [
      { value: 156, name: '办理中' },
      { value: 45, name: '待审核' },
      { value: 28, name: '已结案' },
      { value: 8, name: '已归档' }
    ]

    statusPieChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '案件状态',
          type: 'pie',
          radius: '60%',
          data: statusData,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
  }

  // 人员配置统计图
  if (userChartRef.value) {
    userChart = echarts.init(userChartRef.value)
    const roleData = [
      { value: 5, name: '部门负责人' },
      { value: 20, name: '案件受理人' },
      { value: 3, name: '监管人员' },
      { value: 2, name: '系统管理员' }
    ]

    userChart.setOption({
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '人员配置',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            }
          },
          data: roleData
        }
      ]
    })
  }
}

// 处理窗口大小变化
const handleResize = () => {
  deptChart && deptChart.resize()
  statusPieChart && statusPieChart.resize()
  userChart && userChart.resize()
}

onMounted(() => {
  // 启用演示模式，允许无登录访问
  localStorage.setItem('demoMode', 'true')
  loadData()
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
  window.removeEventListener('resize', handleResize)
  deptChart && deptChart.dispose()
  statusPieChart && statusPieChart.dispose()
  userChart && userChart.dispose()
})
</script>

<style scoped>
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

.current-time {
  font-size: 16px;
  opacity: 0.9;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: white;
}

.stat-icon.cases { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-icon.handlers { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-icon.warnings { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stat-icon.documents { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.asset-overview {
  padding: 20px;
}

.asset-item {
  background: #f9f9f9;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 10px;
  text-align: center;
}

.asset-type {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.asset-count {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.asset-value {
  font-size: 14px;
  color: #409EFF;
}

.asset-total {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px solid #eee;
  text-align: right;
  font-size: 18px;
  font-weight: bold;
}

.total-value {
  color: #f56c6c;
  font-size: 24px;
}

.case-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
