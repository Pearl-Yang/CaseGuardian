import request from '@/utils/request'

/**
 * 涉案财物期限预警相关API
 * 功能：涉案财物的期限预警管理，包括查封、扣押、冻结等流程阶段的期限提醒
 */
export const assetDeadlineWarningApi = {
  // ==================== 预警列表接口 ====================
  
  /**
   * 获取预警列表（支持多条件筛选）
   * @param {Object} params - 查询参数
   * @param {Number} params.caseId - 案件ID
   * @param {Number} params.assetId - 财物ID
   * @param {String} params.warningLevel - 预警级别：LOW/MEDIUM/HIGH
   * @param {String} params.handleStatus - 处理状态：PENDING/PROCESSING/COMPLETED/DISMISSED
   * @param {String} params.currentStage - 当前阶段：SEIZURE/DETAIN/FREEZE/FORFEIT/RETURN/DESTROY
   * @param {Number} params.page - 页码
   * @param {Number} params.pageSize - 每页条数
   */
  getList(params) {
    return request.get('/asset-deadline/list', { params })
  },

  /**
   * 获取预警详情
   * @param {Number} id - 预警ID
   */
  getDetail(id) {
    return request.get(`/asset-deadline/${id}`)
  },

  // ==================== 预警管理接口 ====================

  /**
   * 创建预警记录
   * @param {Object} data - 预警数据
   */
  create(data) {
    return request.post('/asset-deadline', data)
  },

  /**
   * 更新预警记录
   * @param {Number} id - 预警ID
   * @param {Object} data - 更新的数据
   */
  update(id, data) {
    return request.put(`/asset-deadline/${id}`, data)
  },

  /**
   * 删除预警记录
   * @param {Number} id - 预警ID
   */
  delete(id) {
    return request.delete(`/asset-deadline/${id}`)
  },

  /**
   * 处理预警（标记处理/完成/忽略）
   * @param {Number} id - 预警ID
   * @param {Object} data - 处理参数 { action: 'processing'|'completed'|'dismiss', remark: '备注' }
   */
  handle(id, data) {
    return request.post(`/asset-deadline/${id}/handle`, data)
  },

  /**
   * 批量处理预警
   * @param {Array} ids - 预警ID数组
   * @param {Object} data - 处理参数
   */
  batchHandle(ids, data) {
    return request.post('/asset-deadline/batch-handle', { ids, ...data })
  },

  // ==================== 统计接口 ====================

  /**
   * 获取预警统计信息
   */
  getStatistics() {
    return request.get('/asset-deadline/statistics')
  },

  /**
   * 获取各风险等级统计
   */
  getLevelStatistics() {
    return request.get('/asset-deadline/statistics/level')
  },

  /**
   * 获取各流程阶段统计
   */
  getStageStatistics() {
    return request.get('/asset-deadline/statistics/stage')
  },

  /**
   * 获取待处理预警数量
   */
  getPendingCount() {
    return request.get('/asset-deadline/pending-count')
  },

  // ==================== 预警查询接口 ====================

  /**
   * 获取即将到期的预警
   * @param {Number} days - 提前天数，默认7天
   */
  getExpiring(days = 7) {
    return request.get('/asset-deadline/expiring', { params: { days } })
  },

  /**
   * 获取已超期的预警
   */
  getOverdue() {
    return request.get('/asset-deadline/overdue')
  },

  /**
   * 获取今日提醒列表
   */
  getTodayReminders() {
    return request.get('/asset-deadline/today-reminders')
  },

  // ==================== 预警生成接口 ====================

  /**
   * 批量生成预警（扫描所有涉案财物）
   */
  generateAll() {
    return request.post('/asset-deadline/generate-all')
  },

  /**
   * 根据案件生成预警
   * @param {Number} caseId - 案件ID
   */
  generateForCase(caseId) {
    return request.post(`/asset-deadline/generate/case/${caseId}`)
  },

  // ==================== 自定义提醒设置接口 ====================

  /**
   * 设置自定义提醒天数
   * @param {Number} assetId - 财物ID
   * @param {Number} days - 提前提醒天数
   */
  setCustomRemindDays(assetId, days) {
    return request.put(`/asset-deadline/asset/${assetId}/remind-days`, { days })
  },

  // ==================== 案件财物预警概览接口 ====================

  /**
   * 获取案件财物预警概览
   * @param {Number} caseId - 案件ID
   */
  getCaseOverview(caseId) {
    return request.get(`/asset-deadline/case/${caseId}/overview`)
  },

  /**
   * 获取案件下特定阶段的预警
   * @param {Number} caseId - 案件ID
   * @param {String} stage - 流程阶段
   */
  getWarningsByStage(caseId, stage) {
    return request.get(`/asset-deadline/case/${caseId}/stage/${stage}`)
  },

  // ==================== 其他辅助接口 ====================

  /**
   * 获取下一步操作建议
   * @param {String} currentStage - 当前阶段
   * @param {String} assetStatus - 目标状态
   */
  getSuggestion(currentStage, assetStatus) {
    return request.get('/asset-deadline/suggestion', { params: { currentStage, assetStatus } })
  },

  /**
   * 获取法定时限天数配置
   * @param {String} stage - 流程阶段
   */
  getLegalDeadline(stage) {
    return request.get(`/asset-deadline/legal-deadline/${stage}`)
  },

  /**
   * 导出预警数据
   * @param {Object} params - 导出参数
   */
  export(params) {
    return request.get('/asset-deadline/export', { params, responseType: 'blob' })
  }
}

export default assetDeadlineWarningApi
