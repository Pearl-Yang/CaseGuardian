package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseTimeNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件时间节点Mapper接口
 */
@Mapper
public interface CaseTimeNodeMapper extends BaseMapper<CaseTimeNode> {

    /**
     * 根据案件ID查询所有时间节点
     */
    @Select("SELECT * FROM case_time_node WHERE case_id = #{caseId} AND deleted = 0 ORDER BY scheduled_time ASC")
    List<CaseTimeNode> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 查询即将超期的节点（3天内）
     */
    @Select("SELECT * FROM case_time_node WHERE is_completed = 0 AND scheduled_time <= #{deadline} AND deleted = 0 ORDER BY scheduled_time ASC")
    List<CaseTimeNode> selectUpcomingDeadline(@Param("deadline") LocalDateTime deadline);

    /**
     * 查询已超期的节点
     */
    @Select("SELECT * FROM case_time_node WHERE is_completed = 0 AND scheduled_time < NOW() AND deleted = 0 ORDER BY scheduled_time ASC")
    List<CaseTimeNode> selectOverdueNodes();

    /**
     * 查询案件的预警节点
     */
    @Select("SELECT * FROM case_time_node WHERE case_id = #{caseId} AND is_warning = 1 AND deleted = 0")
    List<CaseTimeNode> selectWarningNodesByCaseId(@Param("caseId") Long caseId);
}
