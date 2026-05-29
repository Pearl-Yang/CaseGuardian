// 文书智能分类工具函数

// 文书类型关键词映射
const DOCUMENT_KEYWORDS = {
  // 民事案件
  filing: {
    id: 'filing',
    civil: ['立案登记表', '受理通知书', '应诉通知书', '案件受理', '立案审查'],
    criminal: ['受案登记表', '立案决定书', '受案回执', '受理案件通知书'],
    administrative: ['立案登记表', '案件受理通知书', '不予立案裁定']
  },
  trial_delivery: {
    id: 'trial_delivery',
    civil: ['起诉状副本', '应诉通知书', '举证通知书', '开庭传票', '送达回证'],
    criminal: ['起诉书副本', '送达回执', '出庭通知书', '传票'],
    administrative: ['起诉状副本', '应诉通知书', '开庭传票']
  },
  trial_defense: {
    id: 'trial_defense',
    civil: ['答辩状', '答辩状副本', '代理词', '质证意见'],
    criminal: ['辩护词', '辩护意见', '不起诉意见书'],
    administrative: ['答辩状', '提交证据清单']
  },
  trial_evidence: {
    id: 'trial_evidence',
    civil: ['证据清单', '证据交换笔录', '鉴定申请书', '调查取证申请书'],
    criminal: ['鉴定意见', '证人证言', '勘验检查笔录', '证据目录'],
    administrative: ['证据清单', '现场笔录', '鉴定意见']
  },
  trial_hearing: {
    id: 'trial_hearing',
    civil: ['庭审笔录', '开庭笔录', '法庭辩论记录', '调解笔录', '最后陈述笔录'],
    criminal: ['讯问笔录', '询问笔录', '庭审笔录', '法庭笔录'],
    administrative: ['开庭笔录', '庭审记录', '询问笔录']
  },
  adjudication_judgment: {
    id: 'adjudication_judgment',
    civil: ['判决书', '民事判决书', '调解书', '民事调解书', '裁定书'],
    criminal: ['刑事判决书', '刑事裁定书', '刑事附带民事判决书'],
    administrative: ['行政判决书', '行政裁定书', '行政赔偿判决书']
  },
  execution_appeal: {
    id: 'execution_appeal',
    civil: ['上诉状', '上诉答辩状', '二审答辩状'],
    criminal: ['抗诉书', '上诉状', '二审答辩状'],
    administrative: ['上诉状', '行政上诉状']
  },
  execution_enforcement: {
    id: 'execution_enforcement',
    civil: ['执行申请书', '执行通知书', '财产查控材料', '执行裁定书'],
    criminal: ['执行通知书', '刑罚执行记录', '暂予监外执行决定书'],
    administrative: ['执行申请书', '执行令']
  },
  execution_archive: {
    id: 'execution_archive',
    all: ['归档清单', '案卷目录', '卷宗材料', '电子卷宗', '归档证明']
  }
}

// 流程节点映射
const NODE_MAPPING = {
  filing_1: { name: '立案审查', stage: 'filing', caseTypes: ['civil', 'criminal', 'administrative'] },
  filing_2: { name: '案件受理', stage: 'filing', caseTypes: ['civil', 'criminal', 'administrative'] },
  trial_1: { name: '送达起诉', stage: 'trial', caseTypes: ['civil', 'criminal', 'administrative'] },
  trial_2: { name: '被告答辩', stage: 'trial', caseTypes: ['civil', 'criminal', 'administrative'] },
  trial_3: { name: '庭前准备', stage: 'trial', caseTypes: ['civil', 'criminal', 'administrative'] },
  trial_4: { name: '开庭审理', stage: 'trial', caseTypes: ['civil', 'criminal', 'administrative'] },
  trial_5: { name: '合议庭评议', stage: 'trial', caseTypes: ['civil', 'criminal', 'administrative'] },
  adjudication_1: { name: '作出判决', stage: 'adjudication', caseTypes: ['civil', 'criminal', 'administrative'] },
  adjudication_2: { name: '送达判决', stage: 'adjudication', caseTypes: ['civil', 'criminal', 'administrative'] },
  execution_1: { name: '上诉处理', stage: 'execution', caseTypes: ['civil', 'criminal', 'administrative'] },
  execution_2: { name: '判决生效', stage: 'execution', caseTypes: ['civil', 'criminal', 'administrative'] },
  execution_3: { name: '强制执行', stage: 'execution', caseTypes: ['civil', 'criminal', 'administrative'] },
  execution_4: { name: '案件归档', stage: 'execution', caseTypes: ['civil', 'criminal', 'administrative'] }
}

