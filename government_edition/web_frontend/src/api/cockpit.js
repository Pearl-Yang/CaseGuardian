import request from '@/utils/request'

/**
 * 获取驾驶舱概览数据
 */
export function getCockpitOverview() {
  return request({
    url: '/api/cockpit/overview',
    method: 'get'
  })
}

/**
 * 获取学习管理维度数据
 */
export function getLearningData(params) {
  return request({
    url: '/api/cockpit/learning',
    method: 'get',
    params
  })
}

/**
 * 获取案件管理维度数据
 */
export function getCaseData(params) {
  return request({
    url: '/api/cockpit/case',
    method: 'get',
    params
  })
}

/**
 * 获取质量管理维度数据
 */
export function getQualityData(params) {
  return request({
    url: '/api/cockpit/quality',
    method: 'get',
    params
  })
}

/**
 * 获取下钻数据
 */
export function getDrillDownData(dimension, targetId) {
  return request({
    url: '/api/cockpit/drill-down',
    method: 'get',
    params: { dimension, targetId }
  })
}

/**
 * 获取研判会商列表
 */
export function getMeetings() {
  return request({
    url: '/api/cockpit/meetings',
    method: 'get'
  })
}
