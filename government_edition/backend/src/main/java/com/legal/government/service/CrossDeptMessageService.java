package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CrossDeptMessage;
import java.util.List;
import java.util.Map;

/**
 * 跨部门消息服务接口
 */
public interface CrossDeptMessageService extends IService<CrossDeptMessage> {
    
    /**
     * 接收来自公安/法院的消息
     */
    CrossDeptMessage receiveMessage(CrossDeptMessage message);
    
    /**
     * 获取消息详情
     */
    CrossDeptMessage getMessageDetail(Long messageId);
    
    /**
     * 获取消息列表
     */
    List<CrossDeptMessage> getMessageList(Map<String, Object> params);
    
    /**
     * 确认消息收到
     */
    void confirmMessage(Long messageId, Long userId, String userName);
    
    /**
     * 回复消息
     */
    void replyMessage(Long messageId, String replyContent, Long userId, String userName);
    
    /**
     * 归档消息
     */
    void archiveMessage(Long messageId);
    
    /**
     * 获取未读消息数量
     */
    int getUnreadCount(Long userId);
    
    /**
     * 获取待处理消息（超期提醒）
     */
    List<CrossDeptMessage> getPendingMessages();
    
    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics();
    
    /**
     * 根据案件获取消息
     */
    List<CrossDeptMessage> getMessagesByCaseId(Long caseId);
}
