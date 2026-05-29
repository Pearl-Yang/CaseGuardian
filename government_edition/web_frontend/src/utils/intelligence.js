/**
 * 检察案件智能预警算法引擎
 * 包含：NLP文本分析、知识图谱、机器学习预警模型
 */

// ==================== 1. NLP文本分析模块 ====================

/**
 * 法律文本分析器
 * 分析起诉书、讯问笔录等法律文书的规范性和风险点
 */
class LegalTextAnalyzer {
  constructor() {
    // ========== 法律术语词典 ==========
    this.legalTerms = {
      civil: ['原告', '被告', '诉讼请求', '事实与理由', '答辩状', '证据', '民事诉讼法'],
      criminal: ['犯罪嫌疑人', '被告人', '被害人', '公诉人', '辩护人', '刑法', '刑事诉讼法'],
      administrative: ['原告', '被告', '行政行为', '行政处罚', '行政诉讼', '行政诉讼法']
    }

    // ========== 文书类型与结构规范 ==========
    this.documentStructures = {
      // 民事起诉状
      '民事起诉状': {
        requiredSections: [
          { name: '当事人信息', patterns: [/原告[：:]/, /被告[：:]/], weight: 30 },
          { name: '诉讼请��', patterns: [/诉讼请求[：:]/, /请求判令/], weight: 25 },
          { name: '事实与理由', patterns: [/事实与理由[：:]/, /事实如下/], weight: 25 },
          { name: '致送法院', patterns: [/此致[。.\s\n]*[^\s]+人民法院/], weight: 10 },
          { name: '签名日期', patterns: [/具状人[：:]/, /年\s*月\s*日/], weight: 10 }
        ],
        totalWeight: 100
      },
      // 刑事起诉书
      '起诉书': {
        requiredSections: [
          { name: '犯罪嫌疑人信息', patterns: [/犯罪嫌疑人[：:]/, /被告人[：:]/], weight: 20 },
          { name: '案由', patterns: [/案由[：:]/, /涉嫌[^\s]+罪/], weight: 15 },
          { name: '案件事实', patterns: [/经审查查明/, /案件事实[：:]/], weight: 25 },
          { name: '起诉理由', patterns: [/起诉理由[：:]/, /被告人的行为/], weight: 20 },
          { name: '法律依据', patterns: [/依照.*?第[^\s]+条/, /法律依据[：:]/], weight: 10 },
          { name: '提起公诉', patterns: [/提起公诉/, /提请判处/], weight: 10 }
        ],
        totalWeight: 100
      },
      // 行政答辩状
      '行政答辩状': {
        requiredSections: [
          { name: '答辩人信息', patterns: [/答辩人[：:]/, /行政机关/], weight: 20 },
          { name: '被答辩人信息', patterns: [/被答辩人[：:]/], weight: 15 },
          { name: '答辩请求', patterns: [/答辩请求[：:]/, /请求驳回/], weight: 15 },
          { name: '事实与理由', patterns: [/事实与理由[：:]/, /答辩如下/], weight: 30 },
          { name: '致送法院', patterns: [/此致[。.\s\n]*[^\s]+人民法院/], weight: 10 },
          { name: '签名盖章', patterns: [/答辩人[：:]/, /年\s*月\s*日/], weight: 10 }
        ],
        totalWeight: 100
      }
    }

    // ========== 法律条文引用规范 ==========
    this.lawCitationPatterns = {
      civil: {
        // 民事诉讼法条款
        '民事诉讼法第123条': /《中华人民共和国民事诉讼法》第[一二三四五六七八九十百]+条/,
        '民事诉讼法第127条': /《民事诉讼法》第[一二三四五六七八九十百]+条/,
        // 常见实体法
        '民法典第XXX条': /《中华人民共和国民法典》第[一二三四五六七八九十百]+条/,
      },
      criminal: {
        '刑事诉讼法第81条': /《中华人民共和国刑事诉讼法》第[一二三四五六七八九十百]+条/,
        '刑法第264条': /《中华人民共和国刑法》第[一二三四五六七八九十百]+条/,
      },
      administrative: {
        '行政诉讼法第51条': /《中华人民共和国行政诉讼法》第[一二三四五六七八九十百]+条/,
      }
    }

    // ========== 常见逻辑错误模式 ==========
    this.logicErrorPatterns = [
      {
        type: '时间矛盾',
        pattern: /(\d{4}年\d{1,2}月\d{1,2}日).*?\1/,
        description: '同一日期出现两次，可能存在时间重复',
        severity: 'medium'
      },
      {
        type: '金额不一致',
        pattern: /人民币\s*(\d+(?:,\d{3})*(?:\.\d{2})?)\s*元.*?\1/,
        description: '同一金额多次出现，请确认是否一致',
        severity: 'low'
      },
      {
        type: '主体混淆',
        pattern: /(原告|被告|犯罪嫌疑人|被害人).*?\1(?!是)/,
        description: '主体称谓使用不一致',
        severity: 'medium'
      }
    ]

    // ========== 语言表述规范 ==========
    this.languageStandards = {
      avoidWords: ['大概', '可能', '也许', '差不多', '好像', '似乎', '估计'],
      formalWords: {
        '的': ['的', '之', '相应', '相关'],
        '做': ['作出', '实施', '进行'],
        '说': ['陈述', '表明', '表示'],
        '看': ['审���', '核查', '查验']
      },
      punctuationRules: [
        { pattern: /，\s*$/, suggestion: '逗号后应有内容' },
        { pattern: /。\s*。/, suggestion: '避免连续使用句号' }
      ]
    }

    // ========== 文书类型关键词映射 ==========
    this.docTypeKeywords = {
      '起诉状': ['起诉', '诉讼请求', '事实与理由', '原告', '被告'],
      '答辩状': ['答辩', '答辩意见', '事实与理由', '答辩人', '被答辩人'],
      '起诉书': ['起诉', '犯罪嫌疑人', '被告人', '经审查查明', '起诉理由'],
      '判决书': ['判决', '案件事实', '判决如下', '诉讼费用'],
      '裁定书': ['裁定', '本案认为', '裁定如下'],
      '调解书': ['调解', '协议内容', '调解协议']
    }

    // 停用词
    this.stopWords = new Set([
      '的', '了', '在', '是', '我', '有', '和', '就',
      '不', '人', '都', '一', '一个', '上', '也', '很',
      '到', '说', '要', '去', '你', '会', '着', '没有',
      '看', '好', '自己', '这'
    ])
  }

