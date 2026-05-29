import request from '@/utils/request'

/**
 * 财物管理相关API
 */
export const assetApi = {
  // 获取财物列表
  getList(params) {
    return request.get('/asset/list', { params })
  },

  // 获取财物详情
  getDetail(id) {
    return request.get(`/asset/${id}`)
  },

  // 创建财物记录
  create(data) {
    return request.post('/asset', data)
  },

  // 更新财物信息
  update(id, data) {
    return request.put(`/asset/${id}`, data)
  },

  // 删除财物记录
  delete(id) {
    return request.delete(`/asset/${id}`)
  },

  // 财物入库
  checkin(id, data) {
    return request.post(`/asset/${id}/checkin`, data)
  },

  // 财物出库
  checkout(id, data) {
    return request.post(`/asset/${id}/checkout`, data)
  },

  // 财物转移
  transfer(id, data) {
    return request.post(`/asset/${id}/transfer`, data)
  },

  // 财物盘点
  inventory(id, data) {
    return request.post(`/asset/${id}/inventory`, data)
  },

  // 获取财物类型
  getCategories() {
    return request.get('/asset/categories')
  },

  // 获取财物统计
  getStats(params) {
    return request.get('/asset/stats', { params })
  },

  // 导出财物清单
  export(params) {
    return request.get('/asset/export', { params, responseType: 'blob' })
  },

  // 批量导入
  batchImport(data) {
    return request.post('/asset/batch-import', data)
  },

  // 生成标签
  generateLabel(id) {
    return request.post(`/asset/${id}/generate-label`)
  }
}

export default assetApi
