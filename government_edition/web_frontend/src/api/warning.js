import request from '@/utils/request'

/**
 * 风险预警相关API
 */
export const warningApi = {
  // 获取预警列表
  getList(params) {
    return request.get('/api/warnings', { params })
  },

  // 获取预警详情
  getDetail(id) {
    return request.get(`/api/warnings/${id}`)
  },

  // 处理预警
  handle(id, data) {
    return request.put(`/api/warnings/${id}/handle`, data)
  },

  // 批量处理预警
  batchHandle(ids, data) {
    return request.post('/api/warnings/batch-handle', { ids, ...data })
  },

  // 获取预警统计
  getStats() {
    return request.get('/api/warnings/stats')
  },

  // 智能分析案件
  analyzeCase(caseId) {
    return request.post('/api/warnings/analyze', { caseId })
  },

  // 获取风险规则
  getRules(params) {
    return request.get('/api/warning-rules', { params })
  },

  // 创建风险规则
  createRule(data) {
    return request.post('/api/warning-rules', data)
  },

  // 更新风险规则
  updateRule(id, data) {
    return request.put(`/api/warning-rules/${id}`, data)
  },

  // 删除风险规则
  deleteRule(id) {
    return request.delete(`/api/warning-rules/${id}`)
  }
}

export default warningApi
