package com.legal.government.controller;

import com.legal.government.entity.FundTransaction;
import com.legal.government.entity.FundMatchRecord;
import com.legal.government.service.FundTransactionService;
import com.legal.government.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 涉案款项控制器
 * 提供涉案款项银行联动精准匹配的API接口
 */
@RestController
@RequestMapping("/api/fund-matching")
public class FundMatchingController {
    
    @Autowired
    private FundTransactionService fundTransactionService;
    
    /**
     * 获取款项列表
     */
    @GetMapping("/list")
    public Result<List<FundTransaction>> getTransactionList(
            @RequestParam(required = false) String matchStatus,
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String bankCode,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        Map<String, Object> params = Map.of(
                "matchStatus", matchStatus != null ? matchStatus : "",
                "caseId", caseId != null ? caseId : "",
                "bankCode", bankCode != null ? bankCode : "",
                "startTime", startTime != null ? startTime : "",
                "endTime", endTime != null ? endTime : ""
        );
        
        List<FundTransaction> transactions = fundTransactionService.getTransactionList(params);
        return Result.success(transactions);
    }
    
    /**
     * 获取款项详情
     */
    @GetMapping("/{id}")
    public Result<FundTransaction> getTransactionDetail(@PathVariable Long id) {
        FundTransaction transaction = fundTransactionService.getTransactionDetail(id);
        return Result.success(transaction);
    }
    
    /**
     * 接收银行推送的款项信息
     */
    @PostMapping("/receive")
    public Result<FundTransaction> receiveTransaction(@RequestBody FundTransaction transaction) {
        FundTransaction result = fundTransactionService.receiveFundTransaction(transaction);
        return Result.success(result);
    }
    
    /**
     * 获取待确认款项列表
     */
    @GetMapping("/pending-confirm")
    public Result<List<FundTransaction>> getPendingConfirmList() {
        List<FundTransaction> transactions = fundTransactionService.getPendingConfirmList();
        return Result.success(transactions);
    }
    
    /**
     * 获取未匹配款项列表
     */
    @GetMapping("/unmatched")
    public Result<List<FundTransaction>> getUnmatchedList() {
        List<FundTransaction> transactions = fundTransactionService.getUnmatchedList();
        return Result.success(transactions);
    }
    
    /**
     * 获取今日到账款项
     */
    @GetMapping("/today-arrivals")
    public Result<List<FundTransaction>> getTodayArrivals() {
        List<FundTransaction> transactions = fundTransactionService.getTodayArrivals();
        return Result.success(transactions);
    }
    
    /**
     * 手动匹配款项
     */
    @PostMapping("/{id}/manual-match")
    public Result<Void> manualMatch(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long caseId = ((Number) params.get("caseId")).longValue();
        Long assetId = params.containsKey("assetId") && params.get("assetId") != null 
                ? ((Number) params.get("assetId")).longValue() : null;
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        
        fundTransactionService.manualMatch(id, caseId, assetId, userId, userName);
        return Result.success();
    }
    
    /**
     * 确认匹配
     */
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmMatch(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        fundTransactionService.confirmMatch(id, userId, userName);
        return Result.success();
    }
    
    /**
     * 拒绝匹配
     */
    @PostMapping("/{id}/reject")
    public Result<Void> rejectMatch(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        fundTransactionService.rejectMatch(id, reason, userId, userName);
        return Result.success();
    }
    
    /**
     * 根据关键词搜索案件
     */
    @GetMapping("/search-cases")
    public Result<List<Map<String, Object>>> searchCases(@RequestParam String keywords) {
        List<Map<String, Object>> cases = fundTransactionService.searchCasesByKeywords(keywords);
        return Result.success(cases);
    }
    
    /**
     * 根据案件获取关联款项
     */
    @GetMapping("/case/{caseId}")
    public Result<List<FundTransaction>> getTransactionsByCase(@PathVariable Long caseId) {
        List<FundTransaction> transactions = fundTransactionService.getTransactionsByCaseId(caseId);
        return Result.success(transactions);
    }
    
    /**
     * 获取匹配记录
     */
    @GetMapping("/{id}/match-records")
    public Result<List<FundMatchRecord>> getMatchRecords(@PathVariable Long id) {
        // TODO: 从数据库查询匹配记录
        return Result.success(List.of());
    }
    
    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = fundTransactionService.getStatistics();
        return Result.success(stats);
    }
    
    /**
     * 获取银行账户配置列表
     */
    @GetMapping("/bank-accounts")
    public Result<List<Map<String, Object>>> getBankAccounts() {
        // TODO: 从数据库查询银行账户配置
        return Result.success(List.of());
    }
    
    /**
     * 获取匹配规则列表
     */
    @GetMapping("/rules")
    public Result<List<Map<String, Object>>> getMatchRules() {
        // TODO: 从数据库查询匹配规则
        return Result.success(List.of());
    }
}