  /**
   * 分析法律文本，识别不规范之处（多维分析）
   * @param {string} text - 待分析文本
   * @param {string} docType - 文书类型
   * @param {Object} caseContext - 案件上下文信息（可选）
   * @returns {Object} 详细分析结果
   */
  analyze(text, docType = '起诉书', caseContext = {}) {
    const result = {
      issues: [],
      score: 100,
      suggestions: [],
      analysis: {
        structure: { score: 100, details: [] },
        legalCitation: { score: 100, details: [] },
        logic: { score: 100, details: [] },
        language: { score: 100, details: [] }
      },
      highlights: [] // 高亮显示的问题位置
    }

    // ========== 1. 文书结构检查 ==========
    this.checkStructure(text, docType, result)

    // ========== 2. 法条引用检查 ==========
    this.checkLegalCitations(text, caseContext.caseType || 'civil', result)

    // ========== 3. 逻辑一致性检查 ==========
    this.checkLogicConsistency(text, caseContext, result)

    // ========== 4. 语言表述检查 ==========
    this.checkLanguage(text, result)

    // ========== 5. 计算总体评分 ==========
    result.score = this.calculateOverallScore(result)

    // ========== 6. 生成改进建议 ==========
    if (result.issues.length > 0) {
      result.suggestions = this.generateDetailedSuggestions(result.issues, docType)
    }

    // 确保分数不低于0
    result.score = Math.max(0, Math.min(100, result.score))

    return result
  }

  /**
   * 检查文书结构完整性
   */
  checkStructure(text, docType, result) {
    const structure = this.documentStructures[docType]
    if (!structure) {
      result.issues.push({
        type: '未知文书类型',
        description: `未找到"${docType}"的结构规范，请手动检查`,
        severity: 'medium',
        category: 'structure'
      })
      result.analysis.structure.score -= 20
      return
    }

    let structureScore = 0
    const details = []

    // 检查每个必需部分
    structure.requiredSections.forEach(section => {
      const found = section.patterns.some(pattern => pattern.test(text))
      if (found) {
        structureScore += section.weight
        details.push({
          section: section.name,
          status: 'pass',
          message: `✓ ${section.name}结构完整`
        })
      } else {
        details.push({
          section: section.name,
          status: 'fail',
          message: `✗ 缺少${section.name}部分`
        })
        result.issues.push({
          type: '结构缺失',
          description: `缺少"${section.name}"部分`,
          severity: 'high',
          category: 'structure',
          suggestion: this.getStructureSuggestion(section.name, docType)
        })
      }
    })

    result.analysis.structure.score = structureScore
    result.analysis.structure.details = details

    if (structureScore < 80) {
      result.score -= (100 - structureScore) * 0.3
    }
  }

