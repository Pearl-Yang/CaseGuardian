package com.legal.government.controller;

import com.legal.government.entity.WorkCalendarReminder;
import com.legal.government.entity.CaseDocumentDeadline;
import com.legal.government.service.WorkCalendarReminderService;
import com.legal.government.service.CaseDocumentDeadlineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作日历控制器
 * 支持承办人自主设定在截止日期前若干自然日触发提醒
 * 满足个性化需求，提升案件办理规范化水平
 */
@RestController
@RequestMapping("/work-calendar")
@CrossOrigin
public class WorkCalendarController {

    @Resource
    private WorkCalendarReminderService reminderService;

    @Resource
    private CaseDocumentDeadlineService deadlineService;

    /**
     * 获取用户在指定日期范围内的日历数据（包含所有类型的事件）
     * 包括：待办任务、案件期限、自定义提醒
     */
    @GetMapping("/events")
    public ResponseEntity<Map<String, Object>> getCalendarEvents(
            @RequestParam Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        // 获取自定义提醒
        List<WorkCalendarReminder> reminders = reminderService.getRemindersByDateRange(userId, start, end);

        // 获取案件文书期限
        List<CaseDocumentDeadline> deadlines = deadlineService.getDeadlinesByDateRange(userId, start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("reminders", reminders);
        response.put("deadlines", deadlines);
        response.put("startDate", startDate);
        response.put("endDate", endDate);

        return ResponseEntity.ok(response);
    }

    /**
     * 获取指定日期的日历事件
     */
    @GetMapping("/events/date")
    public ResponseEntity<Map<String, Object>> getEventsByDate(
            @RequestParam Long userId,
            @RequestParam String eventDate) {

        LocalDate date = LocalDate.parse(eventDate);
        List<WorkCalendarReminder> reminders = reminderService.getRemindersByDate(userId, date);
        List<CaseDocumentDeadline> deadlines = deadlineService.getDeadlinesByDateRange(userId, date, date);

        Map<String, Object> response = new HashMap<>();
        response.put("reminders", reminders);
        response.put("deadlines", deadlines);
        response.put("eventDate", eventDate);

        return ResponseEntity.ok(response);
    }

    /**
     * 获取即将到期的文书期限
     */
    @GetMapping("/deadlines/upcoming")
    public ResponseEntity<List<CaseDocumentDeadline>> getUpcomingDeadlines(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "7") Integer days) {
        List<CaseDocumentDeadline> deadlines = deadlineService.getUpcomingDeadlines(userId, days);
        return ResponseEntity.ok(deadlines);
    }

    /**
     * 获取超期的文书期限
     */
    @GetMapping("/deadlines/overdue")
    public ResponseEntity<List<CaseDocumentDeadline>> getOverdueDeadlines(@RequestParam Long userId) {
        List<CaseDocumentDeadline> deadlines = deadlineService.getOverdueDeadlines(userId);
        return ResponseEntity.ok(deadlines);
    }

    /**
     * 获取即将到期的提醒（未来7天）
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<WorkCalendarReminder>> getUpcomingReminders(@RequestParam Long userId) {
        List<WorkCalendarReminder> reminders = reminderService.getUpcomingReminders(userId);
        return ResponseEntity.ok(reminders);
    }

    /**
     * 获取日历统计数据
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getCalendarStats(@RequestParam Long userId) {
        Map<String, Object> stats = reminderService.getReminderStatistics(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * 创建自定义提醒
     */
    @PostMapping("/reminder")
    public ResponseEntity<WorkCalendarReminder> createReminder(@RequestBody WorkCalendarReminder reminder) {
        WorkCalendarReminder created = reminderService.createReminder(reminder);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新自定义提醒
     */
    @PutMapping("/reminder/{id}")
    public ResponseEntity<Boolean> updateReminder(
            @PathVariable Long id,
            @RequestBody WorkCalendarReminder reminder) {
        reminder.setId(id);
        boolean success = reminderService.updateReminder(reminder);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除自定义提醒
     */
    @DeleteMapping("/reminder/{id}")
    public ResponseEntity<Boolean> deleteReminder(@PathVariable Long id) {
        boolean success = reminderService.deleteReminder(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 完成提醒
     */
    @PostMapping("/reminder/{id}/complete")
    public ResponseEntity<Boolean> completeReminder(@PathVariable Long id) {
        boolean success = reminderService.completeReminder(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 取消提醒
     */
    @PostMapping("/reminder/{id}/cancel")
    public ResponseEntity<Boolean> cancelReminder(@PathVariable Long id) {
        boolean success = reminderService.cancelReminder(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取案件关联的所有提醒
     */
    @GetMapping("/reminder/case/{caseId}")
    public ResponseEntity<List<WorkCalendarReminder>> getCaseReminders(@PathVariable Long caseId) {
        List<WorkCalendarReminder> reminders = reminderService.getRemindersByCaseId(caseId);
        return ResponseEntity.ok(reminders);
    }

    /**
     * 批量创建提醒
     */
    @PostMapping("/reminder/batch")
    public ResponseEntity<Boolean> batchCreateReminders(@RequestBody List<WorkCalendarReminder> reminders) {
        for (WorkCalendarReminder reminder : reminders) {
            reminderService.createReminder(reminder);
        }
        return ResponseEntity.ok(true);
    }
}
