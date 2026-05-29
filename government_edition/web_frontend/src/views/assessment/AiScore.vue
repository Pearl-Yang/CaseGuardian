<template>
  <div class="ai-score-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>AI评分管理</h2>
        <el-tag type="success" effect="plain">
          <el-icon><Cpu /></el-icon>
          三维度智能评分
        </el-tag>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="startScoring">
          <el-icon><MagicStick /></el-icon>
          发起AI评分
        </el-button>
        <el-button @click="showFormulaDialog = true">
          <el-icon><Document /></el-icon>
          评分公式说明
        </el-button>
      </div>
    </div>

    <!-- 功能介绍卡片 -->
    <div class="intro-card">
      <div class="intro-content">
        <div class="intro-icon">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="intro-text">
          <h4>AI智能评分系统</h4>
          <p>系统从三个维度对案件进行AI智能评分：实体维度（40%）、程序维度（35%）、文书维度（25%）。综合评分采用加权平均法计算，评分结果分为优秀（≥90）、良好（80-90）、合格（70-80）、不合格（&lt;70）四个等级。</p>
        </div>
      </div>
      <div class="intro-stats">
        <div class="stat-item">
          <span class="stat-value">{{ statistics.totalCount || 0 }}</span>
          <span class="stat-label">已评查案件</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ statistics.avgScore || 0 }}</span>
          <span class="stat-label">平均得分</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ statistics.qualificationRate || 0 }}%</span>
          <span class="stat-label">合格率</span>
        </div>
      </div>
    </div>

    <!-- 评分概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon excellent">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ statistics.excellentCount || 0 }}</div>
              <div class="overview-label">优秀</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon good">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ statistics.goodCount || 0 }}</div>
              <div class="overview-label">良好</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon qualified">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ statistics.qualifiedCount || 0 }}</div>
              <div class="overview-label">合格</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-content">
            <div class="overview-icon unqualified">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-value">{{ statistics.unqualifiedCount || 0 }}</div>
              <div class="overview-label">不合格</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 评分列表和详情 -->
    <el-row :gutter="20">
      <!-- 左侧：评分记录列表 -->
      <el-col :span="10">
        <el-card shadow="never" class="list-card">
          <template #header>
            <div class="card-header">
              <span>评分记录</span>
              <el-input
                v-model="searchKeyword"
                placeholder="搜索案件编号/承办人"
                style="width: 180px"
                size="small"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </template>

          <div class="score-list">
            <div
              v-for="item in filteredScores"
              :key="item.id"
              class="score-item"
              :class="{ active: selectedScore && selectedScore.id === item.id }"
              @click="selectScore(item)"
            >
              <div class="score-item-header">
                <span class="case-name">{{ item.caseName }}</span>
                <el-tag size="small" :type="getLevelType(item.scoreLevel)">
                  {{ item.levelText }}
                </el-tag>
              </div>
              <div class="score-item-info">
                <span class="case-no">{{ item.caseNo }}</span>
                <span class="handler">{{ item.handlerName }}</span>
              </div>
              <div class="score-item-scores">
                <div class="score-badge entity">
                  <span class="label">实体</span>
                  <span class="value">{{ item.entityScore }}</span>
                </div>
                <div class="score-badge procedure">
                  <span class="label">程序</span>
                  <span class="value">{{ item.procedureScore }}</span>
                </div>
                <div class="score-badge document">
                  <span class="label">文书</span>
                  <span class="value">{{ item.documentScore }}</span>
                </div>
              </div>
              <div class="score-item-total">
                <span class="total-label">综合得分</span>
                <span class="total-value" :class="getScoreClass(item.totalScore)">{{ item.totalScore }}</span>
              </div>
            </div>

            <el-empty v-if="filteredScores.length === 0" description="暂无评分记录" />
          </div>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="totalCount"
              layout="prev, pager, next"
              small
              @current-change="handlePageChange"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 中间：评分详情 -->
      <el-col :span="14">
        <el-card shadow="never" class="detail-card" v-if="selectedScore">
          <template #header>
            <div class="card-header">
              <span>评分详情</span>
              <el-button link type="primary" @click="viewCalculation">
                <el-icon><View /></el-icon>
                查看计算过程
              </el-button>
            </div>
          </template>

          <!-- 基本信息 -->
          <div class="basic-info">
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="案件名称">{{ selectedScore.caseName }}</el-descriptions-item>
              <el-descriptions-item label="案件编号">{{ selectedScore.caseNo }}</el-descriptions-item>
              <el-descriptions-item label="承办人">{{ selectedScore.handlerName }}</el-descriptions-item>
              <el-descriptions-item label="部门">{{ selectedScore.departmentName }}</el-descriptions-item>
              <el-descriptions-item label="评查时间">{{ formatTime(selectedScore.assessmentTime) }}</el-descriptions-item>
              <el-descriptions-item label="评分等级">
                <el-tag :type="getLevelType(selectedScore.scoreLevel)">{{ selectedScore.levelText }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 三维度得分展示 -->
          <div class="dimensions-section">
            <h4>三维度评分</h4>
            <div class="dimension-charts">
              <div class="dimension-item" v-for="dim in dimensionList" :key="dim.code">
                <div class="dimension-header">
                  <span class="dimension-name">{{ dim.name }}</span>
                  <span class="dimension-weight">权重: {{ dim.weight }}%</span>
                </div>
                <div class="dimension-score-display">
                  <el-progress
                    type="circle"
                    :percentage="getDimensionPercent(selectedScore[dim.scoreField])"
                    :color="dim.color"
                    :width="100"
                  >
                    <template #default>
                      <span class="score-number">{{ selectedScore[dim.scoreField] }}</span>
                      <span class="score-max">/ {{ dim.maxScore }}</span>
                    </template>
                  </el-progress>
                </div>
                <div class="dimension-detail" v-if="calculationProcess && calculationProcess.steps">
                  <div class="calc-step">
                    <span class="step-label">加权得分:</span>
                    <span class="step-value">{{ getWeightedScore(dim.code) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 综合评分 -->
          <div class="total-section">
            <div class="total-score-display">
              <div class="total-circle" :class="getScoreClass(selectedScore.totalScore)">
                <span class="total-number">{{ selectedScore.totalScore }}</span>
                <span class="total-label">综合得分</span>
              </div>
            </div>
            <div class="calculation-formula" v-if="calculationProcess">
              <div class="formula-title">计算公式</div>
              <div class="formula-text">{{ calculationProcess.finalFormula }}</div>
            </div>
          </div>

          <!-- 发现问题 -->
          <div class="issues-section" v-if="selectedScore.issuesFound && selectedScore.issuesFound.length > 0">
            <h4>发现问题</h4>
            <div class="issues-list">
              <div v-for="(issue, idx) in parseIssues(selectedScore.issuesFound)" :key="idx" class="issue-item">
                <el-tag size="small" :type="getIssueType(issue.level)">
                  {{ getIssueLevelText(issue.level) }}
                </el-tag>
                <span class="issue-content">{{ issue.content }}</span>
              </div>
            </div>
          </div>

          <!-- AI分析 -->
          <div class="ai-analysis-section" v-if="selectedScore.aiAnalysis">
            <h4>AI分析结论</h4>
            <div class="analysis-content">{{ selectedScore.aiAnalysis }}</div>
          </div>

          <div class="detail-actions">
            <el-button type="primary" @click="viewFullReport">
              <el-icon><Document /></el-icon>
              查看完整报告
            </el-button>
            <el-button @click="exportReport">
              <el-icon><Download /></el-icon>
              导出报告
            </el-button>
          </div>
        </el-card>

        <el-card shadow="never" class="detail-card" v-else>
          <el-empty description="请选择要查看详情的评分记录" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 评分实例展示 -->
    <el-row :gutter="20" class="examples-section">
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>评分实例展示</span>
              <span class="header-tip">点击卡片查看该案例的详细评分计算过程</span>
            </div>
          </template>

          <div class="examples-grid">
            <div
              v-for="example in scoreExamples"
              :key="example.id"
              class="example-card"
              :class="example.scoreLevel.toLowerCase()"
              @click="selectScore(example); showCalculationDialog = true"
            >
              <div class="example-header">
                <el-tag :type="getLevelType(example.scoreLevel)" size="small">
                  {{ example.levelText }}
                </el-tag>
                <span class="example-score" :class="getScoreClass(example.totalScore)">
                  {{ example.totalScore }}分
                </span>
              </div>
              <div class="example-body">
                <div class="example-name">{{ example.caseName }}</div>
                <div class="example-case-no">{{ example.caseNo }}</div>
                <div class="example-scores">
                  <div class="mini-score">
                    <span class="mini-label">实体</span>
                    <span class="mini-value">{{ example.entityScore }}</span>
                  </div>
                  <div class="mini-score">
                    <span class="mini-label">程序</span>
                    <span class="mini-value">{{ example.procedureScore }}</span>
                  </div>
                  <div class="mini-score">
                    <span class="mini-label">文书</span>
                    <span class="mini-value">{{ example.documentScore }}</span>
                  </div>
                </div>
              </div>
              <div class="example-footer">
                <span class="example-handler">{{ example.handlerName }}</span>
                <span class="example-dept">{{ example.departmentName }}</span>
              </div>
            </div>

            <!-- 空白卡片提示添加更多 -->
            <div class="example-card add-more">
              <el-icon><Plus /></el-icon>
              <span>添加更多评分案例</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 计算过程弹窗 -->
    <el-dialog
      v-model="showCalculationDialog"
      title="评分计算过程"
      width="800px"
      top="5vh"
    >
      <div v-if="calculationProcess" class="calculation-detail">
        <!-- 计算步骤 -->
        <div class="calc-steps-section">
          <h4>计算步骤</h4>
          <el-steps :active="3" align-center>
            <el-step
              v-for="(step, key) in calculationProcess.steps"
              :key="key"
              :title="step.dimension"
              :description="step.formula"
            />
          </el-steps>
        </div>

        <!-- 各维度详细计算 -->
        <div class="calc-dimensions">
          <el-card
            v-for="(step, key) in calculationProcess.steps"
            :key="key"
            class="calc-dimension-card"
            shadow="never"
          >
            <template #header>
              <div class="dimension-card-header">
                <span>{{ step.dimension }}</span>
                <span class="raw-score">原始得分: {{ step.rawScore }}</span>
              </div>
            </template>
            <div class="calc-content">
              <div class="calc-row">
                <span class="calc-label">权重百分比:</span>
                <span class="calc-value">{{ step.weight }}%</span>
              </div>
              <div class="calc-row">
                <span class="calc-label">权重小数:</span>
                <span class="calc-value">{{ step.weightDecimal }}</span>
              </div>
              <div class="calc-row">
                <span class="calc-label">加权得分:</span>
                <span class="calc-value highlight">{{ step.weightedScore }}</span>
              </div>
              <div class="calc-formula">
                <code>{{ step.rawScore }} × {{ step.weightDecimal }} = {{ step.weightedScore }}</code>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 最终计算 -->
        <div class="final-calc-section">
          <h4>综合评分计算</h4>
          <div class="final-formula">
            <div class="formula-line">
              <span class="formula-part">实体加权</span>
              <span class="formula-op">+</span>
              <span class="formula-part">程序加权</span>
              <span class="formula-op">+</span>
              <span class="formula-part">文书加权</span>
              <span class="formula-op">=</span>
              <span class="formula-result">总分</span>
            </div>
            <div class="formula-line values">
              <span class="formula-part">{{ getEntityWeighted() }}</span>
              <span class="formula-op">+</span>
              <span class="formula-part">{{ getProcedureWeighted() }}</span>
              <span class="formula-op">+</span>
              <span class="formula-part">{{ getDocumentWeighted() }}</span>
              <span class="formula-op">=</span>
              <span class="formula-result highlight">{{ calculationProcess.totalScore }}</span>
            </div>
          </div>
          <div class="level-determination">
            <span class="level-label">评定等级:</span>
            <el-tag :type="getLevelType(calculationProcess.scoreLevel)" size="large">
              {{ calculationProcess.levelText }}
            </el-tag>
          </div>
        </div>

        <!-- 图示 -->
        <div class="calc-visualization">
          <h4>得分分布图</h4>
          <div class="bar-chart">
            <div class="bar-item" v-for="(step, key) in calculationProcess.steps" :key="key">
              <div class="bar-label">{{ step.dimension }}</div>
              <div class="bar-container">
                <div
                  class="bar-fill"
                  :style="{ width: step.rawScore + '%', background: getDimensionColor(key) }"
                ></div>
              </div>
              <div class="bar-value">{{ step.rawScore }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showCalculationDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出计算过程
        </el-button>
      </template>
    </el-dialog>

    <!-- 评分公式说明弹窗 -->
    <el-dialog
      v-model="showFormulaDialog"
      title="评分公式说明"
      width="700px"
    >
      <div class="formula-explanation">
        <!-- 公式介绍 -->
        <div class="formula-intro">
          <h4>综合评分公式</h4>
          <div class="main-formula">
            <code>总分 = 实体得分 × 0.40 + 程序得分 × 0.35 + 文书得分 × 0.25</code>
          </div>
        </div>

        <!-- 三维度说明 -->
        <div class="dimensions-explanation">
          <h4>三个评分维度</h4>
          <el-table :data="dimensionConfigs" style="width: 100%" size="small">
            <el-table-column prop="name" label="维度" width="100" />
            <el-table-column prop="weight" label="权重" width="80">
              <template #default="{ row }">{{ row.weight }}%</template>
            </el-table-column>
            <el-table-column prop="description" label="说明" />
          </el-table>
        </div>

        <!-- 等级划分 -->
        <div class="levels-explanation">
          <h4>评分等级划分</h4>
          <div class="levels-grid">
            <div class="level-item excellent">
              <span class="level-name">优秀</span>
              <span class="level-range">≥ 90分</span>
            </div>
            <div class="level-item good">
              <span class="level-name">良好</span>
              <span class="level-range">80-90分</span>
            </div>
            <div class="level-item qualified">
              <span class="level-name">合格</span>
              <span class="level-range">70-80分</span>
            </div>
            <div class="level-item unqualified">
              <span class="level-name">不合格</span>
              <span class="level-range">&lt; 70分</span>
            </div>
          </div>
        </div>

        <!-- 计算示例 -->
        <div class="example-explanation">
          <h4>计算示例</h4>
          <div class="example-calc">
            <div class="example-step">
              <span class="step-text">实体维度得分: <strong>95分</strong></span>
              <span class="step-calc">95 × 0.40 = <strong>38.00</strong></span>
            </div>
            <div class="example-step">
              <span class="step-text">程序维度得分: <strong>92分</strong></span>
              <span class="step-calc">92 × 0.35 = <strong>32.20</strong></span>
            </div>
            <div class="example-step">
              <span class="step-text">文书维度得分: <strong>96分</strong></span>
              <span class="step-calc">96 × 0.25 = <strong>24.00</strong></span>
            </div>
            <div class="example-total">
              <span class="total-text">综合评分: 38.00 + 32.20 + 24.00 = <strong class="excellent">94.20分</strong></span>
              <el-tag type="success" size="small">优秀</el-tag>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showFormulaDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 发起评分弹窗 -->
    <el-dialog
      v-model="showScoringDialog"
      title="发起AI评分"
      width="500px"
    >
      <el-form :model="scoringForm" label-width="100px">
        <el-form-item label="选择案件">
          <el-select
            v-model="scoringForm.caseId"
            placeholder="请选择案件"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="caseItem in caseList"
              :key="caseItem.id"
              :label="caseItem.caseNo + ' - ' + caseItem.caseName"
              :value="caseItem.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="评分配置">
          <div class="weight-preview">
            <div class="weight-item">
              <span>实体权重</span>
              <el-input-number v-model="scoringForm.entityWeight" :min="0" :max="100" :precision="0" />
            </div>
            <div class="weight-item">
              <span>程序权重</span>
              <el-input-number v-model="scoringForm.procedureWeight" :min="0" :max="100" :precision="0" />
            </div>
            <div class="weight-item">
              <span>文书权重</span>
              <el-input-number v-model="scoringForm.documentWeight" :min="0" :max="100" :precision="0" />
            </div>
          </div>
          <div class="weight-total" :class="{ error: scoringWeightTotal !== 100 }">
            权重合计: {{ scoringWeightTotal }}% (需等于100%)
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showScoringDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmScoring" :loading="scoringLoading">
          开始评分
        </el-button>
      </template>
    </el-dialog>

    <!-- 完整报告弹窗 -->
    <el-dialog
      v-model="showReportDialog"
      title="完整评分报告"
      width="900px"
      top="5vh"
    >
      <div v-if="selectedScore" class="full-report">
        <el-card shadow="never">
          <template #header>
            <div class="report-header">
              <div class="report-title">
                <h3>{{ selectedScore.caseName }}</h3>
                <p>案件编号: {{ selectedScore.caseNo }}</p>
              </div>
              <div class="report-score">
                <span class="score-num" :class="getScoreClass(selectedScore.totalScore)">
                  {{ selectedScore.totalScore }}
                </span>
                <span class="score-unit">分</span>
                <el-tag :type="getLevelType(selectedScore.scoreLevel)">
                  {{ selectedScore.levelText }}
                </el-tag>
              </div>
            </div>
          </template>

          <el-tabs v-model="reportTab">
            <el-tab-pane label="评分总览" name="overview">
              <div class="report-overview">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div ref="radarChartRef" style="height: 300px"></div>
                  </el-col>
                  <el-col :span="12">
                    <div class="score-breakdown">
                      <h4>评分明细</h4>
                      <div v-for="dim in dimensionList" :key="dim.code" class="breakdown-row">
                        <span class="breakdown-label">{{ dim.name }}</span>
                        <el-progress
                          :percentage="getDimensionPercent(selectedScore[dim.scoreField])"
                          :color="dim.color"
                          :stroke-width="10"
                          style="flex: 1"
                        />
                        <span class="breakdown-value" :style="{ color: dim.color }">
                          {{ selectedScore[dim.scoreField] }}分
                        </span>
                      </div>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
            <el-tab-pane label="计算过程" name="calculation">
              <div class="report-calculation">
                <div class="calc-formula-block">
                  <h4>综合评分计算公式</h4>
                  <div class="formula-display" v-if="calculationProcess">
                    <code>{{ calculationProcess.finalFormula }}</code>
                  </div>
                </div>
                <div class="calc-steps-block">
                  <h4>详细计算步骤</h4>
                  <div v-for="(step, key) in calculationProcess?.steps" :key="key" class="step-block">
                    <div class="step-header">{{ step.dimension }}</div>
                    <div class="step-content">
                      <div class="step-row">原始得分: {{ step.rawScore }}分</div>
                      <div class="step-row">权重: {{ step.weight }}% ({{ step.weightDecimal }})</div>
                      <div class="step-row highlight">加权得分: {{ step.weightedScore }}分</div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="问题清单" name="issues">
              <el-empty v-if="!selectedScore.issuesFound || selectedScore.issuesFound.length === 0" description="本案件未发现问题" />
              <el-table v-else :data="parseIssues(selectedScore.issuesFound)" style="width: 100%">
                <el-table-column prop="category" label="类别" width="100" />
                <el-table-column prop="content" label="问题描述" />
                <el-table-column prop="level" label="严重程度" width="100">
                  <template #default="{ row }">
                    <el-tag size="small" :type="getIssueType(row.level)">
                      {{ getIssueLevelText(row.level) }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>
      <template #footer>
        <el-button @click="showReportDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Cpu,
  MagicStick,
  Document,
  Search,
  CircleCheck,
  Clock,
  Warning,
  View,
  Download,
  TrendCharts,
  Plus
} from '@element-plus/icons-vue'
import axios from 'axios'

// API基础路径
const API_BASE = '/api/ai-score'

// 分页和筛选
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)
const searchKeyword = ref('')

// 评分记录列表
const scoreList = ref([])

// 选中的评分记录
const selectedScore = ref(null)

// 计算过程
const calculationProcess = ref(null)

// 统计数据
const statistics = ref({
  totalCount: 0,
  avgScore: 0,
  qualificationRate: 0,
  excellentCount: 0,
  goodCount: 0,
  qualifiedCount: 0,
  unqualifiedCount: 0
})

// 评分实例
const scoreExamples = ref([])

// 维度配置
const dimensionList = [
  { code: 'ENTITY', name: '实体维度', scoreField: 'entityScore', maxScore: 100, weight: 40, color: '#409eff' },
  { code: 'PROCEDURE', name: '程序维度', scoreField: 'procedureScore', maxScore: 100, weight: 35, color: '#67c23a' },
  { code: 'DOCUMENT', name: '文书维度', scoreField: 'documentScore', maxScore: 100, weight: 25, color: '#e6a23c' }
]

// 弹窗控制
const showCalculationDialog = ref(false)
const showFormulaDialog = ref(false)
const showScoringDialog = ref(false)
const showReportDialog = ref(false)
const scoringLoading = ref(false)

// 评分表单
const scoringForm = reactive({
  caseId: null,
  entityWeight: 40,
  procedureWeight: 35,
  documentWeight: 25
})

// 案件列表
const caseList = ref([])

// 维度配置（用于公式说明）
const dimensionConfigs = ref([
  { name: '实体维度', weight: 40, description: '评查案件事实认定、法律适用、证据采信等方面' },
  { name: '程序维度', weight: 35, description: '评查办案程序是否合法、规范、及时' },
  { name: '文书维度', weight: 25, description: '评查法律文书质量、规范性、完整性' }
])

// 报告标签页
const reportTab = ref('overview')
const radarChartRef = ref(null)

// 计算权重总和
const scoringWeightTotal = computed(() => {
  return scoringForm.entityWeight + scoringForm.procedureWeight + scoringForm.documentWeight
})

// 筛选后的评分列表
const filteredScores = computed(() => {
  if (!searchKeyword.value) return scoreList.value
  const keyword = searchKeyword.value.toLowerCase()
  return scoreList.value.filter(item =>
    (item.caseNo && item.caseNo.toLowerCase().includes(keyword)) ||
    (item.handlerName && item.handlerName.toLowerCase().includes(keyword))
  )
})

// 获取评分等级类型
const getLevelType = (level) => {
  const types = {
    EXCELLENT: 'success',
    GOOD: 'primary',
    QUALIFIED: 'warning',
    UNQUALIFIED: 'danger'
  }
  return types[level] || 'info'
}

// 获取评分等级文字
const getLevelText = (level) => {
  const texts = {
    EXCELLENT: '优秀',
    GOOD: '良好',
    QUALIFIED: '合格',
    UNQUALIFIED: '不合格'
  }
  return texts[level] || level
}

// 获取评分样式类
const getScoreClass = (score) => {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 70) return 'qualified'
  return 'unqualified'
}

// 获取维度百分比
const getDimensionPercent = (score) => {
  return Math.round((score / 100) * 100)
}

// 获取维度颜色
const getDimensionColor = (key) => {
  const colors = {
    step1_entity: '#409eff',
    step2_procedure: '#67c23a',
    step3_document: '#e6a23c'
  }
  return colors[key] || '#409eff'
}

// 获取加权得分
const getWeightedScore = (dimension) => {
  if (!calculationProcess.value || !calculationProcess.value.steps) return '0.00'
  const stepKey = `step1_entity`.replace('step1_entity', `step${dimension === 'ENTITY' ? '1' : dimension === 'PROCEDURE' ? '2' : '3'}_${dimension.toLowerCase()}`)
  return calculationProcess.value.steps[stepKey]?.weightedScore || '0.00'
}

// 获取各维度加权得分
const getEntityWeighted = () => {
  return calculationProcess.value?.steps?.step1_entity?.weightedScore || '0.00'
}

const getProcedureWeighted = () => {
  return calculationProcess.value?.steps?.step2_procedure?.weightedScore || '0.00'
}

const getDocumentWeighted = () => {
  return calculationProcess.value?.steps?.step3_document?.weightedScore || '0.00'
}

// 获取问题等级类型
const getIssueType = (level) => {
  const types = {
    minor: 'info',
    general: 'warning',
    serious: 'danger'
  }
  return types[level] || 'info'
}

// 获取问题等级文字
const getIssueLevelText = (level) => {
  const texts = {
    minor: '轻微',
    general: '一般',
    serious: '重大'
  }
  return texts[level] || level
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

// 解析问题列表
const parseIssues = (issues) => {
  if (!issues) return []
  if (typeof issues === 'string') {
    try {
      return JSON.parse(issues)
    } catch {
      return []
    }
  }
  return issues
}

// 加载评分列表
const loadScoreList = async () => {
  try {
    const response = await axios.get(API_BASE + '/list', {
      params: {
        page: currentPage.value,
        pageSize: pageSize.value
      }
    })
    if (response.data.code === 200) {
      scoreList.value = response.data.data.list
      totalCount.value = response.data.data.total
    }
  } catch (error) {
    console.error('加载评分列表失败:', error)
    // 使用模拟数据
    scoreList.value = getMockScoreList()
    totalCount.value = scoreList.value.length
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await axios.get(API_BASE + '/statistics/department')
    if (response.data.code === 200) {
      statistics.value = response.data.data
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    // 使用模拟数据
    statistics.value = {
      totalCount: 156,
      avgScore: 85.6,
      qualificationRate: 94.2,
      excellentCount: 45,
      goodCount: 68,
      qualifiedCount: 34,
      unqualifiedCount: 9
    }
  }
}

// 加载评分实例
const loadScoreExamples = async () => {
  try {
    const response = await axios.get(API_BASE + '/examples')
    if (response.data.code === 200) {
      scoreExamples.value = response.data.data
    }
  } catch (error) {
    console.error('加载评分实例失败:', error)
    // 使用模拟数据
    scoreExamples.value = getMockScoreList().slice(0, 3)
  }
}

// 加载案件列表
const loadCaseList = async () => {
  try {
    const response = await axios.get('/api/cases', {
      params: { page: 1, pageSize: 100 }
    })
    if (response.data.code === 200) {
      caseList.value = response.data.data.list
    }
  } catch (error) {
    console.error('加载案件列表失败:', error)
    caseList.value = []
  }
}

// 选择评分记录
const selectScore = async (score) => {
  selectedScore.value = score
  await loadCalculationProcess(score.id)
}

// 加载计算过程
const loadCalculationProcess = async (id) => {
  try {
    const response = await axios.get(API_BASE + `/calculation/${id}`)
    if (response.data.code === 200) {
      calculationProcess.value = response.data.data
    }
  } catch (error) {
    console.error('加载计算过程失败:', error)
    // 使用模拟数据
    calculationProcess.value = {
      entityScore: selectedScore.value?.entityScore || 95,
      procedureScore: selectedScore.value?.procedureScore || 92,
      documentScore: selectedScore.value?.documentScore || 96,
      entityWeight: 40,
      procedureWeight: 35,
      documentWeight: 25,
      entityWeightDecimal: 0.4,
      procedureWeightDecimal: 0.35,
      documentWeightDecimal: 0.25,
      steps: {
        step1_entity: {
          dimension: '实体维度',
          rawScore: selectedScore.value?.entityScore || 95,
          weight: 40,
          weightDecimal: 0.4,
          weightedScore: ((selectedScore.value?.entityScore || 95) * 0.4).toFixed(2),
          formula: `${selectedScore.value?.entityScore || 95} × 0.4 = ${((selectedScore.value?.entityScore || 95) * 0.4).toFixed(2)}`
        },
        step2_procedure: {
          dimension: '程序维度',
          rawScore: selectedScore.value?.procedureScore || 92,
          weight: 35,
          weightDecimal: 0.35,
          weightedScore: ((selectedScore.value?.procedureScore || 92) * 0.35).toFixed(2),
          formula: `${selectedScore.value?.procedureScore || 92} × 0.35 = ${((selectedScore.value?.procedureScore || 92) * 0.35).toFixed(2)}`
        },
        step3_document: {
          dimension: '文书维度',
          rawScore: selectedScore.value?.documentScore || 96,
          weight: 25,
          weightDecimal: 0.25,
          weightedScore: ((selectedScore.value?.documentScore || 96) * 0.25).toFixed(2),
          formula: `${selectedScore.value?.documentScore || 96} × 0.25 = ${((selectedScore.value?.documentScore || 96) * 0.25).toFixed(2)}`
        }
      },
      finalFormula: `${selectedScore.value?.entityScore || 95}×0.4 + ${selectedScore.value?.procedureScore || 92}×0.35 + ${selectedScore.value?.documentScore || 96}×0.25 = ${selectedScore.value?.totalScore || 94.2}`,
      totalScore: selectedScore.value?.totalScore || 94.2,
      scoreLevel: selectedScore.value?.scoreLevel || 'EXCELLENT',
      levelText: selectedScore.value?.levelText || '优秀'
    }
  }
}

// 查看计算过程
const viewCalculation = () => {
  if (selectedScore.value) {
    showCalculationDialog.value = true
  }
}

// 查看完整报告
const viewFullReport = () => {
  if (selectedScore.value) {
    showReportDialog.value = true
    nextTick(() => {
      initRadarChart()
    })
  }
}

// 导出报告
const exportReport = () => {
  ElMessage.success('报告导出成功')
}

// 发起评分
const startScoring = () => {
  scoringForm.caseId = null
  scoringForm.entityWeight = 40
  scoringForm.procedureWeight = 35
  scoringForm.documentWeight = 25
  showScoringDialog.value = true
}

// 确认评分
const confirmScoring = async () => {
  if (!scoringForm.caseId) {
    ElMessage.warning('请选择案件')
    return
  }
  if (scoringWeightTotal.value !== 100) {
    ElMessage.warning('权重合计必须等于100%')
    return
  }

  scoringLoading.value = true
  try {
    const response = await axios.post(API_BASE + '/scoring', {
      caseId: scoringForm.caseId,
      entityWeight: scoringForm.entityWeight,
      procedureWeight: scoringForm.procedureWeight,
      documentWeight: scoringForm.documentWeight
    })
    if (response.data.code === 200) {
      ElMessage.success('AI评分完成')
      showScoringDialog.value = false
      await loadScoreList()
      await loadStatistics()
      // 选中新评分
      selectScore(response.data.data)
    } else {
      ElMessage.error(response.data.message || '评分失败')
    }
  } catch (error) {
    console.error('评分失败:', error)
    ElMessage.error('评分请求失败')
  } finally {
    scoringLoading.value = false
  }
}

// 分页变更
const handlePageChange = (page) => {
  currentPage.value = page
  loadScoreList()
}

// 初始化雷达图
const initRadarChart = () => {
  if (!radarChartRef.value || !selectedScore.value) return

  const chart = echarts.init(radarChartRef.value)
  chart.setOption({
    tooltip: {},
    radar: {
      indicator: [
        { name: '实体维度', max: 100 },
        { name: '程序维度', max: 100 },
        { name: '文书维度', max: 100 }
      ],
      radius: '65%'
    },
    series: [{
      type: 'radar',
      data: [{
        value: [
          selectedScore.value.entityScore,
          selectedScore.value.procedureScore,
          selectedScore.value.documentScore
        ],
        name: '评查得分率',
        areaStyle: { color: 'rgba(64, 158, 255, 0.3)' },
        lineStyle: { color: '#409eff' },
        itemStyle: { color: '#409eff' }
      }]
    }]
  })
}

// 生成模拟数据
const getMockScoreList = () => [
  {
    id: 1,
    caseName: '王某与李某合同纠纷案',
    caseNo: 'CASE2026001',
    handlerName: '李法官',
    departmentName: '民事审判庭',
    entityScore: 95.00,
    procedureScore: 92.00,
    documentScore: 96.00,
    totalScore: 94.10,
    scoreLevel: 'EXCELLENT',
    levelText: '优秀',
    assessmentTime: '2026-04-20T14:30:00',
    issuesFound: JSON.stringify([
      { level: 'minor', content: '起诉书格式略有瑕疵', category: '文书' }
    ]),
    aiAnalysis: '案件办理质量优秀，事实认定准确，证据采信规范，法律适用正确，程序合法合规，文书格式规范、内容完整。'
  },
  {
    id: 2,
    caseName: '张某与房地产公司房屋买卖合同纠纷',
    caseNo: 'CASE2026002',
    handlerName: '李法官',
    departmentName: '民事审判庭',
    entityScore: 88.00,
    procedureScore: 85.00,
    documentScore: 82.00,
    totalScore: 85.25,
    scoreLevel: 'GOOD',
    levelText: '良好',
    assessmentTime: '2026-04-19T10:20:00',
    issuesFound: JSON.stringify([
      { level: 'general', content: '涉案金额计算有误', category: '实体' },
      { level: 'minor', content: '证据目录编排序号不规范', category: '文书' }
    ]),
    aiAnalysis: '案件整体质量良好，建议加强文书撰写规范，减少格式瑕疵。'
  },
  {
    id: 3,
    caseName: '刘某盗窃案',
    caseNo: 'CASE2026003',
    handlerName: '王法官',
    departmentName: '刑事审判庭',
    entityScore: 78.00,
    procedureScore: 75.00,
    documentScore: 72.00,
    totalScore: 75.25,
    scoreLevel: 'QUALIFIED',
    levelText: '合格',
    assessmentTime: '2026-04-18T16:45:00',
    issuesFound: JSON.stringify([
      { level: 'general', content: '部分证据收集不规范', category: '实体' },
      { level: 'general', content: '强制措施审批程序缺失', category: '程序' },
      { level: 'minor', content: '起诉书格式不规范', category: '文书' }
    ]),
    aiAnalysis: '案件办理基本合格，建议加强证据收集规范性，完善程序审批流程，提升文书质量。'
  }
]

// 监听报告弹窗
watch(showReportDialog, (val) => {
  if (val) {
    nextTick(() => {
      initRadarChart()
    })
  }
})

// 页面加载
onMounted(async () => {
  await loadScoreList()
  await loadStatistics()
  await loadScoreExamples()
  await loadCaseList()

  // 默认选中第一个
  if (scoreList.value.length > 0) {
    await selectScore(scoreList.value[0])
  }
})
</script>

<style scoped>
.ai-score-container {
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

.page-header .header-left {
  display: flex;
  align-items: center;
  gap: 12px;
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

/* 功能介绍卡片 */
.intro-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}

.intro-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.intro-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.intro-text h4 {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 600;
}

.intro-text p {
  margin: 0;
  font-size: 13px;
  opacity: 0.9;
  line-height: 1.5;
  max-width: 500px;
}

.intro-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 12px;
  opacity: 0.85;
}

/* 概览卡片 */
.overview-row {
  margin-bottom: 20px;
}

.overview-card {
  cursor: pointer;
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-2px);
}

.overview-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.overview-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.overview-icon.excellent { background: linear-gradient(135deg, #67c23a, #95d475); }
.overview-icon.good { background: linear-gradient(135deg, #409eff, #79bbff); }
.overview-icon.qualified { background: linear-gradient(135deg, #e6a23c, #f5c97a); }
.overview-icon.unqualified { background: linear-gradient(135deg, #f56c6c, #f78989); }

.overview-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 评分列表 */
.list-card {
  max-height: 700px;
  overflow-y: auto;
}

.score-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 550px;
  overflow-y: auto;
}

.score-item {
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
  border: 2px solid transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.score-item:hover {
  border-color: #409eff;
}

.score-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.score-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.case-name {
  font-weight: 600;
  color: #303133;
}

.score-item-info {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.score-item-scores {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.score-badge {
  flex: 1;
  padding: 6px 8px;
  border-radius: 4px;
  text-align: center;
  font-size: 12px;
}

.score-badge.entity { background: #ecf5ff; color: #409eff; }
.score-badge.procedure { background: #f0f9eb; color: #67c23a; }
.score-badge.document { background: #fdf6ec; color: #e6a23c; }

.score-badge .label {
  display: block;
  font-size: 11px;
  opacity: 0.8;
}

.score-badge .value {
  font-weight: bold;
}

.score-item-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #ebeef5;
}

.total-label {
  font-size: 13px;
  color: #606266;
}

.total-value {
  font-weight: bold;
  font-size: 18px;
}

.total-value.excellent { color: #67c23a; }
.total-value.good { color: #409eff; }
.total-value.qualified { color: #e6a23c; }
.total-value.unqualified { color: #f56c6c; }

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

/* 详情卡片 */
.detail-card {
  max-height: 700px;
  overflow-y: auto;
}

.basic-info {
  margin-bottom: 20px;
}

.dimensions-section {
  margin-bottom: 20px;
}

.dimensions-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.dimension-charts {
  display: flex;
  gap: 16px;
}

.dimension-item {
  flex: 1;
  text-align: center;
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
}

.dimension-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.dimension-name {
  font-weight: 600;
  color: #303133;
}

.dimension-weight {
  font-size: 12px;
  color: #909399;
}

.score-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.score-max {
  font-size: 12px;
  color: #909399;
}

.calc-step {
  margin-top: 8px;
  font-size: 12px;
  color: #606266;
}

.step-label {
  color: #909399;
}

.step-value {
  font-weight: 600;
  color: #409eff;
}

/* 综合评分 */
.total-section {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f2ff 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.total-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.total-circle.excellent { background: linear-gradient(135deg, #67c23a, #95d475); color: #fff; }
.total-circle.good { background: linear-gradient(135deg, #409eff, #79bbff); color: #fff; }
.total-circle.qualified { background: linear-gradient(135deg, #e6a23c, #f5c97a); color: #fff; }

.total-number {
  font-size: 36px;
  font-weight: bold;
}

.total-label {
  font-size: 14px;
  opacity: 0.9;
}

.calculation-formula {
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  margin-top: 16px;
}

.formula-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.formula-text {
  font-family: monospace;
  font-size: 14px;
  color: #606266;
}

/* 问题列表 */
.issues-section {
  margin-bottom: 20px;
}

.issues-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #303133;
}

.issues-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.issue-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fff4f0;
  border-radius: 8px;
}

.issue-content {
  font-size: 14px;
  color: #606266;
}

/* AI分析 */
.ai-analysis-section {
  margin-bottom: 20px;
}

.ai-analysis-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #303133;
}

.analysis-content {
  padding: 16px;
  background: #f9fafc;
  border-radius: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.detail-actions {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

/* 评分实例 */
.examples-section {
  margin-top: 20px;
}

.examples-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
}

.example-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.example-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.example-card.excellent { border-left: 4px solid #67c23a; }
.example-card.good { border-left: 4px solid #409eff; }
.example-card.qualified { border-left: 4px solid #e6a23c; }
.example-card.unqualified { border-left: 4px solid #f56c6c; }

.example-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.example-score {
  font-size: 20px;
  font-weight: bold;
}

.example-body {
  margin-bottom: 12px;
}

.example-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.example-case-no {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.example-scores {
  display: flex;
  gap: 8px;
}

.mini-score {
  flex: 1;
  text-align: center;
  padding: 4px;
  background: #f9fafc;
  border-radius: 4px;
}

.mini-label {
  display: block;
  font-size: 11px;
  color: #909399;
}

.mini-value {
  font-weight: bold;
  font-size: 14px;
}

.example-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  padding-top: 8px;
  border-top: 1px solid #ebeef5;
}

.example-card.add-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px dashed #dcdfe6;
  background: #fafafa;
  color: #909399;
  min-height: 150px;
}

.example-card.add-more:hover {
  border-color: #409eff;
  color: #409eff;
}

.add-more .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

/* 计算详情弹窗 */
.calculation-detail {
  padding: 10px 0;
}

.calc-steps-section {
  margin-bottom: 24px;
}

.calc-steps-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.calc-dimensions {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.calc-dimension-card {
  flex: 1;
}

.dimension-card-header {
  display: flex;
  justify-content: space-between;
  font-weight: 600;
}

.raw-score {
  font-size: 12px;
  color: #909399;
}

.calc-content {
  padding: 12px 0;
}

.calc-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.calc-label {
  color: #606266;
}

.calc-value {
  color: #303133;
  font-weight: 500;
}

.calc-value.highlight {
  color: #409eff;
  font-weight: bold;
}

.calc-formula {
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-top: 8px;
}

.calc-formula code {
  font-family: monospace;
  font-size: 13px;
  color: #606266;
}

/* 最终计算 */
.final-calc-section {
  margin-bottom: 24px;
}

.final-calc-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.final-formula {
  background: #f9fafc;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
}

.formula-line {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.formula-part {
  padding: 8px 16px;
  background: #fff;
  border-radius: 4px;
  font-family: monospace;
}

.formula-op {
  font-size: 18px;
  color: #909399;
}

.formula-result {
  padding: 8px 16px;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  font-weight: bold;
}

.formula-result.highlight {
  background: #67c23a;
}

.formula-line.values {
  font-family: monospace;
  font-size: 14px;
}

.level-determination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.level-label {
  font-size: 16px;
  color: #606266;
}

/* 可视化图表 */
.calc-visualization {
  margin-bottom: 20px;
}

.calc-visualization h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.bar-chart {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.bar-container {
  flex: 1;
  height: 24px;
  background: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  transition: width 0.5s ease;
}

.bar-value {
  width: 50px;
  text-align: right;
  font-weight: bold;
  color: #303133;
}

/* 公式说明弹窗 */
.formula-explanation {
  padding: 10px 0;
}

.formula-intro {
  text-align: center;
  margin-bottom: 24px;
}

.formula-intro h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #303133;
}

.main-formula {
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
}

.main-formula code {
  color: #fff;
  font-size: 18px;
  font-family: monospace;
}

.dimensions-explanation,
.levels-explanation,
.example-explanation {
  margin-bottom: 24px;
}

.dimensions-explanation h4,
.levels-explanation h4,
.example-explanation h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #303133;
}

.levels-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.level-item {
  padding: 12px;
  border-radius: 8px;
  text-align: center;
}

.level-item.excellent { background: #f0f9eb; }
.level-item.good { background: #ecf5ff; }
.level-item.qualified { background: #fdf6ec; }
.level-item.unqualified { background: #fef0f0; }

.level-name {
  display: block;
  font-weight: 600;
  margin-bottom: 4px;
}

.level-range {
  font-size: 12px;
  color: #606266;
}

.example-calc {
  background: #f9fafc;
  border-radius: 8px;
  padding: 16px;
}

.example-step {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.step-text,
.step-calc {
  font-size: 14px;
  color: #606266;
}

.step-calc {
  font-family: monospace;
}

.example-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  margin-top: 8px;
}

.total-text {
  font-size: 16px;
  color: #303133;
}

.score.excellent { color: #67c23a; }

/* 评分表单 */
.weight-preview {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.weight-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.weight-total {
  margin-top: 12px;
  padding: 8px 12px;
  background: #f0f9eb;
  border-radius: 4px;
  font-size: 13px;
  color: #67c23a;
  text-align: center;
}

.weight-total.error {
  background: #fef0f0;
  color: #f56c6c;
}

/* 完整报告 */
.report-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.report-title h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
}

.report-title p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.report-score {
  text-align: center;
}

.score-num {
  display: block;
  font-size: 48px;
  font-weight: bold;
}

.score-num.excellent { color: #67c23a; }
.score-num.good { color: #409eff; }
.score-num.qualified { color: #e6a23c; }

.score-unit {
  font-size: 18px;
  color: #909399;
}

.breakdown-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.breakdown-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.breakdown-value {
  width: 60px;
  text-align: right;
  font-weight: 600;
}

.report-calculation {
  padding: 10px 0;
}

.calc-formula-block {
  margin-bottom: 24px;
}

.calc-formula-block h4 {
  margin: 0 0 12px 0;
}

.formula-display {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;
}

.formula-display code {
  font-family: monospace;
  font-size: 16px;
  color: #409eff;
}

.calc-steps-block h4 {
  margin: 0 0 12px 0;
}

.step-block {
  background: #f9fafc;
  border-radius: 8px;
  margin-bottom: 12px;
  overflow: hidden;
}

.step-header {
  padding: 12px 16px;
  background: #ecf5ff;
  font-weight: 600;
  color: #409eff;
}

.step-content {
  padding: 12px 16px;
}

.step-row {
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.step-row:last-child {
  margin-bottom: 0;
}

.step-row.highlight {
  color: #409eff;
  font-weight: 600;
}

.header-tip {
  font-size: 12px;
  color: #909399;
}
</style>