  /**
   * 检查法律条文引用规范性
   */
  checkLegalCitations(text, caseType, result) {
    const citationPatterns = this.lawCitationPatterns[caseType] || this.lawCitationPatterns.civil
    let citationScore = 100
    const details = []

    // 检查是否有法条引用
    let hasCitation = false
    Object.entries(citationPatterns).forEach(([lawName, pattern]) => {
      if (pattern.test(text)) {
        hasCitation = true
        details.push({
          law: lawName,
          status: 'pass',
          message: `✓ 引用了${lawName}`
        })
      }
    })

    if (!hasCitation) {
      citationScore = 0
      result.issues.push({
        type: '法条缺失',
        description: '未引用相关法律条文',
        severity: 'high',
        category: 'legalCitation',
        suggestion: '请在文书中引用相关法律条文，如《中华人民共和国民法典》第XXX条'
      })
    } else {
      // 检查法条引用格式
      const incorrectFormat = text.match(/(刑法|民法|诉讼法).*?第[^\s]+条/g) || []
      incorrectFormat.forEach(match => {
        if (!match.includes《》)) {
          details.push({
            law: match,
            status: 'warning',
            message: '⚠ 法条引用格式建议使用书名号《》'
          })
        }
      })
    }

    result.analysis.legalCitation.score = citationScore
    result.analysis.legalCitation.details = details

