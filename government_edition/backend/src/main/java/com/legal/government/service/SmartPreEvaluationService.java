package com.legal.government.service;

import com.legal.government.entity.PreEvaluationTask;
import com.legal.government.entity.QualityIssue;
import java.util.List;

/**
 * 智能预评服务接口
 */
public interface SmartPreEvaluationService {

    /**
     * 启动预评任务（案件提交时自动触发）
     */
    PreEvaluationTask startEvaluation(Long caseId, String triggerType);

    /**
     * 手动触发预评
     */
    PreEvaluationTask manualEvaluate(Long caseId);

    /**
     * 停止预评任务
     */
    void stopEvaluation(Long taskId);

    /**
     * 解析案件文书
     */
    void parseDocuments(Long taskId);

    /**
     * 执行规则检查
     */
    void executeRuleCheck(Long taskId);

    /**
     * 计算质量评分
     */
    void calculateScore(Long taskId);

    /**
     * 生成评查报告
     */
    String generateReport(Long taskId);

    /**
     * 自动分流评查方式
     * 根据问题情况决定是快速评查还是重点评查
     */
    String autoClassifyEvaluationType(PreEvaluationTask task);

    /**
     * 获取任务详情
     */
    PreEvaluationTask getTaskDetail(Long taskId);

    /**
     * 查询预评任务列表
     */
    List<PreEvaluationTask> getTaskList(String status, String evaluationType);

    /**
     * 人工复核任务
     */
    void manualReview(Long taskId, Long reviewerId, String remark);
}
