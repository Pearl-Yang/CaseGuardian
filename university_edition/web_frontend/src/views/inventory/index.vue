<template>
  <div class="inventory-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>涉案财物清单管理</h2>
      <a-space>
        <a-button type="primary" @click="handleCreate">
          <template #icon><PlusOutlined /></template>
          新建清单
        </a-button>
        <a-button @click="refreshStatistics">
          <template #icon><ReloadOutlined /></template>
          刷新统计
        </a-button>
      </a-space>
    </div>

    <!-- 统计卡片 -->
    <a-row :gutter="16" class="statistics-row">
      <a-col :span="6">
        <a-card class="stat-card draft">
          <a-statistic title="草稿" :value="statistics.draft" value-style="{ color: '#1890ff' }">
            <template #prefix><FileTextOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card confirmed">
          <a-statistic title="已确认" :value="statistics.confirmed" value-style="{ color: '#52c41a' }">
            <template #prefix><CheckCircleOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card archived">
          <a-statistic title="已归档" :value="statistics.archived" value-style="{ color: '#722ed1' }">
            <template #prefix><FolderOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card total">
          <a-statistic title="总计" :value="statistics.total" value-style="{ color: '#faad14' }">
            <template #prefix><BarChartOutlined /></template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 搜索筛选区 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="清单类型">
          <a-select v-model:value="searchForm.type" placeholder="全部" allowClear>
            <a-select-option :value="1">查封扣押清单</a-select-option>
            <a-select-option :value="2">保管清单</a-select-option>
            <a-select-option :value="3">处置清单</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="案件编号">
          <a-input v-model:value="searchForm.caseNo" placeholder="请输入案件编号" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="searchForm.status" placeholder="全部" allowClear>
            <a-select-option :value="0">草稿</a-select-option>
            <a-select-option :value="1">已确认</a-select-option>
            <a-select-option :value="2">已归档</a-select-option>
            <a-select-option :value="3">已作废</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleSearch">
            <template #icon><SearchOutlined /></template>
            搜索
          </a-button>
          <a-button style="margin-left: 8px" @click="resetSearch">
            重置
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 数据表格 -->
    <a-card class="table-card">
      <a-table
        :columns="columns"
        :data-source="inventoryList"
        :pagination="pagination"
        :loading="loading"
        @change="handleTableChange"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <!-- 序号 -->
          <template v-if="column.key === 'index'">
            {{ pagination.current === 1 ? record.rowIndex + 1 : (pagination.current - 1) * pagination.pageSize + record.rowIndex + 1 }}
          </template>

          <!-- 清单类型 -->
          <template v-else-if="column.key === 'type'">
            <a-tag :color="getTypeColor(record.type)">
              {{ getTypeName(record.type) }}
            </a-tag>
          </template>

          <!-- 状态 -->
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusName(record.status) }}
            </a-tag>
          </template>

          <!-- 财物数量 -->
          <template v-else-if="column.key === 'itemCount'">
            <a-badge :count="record.itemCount" />
          </template>

          <!-- 操作 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a @click="handleView(record)">查看</a>
              <a @click="handleEdit(record)" v-if="record.status === 0">编辑</a>
              <a-popconfirm
                title="确定要确认此清单吗？"
                @confirm="handleConfirm(record)"
                v-if="record.status === 0"
              >
                <a>确认</a>
              </a-popconfirm>
              <a-popconfirm
                title="确定要归档此清单吗？"
                @confirm="handleArchive(record)"
                v-if="record.status === 1"
              >
                <a>归档</a>
              </a-popconfirm>
              <a-popconfirm
                title="确定要作废此清单吗？"
                @confirm="handleVoid(record)"
                v-if="record.status !== 2"
              >
                <a style="color: #f5222d;">作废</a>
              </a-popconfirm>
              <a @click="handleExport(record)">导出</a>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 创建/编辑对话框 -->
    <a-modal
      v-model:visible="modalVisible"
      :title="isEdit ? '编辑清单' : '新建清单'"
      width="1200px"
      :footer="null"
    >
      <InventoryEditor
        :inventory="currentInventory"
        :readonly="isView"
        @close="handleClose"
        @save="handleSaveSuccess"
      />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  PlusOutlined,
  ReloadOutlined,
  SearchOutlined,
  FileTextOutlined,
  CheckCircleOutlined,
  FolderOutlined,
  BarChartOutlined
} from '@ant-design/icons-vue'
import { getInventoryPage, getStatistics, confirmInventory, archiveInventory, voidInventory, exportInventory } from '@/api/propertyInventory'
import InventoryEditor from './InventoryEditor.vue'

// ========== 数据定义 ==========
const loading = ref(false)
const inventoryList = ref([])
const statistics = ref({
  draft: 0,
  confirmed: 0,
  archived: 0,
  voided: 0,
  total: 0
})

// 搜索表单
const searchForm = reactive({
  type: null,
  caseNo: '',
  status: null
})

// 分页配置
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