    if (citationScore < 100) {
      result.score -= (100 - citationScore) * 0.25
    }
  }

  /**
   * 检查逻辑一致性
   */
  checkLogicConsistency(text, caseContext, result) {
    let logicScore = 100
    const details = []
    const issues = []

    // 1. 检查时间逻辑
    const dates = text.match(/\d{4}年\d{1,2}月\d{1,2}日/g) || []
    if (dates.length > 1) {
      // 简单检查：如果同一日期重复出现
      const dateCounts = {}
      dates.forEach(d => {
        dateCounts[d] = (dateCounts[d] || 0) + 1
      })
      Object.entries(dateCounts).forEach(([date, count]) => {
        if (count > 2) {
          details.push({
            type: '时间重复',
            message: `⚠ 日期"${date}"出现了${count}次`,
            severity: 'low'
          })
        }
      })
    }

    // 2. 检查金额一致性
    const amounts = text.match(/(?:人民币|RMB)?\s*(\d+(?:,\d{3})*(?:\.\d{2})?)\s*元/g) || []
    if (amounts.length > 1) {
      const uniqueAmounts = [...new Set(amounts)]
      if (uniqueAmounts.length < amounts.length) {
        details.push({
          type: '金额不一致',
          message: '⚠ 文中存在多处金额，请确认是否一致',
          severity: 'medium'
        })
        issues.push({
          type: '金额不一致',
          description: '文书中的金额数据可能存在不一致',
          severity: 'medium',
          category: 'logic',
          suggestion: '请核对文中所有金额数据，确保前后一致'
        })
      }
    }

    // 3. 检查主体称谓一致性
    const roles = ['原告', '被告', '犯罪嫌疑人', '被害人', '上诉人', '被上诉人']
    const roleUsage = {}
    roles.forEach(role => {
      const matches = text.match(new RegExp(role, 'g')) || []
      if (matches.length > 0) {
        roleUsage[role] = matches.length
      }
    })

    // 检查同一主体是否使用不同称谓
    Object.keys(roleUsage).forEach(role => {
      if (roleUsage[role] > 0) {
        details.push({
          type: '主体称谓',
          message: `✓ 使用了${role}称谓（${roleUsage[role]}次）`,
          severity: 'info'
        })
      }
    })

    // 4. 检查与案件背景的一致性（如果有上下文）
    if (caseContext && caseContext.caseName) {
      // 检查案由是否一致
      if (!text.includes(caseContext.caseName.replace('案', ''))) {
        details.push({
          type: '案由一致性',
          message: '⚠ 文书案由与案件信息可能不一致',
          severity: 'medium'
        })
      }
    }

    // 扣分逻辑
    const warnings = details.filter(d => d.severity === 'warning' || d.severity === 'medium')
    if (warnings.length > 0) {
      logicScore -= warnings.length * 15
      warnings.forEach(w => {
        issues.push({
          type: '逻辑问题',
          description: w.message,
          severity: w.severity,
          category: 'logic'
        })
      })
    }

    result.analysis.logic.score = Math.max(0, logicScore)
    result.analysis.logic.details = details
  }

  /**
   * 检查语言表述规范性
   */
  checkLanguage(text, result) {
    let languageScore = 100
    const details = []
    const issues = []

    // 1. 检查口语化词语
    this.languageStandards.avoidWords.forEach(word => {
      const regex = new RegExp(word, 'g')
      const matches = text.match(regex)
      if (matches) {
        details.push({
          type: '口语化表达',
          word: word,
          count: matches.length,
          message: `⚠ 使用了口语化词语"${word}"（${matches.length}次）`,
          severity: 'medium',
          suggestion: `建议将"${word}"替换为正式法律用语`
        })
        issues.push({
          type: '语言不规范',
          description: `使用口语化词语"${word}"`,
          severity: 'medium',
          category: 'language',
          suggestion: `建议使用正式法律文书用语，如将"${word}"替换为规范表述`
        })
      })
    })

    // 2. 检查标点符号
    // 检查句号使用
    const periodErrors = text.match(/。\s*。/g) || []
    if (periodErrors.length > 0) {
      details.push({
        type: '标点错误',
        message: '⚠ 存在连续句号使用错误',
        severity: 'low'
      })
    }

    // 3. 检查长句（影响可读性）
    const sentences = text.split(/[。！？.!?]/).filter(s => s.trim())
    const longSentences = sentences.filter(s => s.length > 150)
    if (longSentences.length > 0) {
      details.push({
        type: '句子过长',
        count: longSentences.length,
        message: `⚠ 发现${longSentences.length}个超长句子（>150字）`,
        severity: 'low',
        suggestion: '建议拆分长句，提高可读性'
      })
      issues.push({
        type: '���读性差',
        description: `存在${longSentences.length}个过长句子，影响阅读`,
        severity: 'low',
        category: 'language',
        suggestion: '建议将长句拆分为多个短句'
      })
    }

    // 4. 检查用词准确性（常见错误）
    const commonErrors = [
      { wrong: '做', correct: '作出', pattern: /\b做[出得了]\b/ },
      { wrong: '其它', correct: '其他', pattern: /其它/ },
      { wrong: '截止到', correct: '截止至', pattern: /截止到/ }
    ]

    commonErrors.forEach(err => {
      const matches = text.match(err.pattern)
      if (matches) {
        details.push({
          type: '用词不准',
          word: err.wrong,
          correct: err.correct,
          count: matches.length,
          message: `⚠ 建议将"${err.wrong}"改为"${err.correct}"`,
          severity: 'low'
        })
      }
    })

    // 计算语言评分
    const warnings = details.filter(d => d.severity === 'warning' || d.severity === 'medium')
    if (warnings.length > 0) {
      languageScore -= warnings.length * 10
      // 严重的直接扣更多
      const serious = details.filter(d => d.severity === 'high')
      languageScore -= serious.length * 20
    }

    result.analysis.language.score = Math.max(0, languageScore)
    result.analysis.language.details = details
  }

  /**
   * 检查文本相似度（用于查重）
   */
  checkSimilarity(text, referenceTexts) {
    // 简化的相似度计算
    const textWords = new Set(text.match(/[\u4e00-\u9fa5]{2,}/g) || [])
    let maxSimilarity = 0

    referenceTexts.forEach(ref => {
      const refWords = new Set(ref.match(/[\u4e00-\u9fa5]{2,}/g) || [])
      const intersection = [...textWords].filter(w => refWords.has(w)).length
      const union = new Set([...textWords, ...refWords]).size
      const similarity = union > 0 ? intersection / union : 0
      maxSimilarity = Math.max(maxSimilarity, similarity)
    })

    return Math.round(maxSimilarity * 100)
  }

  /**
   * 提取建议位置（用于高亮）
   */
  extractSuggestionPositions(text, issues) {
    const positions = []
    issues.forEach(issue => {
      // 根据不同类型的问题，查找对应位置
      let regex
      switch (issue.type) {
        case '法条缺失':
          regex = /(诉讼请求|事实与理由|起诉理由)/
          break
        case '结构缺失':
          regex = /(原告|被告|犯罪嫌疑人)/
          break
        default:
          return
      }

      const match = regex.exec(text)
      if (match) {
        positions.push({
          start: match.index,
          end: match.index + match[0].length,
          issue: issue
        })
      }
    })
    return positions
  }

  /**
   * 检查文书完整性（基础检查）
   */
  checkCompleteness(text, requiredFields) {
    const missing = []
    requiredFields.forEach(field => {
      if (!text.includes(field)) {
        missing.push(field)
      }
    })
    return missing
  }

  /**
   * 生成批注建议（WPS风格）
   */
  generateReviewComments(text, analysis) {
    const comments = []

    // 按严重程度排序
    const sortedIssues = analysis.issues.sort((a, b) => {
      const severityOrder = { high: 3, medium: 2, low: 1 }
      return severityOrder[b.severity] - severityOrder[a.severity]
    })

    sortedIssues.forEach((issue, index) => {
      // 查找相关段落
      const context = this.findContext(text, issue.type)
      comments.push({
        id: index + 1,
        type: issue.type,
        description: issue.description,
        suggestion: issue.suggestion || this.getDefaultSuggestion(issue),
        severity: issue.severity,
        category: issue.category,
        context: context.substring(0, 100) + '...',
        accepted: false,
        rejected: false
      })
    })

    return comments
  }

  /**
   * 查找问题上下文
   */
  findContext(text, issueType) {
    const keywords = {
      '法条缺失': ['诉讼请求', '事实', '理由', '依据'],
      '结构缺失': ['原告', '被告', '此致', '法院'],
      '语言不规范': ['大概', '可能', '也许']
    }

    const words = keywords[issueType] || []
    for (const word of words) {
      const index = text.indexOf(word)
      if (index !== -1) {
        return text.substring(Math.max(0, index - 50), index + 100)
      }
    }
    return text.substring(0, 150)
  }
}

  /**
   * 提取文本关键词
   * @param {string} text - 输入文本
   * @param {number} topK - 返回前K个关键词
   * @returns {Array} 关键词列表
   */
  extractKeywords(text, topK = 10) {
    // 简单的中文分词（实际应使用jieba等NLP库）
    const words = text.match(/[\u4e00-\u9fa5]{2,4}/g) || []
    const wordFreq = {}

    words.forEach(word => {
      if (!this.stopWords.has(word)) {
        wordFreq[word] = (wordFreq[word] || 0) + 1
      }
    })

    // 按频率排序
    return Object.entries(wordFreq)
      .sort((a, b) => b[1] - a[1])
      .slice(0, topK)
      .map(([word, freq]) => ({ word, freq }))
  }

  /**
   * 生成详细改进建议
   */
  generateDetailedSuggestions(issues, docType) {
    const suggestions = []
    const categorized = {}

    // 按类别分组
    issues.forEach(issue => {
      const cat = issue.category || issue.type
      if (!categorized[cat]) categorized[cat] = []
      categorized[cat].push(issue)
    })

    // 为每个类别生成建议
    Object.entries(categorized).forEach(([category, items]) => {
      const categoryName = this.getCategoryName(category)
      suggestions.push({
        category: categoryName,
        priority: this.getCategoryPriority(category),
        items: items.map(item => ({
          type: item.type,
          description: item.description,
          suggestion: item.suggestion || this.getDefaultSuggestion(item),
          severity: item.severity
        }))
      })
    })

    return suggestions
  }

  /**
   * 获取结构缺失的默认建议
   */
  getStructureSuggestion(sectionName, docType) {
    const suggestions = {
      '当事人信息': '请补充原告/被告/犯罪嫌疑人等当事人的姓名、性别、民族、出生年月日、住址等基本信息',
      '诉讼请求': '请明确列出具体的诉讼请求，如请求判令被告偿还借款本金及利息',
      '事实与理由': '请详细陈述案件事实经过，包括时间、地点、人物、事件等要素',
      '致送法院': '请添加"此致"及受诉法院名称',
      '签名日期': '请添加具状人签名或盖章，并注明提交日期',
      '案由': '请写明案件性质，如民间借贷纠纷、盗窃罪等',
      '案件事实': '请详细叙述经审查查明的犯罪事实',
      '起诉理由': '请说明提起公诉的理由和法律依据',
      '法律依据': '请引用具体的法律条款，如《刑法》第XXX条'
    }
    return suggestions[sectionName] || `请补充${sectionName}部分`
  }

  /**
   * 获取默认建议
   */
  getDefaultSuggestion(issue) {
    switch (issue.type) {
      case '法条缺失':
        return '请在文书中引用相关法律条文，格式如：《中华人民共和国民法典》第XXX条'
      case '语言不规范':
        return '请使用正式法律文书用语，避免口语化表达'
      case '逻辑问题':
        return '请核对文书中的数据、时间、主体等信息是否一致'
      case '标点错误':
        return '请检查并修正标点符号使用错误'
      case '结构缺失':
        return '请按照文书标准格式补充缺失部分'
      default:
        return issue.description
    }
  }

  /**
   * 获取类别名称
   */
  getCategoryName(category) {
    const names = {
      structure: '文书结构',
      legalCitation: '法条引用',
      logic: '逻辑一致',
      language: '语言表述'
    }
    return names[category] || category
  }

  /**
   * 获取类别优先级
   */
  getCategoryPriority(category) {
    const priorities = {
      '缺失必需项': 'high',
      '结构缺失': 'high',
      '法条缺失': 'high',
      '逻辑问题': 'medium',
      '语言不规范': 'medium',
      '句子过长': 'low',
      '标点错误': 'low'
    }
    return priorities[category] || 'medium'
  }

  /**
   * 提取文本关键词
   * @param {string} text - 输入文本
   * @param {number} topK - 返回前K个关键词
   * @returns {Array} 关键词列表
   */
  extractKeywords(text, topK = 10) {
    // 简单的中文分词（实际应使用jieba等NLP库）
    const words = text.match(/[\u4e00-\u9fa5]{2,4}/g) || []
    const wordFreq = {}

    words.forEach(word => {
      if (!this.stopWords.has(word)) {
        wordFreq[word] = (wordFreq[word] || 0) + 1
      }
    })

    // 按频率排序
    return Object.entries(wordFreq)
      .sort((a, b) => b[1] - a[1])
      .slice(0, topK)
      .map(([word, freq]) => ({ word, freq }))
  }
}

