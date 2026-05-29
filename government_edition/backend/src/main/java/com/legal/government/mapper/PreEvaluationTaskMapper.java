package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.PreEvaluationTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预评任务Mapper接口
 */
@Mapper
public interface PreEvaluationTaskMapper extends BaseMapper<PreEvaluationTask> {

    /**
     * 根据案件ID查询最新预评任务
     */
    @Select("SELECT * FROM pre_evaluation_task WHERE case_id = #{caseId} AND deleted = 0 ORDER BY create_time DESC LIMIT 1")
    PreEvaluationTask selectLatestByCaseId(@Param("caseId") Long caseId);

    /**
     * 查询待处理任务
     */
    @Select("SELECT * FROM pre_evaluation_task WHERE status = 'pending' AND deleted = 0 ORDER BY create_time ASC")
    List<PreEvaluationTask> selectPendingTasks();

    /**
     * 查询运行中的任务
     */
    @Select("SELECT * FROM pre_evaluation_task WHERE status = 'running' AND deleted = 0 ORDER BY start_time ASC")
    List<PreEvaluationTask> selectRunningTasks();

    /**
     * 查询已完成的任务
     */
    @Select("SELECT * FROM pre_evaluation_task WHERE status = 'completed' AND deleted = 0 ORDER BY end_time DESC")
    List<PreEvaluationTask> selectCompletedTasks();

    /**
     * 查询需要人工复核的任务
     */
    @Select("SELECT * FROM pre_evaluation_task WHERE is_need_manual_review = 1 AND status = 'completed' AND deleted = 0 ORDER BY create_time DESC")
    List<PreEvaluationTask> selectNeedManualReviewTasks();

    /**
     * 统计各状态任务数量
     */
    @Select("SELECT status, COUNT(*) as count FROM pre_evaluation_task WHERE deleted = 0 GROUP BY status")
    List<PreEvaluationTask> selectStatusStatistics();

    /**
     * 统计各评查类型数量
     */
    @Select("SELECT evaluation_type, COUNT(*) as count FROM pre_evaluation_task WHERE status = 'completed' AND deleted = 0 GROUP BY evaluation_type")
    List<PreEvaluationTask> selectEvaluationTypeStatistics();
}
