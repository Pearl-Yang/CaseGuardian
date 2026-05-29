package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.SupervisionStageNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

/**
 * 协同监督阶段节点Mapper
 */
@Mapper
public interface SupervisionStageNodeMapper extends BaseMapper<SupervisionStageNode> {
    
    /**
     * 根据监督案件ID查询所有节点
     */
    @Select("SELECT * FROM supervision_stage_node " +
            "WHERE supervision_case_id = #{supervisionCaseId} AND deleted = 0 " +
            "ORDER BY stage_type, scheduled_start_date")
    List<SupervisionStageNode> selectBySupervisionCaseId(@Param("supervisionCaseId") Long supervisionCaseId);
    
    /**
     * 查询即将超期的节点
     */
    @Select("SELECT * FROM supervision_stage_node " +
            "WHERE status = 'PROCESSING' " +
            "AND scheduled_end_date <= #{deadline} " +
            "AND deleted = 0 ORDER BY scheduled_end_date ASC")
    List<SupervisionStageNode> selectExpiringNodes(@Param("deadline") LocalDate deadline);
    
    /**
     * 查询已超期节点
     */
    @Select("SELECT * FROM supervision_stage_node " +
            "WHERE status != 'COMPLETED' " +
            "AND scheduled_end_date < #{today} " +
            "AND deleted = 0 ORDER BY scheduled_end_date ASC")
    List<SupervisionStageNode> selectOverdueNodes(@Param("today") LocalDate today);
    
    /**
     * 查询关键里程碑节点
     */
    @Select("SELECT * FROM supervision_stage_node " +
            "WHERE is_critical = 1 AND status != 'COMPLETED' " +
            "AND deleted = 0 ORDER BY scheduled_end_date ASC")
    List<SupervisionStageNode> selectCriticalNodes();
    
    /**
     * 按阶段类型统计
     */
    @Select("SELECT stage_type, status, COUNT(*) as count " +
            "FROM supervision_stage_node WHERE deleted = 0 GROUP BY stage_type, status")
    List<SupervisionStageNode> countByStageTypeAndStatus();
    
    /**
     * 查询预警节点
     */
    @Select("SELECT * FROM supervision_stage_node " +
            "WHERE warning_level IN ('YELLOW', 'ORANGE', 'RED') " +
            "AND status != 'COMPLETED' AND deleted = 0 " +
            "ORDER BY CASE warning_level WHEN 'RED' THEN 1 WHEN 'ORANGE' THEN 2 WHEN 'YELLOW' THEN 3 END")
    List<SupervisionStageNode> selectWarningNodes();
}