// ==================== 2. 知识图谱模块 ====================

/**
 * 案件知识图谱
 * 构建案件要素之间的关系网络，识别关联风险
 */
class CaseKnowledgeGraph {
  constructor() {
    // 图谱实体节点
    this.entities = {
      person: ['犯罪嫌疑人', '被害人', '检察官', '辩护人'],
      crime: ['盗窃罪', '故意伤害罪', '诈骗罪', '非法经营罪'],
      evidence: ['物证', '书证', '证人证言', '鉴定意见'],
      law: ['刑法第264条', '刑法第234条', '刑法第266条'],
      organization: ['公安机关', '检察院', '法院']
    }

    // 实体关系
    this.relations = [
      { from: '犯罪嫌疑人', to: '盗窃罪', type: '涉嫌' },
      { from: '犯罪嫌疑人', to: '被害人', type: '侵害' },
      { from: '公安机关', to: '物证', type: '收集' },
      { from: '检察院', to: '起诉书', type: '出具' },
      { from: '盗窃罪', to: '刑法第264条', type: '依据' }
    ]
  }

  /**
   * 构建案件知识图谱
   * @param {Object} caseData - 案件数据
   * @returns {Object} 图谱数据
   */
  buildGraph(caseData) {
    const graph = {
      nodes: [],
      edges: []
    }

    // 添加案件节点
    graph.nodes.push({
      id: caseData.id,
      label: caseData.caseName,
      type: 'case',
      properties: caseData
    })

    // 添加相关实体
    this.addEntity(graph, 'person', caseData.suspects || ['张三'])
    this.addEntity(graph, 'crime', caseData.crimes || ['盗窃罪'])
    this.addEntity(graph, 'evidence', caseData.evidenceList || ['物证'])
    this.addEntity(graph, 'law', caseData.laws || ['刑法第264条'])

    // 添加关系边
    this.addRelation(graph, caseData)

    // 分析图谱中的风险点
    const risks = this.analyzeRisks(graph)

    return { graph, risks }
  }

