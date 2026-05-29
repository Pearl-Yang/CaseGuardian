# -*- coding: utf-8 -*-
"""
北京检察院案件全流程管理调研报告Excel生成器
生成多Sheet的Excel报告
"""

import openpyxl
from openpyxl.styles import Font, Alignment, PatternFill, Border, Side
from openpyxl.utils import get_column_letter
from datetime import datetime
import os

# 设置工作目录
OUTPUT_DIR = r"d:\ProjectSpace\LawyerAssistant\crawler\output"

def create_styles():
    """创建样式"""
    styles = {
        'title_font': Font(name='微软雅黑', size=14, bold=True, color='FFFFFF'),
        'header_font': Font(name='微软雅黑', size=11, bold=True, color='FFFFFF'),
        'subheader_font': Font(name='微软雅黑', size=10, bold=True),
        'normal_font': Font(name='微软雅黑', size=10),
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
    """设置列宽"""
    for i, width in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(i)].width = width

def add_title_row(ws, row, title, col_end, styles):
    """添加标题行"""
    ws.merge_cells(start_row=row, start_column=1, end_row=row, end_column=col_end)
    cell = ws.cell(row=row, column=1, value=title)
    cell.font = styles['title_font']
    cell.fill = styles['title_fill']
    cell.alignment = styles['center_align']
    cell.border = styles['thin_border']
    ws.row_dimensions[row].height = 30

def add_header_row(ws, row, headers, styles):
    """添加表头行"""
    for col, header in enumerate(headers, 1):
        cell = ws.cell(row=row, column=col, value=header)
        cell.font = styles['header_font']
        cell.fill = styles['header_fill']
        cell.alignment = styles['center_align']
        cell.border = styles['thin_border']
    ws.row_dimensions[row].height = 25

def add_data_row(ws, row, data, styles, row_fill=None):
    """添加数据行"""
    for col, value in enumerate(data, 1):
        cell = ws.cell(row=row, column=col, value=value)
        cell.font = styles['normal_font']
        cell.alignment = styles['left_align']
        cell.border = styles['thin_border']
        if row_fill:
            cell.fill = row_fill
    ws.row_dimensions[row].height = 20

