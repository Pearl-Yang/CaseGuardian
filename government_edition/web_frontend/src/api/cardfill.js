import axios from 'axios'
import { ref } from 'vue'

/**
 * 案卡回填API服务
 */
export const cardFillApi = {
  /**
   * 上传文书并触发回填
   */
  uploadDocument: (caseId, file, triggerMode = 'auto') => {
    const formData = new FormData()
    formData.append('file', file)
    return axios.post(`/api/card-fill/upload?caseId=${caseId}&triggerMode=${triggerMode}`, formData)
  },

  /**
   * 批量上传
   */
  batchUpload: (caseId, files, triggerMode = 'auto') => {
    const formData = new FormData()
    files.forEach(file => formData.append('files', file))
    return axios.post(`/api/card-fill/upload/batch?caseId=${caseId}&triggerMode=${triggerMode}`, formData)
  },

  /**
   * 手动触发回填
   */
  executeFill: (caseId, documentId) => {
    return axios.post(`/api/card-fill/execute?caseId=${caseId}&documentId=${documentId}`)
  },

  /**
   * 获取回填结果
   */
  getFillResult: (recordId) => {
    return axios.get(`/api/card-fill/result/${recordId}`)
  },

  /**
   * 获取最新回填记录
   */
  getLatestFill: (caseId) => {
    return axios.get(`/api/card-fill/result/case/${caseId}/latest`)
  },

  /**
   * 获取回填历史
   */
  getFillHistory: (caseId) => {
    return axios.get(`/api/card-fill/history/${caseId}`)
  },

  /**
   * 确认回填
   */
  confirmFill: (recordId, reviewer, corrections = {}, comment = '') => {
    return axios.post(`/api/card-fill/confirm/${recordId}?reviewer=${reviewer}&comment=${comment}`, corrections)
  },

  /**
   * 批量确认
   */
  batchConfirm: (recordIds, reviewer, corrections = {}, comment = '') => {
    return axios.post(`/api/card-fill/confirm/batch`, {
      recordIds,
      reviewer,
      corrections,
      comment
    })
  },

  /**
   * 驳回回填
   */
  rejectFill: (recordId, reviewer, reason) => {
    return axios.post(`/api/card-fill/reject/${recordId}?reviewer=${reviewer}&reason=${reason}`)
  },

  /**
   * 获取待审核列表
   */
  getPendingReview: (reviewer) => {
    return axios.get(`/api/card-fill/pending${reviewer ? `?reviewer=${reviewer}` : ''}`)
  },

  /**
   * 获取低置信度任务
   */
  getLowConfidenceTasks: () => {
    return axios.get(`/api/card-fill/low-confidence`)
  },

  /**
   * 获取统计数据
   */
  getStatistics: () => {
    return axios.get(`/api/card-fill/statistics`)
  },

  /**
   * 比较版本差异
   */
  compareVersions: (caseId, version1, version2) => {
    const params = {}
    if (version1) params.version1 = version1
    if (version2) params.version2 = version2
    return axios.get(`/api/card-fill/compare?caseId=${caseId}`, { params })
  }
}

export default cardFillApi
