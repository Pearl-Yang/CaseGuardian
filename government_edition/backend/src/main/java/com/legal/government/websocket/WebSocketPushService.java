package com.legal.government.websocket;

import com.legal.government.entity.CrossDeptMessage;
import com.legal.government.entity.MessagePush;
import com.legal.government.entity.SupervisionCase;
import com.legal.government.entity.TodoItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 推送服务
 * 提供统一的消息推送接口，供各个业务模块调用
 */
@Service
public class WebSocketPushService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketPushService.class);

    @Autowired
    private MessageWebSocketHandler webSocketHandler;

    // ==================== 跨部门消息推送 ====================

    /**
     * 推送跨部门消息给指定用户
     */
    public void pushCrossDeptMessage(Long userId, CrossDeptMessage message) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", message.getId());
        data.put("messageNo", message.getMessageNo());
        data.put("sourceOrgType", message.getSourceOrgType());
        data.put("sourceOrgName", message.getSourceOrgName());
        data.put("messageType", message.getMessageType());
        data.put("messageTitle", message.getMessageTitle());
        data.put("messageContent", message.getMessageContent());
        data.put("caseNo", message.getCaseNo());
        data.put("priority", message.getPriority());
        data.put("receiveTime", message.getReceiveTime());

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.CROSS_DEPT_MESSAGE)
                .message("收到来自" + message.getSourceOrgName() + "的新消息")
                .data(data)
                .timestamp(System.currentTimeMillis())
                .priority(message.getPriority())
                .receiverId(userId)
                .source("CROSS_DEPT")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送跨部门消息: {}", userId, message.getMessageTitle());
    }

    /**
     * 广播跨部门消息（推送消息给所有相关人员）
     */
    public void broadcastCrossDeptMessage(CrossDeptMessage message) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", message.getId());
        data.put("messageNo", message.getMessageNo());
        data.put("sourceOrgType", message.getSourceOrgType());
        data.put("sourceOrgName", message.getSourceOrgName());
        data.put("messageType", message.getMessageType());
        data.put("messageTitle", message.getMessageTitle());
        data.put("messageContent", message.getMessageContent());
        data.put("caseNo", message.getCaseNo());
        data.put("priority", message.getPriority());
        data.put("receiveTime", message.getReceiveTime());

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.CROSS_DEPT_MESSAGE)
                .message("收到来自" + message.getSourceOrgName() + "的新消息")
                .data(data)
                .timestamp(System.currentTimeMillis())
                .priority(message.getPriority())
                .source("CROSS_DEPT")
                .build();

        webSocketHandler.broadcast(wsMessage);
        log.info("广播跨部门消息: {}", message.getMessageTitle());
    }

    // ==================== 预警提醒推送 ====================

    /**
     * 推送预警提醒给指定用户
     */
    public void pushWarningAlert(Long userId, SupervisionCase supervisionCase, String warningLevel, String reason) {
        Map<String, Object> data = new HashMap<>();
        data.put("supervisionCaseId", supervisionCase.getId());
        data.put("caseNo", supervisionCase.getCaseNo());
        data.put("caseName", supervisionCase.getCaseName());
        data.put("warningLevel", warningLevel);
        data.put("warningReason", reason);
        data.put("overallStatus", supervisionCase.getOverallStatus());
        data.put("warningReasons", supervisionCase.getWarningReasons());

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.WARNING_ALERT)
                .message("案件 [" + supervisionCase.getCaseNo() + "] 预警级别变更: " + warningLevel)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .priority(warningLevel.equals("RED") ? "URGENT" : "HIGH")
                .receiverId(userId)
                .source("SUPERVISION")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送预警提醒: {} - {}", userId, supervisionCase.getCaseNo(), warningLevel);
    }

    /**
     * 推送即将超期提醒
     */
    public void pushExpiringAlert(Long userId, String stageName, String caseNo, int remainingDays) {
        Map<String, Object> data = new HashMap<>();
        data.put("caseNo", caseNo);
        data.put("stageName", stageName);
        data.put("remainingDays", remainingDays);

        String message = remainingDays <= 0 
                ? "案件 [" + caseNo + "] " + stageName + " 已超期！"
                : "案件 [" + caseNo + "] " + stageName + " 还有 " + remainingDays + " 天到期";

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.WARNING_ALERT)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .priority(remainingDays <= 3 ? "URGENT" : "HIGH")
                .receiverId(userId)
                .source("SUPERVISION")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送超期提醒: {} - {}", userId, caseNo, remainingDays);
    }

    /**
     * 广播预警级别变化
     */
    public void broadcastWarningLevelChange(SupervisionCase supervisionCase, String oldLevel, String newLevel) {
        Map<String, Object> data = new HashMap<>();
        data.put("supervisionCaseId", supervisionCase.getId());
        data.put("caseNo", supervisionCase.getCaseNo());
        data.put("caseName", supervisionCase.getCaseName());
        data.put("oldWarningLevel", oldLevel);
        data.put("newWarningLevel", newLevel);
        data.put("warningReasons", supervisionCase.getWarningReasons());
        data.put("handlerId", supervisionCase.getHandlerId());
        data.put("handlerName", supervisionCase.getHandlerName());

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.WARNING_LEVEL_CHANGE)
                .message("案件 [" + supervisionCase.getCaseNo() + "] 预警级别从 " + oldLevel + " 变更为 " + newLevel)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .priority(newLevel.equals("RED") ? "URGENT" : "HIGH")
                .source("SUPERVISION")
                .build();

        webSocketHandler.broadcast(wsMessage);
        log.info("广播预警级别变化: {} - {} -> {}", supervisionCase.getCaseNo(), oldLevel, newLevel);
    }

    // ==================== 待办提醒推送 ====================

    /**
     * 推送待办提醒
     */
    public void pushTodoReminder(Long userId, TodoItem todo) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", todo.getId());
        data.put("title", todo.getTitle());
        data.put("todoType", todo.getTodoType());
        data.put("dueDate", todo.getDueDate());
        data.put("caseNo", todo.getCaseNo());
        data.put("caseName", todo.getCaseName());

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.TODO_REMINDER)
                .message("待办事项: " + todo.getTitle())
                .data(data)
                .timestamp(System.currentTimeMillis())
                .receiverId(userId)
                .source("TODO")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送待办提醒: {}", userId, todo.getTitle());
    }

    // ==================== 案件更新推送 ====================

    /**
     * 推送案件更新消息
     */
    public void pushCaseUpdate(Long userId, Long caseId, String caseNo, String updateType, String updateContent) {
        Map<String, Object> data = new HashMap<>();
        data.put("caseId", caseId);
        data.put("caseNo", caseNo);
        data.put("updateType", updateType);
        data.put("updateContent", updateContent);

        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.CASE_UPDATE)
                .message("案件 [" + caseNo + "] 有新更新: " + updateContent)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .receiverId(userId)
                .source("CASE")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送案件更新: {} - {}", userId, caseNo, updateType);
    }

    // ==================== 系统通知推送 ====================

    /**
     * 推送系统通知
     */
    public void pushSystemNotification(Long userId, String title, String content) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.SYSTEM_NOTIFICATION)
                .message(title)
                .data(content)
                .timestamp(System.currentTimeMillis())
                .receiverId(userId)
                .source("SYSTEM")
                .build();

        webSocketHandler.sendToUser(userId, wsMessage);
        log.info("向用户 {} 推送系统通知: {}", userId, title);
    }

    /**
     * 广播系统通知
     */
    public void broadcastSystemNotification(String title, String content) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.SYSTEM_NOTIFICATION)
                .message(title)
                .data(content)
                .timestamp(System.currentTimeMillis())
                .source("SYSTEM")
                .build();

        webSocketHandler.broadcast(wsMessage);
        log.info("广播系统通知: {}", title);
    }

    // ==================== 监督看板推送 ====================

    /**
     * 推送监督更新
     */
    public void pushSupervisionUpdate(SupervisionCase supervisionCase, String updateType) {
        Map<String, Object> data = new HashMap<>();
        data.put("supervisionCaseId", supervisionCase.getId());
        data.put("caseNo", supervisionCase.getCaseNo());
        data.put("caseName", supervisionCase.getCaseName());
        data.put("warningLevel", supervisionCase.getWarningLevel());
        data.put("overallStatus", supervisionCase.getOverallStatus());
        data.put("updateType", updateType);

        // 推送给承办人
        if (supervisionCase.getHandlerId() != null) {
            WebSocketMessage wsMessage = WebSocketMessage.builder()
                    .type(MessageType.SUPERVISION_UPDATE)
                    .message("案件 [" + supervisionCase.getCaseNo() + "] 监督状态更新: " + updateType)
                    .data(data)
                    .timestamp(System.currentTimeMillis())
                    .receiverId(supervisionCase.getHandlerId())
                    .source("SUPERVISION")
                    .build();
            webSocketHandler.sendToUser(supervisionCase.getHandlerId(), wsMessage);
        }

        log.info("推送监督更新: {} - {}", supervisionCase.getCaseNo(), updateType);
    }

    // ==================== 通用推送方法 ====================

    /**
     * 推送消息给指定用户
     */
    public void pushToUser(Long userId, String type, String message, Object data) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(type)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .receiverId(userId)
                .build();
        webSocketHandler.sendToUser(userId, wsMessage);
    }

    /**
     * 广播消息
     */
    public void broadcastToAll(String type, String message, Object data) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(type)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
        webSocketHandler.broadcast(wsMessage);
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineUserCount() {
        return webSocketHandler.getOnlineUserCount();
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        return webSocketHandler.isUserOnline(userId);
    }
}
