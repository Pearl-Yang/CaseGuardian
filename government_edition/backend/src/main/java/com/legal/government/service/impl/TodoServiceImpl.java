package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.TodoItem;
import com.legal.government.mapper.TodoItemMapper;
import com.legal.government.service.TodoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 待办事项服务实现
 */
@Service
public class TodoServiceImpl extends ServiceImpl<TodoItemMapper, TodoItem> implements TodoService {

    @Resource
    private TodoItemMapper todoItemMapper;

    @Override
    public IPage<TodoItem> getUserTodos(Page<TodoItem> page, Long userId, String status, String priority) {
        LambdaQueryWrapper<TodoItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TodoItem::getUserId, userId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(TodoItem::getStatus, status);
        }
        if (priority != null && !priority.isEmpty()) {
            wrapper.eq(TodoItem::getPriority, priority);
        }

        wrapper.orderByAsc(TodoItem::getDueDate)
               .orderByDesc(TodoItem::getPriority);
        return todoItemMapper.selectPage(page, wrapper);
    }

    @Override
    public List<TodoItem> getUserTodos(Long userId) {
        return todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .orderByAsc(TodoItem::getDueDate)
                .orderByDesc(TodoItem::getPriority)
        );
    }

    @Override
    public List<TodoItem> getTodayTodos(Long userId) {
        LocalDate today = LocalDate.now();
        return todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .le(TodoItem::getDueDate, today)
                .orderByAsc(TodoItem::getDueDate)
                .orderByDesc(TodoItem::getPriority)
        );
    }

    @Override
    public List<TodoItem> getOverdueTodos(Long userId) {
        LocalDate today = LocalDate.now();
        return todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .lt(TodoItem::getDueDate, today)
                .orderByAsc(TodoItem::getDueDate)
        );
    }

    @Override
    public List<TodoItem> getCaseTodos(Long caseId) {
        return todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getCaseId, caseId)
                .orderByDesc(TodoItem::getStatus)
                .orderByAsc(TodoItem::getDueDate)
        );
    }

    @Override
    @Transactional
    public TodoItem createTodo(TodoItem todo) {
        todo.setStatus(TodoItem.STATUS_TODO);
        todo.setIsReminded(false);
        todo.setCreateTime(LocalDateTime.now());
        todo.setUpdateTime(LocalDateTime.now());
        todoItemMapper.insert(todo);
        return todo;
    }

    @Override
    @Transactional
    public boolean updateTodo(TodoItem todo) {
        todo.setUpdateTime(LocalDateTime.now());
        return todoItemMapper.updateById(todo) > 0;
    }

    @Override
    @Transactional
    public boolean completeTodo(Long todoId, String completionNote) {
        TodoItem todo = todoItemMapper.selectById(todoId);
        if (todo == null) {
            return false;
        }
        todo.setStatus(TodoItem.STATUS_COMPLETED);
        todo.setCompletedTime(LocalDateTime.now());
        todo.setCompletionNote(completionNote);
        todo.setUpdateTime(LocalDateTime.now());
        return todoItemMapper.updateById(todo) > 0;
    }

    @Override
    @Transactional
    public boolean cancelTodo(Long todoId) {
        TodoItem todo = todoItemMapper.selectById(todoId);
        if (todo == null) {
            return false;
        }
        todo.setStatus(TodoItem.STATUS_CANCELLED);
        todo.setUpdateTime(LocalDateTime.now());
        return todoItemMapper.updateById(todo) > 0;
    }

    @Override
    public Map<String, Object> getTodoStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 待处理
        long todoCount = todoItemMapper.selectCount(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
        );
        stats.put("todoCount", todoCount);

        // 进行中
        long inProgressCount = todoItemMapper.selectCount(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_IN_PROGRESS)
        );
        stats.put("inProgressCount", inProgressCount);

        // 已完成
        long completedCount = todoItemMapper.selectCount(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_COMPLETED)
        );
        stats.put("completedCount", completedCount);

        // 逾期
        long overdueCount = todoItemMapper.selectCount(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .lt(TodoItem::getDueDate, LocalDate.now())
        );
        stats.put("overdueCount", overdueCount);

        // 今日到期
        long todayCount = todoItemMapper.selectCount(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .eq(TodoItem::getDueDate, LocalDate.now())
        );
        stats.put("todayCount", todayCount);

        return stats;
    }

    @Override
    public List<TodoItem> getUpcomingTodos(Long userId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);
        return todoItemMapper.selectList(
            new LambdaQueryWrapper<TodoItem>()
                .eq(TodoItem::getUserId, userId)
                .eq(TodoItem::getStatus, TodoItem.STATUS_TODO)
                .between(TodoItem::getDueDate, today, futureDate)
                .orderByAsc(TodoItem::getDueDate)
                .orderByDesc(TodoItem::getPriority)
        );
    }

    @Override
    @Transactional
    public boolean markAsReminded(Long todoId) {
        TodoItem todo = todoItemMapper.selectById(todoId);
        if (todo == null) {
            return false;
        }
        todo.setIsReminded(true);
        todo.setUpdateTime(LocalDateTime.now());
        return todoItemMapper.updateById(todo) > 0;
    }
}
