/**
 * 案件文档版本管理API
 * 提供文档版本管理、对比、矛盾检测等功能
 */

import request from '@/utils/request';

/**
 * 创建文档
 * @param {Object} data - 文档数据
 * @param {number} data.caseId - 案件ID
 * @param {string} data.documentType - 文档类型
 * @param {string} data.documentName - 文档名称
 * @param {string} data.content - 文档内容
 * @param {number} data.userId - 用户ID
 * @param {string} data.userName - 用户名
 */
export function createDocument(data) {
  return request({
    url: '/api/case-document/create',
    method: 'post',
    data
  });
}

/**
 * 提交新版本
 * @param {number} documentId - 文档ID
 * @param {Object} data - 版本数据
 * @param {string} data.content - 新版本内容
 * @param {string} data.changeSummary - 变更摘要
 * @param {string} data.changeType - 变更类型（create/update/amend/supplement）
 * @param {number} data.userId - 用户ID
 * @param {string} data.userName - 用户名
 */
export function submitNewVersion(documentId, data) {
  return request({
    url: `/api/case-document/${documentId}/submit-version`,
    method: 'post',
    data
  });
}

/**
 * 获取版本历史
 * @param {number} documentId - 文档ID
 */
export function getVersionHistory(documentId) {
  return request({
    url: `/api/case-document/${documentId}/versions`,
    method: 'get'
  });
}

/**
 * 获取指定版本
 * @param {number} documentId - 文档ID
 * @param {number} versionNumber - 版本号
 */
export function getVersion(documentId, versionNumber) {
  return request({
    url: `/api/case-document/${documentId}/version/${versionNumber}`,
    method: 'get'
  });
}

/**
 * 对比两个版本
 * @param {number} documentId - 文档ID
 * @param {number} versionFrom - 起始版本号
 * @param {number} versionTo - 目标版本号
 */
export function compareVersions(documentId, versionFrom, versionTo) {
  return request({
    url: `/api/case-document/${documentId}/compare`,
    method: 'get',
    params: { versionFrom, versionTo }
  });
}

/**
 * 获取当前版本
 * @param {number} documentId - 文档ID
 */
export function getCurrentVersion(documentId) {
  return request({
    url: `/api/case-document/${documentId}/current-version`,
    method: 'get'
  });
}

/**
 * 撤销到指定版本
 * @param {number} documentId - 文档ID
 * @param {number} versionNumber - 目标版本号
 * @param {Object} data - 用户数据
 */
export function rollbackToVersion(documentId, versionNumber, data) {
  return request({
    url: `/api/case-document/${documentId}/rollback/${versionNumber}`,
    method: 'post',
    data
  });
}

/**
 * 获取案件的所有文档
 * @param {number} caseId - 案件ID
 */
export function getCaseDocuments(caseId) {
  return request({
    url: `/api/case-document/case/${caseId}`,
    method: 'get'
  });
}

/**
 * 更新审批状态
 * @param {number} versionId - 版本ID
 * @param {Object} data - 审批数据
 */
export function updateApproveStatus(versionId, data) {
  return request({
    url: `/api/case-document/approve/${versionId}`,
    method: 'post',
    data
  });
}

/**
 * 获取矛盾检测记录
 * @param {number} caseId - 案件ID
 */
export function getContradictions(caseId) {
  return request({
    url: `/api/case-document/contradictions/${caseId}`,
    method: 'get'
  });
}

/**
 * 标记矛盾状态
 * @param {number} contradictionId - 矛盾记录ID
 * @param {Object} data - 状态数据
 */
export function updateContradictionStatus(contradictionId, data) {
  return request({
    url: `/api/case-document/contradiction/${contradictionId}/status`,
    method: 'post',
    data
  });
}

/**
 * 手动添加矛盾记录
 * @param {Object} data - 矛盾数据
 */
export function addManualContradiction(data) {
  return request({
    url: '/api/case-document/contradiction/manual',
    method: 'post',
    data
  });
}

/**
 * 对比分析（获取详细差异信息）
 * @param {number} documentId - 文档ID
 * @param {number} versionFrom - 起始版本号
 * @param {number} versionTo - 目标版本号
 */
export function compareAnalysis(documentId, versionFrom, versionTo) {
  return request({
    url: '/api/case-document/compare/analysis',
    method: 'get',
    params: { documentId, versionFrom, versionTo }
  });
}

/**
 * 检测案件中的所有矛盾
 * @param {number} caseId - 案件ID
 */
export function detectContradictions(caseId) {
  return request({
    url: `/api/case-document/detect-contradictions/${caseId}`,
    method: 'get'
  });
}

/**
 * 风险分析
 * @param {number} documentId - 文档ID
 * @param {number} versionFrom - 起始版本号
 * @param {number} versionTo - 目标版本号
 */
export function analyzeRisk(documentId, versionFrom, versionTo) {
  return request({
    url: '/api/case-document/risk-analysis',
    method: 'get',
    params: { documentId, versionFrom, versionTo }
  });
}

/**
 * 文档类型常量
 */
export const DOCUMENT_TYPES = {
  petition: '起诉状',
  response: '答辩状',
  evidence: '证据',
  evidence_list: '证据清单',
  judgment: '判决书',
  trial_record: '庭审笔录',
  mediation: '调解协议',
  appeal: '上诉状',
  other: '其他文书'
};

/**
 * 变更类型常量
 */
export const CHANGE_TYPES = {
  create: '新建',
  update: '修改',
  amend: '修订',
  supplement: '补充'
};

/**
 * 审批状态常量
 */
export const APPROVE_STATUS = {
  pending: '待审批',
  approved: '已通过',
  rejected: '已驳回'
};

/**
 * 矛盾类型常量
 */
export const CONTRADICTION_TYPES = {
  fact: '事实矛盾',
  amount: '金额矛盾',
  date: '日期矛盾',
  party: '当事人矛盾',
  other: '其他矛盾'
};

/**
 * 严重程度常量
 */
export const SEVERITY_LEVELS = {
  info: '提示',
  warning: '警告',
  error: '错误'
};

/**
 * 矛盾状态常量
 */
export const CONTRADICTION_STATUS = {
  detected: '已检测',
  reviewed: '已审核',
  resolved: '已解决',
  ignored: '已忽略'
};
