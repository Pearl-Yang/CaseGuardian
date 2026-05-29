/**
 * API请求封装
 */

import axios from 'axios'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 获取token的函数（兼容uni-app和web）
const getToken = () => {
  if (typeof uni !== 'undefined') {
    return uni.getStorageSync('token')
  }
  return localStorage.getItem('token')
}

// 存储token的函数
const setToken = (token) => {
  if (typeof uni !== 'undefined') {
    uni.setStorageSync('token', token)
  } else {
    localStorage.setItem('token', token)
  }
}

// 清除token的函数
const clearToken = () => {
  if (typeof uni !== 'undefined') {
    uni.removeStorageSync('token')
  } else {
    localStorage.removeItem('token')
  }
}

// 显示提示的函数（兼容uni-app和web）
const showToast = (options) => {
  if (typeof uni !== 'undefined') {
    uni.showToast({
      title: options.title || '',
      icon: options.icon || 'none',
      duration: options.duration || 2000
    })
  } else {
    // Web环境下使用ElMessage
    import('element-plus').then(({ ElMessage }) => {
      ElMessage({
        message: options.title,
        type: options.icon === 'success' ? 'success' : options.icon === 'error' ? 'error' : 'info',
        duration: options.duration || 2000
      })
    })
  }
}

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 添加token
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    // 统一响应码处理
    if (res.code !== 200) {
      showToast({
        title: res.message || '请求失败',
        icon: 'error'
      })
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  error => {
    console.error('API错误:', error)
    showToast({
      title: error.message || '网络请求失败',
      icon: 'error'
    })
    return Promise.reject(error)
  }
)

// ==================== 认证相关API ====================

/**
 * 认证相关API
 */
export const authApi = {
  // 用户登录（密码登录）
  login(data) {
    return service.post('/auth/login', data)
  },

  // 账号密码登录
  loginByPassword(data) {
    return service.post('/auth/login/password', data)
  },

  // 短信验证码登录
  loginBySms(data) {
    return service.post('/auth/login/sms', data)
  },

  // 发送登录短信验证码
  sendLoginSmsCode(data) {
    return service.post('/auth/login/sms/send', data)
  },

  // 获取微信登录二维码
  getLoginQrcode() {
    return service.post('/auth/login/qrcode/generate')
  },

  // 获取二维码扫描状态
  getQrcodeStatus(uuid) {
    return service.get(`/auth/login/qrcode/status/${uuid}`)
  },

  // 用户注册
  register(data) {
    return service.post('/auth/register', data)
  },

  // 退出登录
  logout() {
    return service.post('/auth/logout')
  },

  // 刷新Token
  refreshToken() {
    return service.post('/auth/refresh')
  },

  // 获取验证码
  getCaptcha() {
    return service.get('/auth/captcha')
  }
}

/**
 * 用户相关API
 */
export const userApi = {
  // 获取用户资料
  getProfile() {
    return service.get('/users/profile')
  },

  // 更新用户资料
  updateProfile(data) {
    return service.put('/users/profile', data)
  },

  // 获取用户成就
  getAchievements() {
    return service.get('/users/achievements')
  },

  // 获取学习记录
  getLearningRecords(params) {
    return service.get('/users/records', { params })
  },

  // 获取收藏列表
  getCollections(params) {
    return service.get('/users/collections', { params })
  },

  // 添加收藏
  addCollection(data) {
    return service.post('/users/collections', data)
  },

  // 取消收藏
  removeCollection(id) {
    return service.delete(`/users/collections/${id}`)
  },

  // 获取笔记列表
  getNotes(params) {
    return service.get('/users/notes', { params })
  },

  // 创建笔记
  createNote(data) {
    return service.post('/users/notes', data)
  },

  // 更新笔记
  updateNote(id, data) {
    return service.put(`/users/notes/${id}`, data)
  },

  // 删除笔记
  deleteNote(id) {
    return service.delete(`/users/notes/${id}`)
  },

  // 获取学习统计
  getLearningStats() {
    return service.get('/statistics/learning')
  },

  // 获取排行榜
  getRankings() {
    return service.get('/statistics/rankings')
  }
}

// ==================== 模块化API ====================

/**
 * 案件相关API
 */
export const caseApi = {
  // 获取案件列表
  getList(params) {
    return service.get('/cases', { params })
  },

  // 获取案件详情
  getDetail(id) {
    return service.get(`/cases/${id}`)
  },

  // 更新案件进度
  updateProgress(id, data) {
    return service.put(`/cases/${id}/progress`, data)
  },

  // 批量获取案件
  batchGet(ids) {
    return service.post('/cases/batch', { ids })
  }
}

/**
 * 预警相关API
 */
