package com.legal.government.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.MessagePush;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息推送服务接口
 */
public interface MessagePushService extends IService<MessagePush> {

    /**
     * 发送系统消息
     */
    MessagePush sendMessage(String title, String content, String messageType,
                           Long receiverId, String receiverName, String channel);

    /**
     * 发送案件相关消息
     */
    MessagePush sendCaseMessage(String title, String content, Long caseId, String caseNo,
                               Long receiverId, String receiverName, String channel);

    /**
     * 批量发送消息给用户列表
     */
    void sendBatchMessage(String title, String content, String messageType,
                         List<Long> receiverIds, List<String> receiverNames, String channel);

    /**
     * 获取用户未读消息数
     */
    long getUnreadCount(Long userId);

    /**
     * 获取用户的消息列表
     */
    IPage<MessagePush> getUserMessages(Page<MessagePush> page, Long userId, String messageType);

    /**
     * 标记消息已读
     */
    boolean markAsRead(Long messageId);

    /**
     * 批量标记已读
     */
    boolean batchMarkAsRead(List<Long> messageIds);

    /**
     * 获取待发送的消息
     */
    List<MessagePush> getPendingMessages();

    /**
     * 标记消息已发送
     */
    boolean markAsSent(Long messageId);

    /**
     * 删除用户消息
     */
    boolean deleteUserMessage(Long messageId, Long userId);
}
