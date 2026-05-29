/**
 * 文书自动生成API
 */
import request from '@/utils/request'

export default {
  /**
   * 获取文书模板列表
   * @param {Object} params - 查询参数
   * @param {string} params.templateType - 模板类型
   * @param {string} params.category - 模板分类
   */
  getTemplates(params) {
    return request({
      url: '/api/document-auto/templates',
      method: 'get',
      params
    })
  },

  /**
   * 获取模板详情
   * @param {string} templateCode - 模板代码
   */
  getTemplate(templateCode) {
    return request({
      url: `/api/document-auto/templates/${templateCode}`,
      method: 'get'
    })
  },

  /**
   * 获取模板变量定义
   * @param {string} templateCode - 模板代码
   */
  getTemplateVariables(templateCode) {
    return request({
      url: `/api/document-auto/templates/${templateCode}/variables`,
      method: 'get'
    })
  },

  /**
   * 预览生成的文书（不保存）
   * @param {Object} data - 请求数据
   * @param {string} data.templateCode - 模板代码
   * @param {Object} data.variables - 变量值
   */
  previewDocument(data) {
    return request({
      url: '/api/document-auto/preview',
      method: 'post',
      data
    })
  },

  /**
   * 生成文书并保存
   * @param {Object} data - 请求数据
   * @param {number} data.caseId - 案件ID
   * @param {string} data.templateCode - 模板代码
   * @param {Object} data.variables - 变量值
   * @param {number} data.userId - 用户ID
   * @param {string} data.userName - 用户姓名
   */
  generateDocument(data) {
    return request({
      url: '/api/document-auto/generate',
      method: 'post',
      data
    })
  },

  /**
   * 获取模板分类列表
   */
  getCategories() {
    return request({
      url: '/api/document-auto/categories',
      method: 'get'
    })
  },

  /**
   * 根据案件获取推荐模板
   * @param {number} caseId - 案件ID
   */
  getRecommendedTemplates(caseId) {
    return request({
      url: `/api/document-auto/templates/recommended/${caseId}`,
      method: 'get'
    })
  },

  /**
   * 从案件数据填充模板变量
   * @param {number} caseId - 案件ID
   * @param {string} templateCode - 模板代码
   */
  fillVariables(caseId, templateCode) {
    return request({
      url: `/api/document-auto/fill-variables/${caseId}`,
      method: 'get',
      params: { templateCode }
    })
  },

  /**
   * 保存模板
   * @param {Object} template - 模板数据
   * @param {number} userId - 用户ID
   * @param {string} userName - 用户姓名
   */
  saveTemplate(template, userId, userName) {
    return request({
      url: '/api/document-auto/templates/save',
      method: 'post',
      params: { userId, userName },
      data: template
    })
  },

  /**
   * 初始化默认模板
   */
  initDefaultTemplates() {
    return request({
      url: '/api/document-auto/templates/init',
      method: 'post'
    })
  }
}
