// 法院办案流程配置常量
// 根据"立案→审理→裁判→执行"四大阶段定义

// 案件类型枚举
export const CASE_TYPES = {
  CIVIL: 'civil',      // 民事
  CRIMINAL: 'criminal', // 刑事
  ADMINISTRATIVE: 'administrative' // 行政
}

// 案件类型显示名称
export const CASE_TYPE_NAMES = {
  civil: '民事案件',
  criminal: '刑事案件',
  administrative: '行政案件'
}

// 流程阶段枚举
export const STAGE_TYPES = {
  FILING: 'filing',       // 受理
  TRIAL: 'trial',         // 审理
  ADJUDICATION: 'adjudication', // 裁判
  EXECUTION: 'execution'  // 执行
}

// 阶段显示名称
export const STAGE_NAMES = {
  filing: '受理阶段',
  trial: '审理阶段',
  adjudication: '裁判阶段',
  execution: '执行阶段'
}

// 民事案件流程节点配置
export const CIVIL_PROCESS_NODES = [
  // ========== 受理阶段 ==========
  {
    id: 'filing_1',
    name: '起诉材料审查',
    stage: 'filing',
    duration: 7,
    description: '法院对起诉材料进行审查，决定是否受理',
    documents: ['立案登记表', '不予受理决定书'],
    legalBasis: '《民事诉讼法》第122-123条',
    keyActions: ['审查起诉条件', '接收起诉材料', '决定受理或裁定不予受理'],
    submitDocuments: ['民事起诉状', '证据材料', '当事人身份证明', '授权委托书']
  },
  {
    id: 'filing_2',
    name: '决定受理',
    stage: 'filing',
    duration: 1,
    description: '对符合起诉条件的，作出受理决定，分配案号',
    documents: ['案件受理通知书', '应诉通知书', '举证通知书'],
    legalBasis: '《民事诉讼法》第126条',
    keyActions: ['分配案号', '确定承办人', '移送立案庭', '送达受理通知']
  },
  {
    id: 'filing_3',
    name: '管辖权异议审查',
    stage: 'filing',
    duration: 15,
    description: '审查被告提出的管辖权异议',
    documents: ['管辖权异议裁定书'],
    legalBasis: '《民事诉讼法》第130条',
    keyActions: ['审查异议理由', '作出裁定', '送达裁定'],
    submitDocuments: ['管辖权异议申请书']
  },

  // ========== 审理前准备阶段 ==========
  {
    id: 'trial_1',
    name: '送达起诉状副本',
    stage: 'trial',
    duration: 5,
    description: '向被告送达起诉状副本、应诉通知书、举证通知书、开庭传票',
    documents: ['起诉状副本', '送达回证'],
    legalBasis: '《民事诉讼法》第128条',
    keyActions: ['送达诉讼文书', '确定答辩期限', '送达地址确认']
  },
  {
    id: 'trial_2',
    name: '被告答辩',
    stage: 'trial',
    duration: 15,
    description: '被告在答辩期内提交答辩状，法院送达答辩状副本给原告',
    documents: ['答辩状', '答辩状副本'],
    legalBasis: '《民事诉讼法》第128条',
    keyActions: ['接收答辩状', '送达答辩状副本', '确定举证期限'],
    submitDocuments: ['民事答辩状', '证据材料']
  },
  {
    id: 'trial_3',
    name: '证据交换与庭前会议',
    stage: 'trial',
    duration: 10,
    description: '组织庭前会议、证据交换、调解尝试、追加当事人',
    documents: ['证据清单', '庭前会议笔录', '证据交换笔录', '调解协议'],
    legalBasis: '《民事诉讼法》第66、133条',
    keyActions: ['证据交换', '庭前会议', '调解尝试', '追加当事人', '公告送达'],
    submitDocuments: ['证据清单及证据材料', '证人出庭申请书', '鉴定申请书']
  },
  {
    id: 'trial_4',
    name: '财产/证据保全',
    stage: 'trial',
    duration: 3,
    description: '审查并作出财产保全或证据保全裁定',
    documents: ['财产保全裁定书', '证据保全裁定书', '保全清单'],
    legalBasis: '《民事诉讼法》第103-104条',
    keyActions: ['审查保全申请', '提供担保', '采取保全措施'],
    submitDocuments: ['财产保全申请书', '担保书', '证据保全申请书']
  },
  {
    id: 'trial_5',
    name: '先予执行',
    stage: 'trial',
    duration: 3,
    description: '审查先予执行申请并作出裁定',
    documents: ['先予执行裁定书'],
    legalBasis: '《民事诉讼法》第109-110条',
    keyActions: ['审查申请条件', '听取当事人意见', '作出裁定'],
    submitDocuments: ['先予执行申请书', '担保书']
  },

  // ========== 开庭审理阶段 ==========
  {
    id: 'trial_6',
    name: '开庭准备',
    stage: 'trial',
    duration: 1,
    description: '发布开庭公告，准备庭审工作',
    documents: ['开庭传票', '出庭通知书', '开庭公告'],
    legalBasis: '《民事诉讼法》第136-137条',
    keyActions: ['送达开庭传票', '发布公告', '通知相关人员']
  },
  {
    id: 'trial_7',
    name: '开庭审理',
    stage: 'trial',
    duration: 1,
    description: '正式开庭审理案件，进行法庭调查、法庭辩论、最后陈述',
    documents: ['开庭笔录', '庭审录像', '法庭辩论记录', '证人证言'],
    legalBasis: '《民事诉讼法》第141-149条',
    keyActions: ['法庭调查', '举证质证', '法庭辩论', '最后陈述', '调解']
  },
  {
    id: 'trial_8',
    name: '合议庭评议',
    stage: 'trial',
    duration: 5,
    description: '合议庭对案件进行评议，形成裁判意见',
    documents: ['合议庭评议笔录'],
    legalBasis: '《民事诉讼法》第152条',
    keyActions: ['案件评议', '形成裁判意见', '讨论法律适用']
  },

  // ========== 裁判阶段 ==========
  {
    id: 'adjudication_1',
    name: '作出判决/裁定',
    stage: 'adjudication',
    duration: 3,
    description: '制作判决书、裁定书，宣告或定期宣判',
    documents: ['民事判决书', '民事裁定书', '民事调解书', '宣判笔录'],
    legalBasis: '《民事诉讼法》第152、155条',
    keyActions: ['起草裁判文书', '审核签发', '宣告判决', '定期宣判']
  },
  {
    id: 'adjudication_2',
    name: '送达裁判文书',
    stage: 'adjudication',
    duration: 5,
    description: '向当事人送达判决书、裁定书、调解书',
    documents: ['判决书送达回证', '裁定书送达回证', '调解书送达回证'],
    legalBasis: '《民事诉讼法》第156条',
    keyActions: ['送达��判文书', '告知上诉权利和期限']
  },
  {
    id: 'adjudication_3',
    name: '上诉处理',
    stage: 'adjudication',
    duration: 30,
    description: '接收上诉状，移送二审法院',
    documents: ['上诉状', '上诉状副本', '二审答辩状'],
    legalBasis: '《民事诉讼法》第171条',
    keyActions: ['接收上诉状', '移送上诉材料', '通知被上诉人']
  },

  // ========== 执行阶段 ==========
  {
    id: 'execution_1',
    name: '判决生效确认',
    stage: 'execution',
    duration: 0,
    description: '判决生效，案件移送执行部门',
    documents: ['生效证明'],
    legalBasis: '《民事诉讼法》第171条',
    keyActions: ['确认生效时间', '移送执行', '制作执行依据']
  },
  {
    id: 'execution_2',
    name: '申请执行立案',
    stage: 'execution',
    duration: 3,
    description: '当事人申请强制执行，法院审查立案',
    documents: ['执行案件受理通知书', '执行通知书', '报告财产令'],
    legalBasis: '《民事诉讼法》第246条',
    keyActions: ['接收执行申请', '审查立案', '发出执行通知'],
    submitDocuments: ['强制执行申请书', '生效证明', '当事人身份证明']
  },
  {
    id: 'execution_3',
    name: '财产查控',
    stage: 'execution',
    duration: 30,
    description: '网络查控被执行人财产，采取执行措施',
    documents: ['财产查控材料', '查封/扣押清单', '冻结裁定书'],
    legalBasis: '《民事诉讼法》第248-250条',
    keyActions: ['网络查控', '查封扣押冻结', '财产处置']
  },
  {
    id: 'execution_4',
    name: '强制执行',
    stage: 'execution',
    duration: 60,
    description: '强制执行财产，实现债权',
    documents: ['执行裁定书', '拍卖/变卖裁定书', '执行结案通知书'],
    legalBasis: '《民事诉讼法》第252-253条',
    keyActions: ['财产拍卖变卖', '执行款分配', '执行完毕']
  },
  {
    id: 'execution_5',
    name: '案件归档',
    stage: 'execution',
    duration: 30,
    description: '案件办结，整理卷宗并归档',
    documents: ['案卷材料', '归档清单', '电子卷宗'],
    legalBasis: '《人民法院诉讼文书立卷归档办法》',
    keyActions: ['整理卷宗', '装订立卷', '归档保管', '电子化']
  }
]

