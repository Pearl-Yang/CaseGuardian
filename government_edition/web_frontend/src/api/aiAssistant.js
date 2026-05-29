import request from '@/utils/request'

/**
 * AI助手 - 智能问答
 */
export function chatWithAI(params) {
  return request({
    url: '/api/ai-assistant/chat',
    method: 'post',
    data: params
  })
}

/**
 * 文档质量检查
 */
export function checkDocumentQuality(documentId, caseId) {
  return request({
    url: '/api/ai-assistant/check-quality',
    method: 'post',
    params: { documentId, caseId }
  })
}

/**
 * 相似案例推荐
 */
export function getSimilarCases(params) {
  return request({
    url: '/api/ai-assistant/similar-cases',
    method: 'post',
    data: params
  })
}

/**
 * 法律依据查询
 */
export function queryLegalBasis(query) {
  return request({
    url: '/api/ai-assistant/legal-basis',
    method: 'post',
    data: { query }
  })
}

/**
 * 生成法律文书
 */
export function generateDocument(params) {
  return request({
    url: '/api/ai-assistant/generate-document',
    method: 'post',
    data: params
  })
}

/**
 * 案件分析
 */
export function analyzeCase(caseId) {
  return request({
    url: '/api/ai-assistant/analyze-case',
    method: 'post',
    params: { caseId }
  })
}

/**
 * 生成学习路径
 */
export function generateLearningPath(userId, goal) {
  return request({
    url: '/api/ai-assistant/learning-path',
    method: 'post',
    params: { userId, goal }
  })
}

/**
 * 预测案件结果
 */
export function predictCaseOutcome(caseId) {
  return request({
    url: '/api/ai-assistant/predict-outcome',
    method: 'post',
    params: { caseId }
  })
}
