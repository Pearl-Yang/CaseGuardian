package com.legal.government.service.impl;

import com.legal.government.entity.CaseTimeNode;
import com.legal.government.mapper.CaseTimeNodeMapper;
import com.legal.government.service.CaseTimeNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件时间节点服务实现
 */
@Service
public class CaseTimeNodeServiceImpl implements CaseTimeNodeService {

    @Autowired
    private CaseTimeNodeMapper caseTimeNodeMapper;

    @Override
    @Transactional
    public void createTimeNodesForCase(Long caseId, String caseType) {
        // 根据案件类型创建标准时间节点
        List<CaseTimeNode> nodes = createDefaultNodesByType(caseId, caseType);
        for (CaseTimeNode node : nodes) {
            caseTimeNodeMapper.insert(node);
        }
    }

    @Override
    @Transactional
    public void completeNode(Long nodeId) {
        CaseTimeNode node = caseTimeNodeMapper.selectById(nodeId);
        if (node != null) {
            node.setIsCompleted(true);
            node.setActualTime(LocalDateTime.now());
            caseTimeNodeMapper.updateById(node);
        }
    }

    @Override
    public List<CaseTimeNode> getTimeNodesByCaseId(Long caseId) {
        return caseTimeNodeMapper.selectByCaseId(caseId);
    }

    @Override
    public List<CaseTimeNode> getUpcomingDeadline(LocalDateTime withinDays) {
        LocalDateTime deadline = LocalDateTime.now().plusDays(withinDays.getDayOfMonth());
        return caseTimeNodeMapper.selectUpcomingDeadline(deadline);
    }

    @Override
    public List<CaseTimeNode> getOverdueNodes() {
        return caseTimeNodeMapper.selectOverdueNodes();
    }

    @Override
    public void sendDeadlineReminders() {
        // 查询即将超期的节点（1天内）
        List<CaseTimeNode> upcomingNodes = getUpcomingDeadline(LocalDateTime.now().plusDays(1));
        
        for (CaseTimeNode node : upcomingNodes) {
            if (!node.getIsWarning()) {
                node.setIsWarning(true);
                node.setWarningTime(LocalDateTime.now());
                node.setReminderCount(node.getReminderCount() + 1);
                caseTimeNodeMapper.updateById(node);
                
                // TODO: 发送提醒通知
                sendNotification(node);
            }
        }
        
        // 处理已超期节点
        List<CaseTimeNode> overdueNodes = getOverdueNodes();
        for (CaseTimeNode node : overdueNodes) {
            if (!node.getIsWarning()) {
                node.setIsWarning(true);
                node.setWarningTime(LocalDateTime.now());
                caseTimeNodeMapper.updateById(node);
                
                // TODO: 发送超期警告
                sendUrgentNotification(node);
            }
        }
    }

    @Override
    @Transactional
    public void updateActualTime(Long nodeId, LocalDateTime actualTime) {
        CaseTimeNode node = caseTimeNodeMapper.selectById(nodeId);
        if (node != null) {
            node.setActualTime(actualTime);
            node.setIsCompleted(true);
            caseTimeNodeMapper.updateById(node);
        }
    }

    /**
     * 发送通知
     */
    private void sendNotification(CaseTimeNode node) {
        // TODO: 实现通知发送逻辑
        System.out.println("发送提醒通知：节点 - " + node.getNodeName() + 
                          "，案件ID - " + node.getCaseId() + 
                          "，计划时间 - " + node.getScheduledTime());
    }

    /**
     * 发送紧急通知
     */
    private void sendUrgentNotification(CaseTimeNode node) {
        // TODO: 实现紧急通知发送逻辑
        System.out.println("发送紧急警告：节点 - " + node.getNodeName() + 
                          "，案件ID - " + node.getCaseId() + 
                          "，已超期 - " + node.getScheduledTime());
    }

    /**
     * 根据案件类型创建默认时间节点
     */
    private List<CaseTimeNode> createDefaultNodesByType(Long caseId, String caseType) {
        LocalDateTime now = LocalDateTime.now();
        
        // 通用时间节点配置
        return List.of(
            createNode(caseId, null, "deadline", "立案审查期限", now.plusDays(7)),
            createNode(caseId, null, "deadline", "送达答辩状期限", now.plusDays(22)),
            createNode(caseId, null, "event", "庭前会议", now.plusDays(30)),
            createNode(caseId, null, "deadline", "开庭传票送达", now.plusDays(40)),
            createNode(caseId, null, "milestone", "开庭审理", now.plusDays(45)),
            createNode(caseId, null, "milestone", "宣判", now.plusDays(60)),
            createNode(caseId, null, "deadline", "判决书送达", now.plusDays(70)),
            createNode(caseId, null, "deadline", "上诉期限", now.plusDays(85)),
            createNode(caseId, null, "milestone", "结案归档", now.plusDays(95))
        );
    }

    /**
     * 创建时间节点
     */
    private CaseTimeNode createNode(Long caseId, Long stageId, String nodeType, 
                                    String nodeName, LocalDateTime scheduledTime) {
        CaseTimeNode node = new CaseTimeNode();
        node.setCaseId(caseId);
        node.setStageId(stageId);
        node.setNodeType(nodeType);
        node.setNodeName(nodeName);
        node.setScheduledTime(scheduledTime);
        node.setIsCompleted(false);
        node.setIsWarning(false);
        node.setReminderCount(0);
        node.setCreateTime(LocalDateTime.now());
        return node;
    }
}