// 表���列定义
const columns = [
  { title: '#', key: 'index', width: 60 },
  { title: '清单编号', dataIndex: 'inventoryNo', key: 'inventoryNo', width: 180 },
  { title: '清单类型', dataIndex: 'type', key: 'type', width: 120 },
  { title: '案件编号', dataIndex: 'caseNo', key: 'caseNo', width: 150 },
  { title: '当事人', dataIndex: 'partyName', key: 'partyName', width: 120 },
  { title: '财物数量', dataIndex: 'itemCount', key: 'itemCount', width: 100 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 280 }
]

// 模态框控制
const modalVisible = ref(false)
const isEdit = ref(false)
const isView = ref(false)
const currentInventory = ref(null)

// ========== 方法定义 ==========

// 初始化加载
onMounted(() => {
  loadInventories()
  loadStatistics()
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    statistics.value = await getStatistics()
  } catch (error) {
    message.error('加载统计失败')
  }
}

// 加载清单列表
const loadInventories = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const result = await getInventoryPage(params)
    inventoryList.value = result.records
    pagination.total = result.total
  } catch (error) {
    message.error('加载清单失败')
  } finally {
    loading.value = false
  }
}

// 刷新统计
const refreshStatistics = () => {
  loadStatistics()
  message.success('统计已刷新')
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadInventories()
}

// 重置搜索
const resetSearch = () => {
  searchForm.type = null
  searchForm.caseNo = ''
  searchForm.status = null
  pagination.current = 1
  loadInventories()
}

// 表格分页/排序变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadInventories()
}

// 新建清单
const handleCreate = () => {
  currentInventory.value = null
  isEdit.value = false
  isView.value = false
  modalVisible.value = true
}

// 查看清单
const handleView = (record) => {
  currentInventory.value = record
  isEdit.value = false
  isView.value = true
  modalVisible.value = true
}

// 编辑清单
const handleEdit = (record) => {
  currentInventory.value = record
  isEdit.value = true
  isView.value = false
  modalVisible.value = true
}

// 关闭模态框
const handleClose = () => {
  modalVisible.value = false
  currentInventory.value = null
  loadInventories() // 刷新列表
}

// 保存成功
const handleSaveSuccess = () => {
  modalVisible.value = false
  loadInventories()
  message.success('保存成功')
}

// 确认清单
const handleConfirm = async (record) => {
  try {
    await confirmInventory(record.id)
    message.success('确认成功')
    loadInventories()
  } catch (error) {
    message.error('确认失败')
  }
}

// 归档清单
const handleArchive = async (record) => {
  try {
    await archiveInventory(record.id)
    message.success('归档成功')
    loadInventories()
  } catch (error) {
    message.error('归档失败')
  }
}

// 作废清单
const handleVoid = async (record) => {
  try {
    await voidInventory(record.id)
    message.success('作废成功')
    loadInventories()
  } catch (error) {
    message.error('作废失败')
  }
}

// 导出清单
const handleExport = async (record) => {
  try {
    const result = await exportInventory(record.id)
    // 将数据转换为可打印的格式
    const printData = formatPrintData(result.data)
    localStorage.setItem('printData', JSON.stringify(printData))
    // 跳转到打印页面（需要创建打印组件）
    // window.open('/print', '_blank')
    message.success('导出成功，可前往打印')
  } catch (error) {
    message.error('导出失败')
  }
}

// 格式化打印数据
const formatPrintData = (inventory) => {
  const templateType = inventory.type
  let title = ''
  switch (templateType) {
    case 1: title = '查封(扣押、冻结)财产清单'; break
    case 2: title = '证照(财物)保管清单'; break
    case 3: title = '刑事涉案财物处置清单'; break
  }
  
  return {
    title,
    type: templateType,
    caseNo: inventory.caseNo,
    caseType: inventory.caseType,
    partyName: inventory.partyName,
    rightHolder: inventory.rightHolder,
    caseCause: inventory.caseCause,
    status: inventory.status,
    createTime: inventory.createTime,
    items: inventory.items || []
  }
}

// ========== 辅助方法 ==========

// 获取清单类型名称
const getTypeName = (type) => {
  switch (type) {
    case 1: return '查封扣押'
    case 2: return '保管清单'
    case 3: return '处置清单'
    default: return '未知'
  }
}

// 获取清单类型颜色
const getTypeColor = (type) => {
  switch (type) {
    case 1: return 'blue'
    case 2: return 'green'
    case 3: return 'red'
    default: return 'default'
  }
}

// 获取状态名称
const getStatusName = (status) => {
  switch (status) {
    case 0: return '草稿'
    case 1: return '已确认'
    case 2: return '已归档'
    case 3: return '已作废'
    default: return '未知'
  }
}

// 获取状态颜色
const getStatusColor = (status) => {
  switch (status) {
    case 0: return 'default'
    case 1: return 'success'
    case 2: return 'processing'
    case 3: return 'error'
    default: return 'default'
  }
}
</script>

<style scoped>
.inventory-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.statistics-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  padding: 10px;
}

.stat-card .ant-statistic-title {
  font-size: 14px;
  color: #666;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  background: #fff;
}
</style>