/**
 * 智能识别文书类型
 * @param {string} documentName - 文书名称
 * @param {string} caseType - 案件类型（可选）
 * @returns {Object} 分类结果
 */
export const classifyDocument = (documentName, caseType = null) => {
  const name = documentName.trim().toLowerCase()

  let bestMatch = null
  let maxScore = 0

  // 遍历所有关键词进行匹配
  Object.entries(DOCUMENT_KEYWORDS).forEach(([category, config]) => {
    Object.entries(config).forEach(([type, keywords]) => {
      // 如果不是案件类型指定或关键词对所有案件都有效
      if (!caseType || keywords.includes(caseType) || type === 'all') {
        const score = calculateMatchScore(name, keywords)

        if (score > maxScore) {
          maxScore = score
          bestMatch = {
            category,
            keywords,
            score,
            matchedKeywords: getMatchedKeywords(name, keywords)
          }
        }
      }
    })
  })

  // 基于最佳匹配推断节点
  let result = {
    stage: 'unknown',
    nodeType: 'unknown',
    confidence: 0,
    basis: []
  }

  if (bestMatch && bestMatch.score > 0.3) {
    const nodeMapping = mapCategoryToNode(bestMatch.category, caseType)
    result = {
      ...nodeMapping,
      confidence: Math.min(Math.round(bestMatch.score * 100), 100),
      basis: bestMatch.matchedKeywords
    }
  }

  return result
}

/**
 * 计算关键词匹配分数
 */
const calculateMatchScore = (text, keywords) => {
  let matchCount = 0
  keywords.forEach(keyword => {
    if (text.includes(keyword.toLowerCase())) {
      matchCount++
    }
  })
  return matchCount / keywords.length
}

/**
 * 获取匹配的关键词
 */
const getMatchedKeywords = (text, keywords) => {
  return keywords.filter(keyword => text.includes(keyword.toLowerCase()))
}

/**
 * 根据类别映射到流程节点
 */
const mapCategoryToNode = (category, caseType) => {
  // 默认返回民事案件配置
  const defaultType = caseType || 'civil'

  switch (category) {
    case 'filing':
      return { stage: 'filing', nodeType: 'filing_1' }
    case 'trial_delivery':
      return { stage: 'trial', nodeType: 'trial_1' }
    case 'trial_defense':
      return { stage: 'trial', nodeType: 'trial_2' }
    case 'trial_evidence':
      return { stage: 'trial', nodeType: 'trial_3' }
    case 'trial_hearing':
      return { stage: 'trial', nodeType: 'trial_4' }
    case 'adjudication_judgment':
      return { stage: 'adjudication', nodeType: 'adjudication_1' }
    case 'execution_appeal':
      return { stage: 'execution', nodeType: 'execution_1' }
    case 'execution_enforcement':
      return { stage: 'execution', nodeType: 'execution_3' }
    case 'execution_archive':
      return { stage: 'execution', nodeType: 'execution_4' }
    default:
      return { stage: 'trial', nodeType: 'trial_1' }
  }
}

/**
 * 获取文书建议的关联案件
 * @param {string} documentName - 文书名称
 * @param {Array} cases - 案件列表
 * @returns {Object} 最匹配的案件
 */
