package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseTimeLimit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 案件时效Mapper接口
 */
@Mapper
public interface CaseTimeLimitMapper extends BaseMapper<CaseTimeLimit> {
    
    /**
     * 根据案件ID查询时效信息
     */
    @Select("SELECT * FROM case_time_limit WHERE case_id = #{caseId}")
    CaseTimeLimit selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询超期案件列表
     */
    @Select("SELECT ctl.*, ci.case_no, ci.case_name " +
            "FROM case_time_limit ctl " +
            "INNER JOIN case_info ci ON ctl.case_id = ci.id " +
            "WHERE ci.handler_id = #{handlerId} " +
            "AND YEAR(ci.create_time) = #{year} " +
            "AND (ctl.is_defense_overdue = 1 OR ctl.is_evidence_overdue = 1 " +
            "     OR ctl.is_hearing_notice_overdue = 1 OR ctl.is_judgment_delivery_overdue = 1 " +
            "     OR ctl.is_archive_overdue = 1)")
    List<Map<String, Object>> selectOverdueCasesByHandler(@Param("handlerId") Long handlerId,
                                                            @Param("year") Integer year);
    
    /**
     * 统计某承办人的时效合规情况
     */
    @Select("SELECT " +
            "COUNT(*) as total_cases, " +
            "SUM(CASE WHEN is_defense_overdue = 0 OR is_defense_overdue IS NULL THEN 1 ELSE 0 END) as defense_ontime, " +
            "SUM(CASE WHEN is_evidence_overdue = 0 OR is_evidence_overdue IS NULL THEN 1 ELSE 0 END) as evidence_ontime, " +
            "SUM(CASE WHEN is_hearing_notice_overdue = 0 OR is_hearing_notice_overdue IS NULL THEN 1 ELSE 0 END) as hearing_ontime, " +
            "SUM(CASE WHEN is_judgment_delivery_overdue = 0 OR is_judgment_delivery_overdue IS NULL THEN 1 ELSE 0 END) as judgment_ontime, " +
            "SUM(CASE WHEN is_archive_overdue = 0 OR is_archive_overdue IS NULL THEN 1 ELSE 0 END) as archive_ontime " +
            "FROM case_time_limit ctl " +
            "INNER JOIN case_info ci ON ctl.case_id = ci.id " +
            "WHERE ci.handler_id = #{handlerId} " +
            "AND YEAR(ci.create_time) = #{year}")
    Map<String, Object> calculateComplianceStats(@Param("handlerId") Long handlerId,
                                                  @Param("year") Integer year);
    
    /**
     * 批量插入案件时效记录
     */
    void batchInsert(@Param("records") List<CaseTimeLimit> records);
    
    /**
     * 查询案件在各时间节点的平均用时
     */
    @Select("SELECT " +
            "AVG(actual_defense_days) as avg_defense_days, " +
            "AVG(actual_evidence_days) as avg_evidence_days, " +
            "AVG(actual_hearing_notice_days) as avg_hearing_notice_days, " +
            "AVG(actual_judgment_delivery_days) as avg_judgment_delivery_days, " +
            "AVG(actual_archive_days) as avg_archive_days " +
            "FROM case_time_limit ctl " +
            "INNER JOIN case_info ci ON ctl.case_id = ci.id " +
            "WHERE ci.handler_id = #{handlerId} " +
            "AND YEAR(ci.create_time) = #{year} " +
            "AND ci.deleted = 0")
    Map<String, Object> selectAverageTimeUsage(@Param("handlerId") Long handlerId,
                                                @Param("year") Integer year);
}
