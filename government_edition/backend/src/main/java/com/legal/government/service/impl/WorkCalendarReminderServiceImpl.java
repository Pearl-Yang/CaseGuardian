package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.WorkCalendarReminder;
import com.legal.government.mapper.WorkCalendarReminderMapper;
import com.legal.government.service.WorkCalendarReminderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作日历提醒服务实现
 */
@Service
public class WorkCalendarReminderServiceImpl extends ServiceImpl<WorkCalendarReminderMapper, WorkCalendarReminder> implements WorkCalendarReminderService {

    @Resource
    private WorkCalendarReminderMapper reminderMapper;

    @Override
    @Transactional
    public WorkCalendarReminder createReminder(WorkCalendarReminder reminder) {
        reminder.setStatus(WorkCalendarReminder.STATUS_ACTIVE);
        reminder.setIsReminded(false);
        reminder.setCreateTime(LocalDateTime.now());
        reminder.setUpdateTime(LocalDateTime.now());
        reminderMapper.insert(reminder);
        return reminder;
    }

    @Override
    @Transactional
    public boolean updateReminder(WorkCalendarReminder reminder) {
        reminder.setUpdateTime(LocalDateTime.now());
        return reminderMapper.updateById(reminder) > 0;
    }

    @Override
    @Transactional
    public boolean deleteReminder(Long id) {
        return reminderMapper.deleteById(id) > 0;
    }

    @Override
    public List<WorkCalendarReminder> getRemindersByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return reminderMapper.selectByUserIdAndDateRange(userId, startDate, endDate);
    }

    @Override
    public List<WorkCalendarReminder> getRemindersByDate(Long userId, LocalDate eventDate) {
        return reminderMapper.selectByUserIdAndDate(userId, eventDate);
    }

    @Override
    public List<WorkCalendarReminder> getRemindersByCaseId(Long caseId) {
        return reminderMapper.selectByCaseId(caseId);
    }

    @Override
    public List<WorkCalendarReminder> getUpcomingReminders(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(7);
        return reminderMapper.selectByUserIdAndDateRange(userId, today, futureDate);
    }

    @Override
    public Map<String, Object> getReminderStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        LocalDate today = LocalDate.now();

        // 今日提醒数量
        long todayCount = reminderMapper.selectCount(
                new LambdaQueryWrapper<WorkCalendarReminder>()
                        .eq(WorkCalendarReminder::getUserId, userId)
                        .eq(WorkCalendarReminder::getEventDate, today)
                        .eq(WorkCalendarReminder::getStatus, WorkCalendarReminder.STATUS_ACTIVE)
        );
        stats.put("todayCount", todayCount);

        // 本周提醒数量
        long weekCount = reminderMapper.selectCount(
                new LambdaQueryWrapper<WorkCalendarReminder>()
                        .eq(WorkCalendarReminder::getUserId, userId)
                        .between(WorkCalendarReminder::getEventDate, today, today.plusDays(7))
                        .eq(WorkCalendarReminder::getStatus, WorkCalendarReminder.STATUS_ACTIVE)
        );
        stats.put("weekCount", weekCount);

        // 待完成提醒数量
        long pendingCount = reminderMapper.selectCount(
                new LambdaQueryWrapper<WorkCalendarReminder>()
                        .eq(WorkCalendarReminder::getUserId, userId)
                        .eq(WorkCalendarReminder::getStatus, WorkCalendarReminder.STATUS_ACTIVE)
        );
        stats.put("pendingCount", pendingCount);

        // 已完成提醒数量
        long completedCount = reminderMapper.selectCount(
                new LambdaQueryWrapper<WorkCalendarReminder>()
                        .eq(WorkCalendarReminder::getUserId, userId)
                        .eq(WorkCalendarReminder::getStatus, WorkCalendarReminder.STATUS_COMPLETED)
        );
        stats.put("completedCount", completedCount);

        return stats;
    }

    @Override
    @Transactional
    public boolean completeReminder(Long id) {
        WorkCalendarReminder reminder = reminderMapper.selectById(id);
        if (reminder == null) {
            return false;
        }
        reminder.setStatus(WorkCalendarReminder.STATUS_COMPLETED);
        reminder.setUpdateTime(LocalDateTime.now());
        return reminderMapper.updateById(reminder) > 0;
    }

    @Override
    @Transactional
    public boolean cancelReminder(Long id) {
        WorkCalendarReminder reminder = reminderMapper.selectById(id);
        if (reminder == null) {
            return false;
        }
        reminder.setStatus(WorkCalendarReminder.STATUS_CANCELLED);
        reminder.setUpdateTime(LocalDateTime.now());
        return reminderMapper.updateById(reminder) > 0;
    }

    @Override
    @Transactional
    public boolean markAsReminded(Long id) {
        WorkCalendarReminder reminder = reminderMapper.selectById(id);
        if (reminder == null) {
            return false;
        }
        reminder.setIsReminded(true);
        reminder.setRemindedTime(LocalDateTime.now());
        reminder.setUpdateTime(LocalDateTime.now());
        return reminderMapper.updateById(reminder) > 0;
    }
}