// 刑事案件流程节点配置（公诉案件）
export const CRIMINAL_PROCESS_NODES = [
  // ========== 受理阶段 ==========
  {
    id: 'filing_1',
    name: '接受报案材料',
    stage: 'filing',
    duration: 0,
    description: '接受报案、控告、举报和自首材料',
    documents: ['受案登记表', '受案回执'],
    legalBasis: '《刑事诉讼法》第110条',
    keyActions: ['接收材料', '登记备案', '出具回执'],
    submitDocuments: ['报案材料', '控告书', '举报信', '自首材料']
  },
  {
    id: 'filing_2',
    name: '受理审查',
    stage: 'filing',
    duration: 3,
    description: '审查报案、控告、举报和自首材料，决定是否受理',
    documents: ['受理审查报告'],
    legalBasis: '《刑事诉讼法》第112条',
    keyActions: ['审查受理条件', '初查核实', '提出受理意见']
  },
  {
    id: 'filing_3',
    name: '决定受理/不受理',
    stage: 'filing',
    duration: 7,
    description: '对符合受理条件的，作出受理决定；不符合的，作出不受理决定',
    documents: ['受理决定书', '不受理通知书', '案件编号'],
    legalBasis: '《刑事诉讼法》第112条',
    keyActions: ['制作受理/不受理决定', '通知报案人', '开始/不开始侦查']
  },

  // ========== 侦查阶段 ==========
  {
    id: 'trial_1',
    name: '刑事拘留',
    stage: 'trial',
    duration: 3,
    description: '对现行犯或重大嫌疑分子先行拘留',
    documents: ['拘留证', '拘留通知书'],
    legalBasis: '《刑事诉讼法》第82条',
    keyActions: ['制作拘留证', '执行拘留', '24小时内通知家属', '24小时内讯问'],
    submitDocuments: ['取保候审申请书', '羁押必要性审查申请书']
  },
  {
    id: 'trial_2',
    name: '提请批准逮捕',
    stage: 'trial',
    duration: 3,
    description: '公安机关向检察院提请批准逮捕',
    documents: ['提请批准逮捕书', '案卷材料', '证据目录'],
    legalBasis: '《刑事诉讼法》第87条',
    keyActions: ['制作提请批准逮捕书', '移送检察院', '补充证据']
  },
  {
    id: 'trial_3',
    name: '审查批准逮捕',
    stage: 'trial',
    duration: 7,
    description: '检察院审查批准或决定逮捕',
    documents: ['批准逮捕决定书', '不批准逮捕决定书', '补充侦查提纲'],
    legalBasis: '《刑事诉讼法》第87条',
    keyActions: ['审查逮捕条件', '听取辩护律师意见', '作出决定']
  },
  {
    id: 'trial_4',
    name: '逮捕执行',
    stage: 'trial',
    duration: 1,
    description: '执行逮捕，通知家属',
    documents: ['逮捕证', '逮捕通知书'],
    legalBasis: '《刑事诉讼法》第93条',
    keyActions: ['执行逮捕', '24小时内通知家属', '24小时内讯问']
  },
  {
    id: 'trial_5',
    name: '侦查羁押',
    stage: 'trial',
    duration: 60,
    description: '公安机关进行侦查，收集证据',
    documents: ['讯问笔录', '询问笔录', '搜查证', '扣押清单', '鉴定意见'],
    legalBasis: '《刑事诉讼法》第156-158条',
    keyActions: ['讯问犯罪嫌疑人', '询问证人', '勘验检查', '搜查扣押', '鉴定辨认']
  },
  {
    id: 'trial_6',
    name: '延长侦查羁押期限',
    stage: 'trial',
    duration: 30,
    description: '案情复杂、期限届满不能终结的，可依法延长',
    documents: ['延长侦查羁押期限报告', '批准/不批准决定书'],
    legalBasis: '《刑事诉讼法》第160条',
    keyActions: ['制作延期报告', '报请批准', '继续侦查']
  },
  {
    id: 'trial_7',
    name: '侦查终结',
    stage: 'trial',
    duration: 0,
    description: '侦查结束，移送审查起诉或撤销案件',
    documents: ['起诉意见书', '撤销案件决定书', '释放证明'],
    legalBasis: '《刑事诉讼法》第162、163条',
    keyActions: ['制作起诉意见/撤案决定', '移送检察院', '解除强制措施']
  },

  // ========== 审查起诉阶段 ==========
  {
    id: 'trial_8',
    name: '审查起诉受理',
    stage: 'trial',
    duration: 7,
    description: '检察院受理公安机关移送起诉的案件',
    documents: ['受理案件通知书', '案卷材料接收清单'],
    legalBasis: '《刑事诉讼法》第169条',
    keyActions: ['审查移送材料', '受理案件', '分配承办人']
  },
  {
    id: 'trial_9',
    name: '审查起诉',
    stage: 'trial',
    duration: 30,
    description: '检察院审查案件全部证据材料',
    documents: ['审查报告'],
    legalBasis: '《刑事诉讼法》第172条',
    keyActions: ['阅卷审查', '讯问犯罪嫌疑人', '听取辩护律师意见', '核实证据']
  },
  {
    id: 'trial_10',
    name: '补充侦查',
    stage: 'trial',
    duration: 30,
    description: '需要时退回公安机关补充侦查',
    documents: ['退回补充侦查决定书', '补充侦查提纲'],
    legalBasis: '《刑事诉讼法》第175条',
    keyActions: ['退回公安机关', '补充侦查', '重新移送起诉']
  },
  {
    id: 'trial_11',
    name: '提起公诉/不起诉',
    stage: 'trial',
    duration: 5,
    description: '检察院决定提起公诉或作出不起诉决定',
    documents: ['起诉书', '不起诉决定书', '刑事附带民事起诉状'],
    legalBasis: '《刑事诉讼法》第172、177条',
    keyActions: ['制作起诉书/不起诉决定书', '告知当事人', '释放被羁押人'],
    submitDocuments: ['辩护意见书', '被害人陈述', '赔偿协议']
  },

  // ========== 一审审理阶段 ==========
  {
    id: 'adjudication_1',
    name: '立案审查',
    stage: 'adjudication',
    duration: 7,
    description: '法院审查检察院起诉是否符合条件',
    documents: ['受理案件通知书', '立案决定书'],
    legalBasis: '《刑事诉讼法》第186条',
    keyActions: ['审查起诉材料', '决定是否立案', '分配案号']
  },
  {
    id: 'adjudication_2',
    name: '送达起诉书副本',
    stage: 'adjudication',
    duration: 5,
    description: '向被告人送达起诉书副本，告知诉讼权利',
    documents: ['起诉书副本', '被告人权利义务告知书', '送达回证'],
    legalBasis: '《刑事诉讼法》第188条',
    keyActions: ['送达起诉书', '告知诉讼权利', '确认辩护人']
  },
  {
    id: 'adjudication_3',
    name: '庭前会议',
    stage: 'adjudication',
    duration: 5,
    description: '审查证据，处理管辖、回避等程序问题',
    documents: ['庭前会议笔录', '管辖问题处理决定'],
    legalBasis: '《刑事诉讼法》第187条',
    keyActions: ['证据展示', '非法证据排除', '管辖异议处理', '回避申请处理']
  },
  {
    id: 'adjudication_4',
    name: '开庭审理',
    stage: 'adjudication',
    duration: 5,
    description: '法院开庭审理刑事案件',
    documents: ['庭审笔录', '证人证言笔录', '鉴定意见', '物证照片'],
    legalBasis: '《刑事诉讼法》第191-200条',
    keyActions: ['法庭调查', '举证质证', '法庭辩论', '最后陈述', '宣判']
  },
  {
    id: 'adjudication_5',
    name: '合议庭评议',
    stage: 'adjudication',
    duration: 3,
    description: '合议庭对案件进行评议，形成裁判意见',
    documents: ['合议庭评议笔录'],
    legalBasis: '《刑事诉讼法》第203条',
    keyActions: ['案件评议', '形成裁判意见', '讨论量刑']
  },
  {
    id: 'adjudication_6',
    name: '宣告判决',
    stage: 'adjudication',
    duration: 5,
    description: '法院作出有罪或无罪判决',
    documents: ['刑事判决书', '刑事裁定书', '宣判笔录'],
    legalBasis: '《刑事诉讼法》第200、202条',
    keyActions: ['起草判决书', '审核签发', '宣告判决', '送达判决书']
  },

  // ========== 上诉与执行阶段 ==========
  {
    id: 'execution_1',
    name: '上诉/抗诉',
    stage: 'execution',
    duration: 10,
    description: '当事人上诉或检察院抗诉',
    documents: ['上诉状', '上诉状副本', '抗诉书', '二审答辩状'],
    legalBasis: '《刑事诉讼法》第230、233条',
    keyActions: ['接收上诉状/抗诉书', '移送二审法院'],
    submitDocuments: ['刑事上诉状', '辩护意见书']
  },
  {
    id: 'execution_2',
    name: '二审审理',
    stage: 'execution',
    duration: 60,
    description: '二审法院审理上诉/抗诉案件',
    documents: ['二审开庭通知', '二审庭审笔录', '二审合议庭评议笔录'],
    legalBasis: '《刑事诉讼法》第234条',
    keyActions: ['书面审理/开庭审理', '听取意见', '作出裁判']
  },
  {
    id: 'execution_3',
    name: '二审判决',
    stage: 'execution',
    duration: 30,
    description: '二审法院作出终审判决/裁定',
    documents: ['二审刑事判决书', '二审刑事裁定书', '生效证明'],
    legalBasis: '《刑事诉讼法》第235、243条',
    keyActions: ['维持原判', '改判', '发回重审', '宣告生效']
  },
  {
    id: 'execution_4',
    name: '死刑复核',
    stage: 'execution',
    duration: 60,
    description: '死刑立即执行案件报请最高人民法院核准',
    documents: ['死刑复核报告', '死刑执行命令', '核准/不核准裁定书'],
    legalBasis: '《刑事诉讼法》第246条',
    keyActions: ['层报最高人民法院', '复核审查', '作出裁定', '签发执行命令']
  },
  {
    id: 'execution_5',
    name: '刑罚交付执行',
    stage: 'execution',
    duration: 0,
    description: '将生效判决交付执行机关执行',
    documents: ['执行通知书', '生效证明', '案卷材料'],
    legalBasis: '《刑事诉讼法》第264条',
    keyActions: ['制作执行通知', '移送执行机关', '交付执行']
  },
  {
    id: 'execution_6',
    name: '刑罚执行',
    stage: 'execution',
    duration: 0,
    description: '执行刑罚（监禁、罚金、没收财产等）',
    documents: ['执行记录', '减刑裁定书', '假释裁定书', '暂予监外执行决定书'],
    legalBasis: '《刑事诉讼法》第264-276条',
    keyActions: ['交付执行', '减刑假释', '暂予监外执行', '执行监督']
  },
  {
    id: 'execution_7',
    name: '案件归档',
    stage: 'execution',
    duration: 30,
    description: '案件办结，整理卷宗并归档',
    documents: ['案卷材料', '归档清单', '电子卷宗'],
    legalBasis: '《人民法院诉讼文书立卷归档办法》',
    keyActions: ['整理卷宗', '装订立卷', '归档保管', '电子化']
  }
]

