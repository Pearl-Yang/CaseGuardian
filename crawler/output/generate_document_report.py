# -*- coding: utf-8 -*-
"""
Beijing Prosecutor Case Process and Document Specification Report
Excel Generator - Detailed tables for each stage
"""

import openpyxl
from openpyxl.styles import Font, Alignment, PatternFill, Border, Side
from openpyxl.utils import get_column_letter
import os

OUTPUT_DIR = r"d:\ProjectSpace\LawyerAssistant\crawler\output"

def create_styles():
    styles = {
        'title_font': Font(name='Microsoft YaHei', size=14, bold=True, color='FFFFFF'),
        'header_font': Font(name='Microsoft YaHei', size=11, bold=True, color='FFFFFF'),
        'subheader_font': Font(name='Microsoft YaHei', size=10, bold=True),
        'normal_font': Font(name='Microsoft YaHei', size=9),
        'title_fill': PatternFill(start_color='4472C4', end_color='4472C4', fill_type='solid'),
        'header_fill': PatternFill(start_color='5B9BD5', end_color='5B9BD5', fill_type='solid'),
        'subheader_fill': PatternFill(start_color='D6DCE4', end_color='D6DCE4', fill_type='solid'),
        'stage_fill': PatternFill(start_color='E2EFDA', end_color='E2EFDA', fill_type='solid'),
        'warning_fill': PatternFill(start_color='FFC7CE', end_color='FFC7CE', fill_type='solid'),
        'info_fill': PatternFill(start_color='FFEB9C', end_color='FFEB9C', fill_type='solid'),
        'thin_border': Border(
            left=Side(style='thin'),
            right=Side(style='thin'),
            top=Side(style='thin'),
            bottom=Side(style='thin')
        ),
        'center_align': Alignment(horizontal='center', vertical='center', wrap_text=True),
        'left_align': Alignment(horizontal='left', vertical='center', wrap_text=True),
    }
    return styles

def set_column_widths(ws, widths):
    for i, width in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(i)].width = width

