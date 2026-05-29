package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseStage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 案件阶段Mapper接口
 * 用于个案全景地图
 */
@Mapper
public interface CaseStageMapper extends BaseMapper<CaseStage> {

    /**
     * 根据案件ID查询所有阶段（按顺序）
     */
    @Select("SELECT * FROM case_stage WHERE case_id = #{caseId} AND deleted = 0 ORDER BY stage_order ASC")
    List<CaseStage> selectByCaseIdOrderByOrder(@Param("caseId") Long caseId);

    /**
     * 查询案件的当前阶段
     */
    @Select("SELECT * FROM case_stage WHERE case_id = #{caseId} AND status = 'processing' AND deleted = 0 ORDER BY stage_order ASC LIMIT 1")
    CaseStage selectCurrentStage(@Param("caseId") Long caseId);

    /**
     * 查询有预警的阶段
     */
    @Select("SELECT * FROM case_stage WHERE is_warning = 1 AND deleted = 0 ORDER BY create_time DESC")
    List<CaseStage> selectWarningStages();

    /**
     * 查询案件阶段统计
     */
    @Select("SELECT status, COUNT(*) as count FROM case_stage WHERE case_id = #{caseId} AND deleted = 0 GROUP BY status")
    List<CaseStage> selectStageStatistics(@Param("caseId") Long caseId);
}
