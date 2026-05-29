import request from '@/utils/request'

/**
 * 协同监督看板API
 */
export const supervisionApi = {
  // 获取监督案件列表
  getCaseList(params) {
    return request.get('/api/supervision/case/list', { params })
  },

  // 获取监督案件详情
  getCaseDetail(id) {
    return request.get(`/api/supervision/case/${id}`)
  },

  // 创建监督案件
  createCase(data) {
    return request.post('/api/supervision/case', data)
  },

  // 更新监督案件
  updateCase(id, data) {
    return request.put(`/api/supervision/case/${id}`, data)
  },

  // 获取预警案件列表
  getWarningCases() {
    return request.get('/api/supervision/case/warning')
  },

  // 获取即将超期案件
  getExpiringCases(daysAhead) {
    return request.get('/api/supervision/case/expiring', { params: { daysAhead } })
  },

  // 发起督办
  startSupervision(id, note) {
    return request.post(`/api/supervision/case/${id}/supervise`, { note })
  },

  // 结束督办
  endSupervision(id, note) {
    return request.post(`/api/supervision/case/${id}/end-supervision`, { note })
  },

  // 获取统计数据
  getStatistics() {
    return request.get('/api/supervision/statistics')
  },

  // 获取案件时间轴
  getTimeline(caseId) {
    return request.get(`/api/supervision/case/${caseId}/timeline`)
  },

  // 获取公检法全流程视图
  getFullTimeline(caseId) {
    return request.get(`/api/supervision/case/${caseId}/full-timeline`)
  },

  // 根据案件编号获取监督案件
  getByCaseNo(caseNo, caseId, caseName) {
    return request.get('/api/supervision/case/by-case-no', { params: { caseNo, caseId, caseName } })
  },

  // 重新计算预警状态
  calculateWarning() {
    return request.post('/api/supervision/calculate-warning')
  }
}

export default supervisionApi
