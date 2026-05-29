# -*- coding: utf-8 -*-
"""
Beijing Prosecutor Case Full Process Management Research Report Excel Generator
Generate multi-sheet Excel report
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

def create_overview_sheet(wb, styles):
    ws = wb.create_sheet("Research Overview")
    set_column_widths(ws, [15, 25, 60])
    
    add_title_row(ws, 1, "Beijing Prosecutor Case Full Process Management Research Overview", 3, styles)
    
    headers = ["Category", "Item", "Content"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["Research Info", "Date", "2026-04-22"],
        ["", "Sources", "SPP Official Website, Beijing Prosecutor Website, Procuratorial Daily"],
        ["", "Purpose", "Understand Beijing prosecutor case management status, identify problems, provide reference for government-side design"],
        ["", "Report Format", "Markdown + Excel multi-sheet report"],
        ["Management", "Core Framework", "Three Managements: Business Management, Case Management, Quality Management"],
        ["", "Philosophy Change", "From data assessment to high-quality case handling"],
        ["", "System Upgrade", "From centralized management to big management pattern"],
        ["Digitalization", "Model Matrix", "3+N Digital Prosecution Models (Maple Control, Trace Insight, Legal Pulse)"],
        ["", "Supervision System", "Near-term reminder, due alarm, automatic overtime monitoring"],
        ["", "Data Collection", "Document-driven, enabling seamless data collection"],
        ["Risk Warning", "Warning Mechanism", "Case information disclosure as risk early warning"],
        ["", "Control Dimensions", "Micro (case), Meso (case type), Macro (social governance)"],
        ["", "Warning Methods", "System inspection, horizontal comparison, vertical trend analysis"],
        ["Problems", "Main Problems", "6 major categories"],
        ["", "High Priority", "Node warning delay, data silo effect"],
        ["", "Medium Priority", "Management efficiency, superficial monitoring, irregular data entry, low review efficiency"],
        ["Recommendations", "P0 Level", "Add intelligent warning module, introduce document parsing"],
        ["", "P1 Level", "Add quality review function, build data center"],
        ["", "P2 Level", "Add collaboration platform, integrate case push function"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if row_data[0] in ["Management", "Digitalization", "Risk Warning", "Problems", "Recommendations"]:
            fill = styles['subheader_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_current_status_sheet(wb, styles):
    ws = wb.create_sheet("Management Status")
    set_column_widths(ws, [20, 15, 30, 45])
    
    add_title_row(ws, 1, "Beijing Prosecutor Case Full Process Management Status Analysis", 4, styles)
    
    headers = ["Management Dimension", "Change Type", "Specific Performance", "Description"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["Management Philosophy", "From data assessment to high-quality case handling", "Cancel unnecessary assessments, implement reforms", "Major reforms since 2024"],
        ["Management Method", "From data management to three management upgrade", "Integrated business, case, and quality management", "Build procuratorial big management pattern"],
        ["Management System", "From centralized to big management evolution", "Coordinated management between case and handling departments", "Same direction, shared responsibility"],
        ["Digitalization", "Intelligent assistance tools", "Similar case push, sentencing reference, document defect auto-check", "Deep AI application"],
        ["Digitalization", "Integrated supervision system", "Near-term reminder, due alarm, automatic overtime monitoring", "Based on AI technology"],
        ["Digitalization", "Smart data collection", "Document-driven seamless data collection", "Minimize manual data entry"],
        ["Review Mechanism", "Four-level inspection model", "Self-check, AB mutual check, department head review, committee review", "Ensure problem resolution before delivery"],
        ["Review Mechanism", "Smart review", "Automatic review of procedural issues, minor cases", "Meet every case must be inspected requirement"],
        ["Review Mechanism", "Key + special review", "Key review of acquittal, withdrawal, arrest without prosecution", "Solve same-level supervision challenges"],
        ["Warning Mechanism", "Case disclosure", "Regular typical case release as risk warning", "Social-level risk warning"],
        ["Warning Mechanism", "System inspection", "Identify abnormal data, establish process logs", "Internal risk prevention"],
        ["Warning Mechanism", "Three-dimensional prevention", "Micro (case duration), Meso (case type), Macro (social governance)", "Comprehensive risk prevention system"],
    ]
    
    for i, row_data in enumerate(data, 3):
        fill = None
        if "Digitalization" in row_data[0] or "Review" in row_data[0]:
            fill = styles['info_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_problem_sheet(wb, styles):
    ws = wb.create_sheet("Problem Analysis")
    set_column_widths(ws, [20, 15, 35, 45, 15])
    
    add_title_row(ws, 1, "Main Problems in Beijing Prosecutor Case Full Process Management", 5, styles)
    
    headers = ["Problem Category", "Impact Level", "Problem Description", "Root Cause Analysis", "Priority"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["Node Warning Delay", "High", "Process monitoring nodes respond untimely, lack real-time warning mechanism", "Warning rules not refined enough, push channels not smooth", "P1"],
        ["Data Silo Effect", "High", "Business line data barriers not fully broken, lack cross-department sharing", "System construction fragmented, data standards not unified", "P1"],
        ["Low Management Efficiency", "Medium", "Manual management inefficient, process lengthy, poor coordination", "Single management means, lack intelligent tools, unclear responsibilities", "P2"],
        ["Superficial Monitoring", "Medium", "Traditional monitoring stays at system operation level, not to handling behavior", "System disconnected from case handling, lack deep analysis", "P2"],
        ["Irregular Data Entry", "Medium", "Data entry standards not unified, understanding deviation, time-consuming", "Entry rules complex, lack auto-entry mechanism", "P2"],
        ["Low Review Efficiency", "Medium", "Manual review coverage narrow, standards inconsistent, hard to meet requirements", "Review tools lagging, fixed personnel, lack intelligent assistance", "P2"],
    ]
    
    for i, row_data in enumerate(data, 3):
        if row_data[1] == "High":
            fill = styles['warning_fill']
        elif row_data[1] == "Medium":
            fill = styles['info_fill']
        else:
            fill = None
        add_data_row(ws, i, row_data, styles, fill)
    
    return ws

def create_warning_sheet(wb, styles):
    ws = wb.create_sheet("Risk Warning Mechanism")
    set_column_widths(ws, [20, 30, 35, 30])
    
    add_title_row(ws, 1, "Beijing Prosecutor Risk Warning Mechanism Analysis", 4, styles)
    
    headers = ["Warning Type", "Trigger Condition", "Response Mechanism", "Application Scenario"]
    add_header_row(ws, 2, headers, styles)
    
    ws.merge_cells(start_row=3, start_column=1, end_row=3, end_column=4)
    cell = ws.cell(row=3, column=1, value="Integrated Supervision System")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    data1 = [
        ["Reminder", "3-5 days before deadline", "System auto reminder", "Early notice, early handling"],
        ["Alarm", "1-2 days before deadline", "Push to handling prosecutor", "Urge handling, prevent overtime"],
        ["Monitoring", "Already overtime", "Auto record, start inspection", "Accountability, prevent accumulation"],
    ]
    
    for i, row_data in enumerate(data1, 4):
        add_data_row(ws, i, row_data, styles)
    
    ws.merge_cells(start_row=7, start_column=1, end_row=7, end_column=4)
    cell = ws.cell(row=7, column=1, value="Three-Dimensional Risk Prevention")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers2 = ["Dimension", "Monitoring Content", "Implementation", "Goal Effect"]
    add_header_row(ws, 8, headers2, styles)
    
    data2 = [
        ["Micro", "Case duration, process nodes", "Case monitoring, system inspection", "Timely discover individual issues"],
        ["Meso", "Similar case governance effect", "Similar case data analysis, horizontal comparison", "Discover common issues"],
        ["Macro", "Social governance issues", "Trend analysis, warning release", "Serve social governance"],
    ]
    
    for i, row_data in enumerate(data2, 9):
        fill = styles['info_fill']
        add_data_row(ws, i, row_data, styles, fill)
    
    ws.merge_cells(start_row=12, start_column=1, end_row=12, end_column=4)
    cell = ws.cell(row=12, column=1, value="Case Disclosure as Risk Early Warning")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers3 = ["Function", "Implementation", "Role", "Effect"]
    add_header_row(ws, 13, headers3, styles)
    
    data3 = [
        ["Case Disclosure", "Regular typical case release", "Social-level risk warning", "Improve public legal awareness"],
        ["Case Search", "Big data analysis models", "Assist case handling decisions", "Improve case quality"],
        ["Trend Warning", "Horizontal + vertical analysis", "Law enforcement risk warning", "Early prevention"],
    ]
    
    for i, row_data in enumerate(data3, 14):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def create_design_sheet(wb, styles):
    ws = wb.create_sheet("Design Recommendations")
    set_column_widths(ws, [15, 35, 35, 20])
    
    add_title_row(ws, 1, "Qinglang Legal Platform Government-Side Case Process Design Recommendations", 4, styles)
    
    headers = ["Priority", "Function Module", "Recommendation", "Expected Effect"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["P0", "Intelligent Warning Module", "Add proactive warning push, implement near-term reminder, due alarm, overtime monitoring", "Solve warning delay, improve case handling timeliness"],
        ["P0", "Document Parsing Technology", "Introduce document-driven data collection, implement seamless data collection", "Solve data entry problems, reduce manual workload"],
        ["P1", "Quality Review Function", "Add case quality review, support automatic procedural issue review", "Solve superficial monitoring, improve case quality"],
        ["P1", "Data Center Construction", "Build unified data center, break data barriers, enable data sharing", "Solve data silo, improve data value"],
        ["P2", "Collaboration Platform", "Add cross-department collaboration, support task dispatch, progress tracking", "Improve management efficiency, break time-space limits"],
        ["P2", "Similar Case Push", "Integrate similar case push, enrich knowledge base, support smart search", "Improve case handling assistance, inherit experience"],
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
    
    ws.merge_cells(start_row=10, start_column=1, end_row=10, end_column=4)
    cell = ws.cell(row=10, column=1, value="Current System Design Gap Analysis")
    cell.font = styles['subheader_font']
    cell.fill = styles['subheader_fill']
    cell.alignment = styles['center_align']
    
    headers2 = ["Function Requirement", "Current Status", "Gap", "Recommended Improvement"]
    add_header_row(ws, 11, headers2, styles)
    
    gap_data = [
        ["Real-time Warning", "Risk tag + days display", "Lack proactive warning push", "Add intelligent warning module"],
        ["Process Monitoring", "Stage status display", "Lack deep monitoring analysis", "Add quality review function"],
        ["Data Collection", "Manual entry为主", "Lack seamless collection", "Introduce document parsing"],
        ["Collaboration Management", "Single user operation", "Lack multi-department collaboration", "Add collaboration platform"],
        ["Knowledge Base", "Static document display", "Lack smart search", "Integrate similar case push"],
    ]
    
    for i, row_data in enumerate(gap_data, 12):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def create_reference_sheet(wb, styles):
    ws = wb.create_sheet("References")
    set_column_widths(ws, [10, 40, 50])
    
    add_title_row(ws, 1, "Research References Summary", 3, styles)
    
    headers = ["No.", "Source", "Link/Description"]
    add_header_row(ws, 2, headers, styles)
    
    data = [
        ["1", "Supreme People's Procuratorate Official Website", "https://www.spp.gov.cn/"],
        ["2", "Beijing People's Procuratorate Official Website", "https://www.bjjc.gov.cn/"],
        ["3", "Implement Three Management, High Quality Case Handling", "https://www.spp.gov.cn/spp/llyj/202603/t20260330_725034.shtml"],
        ["4", "Establish Coordinated Management Mechanism", "https://www.spp.gov.cn/spp/llyj/202511/t20251110_710632.shtml"],
        ["5", "Procuratorial Business Data Function and Value", "https://www.spp.gov.cn/spp/llyj/202511/t20251117_711372.shtml"],
        ["6", "Legal Informatization Construction Results", "https://www.bjjc.gov.cn/c/bjoweb/rdxw/85094.jhtml"],
        ["7", "Technology Prevention, Digital Dispute Resolution", "https://www.bj148.org/zz1/kjca1/202512/t20251223_1678169.html"],
        ["8", "Procuratorial Daily", "http://newspaper.jcrb.com/"],
        ["9", "SPP Work Report Summary", "https://www.moj.gov.cn/pub/sfbgw/zwgkztzl/2026nianzhuanti/"],
        ["10", "Qinglang Legal Special Competition Requirements", "BNU 2026 Legal Competition"],
    ]
    
    for i, row_data in enumerate(data, 3):
        add_data_row(ws, i, row_data, styles)
    
    return ws

def generate_excel_report():
    print("Generating Beijing Prosecutor Case Management Research Report Excel...")
    
    wb = openpyxl.Workbook()
    wb.remove(wb.active)
    
    styles = create_styles()
    
    print("  - Creating Research Overview...")
    create_overview_sheet(wb, styles)
    
    print("  - Creating Management Status...")
    create_current_status_sheet(wb, styles)
    
    print("  - Creating Problem Analysis...")
    create_problem_sheet(wb, styles)
    
    print("  - Creating Risk Warning Mechanism...")
    create_warning_sheet(wb, styles)
    
    print("  - Creating Design Recommendations...")
    create_design_sheet(wb, styles)
    
    print("  - Creating References...")
    create_reference_sheet(wb, styles)
    
    output_path = os.path.join(OUTPUT_DIR, "Beijing_Prosecutor_Case_Management_Research_Report.xlsx")
    wb.save(output_path)
    print(f"\nReport generated: {output_path}")
    
    return output_path

if __name__ == "__main__":
    generate_excel_report()
