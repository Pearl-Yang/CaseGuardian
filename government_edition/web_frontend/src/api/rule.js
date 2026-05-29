import request from '@/utils/request'

/**
 * 规则引擎相关API
 */
export const ruleApi = {
  // 获取规则列表
  getList(params) {
    return request.get('/rules', { params })
  },

  // 获取规则详情
  getDetail(id) {
    return request.get(`/rules/${id}`)
  },

  // 创建规则
  create(data) {
    return request.post('/rules', data)
  },

  // 更新规则
  update(id, data) {
    return request.put(`/rules/${id}`, data)
  },

  // 删除规则
  delete(id) {
    return request.delete(`/rules/${id}`)
  },

  // 启用/禁用规则
  toggleStatus(id, enabled) {
    return request.patch(`/rules/${id}/status`, { enabled })
  },

  // 测试规则
  test(id, data) {
    return request.post(`/rules/${id}/test`, data)
  },

  // 获取规则模板
  getTemplates() {
    return request.get('/rules/templates')
  }
}

export default ruleApi
