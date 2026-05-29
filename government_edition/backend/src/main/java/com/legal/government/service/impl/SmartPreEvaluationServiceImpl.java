package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.PreEvaluationTask;
import com.legal.government.entity.QualityIssue;
import com.legal.government.entity.QualityRule;
import com.legal.government.mapper.PreEvaluationTaskMapper;
import com.legal.government.mapper.QualityIssueMapper;
import com.legal.government.mapper.QualityRuleMapper;
import com.legal.government.service.SmartPreEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 智能预评服务实现
 * 基于上海检察机关"智能预评"功能
 */
@Service
public class SmartPreEvaluationServiceImpl implements SmartPreEvaluationService {

    @Autowired
    private PreEvaluationTaskMapper preEvaluationTaskMapper;

    @Autowired
    private QualityIssueMapper qualityIssueMapper;

    @Autowired
    private QualityRuleMapper qualityRuleMapper;

    private static final String AI_MODEL_VERSION = "v1.0";

    @Override
    @Transactional
    public PreEvaluationTask startEvaluation(Long caseId, String triggerType) {
        // 创建预评任务
        PreEvaluationTask task = new PreEvaluationTask();
        task.setTaskNo(generateTaskNo());
        task.setCaseId(caseId);
        task.setStatus("pending");
        task.setTriggerType(triggerType);
        task.setAiModelVersion(AI_MODEL_VERSION);
        task.setCreateTime(LocalDateTime.now());
        
        preEvaluationTaskMapper.insert(task);
        
        // 异步执行预评（实际应该使用线程池或消息队列）
        // 这里简化为同步执行
        executeEvaluation(task.getId());
        
        return task;
    }

    @Override
    @Transactional
    public PreEvaluationTask manualEvaluate(Long caseId) {
        return startEvaluation(caseId, "manual");
    }

