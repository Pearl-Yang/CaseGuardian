package com.legal.government.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.MessagePush;
import com.legal.government.entity.TodoItem;
import com.legal.government.entity.User;
import com.legal.government.mapper.MessagePushMapper;
import com.legal.government.mapper.TodoItemMapper;
import com.legal.government.mapper.UserMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件期限提醒定时任务
 * 定期检查待办事项和案件期限，发送提醒消息
 */
@Component
public class DeadlineReminderTask {

    @Resource
    private TodoItemMapper todoItemMapper;

    @Resource
    private MessagePushMapper messagePushMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 每小时检查一次即将到期的案件期限节点
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void checkDeadlineReminders() {
        // 检查即将到期的待办事项（3天内）
        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);

        List<TodoItem> upcomingTodos = todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .between(TodoItem::getDueDate, today, threeDaysLater)
                .isNull(TodoItem::getRemindTime)
        );

        for (TodoItem todo : upcomingTodos) {
            if (todo.getUserId() != null) {
                createDeadlineReminder(todo);
                todo.setRemindTime(LocalDateTime.now());
                todoItemMapper.updateById(todo);
            }
        }
    }

    /**
     * 每小时检查一次逾期的待办事项
     */
    @Scheduled(cron = "0 30 * * * ?")
    @Transactional
    public void checkOverdueTodos() {
        LocalDate today = LocalDate.now();

        // 查找逾期的待办事项（未提醒的）
        List<TodoItem> overdueTodos = todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .lt(TodoItem::getDueDate, today)
                .isNull(TodoItem::getRemindTime)
        );

        for (TodoItem todo : overdueTodos) {
            createOverdueReminder(todo);
            todo.setRemindTime(LocalDateTime.now());
            todoItemMapper.updateById(todo);
        }
    }

    /**
     * 每天早上9点发送当天待办提醒
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void sendDailyTodoReminder() {
        LocalDate today = LocalDate.now();

        // 获取所有有未完成待办的用户
        List<User> activeUsers = userMapper.selectList(
            new LambdaQueryWrapper<User>()
                .eq(User::getStatus, User.STATUS_ACTIVE)
                .eq(User::getDeleted, 0)
        );

        for (User user : activeUsers) {
            // 获取用户今天的待办数量
            Long todayTodoCount = todoItemMapper.countTodayTodos(user.getId(), today);
            if (todayTodoCount != null && todayTodoCount > 0) {
                MessagePush message = new MessagePush();
                message.setTitle("今日待办提醒");
                message.setContent("您好！您今日有 " + todayTodoCount + " 项待办事项需要处理。\n" +
                    "请及时登录系统查看详情。");
                message.setMessageType(MessagePush.TYPE_DEADLINE_REMIND);
                message.setReceiverId(user.getId());
                message.setReceiverName(user.getRealName());
                message.setChannel(MessagePush.CHANNEL_SYSTEM);
                message.setStatus(MessagePush.STATUS_SENT);
                message.setSendTime(LocalDateTime.now());
                message.setCreateTime(LocalDateTime.now());
                message.setUpdateTime(LocalDateTime.now());

                messagePushMapper.insert(message);
            }
        }
    }

    /**
     * 创建期限提醒消息
     */
    private void createDeadlineReminder(TodoItem todo) {
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), todo.getDueDate());

        MessagePush message = new MessagePush();
        message.setTitle("待办事项即将到期提醒");
        message.setContent("您的待办事项 [" + todo.getTitle() + "]" +
            (daysLeft == 0 ? "今天到期" : "还有 " + daysLeft + " 天到期") +
            "，请及时处理！\n截止日期：" + todo.getDueDate() +
            (todo.getCaseName() != null ? "\n关联案件：" + todo.getCaseName() : ""));
        message.setMessageType(MessagePush.TYPE_DEADLINE_REMIND);
        message.setPriority(daysLeft == 0 ? MessagePush.PRIORITY_URGENT : MessagePush.PRIORITY_HIGH);
        message.setCaseId(todo.getCaseId());
        message.setCaseNo(todo.getCaseNo());
        message.setReceiverId(todo.getUserId());
        message.setReceiverName(todo.getUserName());
        message.setChannel(MessagePush.CHANNEL_SYSTEM);
        message.setStatus(MessagePush.STATUS_SENT);
        message.setSendTime(LocalDateTime.now());
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());

        messagePushMapper.insert(message);
    }

    /**
     * 创建待办逾期提醒
     */
    private void createOverdueReminder(TodoItem todo) {
        MessagePush message = new MessagePush();
        message.setTitle("待办事项逾期提醒");
        message.setContent("您的待办事项 [" + todo.getTitle() + "] 已逾期！\n" +
            "截止日期：" + todo.getDueDate() + "\n" +
            (todo.getCaseName() != null ? "关联案件：" + todo.getCaseName() : ""));
        message.setMessageType(MessagePush.TYPE_DEADLINE_REMIND);
        message.setPriority(MessagePush.PRIORITY_URGENT);
        message.setCaseId(todo.getCaseId());
        message.setCaseNo(todo.getCaseNo());
        message.setReceiverId(todo.getUserId());
        message.setReceiverName(todo.getUserName());
        message.setChannel(MessagePush.CHANNEL_SYSTEM);
        message.setStatus(MessagePush.STATUS_SENT);
        message.setSendTime(LocalDateTime.now());
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());

        messagePushMapper.insert(message);
    }
}
