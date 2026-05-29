package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseDeadline;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * CaseDeadline Mapper接口
 */
@Mapper
public interface CaseDeadlineMapper extends BaseMapper<CaseDeadline> {

    /**
     * 根据案件ID查询所有期限节点
     */
    List<CaseDeadline> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 查询即将到期的期限（指定天数内）
     */
    List<CaseDeadline> selectUpcomingDeadlines(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    /**
     * 查询已逾期的期限
     */
    List<CaseDeadline> selectOverdueDeadlines(@Param("today") LocalDate today);

    /**
     * 根据阶段代码查询期限
     */
    List<CaseDeadline> selectByStageCode(@Param("caseId") Long caseId, @Param("stageCode") String stageCode);
}