    @Override
    @Transactional
    public void stopEvaluation(Long taskId) {
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task != null && "running".equals(task.getStatus())) {
            task.setStatus("failed");
            task.setErrorMessage("任务被手动停止");
            task.setUpdateTime(LocalDateTime.now());
            preEvaluationTaskMapper.updateById(task);
        }
    }

    @Override
    public void parseDocuments(Long taskId) {
        // 解析案件文书
        // TODO: 实现NLP文书解析逻辑
        System.out.println("解析文书，任务ID: " + taskId);
    }

    @Override
    public void executeRuleCheck(Long taskId) {
        // 执行规则检查
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task == null) return;

        // 获取适用的规则
        List<QualityRule> rules = qualityRuleMapper.selectActiveByCaseType(task.getCaseType());
        
        int totalIssues = 0;
        int criticalIssues = 0;
        int majorIssues = 0;
        int minorIssues = 0;

        for (QualityRule rule : rules) {
            // 检查规则是否触发
            boolean triggered = checkRule(rule, task.getCaseId());
            
            if (triggered) {
                // 创建质量问题记录
                QualityIssue issue = createIssueFromRule(rule, task);
                qualityIssueMapper.insert(issue);
                
                totalIssues++;
                switch (issue.getIssueLevel()) {
                    case "critical":
                        criticalIssues++;
                        break;
                    case "major":
                        majorIssues++;
                        break;
                    default:
                        minorIssues++;
                }
            }
        }

        // 更新任务统计
        task.setTotalIssues(totalIssues);
        task.setCriticalIssues(criticalIssues);
        task.setMajorIssues(majorIssues);
        task.setMinorIssues(minorIssues);
        preEvaluationTaskMapper.updateById(task);
    }

    @Override
    public void calculateScore(Long taskId) {
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task == null) return;

        // 基于问题情况计算评分
        // 基础分100分，每发现一个问题扣分
        int baseScore = 100;
        int deduction = task.getCriticalIssues() * 10 + 
                        task.getMajorIssues() * 5 + 
                        task.getMinorIssues() * 2;
        
        int finalScore = Math.max(0, baseScore - deduction);
        
        // 计算各项评分
        BigDecimal procedureScore = calculateProcedureScore(task);
        BigDecimal documentScore = calculateDocumentScore(task);
        BigDecimal evidenceScore = calculateEvidenceScore(task);
        BigDecimal lawScore = calculateLawScore(task);
        BigDecimal efficiencyScore = calculateEfficiencyScore(task);
        
        // 综合评分（加权平均）
        BigDecimal totalScore = procedureScore.multiply(new BigDecimal("0.25"))
                .add(documentScore.multiply(new BigDecimal("0.25")))
                .add(evidenceScore.multiply(new BigDecimal("0.20")))
                .add(lawScore.multiply(new BigDecimal("0.20")))
                .add(efficiencyScore.multiply(new BigDecimal("0.10")));

        task.setTotalScore(totalScore);
        task.setProcedureScore(procedureScore);
        task.setDocumentScore(documentScore);
        task.setEvidenceScore(evidenceScore);
        task.setLawScore(lawScore);
        task.setEfficiencyScore(efficiencyScore);

        // 确定风险等级
        task.setRiskLevel(determineRiskLevel(task));

        preEvaluationTaskMapper.updateById(task);
    }

    @Override
    public String generateReport(Long taskId) {
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task == null) return null;

        // 生成评查报告
        StringBuilder report = new StringBuilder();
        report.append("# 案件评查报告\n\n");
        report.append("## 基本信息\n");
        report.append("- 任务编号：").append(task.getTaskNo()).append("\n");
        report.append("- 案件编号：").append(task.getCaseNo()).append("\n");
        report.append("- 案件名称：").append(task.getCaseName()).append("\n");
        report.append("- 评查方式：").append(task.getEvaluationType()).append("\n\n");
        
        report.append("## 评分结果\n");
        report.append("- 综合评分：").append(task.getTotalScore()).append("分\n");
        report.append("- 程序合规：").append(task.getProcedureScore()).append("分\n");
        report.append("- 文书质量：").append(task.getDocumentScore()).append("分\n");
        report.append("- 证据审查：").append(task.getEvidenceScore()).append("分\n");
        report.append("- 法律适用：").append(task.getLawScore()).append("分\n");
        report.append("- 办案效率：").append(task.getEfficiencyScore()).append("分\n\n");
        
        report.append("## 问题统计\n");
        report.append("- 严重问题：").append(task.getCriticalIssues()).append("个\n");
        report.append("- 主要问题：").append(task.getMajorIssues()).append("个\n");
        report.append("- 一般问题：").append(task.getMinorIssues()).append("个\n");
        report.append("- 风险等级：").append(task.getRiskLevel()).append("\n\n");
        
        // 添加问题详情
        List<QualityIssue> issues = qualityIssueMapper.selectByTaskId(taskId);
        if (!issues.isEmpty()) {
            report.append("## 问题详情\n");
            for (QualityIssue issue : issues) {
                report.append("### ").append(issue.getIssueCode()).append("\n");
                report.append("- 等级：").append(issue.getIssueLevel()).append("\n");
                report.append("- 类别：").append(issue.getIssueCategory()).append("\n");
                report.append("- 描述：").append(issue.getIssueDescription()).append("\n");
                report.append("- 建议：").append(issue.getSuggestion()).append("\n\n");
            }
        }

        task.setReportContent(report.toString());
        preEvaluationTaskMapper.updateById(task);
        
        return report.toString();
    }

    @Override
    public String autoClassifyEvaluationType(PreEvaluationTask task) {
        // 自动分流逻辑：
        // 1. 预评未发现问题，且不属于重点评查案件 -> 快速评查
        // 2. 发现问题但可快速处理 -> 快速评查
        // 3. 发现严重问题或复杂案件 -> 重点评查
        // 4. 需要深入分析 -> 人工复核
        
        if (task.getTotalIssues() == 0) {
            return "quick";  // 无问题，快速评查
        }
        
        if (task.getCriticalIssues() > 0) {
            return "detailed";  // 有严重问题，重点评查
        }
        
        if (task.getMajorIssues() > 3) {
            return "detailed";  // 主要问题较多，重点评查
        }
        
        if (task.getRiskLevel().equals("high")) {
            return "detailed";  // 高风险，重点评查
        }
        
        return "quick";  // 默认快速评查
    }

    @Override
    public PreEvaluationTask getTaskDetail(Long taskId) {
        return preEvaluationTaskMapper.selectById(taskId);
    }

    @Override
    public List<PreEvaluationTask> getTaskList(String status, String evaluationType) {
        LambdaQueryWrapper<PreEvaluationTask> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(PreEvaluationTask::getStatus, status);
        }
        if (evaluationType != null && !evaluationType.isEmpty()) {
            wrapper.eq(PreEvaluationTask::getEvaluationType, evaluationType);
        }
        wrapper.eq(PreEvaluationTask::getDeleted, false)
               .orderByDesc(PreEvaluationTask::getCreateTime);
        return preEvaluationTaskMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void manualReview(Long taskId, Long reviewerId, String remark) {
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task != null) {
            task.setIsNeedManualReview(false);
            task.setManualReviewRemark(remark);
            task.setReviewerId(reviewerId);
            task.setReviewTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            preEvaluationTaskMapper.updateById(task);
        }
    }

    /**
     * 执行预评
     */
    private void executeEvaluation(Long taskId) {
        PreEvaluationTask task = preEvaluationTaskMapper.selectById(taskId);
        if (task == null) return;

        try {
            // 更新状态为运行中
            task.setStatus("running");
            task.setStartTime(LocalDateTime.now());
            preEvaluationTaskMapper.updateById(task);

            // 1. 解析文书
            parseDocuments(taskId);

            // 2. 执行规则检查
            executeRuleCheck(taskId);

            // 3. 计算评分
            calculateScore(taskId);

            // 4. 自动分流
            String evalType = autoClassifyEvaluationType(task);
            task.setEvaluationType(evalType);

            // 5. 判断是否需要人工复核
            if (task.getCriticalIssues() > 0 || task.getRiskLevel().equals("high")) {
                task.setIsNeedManualReview(true);
            }

            // 6. 生成报告
            generateReport(taskId);

            // 完成
            task.setStatus("completed");
            task.setEndTime(LocalDateTime.now());
            
            // 计算耗时
            if (task.getStartTime() != null) {
                long duration = java.time.Duration.between(task.getStartTime(), task.getEndTime()).getSeconds();
                task.setDurationSeconds((int) duration);
            }
            
            preEvaluationTaskMapper.updateById(task);
            
        } catch (Exception e) {
            task.setStatus("failed");
            task.setErrorMessage(e.getMessage());
            task.setUpdateTime(LocalDateTime.now());
            preEvaluationTaskMapper.updateById(task);
        }
    }

    /**
     * 生成任务编号
     */
    private String generateTaskNo() {
        return "EVAL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + 
               "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 检查规则是否触发
     */
    private boolean checkRule(QualityRule rule, Long caseId) {
        // TODO: 实现实际规则检查逻辑
        // 这里简化为随机触发，实际应该根据规则表达式进行判断
        return Math.random() > 0.8;  // 简化处理
    }

    /**
     * 从规则创建质量问题
     */
    private QualityIssue createIssueFromRule(QualityRule rule, PreEvaluationTask task) {
        QualityIssue issue = new QualityIssue();
        issue.setTaskId(task.getId());
        issue.setCaseId(task.getCaseId());
        issue.setRuleId(rule.getId());
        issue.setIssueCode(rule.getRuleCode());
        issue.setIssueCategory(rule.getCategory());
        issue.setIssueDescription(rule.getRuleDescription());
        issue.setIssueLevel(getIssueLevelFromSeverity(rule.getSeverity()));
        issue.setSuggestion(rule.getRuleDescription());  // TODO: 改进建议生成
        issue.setLegalBasis(rule.getLegalBasis());
        issue.setRuleReference(rule.getRuleCode());
        issue.setIsAutoDetected(true);
        issue.setDetectionMethod("nlp");
        issue.setConfidenceScore(new BigDecimal("85.0"));
        issue.setStatus("pending");
        issue.setCreateTime(LocalDateTime.now());
        return issue;
    }

    /**
     * 根据严重程度获取问题等级
     */
    private String getIssueLevelFromSeverity(Integer severity) {
        if (severity >= 4) return "critical";
        if (severity >= 3) return "major";
        if (severity >= 2) return "minor";
        return "tip";
    }

    /**
     * 确定风险等级
     */
    private String determineRiskLevel(PreEvaluationTask task) {
        if (task.getCriticalIssues() > 0) return "high";
        if (task.getMajorIssues() > 3) return "high";
        if (task.getMajorIssues() > 0) return "medium";
        return "low";
    }

    /**
     * 计算程序合规评分
     */
    private BigDecimal calculateProcedureScore(PreEvaluationTask task) {
        // TODO: 实际计算逻辑
        return new BigDecimal("85.0");
    }

    /**
     * 计算文书质量评分
     */
    private BigDecimal calculateDocumentScore(PreEvaluationTask task) {
        // TODO: 实际计算逻辑
        return new BigDecimal("80.0");
    }

    /**
     * 计算证据审查评分
     */
    private BigDecimal calculateEvidenceScore(PreEvaluationTask task) {
        // TODO: 实际计算逻辑
        return new BigDecimal("82.0");
    }

    /**
     * 计算法律适用评分
     */
    private BigDecimal calculateLawScore(PreEvaluationTask task) {
        // TODO: 实际计算逻辑
        return new BigDecimal("88.0");
    }

    /**
     * 计算办案效率评分
     */
    private BigDecimal calculateEfficiencyScore(PreEvaluationTask task) {
        // TODO: 实际计算逻辑
        return new BigDecimal("90.0");
    }
}