def add_title_row(ws, row, title, col_end, styles, height=30):
    ws.merge_cells(start_row=row, start_column=1, end_row=row, end_column=col_end)
    cell = ws.cell(row=row, column=1, value=title)
    cell.font = styles['title_font']
    cell.fill = styles['title_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    ws.row_dimensions[row].height = height

def add_header_row(ws, row, headers, styles, height=25):
    for col, header in enumerate(headers, 1):
        cell = ws.cell(row=row, column=col, value=header)
        cell.font = styles['header_font']
        cell.fill = styles['header_fill']
        cell.alignment = styles['center_align']
        cell.border = styles['thin_border']
    ws.row_dimensions[row].height = height

def add_data_row(ws, row, data, styles, row_fill=None, height=20):
    for col, value in enumerate(data, 1):
        cell = ws.cell(row=row, column=col, value=value)
        cell.font = styles['normal_font']
        cell.alignment = styles['left_align']
        cell.border = styles['thin_border']
        if row_fill:
            cell.fill = row_fill
    ws.row_dimensions[row].height = height

def add_stage_header(ws, row, stage_name, col_end, styles):
    ws.merge_cells(start_row=row, start_column=1, end_row=row, end_column=col_end)
    cell = ws.cell(row=row, column=1, value=stage_name)
    cell.font = styles['subheader_font']
    cell.fill = styles['stage_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    ws.row_dimensions[row].height = 22

# ============= Sheet 1: Overview =============
def create_overview_sheet(wb, styles):
    ws = wb.create_sheet("01_调研概览")
    set_column_widths(ws, [15, 50])
    
    add_title_row(ws, 1, "北京检察院案件全流程管理与文书规范调研概览", 2, styles)
    
    headers = ["类别", "内容"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["调研目的", "了解案件全流程各阶段所需文书、填写要求、录入方式及风险预警机制"],
        ["调研来源", "最高人民检察院官网、北京市人民检察院官网、检察日报、最高检理论研究文章"],
        ["调研日期", "2026年4月22日"],
        ["流程阶段", "受案 → 立案 → 侦查 → 审查逮捕 → 审查起诉 → 审判 → 判决执行 → 归档"],
        ["文书总数", "50+种核心文书覆盖全流程"],
        ["规范依据", "人民检察院刑事诉讼规则、工作文书格式样本(2020年版)、案件流程监控工作规定"],
        ["系统要求", "全国检察业务应用系统2.0，支持案卡填录、文书管理、流程监控"],
        ["预警机制", "临期提醒、到期告警、超期自动监控、文书案卡一致性校验"],
        ["主要问题", "节点预警滞后、数据孤岛效应、文书录入繁琐、监控浅表化"],
        ["设计建议", "智能预警模块、文书解析自动填录、流程节点实时监控、数据中心建设"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if row_data[0] in ["流程阶段", "文书总数", "预警机制"]:
            fill = styles['info_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

# ============= Sheet 2: 受案阶段 =============
def create_accept_sheet(wb, styles):
    ws = wb.create_sheet("02_受案阶段文书")
    set_column_widths(ws, [12, 18, 28, 30, 18, 18, 15])
    
    add_title_row(ws, 1, "受案阶段 - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["受案登记", "受案登记表", "及时准确、字迹清晰", "案件来源、报案人信息、基本案情摘要", "纸质+电子版存档", "案件管理系统录入案卡", "案管部门、报案人"],
        ["管辖审查", "案件管辖审查表", "严格审查管辖权依据", "案件类型、管辖依据、移送机关", "随案卷宗保管", "系统自动校验管辖", "案管部门"],
        ["材料接收", "证据材料清单", "逐项核对、签字确认", "材料名称、数量、页数、接收人", "清单附卷存档", "扫描录入电子卷宗", "案管部门、侦查机关"],
        ["案号分配", "案号分配单", "系统自动生成", "案件编号、案件类型、承办部门", "案号管理系统", "自动分配并录入", "案管部门"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

# ============= Sheet 3: 立案阶段 =============
def create_filing_sheet(wb, styles):
    ws = wb.create_sheet("03_立案阶段文书")
    set_column_widths(ws, [12, 18, 28, 30, 18, 18, 15])
    
    add_title_row(ws, 1, "立案阶段 - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["立案审查", "立案审批表", "事实清楚、证据充分", "立案依据、初步证据、承办人意见", "纸质审批+电子存档", "录入立案信息", "承办检察官"],
        ["立案决定", "立案决定书", "符合法定条件", "案件名称、立案时间、案由、决定人", "送达当事人+存档", "系统自动生成", "检察长/检委会"],
        ["不立案决定", "不立案通知书", "说明理由", "不立案原因、法律依据、救济途径", "送达控告人", "录入不立案原因", "承办检察官"],
        ["立案备案", "立案备案表", "按规定报备", "案件基本信息、立案依据、负责人", "报送上级院备案", "录入备案系统", "案管部门"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles)
    
    return ws

# ============= Sheet 4: 侦查阶段 =============
def create_investigation_sheet(wb, styles):
    ws = wb.create_sheet("04_侦查阶段文书")
    set_column_widths(ws, [14, 20, 28, 32, 18, 18, 15])
    
    add_title_row(ws, 1, "侦查阶段(检察院直接受理案件) - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    # 强制措施
    add_stage_header(ws, 3, "【强制措施文书】", 7, styles)
    
    data1 = [
        ["拘传", "拘传证", "注明时间、地点", "被拘传人信息、拘传理由、执行人", "送达被执行人", "录入措施信息", "承办检察官、司法警察"],
        ["取保候审", "取保候审决定书", "明确保证方式", "被保人信息、保证人、期限、义务", "送达被保人+保证人", "录入强制措施", "承办检察官"],
        ["监视居住", "监视居住决定书", "规定执行地点", "被监居人、执行地点、期限、义务", "送达被监居人", "录入强制措施", "承办检察官"],
        ["逮捕", "逮捕决定书", "符合逮捕条件", "逮捕理由、法律依据、执行机关", "送达公安机关执行", "录入逮捕信息", "检察长"],
    ]
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles, styles['warning_fill'])
    
    # 侦查取证
    add_stage_header(ws, 9, "【侦查取证文书】", 7, styles)
    
    data2 = [
        ["讯问", "讯问笔录", "如实记录、核对签字", "讯问时间、地点、内容、犯罪嫌疑人供述", "原始笔录存档", "扫描录入电子卷宗", "承办检察官、犯罪嫌疑人"],
        ["询问", "询问笔录", "证人/被害人陈述", "证人/被害人信息、陈述内容", "原始笔录存档", "扫描录入电子卷宗", "承办检察官、证人/被害人"],
        ["勘验检查", "勘验检查笔录", "客观记录现场", "勘验时间、地点、对象、发现情况", "现场提取+存档", "扫描录入电子卷宗", "承办检察官"],
        ["搜查", "搜查笔录", "依法搜查、见证人在场", "搜查地点、时间、搜查物品清单", "扣押物品登记+存档", "录入扣押物品", "承办检察官、司法警察"],
        ["调取证据", "调取证据清单", "逐项登记、签字确认", "证据名称、数量、来源", "原物/复印件存档", "录入证据清单", "承办检察官"],
        ["鉴定", "鉴定意见书", "委托正规机构", "鉴定事项、结论、依据", "鉴定报告存档", "录入鉴定信息", "承办检察官、鉴定人"],
    ]
    for i, row_data in enumerate(data2, 10):
        add_data_row(ws, i, row_data, styles)
    
    return ws

# ============= Sheet 5: 审查逮捕阶段 =============
def create_arrest_review_sheet(wb, styles):
    ws = wb.create_sheet("05_审查逮捕文书")
    set_column_widths(ws, [14, 22, 30, 32, 18, 18, 15])
    
    add_title_row(ws, 1, "审查逮捕阶段 - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["审查报告", "审查逮捕意见书", "社会危险性分析为核心", "案情摘要、证据罗列、社会危险性评估、审查意见", "核心工作文书存档", "录入审查意见", "承办检察官"],
        ["权利告知", "听取犯罪嫌疑人意见书", "告知诉讼权利", "权利清单、犯罪嫌疑人意见", "送达+存档", "录入权利告知情况", "承办检察官、犯罪嫌疑人"],
        ["批准逮捕", "批准逮捕决定书", "符合逮捕条件", "案件信息、批准理由、法律依据", "送达公安机关执行", "录入逮捕信息", "承办检察官"],
        ["不批准逮捕", "不批准逮捕决定书", "说明不批准理由", "不批准理由、补充侦查意见", "送达公安机关", "录入不批准原因", "承办检察官"],
        ["延长羁押", "延长侦查羁押期限决定书", "严格审批", "延长期限、理由、法律依据", "送达看守所", "录入期限信息", "检察长/检委会"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

# ============= Sheet 6: 审查起诉阶段 =============
def create_prosecution_sheet(wb, styles):
    ws = wb.create_sheet("06_审查起诉文书")
    set_column_widths(ws, [14, 22, 30, 32, 18, 18, 15])
    
    add_title_row(ws, 1, "审查起诉阶段 - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    # 核心文书
    add_stage_header(ws, 3, "【核心审查文书】", 7, styles)
    
    data1 = [
        ["审查报告", "捕诉合一案件审查报告", "一人一罪、证据分析", "基本信息、诉讼经过、事实证据、审查意见", "核心工作文书存档", "录入审查报告", "承办检察官"],
    ]
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles, styles['warning_fill'])
    
    # 程序文书
    add_stage_header(ws, 5, "【程序性文书】", 7, styles)
    
    data2 = [
        ["权利告知", "犯罪嫌疑人诉讼权利义务告知书", "告知全部权利", "权利清单、认罪认罚告知", "送达+签字存档", "录入告知情况", "承办检察官、犯罪嫌疑人"],
        ["听取意见", "听取意见笔录", "全面听取、如实记录", "辩护人意见、被害人意见", "笔录存档", "扫描录入", "承办检察官、辩护人、被害人"],
        ["认罪认罚", "认罪认罚具结书", "自愿真实合法", "认罪内容、量刑建议、辩护人见证", "三方签字存档", "录入认罪认罚信息", "承办检察官、犯罪嫌疑人、辩护人"],
        ["退回补充侦查", "补充侦查提纲", "明确补查内容", "补查事项、理由、方法要求", "退回公安机关", "录入退查信息", "承办检察官"],
        ["调取证据", "调取证据材料通知书", "明确调取内容", "调取证据清单、期限", "送达相关机关", "录入调取信息", "承办检察官"],
    ]
    for i, row_data in enumerate(data2, 6):
        add_data_row(ws, i, row_data, styles)
    
    # 处理决定
    add_stage_header(ws, 11, "【处理决定文书】", 7, styles)
    
    data3 = [
        ["起诉", "起诉书", "事实清楚、证据确凿", "被告人信息、犯罪事实、法律适用、量刑建议", "公诉核心文书、送达法院", "录入起诉信息+自动生成", "承办检察官"],
        ["法定不起诉", "法定不起诉决定书", "符合不起诉条件", "不起诉理由、法律依据", "送达当事人", "录入不起诉信息", "承办检察官"],
        ["存疑不起诉", "存疑不起诉决定书", "证据不足", "不起诉理由、后续处理", "送达当事人", "录入不起诉信息", "承办检察官"],
        ["相对不起诉", "相对不起诉决定书", "犯罪情节轻微", "不起诉理由、训诫内容", "送达+存档", "录入不起诉信息", "承办检察官"],
    ]
    for i, row_data in enumerate(data3, 12):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    # 监督文书
    add_stage_header(ws, 16, "【监督类文书】", 7, styles)
    
    data4 = [
        ["检察建议", "检察建议书", "针对性强、说理充分", "建议内容、理由、法律依据", "送达被建议单位", "录入检察建议信息", "承办检察官"],
        ["纠正违法", "纠正违法通知书", "指出违法情形", "违法事实、法律依据、纠正要求", "送达违法机关", "录入纠正违法信息", "承办检察官"],
    ]
    for i, row_data in enumerate(data4, 17):
        add_data_row(ws, i, row_data, styles)
    
    return ws

# ============= Sheet 7: 审判阶段 =============
def create_trial_sheet(wb, styles):
    ws = wb.create_sheet("07_审判阶段文书")
    set_column_widths(ws, [14, 22, 30, 32, 18, 18, 15])
    
    add_title_row(ws, 1, "审判阶段(出席法庭) - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["庭前准备", "出庭支持公诉预案", "准备充分、预案完整", "讯问提纲、举证质证提纲、公诉意见要点", "内部准备文书", "录入预案信息", "承办检察官"],
        ["出席法庭", "公诉意见书", "论点清晰、说理充分", "法庭调查概述、证据罗列、法律适用、量刑建议", "法庭宣读+存档", "录入公诉意见", "公诉人"],
        ["量刑建议", "量刑建议书", "精准提出建议", "罪名、基准刑、量刑情节、建议刑期", "书面提出+法庭记录", "录入量刑建议", "公诉人"],
        ["一审抗诉", "抗诉书", "针对错误判决", "抗诉理由、法律依据、请求事项", "提交法院+上级院备案", "录入抗诉信息", "承办检察官"],
        ["二审出席", "二审出庭意见书", "支持或纠正", "一审认定、二审意见", "出庭发表意见存档", "录入出庭意见", "承办检察官"],
        ["非法证据排除", "非法证据排除调查意见", "客观公正", "调查过程、证据合法性认定", "调查报告存档", "录入调查结论", "承办检察官"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

# ============= Sheet 8: 执行与归档 =============
def create_execution_sheet(wb, styles):
    ws = wb.create_sheet("08_执行归档文书")
    set_column_widths(ws, [14, 20, 28, 30, 18, 18, 15])
    
    add_title_row(ws, 1, "判决执行与归档阶段 - 文书清单与规范", 7, styles)
    
    headers = ["案件流程", "需要文书", "文书填写要求", "文书内容要点", "文书管理方式", "录入系统方式", "涉及角色"]
    add_header_row(ws, 2, headers, styles)
    
    # 执行监督
    add_stage_header(ws, 3, "【判决执行监督】", 7, styles)
    
    data1 = [
        ["判决接收", "判决裁定接收登记表", "及时登记", "判决内容、收到时间、承办人", "登记存档", "录入判决信息", "案管部门"],
        ["执行监督", "刑事执行监督意见书", "依法监督", "监督事项、理由、建议", "送达执行机关", "录入监督信息", "承办检察官"],
        ["减刑假释监督", "减刑假释监督意见书", "严格审查", "服刑表现、减刑假释条件评估", "提交监狱管理部门", "录入监督意见", "承办检察官"],
        ["羁押必要性审查", "羁押必要性审查报告", "动态审查", "羁押必要性评估、建议", "审查报告存档", "录入审查结论", "承办检察官"],
    ]
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    # 归档
    add_stage_header(ws, 8, "【案件归档】", 7, styles)
    
    data2 = [
        ["卷宗整理", "卷宗封面", "规范装订", "案件名称、案号、页数、承办人", "纸质卷宗存档", "录入归档信息", "承办检察官"],
        ["目录编制", "卷宗目录", "与实际材料一致", "材料序号、名称、页码", "随卷存档", "录入目录信息", "承办检察官"],
        ["归档移交", "归档移交清单", "逐项核对", "案件信息、材料清单、移交人", "双方签字存档", "录入移交信息", "承办检察官、档案部门"],
    ]
    for i, row_data in enumerate(data2, 9):
        add_data_row(ws, i, row_data, styles)
    
    return ws

# ============= Sheet 9: 风险预警 =============
def create_warning_sheet(wb, styles):
    ws = wb.create_sheet("09_风险预警机制")
    set_column_widths(ws, [18, 28, 28, 20])
    
    add_title_row(ws, 1, "案件流程风险预警机制", 4, styles)
    
    # 流程监控预警
    add_stage_header(ws, 2, "【流程监控预警】", 4, styles)
    
    headers = ["预警类型", "触发条件", "预警方式", "涉及角色"]
    add_header_row(ws, 3, headers, styles)
    
    data1 = [
        ["临期提醒", "距期限3-5天", "系统自动提醒", "承办检察官"],
        ["到期告警", "距期限1-2天", "推送承办检察官", "承办检察官、部门负责人"],
        ["超期监控", "已超期", "自动记录、启动督查", "案管部门"],
        ["程序违规预警", "发现程序性问题", "发送监控通知书", "承办检察官、案管部门"],
        ["文书异常预警", "文书与案卡不一致", "系统提示核实", "承办检察官"],
    ]
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles, styles['warning_fill'])
    
    # 质量问题预警
    add_stage_header(ws, 9, "【质量问题预警】", 4, styles)
    
    headers2 = ["预警类型", "触发条件", "预警方式", "涉及角色"]
    add_header_row(ws, 10, headers2, styles)
    
    data2 = [
        ["证据链断裂", "证据不充分或矛盾", "标记提示", "承办检察官"],
        ["超期羁押风险", "羁押期限临近", "预警提示", "承办检察官"],
        ["追诉时效预警", "追诉时效临近", "提醒处理", "承办检察官"],
        ["文书瑕疵预警", "文书格式/内容问题", "退回修改提示", "承办检察官"],
        ["认罪认罚风险", "认罪认罚程序异常", "提示核实", "承办检察官"],
    ]
    for i, row_data in enumerate(data2, 11):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

# ============= Sheet 10: 设计建议 =============
def create_design_sheet(wb, styles):
    ws = wb.create_sheet("10_设计建议")
    set_column_widths(ws, [12, 30, 35, 20])
    
    add_title_row(ws, 1, "政府端案件流程设计建议", 4, styles)
    
    headers = ["优先级", "功能模块", "建议内容", "预期效果"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["P0", "智能预警模块", "实现临期提醒、到期告警、超期监控", "解决预警滞后问题"],
        ["P0", "文书解析自动填录", "引入OCR+NLP技术，实现无感采集", "解决文书录入繁琐问题"],
        ["P1", "流程节点实时监控", "穿透到办案行为层面的深度监控", "解决监控浅表化问题"],
        ["P1", "数据中心建设", "打通数据壁垒，实现数据共享", "解决数据孤岛问题"],
        ["P2", "协同工作台", "跨部门任务派发、进度跟踪、在线会商", "提升管理效率"],
        ["P2", "智能评查功能", "自动评查程序性问题、轻刑案件", "提升评查效率"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if row_data[0] == "P0":
            fill = styles['warning_fill']
        elif row_data[0] == "P1":
            fill = styles['info_fill']
        else:
            fill = styles['stage_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    # 差距分析
    ws.merge_cells(start_row=10, start_column=1, end_row=10, end_column=4)
    cell = ws.cell(row=10, column=1, value="现有系统与需求差距分析")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    
    headers2 = ["功能需求", "现状", "差距", "改进建议"]
    add_header_row(ws, 11, headers2, styles)
    
    gap_data = [
        ["实时预警", "风险标签+天数显示", "缺乏主动预警推送", "增加智能预警模块"],
        ["文书录入", "手动录入为主", "缺乏自动解析", "引入文书解析技术"],
        ["流程监控", "阶段状态展示", "缺乏深度监控", "增加质量评查功能"],
        ["数据采集", "人工填录为主", "缺乏无感采集", "文书解析自动填录"],
        ["协同管理", "单一用户操作", "缺乏多部门协同", "增加协同工作台"],
        ["知识库", "静态文书展示", "缺乏智能检索", "接入类案推送功能"],
    ]
    
    for i, row_data in enumerate(gap_data, 12):
        add_data_row(ws, i, row_data, styles)
    
    return ws

# ============= Sheet 11: 录入规范 =============
def create_entry_sheet(wb, styles):
    ws = wb.create_sheet("11_录入规范")
    set_column_widths(ws, [18, 40, 35])
    
    add_title_row(ws, 1, "案卡填录与系统录入规范", 3, styles)
    
    # 填录要求
    add_stage_header(ws, 2, "【案卡填录要求】", 3, styles)
    
    headers = ["要求类型", "具体内容", "说明"]
    add_header_row(ws, 3, headers, styles)
    
    data1 = [
        ["责任主体", "承办检察官为案卡填录第一责任人", "谁办案谁负责"],
        ["数据一致性", "案卡数据必须与办案实际、电子卷宗、法律文书内容一致", "三统一原则"],
        ["必填校验", "必填项目未填录时系统自动拦截，禁止保存", "前端控制"],
        ["逻辑校验", "案卡填录与文书内容存在逻辑矛盾时，系统自动提醒核实", "智能校验"],
        ["审核机制", "三道审核关：办案人员自审、部门负责人审核、案管部门审核", "层层把关"],
    ]
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    # 智能辅助
    add_stage_header(ws, 9, "【智能辅助功能】", 3, styles)
    
    headers2 = ["功能", "说明", "应用效果"]
    add_header_row(ws, 10, headers2, styles)
    
    data2 = [
        ["一键选是/否", "快速填录标准化选项", "提高填录效率"],
        ["文书信息自动回填", "从文书中自动提取信息填入案卡", "减少重复录入"],
        ["逻辑校验", "自动检查数据逻辑关系", "保证数据准确性"],
        ["文书案卡关联", "文书与案卡对应逻辑，自动校验一致性", "防止信息不一致"],
        ["多界面并行", "支持文书与案卡多界面比对填录", "方便操作"],
    ]
    for i, row_data in enumerate(data2, 11):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def generate_report():
    print("Generating Beijing Prosecutor Case Process and Document Report...")
    
    wb = openpyxl.Workbook()
    wb.remove(wb.active)
    
    styles = create_styles()
    
    print("  - Creating Overview...")
    create_overview_sheet(wb, styles)
    
    print("  - Creating Accept Stage...")
    create_accept_sheet(wb, styles)
    
    print("  - Creating Filing Stage...")
    create_filing_sheet(wb, styles)
    
    print("  - Creating Investigation Stage...")
    create_investigation_sheet(wb, styles)
    
    print("  - Creating Arrest Review Stage...")
    create_arrest_review_sheet(wb, styles)
    
    print("  - Creating Prosecution Stage...")
    create_prosecution_sheet(wb, styles)
    
    print("  - Creating Trial Stage...")
    create_trial_sheet(wb, styles)
    
    print("  - Creating Execution Stage...")
    create_execution_sheet(wb, styles)
    
    print("  - Creating Warning Mechanism...")
    create_warning_sheet(wb, styles)
    
    print("  - Creating Design Recommendations...")
    create_design_sheet(wb, styles)
    
    print("  - Creating Entry Standards...")
    create_entry_sheet(wb, styles)
    
    output_path = os.path.join(OUTPUT_DIR, "北京检察院案件流程文书规范详细报告.xlsx")
    wb.save(output_path)
    print(f"\nReport generated: {output_path}")
    
    return output_path

if __name__ == "__main__":
    generate_report()
