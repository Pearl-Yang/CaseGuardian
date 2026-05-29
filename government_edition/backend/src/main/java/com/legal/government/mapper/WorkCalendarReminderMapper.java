package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.WorkCalendarReminder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作日历提醒 Mapper接口
 */
@Mapper
public interface WorkCalendarReminderMapper extends BaseMapper<WorkCalendarReminder> {

    /**
     * 获取用户在指定日期范围内的提醒
     */
    List<WorkCalendarReminder> selectByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 获取用户在指定日期的提醒
     */
    List<WorkCalendarReminder> selectByUserIdAndDate(
            @Param("userId") Long userId,
            @Param("eventDate") LocalDate eventDate);

    /**
     * 获取案件关联的提醒
     */
    List<WorkCalendarReminder> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 获取用户即将到期的提醒
     */
    List<WorkCalendarReminder> selectUpcomingReminders(
            @Param("userId") Long userId,
            @Param("currentTime") LocalDate currentTime);

    /**
     * 获取待提醒的提醒列表
     */
    List<WorkCalendarReminder> selectPendingReminders(
            @Param("currentTime") LocalDate currentTime);
}
