package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.AssessmentSummary;
import com.legal.government.service.AssessmentSummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考核汇总控制器
 */
@RestController
@RequestMapping("/summary")
@CrossOrigin
public class SummaryController {
    
    @Resource
    private AssessmentSummaryService summaryService;
    
    /**
     * 生成/更新考核汇总
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssessmentSummary> generateSummary(
            @RequestParam Long handlerId,
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter,
            @RequestParam(required = false) Integer month) {
        
        AssessmentSummary summary = summaryService.generateSummary(
            handlerId, assessmentType, year, quarter, month);
        
        return ResponseEntity.ok(summary);
    }
    
    /**
     * 批量生成汇总
     */
    @PostMapping("/generate-batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AssessmentSummary>> batchGenerate(
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter) {
        
        List<AssessmentSummary> summaries = summaryService.batchGenerateSummaries(
            assessmentType, year, quarter);
        
        return ResponseEntity.ok(summaries);
    }
    
    /**
     * 查询承办人考核汇总
     */
    @GetMapping("/handler/{handlerId}")
    @PreAuthorize("hasAnyRole('DEPT_HEAD','ADMIN','SUPERVISOR','CASE_HANDLER')")
    public ResponseEntity<List<AssessmentSummary>> getHandlerSummaries(
            @PathVariable Long handlerId,
            @RequestParam String assessmentType,
            @RequestParam Integer year) {
        
        List<AssessmentSummary> summaries = summaryService.getByHandlerAndPeriod(
            handlerId, assessmentType, year, null);
        
        return ResponseEntity.ok(summaries);
    }
    
    /**
     * 查询部门排名
     */
    @GetMapping("/department/{departmentId}/ranking")
    @PreAuthorize("hasRole('DEPT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<List<AssessmentSummary>> getDepartmentRanking(
            @PathVariable Long departmentId,
            @RequestParam String assessmentType,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer quarter) {
        
        List<AssessmentSummary> rankings = summaryService.getDepartmentRanking(
            departmentId, assessmentType, year, quarter);
        
        return ResponseEntity.ok(rankings);
    }
    
    /**
     * 获取考核趋势分析
     */
    @GetMapping("/trend/{handlerId}")
    @PreAuthorize("hasRole('DEPT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getTrendAnalysis(
            @PathVariable Long handlerId,
            @RequestParam Integer startYear,
            @RequestParam Integer endYear) {
        
        List<Map<String, Object>> trends = summaryService.getTrendAnalysis(
            handlerId, startYear, endYear);
        
        return ResponseEntity.ok(trends);
    }
    
    /**
     * 对比分析两个承办人
     */
    @GetMapping("/compare")
    @PreAuthorize("hasRole('DEPT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> compare(
            @RequestParam Long handlerId1,
            @RequestParam Long handlerId2,
            @RequestParam String assessmentType,
            @RequestParam Integer year) {
        
        Map<String, Object> comparison = summaryService.compareAssessments(
            handlerId1, handlerId2, assessmentType, year);
        
        return ResponseEntity.ok(comparison);
    }
    
    /**
     * 导出汇总报表
     */
    @GetMapping("/{summaryId}/export")
    @PreAuthorize("hasRole('DEPT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<String> exportReport(@PathVariable Long summaryId) {
        String report = summaryService.exportSummaryReport(summaryId);
        return ResponseEntity.ok(report);
    }
    
    /**
     * 刷新历史汇总数据
     */
    @PostMapping("/refresh/{year}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> refreshSummaries(@PathVariable Integer year) {
        summaryService.refreshHistoricalSummaries(year);
        return ResponseEntity.ok(true);
    }
    
    /**
     * 获取承办人最新考核汇总
     */
    @GetMapping("/handler/{handlerId}/latest")
    @PreAuthorize("hasAnyRole('DEPT_HEAD','ADMIN','SUPERVISOR','CASE_HANDLER')")
    public ResponseEntity<AssessmentSummary> getLatestSummary(
            @PathVariable Long handlerId,
            @RequestParam String assessmentType) {
        
        AssessmentSummary summary = summaryService.selectLatestSummary(handlerId, assessmentType);
        return ResponseEntity.ok(summary);
    }
}
