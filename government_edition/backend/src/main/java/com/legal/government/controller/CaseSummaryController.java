package com.legal.government.controller;

import com.legal.government.entity.CaseSummary;
import com.legal.government.service.CaseSummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 案件AI智能总结评价控制器
 * 提供案件结案时的AI评价接口
 */
@RestController
@RequestMapping("/api/case-summary")
@CrossOrigin
public class CaseSummaryController {

    @Resource
    private CaseSummaryService caseSummaryService;

    /**
     * 生成案件AI总结评价
     * POST /api/case-summary/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateCaseSummary(
            @RequestParam Long caseId,
            @RequestParam Long handlerId) {

        try {
            CaseSummary summary = caseSummaryService.generateCaseSummary(caseId, handlerId);

            Map<String, Object> result = new java.util.HashMap<>();
            result.put("success", true);
            result.put("data", summary);
            result.put("message", "案件AI总结评价生成成功");

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new java.util.HashMap<>();
            error.put("success", false);
            error.put("message", "生成总结失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 异步生成案件总结
     * POST /api/case-summary/generate-async
     */
    @PostMapping("/generate-async")
    public ResponseEntity<Map<String, Object>> generateCaseSummaryAsync(
            @RequestParam Long caseId,
            @RequestParam Long handlerId) {

        String taskId = caseSummaryService.generateCaseSummaryAsync(caseId, handlerId);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("taskId", taskId);
        result.put("message", "案件总结评价生成任务已提交，请稍后查询结果");

        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件总结评价
     * GET /api/case-summary/{caseId}
     */
    @GetMapping("/{caseId}")
    public ResponseEntity<Map<String, Object>> getCaseSummary(@PathVariable Long caseId) {
        CaseSummary summary = caseSummaryService.getByCaseId(caseId);

        Map<String, Object> result = new java.util.HashMap<>();
        if (summary != null) {
            result.put("success", true);
            result.put("data", summary);
        } else {
            result.put("success", false);
            result.put("message", "该案件暂无总结评价");
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 批量生成案件总结
     * POST /api/case-summary/batch-generate
     */
    @PostMapping("/batch-generate")
    public ResponseEntity<Map<String, Object>> batchGenerateSummary(
            @RequestBody Map<String, Object> request) {

        @SuppressWarnings("unchecked")
        List<Long> caseIdList = (List<Long>) request.get("caseIdList");
        Long handlerId = Long.valueOf(request.get("handlerId").toString());

        Map<String, Object> result = caseSummaryService.batchGenerateSummary(caseIdList, handlerId);
        result.put("success", true);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取办理效率统计
     * GET /api/case-summary/efficiency-statistics
     */
    @GetMapping("/efficiency-statistics")
    public ResponseEntity<Map<String, Object>> getEfficiencyStatistics(
            @RequestParam(required = false) String caseType) {

        Map<String, Object> stats = caseSummaryService.getEfficiencyStatistics(caseType);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("data", stats);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取质量排行榜
     * GET /api/case-summary/leaderboard
     */
    @GetMapping("/leaderboard")
    public ResponseEntity<Map<String, Object>> getQualityLeaderboard(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(defaultValue = "10") Integer limit) {

        Map<String, Object> leaderboard = caseSummaryService.getQualityLeaderboard(period, limit);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("data", leaderboard);

        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件总结历史
     * GET /api/case-summary/history
     */
    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getHistory(
            @RequestParam Long caseId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {

        List<CaseSummary> history = caseSummaryService.lambdaQuery()
                .eq(CaseSummary::getCaseId, caseId)
                .orderByDesc(CaseSummary::getCreateTime)
                .last("LIMIT " + limit)
                .list();

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("total", history.size());
        result.put("data", history);

        return ResponseEntity.ok(result);
    }

    /**
     * 删除案件总结
     * DELETE /api/case-summary/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSummary(@PathVariable Long id) {
        boolean removed = caseSummaryService.removeById(id);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", removed);
        result.put("message", removed ? "删除成功" : "删除失败");

        return ResponseEntity.ok(result);
    }
}
