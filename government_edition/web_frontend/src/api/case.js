import request from '@/utils/request'

/**
 * 案件相关API
 */
export const caseApi = {
  // 获取案件列表
  getList(params) {
    return request.get('/case/list', { params })
  },

  // 获取案件详情
  getDetail(id) {
    return request.get(`/case/${id}`)
  },

  // 创建案件
  create(data) {
    return request.post('/case', data)
  },

  // 更新案件
  update(id, data) {
    return request.put(`/case/${id}`, data)
  },

  // 删除案件
  delete(id) {
    return request.delete(`/case/${id}`)
  },

  // 更新案件进度
  updateProgress(id, data) {
    return request.put(`/case/${id}/progress`, data)
  },

  // 获取案件流程节点
  getFlowNodes(id) {
    return request.get(`/case/${id}/flow-nodes`)
  },

  // 更新流程节点
  updateFlowNode(id, nodeId, data) {
    return request.put(`/case/${id}/nodes/${nodeId}`, data)
  },

  // 获取案件文书
  getDocuments(id) {
    return request.get(`/case/${id}/documents`)
  },

  // 上传文书
  uploadDocument(id, data) {
    return request.post(`/case/${id}/documents`, data)
  }
}

// 兼容旧代码的命名导出
export const getCaseDetail = caseApi.getDetail

export default caseApi
