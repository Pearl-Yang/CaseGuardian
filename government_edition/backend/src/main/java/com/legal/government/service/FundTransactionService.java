package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.FundTransaction;
import com.legal.government.entity.FundMatchRecord;
import java.util.List;
import java.util.Map;

/**
 * 涉案款项服务接口
 */
public interface FundTransactionService extends IService<FundTransaction> {
    
    /**
     * 接收银行推送的款项信息
     */
    FundTransaction receiveFundTransaction(FundTransaction transaction);
    
    /**
     * 自动匹配款项
     */
    FundMatchRecord autoMatchTransaction(Long transactionId);
    
    /**
     * 手动匹配款项
     */
    void manualMatch(Long transactionId, Long caseId, Long assetId, Long userId, String userName);
    
    /**
     * 确认匹配
     */
    void confirmMatch(Long transactionId, Long userId, String userName);
    
    /**
     * 拒绝匹配
     */
    void rejectMatch(Long transactionId, String reason, Long userId, String userName);
    
    /**
     * 获取款项详情
     */
    FundTransaction getTransactionDetail(Long transactionId);
    
    /**
     * 获取款项列表
     */
    List<FundTransaction> getTransactionList(Map<String, Object> params);
    
    /**
     * 获取待确认款项列表
     */
    List<FundTransaction> getPendingConfirmList();
    
    /**
     * 获取未匹配款项列表
     */
    List<FundTransaction> getUnmatchedList();
    
    /**
     * 获取今日到账款项
     */
    List<FundTransaction> getTodayArrivals();
    
    /**
     * 获取统计数据
     */
    Map<String, Object> getStatistics();
    
    /**
     * 根据案件ID获取关联款项
     */
    List<FundTransaction> getTransactionsByCaseId(Long caseId);
    
    /**
     * 根据关键词搜索匹配案件
     */
    List<Map<String, Object>> searchCasesByKeywords(String keywords);
}
