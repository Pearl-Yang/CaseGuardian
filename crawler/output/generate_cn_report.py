# -*- coding: utf-8 -*-
"""
Beijing Prosecutor Case Full Process Management Research Report
Excel Generator - Chinese Version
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
        'normal_font': Font(name='Microsoft YaHei', size=10),
        'title_fill': PatternFill(start_color='4472C4', end_color='4472C4', fill_type='solid'),
        'header_fill': PatternFill(start_color='5B9BD5', end_color='5B9BD5', fill_type='solid'),
        'subheader_fill': PatternFill(start_color='D6DCE4', end_color='D6DCE4', fill_type='solid'),
        'warning_fill': PatternFill(start_color='FFC7CE', end_color='FFC7CE', fill_type='solid'),
        'success_fill': PatternFill(start_color='C6EFCE', end_color='C6EFCE', fill_type='solid'),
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

def add_title_row(ws, row, title, col_end, styles):
    ws.merge_cells(start_row=row, start_column=1, end_row=row, end_column=col_end)
    cell = ws.cell(row=row, column=1, value=title)
    cell.font = styles['title_font']
    cell.fill = styles['title_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    ws.row_dimensions[row].height = 30

def add_header_row(ws, row, headers, styles):
    for col, header in enumerate(headers, 1):
        cell = ws.cell(row=row, column=col, value=header)
        cell.font = styles['header_font']
        cell.fill = styles['header_fill']
        cell.alignment = styles['center_align']
        cell.border = styles['thin_border']
    ws.row_dimensions[row].height = 25

def add_data_row(ws, row, data, styles, row_fill=None):
    for col, value in enumerate(data, 1):
        cell = ws.cell(row=row, column=col, value=value)
        cell.font = styles['normal_font']
        cell.alignment = styles['left_align']
        cell.border = styles['thin_border']
        if row_fill:
            cell.fill = row_fill
    ws.row_dimensions[row].height = 20

def create_problem_summary_sheet(wb, styles):
    ws = wb.create_sheet("问题总览表")
    set_column_widths(ws, [15, 20, 50])
    
    add_title_row(ws, 1, "北京检察院案件全流程管理存在的主要问题", 3, styles)
    
    headers = ["优先级", "问题类别", "问题描述"]
    add_header_row(ws, 2, headers, styles)
    
    # P1 高优先级问题
    ws.merge_cells(start_row=3, start_column=1, end_row=3, end_column=3)
    cell = ws.cell(row=3, column=1, value="P1 - 高优先级问题")
    cell.font = styles['subheader_font']
    cell.fill = styles['warning_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    
    data_p1 = [
        ["P1", "节点预警滞后", "现有管理中存在流程监控节点响应不及时，缺乏实时性预警机制，问题发现滞后，难以做到治未病"],
        ["P1", "数据孤岛效应", "内部各业务条线数据壁垒未完全打通，缺乏跨部门、跨层级的数据共享机制，外部关联数据接入不足"],
    ]
    for i, row_data in enumerate(data_p1, 4):
        add_data_row(ws, i, row_data, styles, styles['warning_fill'])
    
    # P2 中优先级问题
    ws.merge_cells(start_row=6, start_column=1, end_row=6, end_column=3)
    cell = ws.cell(row=6, column=1, value="P2 - 中优先级问题")
    cell.font = styles['subheader_font']
    cell.fill = styles['info_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    
    data_p2 = [
        ["P2", "管理效率不足", "人工管理效率较低，流程冗长，案管部门与办案部门协同不畅"],
        ["P2", "监控浅表化", "传统流程监控停留在系统操作层面，未能穿透至办案行为本身，难以发现深层次的质量瑕疵"],
        ["P2", "数据填录不规范", "业务数据填录标准不统一，存在理解偏差、点选耗时问题"],
        ["P2", "评查效率低下", "人工评查覆盖面窄、标准不统一，难以适应每案必检要求"],
    ]
    for i, row_data in enumerate(data_p2, 7):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

def create_warning_system_sheet(wb, styles):
    ws = wb.create_sheet("预警机制表")
    set_column_widths(ws, [20, 25, 35, 35])
    
    add_title_row(ws, 1, "北京检察院风险预警机制分析", 4, styles)
    
    # 一体化监管体系
    ws.merge_cells(start_row=3, start_column=1, end_row=3, end_column=4)
    cell = ws.cell(row=3, column=1, value="一体化监管体系")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    
    headers1 = ["预警类型", "触发条件", "响应机制", "应用效果"]
    add_header_row(ws, 4, headers1, styles)
    
    data1 = [
        ["提醒", "距期限3-5天", "系统自动提醒", "提前告知，提前处理"],
        ["告警", "距期限1-2天", "推送承办检察官", "催促处理，防止超期"],
        ["监控", "已超期", "自动记录，启动督查", "追责整改，防止累积"],
    ]
    for i, row_data in enumerate(data1, 5):
        add_data_row(ws, i, row_data, styles)
    
    # 三维度风险防控
    ws.merge_cells(start_row=9, start_column=1, end_row=9, end_column=4)
    cell = ws.cell(row=9, column=1, value="三维度风险防控")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    
    headers2 = ["维度", "监测内容", "实现方式", "目标效果"]
    add_header_row(ws, 10, headers2, styles)
    
    data2 = [
        ["微观", "办案时长、流程节点", "个案监控，系统巡查", "及时发现个案问题"],
        ["中观", "类案治理效果", "类案数据分析，横向对比", "发现类案共性问题"],
        ["宏观", "社会治理问题", "趋势分析，预警发布", "服务社会治理大局"],
    ]
    for i, row_data in enumerate(data2, 11):
        add_data_row(ws, i, row_data, styles, styles['info_fill'])
    
    return ws

def create_design_recommendations_sheet(wb, styles):
    ws = wb.create_sheet("设计建议表")
    set_column_widths(ws, [15, 30, 40, 30])
    
    add_title_row(ws, 1, "青朗法治平台政府端设计建议", 4, styles)
    
    headers = ["优先级", "功能模块", "建议内容", "预期效果"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["P0", "智能预警模块", "增加主动预警推送功能，实现临期提醒、到期告警、超期监控", "解决预警滞后问题"],
        ["P0", "文书解析技术", "引入文书驱动数据采集，实现业务数据无感采集", "解决数据填录问题"],
        ["P1", "质量评查功能", "增加案件质量评查功能，支持程序性问题自动评查", "解决监控浅表化问题"],
        ["P1", "数据中心建设", "建立统一数据中心，打通数据壁垒，实现数据共享", "解决数据孤岛问题"],
        ["P2", "协同工作台", "增加跨部门协同模块，支持任务派发、进度跟踪", "提升管理效率"],
        ["P2", "类案推送功能", "接入类案推送功能，丰富知识库，支持智能检索", "提升办案辅助能力"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if row_data[0] == "P0":
            fill = styles['warning_fill']
        elif row_data[0] == "P1":
            fill = styles['info_fill']
        else:
            fill = styles['success_fill']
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
        ["实时预警", "风险标签 + 天数显示", "缺乏主动预警推送", "增加智能预警模块"],
        ["流程监控", "阶段状态展示", "缺乏深度监控分析", "增加质量评查功能"],
        ["数据采集", "人工填录为主", "缺乏无感采集", "引入文书解析技术"],
        ["协同管理", "单一用户操作", "缺乏多部门协同", "增加协同工作台"],
        ["知识库", "静态文书展示", "缺乏智能检索", "接入类案推送功能"],
    ]
    
    for i, row_data in enumerate(gap_data, 12):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def create_case_flow_sheet(wb, styles):
    ws = wb.create_sheet("案件流程问题表")
    set_column_widths(ws, [25, 40, 40])
    
    add_title_row(ws, 1, "政府端案件流程设计涉及的问题", 3, styles)
    
    headers = ["问题领域", "现状问题", "改进方向"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["流程节点管理", "节点预警滞后，响应不及时", "建立智能预警机制，实现主动推送"],
        ["时限管理", "缺乏实时监控，存在超期风险", "实现临期提醒、到期告警、超期监控"],
        ["数据采集", "人工填录为主，效率低、易出错", "引入文书解析技术，实现无感采集"],
        ["质量评查", "人工评查效率低，覆盖面窄", "增加智能评查功能，支持自动评查"],
        ["协同管理", "部门间协同不畅，信息不通", "建立协同工作台，打破数据壁垒"],
        ["风险预警", "预警机制不完善，缺乏深度分析", "建立三维度风险防控体系"],
        ["知识支持", "缺乏类案推送，辅助决策不足", "接入类案推送功能，丰富知识库"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def create_reference_sheet(wb, styles):
    ws = wb.create_sheet("参考来源")
    set_column_widths(ws, [8, 40, 50])
    
    add_title_row(ws, 1, "调研参考来源", 3, styles)
    
    headers = ["序号", "来源", "链接"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["1", "最高人民检察院官网", "https://www.spp.gov.cn/"],
        ["2", "北京市人民检察院官网", "https://www.bjjc.gov.cn/"],
        ["3", "一体抓实三个管理高质效办好每一个案件", "https://www.spp.gov.cn/spp/llyj/202603/t20260330_725034.shtml"],
        ["4", "建立健全案管部门与办案部门协同管理机制", "https://www.spp.gov.cn/spp/llyj/202511/t20251110_710632.shtml"],
        ["5", "检察业务数据的功能定位与价值实现", "https://www.spp.gov.cn/spp/llyj/202511/t20251117_711372.shtml"],
        ["6", "法治信息化工程建设成果", "https://www.bjjc.gov.cn/c/bjoweb/rdxw/85094.jhtml"],
        ["7", "科技治未病数智解纠纷", "https://www.bj148.org/zz1/kjca1/202512/t20251223_1678169.html"],
        ["8", "检察日报", "http://newspaper.jcrb.com/"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def generate_report():
    print("Generating Beijing Prosecutor Case Management Research Report...")
    
    wb = openpyxl.Workbook()
    wb.remove(wb.active)
    
    styles = create_styles()
    
    print("  - Creating Problem Summary...")
    create_problem_summary_sheet(wb, styles)
    
    print("  - Creating Warning System...")
    create_warning_system_sheet(wb, styles)
    
    print("  - Creating Design Recommendations...")
    create_design_recommendations_sheet(wb, styles)
    
    print("  - Creating Case Flow Problems...")
    create_case_flow_sheet(wb, styles)
    
    print("  - Creating References...")
    create_reference_sheet(wb, styles)
    
    output_path = os.path.join(OUTPUT_DIR, "北京检察院案件全流程管理与风险预警调研报告.xlsx")
    wb.save(output_path)
    print(f"\nReport generated: {output_path}")
    
    return output_path

if __name__ == "__main__":
    generate_report()