// 行政案件流程节点配置
export const ADMINISTRATIVE_PROCESS_NODES = [
  // ========== 受理阶段 ==========
  {
    id: 'filing_1',
    name: '起诉材料审查',
    stage: 'filing',
    duration: 7,
    description: '审查起诉材料，决定是否受理',
    documents: ['立案登记表', '不予受理裁定书'],
    legalBasis: '《行政诉讼法》第50-51条',
    keyActions: ['审查起诉条件', '接收起诉材料', '决定受理或裁定不予受理'],
    submitDocuments: ['行政起诉状', '证据材料', '原告身份证明', '授权委托书', '复议决定书（复议前置）']
  },
  {
    id: 'filing_2',
    name: '决定受理/不予受理',
    stage: 'filing',
    duration: 7,
    description: '对符合起诉条件的，作出受理决定；不符合的，裁定不予受理',
    documents: ['案件受理通知书', '应诉通知书', '不予受理裁定书'],
    legalBasis: '《行政诉讼法》第51条',
    keyActions: ['分配案号', '确定承办人', '向被告送达应诉通知']
  },
  {
    id: 'filing_3',
    name: '管辖权异议',
    stage: 'filing',
    duration: 15,
    description: '被告提出管辖权异议，法院审查并作出裁定',
    documents: ['管辖权异议裁定书'],
    legalBasis: '《行政诉讼法》第52条',
    keyActions: ['审查异议理由', '作出裁定', '送达裁定'],
    submitDocuments: ['管辖权异议申请书']
  },

  // ========== 审理前准备阶段 ==========
  {
    id: 'trial_1',
    name: '被告提交答辩状',
    stage: 'trial',
    duration: 15,
    description: '被告在答辩期内提交答辩状并提供作出行政行为的证据、依据',
    documents: ['答辩状', '答辩状副本', '行政行为证据', '法律依据清单'],
    legalBasis: '《行政诉讼法》第67条',
    keyActions: ['接收答辩状', '送达答辩状副本', '组织证据交换'],
    submitDocuments: ['行政答辩状', '行政行为证据', '法律依据']
  },
  {
    id: 'trial_2',
    name: '原告提交证据',
    stage: 'trial',
    duration: 15,
    description: '原告提交反驳证据和证明被诉行政行为违法的证据',
    documents: ['证据交换通知', '证据目录'],
    legalBasis: '《行政诉讼法》第36、37条',
    keyActions: ['接收原告证据', '送达被告', '组织证据交换'],
    submitDocuments: ['反驳证据材料', '行政行为违法证明']
  },
  {
    id: 'trial_3',
    name: '第三人参加诉讼',
    stage: 'trial',
    duration: 10,
    description: '通知有利害关系的第三人参加诉讼',
    documents: ['第三人参加诉讼通知书', '第三人答辩状'],
    legalBasis: '《行政诉讼法》第29条',
    keyActions: ['审查第三人申请', '通知第三人', '追加被告'],
    submitDocuments: ['第三人参加诉讼申请书', '第三人陈述意见']
  },
  {
    id: 'trial_4',
    name: '证据交换与庭前会议',
    stage: 'trial',
    duration: 10,
    description: '组织庭前会议、证据交换、确定庭审重点',
    documents: ['证据清单', '庭前会议笔录', '证据交换笔录'],
    legalBasis: '《行政诉讼法》第54条',
    keyActions: ['证据交换', '庭前会议', '归纳争议焦点', '确定庭审顺序']
  },
  {
    id: 'trial_5',
    name: '调取证据申请',
    stage: 'trial',
    duration: 7,
    description: '当事人申请法院调取证据，法院审查决定',
    documents: ['调取证据决定书'],
    legalBasis: '《行政诉讼法》第41条',
    keyActions: ['审查申请理由', '作出决定', '调取或驳回'],
    submitDocuments: ['调取证据申请书']
  },
  {
    id: 'trial_6',
    name: '财产/证据保全',
    stage: 'trial',
    duration: 3,
    description: '原告申请财产保全或证据保全',
    documents: ['财产保全裁定书', '证据保全裁定书', '保全清单'],
    legalBasis: '《行政诉讼法》第42条',
    keyActions: ['审查保全申请', '要求提供担保', '采取保全措施'],
    submitDocuments: ['财产保全申请书', '担保书', '证据保全申请书']
  },

  // ========== 开庭审理阶段 ==========
  {
    id: 'trial_7',
    name: '开庭准备',
    stage: 'trial',
    duration: 3,
    description: '发布开庭公告，送达开庭传票',
    documents: ['开庭传票', '出庭通知书', '开庭公告'],
    legalBasis: '《行政诉讼法》第67条',
    keyActions: ['送达开庭传票', '发布公告', '通知相关人员']
  },
  {
    id: 'trial_8',
    name: '开庭审理',
    stage: 'trial',
    duration: 3,
    description: '公开开庭审理行政案件',
    documents: ['庭审笔录', '庭审录像', '证人证言笔录'],
    legalBasis: '《行政诉讼法》第54条',
    keyActions: ['宣读起诉书', '被告陈述', '举证质证', '法庭辩论', '最后陈述']
  },
  {
    id: 'trial_9',
    name: '合议庭评议',
    stage: 'trial',
    duration: 5,
    description: '合议庭对案件进行评议',
    documents: ['合议庭评议笔录'],
    legalBasis: '《行政诉讼法》第68条',
    keyActions: ['案件评议', '形成裁判意见', '讨论法律适用', '确定判决类型']
  },

  // ========== 裁判阶段 ==========
  {
    id: 'adjudication_1',
    name: '作出判决',
    stage: 'adjudication',
    duration: 5,
    description: '制作并宣告判决结果',
    documents: ['行政判决书', '行政裁定书', '行政赔偿判决书', '宣判笔录'],
    legalBasis: '《行政诉讼法》第77-79条',
    keyActions: ['起草判决书', '审核签发', '宣告判决', '当庭或定期宣判']
  },
  {
    id: 'adjudication_2',
    name: '送达判决书',
    stage: 'adjudication',
    duration: 10,
    description: '向当事人送达判决书',
    documents: ['判决书送达回证', '上诉权利告知书'],
    legalBasis: '《行政诉讼法》第80、102条',
    keyActions: ['送达判决书', '告知上诉权利和期限']
  },
  {
    id: 'adjudication_3',
    name: '上诉处理',
    stage: 'adjudication',
    duration: 15,
    description: '当事人上诉，移送二审法院',
    documents: ['上诉状', '上诉状副本', '二审答辩状'],
    legalBasis: '《行政诉讼法》第85条',
    keyActions: ['接收上诉状', '3日内移送二审', '通知被上诉人']
  },

  // ========== 执行阶段 ==========
  {
    id: 'execution_1',
    name: '判决生效确认',
    stage: 'execution',
    duration: 0,
    description: '判决生效（上诉期满或二审宣判）',
    documents: ['生效证明'],
    legalBasis: '《行政诉讼法》第86条',
    keyActions: ['确认生效时间', '制作生效证明']
  },
  {
    id: 'execution_2',
    name: '被告自觉履行',
    stage: 'execution',
    duration: 30,
    description: '被告在判决规定的期限内自觉履行',
    documents: ['履行完毕证明'],
    legalBasis: '《行政诉讼法》第94条',
    keyActions: ['确认履行期限', '监督履行情况', '确认履行完毕']
  },
  {
    id: 'execution_3',
    name: '申请强制执行',
    stage: 'execution',
    duration: 3,
    description: '原告申请法院强制执行',
    documents: ['执行案件受理通知书', '执行通知书'],
    legalBasis: '《行政诉讼法》第95条',
    keyActions: ['接收执行申请', '审查立案', '发出执行通知'],
    submitDocuments: ['强制执行申请书', '生效证明', '当事人身份证明']
  },
  {
    id: 'execution_4',
    name: '强制执行实施',
    stage: 'execution',
    duration: 90,
    description: '法院采取强制执行措施',
    documents: ['执行裁定书', '查封/扣押/冻结裁定书', '划拨存款裁定书', '执行结案通知书'],
    legalBasis: '《行政诉讼法》第96条',
    keyActions: ['财产查控', '划拨款项', '拍卖财产', '执行完毕']
  },
  {
    id: 'execution_5',
    name: '案件归档',
    stage: 'execution',
    duration: 30,
    description: '案件办结归档',
    documents: ['案卷材料', '归档清单', '电子卷宗'],
    legalBasis: '《人民法院诉讼文书立卷归档办法》',
    keyActions: ['整理卷宗', '装订立卷', '归档保管', '电子化']
  }
]

