<template>
  <div class="self-assessment-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>检察官案件质量自查</h2>
      <div class="header-actions">
        <el-button @click="loadSampleCase">
          <el-icon><Document /></el-icon>
          加载示例案件
        </el-button>
        <el-button type="primary" @click="submitAssessment" :loading="submitting">
          <el-icon><Promotion /></el-icon>
          提交自查
        </el-button>
      </div>
    </div>

    <!-- 案件信息卡片 -->
    <el-card shadow="never" class="case-info-card" v-if="caseInfo.id">
      <template #header>
        <div class="card-header">
          <span>案件信息</span>
          <el-tag :type="getCaseTypeTag(caseInfo.type)">{{ caseInfo.type }}</el-tag>
        </div>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="案件编号">{{ caseInfo.caseNo }}</el-descriptions-item>
        <el-descriptions-item label="案件名称">{{ caseInfo.name }}</el-descriptions-item>
        <el-descriptions-item label="承办检察官">{{ caseInfo.handler }}</el-descriptions-item>
        <el-descriptions-item label="案件类型">{{ caseInfo.type }}</el-descriptions-item>
        <el-descriptions-item label="受理日期">{{ caseInfo.receiveDate }}</el-descriptions-item>
        <el-descriptions-item label="当前阶段">{{ caseInfo.stage }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 评查内容 -->
    <div class="assessment-content" v-if="caseInfo.id">
      <el-row :gutter="20">
        <!-- 左侧：评查项目 -->
        <el-col :span="16">
          <el-card shadow="never" class="assessment-card">
            <template #header>
              <div class="card-header">
                <span>自查评查项目</span>
                <div class="progress-info">
                  <span>已完成：{{ completedCount }}/{{ totalCount }}</span>
                  <el-progress :percentage="progressPercent" :stroke-width="8" style="width: 120px" />
                </div>
              </div>
            </template>

            <!-- 评查项目列表 -->
            <div class="assessment-list">
              <el-collapse v-model="activeCollapse" accordion>
                <!-- 一、实体方面 -->
                <el-collapse-item name="entity">
                  <template #title>
                    <div class="collapse-title">
                      <span class="item-number">一</span>
                      <span class="item-name">实体方面</span>
                      <el-tag size="small" type="info">{{ getCategoryCount('entity') }}项</el-tag>
                    </div>
                  </template>
                  <div class="check-items">
                    <div 
                      v-for="item in categoryItems.entity" 
                      :key="item.id"
                      class="check-item"
                      :class="{ checked: item.checked, 'has-issue': item.hasIssue }"
                    >
                      <div class="item-checkbox">
                        <el-checkbox 
                          v-model="item.checked" 
                          @change="handleCheckChange(item)"
                        />
                      </div>
                      <div class="item-content">
                        <div class="item-header">
                          <span class="item-title">{{ item.title }}</span>
                          <el-tag size="small" :type="getTagType(item.level)">{{ item.levelText }}</el-tag>
                        </div>
                        <div class="item-description">{{ item.description }}</div>
                        <div class="item-criterion">
                          <span class="criterion-label">评查标准：</span>
                          <span class="criterion-text">{{ item.criterion }}</span>
                        </div>
                        <div class="item-result" v-if="item.checked">
                          <div class="result-radio">
                            <el-radio-group v-model="item.result" @change="handleResultChange(item)">
                              <el-radio label="pass">符合</el-radio>
                              <el-radio label="minor">基本符合</el-radio>
                              <el-radio label="fail">不符合</el-radio>
                            </el-radio-group>
                          </div>
                          <div class="result-remark" v-if="item.result">
                            <el-input
                              v-model="item.remark"
                              type="textarea"
                              :rows="2"
                              :placeholder="item.result === 'pass' ? '简要说明（选填）' : '请详细说明问题'"
                              :class="{ 'warning-input': item.result !== 'pass' }"
                            />
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-collapse-item>

                <!-- 二、程序方面 -->
                <el-collapse-item name="procedure">
                  <template #title>
                    <div class="collapse-title">
                      <span class="item-number">二</span>
                      <span class="item-name">程序方面</span>
                      <el-tag size="small" type="info">{{ getCategoryCount('procedure') }}项</el-tag>
                    </div>
                  </template>
                  <div class="check-items">
                    <div 
                      v-for="item in categoryItems.procedure" 
                      :key="item.id"
                      class="check-item"
                      :class="{ checked: item.checked, 'has-issue': item.hasIssue }"
                    >
                      <div class="item-checkbox">
                        <el-checkbox 
                          v-model="item.checked" 
                          @change="handleCheckChange(item)"
                        />
                      </div>
                      <div class="item-content">
                        <div class="item-header">
                          <span class="item-title">{{ item.title }}</span>
                          <el-tag size="small" :type="getTagType(item.level)">{{ item.levelText }}</el-tag>
                        </div>
                        <div class="item-description">{{ item.description }}</div>
                        <div class="item-criterion">
                          <span class="criterion-label">评查标准：</span>
                          <span class="criterion-text">{{ item.criterion }}</span>
                        </div>
                        <div class="item-result" v-if="item.checked">
                          <div class="result-radio">
                            <el-radio-group v-model="item.result" @change="handleResultChange(item)">
                              <el-radio label="pass">符合</el-radio>
                              <el-radio label="minor">基本符合</el-radio>
                              <el-radio label="fail">不符合</el-radio>
                            </el-radio-group>
                          </div>
                          <div class="result-remark" v-if="item.result">
                            <el-input
                              v-model="item.remark"
                              type="textarea"
                              :rows="2"
                              :placeholder="item.result === 'pass' ? '简要说明（选填）' : '请详细说明问题'"
                              :class="{ 'warning-input': item.result !== 'pass' }"
                            />
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-collapse-item>

                <!-- 三、文书方面 -->
                <el-collapse-item name="document">
                  <template #title>
                    <div class="collapse-title">
                      <span class="item-number">三</span>
                      <span class="item-name">文书方面</span>
                      <el-tag size="small" type="info">{{ getCategoryCount('document') }}项</el-tag>
                    </div>
                  </template>
                  <div class="check-items">
                    <div 
                      v-for="item in categoryItems.document" 
                      :key="item.id"
                      class="check-item"
                      :class="{ checked: item.checked, 'has-issue': item.hasIssue }"
                    >
                      <div class="item-checkbox">
                        <el-checkbox 
                          v-model="item.checked" 
                          @change="handleCheckChange(item)"
                        />
                      </div>
                      <div class="item-content">
                        <div class="item-header">
                          <span class="item-title">{{ item.title }}</span>
                          <el-tag size="small" :type="getTagType(item.level)">{{ item.levelText }}</el-tag>
                        </div>
                        <div class="item-description">{{ item.description }}</div>
                        <div class="item-criterion">
                          <span class="criterion-label">评查标准：</span>
                          <span class="criterion-text">{{ item.criterion }}</span>
                        </div>
                        <div class="item-result" v-if="item.checked">
                          <div class="result-radio">
                            <el-radio-group v-model="item.result" @change="handleResultChange(item)">
                              <el-radio label="pass">符合</el-radio>
                              <el-radio label="minor">基本符合</el-radio>
                              <el-radio label="fail">不符合</el-radio>
                            </el-radio-group>
                          </div>
                          <div class="result-remark" v-if="item.result">
                            <el-input
                              v-model="item.remark"
                              type="textarea"
                              :rows="2"
                              :placeholder="item.result === 'pass' ? '简要说明（选填）' : '请详细说明问题'"
                              :class="{ 'warning-input': item.result !== 'pass' }"
                            />
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-collapse-item>

                <!-- 四、涉案财物 -->
                <el-collapse-item name="property">
                  <template #title>
                    <div class="collapse-title">
                      <span class="item-number">四</span>
                      <span class="item-name">涉案财物</span>
                      <el-tag size="small" type="info">{{ getCategoryCount('property') }}项</el-tag>
                    </div>
                  </template>
                  <div class="check-items">
                    <div 
                      v-for="item in categoryItems.property" 
                      :key="item.id"
                      class="check-item"
                      :class="{ checked: item.checked, 'has-issue': item.hasIssue }"
                    >
                      <div class="item-checkbox">
                        <el-checkbox 
                          v-model="item.checked" 
                          @change="handleCheckChange(item)"
                        />
                      </div>
                      <div class="item-content">
                        <div class="item-header">
                          <span class="item-title">{{ item.title }}</span>
                          <el-tag size="small" :type="getTagType(item.level)">{{ item.levelText }}</el-tag>
                        </div>
                        <div class="item-description">{{ item.description }}</div>
                        <div class="item-criterion">
                          <span class="criterion-label">评查标准：</span>
                          <span class="criterion-text">{{ item.criterion }}</span>
                        </div>
                        <div class="item-result" v-if="item.checked">
                          <div class="result-radio">
                            <el-radio-group v-model="item.result" @change="handleResultChange(item)">
                              <el-radio label="pass">符合</el-radio>
                              <el-radio label="minor">基本符合</el-radio>
                              <el-radio label="fail">不符合</el-radio>
                            </el-radio-group>
                          </div>
                          <div class="result-remark" v-if="item.result">
                            <el-input
                              v-model="item.remark"
                              type="textarea"
                              :rows="2"
                              :placeholder="item.result === 'pass' ? '简要说明（选填）' : '请详细说明问题'"
                              :class="{ 'warning-input': item.result !== 'pass' }"
                            />
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-collapse-item>

                <!-- 五、卷宗材料 -->
                <el-collapse-item name="archives">
                  <template #title>
                    <div class="collapse-title">
                      <span class="item-number">五</span>
                      <span class="item-name">卷宗材料</span>
                      <el-tag size="small" type="info">{{ getCategoryCount('archives') }}项</el-tag>
                    </div>
                  </template>
                  <div class="check-items">
                    <div 
                      v-for="item in categoryItems.archives" 
                      :key="item.id"
                      class="check-item"
                      :class="{ checked: item.checked, 'has-issue': item.hasIssue }"
                    >
                      <div class="item-checkbox">
                        <el-checkbox 
                          v-model="item.checked" 
                          @change="handleCheckChange(item)"
                        />
                      </div>
                      <div class="item-content">
                        <div class="item-header">
                          <span class="item-title">{{ item.title }}</span>
                          <el-tag size="small" :type="getTagType(item.level)">{{ item.levelText }}</el-tag>
                        </div>
                        <div class="item-description">{{ item.description }}</div>
                        <div class="item-criterion">
                          <span class="criterion-label">评查标准：</span>
                          <span class="criterion-text">{{ item.criterion }}</span>
                        </div>
                        <div class="item-result" v-if="item.checked">
                          <div class="result-radio">
                            <el-radio-group v-model="item.result" @change="handleResultChange(item)">
                              <el-radio label="pass">符合</el-radio>
                              <el-radio label="minor">基本符合</el-radio>
                              <el-radio label="fail">不符合</el-radio>
                            </el-radio-group>
                          </div>
                          <div class="result-remark" v-if="item.result">
                            <el-input
                              v-model="item.remark"
                              type="textarea"
                              :rows="2"
                              :placeholder="item.result === 'pass' ? '简要说明（选填）' : '请详细说明问题'"
                              :class="{ 'warning-input': item.result !== 'pass' }"
                            />
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：评查统计 -->
        <el-col :span="8">
          <el-card shadow="never" class="statistics-card">
            <template #header>
              <span>自查统计</span>
            </template>
            <div class="statistics-content">
              <div class="stat-item">
                <div class="stat-label">自查项目</div>
                <div class="stat-value">{{ totalCount }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">已完成</div>
                <div class="stat-value success">{{ completedCount }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">存在问题</div>
                <div class="stat-value danger">{{ issueCount }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">自查评分</div>
                <div class="stat-value score">{{ assessmentScore }}</div>
              </div>
            </div>

            <!-- 评查结果分布 -->
            <div class="result-distribution">
              <div class="distribution-title">评查结果分布</div>
              <div class="distribution-chart">
                <div class="distribution-bar">
                  <div class="bar-item pass" :style="{ width: passPercent + '%' }"></div>
                  <div class="bar-item minor" :style="{ width: minorPercent + '%' }"></div>
                  <div class="bar-item fail" :style="{ width: failPercent + '%' }"></div>
                </div>
                <div class="distribution-legend">
                  <div class="legend-item">
                    <span class="dot pass"></span>
                    <span class="text">符合 ({{ passCount }})</span>
                  </div>
                  <div class="legend-item">
                    <span class="dot minor"></span>
                    <span class="text">基本符合 ({{ minorCount }})</span>
                  </div>
                  <div class="legend-item">
                    <span class="dot fail"></span>
                    <span class="text">不符合 ({{ failCount }})</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 问题汇总 -->
            <div class="issue-summary" v-if="issueCount > 0">
              <div class="summary-title">
                <el-icon><Warning /></el-icon>
                问题汇总
              </div>
              <div class="issue-list">
                <div v-for="item in issuesList" :key="item.id" class="issue-item">
                  <div class="issue-category">{{ item.categoryText }}</div>
                  <div class="issue-content">{{ item.title }}</div>
                  <div class="issue-result">
                    <el-tag size="small" :type="item.result === 'fail' ? 'danger' : 'warning'">
                      {{ item.resultText }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 操作提示 -->
          <el-card shadow="never" class="tips-card" style="margin-top: 16px">
            <template #header>
              <span>操作提示</span>
            </template>
            <div class="tips-content">
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>点击评查项目左侧复选框开始评查</span>
              </div>
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>每个项目需选择"符合/基本符合/不符合"</span>
              </div>
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>选择"不符合"时需详细说明问题</span>
              </div>
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>完成后点击"提交自查"按钮</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 空状态 -->
    <el-empty v-else description="请先选择要自查的案件">
      <el-button type="primary" @click="loadSampleCase">加载示例案件</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Promotion, Warning, InfoFilled } from '@element-plus/icons-vue'

// 案件信息
const caseInfo = reactive({
  id: null,
  caseNo: '',
  name: '',
  handler: '',
  type: '',
  receiveDate: '',
  stage: ''
})

// 评查项目
const assessmentItems = ref([])

const categoryItems = computed(() => {
  const result = {
    entity: [],
    procedure: [],
    document: [],
    property: [],
    archives: []
  }
  assessmentItems.value.forEach(item => {
    if (result[item.category]) {
      result[item.category].push(item)
    }
  })
  return result
})

// 统计
const totalCount = computed(() => assessmentItems.value.length)
const completedCount = computed(() => assessmentItems.value.filter(item => item.checked).length)
const issueCount = computed(() => assessmentItems.value.filter(item => item.checked && item.result !== 'pass').length)
const assessmentScore = computed(() => {
  if (completedCount.value === 0) return '-'
  const passItems = assessmentItems.value.filter(item => item.checked && item.result === 'pass').length
  const minorItems = assessmentItems.value.filter(item => item.checked && item.result === 'minor').length
  const total = completedCount.value
  const score = Math.round((passItems * 100 + minorItems * 80) / total)
  return score + '分'
})

const passCount = computed(() => assessmentItems.value.filter(item => item.checked && item.result === 'pass').length)
const minorCount = computed(() => assessmentItems.value.filter(item => item.checked && item.result === 'minor').length)
const failCount = computed(() => assessmentItems.value.filter(item => item.checked && item.result === 'fail').length)

const progressPercent = computed(() => {
  if (totalCount.value === 0) return 0
  return Math.round((completedCount.value / totalCount.value) * 100)
})

const passPercent = computed(() => {
  if (completedCount.value === 0) return 0
  return Math.round((passCount.value / completedCount.value) * 100)
})

const minorPercent = computed(() => {
  if (completedCount.value === 0) return 0
  return Math.round((minorCount.value / completedCount.value) * 100)
})

const failPercent = computed(() => {
  if (completedCount.value === 0) return 0
  return Math.round((failCount.value / completedCount.value) * 100)
})

const issuesList = computed(() => {
  return assessmentItems.value
    .filter(item => item.checked && item.result !== 'pass')
    .map(item => ({
      ...item,
      categoryText: getCategoryName(item.category),
      resultText: item.result === 'fail' ? '不符合' : '基本符合'
    }))
})

const activeCollapse = ref('entity')
const submitting = ref(false)

// 获取分类名称
const getCategoryName = (category) => {
  const names = {
    entity: '实体方面',
    procedure: '程序方面',
    document: '文书方面',
    property: '涉案财物',
    archives: '卷宗材料'
  }
  return names[category] || category
}

// 获取分类数量
const getCategoryCount = (category) => {
  return categoryItems.value[category]?.length || 0
}

// 获取案件类型标签
const getCaseTypeTag = (type) => {
  const tags = {
    '刑事案件': 'danger',
    '民事案件': 'success',
    '行政案件': 'warning',
    '执行案件': 'info'
  }
  return tags[type] || 'info'
}

// 获取标签类型
const getTagType = (level) => {
  const tags = {
    '重要': 'danger',
    '一般': 'warning',
    '轻微': 'info'
  }
  return tags[level] || 'info'
}

// 处理勾选变化
const handleCheckChange = (item) => {
  if (!item.checked) {
    item.result = null
    item.remark = ''
    item.hasIssue = false
  }
}

// 处理结果变化
const handleResultChange = (item) => {
  item.hasIssue = item.result !== 'pass'
}

// 加载示例案件
const loadSampleCase = () => {
  Object.assign(caseInfo, {
    id: 'CASE20240001',
    caseNo: 'JCS-2026-001',
    name: '张三盗窃案',
    handler: '李检察官',
    type: '刑事案件',
    receiveDate: '2026-01-10',
    stage: '审查起诉'
  })

  // 加载评查项目
  assessmentItems.value = [
    // 实体方面
    { id: 1, category: 'entity', title: '犯罪事实认定', level: '重要', levelText: '重要', description: '核实犯罪事实是否清楚，证据是否确实充分', criterion: '犯罪事实清楚，证据确实充分', checked: false, result: null, remark: '', hasIssue: false },
    { id: 2, category: 'entity', title: '罪名认定', level: '重要', levelText: '重要', description: '审查罪名认定是否准确', criterion: '罪名认定准确，符合法律规定', checked: false, result: null, remark: '', hasIssue: false },
    { id: 3, category: 'entity', title: '犯罪情节认定', level: '一般', levelText: '一般', description: '审查从重、从轻、减轻等情节', criterion: '情节认定准确，有相关证据支撑', checked: false, result: null, remark: '', hasIssue: false },
    { id: 4, category: 'entity', title: '涉案金额认定', level: '重要', levelText: '重要', description: '核实涉案金额计算是否准确', criterion: '金额计算准确，有相关证据', checked: false, result: null, remark: '', hasIssue: false },
    // 程序方面
    { id: 5, category: 'procedure', title: '强制措施合法性', level: '重要', levelText: '重要', description: '审查拘留、逮捕等强制措施是否合法', criterion: '强制措施依法进行，程序合法', checked: false, result: null, remark: '', hasIssue: false },
    { id: 6, category: 'procedure', title: '讯问程序合规', level: '重要', levelText: '重要', description: '审查讯问过程是否依法进行', criterion: '讯问依法进行，有同步录音录像', checked: false, result: null, remark: '', hasIssue: false },
    { id: 7, category: 'procedure', title: '期限管理', level: '一般', levelText: '一般', description: '审查办案期限是否合规', criterion: '各阶段期限符合法律规定', checked: false, result: null, remark: '', hasIssue: false },
    // 文书方面
    { id: 8, category: 'document', title: '起诉书格式', level: '一般', levelText: '一般', description: '审查起诉书格式是否规范', criterion: '格式规范，符合公文要求', checked: false, result: null, remark: '', hasIssue: false },
    { id: 9, category: 'document', title: '法律引用准确性', level: '重要', levelText: '重要', description: '审查法律条文引用是否准确', criterion: '法律条文引用准确完整', checked: false, result: null, remark: '', hasIssue: false },
    { id: 10, category: 'document', title: '文书内容完整性', level: '一般', levelText: '一般', description: '审查文书内容是否完整', criterion: '内容完整，要素齐全', checked: false, result: null, remark: '', hasIssue: false },
    // 涉案财物
    { id: 11, category: 'property', title: '财物登记', level: '一般', levelText: '一般', description: '审查涉案财物是否全部登记', criterion: '所有涉案财物已登记在册', checked: false, result: null, remark: '', hasIssue: false },
    { id: 12, category: 'property', title: '财物处理', level: '重要', levelText: '重要', description: '审查涉案财物处理是否合规', criterion: '处理程序合规，有审批手续', checked: false, result: null, remark: '', hasIssue: false },
    // 卷宗材料
    { id: 13, category: 'archives', title: '卷宗装订', level: '轻微', levelText: '轻微', description: '审查卷宗装订是否规范', criterion: '装订规范，编目清晰', checked: false, result: null, remark: '', hasIssue: false },
    { id: 14, category: 'archives', title: '证据材料完整性', level: '重要', levelText: '重要', description: '审查证据材料是否完整', criterion: '证据材料齐全，来源合法', checked: false, result: null, remark: '', hasIssue: false }
  ]

  ElMessage.success('已加载示例案件')
}

// 提交自查
const submitAssessment = async () => {
  if (completedCount.value < totalCount.value) {
    ElMessage.warning(`请完成全部 ${totalCount.value} 项自查后再提交`)
    return
  }

  try {
    await ElMessageBox.confirm(
      `自查完成，共 ${totalCount.value} 项，存在 ${issueCount.value} 个问题，是否确认提交？`,
      '确认提交',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '继续修改',
        type: 'warning'
      }
    )
    
    submitting.value = true
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    ElMessage.success('自查已提交成功')
    submitting.value = false
  } catch {}
}
</script>

<style scoped>
.self-assessment-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.case-info-card {
  margin-bottom: 20px;
}

.assessment-card {
  margin-bottom: 0;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #606266;
}

/* 评查项目 */
.assessment-list {
  padding: 0 8px;
}

.collapse-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-number {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
}

.item-name {
  font-weight: 600;
  font-size: 15px;
}

.check-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 12px 0;
}

.check-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.check-item.checked {
  background: #f0f9ff;
  border-color: #409eff;
}

.check-item.has-issue {
  background: #fff4f0;
  border-color: #f56c6c;
}

.item-checkbox {
  padding-top: 2px;
}

.item-content {
  flex: 1;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.item-title {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.item-description {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.item-criterion {
  font-size: 13px;
  color: #909399;
  background: #fff;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 12px;
}

.criterion-label {
  color: #409eff;
  font-weight: 500;
}

.item-result {
  border-top: 1px dashed #e4e7ed;
  padding-top: 12px;
}

.result-radio {
  margin-bottom: 8px;
}

.result-remark {
  margin-top: 8px;
}

.warning-input :deep(.el-textarea__inner) {
  border-color: #f56c6c;
}

/* 统计卡片 */
.statistics-card {
  position: sticky;
  top: 20px;
}

.statistics-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-value.success {
  color: #67c23a;
}

.stat-value.danger {
  color: #f56c6c;
}

.stat-value.score {
  color: #409eff;
  font-size: 28px;
}

/* 结果分布 */
.result-distribution {
  margin-bottom: 20px;
}

.distribution-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.distribution-bar {
  display: flex;
  height: 24px;
  border-radius: 12px;
  overflow: hidden;
  background: #f0f0f0;
}

.bar-item {
  height: 100%;
  transition: width 0.3s;
}

.bar-item.pass {
  background: #67c23a;
}

.bar-item.minor {
  background: #e6a23c;
}

.bar-item.fail {
  background: #f56c6c;
}

.distribution-legend {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #606266;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot.pass {
  background: #67c23a;
}

.dot.minor {
  background: #e6a23c;
}

.dot.fail {
  background: #f56c6c;
}

/* 问题汇总 */
.issue-summary {
  border-top: 1px solid #e4e7ed;
  padding-top: 16px;
}

.summary-title {
  font-size: 14px;
  font-weight: 600;
  color: #f56c6c;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.issue-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.issue-item {
  padding: 8px;
  background: #fff4f0;
  border-radius: 4px;
  font-size: 13px;
}

.issue-category {
  color: #909399;
  font-size: 11px;
  margin-bottom: 4px;
}

.issue-content {
  color: #303133;
  margin-bottom: 4px;
}

/* 提示卡片 */
.tips-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

.tip-item .el-icon {
  color: #409eff;
  margin-top: 2px;
}
</style>
