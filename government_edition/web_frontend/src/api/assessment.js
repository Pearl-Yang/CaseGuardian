import request from '@/utils/request'

/**
 * 考核相关API
 */

// ==================== 考核主表API ====================

/**
 * 生成单个承办人考核
 */
export function generateAssessment(data) {
  return request({
    url: '/assessment/generate',
    method: 'post',
    data
  })
}

/**
 * 批量生成考核
 */
export function batchGenerateAssessments(data) {
  return request({
    url: '/assessment/generate-batch',
    method: 'post',
    data
  })
}

/**
 * 分页查询考核列表
 */
export function getAssessmentList(params) {
  return request({
    url: '/assessment/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取考核详情
 */
export function getAssessmentById(id) {
  return request({
    url: `/assessment/${id}`,
    method: 'get'
  })
}

/**
 * 获取考核明细
 */
export function getAssessmentDetails(id) {
  return request({
    url: `/assessment/${id}/details`,
    method: 'get'
  })
}

/**
 * 提交考核
 */
export function submitAssessment(id, comment) {
  return request({
    url: `/assessment/${id}/submit`,
    method: 'post',
    params: { comment }
  })
}

/**
 * 确认考核
 */
export function confirmAssessment(id) {
  return request({
    url: `/assessment/${id}/confirm`,
    method: 'post'
  })
}

/**
 * 归档考核
 */
export function archiveAssessment(id) {
  return request({
    url: `/assessment/${id}/archive`,
    method: 'post'
  })
}

/**
 * 删除考核
 */
export function deleteAssessment(id) {
  return request({
    url: `/assessment/${id}`,
    method: 'delete'
  })
}

/**
 * 获取承办人考核统计
 */
export function getHandlerStatistics(handlerId, year) {
  return request({
    url: `/assessment/handler/${handlerId}/stats`,
    method: 'get',
    params: { year }
  })
}

/**
 * 获取部门考核等级分布
 */
export function getLevelDistribution(departmentId, assessmentType, year, quarter) {
  return request({
    url: `/assessment/department/${departmentId}/distribution`,
    method: 'get',
    params: { assessmentType, year, quarter }
  })
}

/**
 * 导出考核报表
 */
export function exportAssessmentReport(id) {
  return request({
    url: `/assessment/${id}/export`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 获取待考核的承办人列表
 */
export function getPendingHandlers(year) {
  return request({
    url: '/assessment/pending-handlers',
    method: 'get',
    params: { year }
  })
}

// ==================== 考核指标API ====================

/**
 * 获取所有启用的考核指标
 */
export function getActiveIndicators() {
  return request({
    url: '/indicator/list',
    method: 'get'
  })
}

/**
 * 获取所有指标
 */
export function getAllIndicators() {
  return request({
    url: '/indicator/all',
    method: 'get'
  })
}

/**
 * 根据代码查询指标
 */
export function getIndicatorByCode(code) {
  return request({
    url: `/indicator/${code}`,
    method: 'get'
  })
}

/**
 * 创建考核指标
 */
export function createIndicator(data) {
  return request({
    url: '/indicator',
    method: 'post',
    data
  })
}

/**
 * 更新考核指标
 */
export function updateIndicator(id, data) {
  return request({
    url: `/indicator/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除考核指标
 */
export function deleteIndicator(id) {
  return request({
    url: `/indicator/${id}`,
    method: 'delete'
  })
}

/**
 * 更新指标权重
 */
export function updateIndicatorWeight(code, weight) {
  return request({
    url: `/indicator/${code}/weight`,
    method: 'post',
    params: { weight }
  })
}

/**
 * 重新排序指标
 */
export function reorderIndicators(ids) {
  return request({
    url: '/indicator/reorder',
    method: 'post',
    data: ids
  })
}

/**
 * 启用/禁用指标
 */
export function toggleIndicator(id, isActive) {
  return request({
    url: `/indicator/${id}/toggle`,
    method: 'post',
    params: { isActive }
  })
}

/**
 * 获取指标权重配置
 */
export function getIndicatorWeights() {
  return request({
    url: '/indicator/weights',
    method: 'get'
  })
}

/**
 * 初始化默认指标
 */
export function initDefaultIndicators() {
  return request({
    url: '/indicator/init-defaults',
    method: 'post'
  })
}

// ==================== 考核汇总API ====================

/**
 * 生成/更新考核汇总
 */
export function generateSummary(data) {
  return request({
    url: '/summary/generate',
    method: 'post',
    data
  })
}

/**
 * 批量生成汇总
 */
export function batchGenerateSummaries(data) {
  return request({
    url: '/summary/generate-batch',
    method: 'post',
    data
  })
}

/**
 * 查询承办人考核汇总
 */
export function getHandlerSummaries(handlerId, assessmentType, year) {
  return request({
    url: `/summary/handler/${handlerId}`,
    method: 'get',
    params: { assessmentType, year }
  })
}

/**
 * 查询承办人最新考核汇总
 */
export function getLatestSummary(handlerId, assessmentType) {
  return request({
    url: `/summary/handler/${handlerId}/latest`,
    method: 'get',
    params: { assessmentType }
  })
}

/**
 * 查询部门排名
 */
export function getDepartmentRanking(departmentId, assessmentType, year, quarter) {
  return request({
    url: `/summary/department/${departmentId}/ranking`,
    method: 'get',
    params: { assessmentType, year, quarter }
  })
}

/**
 * 获取考核趋势分析
 */
export function getTrendAnalysis(handlerId, startYear, endYear) {
  return request({
    url: `/summary/trend/${handlerId}`,
    method: 'get',
    params: { startYear, endYear }
  })
}

/**
 * 对比分析两个承办人
 */
export function compareAssessments(handlerId1, handlerId2, assessmentType, year) {
  return request({
    url: '/summary/compare',
    method: 'get',
    params: { handlerId1, handlerId2, assessmentType, year }
  })
}

/**
 * 导出汇总报表
 */
export function exportSummaryReport(summaryId) {
  return request({
    url: `/summary/${summaryId}/export`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 刷新历史汇总数据
 */
export function refreshSummaries(year) {
  return request({
    url: `/summary/refresh/${year}`,
    method: 'post'
  })
}

// ==================== 案件时效API ====================

/**
 * 创建案件时效记录
 */
export function createTimeLimit(data) {
  return request({
    url: '/time-limit',
    method: 'post',
    data
  })
}

/**
 * 批量创建时效记录
 */
export function batchCreateTimeLimits(data) {
  return request({
    url: '/time-limit/batch',
    method: 'post',
    data
  })
}

/**
 * 根据案件ID查询时效
 */
export function getTimeLimitByCaseId(caseId) {
  return request({
    url: `/time-limit/case/${caseId}`,
    method: 'get'
  })
}

/**
 * 更新时效记录
 */
export function updateTimeLimit(caseId, data) {
  return request({
    url: `/time-limit/case/${caseId}`,
    method: 'put',
    data
  })
}

/**
 * 计算合规得分
 */
export function calculateCompliance(caseId) {
  return request({
    url: `/time-limit/case/${caseId}/compliance`,
    method: 'get'
  })
}

/**
 * 查询承办人所有超期案件
 */
export function getOverdueCases(handlerId, year) {
  return request({
    url: `/time-limit/overdue/handler/${handlerId}`,
    method: 'get',
    params: { year }
  })
}

/**
 * 获取承办人时效统计
 */
export function getHandlerTimeLimitStats(handlerId, year) {
  return request({
    url: `/time-limit/stats/handler/${handlerId}`,
    method: 'get',
    params: { year }
  })
}

/**
 * 生成时效报告
 */
export function generateTimeLimitReport(handlerId, year) {
  return request({
    url: `/time-limit/report/handler/${handlerId}`,
    method: 'get',
    params: { year }
  })
}

/**
 * 批量重算合规得分
 */
export function recalculateAllCompliance() {
  return request({
    url: '/time-limit/recalculate-all',
    method: 'post'
  })
}
