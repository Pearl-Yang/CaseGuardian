package com.legal.government.controller;

import com.legal.government.common.Result;
import com.legal.government.entity.PreEvaluationTask;
import com.legal.government.entity.QualityIssue;
import com.legal.government.entity.QualityRule;
import com.legal.government.service.QualityIssueService;
import com.legal.government.service.QualityRuleService;
import com.legal.government.service.SmartPreEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 智能预评控制器
 * 提供AI质量检查的API接口
 */
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private SmartPreEvaluationService smartPreEvaluationService;

    @Autowired
    private QualityIssueService qualityIssueService;

    @Autowired
    private QualityRuleService qualityRuleService;

    /**
     * 启动预评任务（案件提交时自动触发）
     */
    @PostMapping("/start/{caseId}")
    public Result<PreEvaluationTask> startEvaluation(@PathVariable Long caseId,
                                                     @RequestParam(required = false, defaultValue = "auto") String triggerType) {
        try {
            PreEvaluationTask task = smartPreEvaluationService.startEvaluation(caseId, triggerType);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error("启动预评失败：" + e.getMessage());
        }
    }

    /**
     * 手动触发预评
     */
    @PostMapping("/manual/{caseId}")
    public Result<PreEvaluationTask> manualEvaluate(@PathVariable Long caseId) {
        try {
            PreEvaluationTask task = smartPreEvaluationService.manualEvaluate(caseId);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error("手动预评失败：" + e.getMessage());
        }
    }

    /**
     * 停止预评任务
     */
    @PutMapping("/stop/{taskId}")
    public Result<Void> stopEvaluation(@PathVariable Long taskId) {
        try {
            smartPreEvaluationService.stopEvaluation(taskId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("停止失败：" + e.getMessage());
        }
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/task/{taskId}")
    public Result<PreEvaluationTask> getTaskDetail(@PathVariable Long taskId) {
        PreEvaluationTask task = smartPreEvaluationService.getTaskDetail(taskId);
        if (task != null) {
            return Result.success(task);
        }
        return Result.error("任务不存在");
    }

    /**
     * 获取案件的所有问题
     */
    @GetMapping("/issues/{caseId}")
    public Result<List<QualityIssue>> getIssuesByCaseId(@PathVariable Long caseId) {
        List<QualityIssue> issues = qualityIssueService.getIssuesByCaseId(caseId);
        return Result.success(issues);
    }

    /**
     * 获取任务的问题列表
     */
    @GetMapping("/task/{taskId}/issues")
    public Result<List<QualityIssue>> getIssuesByTaskId(@PathVariable Long taskId) {
        List<QualityIssue> issues = qualityIssueService.getIssuesByTaskId(taskId);
        return Result.success(issues);
    }

    /**
     * 处理问题
     */
    @PutMapping("/issue/{issueId}/process")
    public Result<Void> processIssue(@PathVariable Long issueId,
                                     @RequestParam Long handlerId) {
        try {
            qualityIssueService.processIssue(issueId, handlerId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("处理失败：" + e.getMessage());
        }
    }

    /**
     * 解决问题
     */
    @PutMapping("/issue/{issueId}/resolve")
    public Result<Void> resolveIssue(@PathVariable Long issueId,
                                     @RequestParam String remark) {
        try {
            qualityIssueService.resolveIssue(issueId, remark);
            return Result.success();
        } catch (Exception e) {
            return Result.error("解决失败：" + e.getMessage());
        }
    }

    /**
     * 忽略问题
     */
    @PutMapping("/issue/{issueId}/ignore")
    public Result<Void> ignoreIssue(@PathVariable Long issueId,
                                    @RequestParam String reason) {
        try {
            qualityIssueService.ignoreIssue(issueId, reason);
            return Result.success();
        } catch (Exception e) {
            return Result.error("忽略失败：" + e.getMessage());
        }
    }

    /**
     * 获取预评任务列表
     */
    @GetMapping("/tasks")
    public Result<List<PreEvaluationTask>> getTaskList(@RequestParam(required = false) String status,
                                                       @RequestParam(required = false) String evaluationType) {
        List<PreEvaluationTask> tasks = smartPreEvaluationService.getTaskList(status, evaluationType);
        return Result.success(tasks);
    }

    /**
     * 人工复核任务
     */
    @PostMapping("/review/{taskId}")
    public Result<Void> manualReview(@PathVariable Long taskId,
                                     @RequestParam Long reviewerId,
                                     @RequestParam String remark) {
        try {
            smartPreEvaluationService.manualReview(taskId, reviewerId, remark);
            return Result.success();
        } catch (Exception e) {
            return Result.error("复核失败：" + e.getMessage());
        }
    }

    /**
     * 获取评查报告
     */
    @GetMapping("/report/{taskId}")
    public Result<String> getReport(@PathVariable Long taskId) {
        String report = smartPreEvaluationService.generateReport(taskId);
        if (report != null) {
            return Result.success(report);
        }
        return Result.error("报告生成失败");
    }

    /**
     * 获取质量检查规则列表
     */
    @GetMapping("/rules")
    public Result<List<QualityRule>> getRules(@RequestParam(required = false) String category,
                                              @RequestParam(required = false) String target) {
        List<QualityRule> rules;
        if (category != null) {
            rules = qualityRuleService.getRulesByCategory(category);
        } else if (target != null) {
            rules = qualityRuleService.getRulesByTarget(target);
        } else {
            rules = qualityRuleService.getAllActiveRules();
        }
        return Result.success(rules);
    }

    /**
     * 获取规则统计
     */
    @GetMapping("/rules/statistics")
    public Result<List<QualityRule>> getRuleStatistics() {
        List<QualityRule> statistics = qualityRuleService.getRuleStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取待处理问题列表
     */
    @GetMapping("/pending-issues")
    public Result<List<QualityIssue>> getPendingIssues() {
        List<QualityIssue> issues = qualityIssueService.getPendingIssues();
        return Result.success(issues);
    }
}
