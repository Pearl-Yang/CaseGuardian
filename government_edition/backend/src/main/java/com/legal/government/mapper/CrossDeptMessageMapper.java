package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CrossDeptMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 跨部门消息Mapper
 */
@Mapper
public interface CrossDeptMessageMapper extends BaseMapper<CrossDeptMessage> {
    
    /**
     * 根据状态查询消息列表
     */
    @Select("SELECT * FROM cross_dept_message WHERE status = #{status} AND deleted = 0 ORDER BY receive_time DESC")
    List<CrossDeptMessage> selectByStatus(@Param("status") String status);
    
    /**
     * 根据案件ID查询消息
     */
    @Select("SELECT * FROM cross_dept_message WHERE case_id = #{caseId} AND deleted = 0 ORDER BY receive_time DESC")
    List<CrossDeptMessage> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 根据来源单位查询消息
     */
    @Select("SELECT * FROM cross_dept_message WHERE source_org_type = #{orgType} AND deleted = 0 ORDER BY receive_time DESC")
    List<CrossDeptMessage> selectBySourceOrgType(@Param("orgType") String orgType);
    
    /**
     * 统计各状态消息数量
     */
    @Select("SELECT status, COUNT(*) as count FROM cross_dept_message WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countByStatus();
    
    /**
     * 查询未处理消息（超过时限）
     */
    @Select("SELECT m.* FROM cross_dept_message m " +
            "LEFT JOIN cross_dept_message_type t ON m.message_type = t.type_code " +
            "WHERE m.status IN ('PENDING', 'RECEIVED') " +
            "AND m.deleted = 0 " +
            "AND TIMESTAMPDIFF(HOUR, m.receive_time, NOW()) > COALESCE(t.handle_deadline_days * 24, 168) " +
            "ORDER BY m.receive_time ASC")
    List<CrossDeptMessage> selectOverdueMessages();
    
    /**
     * 根据时间范围查询消息
     */
    @Select("SELECT * FROM cross_dept_message " +
            "WHERE receive_time BETWEEN #{startTime} AND #{endTime} " +
            "AND deleted = 0 ORDER BY receive_time DESC")
    List<CrossDeptMessage> selectByTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
