package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.CrossDeptMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 跨部门消息服务实现
 */
@Service
public class CrossDeptMessageServiceImpl extends ServiceImpl<CrossDeptMessageMapper, CrossDeptMessage> 
        implements CrossDeptMessageService {
    
    @Autowired
    private CrossDeptMessageMapper messageMapper;
    
    @Autowired
    private CrossDeptMessageReceiverMapper receiverMapper;
    
    @Override
    @Transactional
    public CrossDeptMessage receiveMessage(CrossDeptMessage message) {
        // 设置接收时间和初始状态
        message.setReceiveTime(LocalDateTime.now());
        message.setStatus(CrossDeptMessage.STATUS_RECEIVED);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        
        // 生成消息编号
        if (message.getMessageNo() == null || message.getMessageNo().isEmpty()) {
            message.setMessageNo(generateMessageNo(message.getSourceOrgType()));
        }
        
        // 计算校验和
        message.setChecksum(calculateChecksum(message));
        
        // 保存消息
        messageMapper.insert(message);
        
        // 自动推送给相关人员
        autoNotifyReceivers(message);
        
        return message;
    }
    
    @Override
    public CrossDeptMessage getMessageDetail(Long messageId) {
        CrossDeptMessage message = messageMapper.selectById(messageId);
        if (message != null) {
            // 解析消息内容JSON
            parseMessageContent(message);
        }
        return message;
    }
    
    @Override
    public List<CrossDeptMessage> getMessageList(Map<String, Object> params) {
        LambdaQueryWrapper<CrossDeptMessage> wrapper = new LambdaQueryWrapper<>();
        
        // 按状态筛选
        if (params.containsKey("status") && params.get("status") != null) {
            wrapper.eq(CrossDeptMessage::getStatus, params.get("status"));
        }
        
        // 按来源单位类型筛选
        if (params.containsKey("sourceOrgType") && params.get("sourceOrgType") != null) {
            wrapper.eq(CrossDeptMessage::getSourceOrgType, params.get("sourceOrgType"));
        }
        
        // 按案件ID筛选
        if (params.containsKey("caseId") && params.get("caseId") != null) {
            wrapper.eq(CrossDeptMessage::getCaseId, params.get("caseId"));
        }
        
        // 按消息类型筛选
        if (params.containsKey("messageType") && params.get("messageType") != null) {
            wrapper.eq(CrossDeptMessage::getMessageType, params.get("messageType"));
        }
        
        // 按优先级筛选
        if (params.containsKey("priority") && params.get("priority") != null) {
            wrapper.eq(CrossDeptMessage::getPriority, params.get("priority"));
        }
        
        // 按时间范围筛选
        if (params.containsKey("startTime") && params.get("startTime") != null) {
            wrapper.ge(CrossDeptMessage::getReceiveTime, params.get("startTime"));
        }
        if (params.containsKey("endTime") && params.get("endTime") != null) {
            wrapper.le(CrossDeptMessage::getReceiveTime, params.get("endTime"));
        }
        
        wrapper.orderByDesc(CrossDeptMessage::getReceiveTime);
        
        List<CrossDeptMessage> messages = messageMapper.selectList(wrapper);
        
        // 解析消息内容
        messages.forEach(this::parseMessageContent);
        
        return messages;
    }
    
    @Override
    @Transactional
    public void confirmMessage(Long messageId, Long userId, String userName) {
        CrossDeptMessage message = messageMapper.selectById(messageId);
        if (message != null) {
            message.setStatus(CrossDeptMessage.STATUS_CONFIRMED);
            message.setConfirmTime(LocalDateTime.now());
            message.setConfirmUserId(userId);
            message.setConfirmUserName(userName);
            message.setUpdateTime(LocalDateTime.now());
            messageMapper.updateById(message);
            
            // 更新接收记录
            receiverMapper.markAsConfirmed(messageId, userId);
        }
    }
    
    @Override
    @Transactional
    public void replyMessage(Long messageId, String replyContent, Long userId, String userName) {
        CrossDeptMessage message = messageMapper.selectById(messageId);
        if (message != null) {
            message.setReplyContent(replyContent);
            message.setReplyTime(LocalDateTime.now());
            message.setReplyUserId(userId);
            message.setReplyUserName(userName);
            message.setStatus(CrossDeptMessage.STATUS_REPLIED);
            message.setUpdateTime(LocalDateTime.now());
            messageMapper.updateById(message);
        }
    }
    
    @Override
    @Transactional
    public void archiveMessage(Long messageId) {
        CrossDeptMessage message = messageMapper.selectById(messageId);
        if (message != null) {
            message.setIsArchived(1);
            message.setArchiveTime(LocalDateTime.now());
            message.setStatus(CrossDeptMessage.STATUS_ARCHIVED);
            message.setUpdateTime(LocalDateTime.now());
            messageMapper.updateById(message);
        }
    }
    
    @Override
    public int getUnreadCount(Long userId) {
        return receiverMapper.countUnreadByUserId(userId);
    }
    
    @Override
    public List<CrossDeptMessage> getPendingMessages() {
        return messageMapper.selectOverdueMessages();
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 各状态数量
        List<Map<String, Object>> statusCounts = messageMapper.countByStatus();
        stats.put("statusCounts", statusCounts);
        
        // 总消息数
        long total = messageMapper.selectCount(new LambdaQueryWrapper<CrossDeptMessage>()
                .eq(CrossDeptMessage::getDeleted, 0));
        stats.put("total", total);
        
        // 今日接收
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long todayReceive = messageMapper.selectCount(new LambdaQueryWrapper<CrossDeptMessage>()
                .eq(CrossDeptMessage::getDeleted, 0)
                .ge(CrossDeptMessage::getReceiveTime, todayStart));
        stats.put("todayReceive", todayReceive);
        
        // 待处理
        long pending = messageMapper.selectCount(new LambdaQueryWrapper<CrossDeptMessage>()
                .eq(CrossDeptMessage::getDeleted, 0)
                .in(CrossDeptMessage::getStatus, 
                    CrossDeptMessage.STATUS_PENDING, 
                    CrossDeptMessage.STATUS_RECEIVED));
        stats.put("pending", pending);
        
        return stats;
    }
    
    @Override
    public List<CrossDeptMessage> getMessagesByCaseId(Long caseId) {
        return messageMapper.selectByCaseId(caseId);
    }
    
    /**
     * 生成消息编号
     */
    private String generateMessageNo(String sourceOrgType) {
        String prefix = sourceOrgType.equals(CrossDeptMessage.SOURCE_ORG_POLICE) ? "POL" : "CRT";
        return prefix + System.currentTimeMillis();
    }
    
    /**
     * 计算消息校验和
     */
    private String calculateChecksum(CrossDeptMessage message) {
        String content = message.getMessageNo() + message.getMessageContent() + message.getReceiveTime();
        return Integer.toHexString(content.hashCode());
    }
    
    /**
     * 解析消息内容JSON
     */
    private void parseMessageContent(CrossDeptMessage message) {
        // TODO: 如果messageContent是JSON格式，解析后存储到对象中
        // 目前messageContent直接存储原始内容
    }
    
    /**
     * 自动通知接收人
     */
    private void autoNotifyReceivers(CrossDeptMessage message) {
        // TODO: 根据消息类型和案件信息，自动推送给相关承办人和案管部门
        // 1. 查询案件的承办人
        // 2. 查询案件管理部门
        // 3. 创建接收记录
        // 4. 发送系统通知
    }
}
