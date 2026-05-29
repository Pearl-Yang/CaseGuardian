<template>
  <div class="asset-management">
    <!-- 搜索和操作栏 -->
    <el-card shadow="never" style="margin-bottom: 20px">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="案件">
          <el-select v-model="searchForm.caseId" placeholder="请选择案件" clearable filterable>
            <el-option label="张三诉李四合同纠纷" :value="1" />
            <el-option label="王五交通事故案" :value="2" />
            <el-option label="陈八诈骗案" :value="3" />
            <el-option label="刘七劳动争议案" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="财物类型">
          <el-select v-model="searchForm.assetType" placeholder="请选择" clearable>
            <el-option label="资金" value="money" />
            <el-option label="房产" value="property" />
            <el-option label="车辆" value="vehicle" />
            <el-option label="证据" value="evidence" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="冻结" value="frozen" />
            <el-option label="扣押" value="seized" />
            <el-option label="没收" value="forfeited" />
            <el-option label="返还" value="returned" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 财物列表 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>财物管理</span>
          <div>
            <el-button type="success" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出清单
            </el-button>
            <el-button type="primary" @click="handleCreate">
              <el-icon><Plus /></el-icon>
              新增财物
            </el-button>
          </div>
        </div>
      </template>

      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <div class="stat-mini total">
            <div class="stat-mini-value">{{ stats.totalCount }}</div>
            <div class="stat-mini-label">财物总数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-mini value">
            <div class="stat-mini-value">¥ {{ formatNumber(stats.totalValue) }}</div>
            <div class="stat-mini-label">总价值</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-mini frozen">
            <div class="stat-mini-value">{{ stats.frozenCount }}</div>
            <div class="stat-mini-label">冻结中</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-mini expiring">
            <div class="stat-mini-value">{{ stats.expiringCount }}</div>
            <div class="stat-mini-label">即将到期</div>
          </div>
        </el-col>
      </el-row>

      <el-table :data="assetList" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="caseName" label="关联案件" width="180" />
        <el-table-column prop="assetName" label="财物名称" width="200" />
        <el-table-column prop="assetType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ getAssetTypeName(row.assetType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="estimatedValue" label="评估价值" width="120" align="right">
          <template #default="{ row }">
            ¥ {{ formatNumber(row.estimatedValue) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualValue" label="实际价值" width="120" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">
              ¥ {{ formatNumber(row.actualValue) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="storageLocation" label="保管地点" width="150" />
        <el-table-column prop="releaseDate" label="解封日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="warning" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleChangeStatus(row)">状态</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadAssets"
        @current-change="loadAssets"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 财物编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="assetForm"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联案件" prop="caseId">
              <el-select v-model="assetForm.caseId" placeholder="请选择案件" filterable>
                <el-option label="张三诉李四合同纠纷" :value="1" />
                <el-option label="王五交通事故案" :value="2" />
                <el-option label="陈八诈骗案" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财物类型" prop="assetType">
              <el-select v-model="assetForm.assetType" placeholder="请选择">
                <el-option label="资金" value="money" />
                <el-option label="房产" value="property" />
                <el-option label="车辆" value="vehicle" />
                <el-option label="证据" value="evidence" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="财物名称" prop="assetName">
          <el-input v-model="assetForm.assetName" placeholder="请输入财物名称" />
        </el-form-item>

        <el-form-item label="财物描述">
          <el-input v-model="assetForm.description" type="textarea" :rows="3" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="数量">
              <el-input-number v-model="assetForm.quantity" :min="1" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单位">
              <el-input v-model="assetForm.unit" placeholder="如：元、平方米、辆" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="当前状态" prop="status">
              <el-select v-model="assetForm.status" placeholder="请选择">
                <el-option label="冻结" value="frozen" />
                <el-option label="扣押" value="seized" />
                <el-option label="没收" value="forfeited" />
                <el-option label="返还" value="returned" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="评估价值（元）">
              <el-input-number
                v-model="assetForm.estimatedValue"
                :min="0"
                :precision="2"
                :controls="false"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际价值（元）">
              <el-input-number
                v-model="assetForm.actualValue"
                :min="0"
                :precision="2"
                :controls="false"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="保管人">
              <el-input v-model="assetForm.custodian" placeholder="请输入保管人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保管地点">
              <el-input v-model="assetForm.storageLocation" placeholder="请输入保管地点" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="查封/扣押日期">
              <el-date-picker
                v-model="assetForm.seizureDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="解封/返还日期">
              <el-date-picker
                v-model="assetForm.releaseDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input v-model="assetForm.remarks" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="财物详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="财物名称">{{ currentAsset.assetName }}</el-descriptions-item>
        <el-descriptions-item label="关联案件">{{ currentAsset.caseName }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getAssetTypeName(currentAsset.assetType) }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentAsset.quantity }} {{ currentAsset.unit }}</el-descriptions-item>
        <el-descriptions-item label="评估价值">
          ¥ {{ formatNumber(currentAsset.estimatedValue) }}
        </el-descriptions-item>
        <el-descriptions-item label="实际价值">
          ¥ {{ formatNumber(currentAsset.actualValue) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentAsset.status)">
            {{ getStatusName(currentAsset.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="保管人">{{ currentAsset.custodian }}</el-descriptions-item>
        <el-descriptions-item label="保管地点" :span="2">
          {{ currentAsset.storageLocation }}
        </el-descriptions-item>
        <el-descriptions-item label="查封日期">
          {{ currentAsset.seizureDate }}
        </el-descriptions-item>
        <el-descriptions-item label="解封日期">
          {{ currentAsset.releaseDate }}
        </el-descriptions-item>
        <el-descriptions-item label="财物描述" :span="2">
          {{ currentAsset.description }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 状态变更对话框 -->
    <el-dialog v-model="statusDialogVisible" title="变更财物状态" width="500px">
      <el-form label-width="100px">
        <el-form-item label="财物名称">
          {{ currentAsset.assetName }}
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(currentAsset.status)">
            {{ getStatusName(currentAsset.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态" required>
          <el-select v-model="newStatus" placeholder="请选择新状态" style="width: 100%">
            <el-option label="冻结" value="frozen" />
            <el-option label="扣押" value="seized" />
            <el-option label="没收" value="forfeited" />
            <el-option label="返还" value="returned" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因">
          <el-input v-model="statusReason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitStatus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const assetList = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref(null)
const currentAsset = ref({})
const newStatus = ref('')
const statusReason = ref('')

// 统计数据
const stats = reactive({
  totalCount: 17,
  totalValue: 3105000,
  frozenCount: 8,
  expiringCount: 3
})

// 搜索表单
const searchForm = reactive({
  caseId: null,
  assetType: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 财物表单
const assetForm = reactive({
  id: null,
  caseId: null,
  caseName: '',
  assetName: '',
  assetType: '',
  description: '',
  quantity: 1,
  unit: '',
  estimatedValue: 0,
  actualValue: 0,
  status: '',
  custodian: '',
  storageLocation: '',
  seizureDate: '',
  releaseDate: '',
  remarks: ''
})

// 表单验证规则
const formRules = {
  caseId: [
    { required: true, message: '请选择关联案件', trigger: 'change' }
  ],
  assetType: [
    { required: true, message: '请选择财物类型', trigger: 'change' }
  ],
  assetName: [
    { required: true, message: '请输入财物名称', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 获取财物类型名称
const getAssetTypeName = (type) => {
  const map = {
    'money': '资金',
    'property': '房产',
    'vehicle': '车辆',
    'evidence': '证据',
    'other': '其他'
  }
  return map[type] || type
}

// 获取状态名称
const getStatusName = (status) => {
  const map = {
    'frozen': '冻结',
    'seized': '扣押',
    'forfeited': '没收',
    'returned': '返还',
    'other': '其他'
  }
  return map[status] || status
}

// 获取状态类型
const getStatusType = (status) => {
  const map = {
    'frozen': 'warning',
    'seized': 'danger',
    'forfeited': 'info',
    'returned': 'success',
    'other': ''
  }
  return map[status] || ''
}

// 格式化数字
const formatNumber = (num) => {
  if (!num) return '0'
  return num.toLocaleString('zh-CN')
}

// 加载财物列表
const loadAssets = async () => {
  loading.value = true
  try {
    // 模拟数据
    assetList.value = [
      {
        id: 1,
        caseName: '张三诉李四合同纠纷',
        assetName: '银行账户（工商银行）',
        assetType: 'money',
        quantity: 1,
        unit: '个',
        estimatedValue: 500000,
        actualValue: 500000,
        status: 'frozen',
        custodian: '王经理',
        storageLocation: '工商银行总行',
        seizureDate: '2024-05-10',
        releaseDate: '2024-11-10'
      },
      {
        id: 2,
        caseName: '王五交通事故案',
        assetName: '奥迪A6轿车',
        assetType: 'vehicle',
        quantity: 1,
        unit: '辆',
        estimatedValue: 350000,
        actualValue: 350000,
        status: 'seized',
        custodian: '李队长',
        storageLocation: '交警队停车场',
        seizureDate: '2024-04-15',
        releaseDate: ''
      },
      {
        id: 3,
        caseName: '陈八诈骗案',
        assetName: '房产（朝阳区）',
        assetType: 'property',
        quantity: 1,
        unit: '套',
        estimatedValue: 2500000,
        actualValue: 2500000,
        status: 'frozen',
        custodian: '张法官',
        storageLocation: '朝阳区房产局',
        seizureDate: '2024-03-20',
        releaseDate: '2024-09-20'
      }
    ]
    pagination.total = 17
  } catch (error) {
    console.error(error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadAssets()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    caseId: null,
    assetType: '',
    status: ''
  })
  pagination.page = 1
  loadAssets()
}

// 查看详情
const handleView = (row) => {
  currentAsset.value = row
  viewDialogVisible.value = true
}

// 新增
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增财物'
  Object.assign(assetForm, {
    id: null,
    caseId: null,
    caseName: '',
    assetName: '',
    assetType: '',
    description: '',
    quantity: 1,
    unit: '',
    estimatedValue: 0,
    actualValue: 0,
    status: '',
    custodian: '',
    storageLocation: '',
    seizureDate: '',
    releaseDate: '',
    remarks: ''
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑财物'
  Object.assign(assetForm, row)
  dialogVisible.value = true
}

// 变更状态
const handleChangeStatus = (row) => {
  currentAsset.value = row
  newStatus.value = ''
  statusReason.value = ''
  statusDialogVisible.value = true
}

// 提交状态变更
const handleSubmitStatus = async () => {
  if (!newStatus.value) {
    ElMessage.warning('请选择新状态')
    return
  }
  try {
    await ElMessageBox.confirm('确认变更财物状态？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('状态变更成功')
    statusDialogVisible.value = false
    loadAssets()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('状态变更失败')
    }
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该财物记录？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    loadAssets()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadAssets()
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    }
  })
}

// 导出清单
const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

onMounted(() => {
  loadAssets()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.demo-form-inline .el-form-item {
  margin-right: 20px;
}

.stat-mini {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  border-radius: 8px;
  color: white;
  text-align: center;
}

.stat-mini.total { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-mini.value { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-mini.frozen { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stat-mini.expiring { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-mini-value {
  font-size: 24px;
  font-weight: bold;
}

.stat-mini-label {
  font-size: 14px;
  margin-top: 5px;
  opacity: 0.9;
}
</style>