export const suggestRelatedCase = (documentName, cases) => {
  if (!cases || cases.length === 0) return null

  let bestMatch = null
  let maxScore = 0

  const name = documentName.toLowerCase()

  cases.forEach(caseItem => {
    const caseNo = (caseItem.caseNo || '').toLowerCase()
    const caseName = (caseItem.caseName || '').toLowerCase()

    // 计算匹配分数
    let score = 0
    if (caseNo.includes(name) || name.includes(caseNo)) score += 0.5
    if (caseName.includes(name) || name.includes(caseName)) score += 0.3

    // 查找当事人名称
    if (caseItem.parties) {
      const partiesStr = typeof caseItem.parties === 'string' ? caseItem.parties : JSON.stringify(caseItem.parties).toLowerCase()
      if (partiesStr.includes(name)) score += 0.2
    }

    if (score > maxScore) {
      maxScore = score
      bestMatch = caseItem
    }
  })

  // 只有当匹配分数超过阈值时才返回
  return maxScore > 0.2 ? bestMatch : null
}

/**
 * 批量分类文书
 * @param {Array} documents - 文书列表 [{name, caseType}]
 * @returns {Array} 分类结果列表
 */
export const batchClassifyDocuments = (documents) => {
  return documents.map(doc => ({
    ...doc,
    classification: classifyDocument(doc.name, doc.caseType)
  }))
}

/**
 * 验证文书分类的合理性
 * @param {Object} document - 文书对象
 * @param {Array} caseProcessNodes - 案件流程节点配置
 * @returns {Array} 错误列表
 */
export const validateDocumentClassification = (document, caseProcessNodes) => {
  const errors = []

  // 检查节点是否存在于流程中
  const nodeExists = caseProcessNodes.some(n => n.id === document.nodeType)
  if (!nodeExists) {
    errors.push('所选流程节点在当前案件类型中不存在')
  }

  // 检查日期是否合理（不能晚于今天）
  if (document.date && new Date(document.date) > new Date()) {
    errors.push('文书日期不能晚于当前日期')
  }

  return errors
}

/**
 * 获取文书分类统计
 * @param {Array} documents - 文书列表
 * @returns {Object} 统计信息
 */
export const getDocumentStatistics = (documents) => {
  const stats = {
    total: documents.length,
    byStage: {},
    byNode: {},
    byCaseType: {},
    pendingReview: 0,
    reviewed: 0
  }

  documents.forEach(doc => {
    // 按阶段统计
    stats.byStage[doc.stageName || '未分类'] = (stats.byStage[doc.stageName || '未分类'] || 0) + 1

    // 按节点统计
    stats.byNode[doc.nodeName || '未分类'] = (stats.byNode[doc.nodeName || '未分类'] || 0) + 1

    // 按案件类型统计
    const caseTypeName = doc.caseType === 'civil' ? '民事' :
                         doc.caseType === 'criminal' ? '刑事' : '行政'
    stats.byCaseType[caseTypeName] = (stats.byCaseType[caseTypeName] || 0) + 1

    // 审核状态统计
    if (doc.status === 'pending') {
      stats.pendingReview++
    } else if (doc.status === 'completed') {
      stats.reviewed++
    }
  })

  return stats
}

/**
 * 导出文书数据
 * @param {Array} documents - 文书列表
 * @returns {string} CSV格式的数据
 */
export const exportDocumentsToCSV = (documents) => {
  const headers = ['文书名称', '关联案件', '案件类型', '流程阶段', '流程节点', '日期', '状态', '备注']
  const rows = documents.map(doc => {
    const caseType = doc.caseType === 'civil' ? '民事' :
                    doc.caseType === 'criminal' ? '刑事' : '行政'
    const status = doc.statusText || '未知'

    return [
      doc.name,
      doc.caseName,
      caseType,
      doc.stageName,
      doc.nodeName,
      doc.date,
      status,
      doc.remark || ''
    ]
  })

  const csvContent = [headers, ...rows].map(row => row.join(',')).join('\n')
  return '\ufeff' + csvContent // 添加BOM以支持中文
}
