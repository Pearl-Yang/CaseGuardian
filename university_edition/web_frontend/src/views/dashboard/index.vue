<template>
  <view class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <view class="stat-cards">
      <view class="stat-card" v-for="item in statCards" :key="item.id" @click="handleCardClick(item)">
        <view class="stat-icon" :style="{background: item.color}">
          <text class="iconfont">{{ item.icon }}</text>
        </view>
        <view class="stat-info">
          <text class="stat-value">{{ item.value }}</text>
          <text class="stat-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 趋势图表 -->
    <view class="chart-section">
      <view class="section-header">
        <text class="section-title">近30天案件趋势</text>
        <uni-data-select v-model="trendPeriod" :localdata="periodOptions" @change="onTrendPeriodChange"></uni-data-select>
      </view>
      <view class="chart-container">
        <canvas canvas-id="trendChart" id="trendChart" class="trend-chart" :style="{width: canvasWidth + 'px', height: canvasHeight + 'px'}"></canvas>
      </view>
    </view>

    <!-- 风险分布饼图 -->
    <view class="chart-section">
      <view class="section-header">
        <text class="section-title">风险等级分布</text>
      </view>
      <view class="chart-container">
        <canvas canvas-id="riskChart" id="riskChart" class="risk-chart" :style="{width: canvasWidth + 'px', height: canvasHeight + 'px'}"></canvas>
      </view>
    </view>

    <!-- 预警列表 -->
    <view class="warning-section">
      <view class="section-header">
        <text class="section-title">最新预警</text>
        <text class="more-btn" @click="goToWarningPage">更多</text>
      </view>
      <view class="warning-list">
        <view class="warning-item" v-for="warning in latestWarnings" :key="warning.id"
              @click="goToCaseDetail(warning.caseId)">
          <view class="warning-level" :class="'level-'+warning.level"></view>
          <view class="warning-content">
            <text class="warning-title">{{ warning.title }}</text>
            <text class="warning-time">{{ warning.time }}</text>
          </view>
          <view class="warning-status" :class="warning.status">{{ warning.statusText }}</view>
        </view>
      </view>
    </view>

    <!-- 流程节点监控 -->
    <view class="process-section">
      <view class="section-header">
        <text class="section-title">流程节点监控</text>
      </view>
      <view class="process-timeline">
        <view class="process-item" v-for="(node, index) in processNodes" :key="index"
              :class="{'active': node.status === 'normal', 'warning': node.status === 'warning', 'danger': node.status === 'danger'}">
          <view class="process-dot"></view>
          <view class="process-line" v-if="index < processNodes.length - 1"></view>
          <view class="process-info">
            <text class="process-name">{{ node.name }}</text>
            <text class="process-count">{{ node.count }}件</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// Canvas尺寸
const canvasWidth = ref(300)
const canvasHeight = ref(200)

// 统计数据
const statCards = ref([
  { id: 1, icon: '📊', label: '在办案件', value: '156', color: '#e3f2fd', type: 'processing' },
  { id: 2, icon: '⏰', label: '即将超期', value: '23', color: '#fff3e0', type: 'warning' },
  { id: 3, icon: '⚠️', label: '高风险', value: '8', color: '#ffebee', type: 'danger' },
  { id: 4, icon: '✅', label: '本月办结', value: '89', color: '#e8f5e9', type: 'completed' }
])

// 趋势图周期选择
const trendPeriod = ref('30')
const periodOptions = [
  { value: '7', text: '7天' },
  { value: '30', text: '30天' },
  { value: '90', text: '90天' }
]

// 风险分布数据
const riskData = ref([
  { name: '低风险', value: 120, color: '#67c23a' },
  { name: '中风险', value: 45, color: '#e6a23c' },
  { name: '高风险', value: 18, color: '#f56c6c' },
  { name: '已处置', value: 87, color: '#909399' }
])

// 最新预警列表
const latestWarnings = ref([
  {
    id: 1,
    caseId: '20260415-001',
    title: '案件办理期限即将超期（剩余2天）',
    time: '2026-04-14 10:30',
    level: 'high',
    status: 'pending',
    statusText: '待处理'
  },
  {
    id: 2,
    caseId: '20260414-023',
    title: '涉案财物管理异常（标签缺失）',
    time: '2026-04-14 09:15',
    level: 'medium',
    status: 'processing',
    statusText: '处理中'
  },
  {
    id: 3,
    caseId: '20260413-045',
    title: '文书格式不规范（引用法条错误）',
    time: '2026-04-13 16:20',
    level: 'low',
    status: 'completed',
    statusText: '已完成'
  }
])

