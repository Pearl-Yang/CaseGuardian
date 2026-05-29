import request from '@/utils/request'

/**
 * 涉案款项银行联动API
 */
export const fundMatchingApi = {
  // 获取款项列表
  getList(params) {
    return request.get('/api/fund-matching/list', { params })
  },

  // 获取款项详情
  getDetail(id) {
    return request.get(`/api/fund-matching/${id}`)
  },

  // 接收银行推送
  receive(data) {
    return request.post('/api/fund-matching/receive', data)
  },

  // 获取待确认款项
  getPendingConfirm() {
    return request.get('/api/fund-matching/pending-confirm')
  },

  // 获取未匹配款项
  getUnmatched() {
    return request.get('/api/fund-matching/unmatched')
  },

  // 获取今日到账
  getTodayArrivals() {
    return request.get('/api/fund-matching/today-arrivals')
  },

  // 手动匹配
  manualMatch(id, data) {
    return request.post(`/api/fund-matching/${id}/manual-match`, data)
  },

  // 确认匹配
  confirmMatch(id) {
    return request.post(`/api/fund-matching/${id}/confirm`)
  },

  // 拒绝匹配
  rejectMatch(id, reason) {
    return request.post(`/api/fund-matching/${id}/reject`, { reason })
  },

  // 搜索案件
  searchCases(keywords) {
    return request.get('/api/fund-matching/search-cases', { params: { keywords } })
  },

  // 根据案件获取款项
  getByCase(caseId) {
    return request.get(`/api/fund-matching/case/${caseId}`)
  },

  // 获取匹配记录
  getMatchRecords(id) {
    return request.get(`/api/fund-matching/${id}/match-records`)
  },

  // 获取统计数据
  getStatistics() {
    return request.get('/api/fund-matching/statistics')
  },

  // 获取银行账户配置
  getBankAccounts() {
    return request.get('/api/fund-matching/bank-accounts')
  },

  // 获取匹配规则
  getRules() {
    return request.get('/api/fund-matching/rules')
  }
}

export default fundMatchingApi
