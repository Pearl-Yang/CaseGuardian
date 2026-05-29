package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.SupervisionCase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 协同监督案件Mapper
 */
@Mapper
public interface SupervisionCaseMapper extends BaseMapper<SupervisionCase> {
    
    /**
     * 查询需要预警的案件
     */
    @Select("SELECT * FROM supervision_case " +
            "WHERE (warning_level IN ('YELLOW', 'ORANGE', 'RED') OR overall_status != 'NORMAL') " +
            "AND deleted = 0 ORDER BY " +
            "CASE warning_level WHEN 'RED' THEN 1 WHEN 'ORANGE' THEN 2 WHEN 'YELLOW' THEN 3 ELSE 4 END")
    List<SupervisionCase> selectWarningCases();
    
    /**
     * 查询即将超期案件
     */
    @Select("SELECT * FROM supervision_case " +
            "WHERE (court_trial_deadline <= #{deadline} OR police_investigation_end_date <= #{deadline}) " +
            "AND court_status != 'COMPLETED' AND police_status != 'COMPLETED' " +
            "AND deleted = 0 ORDER BY court_trial_deadline ASC")
    List<SupervisionCase> selectExpiringCases(@Param("deadline") LocalDate deadline);
    
    /**
     * 按预警级别统计
     */
    @Select("SELECT warning_level, COUNT(*) as count FROM supervision_case " +
            "WHERE deleted = 0 GROUP BY warning_level")
    List<Map<String, Object>> countByWarningLevel();
    
    /**
     * 按整体状态统计
     */
    @Select("SELECT overall_status, COUNT(*) as count FROM supervision_case " +
            "WHERE deleted = 0 GROUP BY overall_status")
    List<Map<String, Object>> countByOverallStatus();
    
    /**
     * 查询承办人的监督案件
     */
    @Select("SELECT * FROM supervision_case " +
            "WHERE handler_id = #{handlerId} AND deleted = 0 " +
            "ORDER BY CASE warning_level WHEN 'RED' THEN 1 WHEN 'ORANGE' THEN 2 WHEN 'YELLOW' THEN 3 ELSE 4 END")
    List<SupervisionCase> selectByHandlerId(@Param("handlerId") Long handlerId);
    
    /**
     * 查询部门的监督案件
     */
    @Select("SELECT * FROM supervision_case " +
            "WHERE dept_id = #{deptId} AND deleted = 0 " +
            "ORDER BY CASE warning_level WHEN 'RED' THEN 1 WHEN 'ORANGE' THEN 2 WHEN 'YELLOW' THEN 3 ELSE 4 END")
    List<SupervisionCase> selectByDeptId(@Param("deptId") Long deptId);
    
    /**
     * 根据案件编号查询
     */
    @Select("SELECT * FROM supervision_case WHERE case_no = #{caseNo} AND deleted = 0")
    SupervisionCase selectByCaseNo(@Param("caseNo") String caseNo);
}
