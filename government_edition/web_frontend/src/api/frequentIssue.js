import request from '@/utils/request'

/**
 * 获取多发问题汇总统计数据
 */
export function getFrequentIssuesSummary(params) {
  return request({
    url: '/api/frequent-issues/summary',
    method: 'get',
    params
  })
}

/**
 * 获取多发问题列表
 */
export function getFrequentIssuesList(params) {
  return request({
    url: '/api/frequent-issues/list',
    method: 'get',
    params
  })
}

/**
 * 按部门统计多发问题
 */
export function getIssuesByDept(params) {
  return request({
    url: '/api/frequent-issues/by-dept',
    method: 'get',
    params
  })
}

/**
 * 按案件类型统计多发问题
 */
export function getIssuesByCaseType(params) {
  return request({
    url: '/api/frequent-issues/by-case-type',
    method: 'get',
    params
  })
}

/**
 * 获取某个问题的典型案例列表
 */
export function getTypicalCases(params) {
  return request({
    url: '/api/frequent-issues/typical-cases',
    method: 'get',
    params
  })
}

/**
 * 获取多发问题趋势分析
 */
export function getIssueTrend(params) {
  return request({
    url: '/api/frequent-issues/trend',
    method: 'get',
    params
  })
}

/**
 * 获取问题等级分布
 */
export function getIssueLevelDistribution(params) {
  return request({
    url: '/api/frequent-issues/level-distribution',
    method: 'get',
    params
  })
}

/**
 * 获取问题处理情况统计
 */
export function getIssueStatusDistribution(params) {
  return request({
    url: '/api/frequent-issues/status-distribution',
    method: 'get',
    params
  })
}
