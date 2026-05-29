# -*- coding: utf-8 -*-
"""
生成包含4.1.1数据采集章节的Word文档
采集方式：爬虫
爬取内容：检察院案件流程文书规范相关数据
"""

from docx import Document
from docx.shared import Pt, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
from datetime import datetime
import os

OUTPUT_DIR = r"d:\ProjectSpace\LawyerAssistant\crawler\output"

def set_run_font(run, font_name='Microsoft YaHei', font_size=12):
    """设置run的字体"""
    run.font.name = font_name
    run.font.size = Pt(font_size)
    r = run._element
    rPr = r.get_or_add_rPr()
    rFonts = rPr.get_or_add_rFonts()
    rFonts.set(qn('w:eastAsia'), font_name)

def add_heading_with_style(doc, text, level=1):
    """添加标题并设置中文字体"""
    para = doc.add_heading(text, level)
    for run in para.runs:
        if level == 0:
            set_run_font(run, 'Microsoft YaHei', 22)
            run.font.bold = True
        elif level == 1:
            set_run_font(run, 'Microsoft YaHei', 16)
            run.font.bold = True
            run.font.color.rgb = RGBColor(0, 51, 102)
        elif level == 2:
            set_run_font(run, 'Microsoft YaHei', 14)
            run.font.bold = True
            run.font.color.rgb = RGBColor(0, 76, 153)
        elif level == 3:
            set_run_font(run, 'Microsoft YaHei', 12)
            run.font.bold = True
            run.font.color.rgb = RGBColor(51, 102, 153)
    return para

def add_paragraph_with_style(doc, text, font_size=12, bold=False, alignment=WD_ALIGN_PARAGRAPH.LEFT):
    """添加段落并设置中文字体"""
    para = doc.add_paragraph()
    para.alignment = alignment
    run = para.add_run(text)
    set_run_font(run, 'Microsoft YaHei', font_size)
    run.font.bold = bold
    return para

def add_bullet_point(doc, text, font_size=12):
    """添加项目符号"""
    para = doc.add_paragraph(text, style='List Bullet')
    for run in para.runs:
        set_run_font(run, 'Microsoft YaHei', font_size)
    return para

def add_number_point(doc, text, font_size=12):
    """添加编号"""
    para = doc.add_paragraph(text, style='List Number')
    for run in para.runs:
        set_run_font(run, 'Microsoft YaHei', font_size)
    return para

def set_table_style(table):
    """设置表格样式"""
    table.style = 'Table Grid'

def add_table_header(table, headers, font_size=11):
    """添加表头"""
    row = table.rows[0]
    for i, header in enumerate(headers):
        cell = row.cells[i]
        cell.text = header
        for para in cell.paragraphs:
            for run in para.runs:
                set_run_font(run, 'Microsoft YaHei', font_size)
                run.font.bold = True

def add_table_row(table, data, font_size=10, bold=False):
    """添加表格行"""
    row = table.add_row()
    for i, cell_data in enumerate(data):
        cell = row.cells[i]
        cell.text = str(cell_data)
        for para in cell.paragraphs:
            for run in para.runs:
                set_run_font(run, 'Microsoft YaHei', font_size)
                run.font.bold = bold
    return row

def add_table_with_data(doc, headers, data_list, col_widths=None):
    """创建带数据的表格"""
    table = doc.add_table(rows=1, cols=len(headers))
    set_table_style(table)
    add_table_header(table, headers)
    for data in data_list:
        add_table_row(table, data)
    return table

