<template>
  <div class="print-page">
    <!-- 顶部操作栏 -->
    <div class="action-bar no-print">
      <a-space>
        <a-button type="primary" @click="handlePrint">
          <template #icon><PrinterOutlined /></template>
          打印清单
        </a-button>
        <a-button @click="handleExportPDF">
          <template #icon><FilePdfOutlined /></template>
          导出PDF
        </a-button>
        <a-button @click="handleBack">
          <template #icon><ArrowLeftOutlined /></template>
          返回列表
        </a-button>
      </a-space>
    </div>

    <!-- 打印内容区域 -->
    <div class="print-container" ref="printContainer">
      <div class="print-content">
        <h1 class="print-title">{{ inventoryData.templateTitle }}</h1>

        <!-- 头部信息区 -->
        <div class="header-info">
          <div class="info-row">
            <span class="label">案号：</span>
            <span class="value">{{ inventoryData.caseNo }}</span>
          </div>
          <div class="info-row" v-if="inventoryData.caseType">
            <span class="label">案件类型：</span>
            <span class="value">{{ inventoryData.caseType }}</span>
          </div>
          <div class="info-row" v-if="inventoryData.partyName">
            <span class="label">当事人：</span>
            <span class="value">{{ inventoryData.partyName }}</span>
          </div>
        </div>

        <!-- 表格区域 -->
        <table class="inventory-table">
          <thead>
            <tr>
              <th v-for="col in columns" :key="col" :style="{ width: columnWidths[col] }">
                {{ col }}
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in inventoryData.items" :key="index">
              <td class="text-center">{{ index + 1 }}</td>
              <td>{{ item.propertyName }}</td>
              <td>{{ item.specification }}</td>
              <td class="text-center">{{ item.quantity }}</td>
              <td class="text-center">{{ item.unit }}</td>
              <td>{{ item.owner }}</td>
              <td>{{ item.acquireMethod }}</td>
              <td>{{ item.identifier }}</td>
              <td>{{ item.statusRemark }}</td>
            </tr>
          </tbody>
        </table>

        <!-- 签名区 -->
        <div class="signature-section">
          <div class="signature-box">
            <div class="sign-label">当事人确认栏</div>
            <div class="sign-content">
              <p>被查封/扣押/冻结人/权利人（签名/捺印/盖章）：__________</p>
              <p>在场人员（签名）：__________</p>
              <p>日期：______年____月____日</p>
            </div>
          </div>
          <div class="signature-box">
            <div class="sign-label">法院执行栏</div>
            <div class="sign-content">
              <p>执行人员（签名）：__________</p>
              <p>书记员（签名）：__________</p>
              <p>日期：______年____月____日</p>
            </div>
          </div>
        </div>

        <!-- 备注区 -->
        <div class="remark-section">
          <p class="remark-label">备注：</p>
          <p class="remark-content">
            本清单一式两份，一份交当事人，一份随裁定书存卷；不动产/车辆等需同步附权属证明复印件。
          </p>
        </div>

        <!-- 底部信息 -->
        <div class="footer-info">
          <div class="print-time">打印时间：{{ printTime }}</div>
          <div class="page-number">第 1 页</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getInventoryById } from '@/api/propertyInventory'
import { PrinterOutlined, FilePdfOutlined, ArrowLeftOutlined } from '@ant-design/icons-vue'

const route = useRoute()
const router = useRouter()
const printContainer = ref(null)
const printTime = computed(() => {
  const now = new Date()
  return now.toLocaleString('zh-CN')
})

// 清单数据
const inventoryData = ref({
  templateTitle: '',
  caseNo: '',
  caseType: '',
  partyName: '',
  rightHolder: '',
  caseCause: '',
  items: []
})

// 表格列定义
const columns = computed(() => {
  const type = inventoryData.value.templateType
  if (type === 2) {
    return ['编号', '证照/财物名称', '证件号码/唯一识别码', '数量/数额', '单位', '保管状态', '取得时间', '备注']
  } else if (type === 3) {
    return ['编号', '财物名称', '规格/特征', '数量/数额', '单位', '权属性质', '处置状态', '处置依据', '处置结果', '备注']
  } else {
    return ['编号', '财物名称', '规格型号/特征', '数量/数额', '单位', '权属人', '取得方式', '唯一识别码', '备注']
  }
})

