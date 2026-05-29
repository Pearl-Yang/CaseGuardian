package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.QualityIssue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 质量问题Mapper接口
 */
@Mapper
public interface QualityIssueMapper extends BaseMapper<QualityIssue> {

    /**
     * 根据任务ID查询所有问题
     */
    @Select("SELECT * FROM quality_issue WHERE task_id = #{taskId} AND deleted = 0 ORDER BY issue_level DESC, create_time DESC")
    List<QualityIssue> selectByTaskId(@Param("taskId") Long taskId);

    /**
     * 根据案件ID查询所有问题
     */
    @Select("SELECT * FROM quality_issue WHERE case_id = #{caseId} AND deleted = 0 ORDER BY issue_level DESC, create_time DESC")
    List<QualityIssue> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 查询待处理的问题
     */
    @Select("SELECT * FROM quality_issue WHERE status = 'pending' AND deleted = 0 ORDER BY issue_level DESC, create_time DESC")
    List<QualityIssue> selectPendingIssues();

    /**
     * 统计各等级问题数量
     */
    @Select("SELECT issue_level, COUNT(*) as count FROM quality_issue WHERE task_id = #{taskId} AND deleted = 0 GROUP BY issue_level")
    List<QualityIssue> selectIssueLevelStatistics(@Param("taskId") Long taskId);

    /**
     * 统计各类别问题数量
     */
    @Select("SELECT issue_category, COUNT(*) as count FROM quality_issue WHERE deleted = 0 GROUP BY issue_category ORDER BY count DESC LIMIT 10")
    List<QualityIssue> selectTopIssueCategories();

    /**
     * 查询案件的严重问题
     */
    @Select("SELECT * FROM quality_issue WHERE case_id = #{caseId} AND issue_level IN ('critical', 'major') AND status != 'resolved' AND deleted = 0 ORDER BY create_time DESC")
    List<QualityIssue> selectSeriousIssuesByCaseId(@Param("caseId") Long caseId);
}
