// 文书规范检查功能演示数据
// 这个文件包含测试用例，用于验证文书分析功能

const testCases = [
  {
    name: '民事起诉状-完整示例',
    type: '民事起诉状',
    content: `民事起诉状

原告：张三，男，1970年1月1日生，汉族，住北京市朝阳区XX路XX号，身份证号：110101197001010011。

被告：李四，女，1975年5月10日生，汉族，住北京市海淀区XX路XX号，身份证号：110108197505100022。

诉讼请求：
1. 请求判令被告偿还借款本金人���币100,000元及利息（按年利率6%计算，自2024年1月1日起至实际清偿之日止）；
2. 请求判令被告承担本案诉讼费用。

事实与理由：
原被告系朋友关系。2023年1月15日，被告因资金周转需要向原告借款人民币10万元，约定于2023年12月31日前归还，并出具借条一份。借款到期后，被告以各种理由推脱，至今未还。原告多次催要未果，为维护合法权益，特向贵院提起诉讼，请求法院支持原告的诉讼请求。

证据和证据来源，证人姓名和住址：
1. 借条一份，证明被告向原告借款的事实；
2. 银行转账记录一份，证明原告已实际交付借款。

此致
北京市朝阳区人民法院

具状人：张三
2024年3月15日`,
    expectedScore: 95
  },
  {
    name: '起诉状-缺失主体信息',
    type: '民事起诉状',
    content: `民事起诉状

诉讼请求：
1. 请求判令被告偿还借款本金人民币100,000元；
2. 请求判令被告承担本案诉讼费用。

事实与理由：
被告向原告借款未还。

证据和证据来源：
借条一份。

此致
人民法院`,
    expectedScore: 60,
    issues: ['缺失必需项', '结构缺失']
  },
  {
    name: '起诉状-口语化表达',
    type: '民事起诉状',
    content: `民事起诉状

原告：张三

被告：李四

诉讼请求：
大概要被告还我10万块钱。

事实与理由：
大概在2023年，李四问我借了点钱，可能过了好久都没还。

此致
人民法院

具状人：张三
日期`,
    expectedScore: 45,
    issues: ['口语化', '缺少日期']
  },
  {
    name: '起诉状-超长句子',
    type: '民事起诉状',
    content: `民事起诉状

原告：张三，男，1970年1月1日生，汉族，住北京市朝阳区XX路XX号，身份证号：110101197001010011，联系电话：13800138000，工作单位：某某科技有限公司，职位：经理。

被告：李四，女，1975年5月10日生，汉族，住北京市海淀区XX路XX号，身份证号：110108197505100022，联系电话：13900139000。

诉讼请求：
1. 请求依法判令被告立即偿还原告借款本金人民币100,000元整以及利息（利息按照年利率百分之六的标准从二零二四年一月一日起计算至被告实际清偿全部债务之日止）；
2. 请求依法判令本案全部诉讼费用由被告承担。

事实与理由：
原告与被告系朋友关系，二零二三年一月十五日，被告以资金周转困难为由向原告借款人民币壹拾万元整，约定二零二三年十二月三十一日前归还，被告于借款当日向原告出具借��一份，原告于同日通过银行转账方式向被告账户转账人民币壹拾万元整。

证据和证据来源：
1. 借条原件一份，证明被告向原告借款的事实；
2. 银行转账记录截图一份，证明原告已经实际交付借款。

此致
北京市朝阳区人民法院`,
    expectedScore: 70,
    issues: ['句子过长']
  },
  {
    name: '起诉书-法条引用规范',
    type: '起诉书',
    content: `起诉书

犯罪嫌疑人：王五，男，1985年3月15日生，汉族，初中文化，无业，住河北省保定市XX县XX镇XX村。

辩护人：赵律师，某某律师事务所。

案由：
涉嫌盗窃罪。

经审查查明：
2024年2月10日晚23时许，犯罪嫌疑人王五在北京市朝阳区某某商场地下停车场，趁无人之机，将被害人张三名下的黑色大众帕萨特轿车（车牌号：京A12345）盗走，并驾驶该车至河北省境内。经鉴定，该车辆价值人民币150,000元。

认定上述事实的证据如下：
1. 被害人张三陈述；
2. 现场监控录像；
3. 价格认定结论书；
4. 犯罪嫌疑人王五的供述与辩解。

本院认为：
犯罪嫌疑人王五以非法占有为目的，秘密窃取他人财物，数额巨大，其行为触犯了《中华人民共和国刑法》第二百六十四条之规定，涉嫌盗窃罪。本案犯罪事实清楚，证据确实充分。

根据《中华人民共和国刑事诉讼法》第一百七十六条之规定，提起公诉，请依法判处。

此致
北京市朝阳区人民检察院

检察员：李检察官
2024年4月10日`,
    expectedScore: 100
  }
]

// 运行测试的函数
function runTests() {
  console.log('='.repeat(60))
  console.log('文书规范检查功能 - 测试用例')
  console.log('='.repeat(60))

  const analyzer = new LegalTextAnalyzer()

  testCases.forEach((testCase, index) => {
    console.log(`\n测试 ${index + 1}: ${testCase.name}`)
    console.log('-'.repeat(60))

    const result = analyzer.analyze(testCase.content, testCase.type, {
      caseType: 'civil',
      caseName: '测试案件'
    })

    console.log(`综合评分: ${result.score}/100`)
    console.log(`期望评分: ${testCase.expectedScore}/100`)

    console.log('\n维度评分:')
    console.log(`  文书结构: ${result.analysis.structure.score}%`)
    console.log(`  法条引用: ${result.analysis.legalCitation.score}%`)
    console.log(`  逻辑一致: ${result.analysis.logic.score}%`)
    console.log(`  语言表述: ${result.analysis.language.score}%`)

    if (result.issues && result.issues.length > 0) {
      console.log(`\n发现 ${result.issues.length} 个问题:`)
      result.issues.forEach(issue => {
        console.log(`  [${issue.severity}] ${issue.category} - ${issue.description}`)
        if (issue.suggestion) {
          console.log(`    建议: ${issue.suggestion}`)
        }
      })
    }

    if (result.suggestions && result.suggestions.length > 0) {
      console.log(`\n改进建议 (${result.suggestions.length} 项):`)
      result.suggestions.forEach(cat => {
        console.log(`  [${cat.category}] (优先级: ${cat.priority})`)
        cat.items.forEach(item => {
          console.log(`    - ${item.description}`)
          console.log(`      建议: ${item.suggestion}`)
        })
      })
    }

    console.log('\n')
  })
}

// 导出测试用例
if (typeof module !== 'undefined' && module.exports) {
  module.exports = { testCases, runTests }
}

// 如果在浏览器环境
if (typeof window !== 'undefined') {
  window.testDocumentAnalysis = runTests
}
