package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AssessmentSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 考核汇总Mapper接口
 */
@Mapper
public interface AssessmentSummaryMapper extends BaseMapper<AssessmentSummary> {
    
    /**
     * 查询承办人的考核汇总记录
     */
    @Select("SELECT * FROM assessment_summary " +
            "WHERE handler_id = #{handlerId} " +
            "AND year = #{year} " +
            "ORDER BY assessment_type, quarter, month")
    List<AssessmentSummary> selectByHandlerAndYear(@Param("handlerId") Long handlerId,
                                                     @Param("year") Integer year);
    
    /**
     * 查询部门内所有承办人的考核汇总
     */
    @Select("SELECT * FROM assessment_summary " +
            "WHERE department_id = #{departmentId} " +
            "AND year = #{year} " +
            "ORDER BY avg_total_score DESC")
    List<AssessmentSummary> selectByDepartmentAndYear(@Param("departmentId") Long departmentId,
                                                      @Param("year") Integer year);
    
    /**
     * 查询某承办人最新年度的汇总
     */
    @Select("SELECT * FROM assessment_summary " +
            "WHERE handler_id = #{handlerId} " +
            "AND assessment_type = #{assessmentType} " +
            "ORDER BY year DESC, quarter DESC " +
            "LIMIT 1")
    AssessmentSummary selectLatestSummary(@Param("handlerId") Long handlerId,
                                         @Param("assessmentType") String assessmentType);
    
    /**
     * 批量更新汇总记录
     */
    void batchUpdate(@Param("summaries") List<AssessmentSummary> summaries);
    
    /**
     * 删除指定年份的汇总数据
     */
    void deleteByYear(@Param("year") Integer year);
    
    /**
     * 查询部门排名
     */
    @Select("SELECT COUNT(*) + 1 FROM assessment_summary " +
            "WHERE department_id = #{departmentId} " +
            "AND year = #{year} " +
            "AND assessment_type = #{assessmentType} " +
            "AND avg_total_score > (" +
            "  SELECT avg_total_score FROM assessment_summary " +
            "  WHERE id = #{summaryId}" +
            ")")
    Integer calculateDepartmentRanking(@Param("summaryId") Long summaryId,
                                        @Param("departmentId") Long departmentId,
                                        @Param("year") Integer year,
                                        @Param("assessmentType") String assessmentType);
}