// 列宽设置
const columnWidths = computed(() => {
  const type = inventoryData.value.templateType
  if (type === 2) {
    return {
      '编号': '50px',
      '证照/财物名称': '150px',
      '证件号码/唯一识别码': '150px',
      '数量/数额': '80px',
      '单位': '60px',
      '保管状态': '80px',
      '取得时间': '120px',
      '备注': '200px'
    }
  } else if (type === 3) {
    return {
      '编号': '50px',
      '财物名称': '120px',
      '规格/特征': '120px',
      '数量/数额': '80px',
      '单位': '60px',
      '权属性质': '80px',
      '处置状态': '80px',
      '处置依据': '120px',
      '处置结果': '150px',
      '备注': '150px'
    }
  } else {
    return {
      '编号': '50px',
      '财物名称': '120px',
      '规格型号/特征': '150px',
      '数量/数额': '80px',
      '单位': '60px',
      '权属人': '100px',
      '取得方式': '80px',
      '唯一识别码': '150px',
      '备注': '200px'
    }
  }
})

// 加载清单数据
onMounted(async () => {
  const id = route.query.id
  if (id) {
    try {
      const result = await getInventoryById(id)
      inventoryData.value = {
        templateTitle: result.data.templateTitle,
        templateType: result.data.templateType,
        caseNo: result.data.caseNo,
        caseType: result.data.caseType,
        partyName: result.data.partyName,
        rightHolder: result.data.rightHolder,
        caseCause: result.data.caseCause,
        items: result.data.items || []
      }
    } catch (error) {
      message.error('加载清单失败')
    }
  } else {
    message.warning('缺少清单ID参数')
  }
})

// 打印清单
const handlePrint = () => {
  window.print()
}

// 导出PDF（placeholder）
const handleExportPDF = () => {
  message.info('导出PDF功能需要配置html2pdf或jsPDF库，待实现')
}

// 返回列表
const handleBack = () => {
  router.push('/inventory')
}
</script>

<style scoped>
.print-container {
  padding: 40px;
  background: #fff;
}

.print-content {
  max-width: 1200px;
  margin: 0 auto;
}

.print-title {
  text-align: center;
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #333;
}

.header-info {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
  font-size: 14px;
}

.info-row .label {
  font-weight: bold;
}

.info-row .value {
  color: #333;
}

.inventory-table {
  width: 100%;
  border-collapse: collapse;
  border: 2px solid #333;
  margin-bottom: 30px;
}

.inventory-table th {
  border: 1px solid #333;
  padding: 10px 8px;
  background: #f0f0f0;
  font-weight: bold;
  text-align: center;
  font-size: 12px;
}

.inventory-table td {
  border: 1px solid #333;
  padding: 10px 8px;
  font-size: 12px;
  vertical-align: top;
}

.inventory-table .text-center {
  text-align: center;
}

.signature-section {
  display: flex;
  justify-content: space-between;
  margin: 40px 0 30px 0;
}

.signature-box {
  width: 48%;
  padding: 15px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.sign-label {
  font-weight: bold;
  margin-bottom: 10px;
  border-bottom: 1px solid #ccc;
  padding-bottom: 5px;
}

.sign-content p {
  margin: 10px 0;
  font-size: 14px;
}

.remark-section {
  margin: 20px 0;
  padding: 10px;
  background: #f9f9f9;
  border-left: 4px solid #1890ff;
}

.remark-label {
  font-weight: bold;
  display: inline;
}

.remark-content {
  display: inline;
  font-size: 14px;
  line-height: 1.6;
}

.footer-info {
  display: flex;
  justify-content: space-between;
  margin-top: 40px;
  font-size: 12px;
  color: #666;
  border-top: 1px solid #ccc;
  padding-top: 10px;
}

/* 打印样式 */
@media print {
  body {
    margin: 0;
    padding: 0;
  }
  
  .print-container {
    padding: 0;
  }
  
  .no-print {
    display: none !important;
  }
}
</style>
