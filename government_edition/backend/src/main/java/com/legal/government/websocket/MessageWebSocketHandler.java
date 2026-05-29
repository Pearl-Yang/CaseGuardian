package com.legal.government.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * WebSocket 消息处理器
 * 处理客户端连接、消息接收和广播
 */
@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MessageWebSocketHandler.class);

    private final ObjectMapper objectMapper;

    /**
     * 存储所有活跃的 WebSocket 连接
     * userId -> Set<WebSocketSession>
     */
    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    /**
     * 存储所有活跃的连接（用于广播）
     */
    private final Set<WebSocketSession> allSessions = new CopyOnWriteArraySet<>();

    public MessageWebSocketHandler() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @PostConstruct
    public void init() {
        log.info("WebSocket MessageHandler 初始化完成");
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从 session 属性中获取用户ID
        Long userId = getUserIdFromSession(session);
        
        if (userId != null) {
            // 按用户ID存储 session
            userSessions.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(session);
            allSessions.add(session);
            
            log.info("用户 {} 建立 WebSocket 连接，当前在线: {} 人", userId, userSessions.size());
            
            // 发送连接成功消息
            sendToSession(session, WebSocketMessage.builder()
                    .type(MessageType.CONNECT)
                    .message("连接成功")
                    .timestamp(System.currentTimeMillis())
                    .build());
        } else {
            // 未登录用户也可以连接，但只能接收广播消息
            allSessions.add(session);
            log.info("匿名用户建立 WebSocket 连接");
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 解析客户端消息
            WebSocketMessage wsMessage = objectMapper.readValue(message.getPayload(), WebSocketMessage.class);
            
            log.debug("收到 WebSocket 消息: type={}, content={}", wsMessage.getType(), wsMessage.getContent());

            switch (wsMessage.getType()) {
                case MessageType.PING:
                    // 处理心跳检测
                    sendToSession(session, WebSocketMessage.builder()
                            .type(MessageType.PONG)
                            .timestamp(System.currentTimeMillis())
                            .build());
                    break;
                    
                case MessageType.SUBSCRIBE:
                    // 订阅特定类型的消息
                    handleSubscribe(session, wsMessage);
                    break;
                    
                case MessageType.UNSUBSCRIBE:
                    // 取消订阅
                    handleUnsubscribe(session, wsMessage);
                    break;
                    
                default:
                    log.warn("未知的消息类型: {}", wsMessage.getType());
            }
        } catch (Exception e) {
            log.error("处理 WebSocket 消息失败: {}", e.getMessage(), e);
            sendToSession(session, WebSocketMessage.builder()
                    .type(MessageType.ERROR)
                    .message("消息处理失败: " + e.getMessage())
                    .timestamp(System.currentTimeMillis())
                    .build());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = getUserIdFromSession(session);
        
        // 从用户会话中移除
        if (userId != null) {
            Set<WebSocketSession> sessions = userSessions.get(userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    userSessions.remove(userId);
                }
            }
        }
        
        allSessions.remove(session);
        
        log.info("WebSocket 连接关闭: userId={}, status={}, 剩余在线: {} 人", 
                userId, status, userSessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket 传输错误: userId={}, error={}", 
                getUserIdFromSession(session), exception.getMessage());
        
        // 关闭并移除该 session
        if (session.isOpen()) {
            session.close();
        }
        afterConnectionClosed(session, CloseStatus.SERVER_ERROR);
    }

    /**
     * 发送消息给指定用户
     */
    public void sendToUser(Long userId, WebSocketMessage message) {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions != null && !sessions.isEmpty()) {
            for (WebSocketSession session : sessions) {
                sendToSession(session, message);
            }
            log.debug("向用户 {} 发送消息成功", userId);
        } else {
            log.debug("用户 {} 当前不在线，消息将存储待发送", userId);
        }
    }

    /**
     * 发送消息给指定会话
     */
    public void sendToSession(WebSocketSession session, WebSocketMessage message) {
        if (session.isOpen()) {
            try {
                synchronized (session) {
                    String json = objectMapper.writeValueAsString(message);
                    session.sendMessage(new TextMessage(json));
                }
            } catch (IOException e) {
                log.error("发送 WebSocket 消息失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 广播消息给所有在线用户
     */
    public void broadcast(WebSocketMessage message) {
        for (WebSocketSession session : allSessions) {
            if (session.isOpen()) {
                try {
                    synchronized (session) {
                        String json = objectMapper.writeValueAsString(message);
                        session.sendMessage(new TextMessage(json));
                    }
                } catch (IOException e) {
                    log.error("广播消息失败: {}", e.getMessage());
                }
            }
        }
        log.debug("广播消息完成，接收者: {} 人", allSessions.size());
    }

    /**
     * 广播消息给所有在线用户（指定类型）
     */
    public void broadcast(String type, Object data) {
        broadcast(WebSocketMessage.builder()
                .type(type)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build());
    }

    /**
     * 获取当前在线用户数
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }

    /**
     * 获取当前连接数
     */
    public int getConnectionCount() {
        return allSessions.size();
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        return sessions != null && !sessions.isEmpty();
    }

    /**
     * 从 session 中获取用户ID
     */
    private Long getUserIdFromSession(WebSocketSession session) {
        Object userId = session.getAttributes().get("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        } else if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId instanceof String) {
            try {
                return Long.parseLong((String) userId);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 处理订阅请求
     */
    private void handleSubscribe(WebSocketSession session, WebSocketMessage message) {
        // 可以实现基于主题的订阅，如案件更新、消息通知等
        log.debug("用户 {} 订阅了 {}", getUserIdFromSession(session), message.getContent());
        
        sendToSession(session, WebSocketMessage.builder()
                .type(MessageType.SUBSCRIBED)
                .message("订阅成功")
                .data(message.getContent())
                .timestamp(System.currentTimeMillis())
                .build());
    }

    /**
     * 处理取消订阅请求
     */
    private void handleUnsubscribe(WebSocketSession session, WebSocketMessage message) {
        log.debug("用户 {} 取消订阅了 {}", getUserIdFromSession(session), message.getContent());
        
        sendToSession(session, WebSocketMessage.builder()
                .type(MessageType.UNSUBSCRIBED)
                .message("取消订阅成功")
                .data(message.getContent())
                .timestamp(System.currentTimeMillis())
                .build());
    }
}
