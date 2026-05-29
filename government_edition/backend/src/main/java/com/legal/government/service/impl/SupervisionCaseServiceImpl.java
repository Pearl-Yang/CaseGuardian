package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.SupervisionCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 协同监督案件服务实现
 */
@Service
public class SupervisionCaseServiceImpl extends ServiceImpl<SupervisionCaseMapper, SupervisionCase> 
        implements SupervisionCaseService {
    
    @Autowired
    private SupervisionCaseMapper supervisionCaseMapper;
    
    @Autowired
    private SupervisionStageNodeMapper stageNodeMapper;
    
    // 预警阈值（天）
    private static final int RED_WARNING_DAYS = 3;      // 红色预警：3天内超期
    private static final int ORANGE_WARNING_DAYS = 7;   // 橙色预警：7天内超期
    private static final int YELLOW_WARNING_DAYS = 14;   // 黄色预警：14天内超期
    
    @Override
    @Transactional
    public SupervisionCase createSupervisionCase(SupervisionCase supervisionCase) {
        supervisionCase.setCreateTime(LocalDateTime.now());
        supervisionCase.setUpdateTime(LocalDateTime.now());
        supervisionCase.setWarningLevel(SupervisionCase.WARNING_GREEN);
        supervisionCase.setOverallStatus(SupervisionCase.STATUS_NORMAL);
        
        // 初始化进度
        if (supervisionCase.getPoliceProgress() == null) {
            supervisionCase.setPoliceProgress(0);
        }
        if (supervisionCase.getProsecutionProgress() == null) {
            supervisionCase.setProsecutionProgress(0);
        }
        if (supervisionCase.getCourtProgress() == null) {
            supervisionCase.setCourtProgress(0);
        }
        
        supervisionCaseMapper.insert(supervisionCase);
        
        // 创建阶段节点
        createStageNodes(supervisionCase);
        
        return supervisionCase;
    }
    
    @Override
    @Transactional
    public void updateSupervisionCase(SupervisionCase supervisionCase) {
        supervisionCase.setUpdateTime(LocalDateTime.now());
        supervisionCaseMapper.updateById(supervisionCase);
        
        // 重新计算预警状态
        calculateWarningForCase(supervisionCase.getId());
    }
    
    @Override
    public SupervisionCase getSupervisionCaseDetail(Long id) {
        SupervisionCase supervisionCase = supervisionCaseMapper.selectById(id);
        if (supervisionCase != null) {
            // 获取阶段节点
            List<SupervisionStageNode> nodes = stageNodeMapper.selectBySupervisionCaseId(id);
            supervisionCase.setStageNodes(nodes);
        }
        return supervisionCase;
    }
    
    @Override
    public List<SupervisionCase> getSupervisionCaseList(Map<String, Object> params) {
        LambdaQueryWrapper<SupervisionCase> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("handlerId") && params.get("handlerId") != null) {
            wrapper.eq(SupervisionCase::getHandlerId, params.get("handlerId"));
        }
        
        if (params.containsKey("deptId") && params.get("deptId") != null) {
            wrapper.eq(SupervisionCase::getDeptId, params.get("deptId"));
        }
        
        if (params.containsKey("warningLevel") && params.get("warningLevel") != null) {
            wrapper.eq(SupervisionCase::getWarningLevel, params.get("warningLevel"));
        }
        
        if (params.containsKey("overallStatus") && params.get("overallStatus") != null) {
            wrapper.eq(SupervisionCase::getOverallStatus, params.get("overallStatus"));
        }
        
        if (params.containsKey("caseType") && params.get("caseType") != null) {
            wrapper.eq(SupervisionCase::getCaseType, params.get("caseType"));
        }
        
        wrapper.orderByAsc(SupervisionCase::getWarningLevel)
               .orderByDesc(SupervisionCase::getUpdateTime);
        
        return supervisionCaseMapper.selectList(wrapper);
    }
    
    @Override
    public List<SupervisionCase> getWarningCases() {
        return supervisionCaseMapper.selectWarningCases();
    }
    
    @Override
    public List<SupervisionCase> getExpiringCases(int daysAhead) {
        LocalDate deadline = LocalDate.now().plusDays(daysAhead);
        return supervisionCaseMapper.selectExpiringCases(deadline);
    }
    
    @Override
    @Transactional
    public void calculateWarningLevels() {
        List<SupervisionCase> allCases = supervisionCaseMapper.selectList(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .ne(SupervisionCase::getOverallStatus, SupervisionCase.STATUS_OVERDUE)
        );
        
        for (SupervisionCase supervisionCase : allCases) {
            calculateWarningForCase(supervisionCase.getId());
        }
    }
    
    @Override
    @Transactional
    public void startSupervision(Long caseId, String note) {
        SupervisionCase supervisionCase = supervisionCaseMapper.selectById(caseId);
        if (supervisionCase != null) {
            supervisionCase.setIsSupervised(1);
            supervisionCase.setSupervisionStartTime(LocalDateTime.now());
            supervisionCase.setSupervisionNote(note);
            supervisionCase.setSupervisionLevel("URGENT");
            supervisionCase.setUpdateTime(LocalDateTime.now());
            supervisionCaseMapper.updateById(supervisionCase);
        }
    }
    
    @Override
    @Transactional
    public void endSupervision(Long caseId, String note) {
        SupervisionCase supervisionCase = supervisionCaseMapper.selectById(caseId);
        if (supervisionCase != null) {
            supervisionCase.setIsSupervised(0);
            supervisionCase.setSupervisionEndTime(LocalDateTime.now());
            if (note != null && !note.isEmpty()) {
                supervisionCase.setSupervisionNote(
                        (supervisionCase.getSupervisionNote() != null ? 
                                supervisionCase.getSupervisionNote() + "; " : "") + note);
            }
            supervisionCase.setSupervisionLevel("NORMAL");
            supervisionCase.setUpdateTime(LocalDateTime.now());
            supervisionCaseMapper.updateById(supervisionCase);
        }
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 按预警级别统计
        List<Map<String, Object>> byWarningLevel = supervisionCaseMapper.countByWarningLevel();
        stats.put("byWarningLevel", byWarningLevel);
        
        // 按整体状态统计
        List<Map<String, Object>> byOverallStatus = supervisionCaseMapper.countByOverallStatus();
        stats.put("byOverallStatus", byOverallStatus);
        
        // 总案件数
        long total = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>().eq(SupervisionCase::getDeleted, 0));
        stats.put("total", total);
        
        // 红色预警数量
        long redCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_RED));
        stats.put("redCount", redCount);
        
        // 橙色预警数量
        long orangeCount = supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getWarningLevel, SupervisionCase.WARNING_ORANGE));
        stats.put("orangeCount", orangeCount);
        
        // 7天内即将超期数量
        long expiringCount = supervisionCaseMapper.selectExpiringCases(LocalDate.now().plusDays(7)).size();
        stats.put("expiringCount", expiringCount);
        
        // 各阶段统计
        stats.put("policeCount", supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getPoliceStatus, SupervisionCase.STAGE_STATUS_PROCESSING)));
        
        stats.put("prosecutionCount", supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getProsecutionStatus, SupervisionCase.STAGE_STATUS_PROCESSING)));
        
        stats.put("courtCount", supervisionCaseMapper.selectCount(
                new LambdaQueryWrapper<SupervisionCase>()
                        .eq(SupervisionCase::getDeleted, 0)
                        .eq(SupervisionCase::getCourtStatus, SupervisionCase.STAGE_STATUS_PROCESSING)));
        
        return stats;
    }
    
    @Override
    public SupervisionCase getOrCreateByCaseNo(String caseNo, Long caseId, String caseName) {
        SupervisionCase existing = supervisionCaseMapper.selectByCaseNo(caseNo);
        if (existing != null) {
            return existing;
        }
        
        // 创建新的监督案件
        SupervisionCase newCase = new SupervisionCase();
        newCase.setCaseNo(caseNo);
        newCase.setCaseId(caseId);
        newCase.setCaseName(caseName);
        newCase.setPoliceStatus(SupervisionCase.STAGE_STATUS_PENDING);
        newCase.setProsecutionStatus(SupervisionCase.STAGE_STATUS_PENDING);
        newCase.setCourtStatus(SupervisionCase.STAGE_STATUS_PENDING);
        
        return createSupervisionCase(newCase);
    }
    
    /**
     * 创建阶段节点
     */
    private void createStageNodes(SupervisionCase supervisionCase) {
        List<SupervisionStageNode> nodes = new ArrayList<>();
        
        // 公安阶段节点
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_POLICE, 
                "立案", "milestone", supervisionCase.getPoliceFilingDate(), null, true, true));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_POLICE, 
                "侦查羁押期限", "deadline", null, supervisionCase.getPoliceInvestigationEndDate(), false, true));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_POLICE, 
                "补充侦查期限", "deadline", null, supervisionCase.getPoliceSupplementaryDate(), false, false));
        
        // 检察院阶段节点
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_PROSECUTION, 
                "批准逮捕", "milestone", supervisionCase.getProsecutionArrestDate(), null, true, false));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_PROSECUTION, 
                "审查起诉", "milestone", supervisionCase.getProsecutionProsecutionDate(), null, true, true));
        
        // 法院阶段节点
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_TRIAL, 
                "立案", "milestone", null, null, true, false));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_TRIAL, 
                "开庭", "milestone", null, supervisionCase.getCourtTrialDate(), true, true));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_TRIAL, 
                "审理期限", "deadline", null, supervisionCase.getCourtTrialDeadline(), false, true));
        nodes.add(createNode(supervisionCase.getId(), SupervisionStageNode.STAGE_TYPE_TRIAL, 
                "判决", "milestone", null, supervisionCase.getCourtJudgmentDate(), true, false));
        
        for (SupervisionStageNode node : nodes) {
            stageNodeMapper.insert(node);
        }
    }
    
    private SupervisionStageNode createNode(Long supervisionCaseId, String stageType, String stageName,
            String nodeType, LocalDate startDate, LocalDate endDate, 
            boolean isMilestone, boolean isCritical) {
        SupervisionStageNode node = new SupervisionStageNode();
        node.setSupervisionCaseId(supervisionCaseId);
        node.setStageType(stageType);
        node.setStageName(stageName);
        node.setNodeType(nodeType);
        node.setNodeName(stageName);
        node.setScheduledStartDate(startDate);
        node.setScheduledEndDate(endDate);
        node.setIsMilestone(isMilestone ? 1 : 0);
        node.setIsCritical(isCritical ? 1 : 0);
        node.setStatus(SupervisionStageNode.STATUS_PENDING);
        node.setWarningLevel(SupervisionStageNode.WARNING_GREEN);
        
        // 计算已用天数和剩余天数
        if (endDate != null) {
            long daysBetween = ChronoUnit.DAYS.between(LocalDate.now(), endDate);
            node.setRemainingDays((int) daysBetween);
        }
        
        return node;
    }
    
    /**
     * 计算单个案件的预警状态
     */
    private void calculateWarningForCase(Long caseId) {
        SupervisionCase supervisionCase = supervisionCaseMapper.selectById(caseId);
        if (supervisionCase == null) return;
        
        List<SupervisionStageNode> nodes = stageNodeMapper.selectBySupervisionCaseId(caseId);
        
        String highestWarning = SupervisionCase.WARNING_GREEN;
        List<String> warningReasons = new ArrayList<>();
        
        for (SupervisionStageNode node : nodes) {
            if (node.getStatus().equals(SupervisionStageNode.STATUS_COMPLETED)) {
                continue;
            }
            
            String nodeWarning = calculateNodeWarning(node);
            if (compareWarning(nodeWarning, highestWarning) > 0) {
                highestWarning = nodeWarning;
            }
            
            if (!nodeWarning.equals(SupervisionStageNode.WARNING_GREEN)) {
                warningReasons.add(node.getNodeName() + ": " + getWarningReason(nodeWarning));
            }
        }
        
        // 更新预警状态
        supervisionCase.setWarningLevel(highestWarning);
        supervisionCase.setWarningReasons(warningReasons.isEmpty() ? null : String.join("; ", warningReasons));
        supervisionCase.setLastWarningTime(LocalDateTime.now());
        
        // 设置整体状态
        if (highestWarning.equals(SupervisionCase.WARNING_RED)) {
            supervisionCase.setOverallStatus(SupervisionCase.STATUS_OVERDUE);
        } else if (highestWarning.equals(SupervisionCase.WARNING_ORANGE)) {
            supervisionCase.setOverallStatus(SupervisionCase.STATUS_WARNING);
        } else if (highestWarning.equals(SupervisionCase.WARNING_YELLOW)) {
            supervisionCase.setOverallStatus(SupervisionCase.STATUS_ATTENTION);
        } else {
            supervisionCase.setOverallStatus(SupervisionCase.STATUS_NORMAL);
        }
        
        supervisionCase.setUpdateTime(LocalDateTime.now());
        supervisionCaseMapper.updateById(supervisionCase);
        
        // 更新节点预警状态
        for (SupervisionStageNode node : nodes) {
            node.setWarningLevel(calculateNodeWarning(node));
            node.setUpdateTime(LocalDateTime.now());
            stageNodeMapper.updateById(node);
        }
    }
    
    private String calculateNodeWarning(SupervisionStageNode node) {
        if (node.getScheduledEndDate() == null) {
            return SupervisionStageNode.WARNING_GREEN;
        }
        
        long remainingDays = ChronoUnit.DAYS.between(LocalDate.now(), node.getScheduledEndDate());
        node.setRemainingDays((int) remainingDays);
        
        if (remainingDays < 0) {
            return SupervisionStageNode.WARNING_RED;
        } else if (remainingDays <= RED_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_RED;
        } else if (remainingDays <= ORANGE_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_ORANGE;
        } else if (remainingDays <= YELLOW_WARNING_DAYS) {
            return SupervisionStageNode.WARNING_YELLOW;
        }
        
        return SupervisionStageNode.WARNING_GREEN;
    }
    
    private String getWarningReason(String warningLevel) {
        switch (warningLevel) {
            case SupervisionStageNode.WARNING_RED:
                return "即将超期";
            case SupervisionStageNode.WARNING_ORANGE:
                return "剩余时间不足7天";
            case SupervisionStageNode.WARNING_YELLOW:
                return "剩余时间不足14天";
            default:
                return "";
        }
    }
    
    private int compareWarning(String w1, String w2) {
        String[] levels = {SupervisionCase.WARNING_GREEN, SupervisionCase.WARNING_YELLOW, 
                SupervisionCase.WARNING_ORANGE, SupervisionCase.WARNING_RED};
        return Integer.compare(
                Arrays.asList(levels).indexOf(w1),
                Arrays.asList(levels).indexOf(w2));
    }
    
    // Getter for stage nodes (for JSON serialization)
    private List<SupervisionStageNode> stageNodes;
    
    public List<SupervisionStageNode> getStageNodes() {
        return stageNodes;
    }
    
    public void setStageNodes(List<SupervisionStageNode> stageNodes) {
        this.stageNodes = stageNodes;
    }
}
