package com.legal.government.service;

import com.legal.government.entity.CaseTimeNode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件时间节点服务接口
 */
public interface CaseTimeNodeService {

    /**
     * 创建案件时间节点（根据案件类型自动生成）
     */
    void createTimeNodesForCase(Long caseId, String caseType);

    /**
     * 标记节点完成
     */
    void completeNode(Long nodeId);

    /**
     * 根据案件ID查询所有时间节点
     */
    List<CaseTimeNode> getTimeNodesByCaseId(Long caseId);

    /**
     * 查询即将超期的节点（3天内）
     */
    List<CaseTimeNode> getUpcomingDeadline(LocalDateTime withinDays);

    /**
     * 查询已超期节点
     */
    List<CaseTimeNode> getOverdueNodes();

    /**
     * 发送超期提醒
     */
    void sendDeadlineReminders();

    /**
     * 更新节点实际时间
     */
    void updateActualTime(Long nodeId, LocalDateTime actualTime);
}
