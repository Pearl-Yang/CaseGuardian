import request from '@/utils/request'

/**
 * 案件流程节点相关API
 */
export const caseTimeNodeApi = {
  // 获取流程节点列表
  getList(caseId) {
    return request.get(`/case/${caseId}/time-nodes`)
  },

  // 获取节点详情
  getDetail(caseId, nodeId) {
    return request.get(`/case/${caseId}/time-nodes/${nodeId}`)
  },

  // 创建流程节点
  create(caseId, data) {
    return request.post(`/case/${caseId}/time-nodes`, data)
  },

  // 更新节点
  update(caseId, nodeId, data) {
    return request.put(`/case/${caseId}/time-nodes/${nodeId}`, data)
  },

  // 删除节点
  delete(caseId, nodeId) {
    return request.delete(`/case/${caseId}/time-nodes/${nodeId}`)
  },

  // 完成节点
  complete(caseId, nodeId, data) {
    return request.post(`/case/${caseId}/time-nodes/${nodeId}/complete`, data)
  },

  // 延期处理
  delay(caseId, nodeId, data) {
    return request.post(`/case/${caseId}/time-nodes/${nodeId}/delay`, data)
  },

  // 获取节点类型配置
  getNodeTypes() {
    return request.get('/time-nodes/types')
  },

  // 批量更新节点顺序
  batchUpdateOrder(caseId, nodes) {
    return request.post(`/case/${caseId}/time-nodes/batch-order`, { nodes })
  }
}

// 兼容旧代码的命名导出
export const getTimeNodes = caseTimeNodeApi.getList

export const completeNode = async (nodeId) => {
  return await request.post(`/time-nodes/${nodeId}/complete`)
}

export default caseTimeNodeApi
