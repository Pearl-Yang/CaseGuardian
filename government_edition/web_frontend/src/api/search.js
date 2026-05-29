import request from '@/utils/request'

/**
 * 通用搜索API
 * 提供全文搜索、高级搜索、搜索建议等功能
 */
export const searchApi = {
  // ==================== 通用搜索 ====================

  /**
   * 全局搜索
   * @param {Object} params - 搜索参数 { keyword, type, page, size }
   */
  globalSearch(params) {
    return request.get('/api/search/global', { params })
  },

  /**
   * 快速搜索建议（用于下拉联想）
   * @param {string} keyword - 关键词
   * @param {string} type - 搜索类型 all/case/document/person
   * @param {number} limit - 返回条数
   */
  quickSuggest(keyword, type = 'all', limit = 10) {
    return request.get('/api/search/suggest', {
      params: { keyword, type, limit }
    })
  },

  /**
   * 案件搜索
   * @param {Object} params - 搜索参数
   */
  searchCases(params) {
    return request.get('/api/search/cases', { params })
  },

  /**
   * 获取搜索建议
   * @param {string} keyword - 关键词
   * @param {string} type - 搜索类型
   */
  getSuggestions(keyword, type = 'case') {
    return request.get('/api/search/suggestions', {
      params: { keyword, type }
    })
  },

  /**
   * 获取搜索历史
   * @param {string} type - 搜索类型
   * @param {number} limit - 返回条数
   */
  getSearchHistory(type = 'case', limit = 10) {
    return request.get('/api/search/history', {
      params: { type, limit }
    })
  },

  /**
   * 添加搜索历史
   * @param {Object} data - { keyword: string, type: string }
   */
  addSearchHistory(data) {
    return request.post('/api/search/history', data)
  },

  /**
   * 清除搜索历史
   * @param {string} type - 搜索类型
   */
  clearSearchHistory(type = 'case') {
    return request.delete('/api/search/history', {
      params: { type }
    })
  },

  /**
   * 获取热门搜索
   * @param {string} type - 搜索类型
   * @param {number} limit - 返回条数
   */
  getHotSearch(type = 'case', limit = 10) {
    return request.get('/api/search/hot', {
      params: { type, limit }
    })
  },

  // ==================== 高级搜索 ====================

  /**
   * 高级搜索 - 案件
   * @param {Object} params - 高级搜索参数
   */
  advancedCaseSearch(params) {
    return request.post('/api/search/cases/advanced', params)
  },

  /**
   * 保存搜索条件
   * @param {Object} data - 搜索条件
   */
  saveSearchCondition(data) {
    return request.post('/api/search/conditions', data)
  },

  /**
   * 获取保存的搜索条件
   * @param {string} type - 搜索类型
   */
  getSavedConditions(type = 'case') {
    return request.get('/api/search/conditions', {
      params: { type }
    })
  },

  /**
   * 删除保存的搜索条件
   * @param {number} id - 条件ID
   */
  deleteSavedCondition(id) {
    return request.delete(`/api/search/conditions/${id}`)
  },

  /**
   * 搜索结果导出
   * @param {Object} params - 搜索参数和导出选项
   */
  exportSearchResults(params) {
    return request.get('/api/search/export', {
      params,
      responseType: 'blob'
    })
  },

  // ==================== 文书搜索 ====================

  /**
   * 文书内容搜索
   * @param {Object} params - 搜索参数
   */
  searchDocuments(params) {
    return request.get('/api/search/documents', { params })
  },

  /**
   * 全文检索
   * @param {Object} params - 检索参数
   */
  fullTextSearch(params) {
    return request.post('/api/search/fulltext', params)
  },

  /**
   * 关键词高亮预览
   * @param {string} documentId - 文书ID
   * @param {string} keyword - 关键词
   */
  highlightPreview(documentId, keyword) {
    return request.get('/api/search/highlight', {
      params: { documentId, keyword }
    })
  },

  // ==================== 人员搜索 ====================

  /**
   * 人员搜索
   * @param {Object} params - 搜索参数
   */
  searchPersons(params) {
    return request.get('/api/search/persons', { params })
  }
}

// ==================== 搜索条件构建器 ====================

/**
 * 构建高级搜索参数
 */
export const buildSearchParams = (formData) => {
  const params = {}

  if (formData.keyword) {
    params.keyword = formData.keyword
  }

  if (formData.dateRange && formData.dateRange.length === 2) {
    params.startDate = formData.dateRange[0]
    params.endDate = formData.dateRange[1]
  }

  const multiSelectFields = ['caseTypes', 'stages', 'departments', 'riskLevels', 'handlers']
  multiSelectFields.forEach(field => {
    if (formData[field] && formData[field].length > 0) {
      params[field] = formData[field].join(',')
    }
  })

  const singleSelectFields = ['caseType', 'stage', 'department', 'riskLevel', 'status']
  singleSelectFields.forEach(field => {
    if (formData[field]) {
      params[field] = formData[field]
    }
  })

  if (formData.sortField) {
    params.sortField = formData.sortField
    params.sortOrder = formData.sortOrder || 'desc'
  }

  params.page = formData.page || 1
  params.size = formData.size || 20

  return params
}

// ==================== 搜索结果格式化 ====================

/**
 * 格式化搜索结果（添加高亮）
 */
export const formatSearchResults = (results, keyword) => {
  if (!keyword || !results) return results

  const escapeRegex = (str) => str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  const regex = new RegExp(`(${escapeRegex(keyword)})`, 'gi')

  return results.map(item => {
    const formatted = { ...item }

    const highlightFields = ['caseNo', 'caseName', 'description']
    highlightFields.forEach(field => {
      if (formatted[field] && typeof formatted[field] === 'string') {
        formatted[field + '_highlight'] = formatted[field].replace(
          regex,
          '<em class="search-highlight">$1</em>'
        )
      }
    })

    return formatted
  })
}

export default searchApi