// 流程节点监控
const processNodes = ref([
  { name: '案件受理', count: 156, status: 'normal' },
  { name: '审查逮捕', count: 142, status: 'normal' },
  { name: '审查起诉', count: 128, status: 'warning' },
  { name: '提起公诉', count: 98, status: 'normal' },
  { name: '出庭支持公诉', count: 87, status: 'normal' },
  { name: '判决执行', count: 76, status: 'normal' }
])

// 生命周期
onMounted(() => {
  initCanvas()
  drawTrendChart()
  drawRiskChart()
})

// 初始化Canvas尺寸
const initCanvas = () => {
  const query = uni.createSelectorQuery()
  query.select('.trend-chart').boundingClientRect()
  query.exec((res) => {
    if (res[0]) {
      canvasWidth.value = res[0].width
      canvasHeight.value = res[0].height
    }
  })
}

// 绘制趋势图（简化的折线图）
const drawTrendChart = () => {
  const ctx = uni.createCanvasContext('trendChart')
  const width = canvasWidth.value
  const height = canvasHeight.value

  // 模拟数据点
  const data = [45, 52, 48, 61, 55, 63, 58, 72, 68, 75, 71, 82, 78, 85]
  const padding = 40
  const chartWidth = width - padding * 2
  const chartHeight = height - padding * 2
  const maxValue = Math.max(...data)

  // 绘制网格
  ctx.setStrokeStyle('#e0e0e0')
  ctx.setLineWidth(1)
  for (let i = 0; i <= 4; i++) {
    const y = padding + (chartHeight / 4) * i
    ctx.beginPath()
    ctx.moveTo(padding, y)
    ctx.lineTo(width - padding, y)
    ctx.stroke()
  }

  // 绘制折线
  ctx.setStrokeStyle('#1a365d')
  ctx.setLineWidth(2)
  ctx.beginPath()
  data.forEach((value, index) => {
    const x = padding + (chartWidth / (data.length - 1)) * index
    const y = padding + chartHeight - (value / maxValue) * chartHeight
    if (index === 0) {
      ctx.moveTo(x, y)
    } else {
      ctx.lineTo(x, y)
    }
  })
  ctx.stroke()

  // 绘制渐变填充
  const gradient = ctx.createLinearGradient(0, padding, 0, height - padding)
  gradient.addColorStop(0, 'rgba(26, 54, 93, 0.2)')
  gradient.addColorStop(1, 'rgba(26, 54, 93, 0.02)')

  ctx.setFillStyle(gradient)
  ctx.beginPath()
  data.forEach((value, index) => {
    const x = padding + (chartWidth / (data.length - 1)) * index
    const y = padding + chartHeight - (value / maxValue) * chartHeight
    if (index === 0) {
      ctx.moveTo(x, height - padding)
      ctx.lineTo(x, y)
    } else {
      ctx.lineTo(x, y)
    }
  })
  ctx.lineTo(width - padding, height - padding)
  ctx.closePath()
  ctx.fill()

  // 绘制数据点
  data.forEach((value, index) => {
    const x = padding + (chartWidth / (data.length - 1)) * index
    const y = padding + chartHeight - (value / maxValue) * chartHeight
    ctx.beginPath()
    ctx.arc(x, y, 3, 0, 2 * Math.PI)
    ctx.setFillStyle('#1a365d')
    ctx.fill()
  })

  ctx.draw()
}

// 绘制风险饼图
const drawRiskChart = () => {
  const ctx = uni.createCanvasContext('riskChart')
  const width = canvasWidth.value
  const height = canvasHeight.value
  const centerX = width / 2
  const centerY = height / 2
  const radius = Math.min(width, height) / 2 - 20

  let startAngle = -Math.PI / 2
  riskData.value.forEach(item => {
    const sliceAngle = (item.value / riskData.value.reduce((a, b) => a + b.value, 0)) * 2 * Math.PI

    // 绘制扇形
    ctx.beginPath()
    ctx.moveTo(centerX, centerY)
    ctx.arc(centerX, centerY, radius, startAngle, startAngle + sliceAngle)
    ctx.closePath()
    ctx.setFillStyle(item.color)
    ctx.fill()

    // 绘制标签
    const labelAngle = startAngle + sliceAngle / 2
    const labelX = centerX + Math.cos(labelAngle) * (radius * 0.7)
    const labelY = centerY + Math.sin(labelAngle) * (radius * 0.7)
    ctx.setFontSize(12)
    ctx.setFillStyle('#fff')
    ctx.setTextAlign('center')
    ctx.fillText(item.name, labelX, labelY)

    startAngle += sliceAngle
  })

  ctx.draw()
}

