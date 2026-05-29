package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.WorkCalendarReminder;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 工作日历提醒服务接口
 */
public interface WorkCalendarReminderService extends IService<WorkCalendarReminder> {

    /**
     * 创建提醒
     */
    WorkCalendarReminder createReminder(WorkCalendarReminder reminder);

    /**
     * 更新提醒
     */
    boolean updateReminder(WorkCalendarReminder reminder);

    /**
     * 删除提醒
     */
    boolean deleteReminder(Long id);

    /**
     * 获取用户在指定日期范围内的所有提醒
     */
    List<WorkCalendarReminder> getRemindersByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取用户在指定日期的提醒
     */
    List<WorkCalendarReminder> getRemindersByDate(Long userId, LocalDate eventDate);

    /**
     * 获取案件关联的提醒
     */
    List<WorkCalendarReminder> getRemindersByCaseId(Long caseId);

    /**
     * 获取即将到期的提醒（未来7天）
     */
    List<WorkCalendarReminder> getUpcomingReminders(Long userId);

    /**
     * 获取用户的提醒统计
     */
    Map<String, Object> getReminderStatistics(Long userId);

    /**
     * 完成提醒
     */
    boolean completeReminder(Long id);

    /**
     * 取消提醒
     */
    boolean cancelReminder(Long id);

    /**
     * 标记提醒已发送
     */
    boolean markAsReminded(Long id);
}