def create_overview_sheet(wb, styles):
    """创建概览表"""
    ws = wb.create_sheet("调研概览")
    set_column_widths(ws, [15, 25, 60])
    
    add_title_row(ws, 1, "北京检察院案件全流程管理与风险预警调研概览", 3, styles)
    
    headers = ["类别", "项目", "内容"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["调研信息", "调研日期", "2026年4月22日"],
        ["", "调研来源", "最高人民检察院官网、北京市人民检察院官网、检察日报"],
        ["", "调研目的", "了解北京检察院案件全流程管理现状、存在问题，为政府端设计提供参考"],
        ["", "报告格式", "Markdown + Excel多Sheet报告"],
        ["管理体系", "核心框架", "三个管理：检察业务管理、案件管理、质量管理"],
        ["", "管理理念转变", "从"数据考核"向"高质效办案"转变"],
        ["", "管理体系升级", "从集中管理向"大管理"格局演进"],
        ["数智化", "模型矩阵", "3+N数智检察模型（枫控智检、索迹智见、法脉智鉴）"],
        ["", "监管体系", "临期提醒、到期告警、超期自动监控"],
        ["", "数据采集", "文书驱动，实现业务数据"无感采集""],
        ["风险预警", "预警机制", "类案信息公开成为"风险预警器""],
        ["", "防控维度", "微观（个案）、中观（类案）、宏观（社会治理）"],
        ["", "预警方式", "系统巡查、横向对比、纵向趋势分析"],
        ["存在问题", "主要问题数", "6大类问题"],
        ["", "高优先级问题", "节点预警滞后、数据孤岛效应"],
        ["", "中优先级问题", "管理效率不足、监控浅表化、数据填录不规范、评查效率低下"],
        ["改进建议", "P0级建议", "增加智能预警模块、引入文书解析技术"],
        ["", "P1级建议", "增加质量评查功能、建立数据中心"],
        ["", "P2级建议", "增加协同工作台、接入类案推送功能"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if row_data[0] in ["管理体系", "数智化", "风险预警", "存在问题", "改进建议"]:
            fill = styles['subheader_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_current_status_sheet(wb, styles):
    """创建现状分析表"""
    ws = wb.create_sheet("管理现状分析")
    set_column_widths(ws, [20, 15, 30, 45])
    
    add_title_row(ws, 1, "北京检察院案件全流程管理现状分析", 4, styles)
    
    headers = ["管理维度", "转变类型", "具体表现", "说明"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["管理理念", "从"数据考核"向"高质效办案"转变", "取消不必要考核，落实"一取消三不再"", "2024年起实施重大改革"],
        ["管理方式", "从"数据管理"向"三个管理"升级", "检察业务管理、案件管理、质量管理一体化", "构建检察"大管理"格局"],
        ["管理体系", "从集中管理向"大管理"演进", "案管部门与办案部门协同管理", "目标同向、责任共担"],
        ["数智化", "智能化辅助工具", "类案推送、量刑建议参考、文书瑕疵自动校对", "深度应用人工智能"],
        ["数智化", "一体化监管体系", "临期提醒、到期告警、超期自动监控", "依托人工智能技术"],
        ["数智化", "数据智能采集", "文书驱动，实现业务数据"无感采集"", "最大限度减少人工填录"],
        ["评查机制", "四级检查模式", "办案检察官自查—AB角互查—部门负责人核查—检委会审查", "确保问题在"出厂"前解决"],
        ["评查机制", "智能评查", "程序性问题自动评查、轻刑案件自动评查", "适应"每案必检"要求"],
        ["评查机制", "重点+专项评查", "无罪判决、撤回起诉、捕后不诉等案件重点评查", "破解同级监督难题"],
        ["预警机制", "类案信息公开", "定期发布典型案例，作为"风险预警器"", "社会层面风险预警"],
        ["预警机制", "系统巡查", "识别异常数据，建立流程监控日志", "内部风险防控"],
        ["预警机制", "三维度防控", "微观（办案时长）、中观（类案）、宏观（社会治理）", "全面风险防控体系"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if "数智化" in row_data[0] or "评查机制" in row_data[0]:
            fill = styles['info_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_problem_sheet(wb, styles):
    """创建问题分析表"""
    ws = wb.create_sheet("存在问题分析")
    set_column_widths(ws, [20, 15, 35, 45, 15])
    
    add_title_row(ws, 1, "北京检察院案件全流程管理存在的主要问题", 5, styles)
    
    headers = ["问题类别", "影响程度", "问题描述", "原因分析", "优先级"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["节点预警滞后", "高", "现有管理中存在流程监控节点响应不及时，缺乏实时性预警机制", "系统预警规则设置不够精细，预警信息推送渠道不够畅通", "P1"],
        ["数据孤岛效应", "高", "内部各业务条线数据壁垒未完全打通，缺乏跨部门数据共享机制", "系统建设条块分割，数据标准不统一，缺乏统一数据中心", "P1"],
        ["管理效率不足", "中", "人工管理效率较低，流程冗长，案管部门与办案部门协同不畅", "管理手段单一，缺乏智能化辅助工具，权责边界不清", "P2"],
        ["监控浅表化", "中", "传统流程监控停留在系统操作层面，未能穿透至办案行为本身", "监控系统与办案系统脱节，缺乏案件质量深度分析能力", "P2"],
        ["数据填录不规范", "中", "业务数据填录标准不统一，存在理解偏差、点选耗时问题", "填录规则复杂，缺乏自动填录机制，填录质量监督不足", "P2"],
        ["评查效率低下", "中", "人工评查覆盖面窄、标准不统一，难以适应"每案必检"要求", "评查工具落后，评查人员固定，缺乏智能辅助", "P2"],
    ]
    
    for i, row_data in enumerate(data, 3):
        if row_data[1] == "高":
            fill = styles['warning_fill']
        elif row_data[1] == "中":
            fill = styles['info_fill']
        else:
            fill = None
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_warning_sheet(wb, styles):
    """创建风险预警分析表"""
    ws = wb.create_sheet("风险预警机制")
    set_column_widths(ws, [20, 30, 35, 30])
    
    add_title_row(ws, 1, "北京检察院风险预警机制分析", 4, styles)
    
    headers = ["预警类型", "触发条件", "响应机制", "应用场景"]
    add_header_row(ws, 2, headers, styles)
    
    # 子标题
    ws.merge_cells(start_row=3, start_column=1, end_row=3, end_column=4)
    cell = ws.cell(row=3, column=1, value="一体化监管体系")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    data1 = [
        ["提醒", "距期限3-5天", "系统自动提醒", "提前告知，提前处理"],
        ["告警", "距期限1-2天", "推送承办检察官", "催促处理，防止超期"],
        ["监控", "已超期", "自动记录，启动督查", "追责整改，防止累积"],
    ]
    
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles)
    
    # 子标题2
    ws.merge_cells(start_row=7, start_column=1, end_row=7, end_column=4)
    cell = ws.cell(row=7, column=1, value="三维度风险防控")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers2 = ["维度", "监测内容", "实现方式", "目标效果"]
    add_header_row(ws, 8, headers2, styles)
    
    data2 = [
        ["微观", "办案时长、流程节点", "个案监控，系统巡查", "及时发现个案问题"],
        ["中观", "类案治理效果", "类案数据分析，横向对比", "发现类案共性问题"],
        ["宏观", "社会治理问题", "趋势分析，预警发布", "服务社会治理大局"],
    ]
    
    for i, row_data in enumerate(data2, 9):
        fill = styles['info_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    # 子标题3
    ws.merge_cells(start_row=12, start_column=1, end_row=12, end_column=4)
    cell = ws.cell(row=12, column=1, value="类案信息公开作为"风险预警器"")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers3 = ["功能", "实现方式", "作用", "效果"]
    add_header_row(ws, 13, headers3, styles)
    
    data3 = [
        ["类案信息公开", "定期发布典型案例", "社会层面风险预警", "提高公众法律意识"],
        ["案例检索", "大数据分析模型", "辅助办案决策", "提升办案质量"],
        ["趋势预警", "横向+纵向分析", "执法风险预警", "提前预防问题"],
    ]
    
    for i, row_data in enumerate(data3, 14):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def create_design_sheet(wb, styles):
    """创建设计建议表"""
    ws = wb.create_sheet("政府端设计建议")
    set_column_widths(ws, [15, 35, 35, 20])
    
    add_title_row(ws, 1, "青朗法治平台政府端案件流程设计建议", 4, styles)
    
    headers = ["优先级", "功能模块", "建议内容", "预期效果"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["P0", "智能预警模块", "增加主动预警推送功能，实现临期提醒、到期告警、超期监控", "解决预警滞后问题，提高案件处理及时性"],
        ["P0", "文书解析技术", "引入文书驱动数据采集，实现业务数据"无感采集"", "解决数据填录问题，减少人工填录负担"],
        ["P1", "质量评查功能", "增加案件质量评查功能，支持程序性问题自动评查", "解决监控浅表化问题，提升案件质量"],
        ["P1", "数据中心建设", "建立统一数据中心，打通数据壁垒，实现数据共享", "解决数据孤岛问题，提升数据价值"],
        ["P2", "协同工作台", "增加跨部门协同模块，支持任务派发、进度跟踪、在线会商", "提升管理效率，打破时空限制"],
        ["P2", "类案推送功能", "接入类案推送功能，丰富知识库，支持智能检索", "提升办案辅助能力，传承办案经验"],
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
    
    # 设计差距分析
    ws.merge_cells(start_row=10, start_column=1, end_row=10, end_column=4)
    cell = ws.cell(row=10, column=1, value="现有系统设计差距分析")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers2 = ["功能需求", "现状", "差距", "建议改进"]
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

def create_reference_sheet(wb, styles):
    """创建参考来源表"""
    ws = wb.create_sheet("参考来源")
    set_column_widths(ws, [10, 40, 50])
    
    add_title_row(ws, 1, "调研参考来源汇总", 3, styles)
    
    headers = ["序号", "来源", "链接/说明"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["1", "最高人民检察院官网", "https://www.spp.gov.cn/"],
        ["2", "北京市人民检察院官网", "https://www.bjjc.gov.cn/"],
        ["3", "一体抓实"三个管理"高质效办好每一个案件", "https://www.spp.gov.cn/spp/llyj/202603/t20260330_725034.shtml"],
        ["4", "建立健全案管部门与办案部门协同管理机制", "https://www.spp.gov.cn/spp/llyj/202511/t20251110_710632.shtml"],
        ["5", "检察业务数据的功能定位与价值实现", "https://www.spp.gov.cn/spp/llyj/202511/t20251117_711372.shtml"],
        ["6", "法治信息化工程建设成果", "https://www.bjjc.gov.cn/c/bjoweb/rdxw/85094.jhtml"],
        ["7", "科技"治未病" "数智"解纠纷", "https://www.bj148.org/zz1/kjca1/202512/t20251223_1678169.html"],
        ["8", "检察日报", "http://newspaper.jcrb.com/"],
        ["9", "最高检工作报告（摘要）", "https://www.moj.gov.cn/pub/sfbgw/zwgkztzl/2026nianzhuanti/2026qglh0206/"],
        ["10", "青朗法治法治建设专项赛项目需求榜单", "北京师范大学2026年法治专项赛"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def generate_excel_report():
    """生成Excel调研报告"""
    print("开始生成北京检察院案件全流程管理调研报告Excel...")
    
    # 创建工作簿
    wb = openpyxl.Workbook()
    wb.remove(wb.active)  # 删除默认sheet
    
    # 创建样式
    styles = create_styles()
    
    # 创建各Sheet
    print("  - 创建调研概览表...")
    create_overview_sheet(wb, styles)
    
    print("  - 创建管理现状分析表...")
    create_current_status_sheet(wb, styles)
    
    print("  - 创建存在问题分析表...")
    create_problem_sheet(wb, styles)
    
    print("  - 创建风险预警机制表...")
    create_warning_sheet(wb, styles)
    
    print("  - 创建设计建议表...")
    create_design_sheet(wb, styles)
    
    print("  - 创建参考来源表...")
    create_reference_sheet(wb, styles)
    
    # 保存文件
    output_path = os.path.join(OUTPUT_DIR, "北京检察院案件全流程管理与风险预警调研报告.xlsx")
    wb.save(output_path)
    print(f"\n报告已生成: {output_path}")
    
    return output_path

if __name__ == "__main__":
    generate_excel_report()
