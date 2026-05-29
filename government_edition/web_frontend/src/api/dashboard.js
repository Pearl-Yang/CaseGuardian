import request from '@/utils/request'

/**
 * 获取大屏概览统计
 */
export function getDashboardOverview() {
  return request({
    url: '/dashboard/overview',
    method: 'get'
  })
}

/**
 * 获取案件趋势数据
 */
export function getCaseTrend() {
  return request({
    url: '/dashboard/case-trend',
    method: 'get'
  })
}

/**
 * 获取案件类型分布
 */
export function getCaseTypeDistribution() {
  return request({
    url: '/dashboard/case-type-distribution',
    method: 'get'
  })
}

/**
 * 获取部门负责人专属数据
 */
export function getDeptHeadData() {
  return request({
    url: '/dashboard/dept-head',
    method: 'get'
  })
}

/**
 * 获取案件受理人专属数据
 */
export function getCaseHandlerData() {
  return request({
    url: '/dashboard/case-handler',
    method: 'get'
  })
}

/**
 * 获取文件管理统计数据
 */
export function getDocumentStats() {
  return request({
    url: '/dashboard/document-stats',
    method: 'get'
  })
}

/**
 * 获取财物统计
 */
export function getAssetStats(caseId) {
  return request({
    url: '/dashboard/asset-stats',
    method: 'get',
    params: { caseId }
  })
}

/**
 * 获取实时数据
 */
export function getRealTimeData() {
  return request({
    url: '/dashboard/real-time',
    method: 'get'
  })
}