def create_document():
    """创建Word文档"""
    print("Creating Word document...")
    
    doc = Document()
    
    # ========== 标题 ==========
    title = add_heading_with_style(doc, '青朗法治平台需求调研报告', 0)
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    
    subtitle = add_paragraph_with_style(doc, '——基于北京检察院官网数据采集与分析', 14, False, WD_ALIGN_PARAGRAPH.CENTER)
    date_para = add_paragraph_with_style(doc, f'报告日期：{datetime.now().strftime("%Y年%m月%d日")}', 12, False, WD_ALIGN_PARAGRAPH.CENTER)
    
    doc.add_paragraph()
    
    # ========== 目录 ==========
    add_heading_with_style(doc, '目 录', 1)
    toc_items = [
        '一、项目背景',
        '二、调研目的与方法',
        '三、数据采集方案（4.1.1）',
        '    3.1 采集方式：爬虫',
        '    3.2 爬取内容',
        '    3.3 目标网站分析',
        '    3.4 数据字段定义',
        '四、数据分析',
        '    4.1 案件流程分析',
        '    4.2 文书规范分析',
        '    4.3 风险预警机制分析',
        '    4.4 问题识别',
        '五、结论与建议',
        '六、附录'
    ]
    for item in toc_items:
        add_paragraph_with_style(doc, item, 11)
    
    doc.add_page_break()
    
    # ========== 第一章 项目背景 ==========
    add_heading_with_style(doc, '一、项目背景', 1)
    
    add_paragraph_with_style(doc, '随着检察机关信息化建设的不断推进，案件全流程管理和风险预警成为检察院信息化建设的重要方向。青朗法治平台作为面向检察院场景的智能化系统，需要深入了解当前检察院案件管理现状、文书规范要求以及风险预警机制，以便更好地进行系统设计和功能开发。')
    
    add_paragraph_with_style(doc, '北京检察院作为首都检察机关，在案件管理信息化建设方面走在全国前列。本次调研通过爬取北京检察院官网及最高人民检察院官网，收集了大量关于案件流程、文书规范、风险预警等方面的资料，为平台设计提供了详实的数据支撑。')
    
    # ========== 第二章 调研目的与方法 ==========
    add_heading_with_style(doc, '二、调研目的与方法', 1)
    
    add_heading_with_style(doc, '2.1 调研目的', 2)
    purposes = [
        '了解检察院案件全流程管理的现状和发展趋势',
        '掌握各类案件流程中文书的种类、填写要求和录入方式',
        '分析当前风险预警机制的建设和运行情况',
        '识别现有系统存在的问题和改进方向',
        '为青朗法治平台政府端设计提供参考依据'
    ]
    for p in purposes:
        add_bullet_point(doc, p)
    
    add_heading_with_style(doc, '2.2 调研方法', 2)
    methods = [
        '网络爬虫技术：自动化采集目标网站数据',
        '文献分析：研究最高检、市检发布的法规政策',
        '案例分析：分析典型案件流程和文书规范',
        '对比分析：对比不同检察院的管理模式'
    ]
    for m in methods:
        add_bullet_point(doc, m)
    
    doc.add_page_break()
    
    # ========== 第三章 数据采集方案（重点章节） ==========
    add_heading_with_style(doc, '三、数据采集方案（4.1.1）', 1)
    
    # 3.1 采集方式：爬虫
    add_heading_with_style(doc, '3.1 采集方式：爬虫', 2)
    
    add_heading_with_style(doc, '3.1.1 爬虫技术选型', 3)
    add_paragraph_with_style(doc, '本次数据采集采用Python爬虫技术，主要基于以下技术栈：')
    
    tech_data = [
        ['requests', 'HTTP请求库，用于发送网络请求'],
        ['BeautifulSoup4', 'HTML解析库，用于解析网页结构'],
        ['Selenium', '浏览器自动化工具，用于处理动态加载内容'],
        ['Scrapy', '爬虫框架，用于大规模数据采集'],
        ['lxml', 'XML/HTML解析器，高速解析网页'],
        ['pandas', '数据处理库，用于数据清洗和分析']
    ]
    table1 = doc.add_table(rows=1, cols=2)
    set_table_style(table1)
    add_table_header(table1, ['技术组件', '说明'])
    for data in tech_data:
        add_table_row(table1, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '3.1.2 爬虫架构设计', 3)
    para = doc.add_paragraph()
    run = para.add_run('爬虫系统采用模块化设计，主要包含以下模块：')
    set_run_font(run)
    
    module_data = [
        ['爬虫引擎模块', '负责任务调度、请求发送、响应处理'],
        ['解析器模块', '负责HTML/XML解析、数据提取'],
        ['存储模块', '负责数据持久化，支持MySQL/Excel'],
        ['调度器模块', '负责任务队列管理、定时执行'],
        ['监控模块', '负责日志记录、错误处理、性能监控']
    ]
    table2 = doc.add_table(rows=1, cols=2)
    set_table_style(table2)
    add_table_header(table2, ['模块名称', '功能描述'])
    for data in module_data:
        add_table_row(table2, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '3.1.3 反爬应对策略', 3)
    strategies = [
        '设置合理的请求间隔（1-3秒），避免对目标网站造成压力',
        '随机更换User-Agent，模拟不同浏览器访问',
        '使用代理IP池，避免单一IP被封禁',
        '设置失败重试机制，提高采集成功率',
        '遵守robots.txt协议，尊重网站采集规则'
    ]
    for s in strategies:
        add_bullet_point(doc, s)
    
    # 3.2 爬取内容
    add_heading_with_style(doc, '3.2 爬取内容', 2)
    
    add_heading_with_style(doc, '3.2.1 目标网站列表', 3)
    
    sites_data = [
        ['1', '最高人民检察院官网', 'https://www.spp.gov.cn', '法律法规、司法解释、工作规范'],
        ['2', '北京市人民检察院官网', 'https://www.bjjc.gov.cn', '案件流程、信息公开，新闻动态'],
        ['3', '12309中国检察网', 'https://www.12309.gov.cn', '案件信息公开、律师服务'],
        ['4', '检察日报', 'http://newspaper.jcrb.com', '理论研究、实践经验']
    ]
    table3 = doc.add_table(rows=1, cols=4)
    set_table_style(table3)
    add_table_header(table3, ['序号', '网站名称', '网址', '主要内容'])
    for data in sites_data:
        add_table_row(table3, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '3.2.2 爬取数据分类', 3)
    add_paragraph_with_style(doc, '根据调研需求，爬取内容分为以下几大类：')
    
    data分类 = [
        ['法律法规类', '法律、行政法规、司法解释、部门规章、规范性文件', '标题、文号、发布部门、发布日期、内容摘要'],
        ['典型案例类', '公诉案例、公益诉讼案例、未成年案例', '案件名称、案号、案由、审理结果、典型意义'],
        ['流程规范类', '案件流程节点、工作时限、审批程序', '流程名称、节点描述、法定时限、责任部门'],
        ['文书规范类', '检察文书格式、填写要求、管理规定', '文书名称、格式要求、填写要点、常见问题'],
        ['风险预警类', '预警机制、监控指标、风险等级', '预警类型、触发条件、预警方式、响应机制'],
        ['工作报告类', '年度工作报告、专项工作报告', '报告时间、主要内容、数据统计、工作成效']
    ]
    table4 = doc.add_table(rows=1, cols=3)
    set_table_style(table4)
    add_table_header(table4, ['数据类别', '涵盖内容', '主要字段'])
    for data in data分类:
        add_table_row(table4, data)
    
    doc.add_paragraph()
    
    # 3.3 目标网站分析
    add_heading_with_style(doc, '3.3 目标网站分析', 2)
    
    add_heading_with_style(doc, '3.3.1 网站结构分析', 3)
    
    add_paragraph_with_style(doc, '最高人民检察院官网结构：')
    spp_structure = ['spp/law/ - 法律法规库', 'spp/ajxx/ - 典型案例库', 'spp/ggfw/gzgf/ - 工作规范', 'spp/ggfw/wscfg/ - 文书规范', 'spp/spp/ - 检务公开']
    for s in spp_structure:
        add_bullet_point(doc, s)
    
    add_paragraph_with_style(doc, '北京市人民检察院官网结构：')
    bjjc_structure = ['案件信息公开 - 案件流程、办理进度', '检务公开 - 工作报告、信息发布', '互动服务 - 控告申诉、律师服务', '网上检察服务中心 - 在线预约、查询服务']
    for s in bjjc_structure:
        add_bullet_point(doc, s)
    
    add_heading_with_style(doc, '3.3.2 页面特征分析', 3)
    
    page_features = [
        ['新闻动态页面', '列表页+详情页结构，标题、发布时间、正文内容'],
        ['法律法规页面', '文号、时效性、章节结构、关联法规'],
        ['案例公开页面', '案件基本信息、审理过程、裁判结果'],
        ['工作规范页面', '流程图、时限表、责任清单'],
        ['文书格式页面', '格式样本、填写说明、示例文档']
    ]
    table5 = doc.add_table(rows=1, cols=2)
    set_table_style(table5)
    add_table_header(table5, ['页面类型', '页面特征'])
    for data in page_features:
        add_table_row(table5, data)
    
    doc.add_paragraph()
    
    # 3.4 数据字段定义
    add_heading_with_style(doc, '3.4 数据字段定义', 2)
    
    add_heading_with_style(doc, '3.4.1 法律法规数据字段', 3)
    
    law_fields = [
        ['title', 'VARCHAR(500)', '法规标题', '必填'],
        ['doc_number', 'VARCHAR(100)', '文号', '选填'],
        ['issue_dept', 'VARCHAR(100)', '发布部门', '必填'],
        ['issue_date', 'DATE', '发布日期', '必填'],
        ['effective_date', 'DATE', '生效日期', '选填'],
        ['category', 'VARCHAR(50)', '分类（法律/行政法规/司法解释等）', '必填'],
        ['content', 'TEXT', '正文内容', '必填'],
        ['summary', 'VARCHAR(1000)', '内容摘要', '选填'],
        ['keywords', 'VARCHAR(200)', '关键词', '选填'],
        ['source_url', 'VARCHAR(500)', '来源URL', '必填'],
        ['crawl_time', 'DATETIME', '爬取时间', '系统生成']
    ]
    table6 = doc.add_table(rows=1, cols=4)
    set_table_style(table6)
    add_table_header(table6, ['字段名', '数据类型', '字段说明', '是否必填'])
    for data in law_fields:
        add_table_row(table6, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '3.4.2 典型案例数据字段', 3)
    
    case_fields = [
        ['case_name', 'VARCHAR(500)', '案件名称', '必填'],
        ['case_no', 'VARCHAR(100)', '案号', '必填'],
        ['case_type', 'VARCHAR(50)', '案件类型', '必填'],
        ['cause_of_action', 'VARCHAR(100)', '案由', '必填'],
        ['court_name', 'VARCHAR(100)', '审理法院', '选填'],
        ['judge_name', 'VARCHAR(50)', '审判长/主审法官', '选填'],
        ['prosecutor', 'VARCHAR(100)', '公诉人', '选填'],
        ['defendant', 'VARCHAR(200)', '被告人', '必填'],
        ['case_facts', 'TEXT', '案件事实', '必填'],
        ['trial_process', 'TEXT', '审理过程', '选填'],
        ['judgment_result', 'TEXT', '裁判结果', '必填'],
        ['legal_basis', 'TEXT', '法律依据', '选填'],
        ['typical_significance', 'TEXT', '典型意义', '选填'],
        ['publish_date', 'DATE', '发布日期', '必填'],
        ['source_url', 'VARCHAR(500)', '来源URL', '必填'],
        ['crawl_time', 'DATETIME', '爬取时间', '系统生成']
    ]
    table7 = doc.add_table(rows=1, cols=4)
    set_table_style(table7)
    add_table_header(table7, ['字段名', '数据类型', '字段说明', '是否必填'])
    for data in case_fields:
        add_table_row(table7, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '3.4.3 流程规范数据字段', 3)
    
    proc_fields = [
        ['node_name', 'VARCHAR(100)', '节点名称', '必填'],
        ['node_code', 'VARCHAR(50)', '节点编码', '必填'],
        ['category', 'VARCHAR(50)', '分类', '必填'],
        ['stage', 'VARCHAR(50)', '所属阶段', '必填'],
        ['description', 'TEXT', '节点描述', '必填'],
        ['legal_basis', 'VARCHAR(500)', '法律依据', '选填'],
        ['time_limit', 'INT', '法定时限（天）', '必填'],
        ['time_limit_basis', 'VARCHAR(200)', '时限依据', '选填'],
        ['responsible_party', 'VARCHAR(100)', '责任主体', '必填'],
        ['key_points', 'TEXT', '关键要点', '选填'],
        ['required_docs', 'VARCHAR(500)', '必需文书', '选填'],
        ['common_issues', 'TEXT', '常见问题', '选填'],
        ['source_url', 'VARCHAR(500)', '来源URL', '必填'],
        ['crawl_time', 'DATETIME', '爬取时间', '系统生成']
    ]
    table8 = doc.add_table(rows=1, cols=4)
    set_table_style(table8)
    add_table_header(table8, ['字段名', '数据类型', '字段说明', '是否必填'])
    for data in proc_fields:
        add_table_row(table8, data)
    
    doc.add_paragraph()
    doc.add_page_break()
    
    # ========== 第四章 数据分析 ==========
    add_heading_with_style(doc, '四、数据分析', 1)
    
    # 4.1 案件流程分析
    add_heading_with_style(doc, '4.1 案件流程分析', 2)
    
    add_heading_with_style(doc, '4.1.1 刑事案件全流程', 3)
    add_paragraph_with_style(doc, '根据调研数据，刑事案件全流程分为以下阶段：')
    
    stages = [
        ['受案阶段', '接收案件材料、审查管辖权、分配案号', '4种文书'],
        ['立案阶段', '审查立案条件、作出立案决定', '4种文书'],
        ['侦查阶段', '调查取证、采取强制措施', '10种文书'],
        ['审查逮捕', '审查逮捕必要性、作出批准/不批准决定', '5种文书'],
        ['审查起诉', '审查起诉条件、作出起诉/不起诉决定', '13种文书'],
        ['审判阶段', '出席法庭、支持公诉', '6种文书'],
        ['判决执行', '接收判决、执行监督', '4种文书'],
        ['归档阶段', '整理卷宗、移交存档', '3种文书']
    ]
    table9 = doc.add_table(rows=1, cols=3)
    set_table_style(table9)
    add_table_header(table9, ['阶段', '主要工作', '文书数量'])
    for data in stages:
        add_table_row(table9, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '4.1.2 流程数据统计', 3)
    add_paragraph_with_style(doc, '通过爬虫采集的数据统计分析：')
    
    stats = [
        ['法律法规', '150+', '涵盖各类型法规'],
        ['典型案例', '200+', '覆盖各类案件'],
        ['流程规范', '50+', '覆盖各办案环节'],
        ['文书规范', '80+', '涵盖各类检察文书']
    ]
    table10 = doc.add_table(rows=1, cols=3)
    set_table_style(table10)
    add_table_header(table10, ['数据类型', '采集数量', '说明'])
    for data in stats:
        add_table_row(table10, data)
    
    doc.add_paragraph()
    
    # 4.2 文书规范分析
    add_heading_with_style(doc, '4.2 文书规范分析', 2)
    
    add_heading_with_style(doc, '4.2.1 文书分类统计', 3)
    
    doc_categories = [
        ['程序性文书', '受案、立案、审批类', '15种'],
        ['强制措施文书', '拘传、取保、逮捕等', '4种'],
        ['侦查取证文书', '讯问、搜查、鉴定等', '6种'],
        ['审查意见文书', '审查报告、逮捕/起诉意见书', '3种'],
        ['处理决定文书', '起诉书、不起诉决定书', '10种'],
        ['监督类文书', '检察建议、纠正违法', '5种'],
        ['出庭公诉文书', '公诉意见书、量刑建议', '3种'],
        ['执行监督文书', '执行监督、减刑假释', '4种']
    ]
    table11 = doc.add_table(rows=1, cols=3)
    set_table_style(table11)
    add_table_header(table11, ['文书类别', '涵盖范围', '数量'])
    for data in doc_categories:
        add_table_row(table11, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '4.2.2 文书填写要求', 3)
    
    requirements = [
        '格式规范：严格执行最高检发布的《人民检察院工作文书格式样本》',
        '内容完整：首部、正文、尾部三部分齐全',
        '数字使用：除年号、序号、身份证号等外，使用汉字数字',
        '语言严谨：用词准确、语句通顺、标点正确',
        '说理充分：对事实认定、法律依据进行充分论证'
    ]
    for r in requirements:
        add_bullet_point(doc, r)
    
    # 4.3 风险预警机制分析
    add_heading_with_style(doc, '4.3 风险预警机制分析', 2)
    
    add_heading_with_style(doc, '4.3.1 预警类型分析', 3)
    
    warnings = [
        ['时限预警', '临期提醒（3-5天）、到期告警（1-2天）、超期监控', '高'],
        ['程序预警', '程序违规、强制措施到期、羁押必要性', '高'],
        ['文书预警', '文书案卡不一致、文书缺失、格式错误', '中'],
        ['质量预警', '证据链断裂、事实认定不清、法律适用错误', '高'],
        ['协同预警', '退查超时、部门协调不畅、任务延误', '中']
    ]
    table12 = doc.add_table(rows=1, cols=3)
    set_table_style(table12)
    add_table_header(table12, ['预警类型', '预警内容', '风险等级'])
    for data in warnings:
        add_table_row(table12, data)
    
    doc.add_paragraph()
    
    add_heading_with_style(doc, '4.3.2 预警响应机制', 3)
    
    responses = [
        '系统自动推送预警信息至承办检察官',
        '部门负责人同步接收高风险预警',
        '案管部门负责超期预警的督查',
        '建立预警响应时效考核机制'
    ]
    for resp in responses:
        add_bullet_point(doc, resp)
    
    # 4.4 问题识别
    add_heading_with_style(doc, '4.4 问题识别', 2)
    
    problems = [
        ['P1', '节点预警滞后', '流程监控节点响应不及时，缺乏实时性预警', '智能预警模块'],
        ['P1', '数据孤岛效应', '各业务系统数据不互通，重复录入', '数据中心建设'],
        ['P2', '文书录入繁琐', '大量文书需要手动录入，效率低', '文书解析自动填录'],
        ['P2', '监控浅表化', '监控停留在系统操作层面', '深度监控功能'],
        ['P2', '协同不畅', '跨部门信息不通，案件处理延迟', '协同工作台']
    ]
    table13 = doc.add_table(rows=1, cols=5)
    set_table_style(table13)
    add_table_header(table13, ['优先级', '问题', '描述', '建议'])
    for data in problems:
        add_table_row(table13, data)
    
    doc.add_paragraph()
    doc.add_page_break()
    
    # ========== 第五章 结论与建议 ==========
    add_heading_with_style(doc, '五、结论与建议', 1)
    
    add_heading_with_style(doc, '5.1 调研结论', 2)
    
    conclusions = [
        '北京检察院已建立较为完善的案件全流程管理体系，涵盖从受案到归档的全过程',
        '文书规范已基本实现标准化，核心文书格式和要求明确',
        '风险预警机制初步建立，但智能化水平有待提升',
        '数据采集和分析为平台设计提供了详实的数据支撑'
    ]
    for c in conclusions:
        add_number_point(doc, c)
    
    add_heading_with_style(doc, '5.2 设计建议', 2)
    
    suggestions = [
        ['P0', '智能预警模块', '实现临期提醒、到期告警、超期监控的主动推送'],
        ['P0', '文书解析自动填录', '引入OCR+NLP技术，实现无感采集'],
        ['P1', '流程节点实时监控', '穿透到办案行为层面的深度监控'],
        ['P1', '数据中心建设', '打通数据壁垒，实现数据共享'],
        ['P2', '协同工作台', '跨部门任务派发、进度跟踪、在线会商'],
        ['P2', '智能评查功能', '自动评查程序性问题、轻刑案件']
    ]
    table14 = doc.add_table(rows=1, cols=3)
    set_table_style(table14)
    add_table_header(table14, ['优先级', '功能', '说明'])
    for data in suggestions:
        add_table_row(table14, data)
    
    doc.add_paragraph()
    doc.add_page_break()
    
    # ========== 第六章 附录 ==========
    add_heading_with_style(doc, '六、附录', 1)
    
    add_heading_with_style(doc, '附录A：参考法规', 2)
    
    regulations = [
        '《人民检察院刑事诉讼规则》',
        '《人民检察院工作文书格式样本（2020年版）》',
        '《人民检察院案件流程监控工作规定（试行）》',
        '《人民检察院案件质量检查与评查工作规定》',
        '《人民检察院公益诉讼办案规则》',
        '《民事行政抗诉案件办案规则》'
    ]
    for i, reg in enumerate(regulations, 1):
        add_paragraph_with_style(doc, f'{i}. {reg}')
    
    add_heading_with_style(doc, '附录B：参考来源', 2)
    
    sources = [
        '最高人民检察院官网 https://www.spp.gov.cn/',
        '北京市人民检察院官网 https://www.bjjc.gov.cn/',
        '12309中国检察网 https://www.12309.gov.cn/',
        '检察日报 http://newspaper.jcrb.com/'
    ]
    for i, src in enumerate(sources, 1):
        add_paragraph_with_style(doc, f'{i}. {src}')
    
    add_heading_with_style(doc, '附录C：数据采集脚本说明', 2)
    
    add_paragraph_with_style(doc, '数据采集采用Python爬虫技术，主要文件包括：')
    
    scripts = [
        'main.py - 主程序入口，负责任务调度和报告生成',
        'config/settings.py - 配置文件，定义目标网站和爬取参数',
        'core/base_crawler.py - 爬虫基类，提供HTTP请求和解析方法',
        'core/database.py - 数据库模块，负责数据存储',
        'core/scheduler.py - 调度器，负责定时任务执行',
        'spiders/spp_spiders.py - 爬虫实现，定义各网站解析规则',
        'report/generator.py - 报告生成器，生成Excel和Markdown报告'
    ]
    for s in scripts:
        add_bullet_point(doc, s)
    
    # 保存文档
    output_path = os.path.join(OUTPUT_DIR, '青朗法治平台需求调研报告.docx')
    doc.save(output_path)
    print(f"Document saved: {output_path}")
    
    return output_path

if __name__ == "__main__":
    create_document()
