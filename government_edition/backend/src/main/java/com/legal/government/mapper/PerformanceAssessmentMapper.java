package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.PerformanceAssessment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 考核主表Mapper接口
 */
@Mapper
public interface PerformanceAssessmentMapper extends BaseMapper<PerformanceAssessment> {
    
    /**
     * 查询承办人指定年份的考核记录
     */
    @Select("SELECT * FROM performance_assessment " +
            "WHERE handler_id = #{handlerId} AND year = #{year} AND deleted = 0 " +
            "ORDER BY assessment_type, quarter, month")
    List<PerformanceAssessment> selectByHandlerAndYear(@Param("handlerId") Long handlerId, 
                                                       @Param("year") Integer year);
    
    /**
     * 查询部门在指定时间段内的所有考核记录
     */
    @Select("SELECT * FROM performance_assessment " +
            "WHERE department_id = #{departmentId} " +
            "AND assessment_type = #{assessmentType} " +
            "AND year = #{year} " +
            "AND (#{quarter} IS NULL OR quarter = #{quarter}) " +
            "AND deleted = 0 " +
            "ORDER BY total_score DESC")
    List<PerformanceAssessment> selectByDepartmentAndPeriod(@Param("departmentId") Long departmentId,
                                                             @Param("assessmentType") String assessmentType,
                                                             @Param("year") Integer year,
                                                             @Param("quarter") Integer quarter);
    
    /**
     * 统计承办人在指定时间段内承办的案件总数
     */
    @Select("SELECT COUNT(DISTINCT case_id) FROM assessment_detail " +
            "WHERE assessment_id IN (" +
            "  SELECT id FROM performance_assessment " +
            "  WHERE handler_id = #{handlerId} AND year = #{year} AND deleted = 0" +
            ")")
    Integer countCasesByHandlerAndYear(@Param("handlerId") Long handlerId, 
                                       @Param("year") Integer year);
    
    /**
     * 获取部门排名
     */
    @Select("SELECT COUNT(*) + 1 FROM performance_assessment " +
            "WHERE department_id = #{departmentId} " +
            "AND year = #{year} " +
            "AND total_score > (" +
            "  SELECT total_score FROM performance_assessment " +
            "  WHERE id = #{assessmentId}" +
            ") " +
            "AND deleted = 0")
    Integer calculateRanking(@Param("assessmentId") Long assessmentId,
                             @Param("departmentId") Long departmentId,
                             @Param("year") Integer year);
    
    /**
     * 查询待考核的承办人列表
     */
    @Select("SELECT DISTINCT u.id as handler_id, u.real_name as handler_name, " +
            "d.department_name, COUNT(ci.id) as case_count " +
            "FROM sys_user u " +
            "LEFT JOIN case_info ci ON u.id = ci.handler_id " +
            "AND YEAR(ci.create_time) = #{year} " +
            "LEFT JOIN sys_department d ON u.department_id = d.id " +
            "WHERE u.role = 'CASE_HANDLER' AND u.deleted = 0 " +
            "GROUP BY u.id, u.real_name, d.department_name " +
            "HAVING case_count > 0")
    List<Map<String, Object>> selectPendingHandlers(@Param("year") Integer year);
    
    /**
     * 查询承办人的案件列表（用于考核明细）
     */
    @Select("SELECT ci.*, ct.* FROM case_info ci " +
            "LEFT JOIN case_time_limit ct ON ci.id = ct.case_id " +
            "WHERE ci.handler_id = #{handlerId} " +
            "AND YEAR(ci.create_time) = #{year} " +
            "AND ci.deleted = 0 " +
            "ORDER BY ci.create_time DESC")
    List<Map<String, Object>> selectHandlerCases(@Param("handlerId") Long handlerId,
                                                  @Param("year") Integer year);
    
    /**
     * 批量插入考核明细
     */
    void batchInsertDetails(@Param("details") List<Map<String, Object>> details);
    
    /**
     * 查询考核统计信息
     */
    @Select("SELECT assessment_type, year, quarter, " +
            "COUNT(*) as total_assessments, " +
            "AVG(total_score) as avg_score, " +
            "MAX(total_score) as max_score, " +
            "MIN(total_score) as min_score " +
            "FROM performance_assessment " +
            "WHERE department_id = #{departmentId} AND year = #{year} AND deleted = 0 " +
            "GROUP BY assessment_type, year, quarter")
    List<Map<String, Object>> selectAssessmentStats(@Param("departmentId") Long departmentId,
                                                    @Param("year") Integer year);
}
