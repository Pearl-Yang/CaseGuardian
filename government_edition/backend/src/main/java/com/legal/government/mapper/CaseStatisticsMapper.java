package com.legal.government.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 案件统计Mapper接口
 */
@Mapper
public interface CaseStatisticsMapper {

    /**
     * 获取案件总数统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalCases, " +
            "SUM(CASE WHEN status = 'processing' THEN 1 ELSE 0 END) as processingCases, " +
            "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completedCases, " +
            "SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pendingCases, " +
            "AVG(TIMESTAMPDIFF(DAY, create_time, update_time)) as avgProcessingDays " +
            "FROM case_info WHERE deleted = 0")
    Map<String, Object> getTotalStats();

    /**
     * 获取案件类型分布
     */
    @Select("SELECT case_type as type, COUNT(*) as count FROM case_info WHERE deleted = 0 GROUP BY case_type")
    List<Map<String, Object>> getCaseTypeDistribution();

    /**
     * 获取阶段分布
     */
    @Select("SELECT s.stage_name as stageName, s.stage_order as stageOrder, " +
            "COUNT(DISTINCT cs.case_id) as caseCount, " +
            "AVG(CASE WHEN cs.status = 'completed' THEN 1 ELSE 0 END) * 100 as completionRate " +
            "FROM case_stage cs " +
            "LEFT JOIN case_stage_config s ON cs.stage_code = s.stage_code " +
            "WHERE cs.deleted = 0 " +
            "GROUP BY s.stage_name, s.stage_order " +
            "ORDER BY s.stage_order")
    List<Map<String, Object>> getStageDistribution();

    /**
     * 获取办理时限统计
     */
    @Select("SELECT " +
            "AVG(TIMESTAMPDIFF(DAY, start_time, end_time)) as avgDays, " +
            "MAX(TIMESTAMPDIFF(DAY, start_time, end_time)) as maxDays, " +
            "MIN(TIMESTAMPDIFF(DAY, start_time, end_time)) as minDays " +
            "FROM case_stage WHERE status = 'completed' AND deleted = 0")
    Map<String, Object> getProcessingTimeStats();

    /**
     * 获取超期案件列表
     */
    @Select("SELECT c.id, c.case_no, c.case_name, c.case_type, " +
            "cs.stage_name as currentStage, " +
            "TIMESTAMPDIFF(DAY, ctn.scheduled_time, NOW()) as overdueDays " +
            "FROM case_time_node ctn " +
            "LEFT JOIN case_info c ON ctn.case_id = c.id " +
            "LEFT JOIN case_stage cs ON c.id = cs.case_id AND cs.status = 'processing' " +
            "WHERE ctn.is_completed = 0 AND ctn.scheduled_time < NOW() AND c.deleted = 0 " +
            "ORDER BY overdueDays DESC LIMIT #{limit}")
    List<Map<String, Object>> getOverdueCases(@Param("limit") int limit);

    /**
     * 获取人员工作量
     */
    @Select("SELECT u.id, u.real_name as handlerName, d.department as deptName, " +
            "COUNT(c.id) as totalCases, " +
            "SUM(CASE WHEN c.status = 'completed' THEN 1 ELSE 0 END) as completedCases " +
            "FROM sys_user u " +
            "LEFT JOIN case_info c ON u.id = c.handler_id " +
            "LEFT JOIN sys_dept d ON u.department_id = d.id " +
            "WHERE #{deptId} IS NULL OR u.department_id = #{deptId} " +
            "GROUP BY u.id, u.real_name, d.department " +
            "ORDER BY totalCases DESC")
    List<Map<String, Object>> getHandlerWorkload(@Param("deptId") String deptId);
}
