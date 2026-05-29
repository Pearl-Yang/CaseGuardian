<template>
  <div class="card-config-admin">
    <!-- 头部操作栏 -->
    <el-card shadow="never" class="header-card">
      <div class="header-actions">
        <div class="left">
          <h2 class="page-title">案卡配置管理</h2>
          <el-tag type="info" class="subtitle">共 {{ totalConfigs }} 项配置</el-tag>
        </div>
        <div class="right">
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增配置
          </el-button>
          <el-button @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>
            导出配置
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 筛选搜索 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filterForm" class="demo-form-inline">
        <el-form-item label="案卡编码">
          <el-input v-model="filterForm.cardCode" placeholder="请输入编码" clearable />
        </el-form-item>
        <el-form-item label="案卡名称">
          <el-input v-model="filterForm.cardName" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.cardType" placeholder="请选择分类" clearable>
            <el-option label="基础信息" value="基础信息" />
            <el-option label="当事人信息" value="当事人信息" />
            <el-option label="犯罪事实" value="犯罪事实" />
            <el-option label="证据部分" value="证据部分" />
            <el-option label="强制措施" value="强制措施" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.isActive" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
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

    <!-- 配置列表 -->
    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="configList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="cardCode" label="编码" width="120" />
        <el-table-column prop="cardName" label="名称" width="150" />
        <el-table-column prop="cardType" label="分类" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.cardType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="extractionSource" label="提取来源" min-width="200" />
        <el-table-column prop="dataType" label="数据类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getDataTypeTagType(row.dataType)" size="small">
              {{ row.dataType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mappingStrategy" label="策略" width="100">
          <template #default="{ row }">
            <el-tag :type="getStrategyTagType(row.mappingStrategy)" size="small">
              {{ getStrategyLabel(row.mappingStrategy) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" align="center" />
        <el-table-column prop="isRequired" label="必填" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isRequired ? 'success' : 'info'" size="small">
              {{ row.isRequired ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isActive" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button size="small" type="warning" link @click="handleTest(row)">
              测试
            </el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalConfigs"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :before-close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="案卡编码" prop="cardCode">
              <el-input v-model="formData.cardCode" placeholder="如: basic_001" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="案卡名称" prop="cardName">
              <el-input v-model="formData.cardName" placeholder="请输入案卡名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="cardType">
              <el-select v-model="formData.cardType" placeholder="请选择分类" style="width: 100%">
                <el-option label="基础信息" value="基础信息" />
                <el-option label="当事人信息" value="当事人信息" />
                <el-option label="犯罪事实" value="犯罪事实" />
                <el-option label="证据部分" value="证据部分" />
                <el-option label="强制措施" value="强制措施" />
                <el-option label="量刑建议" value="量刑建议" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据类型" prop="dataType">
              <el-select v-model="formData.dataType" placeholder="请选择类型" style="width: 100%">
                <el-option label="字符串" value="string" />
                <el-option label="数值" value="number" />
                <el-option label="日期" value="date" />
                <el-option label="枚举" value="enum" />
                <el-option label="布尔" value="boolean" />
                <el-option label="JSON" value="json" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="提取来源" prop="extractionSource">
          <el-input
            v-model="formData.extractionSource"
            placeholder="如: 起诉书.当事人.姓名"
            type="textarea"
            :rows="2"
          />
          <div class="form-tip">格式：文书类型.章节.字段，用于映射提取路径</div>
        </el-form-item>

        <el-form-item label="提取规则" prop="extractionRule">
          <el-input
            v-model="formData.extractionRule"
            placeholder="正则表达式或JSON规则"
            type="textarea"
            :rows="3"
          />
          <div class="form-tip">
            正则示例：\d{4}年\d{1,2}月\d{1,2}日<br>
            JSON示例：{"pattern": "...", "position": "title"}
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="映射策略" prop="mappingStrategy">
              <el-select v-model="formData.mappingStrategy" placeholder="请选择策略" style="width: 100%">
                <el-option label="直接提取" value="direct" />
                <el-option label="转换提取" value="transform" />
                <el-option label="推理提取" value="inference" />
                <el-option label="复合提取" value="composite" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-input-number v-model="formData.priority" :min="1" :max="100" />
              <div class="form-tip">数字越小优先级越高</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最大长度" prop="maxLength">
              <el-input-number v-model="formData.maxLength" :min="1" :max="1000" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="值域限制" prop="valueRange">
              <el-input
                v-model="valueRangeInput"
                placeholder="JSON数组，如：[\"男\",\"女\"]"
                type="textarea"
                :rows="2"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="转换规则" prop="transformRule">
              <el-input
                v-model="formData.transformRule"
                placeholder="JSON映射，如：{\"男\":\"male\",\"女\":\"female\"}"
                type="textarea"
                :rows="2"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联字典" prop="referenceTable">
              <el-input v-model="formData.referenceTable" placeholder="字典表名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="必填项">
              <el-switch v-model="formData.isRequired" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="启用状态">
              <el-switch v-model="formData.isActive" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="冲突策略" prop="conflictStrategy">
              <el-select v-model="formData.conflictStrategy" style="width: 100%">
                <el-option label="取最新" value="latest" />
                <el-option label="取最高置信度" value="highest_confidence" />
                <el-option label="人工审核" value="manual_review" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="可选"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 测试弹窗 -->
    <el-dialog v-model="testDialogVisible" title="提取测试" width="700px">
      <div class="test-section">
        <div class="test-input">
          <label>测试文本：</label>
          <el-input
            v-model="testText"
            type="textarea"
            :rows="6"
            placeholder="请输入测试法律文书片段"
          />
        </div>
        <div class="test-result">
          <label>提取结果：</label>
          <div v-if="testing" class="loading-state">
            <el-icon class="is-loading"><Loading /></el-icon>
            测试中...
          </div>
          <div v-else-if="testResult" class="result-box">
            <div class="result-item">
              <span class="label">提取值：</span>
              <el-tag type="success">{{ testResult.value }}</el-tag>
            </div>
            <div class="result-item">
              <span class="label">置信度：</span>
              <el-progress
                :percentage="Math.round(testResult.confidence * 100)"
                :color="getConfidenceColor(testResult.confidence)"
              />
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="testDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="runTest">开始测试</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Download, Search, Loading } from '@element-plus/icons-vue'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const configList = ref([])
const totalConfigs = ref(0)
const dialogVisible = ref(false)
const testDialogVisible = ref(false)
const dialogTitle = ref('新增配置')
const isEdit = ref(false)
const formRef = ref(null)

// 筛选表单
const filterForm = reactive({
  cardCode: '',
  cardName: '',
  cardType: '',
  isActive: null
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 20
})

// 表单数据
const formData = reactive({
  id: null,
  cardCode: '',
  cardName: '',
  cardType: '',
  extractionSource: '',
  extractionRule: '',
  dataType: 'string',
  maxLength: 200,
  isRequired: false,
  valueRange: '',
  referenceTable: '',
  mappingStrategy: 'direct',
  transformRule: '',
  priority: 10,
  conflictStrategy: 'manual_review',
  isActive: true,
  remark: ''
})

// 值域输入（临时）
const valueRangeInput = ref('')

// 测试
const testText = ref('')
const testResult = ref(null)
const testing = ref(false)

// 计算属性
const formRules = computed(() => ({
  cardCode: [{ required: true, message: '请输入案卡编码', trigger: 'blur' }],
  cardName: [{ required: true, message: '请输入案卡名称', trigger: 'blur' }],
  cardType: [{ required: true, message: '请选择分类', trigger: 'change' }],
  dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }],
  mappingStrategy: [{ required: true, message: '请选择映射策略', trigger: 'change' }],
  extractionSource: [{ required: true, message: '请输入提取来源', trigger: 'blur' }]
}))

// 生命周期
onMounted(() => {
  loadConfigList()
})

// 加载配置列表
const loadConfigList = async () => {
  loading.value = true
  try {
    // TODO: 真实API
    // const response = await axios.get('/api/admin/card-config/list', {
    //   params: { ...filterForm, ...pagination }
    // })

    // 模拟数据
    setTimeout(() => {
      configList.value = [
        {
          id: 1,
          cardCode: 'basic_001',
          cardName: '案件名称',
          cardType: '基础信息',
          extractionSource: '起诉书.标题.案件名称',
          dataType: 'string',
          mappingStrategy: 'direct',
          priority: 1,
          isRequired: true,
          isActive: true
        },
        {
          id: 2,
          cardCode: 'person_001',
          cardName: '犯罪嫌疑人姓名',
          cardType: '当事人信息',
          extractionSource: '起诉书.当事人.姓名',
          dataType: 'string',
          mappingStrategy: 'direct',
          priority: 2,
          isRequired: true,
          isActive: true
        },
        {
          id: 3,
          cardCode: 'person_002',
          cardName: '性别',
          cardType: '当事人信息',
          extractionSource: '起诉书.当事人.性别',
          dataType: 'enum',
          mappingStrategy: 'transform',
          priority: 3,
          isRequired: true,
          isActive: true
        }
      ]
      totalConfigs.value = 178 // 实际应从API获取
      loading.value = false
    }, 500)

  } catch (error) {
    ElMessage.error('加载失败：' + error.message)
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadConfigList()
}

// 重置
const handleReset = () => {
  Object.assign(filterForm, {
    cardCode: '',
    cardName: '',
    cardType: '',
    isActive: null
  })
  handleSearch()
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  loadConfigList()
}

const handlePageChange = (val) => {
  pagination.page = val
  loadConfigList()
}

// 创建
const handleCreate = () => {
  resetForm()
  dialogTitle.value = '新增配置'
  isEdit.value = false
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  resetForm()
  dialogTitle.value = '编辑配置'
  isEdit.value = true
  Object.assign(formData, row)
  valueRangeInput.value = row.valueRange || ''
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除配置【${row.cardName}】吗？`,
    '警告',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // await axios.delete(`/api/admin/card-config/${row.id}`)
      ElMessage.success('删除成功')
      loadConfigList()
    } catch (error) {
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {})
}

// 状态变更
const handleStatusChange = (row) => {
  // TODO: 调用更新API
  ElMessage.success(`${row.cardName} 状态已${row.isActive ? '启用' : '禁用'}`)
}

// 测试
const handleTest = (row) => {
  testText.value = ''
  testResult.value = null
  testDialogVisible.value = true
}

const runTest = async () => {
  if (!testText.value.trim()) {
    ElMessage.warning('请输入测试文本')
    return
  }

  testing.value = true
  try {
    // TODO: 调用测试API
    // const response = await axios.post('/api/admin/card-config/test', {
    //   cardCode: formData.cardCode,
    //   text: testText.value
    // })

    // 模拟结果
    setTimeout(() => {
      testResult.value = {
        value: '测试提取值',
        confidence: 0.92
      }
      testing.value = false
      ElMessage.success('测试完成')
    }, 1000)

  } catch (error) {
    ElMessage.error('测试失败：' + error.message)
    testing.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      // 处理valueRange
      if (valueRangeInput.value) {
        try {
          formData.valueRange = JSON.stringify(JSON.parse(valueRangeInput.value))
        } catch (e) {
          ElMessage.error('值域格式不正确，请��用JSON数组')
          return
        }
      }

      // TODO: 保存到后端
      // if (isEdit.value) {
      //   await axios.put(`/api/admin/card-config/${formData.id}`, formData)
      // } else {
      //   await axios.post('/api/admin/card-config', formData)
      // }

      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadConfigList()

    } catch (error) {
      ElMessage.error('保存失败：' + error.message)
    }
  })
}

// 刷新
const handleRefresh = () => {
  loadConfigList()
}

// 导出
const handleExport = () => {
  ElMessage.success('正在导出配置...')
  // TODO: 导出为JSON/Excel
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: null,
    cardCode: '',
    cardName: '',
    cardType: '',
    extractionSource: '',
    extractionRule: '',
    dataType: 'string',
    maxLength: 200,
    isRequired: false,
    valueRange: '',
    referenceTable: '',
    mappingStrategy: 'direct',
    transformRule: '',
    priority: 10,
    conflictStrategy: 'manual_review',
    isActive: true,
    remark: ''
  })
  valueRangeInput.value = ''
  formRef.value?.resetFields()
}

// 关闭弹窗
const handleDialogClose = (done) => {
  ElMessageBox.confirm('确认关闭？未保存的数据将丢失。')
    .then(() => {
      done()
    })
    .catch(() => {})
}

// 辅助方法
const getDataTypeTagType = (type) => {
  const types = {
    string: 'info',
    number: 'warning',
    date: 'success',
    enum: 'danger',
    boolean: ''
  }
  return types[type] || 'info'
}

const getStrategyTagType = (strategy) => {
  const strategies = {
    direct: 'success',
    transform: 'warning',
    inference: 'danger',
    composite: 'info'
  }
  return strategies[strategy] || 'info'
}

const getStrategyLabel = (strategy) => {
  const labels = {
    direct: '直接',
    transform: '转换',
    inference: '推理',
    composite: '复合'
  }
  return labels[strategy] || strategy
}

const getConfidenceColor = (confidence) => {
  if (confidence >= 0.9) return '#67C23A'
  if (confidence >= 0.7) return '#E6A23C'
  return '#F56C6C'
}
</script>

<style scoped lang="scss">
.card-config-admin {
  .header-card {
    margin-bottom: 20px;

    .header-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .left {
        display: flex;
        align-items: center;
        gap: 12px;

        .page-title {
          font-size: 24px;
          font-weight: 600;
          color: #333;
          margin: 0;
        }
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .form-tip {
    font-size: 12px;
    color: #999;
    margin-top: 4px;
    line-height: 1.4;
  }

  .test-section {
    .test-input, .test-result {
      margin-bottom: 20px;

      label {
        display: block;
        font-weight: bold;
        margin-bottom: 8px;
        color: #333;
      }
    }

    .loading-state {
      display: flex;
      align-items: center;
      gap: 10px;
      color: #409eff;
      font-size: 14px;
    }

    .result-box {
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;

      .result-item {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;

        .label {
          font-weight: bold;
          min-width: 80px;
          color: #666;
        }
      }
    }
  }
}
</style>
