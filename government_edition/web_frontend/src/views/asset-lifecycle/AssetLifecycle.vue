<template>
  <div class="asset-lifecycle-container">
    <!-- 顶部统计概览 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Box /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(stats.totalAssets) }}</div>
              <div class="stat-label">财物总数</div>
              <div class="stat-trend up">
                <el-icon><Top /></el-icon>
                <span>{{ stats.assetGrowth }}%</span>
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card value">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Coin /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥ {{ formatNumber(stats.totalValue) }}</div>
              <div class="stat-label">财物总价值</div>
              <div class="stat-trend up">
                <el-icon><Top /></el-icon>
                <span>{{ stats.valueGrowth }}%</span>
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card pending">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingDisposal }}</div>
              <div class="stat-label">待处置财物</div>
              <div class="stat-sub">即将到期 {{ stats.expiringSoon }} 件</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card matched">
            <div class="stat-icon-wrapper">
              <el-icon class="stat-icon"><Connection /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥ {{ formatNumber(stats.matchedFunds) }}</div>
              <div class="stat-label">已匹配款项</div>
              <div class="stat-sub">未匹配 ¥ {{ formatNumber(stats.unmatchedFunds) }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 功能标签页 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="handleTabChange">
      <!-- 财物全流程管理 -->
      <el-tab-pane label="财物全流程" name="lifecycle">
        <div class="tab-content">
          <!-- 流程状态概览 -->
          <el-card class="flow-overview-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>全流程状态概览</span>
                <el-radio-group v-model="flowFilter" size="small">
                  <el-radio-button label="全部" />
                  <el-radio-button label="扣押中" />
                  <el-radio-button label="保管中" />
                  <el-radio-button label="待处置" />
                  <el-radio-button label="已处置" />
                </el-radio-group>
              </div>
            </template>
            <div class="flow-timeline">
              <div 
                v-for="(stage, index) in lifecycleStages" 
                :key="stage.code"
                class="flow-stage"
                :class="{ active: flowFilter === stage.name }"
              >
                <div class="stage-indicator" :style="{ background: stage.color }">
                  <el-icon><component :is="stage.icon" /></el-icon>
                </div>
                <div class="stage-info">
                  <div class="stage-name">{{ stage.name }}</div>
                  <div class="stage-count">{{ stage.count }} 件</div>
                  <div class="stage-value">¥ {{ formatNumber(stage.value) }}</div>
                </div>
                <div v-if="index < lifecycleStages.length - 1" class="stage-arrow">
                  <el-icon><ArrowRight /></el-icon>
                </div>
              </div>
            </div>
          </el-card>

          <!-- 搜索筛选 -->
          <el-card class="search-card" shadow="never">
            <el-form :inline="true" :model="searchForm" class="search-form">
              <el-form-item label="案件">
                <el-input 
                  v-model="searchForm.caseKeyword" 
                  placeholder="输入案号/当事人" 
                  clearable 
                  style="width: 200px"
                  @keyup.enter="handleSearch"
                />
              </el-form-item>
              <el-form-item label="财物类型">
                <el-select v-model="searchForm.assetType" placeholder="全部" clearable style="width: 150px">
                  <el-option label="资金" value="money" />
                  <el-option label="房产" value="property" />
                  <el-option label="车辆" value="vehicle" />
                  <el-option label="金银珠宝" value="jewelry" />
                  <el-option label="电子产品" value="electronics" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>
              <el-form-item label="当前状态">
                <el-select v-model="searchForm.currentStage" placeholder="全部" clearable style="width: 150px">
                  <el-option label="扣押" value="seized" />
                  <el-option label="保管" value="custody" />
                  <el-option label="移送" value="transfer" />
                  <el-option label="返还" value="returned" />
                  <el-option label="处置" value="disposed" />
                </el-select>
              </el-form-item>
              <el-form-item label="预警状态">
                <el-select v-model="searchForm.warningStatus" placeholder="全部" clearable style="width: 150px">
                  <el-option label="即将到期" value="expiring" />
                  <el-option label="已逾期" value="overdue" />
                  <el-option label="正常" value="normal" />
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
          <el-card class="asset-list-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>财物清单</span>
                <div class="header-actions">
                  <el-button type="success" size="small" @click="handleExport">
                    <el-icon><Download /></el-icon>
                    导出清单
                  </el-button>
                  <el-button type="primary" size="small" @click="handleCreate">
                    <el-icon><Plus /></el-icon>
                    新增财物
                  </el-button>
                </div>
              </div>
            </template>

            <el-table :data="assetList" v-loading="loading" stripe border>
              <el-table-column type="expand">
                <template #default="{ row }">
                  <div class="expand-content">
                    <el-steps :active="getStepActive(row.currentStage)" finish-status="success" align-center>
                      <el-step title="扣押" :description="row.seizureDate" />
                      <el-step title="保管" :description="row.custodyDate || '-'" />
                      <el-step title="移送" :description="row.transferDate || '-'" />
                      <el-step title="处置" :description="row.disposalDate || '-'" />
                    </el-steps>
                    <div class="expand-info">
                      <el-descriptions :column="3" border size="small">
                        <el-descriptions-item label="保管人">{{ row.custodian || '-' }}</el-descriptions-item>
                        <el-descriptions-item label="保管地点">{{ row.storageLocation || '-' }}</el-descriptions-item>
                        <el-descriptions-item label="处置期限">{{ row.disposalDeadline || '-' }}</el-descriptions-item>
                        <el-descriptions-item label="财物描述" :span="3">{{ row.description || '-' }}</el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="assetNo" label="财物编号" width="140" />
              <el-table-column prop="caseNo" label="关联案件" width="180">
                <template #default="{ row }">
                  <el-link type="primary" @click="goToCase(row.caseId)">
                    {{ row.caseNo }}
                  </el-link>
                </template>
              </el-table-column>
              <el-table-column prop="assetName" label="财物名称" width="200" show-overflow-tooltip />
              <el-table-column prop="assetType" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag size="small" :type="getAssetTypeTag(row.assetType)">
                    {{ getAssetTypeName(row.assetType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="value" label="预估价值" width="120" align="right">
                <template #default="{ row }">
                  <span class="money">¥ {{ formatNumber(row.value) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="currentStage" label="当前阶段" width="100">
                <template #default="{ row }">
                  <el-tag size="small" :type="getStageTagType(row.currentStage)">
                    {{ getStageName(row.currentStage) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="warningStatus" label="预警" width="100">
                <template #default="{ row }">
                  <el-tag v-if="row.warningStatus === 'overdue'" type="danger" size="small">
                    <el-icon><Warning /></el-icon>
                    已逾期
                  </el-tag>
                  <el-tag v-else-if="row.warningStatus === 'expiring'" type="warning" size="small">
                    <el-icon><Clock /></el-icon>
                    即将到期
                  </el-tag>
                  <span v-else class="normal-text">正常</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="handleView(row)">查看</el-button>
                  <el-button link type="warning" @click="handleUpdateStage(row)">变更</el-button>
                  <el-button link type="success" @click="handleTransfer(row)">移送</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="loadAssets"
              @current-change="loadAssets"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- 涉案款项管理 -->
      <el-tab-pane label="涉案款项" name="funds">
        <div class="tab-content">
          <!-- 款项统计 -->
          <el-card class="fund-stats-card" shadow="never">
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="fund-stat-item">
                  <div class="fund-stat-icon total"><el-icon><Coin /></el-icon></div>
                  <div class="fund-stat-info">
                    <div class="fund-stat-value">¥ {{ formatNumber(fundStats.totalAmount) }}</div>
                    <div class="fund-stat-label">涉案总金额</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="fund-stat-item">
                  <div class="fund-stat-icon today"><el-icon><Clock /></el-icon></div>
                  <div class="fund-stat-info">
                    <div class="fund-stat-value">{{ fundStats.todayCount }}</div>
                    <div class="fund-stat-label">今日到账</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="fund-stat-item">
                  <div class="fund-stat-icon auto"><el-icon><MagicStick /></el-icon></div>
                  <div class="fund-stat-info">
                    <div class="fund-stat-value">{{ fundStats.autoMatched }}</div>
                    <div class="fund-stat-label">自动匹配</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="fund-stat-item">
                  <div class="fund-stat-icon pending"><el-icon><QuestionFilled /></el-icon></div>
                  <div class="fund-stat-info">
                    <div class="fund-stat-value">{{ fundStats.pendingConfirm }}</div>
                    <div class="fund-stat-label">待确认</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </el-card>

          <!-- 款项筛选 -->
          <el-card class="fund-filter-card" shadow="never">
            <el-form :inline="true" :model="fundSearchForm">
              <el-form-item label="匹配状态">
                <el-select v-model="fundSearchForm.matchStatus" placeholder="全部" clearable style="width: 150px">
                  <el-option label="未匹配" value="UNMATCHED" />
                  <el-option label="自动匹配" value="AUTO_MATCHED" />
                  <el-option label="人工匹配" value="MANUAL_MATCHED" />
                  <el-option label="待确认" value="PENDING_CONFIRM" />
                  <el-option label="已确认" value="CONFIRMED" />
                </el-select>
              </el-form-item>
              <el-form-item label="银行">
                <el-select v-model="fundSearchForm.bankCode" placeholder="全部" clearable style="width: 150px">
                  <el-option label="工商银行" value="ICBC" />
                  <el-option label="农业银行" value="ABC" />
                  <el-option label="中国银行" value="BOC" />
                  <el-option label="建设银行" value="CCB" />
                </el-select>
              </el-form-item>
              <el-form-item label="时间范围">
                <el-date-picker
                  v-model="fundSearchForm.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  style="width: 240px"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleFundSearch">
                  <el-icon><Search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleFundReset">
                  <el-icon><Refresh /></el-icon>
                  重置
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 款项列表 -->
          <el-card class="fund-list-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>款项流水</span>
                <div class="header-actions">
                  <el-button type="success" size="small" @click="handleExportFunds">
                    <el-icon><Download /></el-icon>
                    导出
                  </el-button>
                  <el-button type="primary" size="small" @click="handleManualImport">
                    <el-icon><Upload /></el-icon>
                    手动导入
                  </el-button>
                </div>
              </div>
            </template>

            <el-table :data="fundList" v-loading="fundLoading" stripe border>
              <el-table-column prop="transactionNo" label="交易流水号" width="180" />
              <el-table-column prop="bankName" label="银行" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ row.bankName }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="amount" label="金额" width="130" align="right">
                <template #default="{ row }">
                  <span class="money">¥ {{ formatNumber(row.amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="arrivalTime" label="到账时间" width="160">
                <template #default="{ row }">
                  {{ formatDateTime(row.arrivalTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="purpose" label="附言/用途" min-width="180" show-overflow-tooltip />
              <el-table-column prop="matchStatus" label="匹配状态" width="110">
                <template #default="{ row }">
                  <el-tag size="small" :type="getMatchStatusType(row.matchStatus)">
                    {{ getMatchStatusName(row.matchStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="matchCaseNo" label="匹配案件" width="150">
                <template #default="{ row }">
                  <el-link v-if="row.matchCaseNo" type="primary" @click="goToCase(row.matchCaseId)">
                    {{ row.matchCaseNo }}
                  </el-link>
                  <el-tag v-else-if="row.matchStatus === 'UNMATCHED'" type="danger" size="small">待匹配</el-tag>
                  <span v-else class="text-muted">-</span>
                </template>
              </el-table-column>
              <el-table-column label="匹配置信度" width="100">
                <template #default="{ row }">
                  <span v-if="row.matchConfidence">
                    <el-progress 
                      :percentage="Math.round(row.matchConfidence * 100)" 
                      :color="getConfidenceColor(row.matchConfidence)"
                      :stroke-width="6"
                      :show-text="false"
                    />
                  </span>
                  <span v-else class="text-muted">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="handleViewFund(row)">查看</el-button>
                  <el-button 
                    v-if="['UNMATCHED', 'PENDING_CONFIRM'].includes(row.matchStatus)" 
                    link type="success" 
                    @click="handleMatchFund(row)"
                  >
                    匹配
                  </el-button>
                  <el-button 
                    v-if="row.matchStatus === 'AUTO_MATCHED'" 
                    link type="warning" 
                    @click="handleConfirmFund(row)"
                  >
                    确认
                  </el-button>
                  <el-button 
                    v-if="['AUTO_MATCHED', 'PENDING_CONFIRM'].includes(row.matchStatus)" 
                    link type="danger" 
                    @click="handleRejectFund(row)"
                  >
                    拒绝
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="fundPagination.page"
              v-model:page-size="fundPagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="fundPagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="loadFunds"
              @current-change="loadFunds"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- 可视化概览 -->
      <el-tab-pane label="可视化概览" name="overview">
        <div class="tab-content">
          <el-row :gutter="20">
            <!-- 财物类型分布 -->
            <el-col :span="12">
              <el-card class="chart-card" shadow="never">
                <template #header>
                  <span>财物类型分布</span>
                </template>
                <div ref="typeChartRef" class="chart-container"></div>
              </el-card>
            </el-col>
            <!-- 流程阶段分布 -->
            <el-col :span="12">
              <el-card class="chart-card" shadow="never">
                <template #header>
                  <span>流程阶段分布</span>
                </template>
                <div ref="stageChartRef" class="chart-container"></div>
              </el-card>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <!-- 月度财物价值趋势 -->
            <el-col :span="16">
              <el-card class="chart-card" shadow="never">
                <template #header>
                  <span>月度财物价值趋势</span>
                </template>
                <div ref="trendChartRef" class="chart-container-large"></div>
              </el-card>
            </el-col>
            <!-- 预警分布 -->
            <el-col :span="8">
              <el-card class="chart-card" shadow="never">
                <template #header>
                  <span>预警分布</span>
                </template>
                <div ref="warningChartRef" class="chart-container"></div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <!-- 账实核对 -->
      <el-tab-pane label="账实核对" name="reconciliation">
        <div class="tab-content">
          <el-card class="reconcile-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>财物台账与实际核对</span>
                <div class="header-actions">
                  <el-button type="primary" size="small" @click="handleRunReconciliation">
                    <el-icon><Refresh /></el-icon>
                    执行核对
                  </el-button>
                  <el-button type="success" size="small" @click="handleExportReconciliation">
                    <el-icon><Download /></el-icon>
                    导出报告
                  </el-button>
                </div>
              </div>
            </template>

            <!-- 核对结果摘要 -->
            <div class="reconcile-summary">
              <el-alert
                :title="`核对完成：共 ${reconcileResult.total} 条记录，其中一致 ${reconcileResult.match} 条，不一致 ${reconcileResult.mismatch} 条，待核实 ${reconcileResult.pending} 条`"
                :type="reconcileResult.mismatch > 0 ? 'warning' : 'success'"
                :closable="false"
                show-icon
              />
            </div>

            <el-table :data="reconcileList" v-loading="reconcileLoading" stripe border>
              <el-table-column prop="assetNo" label="财物编号" width="140" />
              <el-table-column prop="assetName" label="财物名称" width="200" show-overflow-tooltip />
              <el-table-column prop="caseNo" label="关联案件" width="160" />
              <el-table-column prop="ledgerValue" label="台账价值" width="120" align="right">
                <template #default="{ row }">
                  <span class="money">¥ {{ formatNumber(row.ledgerValue) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="actualValue" label="实际价值" width="120" align="right">
                <template #default="{ row }">
                  <span class="money">¥ {{ formatNumber(row.actualValue) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="difference" label="差异" width="100" align="right">
                <template #default="{ row }">
                  <span :class="row.difference !== 0 ? 'money-danger' : ''">
                    {{ row.difference === 0 ? '一致' : `¥ ${formatNumber(row.difference)}` }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="核对状态" width="100">
                <template #default="{ row }">
                  <el-tag size="small" :type="getReconcileStatusType(row.status)">
                    {{ getReconcileStatusName(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="lastCheckTime" label="最后核对时间" width="160" />
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button link type="primary" @click="handleViewReconcileDetail(row)">详情</el-button>
                  <el-button link type="warning" @click="handleConfirmReconcile(row)">确认</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="reconcilePagination.page"
              v-model:page-size="reconcilePagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="reconcilePagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="loadReconciliation"
              @current-change="loadReconciliation"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增/编辑财物对话框 -->
    <el-dialog
      v-model="assetDialogVisible"
      :title="assetDialogTitle"
      width="900px"
      :close-on-click-modal="false"
    >
      <el-form ref="assetFormRef" :model="assetForm" :rules="assetFormRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联案件" prop="caseId">
              <el-select v-model="assetForm.caseId" placeholder="请选择案件" filterable style="width: 100%">
                <el-option 
                  v-for="c in caseList" 
                  :key="c.id" 
                  :label="`${c.caseNo} - ${c.caseName}`" 
                  :value="c.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财物类型" prop="assetType">
              <el-select v-model="assetForm.assetType" placeholder="请选择" style="width: 100%">
                <el-option label="资金" value="money" />
                <el-option label="房产" value="property" />
                <el-option label="车辆" value="vehicle" />
                <el-option label="金银珠宝" value="jewelry" />
                <el-option label="电子产品" value="electronics" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="财物名称" prop="assetName">
          <el-input v-model="assetForm.assetName" placeholder="请输入财物名称" />
        </el-form-item>

        <el-form-item label="财物描述">
          <el-input v-model="assetForm.description" type="textarea" :rows="2" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="预估价值">
              <el-input-number v-model="assetForm.value" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="当前阶段" prop="currentStage">
              <el-select v-model="assetForm.currentStage" placeholder="请选择" style="width: 100%">
                <el-option label="扣押" value="seized" />
                <el-option label="保管" value="custody" />
                <el-option label="移送" value="transfer" />
                <el-option label="返还" value="returned" />
                <el-option label="处置" value="disposed" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="处置期限">
              <el-date-picker v-model="assetForm.disposalDeadline" type="date" placeholder="选择日期" style="width: 100%" />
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
            <el-form-item label="扣押日期">
              <el-date-picker v-model="assetForm.seizureDate" type="date" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联款项">
              <el-select v-model="assetForm.linkedFundId" placeholder="关联银行款项（可选）" clearable style="width: 100%">
                <el-option 
                  v-for="f in unlinkedFunds" 
                  :key="f.id" 
                  :label="`${f.transactionNo} - ¥${formatNumber(f.amount)}`" 
                  :value="f.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="assetDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAsset">确定</el-button>
      </template>
    </el-dialog>

    <!-- 变更阶段对话框 -->
    <el-dialog v-model="stageDialogVisible" title="变更财物阶段" width="500px">
      <el-form label-width="100px">
        <el-form-item label="财物名称">
          {{ currentAsset?.assetName }}
        </el-form-item>
        <el-form-item label="当前阶段">
          <el-tag :type="getStageTagType(currentAsset?.currentStage)">
            {{ getStageName(currentAsset?.currentStage) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新阶段" required>
          <el-select v-model="newStage" placeholder="请选择新阶段" style="width: 100%">
            <el-option label="扣押" value="seized" />
            <el-option label="保管" value="custody" />
            <el-option label="移送" value="transfer" />
            <el-option label="返还" value="returned" />
            <el-option label="处置" value="disposed" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更说明">
          <el-input v-model="stageRemark" type="textarea" :rows="3" placeholder="请输入变更说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stageDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitStage">确定</el-button>
      </template>
    </el-dialog>

    <!-- 款项详情对话框 -->
    <el-dialog v-model="fundDetailVisible" title="款项详情" width="700px">
      <div v-if="currentFund" class="fund-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="交易流水号">{{ currentFund.transactionNo }}</el-descriptions-item>
          <el-descriptions-item label="银行">{{ currentFund.bankName }}</el-descriptions-item>
          <el-descriptions-item label="金额">
            <span class="money-large">¥ {{ formatNumber(currentFund.amount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="币种">{{ currentFund.currency || '人民币' }}</el-descriptions-item>
          <el-descriptions-item label="收款账户">{{ currentFund.accountNo }}</el-descriptions-item>
          <el-descriptions-item label="账户名称">{{ currentFund.accountName }}</el-descriptions-item>
          <el-descriptions-item label="交易时间">
            {{ formatDateTime(currentFund.transactionTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="到账时间">
            {{ formatDateTime(currentFund.arrivalTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="用途/附言" :span="2">
            {{ currentFund.purpose || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="匹配状态">
            <el-tag :type="getMatchStatusType(currentFund.matchStatus)">
              {{ getMatchStatusName(currentFund.matchStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="匹配置信度" v-if="currentFund.matchConfidence">
            {{ Math.round(currentFund.matchConfidence * 100) }}%
          </el-descriptions-item>
          <el-descriptions-item label="匹配案件">
            <el-link v-if="currentFund.matchCaseNo" type="primary">
              {{ currentFund.matchCaseNo }}
            </el-link>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="fundDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 款项匹配对话框 -->
    <el-dialog v-model="fundMatchVisible" title="手动匹配案件" width="600px">
      <el-form :model="fundMatchForm" label-width="100px">
        <el-form-item label="交易流水">
          {{ fundMatchForm.transactionNo }}
        </el-form-item>
        <el-form-item label="金额">
          <span class="money">¥ {{ formatNumber(fundMatchForm.amount) }}</span>
        </el-form-item>
        <el-form-item label="搜索案件" required>
          <el-input 
            v-model="fundMatchForm.keywords" 
            placeholder="输入案号、当事人姓名等关键词搜索" 
            clearable
            @input="handleSearchCases"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="选择案件" v-if="caseSearchResults.length > 0">
          <el-radio-group v-model="fundMatchForm.selectedCaseId">
            <el-radio 
              v-for="item in caseSearchResults" 
              :key="item.caseId" 
              :label="item.caseId"
              style="display: block; margin-bottom: 8px"
            >
              <span>{{ item.caseNo }}</span>
              <span style="margin-left: 8px; color: #909399">{{ item.caseName }}</span>
              <el-tag v-if="item.defendantName" size="small" style="margin-left: 8px">
                {{ item.defendantName }}
              </el-tag>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="fundMatchForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fundMatchVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitFundMatch" :disabled="!fundMatchForm.selectedCaseId">
          确认匹配
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const router = useRouter()

// 状态
const activeTab = ref('lifecycle')
const loading = ref(false)
const fundLoading = ref(false)
const reconcileLoading = ref(false)
const flowFilter = ref('全部')

// 统计数据
const stats = reactive({
  totalAssets: 127,
  totalValue: 35800000,
  assetGrowth: 12.5,
  valueGrowth: 8.3,
  pendingDisposal: 23,
  expiringSoon: 5,
  matchedFunds: 28500000,
  unmatchedFunds: 7300000
})

// 流程阶段
const lifecycleStages = ref([
  { code: 'seized', name: '扣押', icon: 'Lock', color: '#409eff', count: 35, value: 8500000 },
  { code: 'custody', name: '保管', icon: 'Box', color: '#67c23a', count: 52, value: 15300000 },
  { code: 'transfer', name: '移送', icon: 'Van', color: '#e6a23c', count: 18, value: 5200000 },
  { code: 'returned', name: '返还', icon: 'RefreshLeft', color: '#909399', count: 12, value: 2800000 },
  { code: 'disposed', name: '处置', icon: 'Delete', color: '#f56c6c', count: 10, value: 4000000 }
])

// 款项统计
const fundStats = reactive({
  totalAmount: 35800000,
  todayCount: 5,
  autoMatched: 42,
  pendingConfirm: 8
})

// 搜索表单
const searchForm = reactive({
  caseKeyword: '',
  assetType: '',
  currentStage: '',
  warningStatus: ''
})

// 款项搜索表单
const fundSearchForm = reactive({
  matchStatus: '',
  bankCode: '',
  dateRange: null
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const fundPagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const reconcilePagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 财物列表
const assetList = ref([])
const caseList = ref([])
const unlinkedFunds = ref([])

// 款项列表
const fundList = ref([])
const caseSearchResults = ref([])

// 核对列表
const reconcileList = ref([])
const reconcileResult = reactive({
  total: 0,
  match: 0,
  mismatch: 0,
  pending: 0
})

// 对话框状态
const assetDialogVisible = ref(false)
const assetDialogTitle = ref('新增财物')
const stageDialogVisible = ref(false)
const fundDetailVisible = ref(false)
const fundMatchVisible = ref(false)

// 当前编辑的财物/款项
const currentAsset = ref(null)
const currentFund = ref(null)
const newStage = ref('')
const stageRemark = ref('')

// 财物表单
const assetFormRef = ref(null)
const assetForm = reactive({
  id: null,
  caseId: null,
  caseNo: '',
  caseName: '',
  assetName: '',
  assetType: '',
  description: '',
  value: 0,
  currentStage: '',
  disposalDeadline: '',
  custodian: '',
  storageLocation: '',
  seizureDate: '',
  linkedFundId: null
})

const assetFormRules = {
  caseId: [{ required: true, message: '请选择关联案件', trigger: 'change' }],
  assetType: [{ required: true, message: '请选择财物类型', trigger: 'change' }],
  assetName: [{ required: true, message: '请输入财物名称', trigger: 'blur' }],
  currentStage: [{ required: true, message: '请选择当前阶段', trigger: 'change' }]
}

// 款项匹配表单
const fundMatchForm = reactive({
  transactionId: null,
  transactionNo: '',
  amount: 0,
  keywords: '',
  selectedCaseId: null,
  remark: ''
})

// 图表引用
const typeChartRef = ref(null)
const stageChartRef = ref(null)
const trendChartRef = ref(null)
const warningChartRef = ref(null)

// 工具函数
const formatNumber = (num) => {
  if (!num) return '0'
  return Number(num).toLocaleString('zh-CN')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getAssetTypeName = (type) => {
  const map = {
    'money': '资金',
    'property': '房产',
    'vehicle': '车辆',
    'jewelry': '金银珠宝',
    'electronics': '电子产品',
    'other': '其他'
  }
  return map[type] || type
}

const getAssetTypeTag = (type) => {
  const map = {
    'money': '',
    'property': 'success',
    'vehicle': 'warning',
    'jewelry': 'danger',
    'electronics': 'info',
    'other': ''
  }
  return map[type] || ''
}

const getStageName = (stage) => {
  const map = {
    'seized': '扣押',
    'custody': '保管',
    'transfer': '移送',
    'returned': '返还',
    'disposed': '处置'
  }
  return map[stage] || stage
}

const getStageTagType = (stage) => {
  const map = {
    'seized': 'danger',
    'custody': 'warning',
    'transfer': 'primary',
    'returned': 'info',
    'disposed': 'success'
  }
  return map[stage] || ''
}

const getStepActive = (stage) => {
  const map = { 'seized': 0, 'custody': 1, 'transfer': 2, 'returned': 3, 'disposed': 4 }
  return map[stage] ?? 0
}

const getMatchStatusName = (status) => {
  const map = {
    'UNMATCHED': '未匹配',
    'AUTO_MATCHED': '自动匹配',
    'MANUAL_MATCHED': '人工匹配',
    'PENDING_CONFIRM': '待确认',
    'CONFIRMED': '已确认'
  }
  return map[status] || status
}

const getMatchStatusType = (status) => {
  const map = {
    'UNMATCHED': 'danger',
    'AUTO_MATCHED': 'warning',
    'MANUAL_MATCHED': 'primary',
    'PENDING_CONFIRM': 'warning',
    'CONFIRMED': 'success'
  }
  return map[status] || ''
}

const getConfidenceColor = (confidence) => {
  if (confidence >= 0.8) return '#67c23a'
  if (confidence >= 0.5) return '#e6a23c'
  return '#f56c6c'
}

const getReconcileStatusName = (status) => {
  const map = { 'match': '一致', 'mismatch': '不一致', 'pending': '待核实' }
  return map[status] || status
}

const getReconcileStatusType = (status) => {
  const map = { 'match': 'success', 'mismatch': 'danger', 'pending': 'warning' }
  return map[status] || ''
}

// 加载统计数据
const loadStatistics = async () => {
  // 模拟数据
  Object.assign(stats, {
    totalAssets: 127,
    totalValue: 35800000,
    assetGrowth: 12.5,
    valueGrowth: 8.3,
    pendingDisposal: 23,
    expiringSoon: 5,
    matchedFunds: 28500000,
    unmatchedFunds: 7300000
  })
}

// 加载财物列表
const loadAssets = async () => {
  loading.value = true
  try {
    // 模拟数据
    assetList.value = [
      {
        id: 1,
        assetNo: 'CW2026040001',
        caseId: 1,
        caseNo: '（2026）京朝刑初字第015号',
        caseName: '张三盗窃罪案',
        assetName: '涉案现金（工商银行账户）',
        assetType: 'money',
        value: 500000,
        currentStage: 'custody',
        warningStatus: 'normal',
        custodian: '王经理',
        storageLocation: '工商银行总行保管箱',
        seizureDate: '2026-01-20',
        custodyDate: '2026-01-25',
        disposalDeadline: '2026-07-20',
        description: '被告人张三盗窃所得现金，已冻结账户'
      },
      {
        id: 2,
        assetNo: 'CW2026040002',
        caseId: 2,
        caseNo: '（2026）京朝民初字第089号',
        caseName: '李四合同纠纷案',
        assetName: '奥迪A6轿车（京Nxxx）',
        assetType: 'vehicle',
        value: 350000,
        currentStage: 'transfer',
        warningStatus: 'expiring',
        custodian: '李队长',
        storageLocation: '交警队停车场',
        seizureDate: '2026-02-15',
        custodyDate: '2026-02-18',
        transferDate: '2026-04-20',
        disposalDeadline: '2026-05-15',
        description: '涉案车辆，已完成鉴定评估'
      },
      {
        id: 3,
        assetNo: 'CW2026040003',
        caseId: 3,
        caseNo: '（2026）京朝刑初字第023号',
        caseName: '陈八诈骗案',
        assetName: '朝阳区房产一套',
        assetType: 'property',
        value: 8500000,
        currentStage: 'seized',
        warningStatus: 'overdue',
        custodian: '张法官',
        storageLocation: '朝阳区房产局',
        seizureDate: '2026-03-01',
        disposalDeadline: '2026-03-01',
        description: '涉案房产，已完成查封登记'
      },
      {
        id: 4,
        assetNo: 'CW2026040004',
        caseId: 1,
        caseNo: '（2026）京朝刑初字第015号',
        caseName: '张三盗窃罪案',
        assetName: '劳力士手表',
        assetType: 'jewelry',
        value: 150000,
        currentStage: 'returned',
        warningStatus: 'normal',
        custodian: '保管员',
        storageLocation: '物证保管室',
        seizureDate: '2026-01-20',
        custodyDate: '2026-01-22',
        disposalDeadline: '2026-04-20',
        description: '涉案手表，已返还被害人'
      },
      {
        id: 5,
        assetNo: 'CW2026040005',
        caseId: 4,
        caseNo: '（2026）京朝刑初字第042号',
        caseName: '赵六合同诈骗案',
        assetName: '苹果笔记本电脑',
        assetType: 'electronics',
        value: 20000,
        currentStage: 'disposed',
        warningStatus: 'normal',
        custodian: '保管员',
        storageLocation: '物证保管室',
        seizureDate: '2026-02-01',
        custodyDate: '2026-02-03',
        disposalDate: '2026-04-15',
        disposalDeadline: '2026-05-01',
        description: '涉案电脑，已依法处置'
      }
    ]
    pagination.total = 5
  } catch (error) {
    console.error('加载财物失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 加载款项列表
const loadFunds = async () => {
  fundLoading.value = true
  try {
    // 模拟数据
    fundList.value = [
      {
        id: 1,
        transactionNo: 'TXN2026042200001',
        bankCode: 'ICBC',
        bankName: '工商银行',
        accountNo: '6222********1234',
        accountName: 'XX市人民检察院',
        amount: 500000,
        currency: 'CNY',
        transactionTime: '2026-04-22 10:30:00',
        arrivalTime: '2026-04-22 10:31:00',
        purpose: '案号〔2026〕J15号 张三盗窃案涉案款项',
        matchStatus: 'AUTO_MATCHED',
        matchCaseId: 1,
        matchCaseNo: '〔2026〕J15号',
        matchConfidence: 0.85
      },
      {
        id: 2,
        transactionNo: 'TXN2026042200002',
        bankCode: 'ABC',
        bankName: '农业银行',
        accountNo: '6228********5678',
        accountName: 'XX市人民检察院',
        amount: 200000,
        currency: 'CNY',
        transactionTime: '2026-04-22 09:15:00',
        arrivalTime: '2026-04-22 09:16:00',
        purpose: '李四赔偿款',
        matchStatus: 'PENDING_CONFIRM',
        matchConfidence: 0.65
      },
      {
        id: 3,
        transactionNo: 'TXN2026042100003',
        bankCode: 'BOC',
        bankName: '中国银行',
        accountNo: '6217********9012',
        accountName: 'XX市人民检察院',
        amount: 800000,
        currency: 'CNY',
        transactionTime: '2026-04-21 14:20:00',
        arrivalTime: '2026-04-21 14:22:00',
        purpose: '王五诈骗案退赃款',
        matchStatus: 'CONFIRMED',
        matchCaseId: 2,
        matchCaseNo: '〔2026〕J18号',
        matchConfidence: 0.92
      },
      {
        id: 4,
        transactionNo: 'TXN2026042100004',
        bankCode: 'CCB',
        bankName: '建设银行',
        accountNo: '6230********3456',
        accountName: 'XX市人民检察院',
        amount: 150000,
        currency: 'CNY',
        transactionTime: '2026-04-21 11:00:00',
        arrivalTime: '2026-04-21 11:02:00',
        purpose: '',
        matchStatus: 'UNMATCHED'
      },
      {
        id: 5,
        transactionNo: 'TXN2026042000005',
        bankCode: 'ICBC',
        bankName: '工商银行',
        accountNo: '6222********1234',
        accountName: 'XX市人民检察院',
        amount: 300000,
        currency: 'CNY',
        transactionTime: '2026-04-20 16:30:00',
        arrivalTime: '2026-04-20 16:32:00',
        purpose: '案号〔2026〕J20号 赵六合同诈骗案款项',
        matchStatus: 'MANUAL_MATCHED',
        matchCaseId: 4,
        matchCaseNo: '〔2026〕J20号',
        matchConfidence: 1.0
      }
    ]
    fundPagination.total = 5
  } catch (error) {
    console.error('加载款项失败', error)
    ElMessage.error('加载款项失败')
  } finally {
    fundLoading.value = false
  }
}

// 加载核对列表
const loadReconciliation = async () => {
  reconcileLoading.value = true
  try {
    // 模拟数据
    reconcileList.value = [
      {
        id: 1,
        assetNo: 'CW2026040001',
        assetName: '涉案现金（工商银行账户）',
        caseNo: '（2026）京朝刑初字第015号',
        ledgerValue: 500000,
        actualValue: 500000,
        difference: 0,
        status: 'match',
        lastCheckTime: '2026-04-20 14:30:00'
      },
      {
        id: 2,
        assetNo: 'CW2026040002',
        assetName: '奥迪A6轿车',
        caseNo: '（2026）京朝民初字第089号',
        ledgerValue: 350000,
        actualValue: 345000,
        difference: -5000,
        status: 'mismatch',
        lastCheckTime: '2026-04-20 14:25:00'
      },
      {
        id: 3,
        assetNo: 'CW2026040003',
        assetName: '朝阳区房产',
        caseNo: '（2026）京朝刑初字第023号',
        ledgerValue: 8500000,
        actualValue: null,
        difference: null,
        status: 'pending',
        lastCheckTime: '-'
      }
    ]
    reconcileResult.total = 3
    reconcileResult.match = 1
    reconcileResult.mismatch = 1
    reconcileResult.pending = 1
    reconcilePagination.total = 3
  } catch (error) {
    console.error('加载核对数据失败', error)
  } finally {
    reconcileLoading.value = false
  }
}

// 加载案件列表
const loadCases = async () => {
  caseList.value = [
    { id: 1, caseNo: '（2026）京朝刑初字第015号', caseName: '张三盗窃罪案' },
    { id: 2, caseNo: '（2026）京朝民初字第089号', caseName: '李四合同纠纷案' },
    { id: 3, caseNo: '（2026）京朝刑初字第023号', caseName: '陈八诈骗案' },
    { id: 4, caseNo: '（2026）京朝刑初字第042号', caseName: '赵六合同诈骗案' }
  ]
}

// 加载未关联款项
const loadUnlinkedFunds = async () => {
  unlinkedFunds.value = fundList.value.filter(f => !f.matchCaseId).map(f => ({
    id: f.id,
    transactionNo: f.transactionNo,
    amount: f.amount
  }))
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  // 财物类型分布饼图
  if (typeChartRef.value) {
    const typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} 件 ({d}%)' },
      legend: { bottom: 0, left: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: [
          { value: 45, name: '资金', itemStyle: { color: '#409eff' } },
          { value: 28, name: '房产', itemStyle: { color: '#67c23a' } },
          { value: 18, name: '车辆', itemStyle: { color: '#e6a23c' } },
          { value: 12, name: '金银珠宝', itemStyle: { color: '#f56c6c' } },
          { value: 24, name: '其他', itemStyle: { color: '#909399' } }
        ]
      }]
    })
  }

  // 流程阶段分布
  if (stageChartRef.value) {
    const stageChart = echarts.init(stageChartRef.value)
    stageChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['扣押', '保管', '移送', '返还', '处置'] },
      yAxis: { type: 'value', name: '数量（件）' },
      series: [{
        type: 'bar',
        data: [
          { value: 35, itemStyle: { color: '#409eff' } },
          { value: 52, itemStyle: { color: '#67c23a' } },
          { value: 18, itemStyle: { color: '#e6a23c' } },
          { value: 12, itemStyle: { color: '#909399' } },
          { value: 10, itemStyle: { color: '#f56c6c' } }
        ],
        barWidth: '50%',
        itemStyle: { borderRadius: [4, 4, 0, 0] }
      }]
    })
  }

  // 趋势图
  if (trendChartRef.value) {
    const trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['入库价值', '处置价值'], bottom: 0 },
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
      yAxis: { type: 'value', name: '金额（万元）' },
      series: [
        {
          name: '入库价值',
          type: 'line',
          smooth: true,
          data: [320, 450, 380, 520, 480, 580],
          areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
          lineStyle: { color: '#409eff' },
          itemStyle: { color: '#409eff' }
        },
        {
          name: '处置价值',
          type: 'line',
          smooth: true,
          data: [120, 180, 250, 320, 280, 400],
          areaStyle: { color: 'rgba(245, 108, 108, 0.2)' },
          lineStyle: { color: '#f56c6c' },
          itemStyle: { color: '#f56c6c' }
        }
      ]
    })
  }

  // 预警分布
  if (warningChartRef.value) {
    const warningChart = echarts.init(warningChartRef.value)
    warningChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['50%', '70%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold' } },
        data: [
          { value: 95, name: '正常', itemStyle: { color: '#67c23a' } },
          { value: 5, name: '即将到期', itemStyle: { color: '#e6a23c' } },
          { value: 3, name: '已逾期', itemStyle: { color: '#f56c6c' } }
        ]
      }]
    })
  }
}

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'overview') {
    nextTick(() => initCharts())
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadAssets()
}

const handleReset = () => {
  Object.assign(searchForm, { caseKeyword: '', assetType: '', currentStage: '', warningStatus: '' })
  pagination.page = 1
  loadAssets()
}

const handleFundSearch = () => {
  fundPagination.page = 1
  loadFunds()
}

const handleFundReset = () => {
  Object.assign(fundSearchForm, { matchStatus: '', bankCode: '', dateRange: null })
  fundPagination.page = 1
  loadFunds()
}

// 跳转案件
const goToCase = (caseId) => {
  router.push(`/app/case-detail-new/${caseId}`)
}

// 新增财物
const handleCreate = () => {
  assetDialogTitle.value = '新增财物'
  Object.assign(assetForm, {
    id: null,
    caseId: null,
    assetName: '',
    assetType: '',
    description: '',
    value: 0,
    currentStage: 'seized',
    disposalDeadline: '',
    custodian: '',
    storageLocation: '',
    seizureDate: '',
    linkedFundId: null
  })
  loadUnlinkedFunds()
  assetDialogVisible.value = true
}

// 查看财物
const handleView = (row) => {
  router.push(`/app/asset-detail/${row.id}`)
}

// 变更阶段
const handleUpdateStage = (row) => {
  currentAsset.value = row
  newStage.value = ''
  stageRemark.value = ''
  stageDialogVisible.value = true
}

const handleSubmitStage = async () => {
  if (!newStage.value) {
    ElMessage.warning('请选择新阶段')
    return
  }
  try {
    ElMessage.success('阶段变更成功')
    stageDialogVisible.value = false
    loadAssets()
  } catch (error) {
    ElMessage.error('变更失败')
  }
}

// 移送
const handleTransfer = (row) => {
  ElMessage.info('移送功能开发中')
}

// 导出
const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleExportFunds = () => {
  ElMessage.success('导出功能开发中')
}

const handleExportReconciliation = () => {
  ElMessage.success('导出功能开发中')
}

// 手动导入
const handleManualImport = () => {
  ElMessage.info('手动导入功能开发中')
}

// 提交财物
const handleSubmitAsset = async () => {
  if (!assetFormRef.value) return
  await assetFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      ElMessage.success(assetForm.id ? '更新成功' : '创建成功')
      assetDialogVisible.value = false
      loadAssets()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

// 核对
const handleRunReconciliation = async () => {
  try {
    await ElMessageBox.confirm('确认执行账实核对？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('核对完成')
    loadReconciliation()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('核对失败')
    }
  }
}

// 核对详情
const handleViewReconcileDetail = (row) => {
  ElMessage.info('查看核对详情')
}

// 确认核对
const handleConfirmReconcile = async (row) => {
  try {
    await ElMessageBox.confirm('确认该核对结果？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('确认成功')
    loadReconciliation()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

// 款项操作
const handleViewFund = (row) => {
  currentFund.value = row
  fundDetailVisible.value = true
}

const handleMatchFund = (row) => {
  fundMatchForm.transactionId = row.id
  fundMatchForm.transactionNo = row.transactionNo
  fundMatchForm.amount = row.amount
  fundMatchForm.keywords = row.purpose || ''
  fundMatchForm.selectedCaseId = null
  fundMatchForm.remark = ''
  caseSearchResults.value = []
  
  if (row.purpose) {
    handleSearchCases()
  }
  
  fundMatchVisible.value = true
}

const handleSearchCases = async () => {
  if (!fundMatchForm.keywords || fundMatchForm.keywords.length < 2) {
    caseSearchResults.value = []
    return
  }
  
  caseSearchResults.value = caseList.value.filter(item => 
    item.caseNo.includes(fundMatchForm.keywords) || 
    item.caseName.includes(fundMatchForm.keywords)
  )
}

const handleSubmitFundMatch = async () => {
  if (!fundMatchForm.selectedCaseId) {
    ElMessage.warning('请选择要匹配的案件')
    return
  }
  try {
    ElMessage.success('匹配成功')
    fundMatchVisible.value = false
    loadFunds()
  } catch (error) {
    ElMessage.error('匹配失败')
  }
}

const handleConfirmFund = async (row) => {
  try {
    await ElMessageBox.confirm('确认该自动匹配结果？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    ElMessage.success('已确认')
    loadFunds()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

const handleRejectFund = async (row) => {
  try {
    await ElMessageBox.prompt('请输入拒绝原因', '拒绝匹配', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拒绝原因'
    })
    ElMessage.success('已拒绝')
    loadFunds()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadStatistics()
  loadAssets()
  loadFunds()
  loadCases()
  loadReconciliation()
})
</script>

<style scoped>
.asset-lifecycle-container {
  padding: 0;
  background: linear-gradient(180deg, #f5f7fa 0%, #e4e8f0 100%);
  min-height: calc(100vh - 120px);
}

/* 统计卡片 */
.overview-section {
  padding: 20px 20px 0;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon {
  font-size: 32px;
  color: #fff;
}

.stat-card.total .stat-icon-wrapper { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card.value .stat-icon-wrapper { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-card.pending .stat-icon-wrapper { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stat-card.matched .stat-icon-wrapper { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  margin-top: 4px;
}

.stat-trend.up {
  color: #67c23a;
}

.stat-trend.down {
  color: #f56c6c;
}

.stat-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 标签页 */
.main-tabs {
  padding: 0 20px 20px;
}

.main-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
  background: #fff;
  padding: 0 20px;
  border-radius: 12px 12px 0 0;
}

.main-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.main-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
  height: 50px;
  line-height: 50px;
}

.main-tabs :deep(.el-tabs__content) {
  padding: 0;
}

.tab-content {
  padding-bottom: 20px;
}

/* 卡片样式 */
.flow-overview-card,
.search-card,
.asset-list-card,
.fund-stats-card,
.fund-filter-card,
.fund-list-card,
.reconcile-card,
.chart-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 流程概览 */
.flow-timeline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 0;
}

.flow-stage {
  display: flex;
  align-items: center;
  flex: 1;
  position: relative;
}

.flow-stage.active .stage-indicator {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.4);
}

.stage-indicator {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  transition: all 0.3s;
}

.stage-info {
  margin-left: 12px;
  text-align: left;
}

.stage-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.stage-count {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.stage-value {
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
}

.stage-arrow {
  position: absolute;
  right: 0;
  color: #c0c4cc;
  transform: translateX(50%);
  z-index: 1;
}

/* 款项统计 */
.fund-stat-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
}

.fund-stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: #fff;
}

.fund-stat-icon.total { background: linear-gradient(135deg, #409eff, #67c23a); }
.fund-stat-icon.today { background: linear-gradient(135deg, #67c23a, #95d475); }
.fund-stat-icon.auto { background: linear-gradient(135deg, #e6a23c, #f56c6c); }
.fund-stat-icon.pending { background: linear-gradient(135deg, #909399, #c0c4cc); }

.fund-stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

.fund-stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

/* 表格样式 */
.money {
  font-weight: 600;
  color: #f56c6c;
}

.money-danger {
  color: #f56c6c;
  font-weight: 600;
}

.money-large {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.normal-text {
  color: #67c23a;
}

.text-muted {
  color: #909399;
}

/* 展开内容 */
.expand-content {
  padding: 20px;
  background: #f9fafb;
  border-radius: 8px;
}

.expand-info {
  margin-top: 16px;
}

/* 核对摘要 */
.reconcile-summary {
  margin-bottom: 20px;
}

/* 图表容器 */
.chart-container {
  height: 300px;
}

.chart-container-large {
  height: 350px;
}

/* 搜索表单 */
.search-form .el-form-item {
  margin-right: 20px;
  margin-bottom: 0;
}
</style>
