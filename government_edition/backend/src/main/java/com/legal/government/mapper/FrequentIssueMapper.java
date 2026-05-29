package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.FrequentIssue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 多发问题汇总Mapper接口
 */
@Mapper
public interface FrequentIssueMapper extends BaseMapper<FrequentIssue> {

    /**
     * 获取多发问题列表（按部门、案件类型、时间段筛选）
     */
    @Select("<script>" +
            "SELECT " +
            "  qi.issue_code as issueCode, " +
            "  qi.issue_description as issueDescription, " +
            "  qi.issue_category as issueCategory, " +
            "  qi.issue_level as issueLevel, " +
            "  COUNT(*) as occurrenceCount, " +
            "  COUNT(DISTINCT qi.case_id) as caseCount, " +
            "  qi.issue_level, " +
            "  MAX(qi.create_time) as lastOccurrenceTime, " +
            "  MIN(qi.create_time) as firstOccurrenceTime, " +
            "  qr.legal_basis as legalBasis, " +
            "  qr.suggestion as suggestion " +
            "FROM quality_issue qi " +
            "LEFT JOIN quality_rule qr ON qi.rule_id = qr.id " +
            "WHERE qi.deleted = 0 " +
            "<if test='deptId != null'> AND c.dept_id = #{deptId} </if>" +
            "<if test='caseType != null and caseType != \"\"'> AND ci.case_type = #{caseType} </if>" +
            "<if test='startDate != null'> AND qi.create_time >= #{startDate} </if>" +
            "<if test='endDate != null'> AND qi.create_time &lt;= #{endDate} </if>" +
            "<if test='issueLevel != null and issueLevel != \"\"'> AND qi.issue_level = #{issueLevel} </if>" +
            "GROUP BY qi.issue_code, qi.issue_description, qi.issue_category, qi.issue_level, qr.legal_basis, qr.suggestion " +
            "HAVING COUNT(*) >= #{minOccurrence} " +
            "ORDER BY occurrenceCount DESC " +
            "LIMIT #{limit} " +
            "</script>")
    List<Map<String, Object>> getFrequentIssues(
            @Param("deptId") Long deptId,
            @Param("caseType") String caseType,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("issueLevel") String issueLevel,
            @Param("minOccurrence") int minOccurrence,
            @Param("limit") int limit
    );

    /**
     * 按部门统计多发问题
     */
    @Select("SELECT " +
            "  d.id as deptId, " +
            "  d.name as deptName, " +
            "  qi.issue_category as issueCategory, " +
            "  COUNT(*) as issueCount, " +
            "  COUNT(DISTINCT qi.case_id) as caseCount " +
            "FROM quality_issue qi " +
            "LEFT JOIN case_info ci ON qi.case_id = ci.id " +
            "LEFT JOIN department d ON ci.dept_id = d.id " +
            "WHERE qi.deleted = 0 " +
            "AND qi.create_time >= #{startDate} " +
            "AND qi.create_time &lt;= #{endDate} " +
            "GROUP BY d.id, d.name, qi.issue_category " +
            "ORDER BY issueCount DESC")
    List<Map<String, Object>> getIssuesByDept(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 按案件类型统计多发问题
     */
    @Select("SELECT " +
            "  ci.case_type as caseType, " +
            "  qi.issue_category as issueCategory, " +
            "  qi.issue_level as issueLevel, " +
            "  COUNT(*) as issueCount, " +
            "  COUNT(DISTINCT qi.case_id) as caseCount, " +
            "  ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM quality_issue WHERE deleted = 0 AND create_time >= #{startDate} AND create_time &lt;= #{endDate}), 2) as percentage " +
            "FROM quality_issue qi " +
            "LEFT JOIN case_info ci ON qi.case_id = ci.id " +
            "WHERE qi.deleted = 0 " +
            "AND qi.create_time >= #{startDate} " +
            "AND qi.create_time &lt;= #{endDate} " +
            "GROUP BY ci.case_type, qi.issue_category, qi.issue_level " +
            "ORDER BY issueCount DESC")
    List<Map<String, Object>> getIssuesByCaseType(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 获取某个问题的典型案例列表
     */
    @Select("SELECT " +
            "  qi.case_id as caseId, " +
            "  ci.case_name as caseName, " +
            "  ci.case_no as caseNo, " +
            "  ci.case_type as caseType, " +
            "  pet.total_score as qualityScore, " +
            "  qi.create_time as occurrenceTime, " +
            "  qi.issue_description as issueDescription, " +
            "  qi.status as issueStatus " +
            "FROM quality_issue qi " +
            "LEFT JOIN case_info ci ON qi.case_id = ci.id " +
            "LEFT JOIN pre_evaluation_task pet ON qi.case_id = pet.case_id AND pet.status = 'completed' " +
            "WHERE qi.issue_code = #{issueCode} " +
            "AND qi.deleted = 0 " +
            "ORDER BY pet.total_score DESC, qi.create_time DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTypicalCases(
            @Param("issueCode") String issueCode,
            @Param("limit") int limit
    );

    /**
     * 获取多发问题的趋势分析（按月份统计）
     */
    @Select("SELECT " +
            "  DATE_FORMAT(qi.create_time, '%Y-%m') as month, " +
            "  qi.issue_code as issueCode, " +
            "  qi.issue_description as issueDescription, " +
            "  COUNT(*) as issueCount " +
            "FROM quality_issue qi " +
            "WHERE qi.deleted = 0 " +
            "AND qi.create_time >= DATE_SUB(CURDATE(), INTERVAL #{months} MONTH) " +
            "GROUP BY DATE_FORMAT(qi.create_time, '%Y-%m'), qi.issue_code, qi.issue_description " +
            "ORDER BY month ASC, issueCount DESC")
    List<Map<String, Object>> getIssueTrend(
            @Param("months") int months
    );

    /**
     * 获取问题等级分布统计
     */
    @Select("SELECT " +
            "  issue_level as level, " +
            "  COUNT(*) as count, " +
            "  ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM quality_issue WHERE deleted = 0), 2) as percentage " +
            "FROM quality_issue " +
            "WHERE deleted = 0 " +
            "AND create_time >= #{startDate} " +
            "AND create_time &lt;= #{endDate} " +
            "GROUP BY issue_level " +
            "ORDER BY count DESC")
    List<Map<String, Object>> getIssueLevelDistribution(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 获取问题处理情况统计
     */
    @Select("SELECT " +
            "  status, " +
            "  COUNT(*) as count, " +
            "  ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM quality_issue WHERE deleted = 0), 2) as percentage " +
            "FROM quality_issue " +
            "WHERE deleted = 0 " +
            "AND create_time >= #{startDate} " +
            "AND create_time &lt;= #{endDate} " +
            "GROUP BY status")
    List<Map<String, Object>> getIssueStatusDistribution(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}
