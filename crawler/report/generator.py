"""
报告生成器 - 生成平台需求调研报告
"""
import pandas as pd
from datetime import datetime
from typing import Dict, List, Any
from pathlib import Path
from core.database import db, exporter
from loguru import logger
from config.settings import config


class ReportGenerator:
    """需求调研报告生成器"""
    
    def __init__(self):
        self.output_dir = config.OUTPUT_DIR
        self.template_dir = Path(__file__).parent.parent / "templates"
    
    def generate_full_report(self) -> Dict[str, str]:
        """生成完整的需求调研报告"""
        logger.info("开始生成需求调研报告...")
        
        files = {}
        
        # 1. 数据概览报告
        files['overview'] = self._generate_overview_report()
        
        # 2. 法律法规分析报告
        files['regulations'] = self._generate_regulation_report()
        
        # 3. 典型案例分析报告
        files['cases'] = self._generate_case_report()
        
        # 4. 案件流程规范报告
        files['procedures'] = self._generate_procedure_report()
        
        # 5. 综合需求调研报告（Excel多Sheet）
        files['requirements'] = self._generate_requirements_report()
        
        # 6. 数据统计分析
        files['statistics'] = self._generate_statistics_report()
        
        logger.info(f"报告生成完成，共 {len(files)} 个文件")
        return files
    
    def _generate_overview_report(self) -> str:
        """数据概览报告"""
        logger.info("生成数据概览报告...")
        
        sql = """
        SELECT 
            '法律法规' as category,
            COUNT(*) as total,
            COUNT(DISTINCT regulation_type) as type_count,
            MIN(crawl_time) as first_crawl,
            MAX(crawl_time) as last_crawl
        FROM legal_regulation WHERE deleted = 0
        UNION ALL
        SELECT 
            '典型案例' as category,
            COUNT(*) as total,
            COUNT(DISTINCT case_type) as type_count,
            MIN(crawl_time) as first_crawl,
            MAX(crawl_time) as last_crawl
        FROM typical_case WHERE deleted = 0
        UNION ALL
        SELECT 
            '流程规范' as category,
            COUNT(*) as total,
            COUNT(DISTINCT category) as type_count,
            MIN(crawl_time) as first_crawl,
            MAX(crawl_time) as last_crawl
        FROM case_procedure_spec WHERE deleted = 0
        UNION ALL
        SELECT 
            '文书规范' as category,
            COUNT(*) as total,
            COUNT(DISTINCT category) as type_count,
            MIN(crawl_time) as first_crawl,
            MAX(crawl_time) as last_crawl
        FROM case_document_spec WHERE deleted = 0
        """
        
        try:
            df = db.to_dataframe(sql)
            filepath = exporter.export_to_excel(
                df.to_dict('records'),
                "数据概览报告",
                "概览"
            )
            return filepath
        except Exception as e:
            logger.error(f"生成概览报告失败: {e}")
            return ""
    
    def _generate_regulation_report(self) -> str:
        """法律法规分析报告"""
        logger.info("生成法律法规分析报告...")
        
        # 1. 按类型统计
        sql_type = """
        SELECT 
            regulation_type as '法规类型',
            COUNT(*) as '数量',
            GROUP_CONCAT(DISTINCT category SEPARATOR '; ') as '涉及领域'
        FROM legal_regulation 
        WHERE deleted = 0
        GROUP BY regulation_type
        ORDER BY COUNT(*) DESC
        """
        
        # 2. 法规列表
        sql_list = """
        SELECT 
            title as '标题',
            regulation_type as '类型',
            category as '领域',
            issue_dept as '发布部门',
            DATE_FORMAT(issue_date, '%Y-%m-%d') as '发布日期',
            document_no as '文号',
            source_url as '来源链接',
            DATE_FORMAT(crawl_time, '%Y-%m-%d') as '爬取时间'
        FROM legal_regulation
        WHERE deleted = 0
        ORDER BY issue_date DESC
        """
        
        # 3. 按领域分类
        sql_category = """
        SELECT 
            category as '领域',
            COUNT(*) as '数量'
        FROM legal_regulation
        WHERE deleted = 0 AND category IS NOT NULL
        GROUP BY category
        ORDER BY COUNT(*) DESC
        """
        
        try:
            sheets = {
                '按类型统计': db.to_dataframe(sql_type).to_dict('records'),
                '按领域统计': db.to_dataframe(sql_category).to_dict('records'),
                '法规详细列表': db.to_dataframe(sql_list).to_dict('records')
            }
            
            filepath = exporter.export_multi_sheets_excel(
                sheets, "法律法规分析报告"
            )
            return filepath
        except Exception as e:
            logger.error(f"生成法律法规报告失败: {e}")
            return ""
    
    def _generate_case_report(self) -> str:
        """典型案例分析报告"""
        logger.info("生成典型案例分析报告...")
        
        # 1. 案例类型统计
        sql_type = """
        SELECT 
            case_type as '案例类型',
            COUNT(*) as '数量'
        FROM typical_case
        WHERE deleted = 0
        GROUP BY case_type
        ORDER BY COUNT(*) DESC
        """
        
        # 2. 案例详细列表
        sql_list = """
        SELECT 
            case_title as '案例标题',
            case_type as '类型',
            case_category as '分类',
            court as '审理法院',
            judge_name as '审判长/承办检察官',
            defendant as '被告人',
            DATE_FORMAT(publish_date, '%Y-%m-%d') as '发布日期',
            case_cause as '案由',
            facts as '案件事实',
            judgment_result as '裁判结果',
            legal_basis as '法律依据',
            case_highlight as '案例亮点',
            case_significance as '典型意义',
            source_url as '来源链接',
            tags as '标签'
        FROM typical_case
        WHERE deleted = 0
        ORDER BY publish_date DESC
        """
        
        # 3. 案由统计
        sql_cause = """
        SELECT 
            case_cause as '案由',
            COUNT(*) as '数量'
        FROM typical_case
        WHERE deleted = 0 AND case_cause IS NOT NULL AND case_cause != ''
        GROUP BY case_cause
        ORDER BY COUNT(*) DESC
        LIMIT 20
        """
        
        try:
            sheets = {
                '案例类型统计': db.to_dataframe(sql_type).to_dict('records'),
                '案由TOP20': db.to_dataframe(sql_cause).to_dict('records'),
                '案例详细列表': db.to_dataframe(sql_list).to_dict('records')
            }
            
            filepath = exporter.export_multi_sheets_excel(
                sheets, "典型案例分析报告"
            )
            return filepath
        except Exception as e:
            logger.error(f"生成典型案例报告失败: {e}")
            return ""
    
    def _generate_procedure_report(self) -> str:
        """案件流程规范报告"""
        logger.info("生成案件流程规范报告...")
        
        # 1. 流程节点列表
        sql_nodes = """
        SELECT 
            procedure_code as '节点编码',
            procedure_name as '节点名称',
            category as '案件类别',
            stage as '所属阶段',
            order_index as '排序',
            description as '节点描述',
            legal_basis as '法律依据',
            required_documents as '必需文书',
            time_limit_days as '法定时限(天)',
            time_limit_basis as '时限依据',
            responsible_role as '责任主体',
            key_points as '关键要点',
            common_problems as '常见问题'
        FROM case_procedure_spec
        WHERE deleted = 0
        ORDER BY category, stage, order_index
        """
        
        # 2. 按阶段统计
        sql_stage = """
        SELECT 
            stage as '阶段',
            COUNT(*) as '节点数量'
        FROM case_procedure_spec
        WHERE deleted = 0
        GROUP BY stage
        ORDER BY MIN(order_index)
        """
        
        # 3. 文档规范
        sql_docs = """
        SELECT 
            document_code as '文书编码',
            document_name as '文书名称',
            category as '文书类别',
            sub_category as '子类别',
            applicable_stage as '适用阶段',
            description as '描述',
            legal_basis as '法律依据',
            required_fields as '必需字段',
            key_points as '撰写要点',
            common_errors as '常见错误'
        FROM case_document_spec
        WHERE deleted = 0
        ORDER BY category, order_index
        """
        
        try:
            sheets = {
                '流程节点明细': db.to_dataframe(sql_nodes).to_dict('records'),
                '阶段统计': db.to_dataframe(sql_stage).to_dict('records'),
                '文书规范': db.to_dataframe(sql_docs).to_dict('records')
            }
            
            filepath = exporter.export_multi_sheets_excel(
                sheets, "案件流程与文书规范报告"
            )
            return filepath
        except Exception as e:
            logger.error(f"生成流程规范报告失败: {e}")
            return ""
    
    def _generate_requirements_report(self) -> str:
        """生成综合需求调研报告（平台需求分析）"""
        logger.info("生成平台需求调研报告...")
        
        # 基于爬取的数据分析平台需求
        data = self._analyze_requirements()
        
        # 生成多个sheet
        sheets = {
            '需求分析摘要': data['summary'],
            '功能需求': data['functional_reqs'],
            '数据需求': data['data_reqs'],
            '法规知识库需求': data['law_reqs'],
            '案例库需求': data['case_reqs'],
            '流程引擎需求': data['workflow_reqs'],
            '智能辅助需求': data['ai_reqs']
        }
        
        filepath = exporter.export_multi_sheets_excel(
            sheets, "青朗法治平台需求调研报告"
        )
        return filepath
    
    def _analyze_requirements(self) -> Dict[str, List[Dict]]:
        """分析需求"""
        
        # 1. 获取数据统计
        reg_stats = db.fetch_one("""
            SELECT COUNT(*) as total,
                   COUNT(DISTINCT regulation_type) as types,
                   COUNT(DISTINCT category) as categories
            FROM legal_regulation WHERE deleted = 0
        """) or {}
        
        case_stats = db.fetch_one("""
            SELECT COUNT(*) as total,
                   COUNT(DISTINCT case_type) as types,
                   COUNT(DISTINCT case_cause) as causes
            FROM typical_case WHERE deleted = 0
        """) or {}
        
        proc_stats = db.fetch_one("""
            SELECT COUNT(*) as total,
                   COUNT(DISTINCT stage) as stages,
                   COUNT(DISTINCT category) as categories
            FROM case_procedure_spec WHERE deleted = 0
        """) or {}
        
        # 2. 需求分析
        summary = [{
            '模块': '法律法规知识库',
            '数据量': reg_stats.get('total', 0),
            '类型数': reg_stats.get('types', 0),
            '领域数': reg_stats.get('categories', 0),
            '需求优先级': '高',
            '说明': '支撑法规查询、引用、关联分析'
        }]
        
        summary.append({
            '模块': '典型案例库',
            '数据量': case_stats.get('total', 0),
            '类型数': case_stats.get('types', 0),
            '案由数': case_stats.get('causes', 0),
            '需求优先级': '高',
            '说明': '支撑案例检索、类案推送、量刑参考'
        })
        
        summary.append({
            '模块': '案件流程引擎',
            '数据量': proc_stats.get('total', 0),
            '阶段数': proc_stats.get('stages', 0),
            '类别数': proc_stats.get('categories', 0),
            '需求优先级': '高',
            '说明': '支撑案件生命周期管理、期限预警、节点控制'
        })
        
        # 3. 功能需求
        functional_reqs = [
            {'模块': '案件管理', '功能点': '案件基本信息维护', '优先级': '高', '数据来源': 'case_info'},
            {'模块': '案件管理', '功能点': '案件生命周期跟踪', '优先级': '高', '数据来源': 'case_procedure_spec'},
            {'模块': '案件管理', '功能点': '时间节点提醒', '优先级': '高', '数据来源': 'case_deadline'},
            {'模块': '知识库', '功能点': '法律法规检索', '优先级': '高', '数据来源': 'legal_regulation'},
            {'模块': '知识库', '功能点': '案例检索与对比', '优先级': '高', '数据来源': 'typical_case'},
            {'模块': '知识库', '功能点': '文书模板管理', '优先级': '中', '数据来源': 'case_document_spec'},
            {'模块': '智能辅助', '功能点': '案卡自动回填', '优先级': '高', '数据来源': 'legal_document'},
            {'模块': '智能辅助', '功能点': '质量检查', '优先级': '高', '数据来源': 'quality_rule'},
            {'模块': '智能辅助', '功能点': '智能预评估', '优先级': '中', '数据来源': 'pre_evaluation_task'},
            {'模块': '统计考核', '功能点': '质量统计分析', '优先级': '中', '数据来源': 'quality_statistics'},
            {'模块': '统计考核', '功能点': '办案效率统计', '优先级': '中', '数据来源': 'case_statistics'},
        ]
        
        # 4. 数据需求
        data_reqs = [
            {'数据类型': '法律法规', '字段要求': '标题、文号、发布部门、生效日期、全文内容', '来源': '爬虫采集', '更新频率': '每日'},
            {'数据类型': '典型案例', '字段要求': '案件编号、案由、案情、裁判结果、法律依据', '来源': '爬虫采集', '更新频率': '每周'},
            {'数据类型': '流程规范', '字段要求': '节点编码、节点名称、时限、责任主体、关键要点', '来源': '爬虫采集', '更新频率': '每月'},
            {'数据类型': '文书规范', '字段要求': '文书名称、适用阶段、格式要求、必需字段', '来源': '爬虫采集', '更新频率': '每月'},
            {'数据类型': '案件数据', '字段要求': '案件基本信息、当事人、办案人、时间节点', '来源': '业务系统', '更新频率': '实时'},
        ]
        
        # 5. 法规知识库需求
        law_reqs = [
            {'需求项': '法规分类体系', '说明': '按法律部门、效力层级、业务领域多维度分类', '优先级': '高'},
            {'需求项': '全文检索', '说明': '支持标题、正文、关键词的模糊搜索', '优先级': '高'},
            {'需求项': '法条引用', '说明': '支持法条的精确引用和关联案例', '优先级': '高'},
            {'需求项': '时效性管理', '说明': '标识法规失效、修订、废止状态', '优先级': '中'},
            {'需求项': '版本对比', '说明': '支持法规不同版本的差异对比', '优先级': '中'},
            {'需求项': '知识图谱', '说明': '构建法规、案例、流程的关联关系', '优先级': '低'},
        ]
        
        # 6. 案例库需求
        case_reqs = [
            {'需求项': '案例分类体系', '说明': '按案由、罪名、审理法院等多维度分类', '优先级': '高'},
            {'需求项': '案例检索', '说明': '支持全文检索、高级检索（案由、法院、年份）', '优先级': '高'},
            {'需求项': '类案推送', '说明': '基于案由相似度推送相关案例', '优先级': '高'},
            {'需求项': '案例详情', '说明': '展示案例基本信息、事实、裁判理由、结果', '优先级': '高'},
            {'需求项': '案例评析', '说明': '对案例进行深度分析和要点提取', '优先级': '中'},
            {'需求项': '案例对比', '说明': '支持多个案例的横向对比分析', '优先级': '中'},
        ]
        
        # 7. 流程引擎需求
        workflow_reqs = [
            {'需求项': '流程定义', '说明': '可视化配置案件流程节点和流转规则', '优先级': '高'},
            {'需求项': '期限管理', '说明': '自动计算各节点法定时限和提醒', '优先级': '高'},
            {'需求项': '节点跟踪', '说明': '实时跟踪案件当前所处阶段', '优先级': '高'},
            {'需求项': '超期预警', '推送方式': '系统消息、待办提醒', '优先级': '高'},
            {'需求项': '流程回退', '说明': '支持流程节点的回退和重新处理', '优先级': '中'},
            {'需求项': '流程监控', '说明': '可视化展示各案件进度和阶段分布', '优先级': '中'},
        ]
        
        # 8. 智能辅助需求
        ai_reqs = [
            {'需求项': '案卡自动回填', '说明': '从法律文书中提取信息自动填充案卡', '优先级': '高'},
            {'需求项': '文书智能生成', '说明': '基于模板和案件信息智能生成文书', '优先级': '高'},
            {'需求项': '质量自动检查', '说明': '基于规则自动检查案件质量问题', '优先级': '高'},
            {'需求项': '智能预评估', '说明': '对案件质量进行预评估和风险提示', '优先级': '中'},
            {'需求项': '智能推荐', '说明': '智能推荐相关法规、案例、文书模板', '优先级': '中'},
            {'需求项': 'NLP提取', '说明': '从非结构化文本中提取关键信息', '优先级': '中'},
        ]
        
        return {
            'summary': summary,
            'functional_reqs': functional_reqs,
            'data_reqs': data_reqs,
            'law_reqs': law_reqs,
            'case_reqs': case_reqs,
            'workflow_reqs': workflow_reqs,
            'ai_reqs': ai_reqs
        }
    
    def _generate_statistics_report(self) -> str:
        """生成统计数据报告"""
        logger.info("生成统计数据报告...")
        
        stats = []
        
        # 爬取任务统计
        task_stats = db.fetch_all("""
            SELECT 
                task_type as '任务类型',
                COUNT(*) as '执行次数',
                AVG(TIMESTAMPDIFF(SECOND, start_time, end_time)) as '平均耗时(秒)',
                SUM(success_count) as '成功总数',
                SUM(fail_count) as '失败总数',
                AVG(success_count / NULLIF(total_count, 0) * 100) as '成功率(%)'
            FROM crawl_task_log
            WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
            GROUP BY task_type
        """)
        
        stats.extend(task_stats or [])
        
        if stats:
            df = pd.DataFrame(stats)
            filepath = exporter.export_to_excel(
                df.to_dict('records'),
                "爬取任务统计",
                "统计"
            )
            return filepath
        
        return ""
    
    def generate_markdown_report(self) -> str:
        """生成Markdown格式报告"""
        logger.info("生成Markdown报告...")
        
        md_content = []
        md_content.append("# 青朗法治平台 - 需求调研报告")
        md_content.append(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        md_content.append(f"**数据来源**: 最高人民检察院官网 (www.spp.gov.cn)")
        md_content.append("---")
        
        # 1. 概述
        md_content.append("## 一、调研概述")
        md_content.append("本次调研通过爬取最高人民检察院官网数据，收集了法律法规、典型案例、案件流程规范等信息。")
        
        # 2. 数据统计
        md_content.append("## 二、数据统计")
        
        # 获取统计数据
        reg_count = db.fetch_one("SELECT COUNT(*) as cnt FROM legal_regulation WHERE deleted=0") or {'cnt': 0}
        case_count = db.fetch_one("SELECT COUNT(*) as cnt FROM typical_case WHERE deleted=0") or {'cnt': 0}
        proc_count = db.fetch_one("SELECT COUNT(*) as cnt FROM case_procedure_spec WHERE deleted=0") or {'cnt': 0}
        
        md_content.append(f"- **法律法规**: {reg_count.get('cnt', 0)} 条")
        md_content.append(f"- **典型案例**: {case_count.get('cnt', 0)} 个")
        md_content.append(f"- **流程规范**: {proc_count.get('cnt', 0)} 个节点")
        
        # 3. 核心需求
        md_content.append("## 三、平台核心需求")
        md_content.append("### 3.1 法律法规知识库")
        md_content.append("- 支持法律法规的分类存储和全文检索")
        md_content.append("- 提供法条引用和关联案例")
        md_content.append("- 实现法规时效性管理和版本控制")
        
        md_content.append("### 3.2 典型案例库")
        md_content.append("- 典型案例的存储和分类管理")
        md_content.append("- 支持案由、法院、年份等多维度检索")
        md_content.append("- 实现类案推送和对比分析")
        
        md_content.append("### 3.3 案件流程引擎")
        md_content.append("- 可视化的案件生命周期管理")
        md_content.append("- 自动计算各节点法定时限")
        md_content.append("- 超期预警和待办提醒")
        
        md_content.append("### 3.4 智能辅助系统")
        md_content.append("- 案卡信息自动提取和回填")
        md_content.append("- 文书智能生成和模板管理")
        md_content.append("- 案件质量自动检查")
        md_content.append("- 智能预评估和风险提示")
        
        # 保存文件
        filepath = self.output_dir / "需求调研报告.md"
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write('\n'.join(md_content))
        
        logger.info(f"Markdown报告已生成: {filepath}")
        return str(filepath)


# 全局报告生成器
report_generator = ReportGenerator()
