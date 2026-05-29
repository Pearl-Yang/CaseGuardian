import request from '@/utils/request'

/**
 * 财物同步相关API
 */
export const assetSyncApi = {
  /**
   * 获取部门财物统计（部门负责人视角）
   */
  getDeptStatistics(departmentId) {
    return request.get(`/api/asset-sync/department/${departmentId}/statistics`)
  },

  /**
   * 获取全院财物统计（院领导视角）
   */
  getCourtStatistics() {
    return request.get('/api/asset-sync/court/statistics')
  },

  /**
   * 获取部门同步概览
   */
  getDeptSyncOverview(departmentId) {
    return request.get(`/api/asset-sync/department/${departmentId}/overview`)
  },

  /**
   * 获取评审用财物清单
   */
  getReviewList(params) {
    return request.get('/api/asset-sync/review/list', { params })
  },

  /**
   * 核对评审
   */
  verifyForReview(caseId) {
    return request.get(`/api/asset-sync/verify/${caseId}`)
  },

  /**
   * 获取同步记录历史
   */
  getSyncHistory(caseId) {
    return request.get(`/api/asset-sync/history/${caseId}`)
  },

  /**
   * 获取最新同步快照
   */
  getLatestSnapshot(caseId) {
    return request.get(`/api/asset-sync/snapshot/${caseId}`)
  },

  /**
   * 手动触发同步
   */
  triggerSync(assetId, operationType, operatorName = 'system') {
    return request.post('/api/asset-sync/trigger', null, {
      params: { assetId, operationType, operatorName }
    })
  },

  /**
   * 批量核对评审
   */
  batchVerify(departmentId, reviewPeriod) {
    return request.post('/api/asset-sync/batch-verify', null, {
      params: { departmentId, reviewPeriod }
    })
  }
}

export default assetSyncApi