// 获取案件流程节点配置
export const getProcessNodes = (caseType) => {
  const type = caseType.toLowerCase()
  if (type === 'civil') {
    return CIVIL_PROCESS_NODES
  } else if (type === 'criminal') {
    return CRIMINAL_PROCESS_NODES
  } else if (type === 'administrative') {
    return ADMINISTRATIVE_PROCESS_NODES
  }
  return CIVIL_PROCESS_NODES // 默认返回民事
}

// 获取阶段颜色配置
export const getStageColor = (stage) => {
  const colors = {
    filing: '#409eff',      // 蓝色 - 受理
    trial: '#67c23a',       // 绿色 - 审理
    adjudication: '#e6a23c', // 橙色 - 裁判
    execution: '#f56c6c'    // 红色 - 执行
  }
  return colors[stage] || '#909399'
}

// 获取阶段显示名称
export const getStageName = (stage) => {
  return STAGE_NAMES[stage] || stage
}

// 获取案件类型显示名称
export const getCaseTypeName = (type) => {
  return CASE_TYPE_NAMES[type] || type
}

// 节点状态枚举
export const NODE_STATUS = {
  PENDING: 'pending',       // 待处理
  PROCESSING: 'processing', // 进行中
  COMPLETED: 'completed',   // 已完成
  OVERDUE: 'overdue'        // 已超期
}