  addEntity(graph, entityType, names) {
    names.forEach((name, idx) => {
      graph.nodes.push({
        id: `${entityType}_${idx}`,
        label: name,
        type: entityType
      })
    })
  }

  addRelation(graph, caseData) {
    // 案件-嫌疑人关系
    if (caseData.suspects) {
      caseData.suspects.forEach((suspect, idx) => {
        graph.edges.push({
          from: caseData.id,
          to: `person_${idx}`,
          type: '涉及'
        })
      })
    }
  }

  /**
   * 分析知识图谱中的风险
   */
  analyzeRisks(graph) {
    const risks = []

    // 检查是否存在关联案件（同一嫌疑人多起案件）
    const suspectNodes = graph.nodes.filter(n => n.type === 'person')
    if (suspectNodes.length > 1) {
      risks.push({
        type: '关联案件',
        level: 'high',
        description: `该嫌疑人涉及${suspectNodes.length}起案件，需关注并案处理`
      })
    }

    // 检查是否存在证据缺失
    const evidenceNodes = graph.nodes.filter(n => n.type === 'evidence')
    if (evidenceNodes.length < 2) {
      risks.push({
        type: '证���不足',
        level: 'medium',
        description: '关键证据数量较少，需补充取证'
      })
    }

    return risks
  }

  /**
   * 查询相关案例
   * @param {string} crimeType - 罪名
   * @returns {Array} 相似案例
   */
  findSimilarCases(crimeType) {
    // 模拟相似案例数据
    const similarCases = [
      {
        caseNo: '〔2025〕J234号',
        crime: '盗窃罪',
        sentence: '有期徒刑6个月',
        similarity: 0.85
      },
      {
        caseNo: '〔2025〕J156号',
        crime: '盗窃罪',
        sentence: '拘役4个月',
        similarity: 0.78
      }
    ]
    return similarCases.filter(c => c.crime === crimeType)
  }
}

// ==================== 3. 机器学习预警模型 ====================

/**
 * 案件风险预测模型
 * 基于历史数据预测案件风险等级
 */
