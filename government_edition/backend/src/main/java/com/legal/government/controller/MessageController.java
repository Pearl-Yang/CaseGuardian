package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.MessagePush;
import com.legal.government.service.MessagePushService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息推送控制器
 * 提供消息的发送、查询、标记已读等功能
 */
@RestController
@RequestMapping("/message")
@CrossOrigin
public class MessageController {

    @Resource
    private MessagePushService messagePushService;

    /**
     * 获取用户消息列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getMessageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) Boolean unreadOnly) {

        Page<MessagePush> pageParam = new Page<>(page, pageSize);
        IPage<MessagePush> result = messagePushService.getUserMessages(pageParam, userId, messageType);

        // 如果需要只显示未读消息
        if (unreadOnly != null && unreadOnly) {
            result.getRecords().removeIf(msg -> msg.getReadTime() != null);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取未读消息数
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@RequestParam Long userId) {
        long count = messagePushService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * 获取消息详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<MessagePush> getMessageById(@PathVariable Long id) {
        MessagePush message = messagePushService.getById(id);
        if (message == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(message);
    }

    /**
     * 发送消息
     */
    @PostMapping("/send")
    public ResponseEntity<MessagePush> sendMessage(@RequestBody SendMessageRequest request) {
        MessagePush message = messagePushService.sendMessage(
            request.getTitle(),
            request.getContent(),
            request.getMessageType(),
            request.getReceiverId(),
            request.getReceiverName(),
            request.getChannel()
        );
        return ResponseEntity.ok(message);
    }

    /**
     * 发送案件相关消息
     */
    @PostMapping("/send/case")
    public ResponseEntity<MessagePush> sendCaseMessage(@RequestBody SendCaseMessageRequest request) {
        MessagePush message = messagePushService.sendCaseMessage(
            request.getTitle(),
            request.getContent(),
            request.getCaseId(),
            request.getCaseNo(),
            request.getReceiverId(),
            request.getReceiverName(),
            request.getChannel()
        );
        return ResponseEntity.ok(message);
    }

    /**
     * 标记消息已读
     */
    @PostMapping("/{id}/read")
    public ResponseEntity<Boolean> markAsRead(@PathVariable Long id) {
        boolean success = messagePushService.markAsRead(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量标记已读
     */
    @PostMapping("/batch/read")
    public ResponseEntity<Boolean> batchMarkAsRead(@RequestBody List<Long> messageIds) {
        boolean success = messagePushService.batchMarkAsRead(messageIds);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteMessage(
            @PathVariable Long id,
            @RequestParam Long userId) {

        boolean success = messagePushService.deleteUserMessage(id, userId);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除消息
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> batchDelete(
            @RequestBody List<Long> messageIds,
            @RequestParam Long userId) {

        boolean allSuccess = true;
        for (Long id : messageIds) {
            if (!messagePushService.deleteUserMessage(id, userId)) {
                allSuccess = false;
            }
        }
        return ResponseEntity.ok(allSuccess);
    }

    /**
     * 获取系统通知
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemMessages(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId) {

        Page<MessagePush> pageParam = new Page<>(page, pageSize);
        IPage<MessagePush> result = messagePushService.getUserMessages(
            pageParam, userId, MessagePush.TYPE_SYSTEM_NOTICE);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());

        return ResponseEntity.ok(response);
    }
}

/**
 * 发送消息请求对象
 */
class SendMessageRequest {
    private String title;
    private String content;
    private String messageType;
    private Long receiverId;
    private String receiverName;
    private String channel;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
}

/**
 * 发送案件消息请求对象
 */
class SendCaseMessageRequest extends SendMessageRequest {
    private Long caseId;
    private String caseNo;

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }
}