// 文书类型枚举
export const DOCUMENT_TYPES = {
  // 法院出具文书
  COURT_FILING: 'court_filing',       // 受理阶段法院文书
  COURT_TRIAL: 'court_trial',         // 审理阶段法院文书
  COURT_ADJUDICATION: 'court_adjudication', // 裁判阶段法院文书
  COURT_EXECUTION: 'court_execution', // 执行阶段法院文书
  
  // 当事人提交文书
  PARTY_FILING: 'party_filing',       // 受理阶段当事人文书
  PARTY_TRIAL: 'party_trial',         // 审理阶段当事人文书
  PARTY_ADJUDICATION: 'party_adjudication', // 裁判阶段当事人文书
  PARTY_EXECUTION: 'party_execution'  // 执行阶段当事人文书
}

// 文书类型名称
export const DOCUMENT_TYPE_NAMES = {
  court_filing: '法院-受理阶段',
  court_trial: '法院-审理阶段',
  court_adjudication: '法院-裁判阶段',
  court_execution: '法院-执行阶段',
  party_filing: '当事人-受理阶段',
  party_trial: '当事人-审理阶段',
  party_adjudication: '当事人-裁判阶段',
  party_execution: '当事人-执行阶段'
}

// 期限计算工具函数
export const calculateDeadline = (startDate, duration) => {
  if (!startDate || duration === undefined) return null
  const start = new Date(startDate)
  start.setDate(start.getDate() + duration)
  return start
}