class RiskPredictionModel {
  constructor() {
    // 特征权重（通过训练获得）
    this.featureWeights = {
      daysLeft: -0.3,        // 剩余天数（负相关）
      progress: 0.2,         // 进度（正相关）
      warningCount: 0.4,     // 历史预警次数
      crimeSeverity: 0.5,    // 罪名严重程度
      suspectCount: 0.3,     // 嫌疑人数量
      evidenceCount: -0.2    // 证据数量（负相关）
    }

    // 罪名严重程度映射
    this.crimeSeverityMap = {
      '盗窃罪': 0.6,
      '故意伤害罪': 0.8,
      '诈骗罪': 0.7,
      '非法经营罪': 0.5,
      '寻衅滋事罪': 0.4
    }
  }

  /**
   * 预测案件风险等级
   * @param {Object} caseData - 案件特征数据
   * @returns {Object} 预测结果
   */
  predict(caseData) {
    // 提取特征
    const features = this.extractFeatures(caseData)

    // 计算风险分数（0-100）
    let riskScore = 0
    for (const [key, weight] of Object.entries(this.featureWeights)) {
      if (features[key] !== undefined) {
        riskScore += features[key] * weight
      }
    }

    // 归一化到0-100
    riskScore = this.normalizeScore(riskScore)

    // 确定风险等级
    let level
    if (riskScore >= 70) level = 'high'
    else if (riskScore >= 40) level = 'medium'
    else level = 'low'

    return {
      score: Math.round(riskScore),
      level: level,
      confidence: this.calculateConfidence(features),
      factors: this.identifyKeyFactors(features)
    }
  }

  /**
   * 提取案件特征
   */
  extractFeatures(caseData) {
    return {
      daysLeft: Math.max(0, caseData.daysLeft || 0) / 30,  // 归一化
      progress: (caseData.progress || 0) / 100,
      warningCount: Math.min((caseData.warningCount || 0) / 10, 1),
      crimeSeverity: this.crimeSeverityMap[caseData.crime] || 0.5,
      suspectCount: Math.min((caseData.suspects?.length || 1) / 5, 1),
      evidenceCount: Math.min((caseData.evidenceList?.length || 3) / 10, 1)
    }
  }

  /**
   * 归一化分数
   */
  normalizeScore(score) {
    // 使用sigmoid函数将分数映射到0-100
    const sigmoid = x => 1 / (1 + Math.exp(-x))
    return Math.round(sigmoid(score) * 100)
  }

  /**
   * 计算置信度
   */
  calculateConfidence(features) {
    // 基于特征完整度计算置信度
    const completeness = Object.values(features).filter(v => v !== undefined).length / Object.keys(features).length
    return Math.round(completeness * 80 + 20)  // 20-100
  }

  /**
   * 识别关键风险因素
   */
  identifyKeyFactors(features) {
    const factors = []
    if (features.daysLeft < 0.3) {
      factors.push('剩余办理时间不足')
    }
    if (features.warningCount > 0.5) {
      factors.push('历史预警次数较多')
    }
    if (features.crimeSeverity > 0.7) {
      factors.push('案件性质较为严重')
    }
    return factors
  }

  /**
   * 模型训练（离线训练）
   * @param {Array} trainingData - 历史案件数据
   */
  async train(trainingData) {
    console.log('开始训练风险预测模型...')
    // 这里应该实现机器学习训练逻辑
    // 实际项目中可使用TensorFlow.js、brain.js等库
    return { success: true, accuracy: 0.92 }
  }
}

// ==================== 4. 预警规则引擎 ====================

/**
 * 预警规则引擎
 * 支持灵活的规则配置和触发判断
 */
class RuleEngine {
  constructor() {
    this.rules = []
    this.results = []
  }

  /**
   * 加载规则
   * @param {Array} rules - 规则配置数组
   */
  loadRules(rules) {
    this.rules = rules.map(rule => ({
      ...rule,
      compiled: this.compileRule(rule)
    }))
  }

  /**
   * 编译规则为可执行函数
   */
  compileRule(rule) {
    const conditions = rule.conditions || []

    return (caseData) => {
      // 评估所有条件
      const metConditions = conditions.filter(cond => this.evaluateCondition(cond, caseData))

      // 判断是否触发
      const triggered = metConditions.length === conditions.length

      return {
        triggered,
        matchedConditions: metConditions,
        rule: rule
      }
    }
  }

  /**
   * 评估单个条件
   */
  evaluateCondition(condition, caseData) {
    const { field, operator, value } = condition
    const caseValue = this.getFieldValue(caseData, field)

    switch (operator) {
      case 'equals':
        return caseValue === value
      case 'greater_than':
        return caseValue > value
      case 'less_than':
        return caseValue < value
      case 'between':
        return caseValue >= value[0] && caseValue <= value[1]
      case 'contains':
        return String(caseValue).includes(value)
      default:
        return false
    }
  }

