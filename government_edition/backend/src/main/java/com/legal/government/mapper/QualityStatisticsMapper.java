package com.legal.government.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 质量统计Mapper接口
 */
@Mapper
public interface QualityStatisticsMapper {

    /**
     * 获取质量评分统计
     */
    @Select("SELECT " +
            "AVG(total_score) as avgScore, " +
            "AVG(procedure_score) as avgProcedureScore, " +
            "AVG(document_score) as avgDocumentScore, " +
            "AVG(evidence_score) as avgEvidenceScore, " +
            "AVG(law_score) as avgLawScore, " +
            "COUNT(CASE WHEN total_score >= 90 THEN 1 END) as excellentCount, " +
            "COUNT(CASE WHEN total_score >= 70 AND total_score < 90 THEN 1 END) as goodCount, " +
            "COUNT(CASE WHEN total_score < 70 THEN 1 END) as poorCount " +
            "FROM pre_evaluation_task WHERE status = 'completed' AND deleted = 0")
    Map<String, Object> getQualityScoreStats();

    /**
     * 获取问题类别分布
     */
    @Select("SELECT issue_category as category, COUNT(*) as count " +
            "FROM quality_issue WHERE deleted = 0 " +
            "GROUP BY issue_category ORDER BY count DESC")
    List<Map<String, Object>> getIssueCategoryDistribution();

    /**
     * 获取严重问题TOP10
     */
    @Select("SELECT qi.issue_code, qi.issue_description, qi.issue_level, " +
            "qi.issue_category, c.case_name, qi.create_time " +
            "FROM quality_issue qi " +
            "LEFT JOIN case_info c ON qi.case_id = c.id " +
            "WHERE qi.issue_level IN ('critical', 'major') AND qi.deleted = 0 " +
            "ORDER BY qi.create_time DESC LIMIT 10")
    List<Map<String, Object>> getTopIssues();

    /**
     * 获取优秀案例推荐
     */
    @Select("SELECT cs.id, cs.case_name as title, cs.overall_score as score, " +
            "cs.evaluation_level as level, cs.generated_time, " +
            "COUNT(DISTINCT vi.id) as viewCount " +
            "FROM case_summary cs " +
            "LEFT JOIN view_history vh ON cs.case_id = vh.case_id " +
            "LEFT JOIN view_info vi ON vh.view_id = vi.id " +
            "WHERE cs.status = 'completed' AND cs.overall_score >= 90 " +
            "GROUP BY cs.id, cs.case_name, cs.overall_score, cs.evaluation_level, cs.generated_time " +
            "ORDER BY cs.overall_score DESC, cs.generated_time DESC LIMIT #{limit}")
    List<Map<String, Object>> getExcellentCases(@Param("limit") int limit);

    /**
     * 获取检务督察列表
     */
    @Select("SELECT id, title, status, create_time as createTime " +
            "FROM supervision_record WHERE deleted = 0 " +
            "ORDER BY create_time DESC LIMIT 10")
    List<Map<String, Object>> getSupervisionItems();

    /**
     * 获取质量趋势（近30天）
     */
    @Select("SELECT DATE(create_time) as date, " +
            "AVG(total_score) as avgScore, " +
            "COUNT(*) as totalCount " +
            "FROM pre_evaluation_task " +
            "WHERE status = 'completed' AND deleted = 0 " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> getQualityTrend();
}
