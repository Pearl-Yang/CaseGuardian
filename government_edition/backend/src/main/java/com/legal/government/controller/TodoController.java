package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.TodoItem;
import com.legal.government.service.TodoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 待办事项控制器
 * 提供个人待办的管理功能
 */
@RestController
@RequestMapping("/todo")
@CrossOrigin
public class TodoController {

    @Resource
    private TodoService todoService;

    /**
     * 获取用户的待办事项列表（分页）
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getTodoList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {

        Page<TodoItem> pageParam = new Page<>(page, pageSize);
        IPage<TodoItem> result = todoService.getUserTodos(pageParam, userId, status, priority);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户的待办事项（不分页）
     */
    @GetMapping("/all")
    public ResponseEntity<List<TodoItem>> getAllTodos(
            @RequestParam Long userId,
            @RequestParam(required = false) String status) {

        List<TodoItem> todos = todoService.getUserTodos(userId);
        return ResponseEntity.ok(todos);
    }

    /**
     * 获取今日待办
     */
    @GetMapping("/today")
    public ResponseEntity<List<TodoItem>> getTodayTodos(@RequestParam Long userId) {
        List<TodoItem> todos = todoService.getTodayTodos(userId);
        return ResponseEntity.ok(todos);
    }

    /**
     * 获取逾期待办
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<TodoItem>> getOverdueTodos(@RequestParam Long userId) {
        List<TodoItem> todos = todoService.getOverdueTodos(userId);
        return ResponseEntity.ok(todos);
    }

    /**
     * 获取待办统计
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTodoStats(@RequestParam Long userId) {
        Map<String, Object> stats = todoService.getTodoStatistics(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取指定案件的待办事项
     */
    @GetMapping("/case/{caseId}")
    public ResponseEntity<List<TodoItem>> getCaseTodos(@PathVariable Long caseId) {
        List<TodoItem> todos = todoService.getCaseTodos(caseId);
        return ResponseEntity.ok(todos);
    }

    /**
     * 创建待办事项
     */
    @PostMapping
    public ResponseEntity<TodoItem> createTodo(@RequestBody TodoItem todo) {
        TodoItem created = todoService.createTodo(todo);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新待办事项
     */
    @PutMapping("/{id}")
    public ResponseEntity<Boolean> updateTodo(@PathVariable Long id, @RequestBody TodoItem todo) {
        todo.setId(id);
        boolean success = todoService.updateTodo(todo);
        return ResponseEntity.ok(success);
    }

    /**
     * 完成任务
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<Boolean> completeTodo(
            @PathVariable Long id,
            @RequestParam(required = false) String completionNote) {

        boolean success = todoService.completeTodo(id, completionNote);
        return ResponseEntity.ok(success);
    }

    /**
     * 取消待办事项
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Boolean> cancelTodo(@PathVariable Long id) {
        boolean success = todoService.cancelTodo(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量完成任务
     */
    @PostMapping("/batch/complete")
    public ResponseEntity<Boolean> batchComplete(
            @RequestBody List<Long> ids,
            @RequestParam(required = false) String completionNote) {

        boolean allSuccess = true;
        for (Long id : ids) {
            if (!todoService.completeTodo(id, completionNote)) {
                allSuccess = false;
            }
        }
        return ResponseEntity.ok(allSuccess);
    }

    /**
     * 批量取消待办
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> batchCancel(@RequestBody List<Long> ids) {
        boolean allSuccess = true;
        for (Long id : ids) {
            if (!todoService.cancelTodo(id)) {
                allSuccess = false;
            }
        }
        return ResponseEntity.ok(allSuccess);
    }

    /**
     * 获取即将到期的待办（未来3天）
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<TodoItem>> getUpcomingTodos(@RequestParam Long userId) {
        List<TodoItem> todos = todoService.getUpcomingTodos(userId, 3);
        return ResponseEntity.ok(todos);
    }

    /**
     * 标记待办已提醒
     */
    @PostMapping("/{id}/mark-reminded")
    public ResponseEntity<Boolean> markAsReminded(@PathVariable Long id) {
        boolean success = todoService.markAsReminded(id);
        return ResponseEntity.ok(success);
    }
}