// 计算节点剩余天数
export const calculateRemainingDays = (startDate, duration) => {
  if (!startDate || duration === undefined) return null
  const deadline = calculateDeadline(startDate, duration)
  const now = new Date()
  const remaining = Math.ceil((deadline - now) / (1000 * 60 * 60 * 24))
  return remaining
}

// 检查节点是否超期
export const isNodeOverdue = (startDate, duration) => {
  if (!startDate || duration === undefined) return false
  const remaining = calculateRemainingDays(startDate, duration)
  return remaining !== null && remaining < 0
}

// 获取阶段进度百分比
export const getStageProgress = (startDate, duration) => {
  if (!startDate || duration === undefined || duration === 0) return 100
  const elapsed = calculateRemainingDays(startDate, 0) - calculateRemainingDays(startDate, duration)
  const progress = (elapsed / duration) * 100
  return Math.min(100, Math.max(0, progress))
}

// 获取流程总时长（天）
export const getTotalProcessDuration = (caseType) => {
  const nodes = getProcessNodes(caseType)
  if (!nodes || nodes.length === 0) return 0
  return nodes.reduce((total, node) => total + (node.duration || 0), 0)
}

// 获取当前阶段节点
export const getCurrentStageNodes = (caseType, completedNodeIds) => {
  const nodes = getProcessNodes(caseType)
  if (!nodes) return []
  return nodes.filter(node => !completedNodeIds.includes(node.id))
}

