<template>
  <div class="card-detail-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" circle>
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="header-info">
          <span class="case-no">{{ caseData.caseNo }}</span>
          <span class="case-name">{{ caseData.caseName }}</span>
        </div>
      </div>
      <div class="header-right">
        <el-tag :type="getRiskType(caseData.riskLevel)" effect="dark">
          {{ caseData.riskText }}
        </el-tag>
      </div>
    </div>

    <!-- Tab切换区域 -->
    <div class="tab-container">
      <el-tabs v-model="activeTab" class="card-tabs">
        <!-- 基础信息 -->
        <el-tab-pane label="基础信息" name="basic">
          <div class="tab-content">
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">案件基本信息</span>
                <el-tag size="small" type="success">已回填</el-tag>
              </div>
              <div class="field-grid">
                <div class="field-item">
                  <span class="field-label">案件编号</span>
                  <span class="field-value">{{ cardData.basic.caseNo }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">案件名称</span>
                  <span class="field-value">{{ cardData.basic.caseName }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">案件类型</span>
                  <span class="field-value">{{ cardData.basic.caseType }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">案由</span>
                  <span class="field-value">{{ cardData.basic.cause }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">受理日期</span>
                  <span class="field-value">{{ cardData.basic.acceptDate }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">立案日期</span>
                  <span class="field-value">{{ cardData.basic.filingDate }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">承办部门</span>
                  <span class="field-value">{{ cardData.basic.department }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">办案检察官</span>
                  <span class="field-value">{{ cardData.basic.prosecutor }}</span>
                </div>
                <div class="field-item full-width">
                  <span class="field-label">管辖法院</span>
                  <span class="field-value">{{ cardData.basic.court }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 当事人信息 -->
        <el-tab-pane label="当事人信息" name="party">
          <div class="tab-content">
            <!-- 犯罪嫌疑人 -->
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">犯罪嫌疑人</span>
                <el-tag size="small" type="success">已回填</el-tag>
              </div>
              <div class="field-grid">
                <div class="field-item">
                  <span class="field-label">姓名</span>
                  <span class="field-value">{{ cardData.party.suspect.name }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">性别</span>
                  <span class="field-value">{{ cardData.party.suspect.gender }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">出生日期</span>
                  <span class="field-value">{{ cardData.party.suspect.birthDate }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">年龄</span>
                  <span class="field-value">{{ cardData.party.suspect.age }}岁</span>
                </div>
                <div class="field-item">
                  <span class="field-label">民族</span>
                  <span class="field-value">{{ cardData.party.suspect.ethnicity }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">身份证号</span>
                  <span class="field-value">{{ cardData.party.suspect.idCard }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">文化程度</span>
                  <span class="field-value">{{ cardData.party.suspect.education }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">职业</span>
                  <span class="field-value">{{ cardData.party.suspect.occupation }}</span>
                </div>
                <div class="field-item full-width">
                  <span class="field-label">户籍地址</span>
                  <span class="field-value">{{ cardData.party.suspect.hometown }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">前科情况</span>
                  <span class="field-value">
                    <el-tag v-if="cardData.party.suspect.hasPriorRecord" type="danger" size="small">有前科</el-tag>
                    <el-tag v-else type="success" size="small">无前科</el-tag>
                  </span>
                </div>
              </div>
            </div>

            <!-- 被害人 -->
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">被害人</span>
                <el-tag size="small" type="warning">待补充</el-tag>
              </div>
              <div class="field-grid">
                <div class="field-item">
                  <span class="field-label">姓名</span>
                  <span class="field-value">{{ cardData.party.victim.name }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">性别</span>
                  <span class="field-value">{{ cardData.party.victim.gender }}</span>
                </div>
                <div class="field-item full-width">
                  <span class="field-label">联系方式</span>
                  <span class="field-value">{{ cardData.party.victim.contact }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 案件事实 -->
        <el-tab-pane label="案件事实" name="fact">
          <div class="tab-content">
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">犯罪事实</span>
                <el-tag size="small" type="success">已回填</el-tag>
              </div>
              <div class="field-grid">
                <div class="field-item">
                  <span class="field-label">犯罪时间</span>
                  <span class="field-value">{{ cardData.fact.crimeTime }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">犯罪地点</span>
                  <span class="field-value">{{ cardData.fact.crimeLocation }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">犯罪手段</span>
                  <span class="field-value">{{ cardData.fact.method }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">涉案金额</span>
                  <span class="field-value highlight">{{ cardData.fact.amount }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">非法所得</span>
                  <span class="field-value highlight">{{ cardData.fact.illegalGains }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">共犯人数</span>
                  <span class="field-value">{{ cardData.fact.accomplices }}人</span>
                </div>
                <div class="field-item">
                  <span class="field-label">作案次数</span>
                  <span class="field-value">{{ cardData.fact.times }}次</span>
                </div>
                <div class="field-item">
                  <span class="field-label">危害后果</span>
                  <span class="field-value">{{ cardData.fact.consequence }}</span>
                </div>
              </div>
              <div class="fact-description">
                <span class="field-label">事实描述</span>
                <div class="description-content">
                  {{ cardData.fact.description }}
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 证据信息 -->
        <el-tab-pane label="证据信息" name="evidence">
          <div class="tab-content">
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">证据清单</span>
                <span class="evidence-count">{{ cardData.evidence.list.length }}份</span>
              </div>
              <el-table :data="cardData.evidence.list" border stripe>
                <el-table-column prop="type" label="证据类型" width="120" />
                <el-table-column prop="name" label="证据名称" min-width="200" />
                <el-table-column prop="pageCount" label="页数" width="80" align="center" />
                <el-table-column prop="keyPoint" label="关键内容" min-width="250" />
                <el-table-column label="证明力" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getEvidenceType(row.proof)" size="small">
                      {{ row.proof }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="section-card">
              <div class="section-header">
                <span class="section-title">证据链分析</span>
              </div>
              <div class="evidence-chain">
                <div class="chain-item" v-for="(chain, index) in cardData.evidence.chain" :key="index">
                  <div class="chain-number">{{ index + 1 }}</div>
                  <div class="chain-content">
                    <span class="chain-title">{{ chain.title }}</span>
                    <span class="chain-desc">{{ chain.description }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 法律适用 -->
        <el-tab-pane label="法律适用" name="legal">
          <div class="tab-content">
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">罪名认定</span>
                <el-tag type="danger">{{ cardData.legal.charge }}</el-tag>
              </div>
              <div class="field-grid">
                <div class="field-item">
                  <span class="field-label">指控罪名</span>
                  <span class="field-value">{{ cardData.legal.charge }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">罪名类型</span>
                  <span class="field-value">{{ cardData.legal.chargeType }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">量刑建议</span>
                  <span class="field-value highlight">{{ cardData.legal.suggestedSentence }}</span>
                </div>
                <div class="field-item">
                  <span class="field-label">程序类型</span>
                  <span class="field-value">{{ cardData.legal.procedureType }}</span>
                </div>
              </div>
            </div>

            <div class="section-card">
              <div class="section-header">
                <span class="section-title">适用法条</span>
              </div>
              <div class="law-articles">
                <div class="law-article" v-for="article in cardData.legal.articles" :key="article.code">
                  <div class="article-header">
                    <span class="article-code">{{ article.code }}</span>
                    <span class="article-title">{{ article.title }}</span>
                  </div>
                  <div class="article-content">{{ article.content }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 回填记录 -->
        <el-tab-pane label="回填记录" name="history">
          <div class="tab-content">
            <div class="section-card">
              <div class="section-header">
                <span class="section-title">回填统计</span>
              </div>
              <div class="stats-grid">
                <div class="stat-card">
                  <div class="stat-icon success">
                    <el-icon><Check /></el-icon>
                  </div>
                  <div class="stat-info">
                    <span class="stat-value">{{ fillStats.autoFillCount }}</span>
                    <span class="stat-label">已自动回填</span>
                  </div>
                </div>
                <div class="stat-card">
                  <div class="stat-icon warning">
                    <el-icon><Edit /></el-icon>
                  </div>
                  <div class="stat-info">
                    <span class="stat-value">{{ fillStats.manualCount }}</span>
                    <span class="stat-label">待人工填</span>
                  </div>
                </div>
                <div class="stat-card">
                  <div class="stat-icon primary">
                    <el-icon><DataLine /></el-icon>
                  </div>
                  <div class="stat-info">
                    <span class="stat-value">{{ fillStats.fillRate }}%</span>
                    <span class="stat-label">回填率</span>
                  </div>
                </div>
                <div class="stat-card">
                  <div class="stat-icon info">
                    <el-icon><Aim /></el-icon>
                  </div>
                  <div class="stat-info">
                    <span class="stat-value">{{ fillStats.avgConfidence }}%</span>
                    <span class="stat-label">平均置信度</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="section-card">
              <div class="section-header">
                <span class="section-title">回填历史</span>
              </div>
              <el-timeline>
                <el-timeline-item
                  v-for="record in fillHistory"
                  :key="record.id"
                  :timestamp="record.time"
                  :type="record.type"
                  :hollow="record.hollow"
                >
                  <div class="timeline-content">
                    <span class="record-title">{{ record.title }}</span>
                    <span class="record-desc">{{ record.description }}</span>
                    <div class="record-meta">
                      <span>来源文书：{{ record.source }}</span>
                      <span>回填人：{{ record.operator }}</span>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 底部操作栏 -->
    <div class="action-bar">
      <el-button @click="handleExport">
        <el-icon><Download /></el-icon>
        导出案卡
      </el-button>
      <el-button @click="handlePrint">
        <el-icon><Printer /></el-icon>
        打印案卡
      </el-button>
      <el-button type="primary" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        编辑案卡
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Check,
  Edit,
  Download,
  Printer,
  DataLine,
  Aim
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeTab = ref('basic')

// 案件数据
const caseData = reactive({
  caseNo: '〔2026〕J15号',
  caseName: '张三盗窃案',
  riskLevel: 'high',
  riskText: '高风险'
})

// 案卡数据
const cardData = reactive({
  basic: {
    caseNo: '〔2026〕J15号',
    caseName: '张三盗窃案',
    caseType: '盗窃案件',
    cause: '盗窃罪',
    acceptDate: '2026-04-10',
    filingDate: '2026-04-12',
    department: '第一检察部',
    prosecutor: '李检察官',
    court: '北京市朝阳区人民法院'
  },
  party: {
    suspect: {
      name: '张三',
      gender: '男',
      birthDate: '1990-05-15',
      age: 35,
      ethnicity: '汉族',
      idCard: '11010119900515****',
      education: '高中',
      occupation: '无业',
      hometown: '北京市朝阳区某街道某小区',
      hasPriorRecord: false
    },
    victim: {
      name: '李四',
      gender: '男',
      contact: '138****5678'
    }
  },
  fact: {
    crimeTime: '2026年3月15日凌晨',
    crimeLocation: '北京市朝阳区某商场',
    method: '溜门撬锁',
    amount: '15,000元',
    illegalGains: '12,000元',
    accomplices: 0,
    times: 3,
    consequence: '被害人财产损失',
    description: '犯罪嫌疑人张三于2026年3月期间，在北京市朝阳区多次实施盗窃行为。2026年3月15日凌晨，张三在朝阳区某商场内，趁商场下班无人之机，使用撬棍撬开商铺门锁，盗取店内现金及贵重物品，共计价值约15000元。'
  },
  evidence: {
    list: [
      { type: '书证', name: '受案登记表', pageCount: 2, keyPoint: '证实案件来源', proof: '高' },
      { type: '书证', name: '立案决定书', pageCount: 1, keyPoint: '证实立案时间', proof: '高' },
      { type: '被害人陈述', name: '询问笔录', pageCount: 5, keyPoint: '证实被盗物品及损失', proof: '高' },
      { type: '证人证言', name: '商场保安证言', pageCount: 3, keyPoint: '证实案发时段情况', proof: '中' },
      { type: '鉴定意见', name: '价格认定结论书', pageCount: 2, keyPoint: '证实涉案物品价值', proof: '高' },
      { type: '勘验笔录', name: '现场勘验笔录', pageCount: 4, keyPoint: '证实案发现场情况', proof: '高' },
      { type: '视听资料', name: '监控录像', pageCount: 1, keyPoint: '证实犯罪嫌疑人作案过程', proof: '高' },
      { type: '被告人供述', name: '讯问笔录', pageCount: 8, keyPoint: '被告人认罪供述', proof: '高' }
    ],
    chain: [
      { title: '行为主体', description: '监控录像清晰显示犯罪嫌疑人体貌特征，与被告人供述一致' },
      { title: '盗窃行为', description: '被害人陈述与现场勘验笔录相互印证，证明盗窃行为发生' },
      { title: '涉案金额', description: '价格认定结论书与被害人陈述相互印证，确定涉案金额' },
      { title: '证据闭环', description: '上述证据形成完整证据链，足以认定犯罪事实' }
    ]
  },
  legal: {
    charge: '盗窃罪',
    chargeType: '普通刑事案件',
    suggestedSentence: '有期徒刑1-2年',
    procedureType: '直诉',
    articles: [
      {
        code: '《刑法》第264条',
        title: '盗窃罪',
        content: '盗窃公私财物，数额较大的，或者多次盗窃、入户盗窃、携带凶器盗窃、扒窃的，处三年以下有期徒刑、拘役或者管制，并处或者单处罚金；数额巨大或者有其他严重情节的，处三年以上十年以下有期徒刑，并处罚金；数额特别巨大或者有其他特别严重情节的，处十年以上有期徒刑或者无期徒刑，并处罚金或者没收财产。'
      },
      {
        code: '《刑法》第65条',
        title: '累犯',
        content: '被判处有期徒刑以上刑罚的犯罪分子，刑罚执行完毕或者赦免以后，在五年以内再犯应当判处有期徒刑以上刑罚之罪的，是累犯，应当从重处罚，但是过失犯罪和不满十八周岁的人犯罪的除外。'
      }
    ]
  }
})

// 回填统计
const fillStats = reactive({
  autoFillCount: 173,
  manualCount: 5,
  fillRate: 97,
  avgConfidence: 94
})

// 回填历史
const fillHistory = ref([
  {
    id: 1,
    time: '2026-04-15 14:30',
    type: 'success',
    hollow: false,
    title: '案卡回填完成',
    description: '自动回填173个字段，5个字段待人工补充',
    source: '起诉书',
    operator: '系统自动'
  },
  {
    id: 2,
    time: '2026-04-14 16:20',
    type: 'primary',
    hollow: false,
    title: '文书解析完成',
    description: '起诉书解析完成，提取数据项178个',
    source: '起诉书',
    operator: '系统自动'
  },
  {
    id: 3,
    time: '2026-04-13 09:00',
    type: 'info',
    hollow: false,
    title: '案件分配',
    description: '案件分配至第一检察部李检察官',
    source: '-',
    operator: '系统管理员'
  }
])

// 方法
const goBack = () => {
  router.back()
}

const getRiskType = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getEvidenceType = (proof) => {
  const map = { '高': 'success', '中': 'warning', '低': 'info' }
  return map[proof] || 'info'
}

const handleExport = () => {
  ElMessage.success('案卡导出功能开发中')
}

const handlePrint = () => {
  ElMessage.success('案卡打印功能开发中')
}

const handleEdit = () => {
  ElMessage.info('案卡编辑功能开发中')
}
</script>

<style scoped lang="scss">
.card-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-info {
  display: flex;
  flex-direction: column;
}

.case-no {
  font-size: 14px;
  color: #909399;
  font-family: monospace;
}

.case-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

/* Tab容器 */
.tab-container {
  flex: 1;
  padding: 20px;
  padding-bottom: 100px;
  overflow-y: auto;
}

.card-tabs {
  :deep(.el-tabs__header) {
    background: #fff;
    padding: 0 20px;
    border-radius: 12px 12px 0 0;
    margin: 0;
  }

  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }

  :deep(.el-tabs__item) {
    height: 56px;
    line-height: 56px;
    font-size: 15px;

    &.is-active {
      color: #409eff;
      font-weight: 600;
    }
  }

  :deep(.el-tabs__active-bar) {
    height: 3px;
  }

  :deep(.el-tabs__content) {
    background: #f5f7fa;
    padding: 20px;
  }
}

.tab-content {
  min-height: 400px;
}

/* 区域卡片 */
.section-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.evidence-count {
  font-size: 14px;
  color: #909399;
}

/* 字段网格 */
.field-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.field-item {
  display: flex;
  flex-direction: column;
  gap: 6px;

  &.full-width {
    grid-column: 1 / -1;
  }
}

.field-label {
  font-size: 13px;
  color: #909399;
}

.field-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;

  &.highlight {
    color: #f56c6c;
    font-weight: 600;
  }
}

/* 事实描述 */
.fact-description {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;

  .field-label {
    margin-bottom: 12px;
  }
}

.description-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  text-indent: 2em;
}

/* 证据链 */
.evidence-chain {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chain-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
}

.chain-number {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.chain-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chain-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.chain-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}

/* 法条 */
.law-articles {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.law-article {
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

.article-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.article-code {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
}

.article-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.article-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f9fafc;
  border-radius: 12px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;

  &.success {
    background: rgba(103, 194, 58, 0.1);
    color: #67c23a;
  }

  &.warning {
    background: rgba(230, 162, 60, 0.1);
    color: #e6a23c;
  }

  &.primary {
    background: rgba(64, 158, 255, 0.1);
    color: #409eff;
  }

  &.info {
    background: rgba(144, 147, 153, 0.1);
    color: #909399;
  }
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

/* 时间线内容 */
.timeline-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.record-desc {
  font-size: 13px;
  color: #606266;
}

.record-meta {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

/* 底部操作栏 */
.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

/* 响应式 */
@media (max-width: 1200px) {
  .field-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .field-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
