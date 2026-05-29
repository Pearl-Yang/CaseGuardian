"""
「检管家」案件全流程智慧化管理平台 - 项目答辩PPT生成脚本

使用方法：
1. 确保已安装 python-pptx: pip install python-pptx
2. 运行脚本: python generate_ppt.py
3. 生成的PPT文件：检管家项目答辩PPT.pptx
"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn
from pptx.oxml import parse_xml
import os

# ==================== 配色方案（与平台保持一致） ====================
class Colors:
    # 主色调
    PRIMARY_DARK = RGBColor(0x1A, 0x36, 0x5D)    # #1a365d 深蓝
    PRIMARY = RGBColor(0x25, 0x63, 0xEB)          # #2563eb 主蓝
    PRIMARY_LIGHT = RGBColor(0x3B, 0x82, 0xF6)    # #3b82f6 浅蓝
    PRIMARY_LIGHTER = RGBColor(0x60, 0xA5, 0xFA)  # #60a5fa 亮蓝

    # 辅助色
    ACCENT = RGBColor(0x06, 0xB6, 0xD4)           # #06b6d4 青色
    ACCENT_LIGHT = RGBColor(0x22, 0xD3, 0xEE)     # #22d3ee

    # 背景色
    BG_DARK = RGBColor(0x0F, 0x17, 0x2A)          # #0f172a 深夜蓝
    BG_LIGHT = RGBColor(0xF8, 0xFA, 0xFC)        # #f8fafc 浅灰白
    WHITE = RGBColor(0xFF, 0xFF, 0xFF)            # #ffffff

    # 文字色
    TEXT_PRIMARY = RGBColor(0x1E, 0x29, 0x3B)    # #1e293b
    TEXT_SECONDARY = RGBColor(0x64, 0x74, 0x8B)  # #64748b
    TEXT_MUTED = RGBColor(0x94, 0xA3, 0xB8)      # #94a3b8

    # 状态色
    SUCCESS = RGBColor(0x10, 0xB9, 0x81)          # #10b981
    WARNING = RGBColor(0xF5, 0x9E, 0x0B)          # #f59e0b
    ERROR = RGBColor(0xEF, 0x44, 0x44)            # #ef4444


def set_shape_fill(shape, color: RGBColor):
    """设置形状填充色"""
    shape.fill.solid()
    shape.fill.fore_color.rgb = color


def set_shape_line(shape, color: RGBColor = None, width: Pt = Pt(0)):
    """设置形状边框"""
    if color is None:
        shape.line.fill.background()
    else:
        shape.line.color.rgb = color
        shape.line.width = width


def add_text_box(slide, left, top, width, height, text, font_size=Pt(14),
                 font_color=None, bold=False, alignment=PP_ALIGN.LEFT,
                 font_name="微软雅黑"):
    """添加文本框"""
    txBox = slide.shapes.add_textbox(left, top, width, height)
    tf = txBox.text_frame
    tf.word_wrap = True

    p = tf.paragraphs[0]
    p.text = text
    p.font.size = font_size
    p.font.name = font_name
    p.font.bold = bold
    if font_color:
        p.font.color.rgb = font_color
    p.alignment = alignment

    return txBox


def add_title(slide, text, left=Inches(0.5), top=Inches(0.3), width=Inches(12.67),
              font_size=Pt(36), color=None):
    """添加页面标题"""
    if color is None:
        color = Colors.PRIMARY_DARK
    return add_text_box(slide, left, top, width, Inches(0.8), text,
                        font_size=font_size, font_color=color, bold=True)


def add_subtitle(slide, text, left=Inches(0.5), top=Inches(1.0), width=Inches(12.67)):
    """添加副标题"""
    return add_text_box(slide, left, top, width, Inches(0.5), text,
                        font_size=Pt(18), font_color=Colors.TEXT_SECONDARY)


def add_bullet_point(text_frame, text, level=0, font_size=Pt(14)):
    """添加项目符号"""
    p = text_frame.add_paragraph()
    p.text = text
    p.level = level
    p.font.size = font_size
    p.font.name = "微软雅黑"
    p.font.color.rgb = Colors.TEXT_PRIMARY
    return p


def add_content_box(slide, left, top, width, height, title, bullets, title_color=None):
    """添加内容区块"""
    if title_color is None:
        title_color = Colors.PRIMARY

    # 标题
    add_text_box(slide, left, top, width, Inches(0.4), title,
                 font_size=Pt(16), font_color=title_color, bold=True)

    # 内容
    txBox = slide.shapes.add_textbox(left, top + Inches(0.45), width, height)
    tf = txBox.text_frame
    tf.word_wrap = True

    for i, bullet in enumerate(bullets):
        if i == 0:
            p = tf.paragraphs[0]
        else:
            p = tf.add_paragraph()
        p.text = "• " + bullet
        p.font.size = Pt(12)
        p.font.name = "微软雅黑"
        p.font.color.rgb = Colors.TEXT_PRIMARY
        p.space_after = Pt(6)

    return txBox


def add_decorator_line(slide, left, top, width, color=None):
    """添加装饰线"""
    if color is None:
        color = Colors.PRIMARY
    shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, left, top, width, Pt(4))
    set_shape_fill(shape, color)
    set_shape_line(shape)
    return shape


def create_cover_slide(prs):
    """创建封面页"""
    slide_layout = prs.slide_layouts[6]  # 空白布局
    slide = prs.slides.add_slide(slide_layout)

    # 深色背景
    background = slide.shapes.add_shape(
        MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, prs.slide_height
    )
    set_shape_fill(background, Colors.BG_DARK)
    set_shape_line(background)

    # 装饰圆形
    circle1 = slide.shapes.add_shape(
        MSO_SHAPE.OVAL, Inches(9), Inches(-1), Inches(4), Inches(4)
    )
    set_shape_fill(circle1, RGBColor(0x25, 0x63, 0xEB))
    set_shape_line(circle1)

    circle2 = slide.shapes.add_shape(
        MSO_SHAPE.OVAL, Inches(10.5), Inches(4.5), Inches(2), Inches(2)
    )
    set_shape_fill(circle2, RGBColor(0x3B, 0x82, 0xF6))
    set_shape_line(circle2)

    # 主标题
    add_text_box(slide, Inches(0.8), Inches(2.5), Inches(8), Inches(1.2),
                 "「检管家」案件全流程智慧化管理平台",
                 font_size=Pt(44), font_color=Colors.WHITE, bold=True)

    # 副标题
    add_text_box(slide, Inches(0.8), Inches(3.8), Inches(8), Inches(0.5),
                 "项目答辩演示",
                 font_size=Pt(24), font_color=Colors.PRIMARY_LIGHTER)

    # 赛道信息
    add_text_box(slide, Inches(0.8), Inches(4.8), Inches(8), Inches(0.4),
                 "赛道：高教主赛道 - 研究生创意组",
                 font_size=Pt(16), font_color=Colors.TEXT_MUTED)

    # 汇报人
    add_text_box(slide, Inches(0.8), Inches(5.3), Inches(8), Inches(0.4),
                 "汇报人：XXX",
                 font_size=Pt(16), font_color=Colors.TEXT_MUTED)


def create_section_slide(prs, section_num, section_title):
    """创建章节分隔页"""
    slide_layout = prs.slide_layouts[6]
    slide = prs.slides.add_slide(slide_layout)

    # 背景
    background = slide.shapes.add_shape(
        MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, prs.slide_height
    )
    set_shape_fill(background, Colors.PRIMARY)
    set_shape_line(background)

    # 章节号
    add_text_box(slide, Inches(0.8), Inches(2.2), Inches(2), Inches(1),
                 section_num, font_size=Pt(72), font_color=Colors.WHITE, bold=True)

    # 章节标题
    add_text_box(slide, Inches(0.8), Inches(3.5), Inches(10), Inches(0.8),
                 section_title, font_size=Pt(36), font_color=Colors.WHITE, bold=True)


def create_content_slide(prs, title, subtitle=None):
    """创建内容页"""
    slide_layout = prs.slide_layouts[6]
    slide = prs.slides.add_slide(slide_layout)

    # 顶部装饰条
    top_bar = slide.shapes.add_shape(
        MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, Inches(0.1)
    )
    set_shape_fill(top_bar, Colors.PRIMARY)
    set_shape_line(top_bar)

    # 标题
    add_title(slide, title)

    # 副标题
    if subtitle:
        add_subtitle(slide, subtitle)

    # 标题下划线
    add_decorator_line(slide, Inches(0.5), Inches(1.1), Inches(2), Colors.PRIMARY)

    return slide


def create_table_slide(prs, title, subtitle, headers, rows):
    """创建表格页"""
    slide = create_content_slide(prs, title, subtitle)

    # 表格
    table = slide.shapes.add_table(
        len(rows) + 1, len(headers),
        Inches(0.5), Inches(1.5),
        Inches(12), Inches(0.4 * (len(rows) + 1))
    ).table

    # 设置列宽
    col_width = Inches(12 / len(headers))
    for i in range(len(headers)):
        table.columns[i].width = col_width

    # 表头
    for i, header in enumerate(headers):
        cell = table.cell(0, i)
        cell.text = header
        cell.fill.solid()
        cell.fill.fore_color.rgb = Colors.PRIMARY
        p = cell.text_frame.paragraphs[0]
        p.font.color.rgb = Colors.WHITE
        p.font.bold = True
        p.font.size = Pt(12)
        p.alignment = PP_ALIGN.CENTER

    # 数据行
    for row_idx, row_data in enumerate(rows):
        for col_idx, cell_text in enumerate(row_data):
            cell = table.cell(row_idx + 1, col_idx)
            cell.text = str(cell_text)
            p = cell.text_frame.paragraphs[0]
            p.font.size = Pt(11)
            p.alignment = PP_ALIGN.CENTER
            if row_idx % 2 == 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = Colors.BG_LIGHT

    return slide


def create_pain_points_slide(prs):
    """项目背景 - 行业痛点"""
    slide = create_content_slide(prs, "行业痛点与现实需求")

    # 四个痛点模块
    points = [
        ("案件管理效率瓶颈", [
            "传统案件管理依赖人工操作，流程繁琐",
            "案件数量持续增长，检察官压力加大",
            "信息孤岛问题突出，协同效率低"
        ], Colors.PRIMARY),
        ("时限管控风险高", [
            "案件涉及多个法定期限，人工记忆易出错",
            "超期办案、程序违规时有发生",
            "缺乏有效的预警机制"
        ], Colors.ACCENT),
        ("文书处理负担重", [
            "大量法律文书需要人工录入、校验",
            "文书格式不规范、要素缺失普遍",
            "版本管理混乱，难以追溯"
        ], Colors.WARNING),
        ("质量评查成本高", [
            "人工评查效率低，难以全覆盖",
            "评查标准不统一，主观性强",
            "缺乏智能化辅助工具"
        ], Colors.ERROR)
    ]

    positions = [
        (Inches(0.5), Inches(1.4)),
        (Inches(6.5), Inches(1.4)),
        (Inches(0.5), Inches(3.6)),
        (Inches(6.5), Inches(3.6))
    ]

    for i, (point_title, bullets, color) in enumerate(points):
        left, top = positions[i]
        # 标题框
        title_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(5.8), Inches(0.45)
        )
        set_shape_fill(title_box, color)
        set_shape_line(title_box)
        tf = title_box.text_frame
        tf.paragraphs[0].text = point_title
        tf.paragraphs[0].font.color.rgb = Colors.WHITE
        tf.paragraphs[0].font.bold = True
        tf.paragraphs[0].font.size = Pt(14)

        # 内容框
        content_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top + Inches(0.5), Inches(5.8), Inches(1.5)
        )
        set_shape_fill(content_box, Colors.BG_LIGHT)
        set_shape_line(content_box, color, Pt(1.5))

        # 内容文本
        txBox = slide.shapes.add_textbox(
            left + Inches(0.2), top + Inches(0.6), Inches(5.4), Inches(1.3)
        )
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, bullet in enumerate(bullets):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + bullet
            p.font.size = Pt(11)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(4)


def create_policy_slide(prs):
    """项目背景 - 政策支持"""
    slide = create_content_slide(prs, "政策支持与技术赋能")

    sections = [
        ("政策支持", [
            "最高检推进\"智慧检务\"工程建设",
            "《\"十四五\"检务科学技术发展规划》明确要求",
            "数字检察战略深入推进"
        ], Colors.PRIMARY, Inches(0.5), Inches(1.4)),
        ("技术成熟", [
            "NLP技术成熟度提升，法律领域应用前景广阔",
            "大模型技术快速发展，RAG架构解决知识问答问题",
            "轻量化部署技术成熟，支持灵活集成"
        ], Colors.ACCENT, Inches(4.5), Inches(1.4)),
        ("市场需求", [
            "全国检察机关年办案量超过500万件",
            "智慧检务建设投入持续增长",
            "专业化、智能化需求迫切"
        ], Colors.SUCCESS, Inches(8.5), Inches(1.4))
    ]

    for title, bullets, color, left, top in sections:
        # 标题
        add_text_box(slide, left, top, Inches(3.8), Inches(0.4), title,
                     font_size=Pt(16), font_color=color, bold=True)

        # 内容
        txBox = slide.shapes.add_textbox(left, top + Inches(0.5), Inches(3.8), Inches(2))
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, bullet in enumerate(bullets):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + bullet
            p.font.size = Pt(12)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(8)

        # 底部装饰线
        add_decorator_line(slide, left, top + Inches(0.35), Inches(1.5), color)


def create_overview_slide(prs):
    """项目整体情况 - 概述"""
    slide = create_content_slide(prs, "「检管家」平台概述")

    # 项目定位
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(12), Inches(0.4),
                 "项目定位：面向检察机关的案件全流程智慧化管理平台",
                 font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    # 九大功能模块
    modules = [
        ("规则引擎配置", "可视化配置业务规则\n热加载生效"),
        ("智能预警", "多渠道实时预警\n到达率>99.5%"),
        ("文书智能处理", "OCR识别、文本比对\nNLP校验"),
        ("案卡自动回填", "自动提取案件信息\n准确率98.7%"),
        ("数据看板", "多维度统计可视化\n实时刷新"),
        ("涉案财物管理", "全生命周期追踪\n状态同步<1min"),
        ("案件质量评查", "多模型融合评查\n一致率>85%"),
        ("AI辅助问答", "RAG知识问答\n准确率>80%"),
        ("协同办案监督", "跨系统数据联通\n安全脱敏")
    ]

    start_x = Inches(0.5)
    start_y = Inches(2.0)
    box_width = Inches(2.0)
    box_height = Inches(0.9)
    gap_x = Inches(0.15)
    gap_y = Inches(0.15)

    colors = [Colors.PRIMARY, Colors.PRIMARY_LIGHT, Colors.ACCENT,
              Colors.SUCCESS, Colors.WARNING, Colors.ERROR,
              Colors.PRIMARY, Colors.ACCENT, Colors.SUCCESS]

    for i, ((name, desc), color) in enumerate(zip(modules, colors)):
        row = i // 4
        col = i % 4
        left = start_x + col * (box_width + gap_x)
        top = start_y + row * (box_height + gap_y)

        # 模块框
        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, box_width, box_height
        )
        set_shape_fill(box, color)
        set_shape_line(box)

        # 模块名称
        add_text_box(slide, left + Inches(0.1), top + Inches(0.1), box_width - Inches(0.2), Inches(0.35),
                     name, font_size=Pt(12), font_color=Colors.WHITE, bold=True, alignment=PP_ALIGN.CENTER)

        # 模块描述
        add_text_box(slide, left + Inches(0.1), top + Inches(0.45), box_width - Inches(0.2), Inches(0.4),
                     desc, font_size=Pt(9), font_color=Colors.WHITE, alignment=PP_ALIGN.CENTER)


def create_progress_slide(prs):
    """项目整体情况 - 发展历程"""
    slide = create_content_slide(prs, "发展历程与阶段性成果")

    # 时间轴
    timeline_y = Inches(2.2)

    # 时间线
    line = slide.shapes.add_shape(
        MSO_SHAPE.RECTANGLE, Inches(0.8), timeline_y + Inches(0.15), Inches(11.5), Pt(4)
    )
    set_shape_fill(line, Colors.PRIMARY_LIGHT)
    set_shape_line(line)

    # 时间节点
    milestones = [
        ("2024 Q1", "需求调研\n产品设计", Colors.PRIMARY),
        ("2024 Q2", "核心功能\n开发测试", Colors.ACCENT),
        ("2024 Q3", "试点部署\n用户反馈", Colors.SUCCESS),
        ("2024 Q4", "功能优化\n迭代升级", Colors.WARNING)
    ]

    node_x = [Inches(1.5), Inches(4.2), Inches(6.9), Inches(9.6)]

    for i, ((time, desc, color), x) in enumerate(zip(milestones, node_x)):
        # 节点圆
        node = slide.shapes.add_shape(
            MSO_SHAPE.OVAL, x, timeline_y, Inches(0.35), Inches(0.35)
        )
        set_shape_fill(node, color)
        set_shape_line(node)

        # 时间标签
        add_text_box(slide, x - Inches(0.5), timeline_y - Inches(0.5), Inches(1.5), Inches(0.4),
                     time, font_size=Pt(12), font_color=color, bold=True, alignment=PP_ALIGN.CENTER)

        # 描述
        add_text_box(slide, x - Inches(0.7), timeline_y + Inches(0.5), Inches(2), Inches(0.8),
                     desc, font_size=Pt(11), font_color=Colors.TEXT_PRIMARY, alignment=PP_ALIGN.CENTER)

    # 已获成果
    add_text_box(slide, Inches(0.5), Inches(4.0), Inches(12), Inches(0.4),
                 "已获成果", font_size=Pt(18), font_color=Colors.PRIMARY, bold=True)

    achievements = [
        "软件著作权 X 项",
        "发表相关学术论文 X 篇",
        "获得省级以上科技竞赛奖项 X 项",
        "在 X 家检察院完成试点部署"
    ]

    for i, achievement in enumerate(achievements):
        col = i % 2
        row = i // 2
        left = Inches(0.5 + col * 6)
        top = Inches(4.5 + row * 0.5)

        # 图标框
        icon = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top + Inches(0.05), Inches(0.25), Inches(0.25)
        )
        set_shape_fill(icon, Colors.ACCENT)
        set_shape_line(icon)

        add_text_box(slide, left + Inches(0.35), top, Inches(5.5), Inches(0.4),
                     achievement, font_size=Pt(12), font_color=Colors.TEXT_PRIMARY)


def create_architecture_slide(prs):
    """核心技术 - 技术架构"""
    slide = create_content_slide(prs, "四层AI融合技术架构")

    layers = [
        ("应用展示层", "Vue3 + Element Plus + ECharts", Colors.PRIMARY),
        ("AI能力层", "HanLP + BERT/RoBERTa + 知识图谱 + 大模型", Colors.ACCENT),
        ("业务核心层", "Spring Boot + 规则引擎 + 工作流 + JWT", Colors.SUCCESS),
        ("数据存储层", "MySQL + Redis + Milvus + Neo4j", Colors.WARNING)
    ]

    box_width = Inches(10)
    box_height = Inches(0.8)
    start_x = Inches(1.3)
    start_y = Inches(1.5)
    gap = Inches(0.15)

    for i, (layer_name, tech_stack, color) in enumerate(layers):
        top = start_y + i * (box_height + gap)

        # 外框
        outer = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, start_x, top, box_width, box_height
        )
        set_shape_fill(outer, color)
        set_shape_line(outer)

        # 层级名称
        add_text_box(slide, start_x + Inches(0.2), top + Inches(0.15), Inches(2.5), Inches(0.5),
                     layer_name, font_size=Pt(16), font_color=Colors.WHITE, bold=True)

        # 技术栈
        add_text_box(slide, start_x + Inches(3), top + Inches(0.2), Inches(6.8), Inches(0.5),
                     tech_stack, font_size=Pt(14), font_color=Colors.WHITE)

        # 左侧标签
        label = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, start_x - Inches(0.6), top + Inches(0.2), Inches(0.5), Inches(0.4)
        )
        set_shape_fill(label, Colors.WHITE)
        set_shape_line(label)
        add_text_box(slide, start_x - Inches(0.58), top + Inches(0.22), Inches(0.5), Inches(0.35),
                     f"L{i+1}", font_size=Pt(12), font_color=color, bold=True, alignment=PP_ALIGN.CENTER)

    # 技术特色
    features = [
        "轻量化设计：前端包<500KB，后端启动<3s",
        "容器化部署：Docker镜像<200MB",
        "可插拔架构：模块解耦，灵活扩展"
    ]

    add_text_box(slide, Inches(0.5), Inches(5.2), Inches(12), Inches(0.3),
                 "技术特色", font_size=Pt(14), font_color=Colors.PRIMARY, bold=True)

    for i, feature in enumerate(features):
        add_text_box(slide, Inches(0.5 + i * 4), Inches(5.5), Inches(3.8), Inches(0.3),
                     "✓ " + feature, font_size=Pt(11), font_color=Colors.TEXT_PRIMARY)


def create_ai_tech_slide(prs):
    """核心技术 - AI技术"""
    slide = create_content_slide(prs, "垂直领域AI技术能力")

    sections = [
        ("HanLP法律NLP处理", [
            "法律术语库：5000+条",
            "罪名实体库：400+种",
            "量刑情节库：200+类"
        ], Colors.PRIMARY, Inches(0.5), Inches(1.4)),
        ("文档智能处理", [
            "PaddleOCR中文识别准确率：98.7%",
            "SimHash + 编辑距离文本比对",
            "法条自动校验与引用验证"
        ], Colors.ACCENT, Inches(4.5), Inches(1.4)),
        ("案件质量评查", [
            "多模型融合：规则(40%)+BERT(30%)+图谱(30%)",
            "评查一致率：>85%",
            "自动生成评查报告"
        ], Colors.SUCCESS, Inches(8.5), Inches(1.4)),
        ("RAG智能问答", [
            "向量检索：Milvus 10万级文档",
            "知识图谱：Neo4j实体关系推理",
            "大模型：ChatGLM/Qwen法律微调"
        ], Colors.WARNING, Inches(0.5), Inches(3.5))
    ]

    for title, bullets, color, left, top in sections:
        # 标题框
        title_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(3.8), Inches(0.45)
        )
        set_shape_fill(title_box, color)
        set_shape_line(title_box)
        tf = title_box.text_frame
        tf.paragraphs[0].text = title
        tf.paragraphs[0].font.color.rgb = Colors.WHITE
        tf.paragraphs[0].font.bold = True
        tf.paragraphs[0].font.size = Pt(13)

        # 内容
        txBox = slide.shapes.add_textbox(left, top + Inches(0.55), Inches(3.8), Inches(1.5))
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, bullet in enumerate(bullets):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + bullet
            p.font.size = Pt(11)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(6)


def create_rule_engine_slide(prs):
    """核心技术 - 规则引擎"""
    slide = create_content_slide(prs, "低代码规则引擎 + 多渠道预警")

    # 左侧 - 规则引擎
    left_box = slide.shapes.add_shape(
        MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.5), Inches(1.4), Inches(5.8), Inches(3.5)
    )
    set_shape_fill(left_box, Colors.BG_LIGHT)
    set_shape_line(left_box, Colors.PRIMARY, Pt(2))

    add_text_box(slide, Inches(0.7), Inches(1.5), Inches(5.4), Inches(0.4),
                 "规则引擎", font_size=Pt(18), font_color=Colors.PRIMARY, bold=True)

    rule_features = [
        "SpEL表达式引擎，支持复杂条件组合",
        "JSON Schema标准化规则定义",
        "热加载生效时间：<1s",
        "Git风格版本管理，支持回滚对比"
    ]

    txBox = slide.shapes.add_textbox(Inches(0.7), Inches(2.0), Inches(5.4), Inches(2.5))
    tf = txBox.text_frame
    tf.word_wrap = True
    for i, feature in enumerate(rule_features):
        if i == 0:
            p = tf.paragraphs[0]
        else:
            p = tf.add_paragraph()
        p.text = "✓ " + feature
        p.font.size = Pt(13)
        p.font.name = "微软雅黑"
        p.font.color.rgb = Colors.TEXT_PRIMARY
        p.space_after = Pt(10)

    # 右侧 - 预警系统
    right_box = slide.shapes.add_shape(
        MSO_SHAPE.ROUNDED_RECTANGLE, Inches(6.5), Inches(1.4), Inches(5.8), Inches(3.5)
    )
    set_shape_fill(right_box, Colors.BG_LIGHT)
    set_shape_line(right_box, Colors.ACCENT, Pt(2))

    add_text_box(slide, Inches(6.7), Inches(1.5), Inches(5.4), Inches(0.4),
                 "多渠道预警", font_size=Pt(18), font_color=Colors.ACCENT, bold=True)

    alert_features = [
        "消息队列：RabbitMQ持久化+死信队列",
        "实时推送：WebSocket + SSE双协议",
        "多通道冗余：企微/钉钉/邮件/短信",
        "推送到达率：>99.5%"
    ]

    txBox = slide.shapes.add_textbox(Inches(6.7), Inches(2.0), Inches(5.4), Inches(2.5))
    tf = txBox.text_frame
    tf.word_wrap = True
    for i, feature in enumerate(alert_features):
        if i == 0:
            p = tf.paragraphs[0]
        else:
            p = tf.add_paragraph()
        p.text = "✓ " + feature
        p.font.size = Pt(13)
        p.font.name = "微软雅黑"
        p.font.color.rgb = Colors.TEXT_PRIMARY
        p.space_after = Pt(10)


def create_innovation_slide(prs):
    """核心技术 - 创新点"""
    slide = create_content_slide(prs, "平台核心创新")

    innovations = [
        ("创新一", "轻量化可插拔部署架构", [
            "前端：Vue3 + Vite构建",
            "后端：Spring Boot 3.x + GraalVM",
            "Docker多阶段构建，镜像<200MB"
        ], Colors.PRIMARY),
        ("创新二", "模块化可配置规则引擎", [
            "可视化拖拽配置，无需编码",
            "规则版本管理，秒级回滚",
            "支持10万+规则并发处理"
        ], Colors.ACCENT),
        ("创新三", "四层AI融合架构", [
            "第一层：HanLP法律定制词库",
            "第二层：知识图谱实体关系",
            "第三层：预训练模型微调",
            "第四层：推理优化加速"
        ], Colors.SUCCESS)
    ]

    for i, (num, title, points, color) in enumerate(innovations):
        top = Inches(1.4 + i * 1.5)

        # 序号
        num_box = slide.shapes.add_shape(
            MSO_SHAPE.OVAL, Inches(0.5), top, Inches(0.6), Inches(0.6)
        )
        set_shape_fill(num_box, color)
        set_shape_line(num_box)
        add_text_box(slide, Inches(0.5), top + Inches(0.12), Inches(0.6), Inches(0.4),
                     num.replace("创新", ""), font_size=Pt(18), font_color=Colors.WHITE,
                     bold=True, alignment=PP_ALIGN.CENTER)

        # 标题
        add_text_box(slide, Inches(1.3), top + Inches(0.05), Inches(4), Inches(0.4),
                     title, font_size=Pt(16), font_color=color, bold=True)

        # 内容
        txBox = slide.shapes.add_textbox(Inches(1.3), top + Inches(0.5), Inches(10.5), Inches(1))
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, point in enumerate(points):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + point
            p.font.size = Pt(12)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(4)


def create_market_slide(prs):
    """商业模式 - 市场定位"""
    slide = create_content_slide(prs, "市场定位与目标客户")

    # 市场定位
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(12), Inches(0.5),
                 "市场定位：面向检察机关的SaaS化案件管理服务",
                 font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    # 目标客户
    add_text_box(slide, Inches(0.5), Inches(2.0), Inches(3), Inches(0.4),
                 "目标客户", font_size=Pt(14), font_color=Colors.ACCENT, bold=True)

    clients = [
        ("省级检察院", "信息化部门", Colors.PRIMARY),
        ("市级检察院", "案件管理部门", Colors.ACCENT),
        ("基层检察院", "办案一线", Colors.SUCCESS)
    ]

    for i, (client, dept, color) in enumerate(clients):
        left = Inches(0.5 + i * 3)
        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, Inches(2.5), Inches(2.8), Inches(1)
        )
        set_shape_fill(box, color)
        set_shape_line(box)
        add_text_box(slide, left, Inches(2.6), Inches(2.8), Inches(0.4),
                     client, font_size=Pt(14), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)
        add_text_box(slide, left, Inches(3.0), Inches(2.8), Inches(0.4),
                     dept, font_size=Pt(11), font_color=Colors.WHITE,
                     alignment=PP_ALIGN.CENTER)

    # 市场容量
    add_text_box(slide, Inches(0.5), Inches(3.8), Inches(3), Inches(0.4),
                 "市场容量", font_size=Pt(14), font_color=Colors.SUCCESS, bold=True)

    stats = [
        ("3500+", "全国检察机关"),
        ("数十亿元", "年市场规模"),
        ("15%+", "年增长率")
    ]

    for i, (num, label) in enumerate(stats):
        left = Inches(0.5 + i * 4)
        add_text_box(slide, left, Inches(4.3), Inches(3.5), Inches(0.6),
                     num, font_size=Pt(32), font_color=Colors.PRIMARY, bold=True)
        add_text_box(slide, left, Inches(4.9), Inches(3.5), Inches(0.4),
                     label, font_size=Pt(12), font_color=Colors.TEXT_SECONDARY)


def create_pricing_slide(prs):
    """商业模式 - 产品定价"""
    slide = create_content_slide(prs, "产品定价与合作模式")

    # 产品体系表格
    headers = ["产品版本", "功能范围", "定价策略"]
    rows = [
        ["基础版", "基础管理 + 预警", "按席位/年"],
        ["标准版", "全功能 + AI辅助", "按席位/年"],
        ["旗舰版", "私有化部署 + 定制", "一次性+维保"]
    ]
    create_table_slide(prs, "", "", headers, rows)

    # 合作模式
    add_text_box(slide, Inches(0.5), Inches(4.0), Inches(12), Inches(0.4),
                 "合作模式", font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    modes = [
        ("SaaS租赁", "降低初期投入，按需扩展"),
        ("私有化部署", "数据本地化，安全可控"),
        ("定制开发", "满足个性化需求"),
        ("API开放", "与现有系统无缝集成")
    ]

    for i, (mode, desc) in enumerate(modes):
        left = Inches(0.5 + i * 3)
        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, Inches(4.5), Inches(2.8), Inches(1)
        )
        set_shape_fill(box, Colors.BG_LIGHT)
        set_shape_line(box, Colors.PRIMARY, Pt(1))
        add_text_box(slide, left, Inches(4.6), Inches(2.8), Inches(0.4),
                     mode, font_size=Pt(13), font_color=Colors.PRIMARY, bold=True,
                     alignment=PP_ALIGN.CENTER)
        add_text_box(slide, left, Inches(5.0), Inches(2.8), Inches(0.4),
                     desc, font_size=Pt(10), font_color=Colors.TEXT_SECONDARY,
                     alignment=PP_ALIGN.CENTER)


def create_finance_slide(prs):
    """商业模式 - 财务规划"""
    slide = create_content_slide(prs, "财务规划与发展战略")

    # 盈利模式
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(5.5), Inches(0.4),
                 "盈利模式", font_size=Pt(14), font_color=Colors.PRIMARY, bold=True)

    profits = ["软件服务费（SaaS订阅）", "部署实施费", "定制开发费", "运维支持费"]
    for i, profit in enumerate(profits):
        add_text_box(slide, Inches(0.7), Inches(1.9 + i * 0.4), Inches(5), Inches(0.4),
                     "• " + profit, font_size=Pt(12), font_color=Colors.TEXT_PRIMARY)

    # 财务预测表格
    add_text_box(slide, Inches(6.5), Inches(1.4), Inches(6), Inches(0.4),
                 "三年财务预测", font_size=Pt(14), font_color=Colors.ACCENT, bold=True)

    headers = ["年度", "营收", "客户数", "毛利率"]
    rows = [
        ["2025", "500万", "30家", "60%"],
        ["2026", "1200万", "80家", "65%"],
        ["2027", "2500万", "150家", "68%"]
    ]

    table = slide.shapes.add_table(4, 4, Inches(6.5), Inches(1.9), Inches(5.5), Inches(1.8)).table

    for i in range(4):
        table.columns[i].width = Inches(1.375)

    for i, header in enumerate(headers):
        cell = table.cell(0, i)
        cell.text = header
        cell.fill.solid()
        cell.fill.fore_color.rgb = Colors.ACCENT
        p = cell.text_frame.paragraphs[0]
        p.font.color.rgb = Colors.WHITE
        p.font.bold = True
        p.font.size = Pt(11)
        p.alignment = PP_ALIGN.CENTER

    for row_idx, row_data in enumerate(rows):
        for col_idx, cell_text in enumerate(row_data):
            cell = table.cell(row_idx + 1, col_idx)
            cell.text = cell_text
            p = cell.text_frame.paragraphs[0]
            p.font.size = Pt(11)
            p.alignment = PP_ALIGN.CENTER
            if row_idx % 2 == 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = Colors.BG_LIGHT

    # 发展战略
    add_text_box(slide, Inches(0.5), Inches(3.8), Inches(12), Inches(0.4),
                 "发展战略", font_size=Pt(14), font_color=Colors.SUCCESS, bold=True)

    strategies = [
        ("短期（1年）", "深耕检察行业，打造标杆案例"),
        ("中期（2年）", "拓展公安、法院市场"),
        ("长期（3年）", "成为政法行业信息化领军企业")
    ]

    for i, (period, strategy) in enumerate(strategies):
        left = Inches(0.5 + i * 4)
        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, Inches(4.3), Inches(3.8), Inches(1.2)
        )
        set_shape_fill(box, Colors.SUCCESS if i == 2 else Colors.ACCENT if i == 1 else Colors.PRIMARY)
        set_shape_line(box)
        add_text_box(slide, left, Inches(4.4), Inches(3.8), Inches(0.4),
                     period, font_size=Pt(13), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)
        add_text_box(slide, left, Inches(4.8), Inches(3.6), Inches(0.6),
                     strategy, font_size=Pt(11), font_color=Colors.WHITE,
                     alignment=PP_ALIGN.CENTER)


def create_scenario_slide(prs):
    """项目应用 - 应用场景"""
    slide = create_content_slide(prs, "典型应用场景")

    scenarios = [
        ("场景一", "案件办理全流程管理", [
            "从案件受理到结案归档全程线上化",
            "自动关联文书、证据、审批节点",
            "实时追踪案件状态与办理进度"
        ], Colors.PRIMARY),
        ("场景二", "智能预警监控", [
            "期限预警：案件、法定期限超期提醒",
            "程序预警：审批节点缺失提醒",
            "质量预警：文书异常、要素缺失提醒"
        ], Colors.ACCENT),
        ("场景三", "案件质量评查", [
            "自动评查：覆盖全部案件要素",
            "智能打分：多维度加权评分",
            "报告生成：自动出具评查结论"
        ], Colors.SUCCESS)
    ]

    for i, (num, title, points, color) in enumerate(scenarios):
        left = Inches(0.5 + i * 4.1)

        # 场景编号
        num_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, Inches(1.4), Inches(1.2), Inches(0.4)
        )
        set_shape_fill(num_box, color)
        set_shape_line(num_box)
        add_text_box(slide, left, Inches(1.45), Inches(1.2), Inches(0.35),
                     num, font_size=Pt(12), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)

        # 标题
        add_text_box(slide, left + Inches(1.3), Inches(1.45), Inches(2.6), Inches(0.4),
                     title, font_size=Pt(14), font_color=color, bold=True)

        # 内容框
        content_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, Inches(1.95), Inches(3.9), Inches(2.5)
        )
        set_shape_fill(content_box, Colors.BG_LIGHT)
        set_shape_line(content_box, color, Pt(1.5))

        # 内容
        txBox = slide.shapes.add_textbox(left + Inches(0.2), Inches(2.1), Inches(3.5), Inches(2.2))
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, point in enumerate(points):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + point
            p.font.size = Pt(12)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(10)


def create_effect_slide(prs):
    """项目应用 - 应用效果"""
    slide = create_content_slide(prs, "试点应用成效")

    # 应用数据
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(6), Inches(0.4),
                 "应用数据", font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    stats = [
        ("3家", "试点检察院"),
        ("5000+件", "接入案件数"),
        ("15000+份", "文书处理量"),
        ("2000+次", "预警触发")
    ]

    for i, (num, label) in enumerate(stats):
        col = i % 2
        row = i // 2
        left = Inches(0.5 + col * 3)
        top = Inches(1.9 + row * 1)

        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(2.8), Inches(0.9)
        )
        set_shape_fill(box, Colors.BG_LIGHT)
        set_shape_line(box, Colors.PRIMARY, Pt(1))
        add_text_box(slide, left, top + Inches(0.1), Inches(2.8), Inches(0.5),
                     num, font_size=Pt(24), font_color=Colors.PRIMARY, bold=True,
                     alignment=PP_ALIGN.CENTER)
        add_text_box(slide, left, top + Inches(0.55), Inches(2.8), Inches(0.3),
                     label, font_size=Pt(11), font_color=Colors.TEXT_SECONDARY,
                     alignment=PP_ALIGN.CENTER)

    # 量化效益
    add_text_box(slide, Inches(6.8), Inches(1.4), Inches(6), Inches(0.4),
                 "量化效益", font_size=Pt(16), font_color=Colors.SUCCESS, bold=True)

    benefits = [
        ("30%+", "案件办理效率提升"),
        ("50%+", "文书处理时间减少"),
        ("80%+", "超期办案率降低"),
        ("60%+", "评查人力成本节省")
    ]

    for i, (num, label) in enumerate(benefits):
        col = i % 2
        row = i // 2
        left = Inches(6.8 + col * 3)
        top = Inches(1.9 + row * 1)

        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(2.8), Inches(0.9)
        )
        set_shape_fill(box, Colors.SUCCESS)
        set_shape_line(box)
        add_text_box(slide, left, top + Inches(0.1), Inches(2.8), Inches(0.5),
                     num, font_size=Pt(24), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)
        add_text_box(slide, left, top + Inches(0.55), Inches(2.8), Inches(0.3),
                     label, font_size=Pt(11), font_color=Colors.WHITE,
                     alignment=PP_ALIGN.CENTER)


def create_feedback_slide(prs):
    """项目应用 - 用户反馈"""
    slide = create_content_slide(prs, "用户评价与行业认可")

    # 用户评价
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(6), Inches(0.4),
                 "用户评价", font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    quotes = [
        "\"系统大大减轻了我们的工作负担，预警功能非常实用\"",
        "\"文书智能处理功能准确率高，为我们节省了大量录入时间\"",
        "\"评查报告自动生成，客观公正，值得推广\""
    ]

    for i, quote in enumerate(quotes):
        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.5), Inches(1.9 + i * 0.9), Inches(6), Inches(0.8)
        )
        set_shape_fill(box, Colors.BG_LIGHT)
        set_shape_line(box, Colors.ACCENT, Pt(1))
        add_text_box(slide, Inches(0.7), Inches(2.0 + i * 0.9), Inches(5.6), Inches(0.6),
                     quote, font_size=Pt(11), font_color=Colors.TEXT_PRIMARY)

    # 行业认可
    add_text_box(slide, Inches(6.8), Inches(1.4), Inches(6), Inches(0.4),
                 "行业认可", font_size=Pt(16), font_color=Colors.SUCCESS, bold=True)

    recognitions = [
        "入选省级智慧检务优秀案例",
        "获得最高检信息化部门关注",
        "多家兄弟单位前来参观学习"
    ]

    for i, recognition in enumerate(recognitions):
        icon = slide.shapes.add_shape(
            MSO_SHAPE.OVAL, Inches(6.8), Inches(1.95 + i * 0.7), Inches(0.3), Inches(0.3)
        )
        set_shape_fill(icon, Colors.SUCCESS)
        set_shape_line(icon)
        add_text_box(slide, Inches(7.2), Inches(1.95 + i * 0.7), Inches(5.3), Inches(0.5),
                     recognition, font_size=Pt(13), font_color=Colors.TEXT_PRIMARY)


def create_social_value_slide(prs):
    """社会价值"""
    slide = create_content_slide(prs, "社会价值与长远意义")

    values = [
        ("赋能司法效能提升", [
            "提高案件办理效率，保障司法公正",
            "规范执法程序，减少人为差错",
            "推进阳光司法，增强司法公信力"
        ], Colors.PRIMARY),
        ("优化公共服务供给", [
            "减轻检察官工作负担，提升职业满意度",
            "加快案件流转，保障当事人合法权益",
            "促进司法资源优化配置"
        ], Colors.ACCENT),
        ("促进就业与人才培养", [
            "带动法律科技人才培养",
            "创造技术岗位就业机会",
            "推动产学研深度合作"
        ], Colors.SUCCESS),
        ("助力数字中国建设", [
            "推动政法系统数字化转型",
            "探索智慧司法中国方案",
            "为社会治理现代化贡献力量"
        ], Colors.WARNING)
    ]

    for i, (title, points, color) in enumerate(values):
        row = i // 2
        col = i % 2
        left = Inches(0.5 + col * 6.3)
        top = Inches(1.4 + row * 2)

        # 标题框
        title_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(6), Inches(0.45)
        )
        set_shape_fill(title_box, color)
        set_shape_line(title_box)
        tf = title_box.text_frame
        tf.paragraphs[0].text = title
        tf.paragraphs[0].font.color.rgb = Colors.WHITE
        tf.paragraphs[0].font.bold = True
        tf.paragraphs[0].font.size = Pt(14)

        # 内容
        txBox = slide.shapes.add_textbox(left, top + Inches(0.55), Inches(6), Inches(1.3))
        tf = txBox.text_frame
        tf.word_wrap = True
        for j, point in enumerate(points):
            if j == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = "• " + point
            p.font.size = Pt(11)
            p.font.name = "微软雅黑"
            p.font.color.rgb = Colors.TEXT_PRIMARY
            p.space_after = Pt(4)


def create_team_slide(prs):
    """团队介绍"""
    slide = create_content_slide(prs, "核心团队")

    # 团队构成
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(6), Inches(0.4),
                 "团队构成", font_size=Pt(16), font_color=Colors.PRIMARY, bold=True)

    members = [
        ("技术负责人", "1人", "计算机博士，NLP领域专家"),
        ("产品经理", "1人", "法律+计算机复合背景"),
        ("开发工程师", "X人", "Java/前端/AI方向"),
        ("测试工程师", "X人", "质量保障"),
        ("法律顾问", "1人", "资深检察官（指导）")
    ]

    for i, (role, count, background) in enumerate(members):
        row = i // 2
        col = i % 2
        left = Inches(0.5 + col * 3)
        top = Inches(1.9 + row * 0.8)

        box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, left, top, Inches(2.8), Inches(0.7)
        )
        set_shape_fill(box, Colors.BG_LIGHT)
        set_shape_line(box, Colors.PRIMARY, Pt(1))

        add_text_box(slide, left + Inches(0.1), top + Inches(0.1), Inches(2.6), Inches(0.3),
                     f"{role} {count}", font_size=Pt(12), font_color=Colors.PRIMARY, bold=True)
        add_text_box(slide, left + Inches(0.1), top + Inches(0.4), Inches(2.6), Inches(0.25),
                     background, font_size=Pt(10), font_color=Colors.TEXT_SECONDARY)

    # 团队优势
    add_text_box(slide, Inches(6.8), Inches(1.4), Inches(6), Inches(0.4),
                 "团队优势", font_size=Pt(16), font_color=Colors.ACCENT, bold=True)

    advantages = [
        ("跨学科背景", "法律+技术深度融合"),
        ("实战经验", "多名成员有政法行业经验"),
        ("持续创新", "保持技术前瞻性")
    ]

    for i, (title, desc) in enumerate(advantages):
        top = Inches(1.9 + i * 0.9)

        icon = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, Inches(6.8), top, Inches(0.4), Inches(0.4)
        )
        set_shape_fill(icon, Colors.ACCENT)
        set_shape_line(icon)
        add_text_box(slide, Inches(6.8), top + Inches(0.05), Inches(0.4), Inches(0.35),
                     "✓", font_size=Pt(14), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)

        add_text_box(slide, Inches(7.3), top, Inches(2), Inches(0.4),
                     title, font_size=Pt(13), font_color=Colors.TEXT_PRIMARY, bold=True)
        add_text_box(slide, Inches(7.3), top + Inches(0.4), Inches(5), Inches(0.4),
                     desc, font_size=Pt(11), font_color=Colors.TEXT_SECONDARY)


def create_future_slide(prs):
    """未来展望"""
    slide = create_content_slide(prs, "未来发展规划")

    # 短期目标
    add_text_box(slide, Inches(0.5), Inches(1.4), Inches(4), Inches(0.4),
                 "短期目标（1年内）", font_size=Pt(14), font_color=Colors.PRIMARY, bold=True)

    short_goals = [
        "完成产品标准化与模块化",
        "扩大试点范围至10家检察院",
        "获得软件产品认证"
    ]

    for i, goal in enumerate(short_goals):
        add_text_box(slide, Inches(0.7), Inches(1.9 + i * 0.45), Inches(3.8), Inches(0.4),
                     "• " + goal, font_size=Pt(12), font_color=Colors.TEXT_PRIMARY)

    # 技术迭代
    add_text_box(slide, Inches(4.5), Inches(1.4), Inches(4), Inches(0.4),
                 "技术迭代方向", font_size=Pt(14), font_color=Colors.ACCENT, bold=True)

    tech_goals = [
        "引入更多大模型能力",
        "优化OCR与NLP算法",
        "提升知识图谱覆盖度"
    ]

    for i, goal in enumerate(tech_goals):
        add_text_box(slide, Inches(4.7), Inches(1.9 + i * 0.45), Inches(3.8), Inches(0.4),
                     "• " + goal, font_size=Pt(12), font_color=Colors.TEXT_PRIMARY)

    # 市场拓展
    add_text_box(slide, Inches(8.5), Inches(1.4), Inches(4.5), Inches(0.4),
                 "市场拓展计划", font_size=Pt(14), font_color=Colors.SUCCESS, bold=True)

    market_goals = [
        ("2026年", "覆盖50家检察院"),
        ("2027年", "拓展至公安、法院市场"),
        ("2028年", "成为政法行业头部供应商")
    ]

    for i, (year, goal) in enumerate(market_goals):
        top = Inches(1.9 + i * 0.7)

        year_box = slide.shapes.add_shape(
            MSO_SHAPE.ROUNDED_RECTANGLE, Inches(8.5), top, Inches(0.9), Inches(0.4)
        )
        set_shape_fill(year_box, Colors.SUCCESS)
        set_shape_line(year_box)
        add_text_box(slide, Inches(8.5), top + Inches(0.05), Inches(0.9), Inches(0.35),
                     year, font_size=Pt(10), font_color=Colors.WHITE, bold=True,
                     alignment=PP_ALIGN.CENTER)

        add_text_box(slide, Inches(9.5), top, Inches(3.3), Inches(0.5),
                     goal, font_size=Pt(12), font_color=Colors.TEXT_PRIMARY)

    # 长远愿景
    vision_box = slide.shapes.add_shape(
        MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.5), Inches(4.2), Inches(12.5), Inches(1.2)
    )
    set_shape_fill(vision_box, Colors.PRIMARY)
    set_shape_line(vision_box)

    add_text_box(slide, Inches(0.5), Inches(4.35), Inches(12.5), Inches(0.4),
                 "长远愿景", font_size=Pt(14), font_color=Colors.PRIMARY_LIGHTER, bold=True,
                 alignment=PP_ALIGN.CENTER)

    add_text_box(slide, Inches(0.5), Inches(4.75), Inches(12.5), Inches(0.5),
                 "打造最专业的政法行业智慧化管理平台，以技术赋能司法，以创新守护公正",
                 font_size=Pt(16), font_color=Colors.WHITE, alignment=PP_ALIGN.CENTER)


def create_thanks_slide(prs):
    """结束页"""
    slide_layout = prs.slide_layouts[6]
    slide = prs.slides.add_slide(slide_layout)

    # 深色背景
    background = slide.shapes.add_shape(
        MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, prs.slide_height
    )
    set_shape_fill(background, Colors.BG_DARK)
    set_shape_line(background)

    # 装饰圆形
    circle1 = slide.shapes.add_shape(
        MSO_SHAPE.OVAL, Inches(-1), Inches(3), Inches(4), Inches(4)
    )
    set_shape_fill(circle1, RGBColor(0x25, 0x63, 0xEB))
    set_shape_line(circle1)

    circle2 = slide.shapes.add_shape(
        MSO_SHAPE.OVAL, Inches(10), Inches(-0.5), Inches(2), Inches(2)
    )
    set_shape_fill(circle2, RGBColor(0x3B, 0x82, 0xF6))
    set_shape_line(circle2)

    # 感谢语
    add_text_box(slide, Inches(0), Inches(2.3), Inches(13.33), Inches(1),
                 "感谢聆听", font_size=Pt(60), font_color=Colors.WHITE, bold=True,
                 alignment=PP_ALIGN.CENTER)

    # 项目名称
    add_text_box(slide, Inches(0), Inches(3.5), Inches(13.33), Inches(0.5),
                 "「检管家」案件全流程智慧化管理平台",
                 font_size=Pt(20), font_color=Colors.PRIMARY_LIGHTER,
                 alignment=PP_ALIGN.CENTER)

    # 汇报人
    add_text_box(slide, Inches(0), Inches(4.3), Inches(13.33), Inches(0.4),
                 "汇报人：XXX",
                 font_size=Pt(16), font_color=Colors.TEXT_MUTED,
                 alignment=PP_ALIGN.CENTER)


def main():
    """主函数"""
    # 创建演示文稿
    prs = Presentation()
    prs.slide_width = Inches(13.333)  # 16:9 宽度
    prs.slide_height = Inches(7.5)    # 16:9 高度

    print("开始生成PPT...")

    # 封面
    create_cover_slide(prs)
    print("[OK] 封面页")

    # 一、项目背景
    create_section_slide(prs, "一", "项目背景")
    create_pain_points_slide(prs)
    print("[OK] 项目背景")
    create_policy_slide(prs)

    # 二、项目整体情况
    create_section_slide(prs, "二", "项目整体情况介绍")
    create_overview_slide(prs)
    print("[OK] 项目整体情况")
    create_progress_slide(prs)

    # 三、核心技术
    create_section_slide(prs, "三", "核心技术")
    create_architecture_slide(prs)
    print("[OK] 核心技术")
    create_ai_tech_slide(prs)
    create_rule_engine_slide(prs)
    create_innovation_slide(prs)

    # 四、商业模式
    create_section_slide(prs, "四", "商业模式")
    create_market_slide(prs)
    print("[OK] 商业模式")
    create_pricing_slide(prs)
    create_finance_slide(prs)

    # 五、项目应用
    create_section_slide(prs, "五", "项目应用")
    create_scenario_slide(prs)
    print("[OK] 项目应用")
    create_effect_slide(prs)
    create_feedback_slide(prs)

    # 六、社会价值
    create_section_slide(prs, "六", "社会价值")
    create_social_value_slide(prs)
    print("[OK] 社会价值")

    # 七、团队介绍
    create_section_slide(prs, "七", "团队介绍")
    create_team_slide(prs)
    print("[OK] 团队介绍")

    # 八、未来展望
    create_section_slide(prs, "八", "未来展望")
    create_future_slide(prs)
    print("[OK] 未来展望")

    # 结束页
    create_thanks_slide(prs)
    print("[OK] 结束页")

    # 保存
    output_path = os.path.join(os.path.dirname(__file__), "检管家项目答辩PPT.pptx")
    prs.save(output_path)
    print(f"\nPPT生成完成！")
    print(f"文件路径：{output_path}")
    print(f"共计 {len(prs.slides)} 页")


if __name__ == "__main__":
    main()