// 获取已完成节点
export const getCompletedNodes = (caseType, completedNodeIds) => {
  const nodes = getProcessNodes(caseType)
  if (!nodes) return []
  return nodes.filter(node => completedNodeIds.includes(node.id))
}

// 获取下一节点
export const getNextNode = (caseType, completedNodeIds) => {
  const nodes = getProcessNodes(caseType)
  if (!nodes) return null
  return nodes.find(node => !completedNodeIds.includes(node.id))
}

// 格式化期限显示
export const formatDuration = (days) => {
  if (days === 0 || days === undefined || days === null) return '立即'
  if (days === 1) return '1天'
  return `${days}天`
}

// 获取期限警告级别
export const getDurationWarningLevel = (remainingDays) => {
  if (remainingDays === null || remainingDays === undefined) return 'none'
  if (remainingDays < 0) return 'danger'    // 已超期
  if (remainingDays <= 3) return 'warning'  // 即将超期
  if (remainingDays <= 7) return 'caution' // 接近期限
  return 'normal'
}

// 节点分类筛选
export const filterNodesByDocumentType = (nodes, isCourtDocument) => {
  if (!nodes) return []
  return nodes.filter(node => {
    const hasSubmitDocs = node.submitDocuments && node.submitDocuments.length > 0
    return isCourtDocument ? !hasSubmitDocs : hasSubmitDocs
  })
}

