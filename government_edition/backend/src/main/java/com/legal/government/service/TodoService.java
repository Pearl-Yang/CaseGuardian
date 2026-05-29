package com.legal.government.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.TodoItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 待办事项服务接口
 */
public interface TodoService extends IService<TodoItem> {

    /**
     * 获取用户的待办事项列表
     */
    IPage<TodoItem> getUserTodos(Page<TodoItem> page, Long userId, String status, String priority);

    /**
     * 获取用户的待办事项（不分页）
     */
    List<TodoItem> getUserTodos(Long userId);

    /**
     * 获取用户的今日待办
     */
    List<TodoItem> getTodayTodos(Long userId);

    /**
     * 获取用户的逾期待办
     */
    List<TodoItem> getOverdueTodos(Long userId);

    /**
     * 获取案件的待办事项
     */
    List<TodoItem> getCaseTodos(Long caseId);

    /**
     * 创建待办事项
     */
    TodoItem createTodo(TodoItem todo);

    /**
     * 更新待办事项
     */
    boolean updateTodo(TodoItem todo);

    /**
     * 完成任务
     */
    boolean completeTodo(Long todoId, String completionNote);

    /**
     * 取消待办事项
     */
    boolean cancelTodo(Long todoId);

    /**
     * 获取待办统计
     */
    Map<String, Object> getTodoStatistics(Long userId);

    /**
     * 获取待到期提醒（未来3天内）
     */
    List<TodoItem> getUpcomingTodos(Long userId, int days);

    /**
     * 标记待办已提醒
     */
    boolean markAsReminded(Long todoId);
}
