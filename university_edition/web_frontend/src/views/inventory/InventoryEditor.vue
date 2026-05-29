<template>
  <div class="inventory-editor">
    <!-- 模板选择 -->
    <div class="template-selector" v-if="!isEditMode">
      <a-divider orientation="left">选择清单模板</a-divider>
      <a-radio-group v-model:value="inventoryType" button-style="solid" @change="handleTypeChange">
        <a-radio-button :value="1">查封扣押财产清单</a-radio-button>
        <a-radio-button :value="2">证照保管清单</a-radio-button>
        <a-radio-button :value="3">刑事涉案财物处置清单</a-radio-button>
      </a-radio-group>
    </div>

    <!-- 基本信息 -->
    <a-divider orientation="left">基本信息</a-divider>
    <a-form
      ref="formRef"
      :model="formData"
      :label-col="{ span: 4 }"
      :wrapper-col="{ span: 20 }"
    >
      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="清单编号" name="inventoryNo">
            <a-input v-model:value="formData.inventoryNo" placeholder="自动生成" disabled />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="案件编号" name="caseNo" :rules="[{ required: true, message: '请输入案件编号' }]">
            <a-input v-model:value="formData.caseNo" placeholder="如：(2024)沪民初1234号" />
          </a-form-item>
        </a-col>
      </a-row>

      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="案件类型" name="caseType">
            <a-select v-model:value="formData.caseType" placeholder="请选择">
              <a-select-option value="民事">民事</a-select-option>
              <a-select-option value="刑事">刑事</a-select-option>
              <a-select-option value="行政">行政</a-select-option>
              <a-select-option value="执行">执行</a-select-option>
            </a-select>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="案由" name="caseCause">
            <a-input v-model:value="formData.caseCause" placeholder="请输入案由" />
          </a-form-item>
        </a-col>
      </a-row>

      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="当事人" name="partyName">
            <a-input v-model:value="formData.partyName" placeholder="被告人/当事人/持有人" />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="权利人" name="rightHolder">
            <a-input v-model:value="formData.rightHolder" placeholder="权利人/被害人" />
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>

    <!-- AI智能填写区域 -->
    <a-divider orientation="left">
      财物明细
      <a-space style="margin-left: 20px">
        <a-button type="primary" size="small" @click="showAISmartFill = true" v-if="!readonly">
          <template #icon><RobotOutlined /></template>
          AI智能识别
        </a-button>
        <a-button size="small" @click="handleAddRow" v-if="!readonly">
          <template #icon><PlusOutlined /></template>
          添加行
        </a-button>
        <a-button size="small" @click="handleBatchAddRow(5)" v-if="!readonly">
          <template #icon><PlusSquareOutlined /></template>
          批量添加5行
        </a-button>
      </a-space>
    </a-divider>

    <!-- 财物明细表格 -->
    <div class="items-table">
      <table class="property-table">
        <thead>
          <tr>
            <th style="width: 50px">#</th>
            <th>财物名称</th>
            <th>规格型号/特征</th>
            <th style="width: 100px">数量/数额</th>
            <th style="width: 60px">单位</th>
            <th>权属人</th>
            <th>取得方式</th>
            <th>唯一识别码</th>
            <th>备注</th>
            <th v-if="!readonly" style="width: 60px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in items" :key="item._tempId || index">
            <td class="text-center">{{ index + 1 }}</td>
            <td>
              <a-input
                v-model:value="item.propertyName"
                placeholder="财物名称"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-input
                v-model:value="item.specification"
                placeholder="规格/型号/特征"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-input
                v-model:value="item.quantity"
                placeholder="数量"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-input
                v-model:value="item.unit"
                placeholder="单位"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-input
                v-model:value="item.owner"
                placeholder="权属人"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-select
                v-model:value="item.acquireMethod"
                placeholder="取得方式"
                :disabled="readonly"
                size="small"
                style="width: 100%"
                allowClear
              >
                <a-select-option value="查封">查封</a-select-option>
                <a-select-option value="扣押">扣押</a-select-option>
                <a-select-option value="冻结">冻结</a-select-option>
                <a-select-option value="追缴">追缴</a-select-option>
                <a-select-option value="提交">提交</a-select-option>
                <a-select-option value="代管">代管</a-select-option>
              </a-select>
            </td>
            <td>
              <a-input
                v-model:value="item.identifier"
                placeholder="SN/IMEI/证号"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td>
              <a-input
                v-model:value="item.statusRemark"
                placeholder="备注"
                :disabled="readonly"
                size="small"
              />
            </td>
            <td v-if="!readonly">
              <a-popconfirm title="确定删除此行？" @confirm="handleDeleteRow(index)">
                <a style="color: #f5222d;">删除</a>
              </a-popconfirm>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 备注信息 -->
    <a-divider orientation="left">备注说明</a-divider>
    <a-textarea
      v-model:value="formData.remark"
      placeholder="请输入备注信息..."
      :rows="3"
      :disabled="readonly"
    />

    <!-- 操作按钮 -->
    <div class="form-actions" v-if="!readonly">
      <a-space>
        <a-button @click="handleValidate">数据校验</a-button>
        <a-button type="primary" @click="handleSave" :loading="saving">
          保存清单
        </a-button>
      </a-space>
    </div>

    <!-- AI智能识别弹窗 -->
    <a-modal
      v-model:visible="showAISmartFill"
      title="AI智能识别"
      width="800px"
      @ok="handleAIRecognize"
      @cancel="aiDocument = ''"
    >
      <a-space direction="vertical" style="width: 100%">
        <a-alert
          message="智能识别说明"
          description="粘贴案件文档内容，AI将自动识别其中的财物信息（手机IMEI、车辆VIN码、银行卡号、身份证号、金额等），并填充到清单中。"
          type="info"
          show-icon
        />
        
        <a-textarea
          v-model:value="aiDocument"
          placeholder="请粘贴案件文档内容..."
          :rows="10"
        />
        
        <a-form layout="inline">
          <a-form-item label="案件类型">
            <a-select v-model:value="aiCaseType" placeholder="请选择" style="width: 150px">
              <a-select-option value="民事">民事</a-select-option>
              <a-select-option value="刑事">刑事</a-select-option>
              <a-select-option value="行政">行政</a-select-option>
            </a-select>
          </a-form-item>
        </a-form>

        <!-- 识别结果预览 -->
        <div v-if="aiRecognizedItems.length > 0">
          <a-divider>识别结果预览</a-divider>
          <p style="color: #52c41a;">识别到 {{ aiRecognizedItems.length }} 件财物：</p>
          <ul>
            <li v-for="(item, index) in aiRecognizedItems" :key="index">
              <strong>{{ item.propertyName }}</strong> - {{ item.identifier || '无识别码' }}
              <span v-if="item.quantity"> - {{ item.quantity }}{{ item.unit }}</span>
            </li>
          </ul>
        </div>
      </a-space>

      <template #footer>
        <a-space>
          <a-button @click="aiDocument = ''; aiRecognizedItems = []">清空</a-button>
          <a-button @click="handlePreviewRecognize" :disabled="!aiDocument">预览识别</a-button>
          <a-button type="primary" @click="handleAIRecognize" :loading="aiLoading">
            开始识别并填充
          </a-button>
        </a-space>
      </template>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { message } from 'ant-design-vue'
