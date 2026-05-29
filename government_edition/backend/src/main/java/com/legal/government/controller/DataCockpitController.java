package com.legal.government.controller;

import com.legal.government.common.Result;
import com.legal.government.service.CaseStatisticsService;
import com.legal.government.service.LearningStatisticsService;
import com.legal.government.service.QualityStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据驾驶舱控制器
 * 提供三维度管理的统计数据接口
 */
@RestController
@RequestMapping("/api/cockpit")
public class DataCockpitController {

    @Autowired
    private LearningStatisticsService learningStatisticsService;

    @Autowired
    private CaseStatisticsService caseStatisticsService;

    @Autowired
    private QualityStatisticsService qualityStatisticsService;

    /**
     * 获取驾驶舱概览数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> result = new HashMap<>();
        
        // 学习管理概览
        Map<String, Object> learningOverview = new HashMap<>();
        learningOverview.put("totalUsers", 1256);
        learningOverview.put("activeUsers", 892);
        learningOverview.put("avgStudyTime", 2.5);
        result.put("learning", learningOverview);
        
        // 案件管理概览
        Map<String, Object> caseOverview = caseStatisticsService.getTotalCaseStats();
        result.put("case", caseOverview);
        
        // 质量管理概览
        Map<String, Object> qualityOverview = qualityStatisticsService.getQualityScoreStats();
        result.put("quality", qualityOverview);
        
        return Result.success(result);
    }

    /**
     * 获取学习管理维度数据
     */
    @GetMapping("/learning")
    public Result<Map<String, Object>> getLearningData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false, defaultValue = "college") String level,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false, defaultValue = "10") int limit) {
        
        Map<String, Object> result = new HashMap<>();
        
        // 学习趋势
        result.put("trend", learningStatisticsService.getLearningTrend(30));
        
        // 知识覆盖面
        result.put("knowledgeCoverage", learningStatisticsService.getKnowledgeCoverage());
        
        // 排名列表
        result.put("rankings", learningStatisticsService.getRankingList(level, deptId, limit));
        
        // 用户统计
        if (userId != null) {
            result.put("userStats", learningStatisticsService.getUserStatistics(userId));
        }
        
        // 每日统计
        if (startDate != null && endDate != null) {
            result.put("dailyStats", learningStatisticsService.getDailyStats(startDate, endDate));
        }
        
        return Result.success(result);
    }

    /**
     * 获取案件管理维度数据
     */
    @GetMapping("/case")
    public Result<Map<String, Object>> getCaseData(
            @RequestParam(required = false, defaultValue = "10") int limit,
            @RequestParam(required = false) String deptId) {
        
        Map<String, Object> result = new HashMap<>();
        
        // 案件类型分布
        result.put("typeDistribution", caseStatisticsService.getCaseTypeDistribution());
        
        // 阶段分布
        result.put("stageDistribution", caseStatisticsService.getStageDistribution());
        
        // 办理时限统计
        result.put("timeStats", caseStatisticsService.getProcessingTimeStats());
        
        // 超期案件
        result.put("overdueCases", caseStatisticsService.getOverdueCases(limit));
        
        // 人员工作量
        result.put("handlerWorkload", caseStatisticsService.getHandlerWorkload(deptId));
        
        return Result.success(result);
    }

    /**
     * 获取质量管理维度数据
     */
    @GetMapping("/quality")
    public Result<Map<String, Object>> getQualityData(
            @RequestParam(required = false, defaultValue = "10") int limit) {
        
        Map<String, Object> result = new HashMap<>();
        
        // 质量评分统计
        result.put("scoreStats", qualityStatisticsService.getQualityScoreStats());
        
        // 问题类别分布
        result.put("issueDistribution", qualityStatisticsService.getIssueCategoryDistribution());
        
        // 严重问题TOP10
        result.put("topIssues", qualityStatisticsService.getTopIssues());
        
        // 优秀案例推荐
        result.put("excellentCases", qualityStatisticsService.getExcellentCases(limit));
        
        // 检务督察列表
        result.put("supervisionItems", qualityStatisticsService.getSupervisionItems());
        
        // 质量趋势
        result.put("trend", qualityStatisticsService.getQualityTrend());
        
        return Result.success(result);
    }

    /**
     * 获取下钻数据
     */
    @GetMapping("/drill-down")
    public Result<Map<String, Object>> drillDown(
            @RequestParam String dimension,
            @RequestParam(required = false) Long targetId) {
        
        Map<String, Object> result = new HashMap<>();
        
        switch (dimension) {
            case "learning":
                // 学习维度下钻
                if (targetId != null) {
                    result.put("userStats", learningStatisticsService.getUserStatistics(targetId));
                }
                result.put("rankings", learningStatisticsService.getRankingList("all", null, 100));
                break;
                
            case "case":
                // 案件维度下钻
                result.put("stageDistribution", caseStatisticsService.getStageDistribution());
                result.put("overdueCases", caseStatisticsService.getOverdueCases(50));
                break;
                
            case "quality":
                // 质量维度下钻
                result.put("scoreStats", qualityStatisticsService.getQualityScoreStats());
                result.put("topIssues", qualityStatisticsService.getTopIssues());
                result.put("excellentCases", qualityStatisticsService.getExcellentCases(50));
                break;
        }
        
        return Result.success(result);
    }

    /**
     * 获取研判会商列表
     */
    @GetMapping("/meetings")
    public Result<List<Map<String, Object>>> getMeetings() {
        // TODO: 实现研判会商数据查询
        return Result.success(List.of());
    }
}
