package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.MessagePush;
import com.legal.government.entity.TodoItem;
import com.legal.government.mapper.MessagePushMapper;
import com.legal.government.service.MessagePushService;
import com.legal.government.service.TodoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息推送服务实现
 */
@Service
public class MessagePushServiceImpl extends ServiceImpl<MessagePushMapper, MessagePush> implements MessagePushService {

    @Resource
    private MessagePushMapper messagePushMapper;

    @Resource
    private TodoService todoService;

    @Override
    @Transactional
    public MessagePush sendMessage(String title, String content, String messageType,
                                   Long receiverId, String receiverName, String channel) {
        MessagePush message = new MessagePush();
        message.setTitle(title);
        message.setContent(content);
        message.setMessageType(messageType);
        message.setReceiverId(receiverId);
        message.setReceiverName(receiverName);
        message.setChannel(channel);
        message.setSendTime(LocalDateTime.now());
        message.setStatus(MessagePush.STATUS_SENT);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());

        baseMapper.insert(message);
        return message;
    }

    @Override
    @Transactional
    public MessagePush sendCaseMessage(String title, String content, Long caseId, String caseNo,
                                       Long receiverId, String receiverName, String channel) {
        MessagePush message = sendMessage(title, content, MessagePush.TYPE_CASE_UPDATE,
            receiverId, receiverName, channel);
        message.setCaseId(caseId);
        message.setCaseNo(caseNo);
        baseMapper.updateById(message);
        return message;
    }

    @Override
    @Transactional
    public void sendBatchMessage(String title, String content, String messageType,
                                 List<Long> receiverIds, List<String> receiverNames, String channel) {
        for (int i = 0; i < receiverIds.size(); i++) {
            sendMessage(title, content, messageType,
                receiverIds.get(i), receiverNames.get(i), channel);
        }
    }

    @Override
    public long getUnreadCount(Long userId) {
        return baseMapper.selectCount(
            new LambdaQueryWrapper<MessagePush>()
                .eq(MessagePush::getReceiverId, userId)
                .isNull(MessagePush::getReadTime)
                .eq(MessagePush::getStatus, MessagePush.STATUS_SENT)
        );
    }

    @Override
    public IPage<MessagePush> getUserMessages(Page<MessagePush> page, Long userId, String messageType) {
        LambdaQueryWrapper<MessagePush> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessagePush::getReceiverId, userId);

        if (messageType != null && !messageType.isEmpty()) {
            wrapper.eq(MessagePush::getMessageType, messageType);
        }

        wrapper.orderByDesc(MessagePush::getSendTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public boolean markAsRead(Long messageId) {
        MessagePush message = baseMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        message.setReadTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return baseMapper.updateById(message) > 0;
    }

    @Override
    @Transactional
    public boolean batchMarkAsRead(List<Long> messageIds) {
        for (Long id : messageIds) {
            markAsRead(id);
        }
        return true;
    }

    @Override
    public List<MessagePush> getPendingMessages() {
        return baseMapper.selectList(
            new LambdaQueryWrapper<MessagePush>()
                .eq(MessagePush::getStatus, MessagePush.STATUS_PENDING)
                .orderByAsc(MessagePush::getSendTime)
        );
    }

    @Override
    @Transactional
    public boolean markAsSent(Long messageId) {
        MessagePush message = baseMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        message.setStatus(MessagePush.STATUS_SENT);
        message.setSendTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return baseMapper.updateById(message) > 0;
    }

    @Override
    @Transactional
    public boolean deleteUserMessage(Long messageId, Long userId) {
        LambdaQueryWrapper<MessagePush> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessagePush::getId, messageId)
               .eq(MessagePush::getReceiverId, userId);
        return baseMapper.delete(wrapper) > 0;
    }

    /**
     * 批量创建待办事项对应的提醒消息
     */
    @Transactional
    public void createReminderMessagesForTodos(List<TodoItem> overdueTodos) {
        for (TodoItem todo : overdueTodos) {
            MessagePush message = new MessagePush();
            message.setTitle("待办事项逾期提醒");
            message.setContent("您有一个待办事项已逾期：\n" + todo.getTitle() +
                "\n截止日期：" + todo.getDueDate() +
                "\n案件：" + (todo.getCaseName() != null ? todo.getCaseName() : "无"));
            message.setMessageType(MessagePush.TYPE_DEADLINE_REMIND);
            message.setPriority(MessagePush.PRIORITY_HIGH);
            message.setReceiverId(todo.getUserId());
            message.setReceiverName(todo.getUserName());
            message.setCaseId(todo.getCaseId());
            message.setCaseNo(todo.getCaseNo());
            message.setChannel(MessagePush.CHANNEL_SYSTEM);
            message.setStatus(MessagePush.STATUS_SENT);
            message.setSendTime(LocalDateTime.now());
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());

            baseMapper.insert(message);
        }
    }
}
