/**
 * 涉案财物全流程管理 API
 */
import axios from './index'

/**
 * 获取财物统计数据
 */
export const getAssetStatistics = () => {
  return axios.get('/api/asset-lifecycle/statistics')
}

/**
 * 获取流程阶段统计
 */
export const getLifecycleStages = () => {
  return axios.get('/api/asset-lifecycle/stages')
}

/**
 * 获取财物列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.pageSize 每页数量
 * @param {string} params.caseKeyword 案件关键词
 * @param {string} params.assetType 财物类型
 * @param {string} params.currentStage 当前阶段
 * @param {string} params.warningStatus 预警状态
 */
export const getAssetList = (params) => {
  return axios.get('/api/asset-lifecycle/assets', { params })
}

/**
 * 获取财物详情
 * @param {string|number} id 财物ID
 */
export const getAssetDetail = (id) => {
  return axios.get(`/api/asset-lifecycle/assets/${id}`)
}

/**
 * 创建财物
 * @param {Object} data 财物数据
 */
export const createAsset = (data) => {
  return axios.post('/api/asset-lifecycle/assets', data)
}

/**
 * 更新财物
 * @param {string|number} id 财物ID
 * @param {Object} data 财物数据
 */
export const updateAsset = (id, data) => {
  return axios.put(`/api/asset-lifecycle/assets/${id}`, data)
}

/**
 * 删除财物
 * @param {string|number} id 财物ID
 */
export const deleteAsset = (id) => {
  return axios.delete(`/api/asset-lifecycle/assets/${id}`)
}

/**
 * 变更财物阶段
 * @param {string|number} id 财物ID
 * @param {Object} data 变更数据 { stage, remark }
 */
export const changeAssetStage = (id, data) => {
  return axios.post(`/api/asset-lifecycle/assets/${id}/stage-change`, data)
}

/**
 * 导出财物清单
 * @param {Object} params 查询参数
 */
export const exportAssets = (params) => {
  return axios.get('/api/asset-lifecycle/assets/export', { 
    params,
    responseType: 'blob'
  })
}

// ============ 款项相关 API ============

/**
 * 获取款项统计数据
 */
export const getFundStatistics = () => {
  return axios.get('/api/asset-lifecycle/funds/statistics')
}

/**
 * 获取款项列表
 * @param {Object} params 查询参数
 */
export const getFundList = (params) => {
  return axios.get('/api/asset-lifecycle/funds', { params })
}

/**
 * 获取款项详情
 * @param {string|number} id 款项ID
 */
export const getFundDetail = (id) => {
  return axios.get(`/api/asset-lifecycle/funds/${id}`)
}

/**
 * 手动匹配款项到案件
 * @param {Object} data 匹配数据 { fundId, caseId, remark }
 */
export const matchFundToCase = (data) => {
  return axios.post('/api/asset-lifecycle/funds/match', data)
}

/**
 * 确认自动匹配结果
 * @param {string|number} fundId 款项ID
 */
export const confirmFundMatch = (fundId) => {
  return axios.post(`/api/asset-lifecycle/funds/${fundId}/confirm`)
}

/**
 * 拒绝匹配结果
 * @param {string|number} fundId 款项ID
 * @param {string} reason 拒绝原因
 */
export const rejectFundMatch = (fundId, reason) => {
  return axios.post(`/api/asset-lifecycle/funds/${fundId}/reject`, { reason })
}

/**
 * 导入款项数据
 * @param {FormData} formData 导入数据
 */
export const importFunds = (formData) => {
  return axios.post('/api/asset-lifecycle/funds/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 导出款项清单
 * @param {Object} params 查询参数
 */
export const exportFunds = (params) => {
  return axios.get('/api/asset-lifecycle/funds/export', {
    params,
    responseType: 'blob'
  })
}

// ============ 账实核对 API ============

/**
 * 获取核对结果摘要
 */
export const getReconciliationSummary = () => {
  return axios.get('/api/asset-lifecycle/reconciliation/summary')
}

/**
 * 获取核对列表
 * @param {Object} params 查询参数
 */
export const getReconciliationList = (params) => {
  return axios.get('/api/asset-lifecycle/reconciliation', { params })
}

/**
 * 执行账实核对
 * @param {Object} params 核对参数
 */
export const runReconciliation = (params) => {
  return axios.post('/api/asset-lifecycle/reconciliation/run', params)
}

/**
 * 确认核对结果
 * @param {string|number} id 核对记录ID
 * @param {Object} data 确认数据
 */
export const confirmReconciliation = (id, data) => {
  return axios.post(`/api/asset-lifecycle/reconciliation/${id}/confirm`, data)
}

/**
 * 导出核对报告
 * @param {Object} params 查询参数
 */
export const exportReconciliation = (params) => {
  return axios.get('/api/asset-lifecycle/reconciliation/export', {
    params,
    responseType: 'blob'
  })
}

// ============ 可视化数据 API ============

/**
 * 获取财物类型分布数据
 */
export const getAssetTypeDistribution = () => {
  return axios.get('/api/asset-lifecycle/visualization/type-distribution')
}

/**
 * 获取流程阶段分布数据
 */
export const getStageDistribution = () => {
  return axios.get('/api/asset-lifecycle/visualization/stage-distribution')
}

/**
 * 获取月度趋势数据
 */
export const getMonthlyTrend = () => {
  return axios.get('/api/asset-lifecycle/visualization/monthly-trend')
}

/**
 * 获取预警分布数据
 */
export const getWarningDistribution = () => {
  return axios.get('/api/asset-lifecycle/visualization/warning-distribution')
}

// ============ 案件自动匹配 API ============

/**
 * 根据关键词搜索可匹配案件
 * @param {string} keywords 搜索关键词
 */
export const searchMatchableCases = (keywords) => {
  return axios.get('/api/asset-lifecycle/cases/search', { params: { keywords } })
}

/**
 * 获取自动匹配建议
 * @param {string|number} fundId 款项ID
 */
export const getMatchSuggestions = (fundId) => {
  return axios.get(`/api/asset-lifecycle/funds/${fundId}/suggestions`)
}

// ============ 推送通知 API ============

/**
 * 获取待处理通知列表
 */
export const getPendingNotifications = () => {
  return axios.get('/api/asset-lifecycle/notifications')
}

/**
 * 标记通知已读
 * @param {string|number} notificationId 通知ID
 */
export const markNotificationRead = (notificationId) => {
  return axios.post(`/api/asset-lifecycle/notifications/${notificationId}/read`)
}

export default {
  // 财物管理
  getAssetStatistics,
  getLifecycleStages,
  getAssetList,
  getAssetDetail,
  createAsset,
  updateAsset,
  deleteAsset,
  changeAssetStage,
  exportAssets,
  // 款项管理
  getFundStatistics,
  getFundList,
  getFundDetail,
  matchFundToCase,
  confirmFundMatch,
  rejectFundMatch,
  importFunds,
  exportFunds,
  // 账实核对
  getReconciliationSummary,
  getReconciliationList,
  runReconciliation,
  confirmReconciliation,
  exportReconciliation,
  // 可视化
  getAssetTypeDistribution,
  getStageDistribution,
  getMonthlyTrend,
  getWarningDistribution,
  // 案件匹配
  searchMatchableCases,
  getMatchSuggestions,
  // 通知
  getPendingNotifications,
  markNotificationRead
}
