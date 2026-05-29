package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseDocumentDeadline;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 案件文书期限 Mapper接口
 */
@Mapper
public interface CaseDocumentDeadlineMapper extends BaseMapper<CaseDocumentDeadline> {

    /**
     * 获取用户在指定日期范围内的文书期限
     */
    List<CaseDocumentDeadline> selectByHandlerIdAndDateRange(
            @Param("handlerId") Long handlerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 获取案件的文书期限列表
     */
    List<CaseDocumentDeadline> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 获取即将到期的文书期限
     */
    List<CaseDocumentDeadline> selectUpcomingDeadlines(
            @Param("handlerId") Long handlerId,
            @Param("currentDate") LocalDate currentDate,
            @Param("days") Integer days);

    /**
     * 获取超期的文书期限
     */
    List<CaseDocumentDeadline> selectOverdueDeadlines(@Param("handlerId") Long handlerId);
}
