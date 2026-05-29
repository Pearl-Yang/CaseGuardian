import request from '@/utils/request'

/**
 * 启动预评任务
 */
export function startEvaluation(caseId, triggerType = 'auto') {
  return request({
    url: `/api/evaluation/start/${caseId}`,
    method: 'post',
    params: { triggerType }
  })
}

/**
 * 手动触发预评
 */
export function manualEvaluate(caseId) {
  return request({
    url: `/api/evaluation/manual/${caseId}`,
    method: 'post'
  })
}

/**
 * 停止预评任务
 */
export function stopEvaluation(taskId) {
  return request({
    url: `/api/evaluation/stop/${taskId}`,
    method: 'put'
  })
}

/**
 * 获取任务详情
 */
export function getTaskDetail(taskId) {
  return request({
    url: `/api/evaluation/task/${taskId}`,
    method: 'get'
  })
}

/**
 * 获取案件的所有问题
 */
export function getIssuesByCaseId(caseId) {
  return request({
    url: `/api/evaluation/issues/${caseId}`,
    method: 'get'
  })
}

/**
 * 获取任务的问题列表
 */
export function getIssuesByTaskId(taskId) {
  return request({
    url: `/api/evaluation/task/${taskId}/issues`,
    method: 'get'
  })
}

/**
 * 处理问题
 */
export function processIssue(issueId, handlerId) {
  return request({
    url: `/api/evaluation/issue/${issueId}/process`,
    method: 'put',
    params: { handlerId }
  })
}

/**
 * 解决问题
 */
export function resolveIssue(issueId, remark) {
  return request({
    url: `/api/evaluation/issue/${issueId}/resolve`,
    method: 'put',
    params: { remark }
  })
}

/**
 * 忽略问题
 */
export function ignoreIssue(issueId, reason) {
  return request({
    url: `/api/evaluation/issue/${issueId}/ignore`,
    method: 'put',
    params: { reason }
  })
}

/**
 * 获取预评任务列表
 */
export function getTaskList(status, evaluationType) {
  return request({
    url: '/api/evaluation/tasks',
    method: 'get',
    params: { status, evaluationType }
  })
}

/**
 * 人工复核任务
 */
export function manualReview(taskId, reviewerId, remark) {
  return request({
    url: `/api/evaluation/review/${taskId}`,
    method: 'post',
    params: { reviewerId, remark }
  })
}

/**
 * 获取评查报告
 */
export function getReport(taskId) {
  return request({
    url: `/api/evaluation/report/${taskId}`,
    method: 'get'
  })
}

/**
 * 获取质量检查规则列表
 */
export function getRules(category, target) {
  return request({
    url: '/api/evaluation/rules',
    method: 'get',
    params: { category, target }
  })
}

/**
 * 获取规则统计
 */
export function getRuleStatistics() {
  return request({
    url: '/api/evaluation/rules/statistics',
    method: 'get'
  })
}

/**
 * 获取待处理问题列表
 */
export function getPendingIssues() {
  return request({
    url: '/api/evaluation/pending-issues',
    method: 'get'
  })
}
