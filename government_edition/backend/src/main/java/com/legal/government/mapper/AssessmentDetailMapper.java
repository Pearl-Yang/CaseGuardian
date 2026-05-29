package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AssessmentDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 考核明细Mapper接口
 */
@Mapper
public interface AssessmentDetailMapper extends BaseMapper<AssessmentDetail> {
    
    /**
     * 查询某次考核的所有案件明细
     */
    @Select("SELECT * FROM assessment_detail WHERE assessment_id = #{assessmentId}")
    List<AssessmentDetail> selectByAssessmentId(@Param("assessmentId") Long assessmentId);
    
    /**
     * 查询某案件的所有考核记录
     */
    @Select("SELECT * FROM assessment_detail WHERE case_id = #{caseId}")
    List<AssessmentDetail> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 统计考核明细的得分情况
     */
    @Select("SELECT " +
            "COUNT(*) as total_cases, " +
            "SUM(CASE WHEN is_overdue = 0 THEN 1 ELSE 0 END) as ontime_cases, " +
            "SUM(CASE WHEN is_overdue = 1 THEN 1 ELSE 0 END) as overdue_cases, " +
            "SUM(CASE WHEN is_archived = 1 THEN 1 ELSE 0 END) as archived_cases, " +
            "SUM(CASE WHEN is_archive_overdue = 1 THEN 1 ELSE 0 END) as archive_overdue_cases, " +
            "AVG(time_limit_score) as avg_time_score, " +
            "AVG(document_score) as avg_doc_score, " +
            "AVG(process_score) as avg_process_score, " +
            "AVG(archive_score) as avg_archive_score " +
            "FROM assessment_detail " +
            "WHERE assessment_id = #{assessmentId}")
    Map<String, Object> calculateAssessmentStats(@Param("assessmentId") Long assessmentId);
    
    /**
     * 批量插入考核明细
     */
    void batchInsert(@Param("details") List<AssessmentDetail> details);
    
    /**
     * 查询超期案件列表
     */
    @Select("SELECT * FROM assessment_detail " +
            "WHERE assessment_id = #{assessmentId} AND is_overdue = 1")
    List<AssessmentDetail> selectOverdueCases(@Param("assessmentId") Long assessmentId);
    
    /**
     * 查询归档超期案件列表
     */
    @Select("SELECT * FROM assessment_detail " +
            "WHERE assessment_id = #{assessmentId} AND is_archive_overdue = 1")
    List<AssessmentDetail> selectArchiveOverdueCases(@Param("assessmentId") Long assessmentId);
    
    /**
     * 统计某承办人的历史案件得分
     */
    @Select("SELECT " +
            "AVG(case_count_score) as avg_case_score, " +
            "AVG(completion_score) as avg_completion_score, " +
            "AVG(time_limit_score) as avg_time_score, " +
            "AVG(document_score) as avg_doc_score, " +
            "AVG(process_score) as avg_process_score, " +
            "AVG(archive_score) as avg_archive_score " +
            "FROM assessment_detail ad " +
            "INNER JOIN performance_assessment pa ON ad.assessment_id = pa.id " +
            "WHERE pa.handler_id = #{handlerId} " +
            "AND pa.year = #{year} " +
            "AND pa.deleted = 0")
    Map<String, Object> selectHandlerHistoricalStats(@Param("handlerId") Long handlerId,
                                                     @Param("year") Integer year);
}