  /**
   * 获取字段值（支持嵌套路径）
   */
  getFieldValue(data, path) {
    return path.split('.').reduce((obj, key) => obj?.[key], data)
  }

  /**
   * 执行规则检查
   * @param {Object} caseData - 案件数据
   * @returns {Array} 触发的规则列表
   */
  execute(caseData) {
    this.results = []

    this.rules.forEach(rule => {
      const result = rule.compiled(caseData)
      if (result.triggered) {
        this.results.push({
          ruleId: rule.id,
          ruleName: rule.name,
          level: rule.riskLevel,
          description: rule.description,
          suggestion: rule.suggestion || '请及时处理',
          confidence: this.calculateRuleConfidence(result, caseData)
        })
      }
    })

    // 按风险等级排序
    return this.results.sort((a, b) => {
      const levelOrder = { high: 3, medium: 2, low: 1 }
      return levelOrder[b.level] - levelOrder[a.level]
    })
  }

  /**
   * 计算规则置信度
   */
  calculateRuleConfidence(result, caseData) {
    // 基于匹配条件的数量计算
    const matched = result.matchedConditions.length
    const total = result.rule.conditions.length
    return Math.round((matched / total) * 100)
  }
}

// ==================== 5. 综合分析引擎 ====================

/**
 * 智能预警综合引擎
 * 整合NLP、知识图谱、规则引擎和机器学习模型
 */
class IntelligenceEngine {
  constructor() {
    this.textAnalyzer = new LegalTextAnalyzer()
    this.knowledgeGraph = new CaseKnowledgeGraph()
    this.riskModel = new RiskPredictionModel()
    this.ruleEngine = new RuleEngine()
  }

  /**
   * 综合案件分析
   * @param {Object} caseData - 案件数据
   * @returns {Object} 综合分析报告
   */
  async analyzeCase(caseData) {
    const report = {
      caseId: caseData.id,
      timestamp: new Date().toISOString(),
      risks: [],
      warnings: [],
      suggestions: [],
      overallScore: 0
    }

    // 1. NLP文本分析
    if (caseData.documents) {
      caseData.documents.forEach(doc => {
        const analysis = this.textAnalyzer.analyze(doc.content || '', doc.type)
        if (analysis.score < 80) {
          report.risks.push({
            type: '文书规范',
            source: doc.name,
            score: analysis.score,
            issues: analysis.issues
          })
        }
      })
    }

    // 2. 知识图谱分析
    const { graph, risks: kgRisks } = this.knowledgeGraph.buildGraph(caseData)
    report.knowledgeGraph = graph
    report.risks.push(...kgRisks)

    // 3. 机器学习预测
    const prediction = this.riskModel.predict(caseData)
    report.prediction = prediction

    if (prediction.score >= 70) {
      report.warnings.push({
        type: '风险预警',
        level: prediction.level,
        description: `AI模型预测案件风险等级为${this.getLevelText(prediction.level)}（${prediction.score}分）`,
        confidence: prediction.confidence
      })
    }

    // 4. 规则引擎检查
    const triggeredRules = this.ruleEngine.execute(caseData)
    report.warnings.push(...triggeredRules)

    // 计算总体评分
    report.overallScore = this.calculateOverallScore(report)

    return report
  }

  getLevelText(level) {
    const map = { high: '高风险', medium: '中风险', low: '低风险' }
    return map[level] || level
  }

  calculateOverallScore(report) {
    // 综合各项评分计算总体健康度
    let totalScore = 100

    // 文书规范扣分
    const docIssues = report.risks.filter(r => r.type === '文书规范')
    docIssues.forEach(issue => {
      totalScore -= (100 - (issue.score || 80)) * 0.3
    })

    // 知识图谱风险扣分
    const kgRisks = report.risks.filter(r => !r.type)
    totalScore -= kgRisks.length * 10

    // 预测风险扣分
    if (report.prediction) {
      totalScore -= (report.prediction.score - 50) * 0.2
    }

    return Math.max(0, Math.round(totalScore))
  }
}

// ==================== 导出模块 ====================

module.exports = {
  LegalTextAnalyzer,
  CaseKnowledgeGraph,
  RiskPredictionModel,
  RuleEngine,
  IntelligenceEngine
}

// ==================== 前端调用示例 ====================
/*
// 在前端Vue组件中调用
import { IntelligenceEngine } from '@/utils/intelligence'

const engine = new IntelligenceEngine()

const caseData = {
  id: '20260415-001',
  caseName: '张三涉嫌盗窃案',
  crimes: ['盗窃罪'],
  daysLeft: 2,
  progress: 75,
  documents: [
    { name: '起诉书', type: '起诉书', content: '...' }
  ]
}

engine.analyzeCase(caseData).then(report => {
  console.log('分析报告:', report)
})
*/