// 事件处理
const handleCardClick = (item) => {
  switch (item.type) {
    case 'processing':
      router.push('/pages/case-monitor/index')
      break
    case 'warning':
      router.push('/pages/risk-warning/index?level=high')
      break
    case 'danger':
      router.push('/pages/risk-warning/index?level=danger')
      break
    case 'completed':
      router.push('/pages/statistics/index')
      break
  }
}

const goToWarningPage = () => {
  router.push('/pages/risk-warning/index')
}

const goToCaseDetail = (caseId) => {
  router.push(`/pages/case-detail/index?id=${caseId}`)
}

const onTrendPeriodChange = (e) => {
  // 重新加载趋势图数据
  drawTrendChart()
}
</script>

<style scoped>
.dashboard-container {
  padding: 20rpx;
  background: linear-gradient(180deg, #f0f4f8 0%, #ffffff 100%);
  min-height: 100vh;
}

/* 统计卡片 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
  margin-bottom: 30rpx;
}

.stat-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  gap: 16rpx;
  transition: transform 0.2s;
}

.stat-card:active {
  transform: scale(0.98);
}

.stat-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
  margin-top: 4rpx;
}

/* 图表区块 */
.chart-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.more-btn {
  font-size: 24rpx;
  color: #1a365d;
}

.chart-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10rpx 0;
}

.trend-chart, .risk-chart {
  width: 100%;
}

/* 预警列表 */
.warning-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.warning-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.warning-item {
  display: flex;
  align-items: center;
  padding: 16rpx;
  background: #f9fafc;
  border-radius: 12rpx;
  border-left: 4rpx solid #ddd;
}

.warning-item.level-high {
  border-left-color: #f56c6c;
}

.warning-item.level-medium {
  border-left-color: #e6a23c;
}

.warning-item.level-low {
  border-left-color: #67c23a;
}

.warning-level {
  width: 12rpx;
  height: 60rpx;
  border-radius: 6rpx;
  margin-right: 16rpx;
}

.warning-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.warning-title {
  font-size: 26rpx;
  color: #333;
  margin-bottom: 6rpx;
}

.warning-time {
  font-size: 22rpx;
  color: #999;
}

.warning-status {
  font-size: 22rpx;
  padding: 6rpx 12rpx;
  border-radius: 6rpx;
}

.warning-status.pending {
  background: #fef0f0;
  color: #f56c6c;
}

.warning-status.processing {
  background: #fdf6ec;
  color: #e6a23c;
}

.warning-status.completed {
  background: #f0f9ff;
  color: #409eff;
}

/* 流程节点 */
.process-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.process-timeline {
  display: flex;
  justify-content: space-between;
  padding: 20rpx 0;
  overflow-x: auto;
}

.process-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  min-width: 100rpx;
  position: relative;
}

.process-dot {
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  background: #ddd;
  margin-bottom: 8rpx;
  border: 4rpx solid #fff;
  box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
}

.process-item.active .process-dot {
  background: #67c23a;
}

.process-item.warning .process-dot {
  background: #e6a23c;
}

.process-item.danger .process-dot {
  background: #f56c6c;
}

.process-line {
  position: absolute;
  top: 12rpx;
  left: 60rpx;
  width: calc(100% - 120rpx);
  height: 2rpx;
  background: #e0e0e0;
}

.process-item.active .process-line {
  background: #67c23a;
}

.process-item.warning .process-line {
  background: #e6a23c;
}

.process-item.danger .process-line {
  background: #f56c6c;
}

.process-name {
  font-size: 22rpx;
  color: #666;
  text-align: center;
}

.process-item.active .process-name {
  color: #333;
  font-weight: 500;
}

.process-count {
  font-size: 20rpx;
  color: #999;
  margin-top: 4rpx;
}
</style>
