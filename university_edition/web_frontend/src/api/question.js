import request from '@/utils/request'

/**
 * 题目相关API
 */
export const questionApi = {
  // 获取题目列表
  getList(params) {
    return request.get('/questions', { params })
  },

  // 获取题目详情
  getDetail(id) {
    return request.get(`/questions/${id}`)
  },

  // 创建题目（管理员）
  create(data) {
    return request.post('/questions', data)
  },

  // 更新题目（管理员）
  update(id, data) {
    return request.put(`/questions/${id}`, data)
  },

  // 删除题目（管理员）
  delete(id) {
    return request.delete(`/questions/${id}`)
  },

  // 批量导入题目
  batchImport(data) {
    return request.post('/questions/batch-import', data)
  },

  // 获取题目分类
  getCategories() {
    return request.get('/questions/categories')
  },

  // 收藏题目
  collect(id) {
    return request.post(`/questions/${id}/collect`)
  },

  // 取消收藏
  uncollect(id) {
    return request.delete(`/questions/${id}/collect`)
  },

  // 获取收藏列表
  getCollected(params) {
    return request.get('/questions/collected', { params })
  },

  // 获取随机题目（练习模式）
  getRandom(count = 10) {
    return request.get('/questions/random', { params: { count } })
  }
}

export default questionApi
