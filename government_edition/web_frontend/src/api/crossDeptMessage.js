import request from '@/utils/request'

/**
 * 跨部门消息API
 */
export const crossDeptMessageApi = {
  // 获取消息列表
  getList(params) {
    return request.get('/api/cross-dept-message/list', { params })
  },

  // 获取消息详情
  getDetail(id) {
    return request.get(`/api/cross-dept-message/${id}`)
  },

  // 接收消息（外部系统调用）
  receive(data) {
    return request.post('/api/cross-dept-message/receive', data)
  },

  // 确认消息
  confirm(id) {
    return request.post(`/api/cross-dept-message/${id}/confirm`)
  },

  // 回复消息
  reply(id, data) {
    return request.post(`/api/cross-dept-message/${id}/reply`, data)
  },

  // 归档消息
  archive(id) {
    return request.post(`/api/cross-dept-message/${id}/archive`)
  },

  // 获取未读数量
  getUnreadCount() {
    return request.get('/api/cross-dept-message/unread-count')
  },

  // 获取待处理消息
  getPending() {
    return request.get('/api/cross-dept-message/pending')
  },

  // 获取统计信息
  getStatistics() {
    return request.get('/api/cross-dept-message/statistics')
  },

  // 根据案件获取消息
  getByCase(caseId) {
    return request.get(`/api/cross-dept-message/case/${caseId}`)
  },

  // 获取消息类型
  getTypes(sourceOrgType) {
    return request.get('/api/cross-dept-message/types', { params: { sourceOrgType } })
  }
}

export default crossDeptMessageApi