export const warningApi = {
  // 获取预警列表
  getList(params) {
    return service.get('/warnings', { params })
  },

  // 智能分析案件
  analyzeCase(caseId) {
    return service.post('/warnings/analyze', { caseId })
  },

  // 处理预警
  handle(id, data) {
    return service.put(`/warnings/${id}/handle`, data)
  },

  // 获取预警统计
  getStats() {
    return service.get('/warnings/stats')
  }
}

/**
 * 规则引擎API
 */
export const ruleApi = {
  // 获取规则列表
  getList(params) {
    return service.get('/rules', { params })
  },

  // 创建规则
  create(data) {
    return service.post('/rules', data)
  },

  // 更新规则
  update(id, data) {
    return service.put(`/rules/${id}`, data)
  },

  // 删除规则
  delete(id) {
    return service.delete(`/rules/${id}`)
  },

  // 启用/禁用规则
  toggle(id, enabled) {
    return service.patch(`/rules/${id}/status`, { enabled })
  }
}

/**
 * 统计分析API
 */
export const statisticsApi = {
  // 获取总览数据
  getOverview(params) {
    return service.get('/statistics/overview', { params })
  },

  // 获取趋势数据
  getTrend(params) {
    return service.get('/statistics/trend', { params })
  },

  // 导出报表
  export(params) {
    return service.post('/statistics/export', params, {
      responseType: 'blob'
    })
  }
}

/**
 * 系统配置API
 */
export const systemApi = {
  // 获取部门列表
  getDepartments() {
    return service.get('/departments')
  },

  // 获取预警类型
  getWarningTypes() {
    return service.get('/warning-types')
  }
}

// ==================== 知识库相关API ====================

/**
 * 知识库API
 */
export const knowledgeApi = {
  // 获取知识列表
  getList(params) {
    return service.get('/knowledge', { params })
  },

  // 获取知识详情
  getDetail(id) {
    return service.get(`/knowledge/${id}`)
  },

  // 获取知识分类
  getCategories() {
    return service.get('/knowledge/categories')
  },

  // 收藏知识
  collect(id) {
    return service.post(`/knowledge/${id}/collect`)
  },

  // 取消收藏
  uncollect(id) {
    return service.delete(`/knowledge/${id}/collect`)
  },

  // 添加笔记
  addNote(id, data) {
    return service.post(`/knowledge/${id}/notes`, data)
  },

  // 获取笔记
  getNotes(id, params) {
    return service.get(`/knowledge/${id}/notes`, { params })
  }
}

// ==================== 案例库相关API ====================

/**
 * 案例库API
 */
export const caseLibraryApi = {
  // 获取案例列表
  getList(params) {
    return service.get('/cases', { params })
  },

  // 获取案例详情
  getDetail(id) {
    return service.get(`/cases/${id}`)
  },

  // 获取案例讨论
  getDiscussions(id, params) {
    return service.get(`/cases/${id}/discussions`, { params })
  },

  // 添加讨论
  addDiscussion(id, data) {
    return service.post(`/cases/${id}/discussions`, data)
  },

  // 收藏案例
  collect(id) {
    return service.post(`/cases/${id}/collect`)
  },

  // 取消收藏
  uncollect(id) {
    return service.delete(`/cases/${id}/collect`)
  },

  // AI分析案例
  analyzeCase(id) {
    return service.post(`/cases/${id}/analyze`)
  },

  // 获取相似案例
  getSimilarCases(id, params) {
    return service.post('/ai/similar-cases', { caseId: id, ...params })
  }
}

// ==================== 竞赛相关API ====================

/**
 * 竞赛API
 */
export const competitionApi = {
  // 获取竞赛列表
  getList(params) {
    return service.get('/competitions', { params })
  },

  // 获取竞赛详情
  getDetail(id) {
    return service.get(`/competitions/${id}`)
  },

  // 报名竞赛
  join(id) {
    return service.post(`/competitions/${id}/join`)
  },

  // 取消报名
  cancelJoin(id) {
    return service.delete(`/competitions/${id}/join`)
  },

  // 开始答题
  start(id) {
    return service.post(`/competitions/${id}/start`)
  },

  // 提交答案
  submit(id, data) {
    return service.post(`/competitions/${id}/submit`, data)
  },

  // 获取排行榜
  getRankings(id) {
    return service.get(`/competitions/${id}/rankings`)
  },

  // 获取我的参赛记录
  getMyRecords(params) {
    return service.get('/competitions/my-records', { params })
  }
}

/**
 * 题目API
 */
export const questionApi = {
  // 获取题目列表
  getList(params) {
    return service.get('/questions', { params })
  },

  // 获取题目详情
  getDetail(id) {
    return service.get(`/questions/${id}`)
  },

  // 收藏题目
  collect(id) {
    return service.post(`/questions/${id}/collect`)
  },

  // 获取收藏的题目
  getCollected(params) {
    return service.get('/questions/collected', { params })
  },

  // 练习模式答题
  practice(data) {
    return service.post('/questions/practice', data)
  }
}

export default service
