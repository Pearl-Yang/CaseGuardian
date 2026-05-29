package com.legal.government.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * WebSocket 消息体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 消息类型
     */
    private String type;
    
    /**
     * 消息内容
     */
    private String message;

    /**
     * 获取消息内容（兼容getMessage）
     */
    public String getContent() {
        return message;
    }

    /**
     * 消息数据（可用于传递复杂对象）
     */
    private Object data;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    /**
     * 消息ID（可选）
     */
    private String messageId;
    
    /**
     * 优先级
     */
    private String priority;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 接收者ID（用于单发消息）
     */
    private Long receiverId;
    
    /**
     * 消息来源
     */
    private String source;
}
