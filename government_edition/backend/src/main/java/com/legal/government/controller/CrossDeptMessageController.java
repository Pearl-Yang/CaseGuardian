package com.legal.government.controller;

import com.legal.government.entity.CrossDeptMessage;
import com.legal.government.service.CrossDeptMessageService;
import com.legal.government.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 跨部门消息控制器
 * 提供公检法跨部门消息互通的API接口
 */
@RestController
@RequestMapping("/api/cross-dept-message")
public class CrossDeptMessageController {
    
    @Autowired
    private CrossDeptMessageService crossDeptMessageService;
    
    /**
     * 获取消息列表
     */
    @GetMapping("/list")
    public Result<List<CrossDeptMessage>> getMessageList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sourceOrgType,
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        Map<String, Object> params = Map.of(
                "status", status != null ? status : "",
                "sourceOrgType", sourceOrgType != null ? sourceOrgType : "",
                "caseId", caseId != null ? caseId : "",
                "messageType", messageType != null ? messageType : "",
                "priority", priority != null ? priority : "",
                "startTime", startTime != null ? startTime : "",
                "endTime", endTime != null ? endTime : ""
        );
        
        List<CrossDeptMessage> messages = crossDeptMessageService.getMessageList(params);
        return Result.success(messages);
    }
    
    /**
     * 获取消息详情
     */
    @GetMapping("/{id}")
    public Result<CrossDeptMessage> getMessageDetail(@PathVariable Long id) {
        CrossDeptMessage message = crossDeptMessageService.getMessageDetail(id);
        return Result.success(message);
    }
    
    /**
     * 接收来自公安/法院的消息（对外接口）
     */
    @PostMapping("/receive")
    public Result<CrossDeptMessage> receiveMessage(@RequestBody CrossDeptMessage message) {
        CrossDeptMessage result = crossDeptMessageService.receiveMessage(message);
        return Result.success(result);
    }
    
    /**
     * 确认消息
     */
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmMessage(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        crossDeptMessageService.confirmMessage(id, userId, userName);
        return Result.success();
    }
    
    /**
     * 回复消息
     */
    @PostMapping("/{id}/reply")
    public Result<Void> replyMessage(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String replyContent = params.get("replyContent");
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        crossDeptMessageService.replyMessage(id, replyContent, userId, userName);
        return Result.success();
    }
    
    /**
     * 归档消息
     */
    @PostMapping("/{id}/archive")
    public Result<Void> archiveMessage(@PathVariable Long id) {
        crossDeptMessageService.archiveMessage(id);
        return Result.success();
    }
    
    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        int count = crossDeptMessageService.getUnreadCount(userId);
        return Result.success(count);
    }
    
    /**
     * 获取待处理消息（超期提醒）
     */
    @GetMapping("/pending")
    public Result<List<CrossDeptMessage>> getPendingMessages() {
        List<CrossDeptMessage> messages = crossDeptMessageService.getPendingMessages();
        return Result.success(messages);
    }
    
    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = crossDeptMessageService.getStatistics();
        return Result.success(stats);
    }
    
    /**
     * 根据案件获取消息
     */
    @GetMapping("/case/{caseId}")
    public Result<List<CrossDeptMessage>> getMessagesByCase(@PathVariable Long caseId) {
        List<CrossDeptMessage> messages = crossDeptMessageService.getMessagesByCaseId(caseId);
        return Result.success(messages);
    }
    
    /**
     * 获取消息类型列表
     */
    @GetMapping("/types")
    public Result<List<Map<String, Object>>> getMessageTypes(
            @RequestParam(required = false) String sourceOrgType) {
        // TODO: 从数据库查询消息类型配置
        return Result.success(List.of());
    }
}
