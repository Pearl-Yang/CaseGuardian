package com.legal.government.controller;

import com.legal.government.common.Result;
import com.legal.government.service.FrequentIssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 多发问题汇总控制器
 * 提供多发问题的查询、统计和分析接口
 */
@RestController
@RequestMapping("/api/frequent-issues")
public class FrequentIssueController {

    @Autowired
    private FrequentIssueService frequentIssueService;

    /**
     * 获取多发问题列表
     * 支持按部门、案件类型、时间段筛选
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getFrequentIssues(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String caseType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String issueLevel,
            @RequestParam(required = false, defaultValue = "2") int minOccurrence,
            @RequestParam(required = false, defaultValue = "20") int limit) {

        List<Map<String, Object>> list = frequentIssueService.getFrequentIssues(
                deptId, caseType, startDate, endDate, issueLevel, minOccurrence, limit);
        return Result.success(list);
    }

    /**
     * 获取多发问题汇总统计数据
     * 综合视图，包含多维度统计
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummaryStatistics(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String caseType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        Map<String, Object> summary = frequentIssueService.getSummaryStatistics(
                deptId, caseType, startDate, endDate);
        return Result.success(summary);
    }

    /**
     * 按部门统计多发问题
     */
    @GetMapping("/by-dept")
    public Result<List<Map<String, Object>>> getIssuesByDept(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Map<String, Object>> list = frequentIssueService.getIssuesByDept(startDate, endDate);
        return Result.success(list);
    }

    /**
     * 按案件类型统计多发问题
     */
    @GetMapping("/by-case-type")
    public Result<List<Map<String, Object>>> getIssuesByCaseType(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Map<String, Object>> list = frequentIssueService.getIssuesByCaseType(startDate, endDate);
        return Result.success(list);
    }

    /**
     * 获取某个问题的典型案例列表
     * 用于办案借鉴参考
     */
    @GetMapping("/typical-cases")
    public Result<List<Map<String, Object>>> getTypicalCases(
            @RequestParam String issueCode,
            @RequestParam(required = false, defaultValue = "5") int limit) {

        List<Map<String, Object>> list = frequentIssueService.getTypicalCases(issueCode, limit);
        return Result.success(list);
    }

    /**
     * 获取多发问题趋势分析
     * @param months 统计月数（默认6个月）
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getIssueTrend(
            @RequestParam(required = false, defaultValue = "6") int months) {

        List<Map<String, Object>> trend = frequentIssueService.getIssueTrend(months);
        return Result.success(trend);
    }

    /**
     * 获取问题等级分布
     */
    @GetMapping("/level-distribution")
    public Result<List<Map<String, Object>>> getIssueLevelDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Map<String, Object>> distribution = frequentIssueService.getIssueLevelDistribution(startDate, endDate);
        return Result.success(distribution);
    }

    /**
     * 获取问题处理情况统计
     */
    @GetMapping("/status-distribution")
    public Result<List<Map<String, Object>>> getIssueStatusDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Map<String, Object>> distribution = frequentIssueService.getIssueStatusDistribution(startDate, endDate);
        return Result.success(distribution);
    }
}