// 获取所有文书清单
export const getAllDocuments = (caseType) => {
  const nodes = getProcessNodes(caseType)
  if (!nodes) return { courtDocuments: [], partyDocuments: [] }
  
  const courtDocuments = new Set()
  const partyDocuments = new Set()
  
  nodes.forEach(node => {
    if (node.documents) {
      node.documents.forEach(doc => courtDocuments.add(doc))
    }
    if (node.submitDocuments) {
      node.submitDocuments.forEach(doc => partyDocuments.add(doc))
    }
  })
  
  return {
    courtDocuments: Array.from(courtDocuments).sort(),
    partyDocuments: Array.from(partyDocuments).sort()
  }
}

// 阶段颜色配置（扩展）
export const STAGE_COLORS = {
  filing: '#409eff',       // 蓝色 - 受理
  trial: '#67c23a',        // 绿色 - 审理
  adjudication: '#e6a23c', // 橙色 - 裁判
  execution: '#f56c6c'    // 红色 - 执行
}

// 期限警告颜色
export const WARNING_COLORS = {
  danger: '#f56c6c',    // 红色 - 超期
  warning: '#e6a23c',   // 橙色 - 即将超期
  caution: '#909399',  // 灰色 - 接近期限
  normal: '#67c23a'    // 绿色 - 正常
}

// 导出完整配置
export const PROCESS_CONFIG = {
  caseTypes: CASE_TYPES,
  caseTypeNames: CASE_TYPE_NAMES,
  stageTypes: STAGE_TYPES,
  stageNames: STAGE_NAMES,
  stageColors: STAGE_COLORS,
  nodeStatus: NODE_STATUS,
  documentTypes: DOCUMENT_TYPES,
  documentTypeNames: DOCUMENT_TYPE_NAMES,
  warningColors: WARNING_COLORS
}

// 流程节点ID映射（便于快速查找）
export const NODE_IDS = {
  CIVIL: {
    FILING_1: 'filing_1', FILING_2: 'filing_2', FILING_3: 'filing_3',
    TRIAL_1: 'trial_1', TRIAL_2: 'trial_2', TRIAL_3: 'trial_3', TRIAL_4: 'trial_4', TRIAL_5: 'trial_5',
    TRIAL_6: 'trial_6', TRIAL_7: 'trial_7', TRIAL_8: 'trial_8',
    ADJUDICATION_1: 'adjudication_1', ADJUDICATION_2: 'adjudication_2', ADJUDICATION_3: 'adjudication_3',
    EXECUTION_1: 'execution_1', EXECUTION_2: 'execution_2', EXECUTION_3: 'execution_3',
    EXECUTION_4: 'execution_4', EXECUTION_5: 'execution_5'
  },
  CRIMINAL: {
    FILING_1: 'filing_1', FILING_2: 'filing_2', FILING_3: 'filing_3',
    TRIAL_1: 'trial_1', TRIAL_2: 'trial_2', TRIAL_3: 'trial_3', TRIAL_4: 'trial_4',
    TRIAL_5: 'trial_5', TRIAL_6: 'trial_6', TRIAL_7: 'trial_7',
    TRIAL_8: 'trial_8', TRIAL_9: 'trial_9', TRIAL_10: 'trial_10', TRIAL_11: 'trial_11',
    ADJUDICATION_1: 'adjudication_1', ADJUDICATION_2: 'adjudication_2',
    ADJUDICATION_3: 'adjudication_3', ADJUDICATION_4: 'adjudication_4',
    ADJUDICATION_5: 'adjudication_5', ADJUDICATION_6: 'adjudication_6',
    EXECUTION_1: 'execution_1', EXECUTION_2: 'execution_2', EXECUTION_3: 'execution_3',
    EXECUTION_4: 'execution_4', EXECUTION_5: 'execution_5', EXECUTION_6: 'execution_6',
    EXECUTION_7: 'execution_7'
  },
  ADMINISTRATIVE: {
    FILING_1: 'filing_1', FILING_2: 'filing_2', FILING_3: 'filing_3',
    TRIAL_1: 'trial_1', TRIAL_2: 'trial_2', TRIAL_3: 'trial_3', TRIAL_4: 'trial_4',
    TRIAL_5: 'trial_5', TRIAL_6: 'trial_6', TRIAL_7: 'trial_7', TRIAL_8: 'trial_8',
    TRIAL_9: 'trial_9',
    ADJUDICATION_1: 'adjudication_1', ADJUDICATION_2: 'adjudication_2', ADJUDICATION_3: 'adjudication_3',
    EXECUTION_1: 'execution_1', EXECUTION_2: 'execution_2', EXECUTION_3: 'execution_3',
    EXECUTION_4: 'execution_4', EXECUTION_5: 'execution_5'
  }
}