import {
  PlusOutlined,
  PlusSquareOutlined,
  RobotOutlined
} from '@ant-design/icons-vue'
import {
  saveInventory,
  getInventoryById,
  addBlankItems,
  smartRecognize,
  smartComplete,
  validateInventory
} from '@/api/propertyInventory'

const props = defineProps({
  inventory: {
    type: Object,
    default: null
  },
  readonly: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close', 'save'])

// ========== 数据定义 ==========

// 表单数据
const formRef = ref(null)
const formData = reactive({
  id: null,
  inventoryNo: '',
  type: 1,
  caseNo: '',
  caseType: '民事',
  partyName: '',
  rightHolder: '',
  caseCause: '',
  remark: ''
})

// 清单类型
const inventoryType = ref(1)
const isEditMode = computed(() => props.inventory && props.inventory.id)

// 财物明细
const items = ref([])

// 保存状态
const saving = ref(false)

// AI智能识别
const showAISmartFill = ref(false)
const aiDocument = ref('')
const aiCaseType = ref('民事')
const aiLoading = ref(false)
const aiRecognizedItems = ref([])

// ========== 监听器 ==========

// 初始化数据
watch(() => props.inventory, (newVal) => {
  if (newVal && newVal.id) {
    // 编辑模式：加载完整数据
    loadInventoryData(newVal.id)
  } else {
    // 新建模式：初始化空白数据
    initEmptyData()
  }
}, { immediate: true })

// ========== 方法定义 ==========

// 初始化空白数据
const initEmptyData = () => {
  formData.id = null
  formData.inventoryNo = '保存后自动生成'
  formData.type = inventoryType.value
  formData.caseNo = ''
  formData.caseType = '民事'
  formData.partyName = ''
  formData.rightHolder = ''
  formData.caseCause = ''
  formData.remark = ''
  
  // 初始化5条空白行
  items.value = Array.from({ length: 5 }, () => createEmptyItem())
}

// 加载清单数据
const loadInventoryData = async (id) => {
  try {
    const data = await getInventoryById(id)
    Object.assign(formData, data)
    inventoryType.value = data.type
    items.value = data.items || []
  } catch (error) {
    message.error('加载清单数据失败')
  }
}

// 创建空白行
const createEmptyItem = () => ({
  _tempId: Date.now() + Math.random(),
  inventoryId: formData.id,
  propertyName: '',
  specification: '',
  quantity: '',
  unit: '',
  owner: '',
  acquireMethod: '',
  identifier: '',
  statusRemark: ''
})

// 类型变更
const handleTypeChange = () => {
  formData.type = inventoryType.value
  // 清空明细，重新开始
  items.value = Array.from({ length: 5 }, () => createEmptyItem())
}

// 添加行
const handleAddRow = async () => {
  if (formData.id) {
    // 已有清单，调用API添加
    try {
      const newItems = await addBlankItems(formData.id, 1)
      items.value.push(...newItems)
    } catch (error) {
      items.value.push(createEmptyItem())
    }
  } else {
    items.value.push(createEmptyItem())
  }
}

// 批量添加行
const handleBatchAddRow = async (count) => {
  for (let i = 0; i < count; i++) {
    items.value.push(createEmptyItem())
  }
}

// 删除行
const handleDeleteRow = (index) => {
  items.value.splice(index, 1)
}

// AI预览识别
const handlePreviewRecognize = async () => {
  if (!aiDocument.value.trim()) {
    message.warning('请输入案件文档内容')
    return
  }
  
  aiLoading.value = true
  try {
    const result = await smartRecognize({
      document: aiDocument.value,
      caseType: aiCaseType.value
    })
    aiRecognizedItems.value = result.data || []
    message.success('预览识别完成')
  } catch (error) {
    message.error('识别失败')
    aiRecognizedItems.value = []
  } finally {
    aiLoading.value = false
  }
}

// AI识别并填充
const handleAIRecognize = async () => {
  if (!aiDocument.value.trim()) {
    message.warning('请输入案件文档内容')
    return
  }
  
  aiLoading.value = true
  try {
    const result = await smartRecognize({
      document: aiDocument.value,
      caseType: aiCaseType.value
    })
    
    const recognizedItems = result.data || []
    
    if (recognizedItems.length === 0) {
      message.warning('未识别到财物信息，请检查文档内容')
      return
    }
    
    // 智能补全
    const completedItems = await smartComplete(recognizedItems, inventoryType.value, aiCaseType.value)
    
    // 合并到当前列表（替换空行或追加）
    let emptyIndex = items.value.findIndex(item => !item.propertyName)
    if (emptyIndex === -1) emptyIndex = items.value.length
    
    completedItems.forEach((newItem, idx) => {
      const targetIndex = emptyIndex + idx
      if (targetIndex < items.value.length) {
        // 替换空行
        Object.assign(items.value[targetIndex], newItem)
      } else {
        // 追加新行
        items.value.push({ ...createEmptyItem(), ...newItem })
      }
    })
    
    message.success(`成功识别并填充 ${recognizedItems.length} 件财物`)
    showAISmartFill.value = false
    aiDocument.value = ''
    aiRecognizedItems.value = []
  } catch (error) {
    message.error('识别失败，请重试')
  } finally {
    aiLoading.value = false
  }
}

// 数据校验
const handleValidate = async () => {
  try {
    const result = await validateInventory(items.value, inventoryType.value)
    
    if (result.valid) {
      message.success('数据校验通过！')
    } else {
      const errors = result.errors || []
      const warnings = result.warnings || []
      
      if (errors.length > 0) {
        message.error(`存在 ${errors.length} 个错误：\n${errors.join('\n')}`)
      } else if (warnings.length > 0) {
        message.warning(`存在 ${warnings.length} 个警告：\n${warnings.join('\n')}`)
      }
    }
  } catch (error) {
    message.error('校验失败')
  }
}

// 保存清单
const handleSave = async () => {
  saving.value = true
  
  try {
    // 过滤空行
    const validItems = items.value.filter(item => item.propertyName && item.propertyName.trim())
    
    const data = {
      ...formData,
      type: inventoryType.value,
      items: validItems
    }
    
    await saveInventory(data)
    message.success('保存成功')
    emit('save')
  } catch (error) {
    message.error('保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.inventory-editor {
  padding: 20px;
}

.template-selector {
  margin-bottom: 20px;
}

.items-table {
  margin-bottom: 20px;
  overflow-x: auto;
}

.property-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.property-table th,
.property-table td {
  border: 1px solid #d9d9d9;
  padding: 8px;
  text-align: left;
}

.property-table th {
  background: #fafafa;
  font-weight: 600;
  text-align: center;
}

.property-table td .ant-input,
.property-table td .ant-select {
  border: none;
  padding: 0;
}

.property-table td .ant-input:focus,
.property-table td .ant-select:focus {
  border: 1px solid #1890ff;
  box-shadow: none;
}

.text-center {
  text-align: center;
}

.form-actions {
  margin-top: 20px;
  text-align: right;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
</style>
