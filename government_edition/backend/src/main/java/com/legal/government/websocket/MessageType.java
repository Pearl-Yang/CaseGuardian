package com.legal.government.websocket;

/**
 * WebSocket 消息类型常量
 */
public class MessageType {
    
    // 连接相关
    public static final String CONNECT = "CONNECT";
    public static final String DISCONNECT = "DISCONNECT";
    
    // 心跳检测
    public static final String PING = "PING";
    public static final String PONG = "PONG";
    
    // 订阅相关
    public static final String SUBSCRIBE = "SUBSCRIBE";
    public static final String SUBSCRIBED = "SUBSCRIBED";
    public static final String UNSUBSCRIBE = "UNSUBSCRIBE";
    public static final String UNSUBSCRIBED = "UNSUBSCRIBED";
    
    // 消息通知
    public static final String CROSS_DEPT_MESSAGE = "CROSS_DEPT_MESSAGE";  // 跨部门消息
    public static final String WARNING_ALERT = "WARNING_ALERT";             // 预警提醒
    public static final String TODO_REMINDER = "TODO_REMINDER";           // 待办提醒
    public static final String CASE_UPDATE = "CASE_UPDATE";               // 案件更新
    public static final String SYSTEM_NOTIFICATION = "SYSTEM_NOTIFICATION"; // 系统通知
    
    // 监督看板
    public static final String SUPERVISION_UPDATE = "SUPERVISION_UPDATE";  // 监督更新
    public static final String WARNING_LEVEL_CHANGE = "WARNING_LEVEL_CHANGE"; // 预警级别变化
    
    // 通用
    public static final String ERROR = "ERROR";
    public static final String SUCCESS = "SUCCESS";
}
