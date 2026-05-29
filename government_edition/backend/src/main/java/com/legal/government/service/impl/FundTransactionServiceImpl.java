package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.FundTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 涉案款项服务实现
 */
@Service
public class FundTransactionServiceImpl extends ServiceImpl<FundTransactionMapper, FundTransaction> 
        implements FundTransactionService {
    
    @Autowired
    private FundTransactionMapper fundTransactionMapper;
    
    @Autowired
    private FundMatchRecordMapper matchRecordMapper;
    
    @Autowired
    private FundMatchRuleMapper matchRuleMapper;
    
    // 匹配置信度阈值
    private static final BigDecimal HIGH_CONFIDENCE = new BigDecimal("0.80");
    private static final BigDecimal MEDIUM_CONFIDENCE = new BigDecimal("0.50");
    
    @Override
    @Transactional
    public FundTransaction receiveFundTransaction(FundTransaction transaction) {
        // 设置初始状态
        transaction.setReceiveTime(LocalDateTime.now());
        transaction.setMatchStatus(FundTransaction.MATCH_STATUS_UNMATCHED);
        transaction.setPushStatus("PENDING");
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setUpdateTime(LocalDateTime.now());
        
        // 生成交易流水号
        if (transaction.getTransactionNo() == null || transaction.getTransactionNo().isEmpty()) {
            transaction.setTransactionNo(generateTransactionNo());
        }
        
        // 保存交易记录
        fundTransactionMapper.insert(transaction);
        
        // 自动匹配
        autoMatchTransaction(transaction.getId());
        
        return transaction;
    }
    
    @Override
    @Transactional
    public FundMatchRecord autoMatchTransaction(Long transactionId) {
        FundTransaction transaction = fundTransactionMapper.selectById(transactionId);
        if (transaction == null) return null;
        
        List<FundMatchRule> rules = matchRuleMapper.selectList(
                new LambdaQueryWrapper<FundMatchRule>()
                        .eq(FundMatchRule::getIsActive, 1)
                        .orderByDesc(FundMatchRule::getPriority)
        );
        
        if (rules.isEmpty()) {
            // 没有配置规则，标记为待确认
            transaction.setMatchStatus(FundTransaction.MATCH_STATUS_PENDING_CONFIRM);
            fundTransactionMapper.updateById(transaction);
            return null;
        }
        
        // 执行匹配
        FundMatchRecord bestMatch = null;
        BigDecimal bestConfidence = BigDecimal.ZERO;
        
        for (FundMatchRule rule : rules) {
            FundMatchRecord matchResult = tryMatch(transaction, rule);
            if (matchResult != null && 
                    matchResult.getMatchConfidence().compareTo(bestConfidence) > 0) {
                bestMatch = matchResult;
                bestConfidence = matchResult.getMatchConfidence();
            }
        }
        
        if (bestMatch != null && bestConfidence.compareTo(MEDIUM_CONFIDENCE) >= 0) {
            // 保存匹配记录
            matchRecordMapper.insert(bestMatch);
            
            // 更新交易状态
            transaction.setMatchCaseId(bestMatch.getCaseId());
            transaction.setMatchCaseNo(bestMatch.getCaseNo());
            transaction.setMatchConfidence(bestConfidence);
            transaction.setMatchKeywords(bestMatch.getMatchFields());
            transaction.setMatchTime(LocalDateTime.now());
            
            if (bestConfidence.compareTo(HIGH_CONFIDENCE) >= 0) {
                transaction.setMatchStatus(FundTransaction.MATCH_STATUS_AUTO_MATCHED);
            } else {
                transaction.setMatchStatus(FundTransaction.MATCH_STATUS_PENDING_CONFIRM);
            }
            
            fundTransactionMapper.updateById(transaction);
            
            // 发送通知
            sendMatchNotification(transaction);
            
            return bestMatch;
        }
        
        // 未能自动匹配，标记为待确认
        transaction.setMatchStatus(FundTransaction.MATCH_STATUS_PENDING_CONFIRM);
        fundTransactionMapper.updateById(transaction);
        
        return null;
    }
    
    @Override
    @Transactional
    public void manualMatch(Long transactionId, Long caseId, Long assetId, Long userId, String userName) {
        FundTransaction transaction = fundTransactionMapper.selectById(transactionId);
        if (transaction == null) return;
        
        // 创建匹配记录
        FundMatchRecord record = new FundMatchRecord();
        record.setFundTransactionId(transactionId);
        record.setCaseId(caseId);
        record.setAssetId(assetId);
        record.setMatchType(FundMatchRecord.MATCH_TYPE_MANUAL);
        record.setMatchConfidence(new BigDecimal("1.00"));
        record.setStatus(FundMatchRecord.STATUS_CONFIRMED);
        record.setIsFinal(1);
        record.setConfirmTime(LocalDateTime.now());
        record.setConfirmUserId(userId);
        record.setConfirmUserName(userName);
        record.setOperatorId(userId);
        record.setOperatorName(userName);
        record.setOperateTime(LocalDateTime.now());
        record.setOperateType(FundMatchRecord.OPERATE_TYPE_MANUAL_MATCH);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        matchRecordMapper.insert(record);
        
        // 更新交易状态
        transaction.setMatchCaseId(caseId);
        transaction.setMatchStatus(FundTransaction.MATCH_STATUS_MANUAL_MATCHED);
        transaction.setMatchAssetId(assetId);
        transaction.setMatchConfidence(new BigDecimal("1.00"));
        transaction.setMatchTime(LocalDateTime.now());
        transaction.setMatchUserId(userId);
        transaction.setMatchUserName(userName);
        transaction.setUpdateTime(LocalDateTime.now());
        
        fundTransactionMapper.updateById(transaction);
        
        // 发送通知
        sendMatchNotification(transaction);
    }
    
    @Override
    @Transactional
    public void confirmMatch(Long transactionId, Long userId, String userName) {
        FundTransaction transaction = fundTransactionMapper.selectById(transactionId);
        if (transaction == null) return;
        
        transaction.setMatchStatus(FundTransaction.MATCH_STATUS_CONFIRMED);
        transaction.setConfirmTime(LocalDateTime.now());
        transaction.setConfirmUserId(userId);
        transaction.setConfirmUserName(userName);
        transaction.setUpdateTime(LocalDateTime.now());
        
        fundTransactionMapper.updateById(transaction);
        
        // 更新匹配记录状态
        FundMatchRecord record = matchRecordMapper.selectBestMatch(transactionId);
        if (record != null) {
            record.setStatus(FundMatchRecord.STATUS_CONFIRMED);
            record.setConfirmTime(LocalDateTime.now());
            record.setConfirmUserId(userId);
            record.setConfirmUserName(userName);
            record.setUpdateTime(LocalDateTime.now());
            matchRecordMapper.updateById(record);
        }
    }
    
    @Override
    @Transactional
    public void rejectMatch(Long transactionId, String reason, Long userId, String userName) {
        FundTransaction transaction = fundTransactionMapper.selectById(transactionId);
        if (transaction == null) return;
        
        // 更新交易状态
        transaction.setMatchStatus(FundTransaction.MATCH_STATUS_UNMATCHED);
        transaction.setMatchCaseId(null);
        transaction.setMatchCaseNo(null);
        transaction.setMatchConfidence(null);
        transaction.setMatchKeywords(null);
        transaction.setUpdateTime(LocalDateTime.now());
        
        fundTransactionMapper.updateById(transaction);
        
        // 创建拒绝记录
        FundMatchRecord record = new FundMatchRecord();
        record.setFundTransactionId(transactionId);
        record.setMatchType(FundMatchRecord.MATCH_TYPE_MANUAL);
        record.setMatchConfidence(BigDecimal.ZERO);
        record.setStatus(FundMatchRecord.STATUS_REJECTED);
        record.setRejectReason(reason);
        record.setOperatorId(userId);
        record.setOperatorName(userName);
        record.setOperateTime(LocalDateTime.now());
        record.setOperateType(FundMatchRecord.OPERATE_TYPE_REJECT);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        matchRecordMapper.insert(record);
    }
    
    @Override
    public FundTransaction getTransactionDetail(Long transactionId) {
        return fundTransactionMapper.selectById(transactionId);
    }
    
    @Override
    public List<FundTransaction> getTransactionList(Map<String, Object> params) {
        LambdaQueryWrapper<FundTransaction> wrapper = new LambdaQueryWrapper<>();
        
        if (params.containsKey("matchStatus") && params.get("matchStatus") != null) {
            wrapper.eq(FundTransaction::getMatchStatus, params.get("matchStatus"));
        }
        
        if (params.containsKey("caseId") && params.get("caseId") != null) {
            wrapper.eq(FundTransaction::getMatchCaseId, params.get("caseId"));
        }
        
        if (params.containsKey("bankCode") && params.get("bankCode") != null) {
            wrapper.eq(FundTransaction::getBankCode, params.get("bankCode"));
        }
        
        if (params.containsKey("startTime") && params.get("startTime") != null) {
            wrapper.ge(FundTransaction::getArrivalDate, params.get("startTime"));
        }
        
        if (params.containsKey("endTime") && params.get("endTime") != null) {
            wrapper.le(FundTransaction::getArrivalDate, params.get("endTime"));
        }
        
        wrapper.orderByDesc(FundTransaction::getArrivalDate);
        
        return fundTransactionMapper.selectList(wrapper);
    }
    
    @Override
    public List<FundTransaction> getPendingConfirmList() {
        return fundTransactionMapper.selectPendingConfirm();
    }
    
    @Override
    public List<FundTransaction> getUnmatchedList() {
        return fundTransactionMapper.selectUnmatched();
    }
    
    @Override
    public List<FundTransaction> getTodayArrivals() {
        return fundTransactionMapper.selectTodayArrivals();
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 各匹配状态统计
        List<Map<String, Object>> statusCounts = fundTransactionMapper.countByMatchStatus();
        stats.put("byMatchStatus", statusCounts);
        
        // 总交易笔数
        long total = fundTransactionMapper.selectCount(
                new LambdaQueryWrapper<FundTransaction>().eq(FundTransaction::getDeleted, 0));
        stats.put("total", total);
        
        // 今日到账笔数
        List<FundTransaction> todayArrivals = fundTransactionMapper.selectTodayArrivals();
        stats.put("todayCount", todayArrivals.size());
        
        // 今日到账金额
        BigDecimal todayAmount = todayArrivals.stream()
                .map(FundTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayAmount", todayAmount);
        
        // 待确认数量
        long pendingCount = fundTransactionMapper.selectPendingConfirm().size();
        stats.put("pendingCount", pendingCount);
        
        // 未匹配数量
        long unmatchedCount = fundTransactionMapper.selectUnmatched().size();
        stats.put("unmatchedCount", unmatchedCount);
        
        return stats;
    }
    
    @Override
    public List<FundTransaction> getTransactionsByCaseId(Long caseId) {
        return fundTransactionMapper.selectByCaseId(caseId);
    }
    
    @Override
    public List<Map<String, Object>> searchCasesByKeywords(String keywords) {
        // TODO: 根据关键词搜索案件
        // 这里应该调用案件服务来搜索案件
        // 目前返回模拟数据
        List<Map<String, Object>> results = new ArrayList<>();
        
        // 模拟搜索结果
        if (keywords != null && !keywords.isEmpty()) {
            Map<String, Object> mock = new HashMap<>();
            mock.put("caseId", 1L);
            mock.put("caseNo", "〔2026〕J15号");
            mock.put("caseName", "张三盗窃案");
            mock.put("defendantName", "张三");
            results.add(mock);
        }
        
        return results;
    }
    
    /**
     * 尝试使用规则匹配
     */
    private FundMatchRecord tryMatch(FundTransaction transaction, FundMatchRule rule) {
        String purpose = transaction.getPurpose() != null ? transaction.getPurpose() : "";
        
        switch (rule.getRuleType()) {
            case FundMatchRule.RULE_TYPE_CASE_NO:
                return matchByCaseNo(transaction, purpose, rule);
            case FundMatchRule.RULE_TYPE_PARTY_NAME:
                return matchByPartyName(transaction, purpose, rule);
            case FundMatchRule.RULE_TYPE_KEYWORD:
                return matchByKeyword(transaction, purpose, rule);
            default:
                return null;
        }
    }
    
    private FundMatchRecord matchByCaseNo(FundTransaction transaction, String text, FundMatchRule rule) {
        // 尝试从文本中提取案号
        Pattern pattern;
        if (rule.getIsRegex() == 1) {
            pattern = Pattern.compile(rule.getMatchPattern());
        } else {
            pattern = Pattern.compile(Pattern.quote(rule.getMatchPattern()));
        }
        
        java.util.regex.Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String caseNo = matcher.group();
            
            // TODO: 根据案号查询案件
            // 暂时返回模拟数据
            Map<String, Object> caseInfo = searchCasesByKeywords(caseNo).stream().findFirst().orElse(null);
            
            if (caseInfo != null) {
                FundMatchRecord record = new FundMatchRecord();
                record.setFundTransactionId(transaction.getId());
                record.setCaseId((Long) caseInfo.get("caseId"));
                record.setCaseNo((String) caseInfo.get("caseNo"));
                record.setCaseName((String) caseInfo.get("caseName"));
                record.setMatchType(FundMatchRecord.MATCH_TYPE_CASE_NO);
                record.setMatchMethod(rule.getRuleName());
                record.setMatchFields(caseNo);
                record.setMatchConfidence(rule.getWeight());
                record.setIsFinal(0);
                record.setStatus(FundMatchRecord.STATUS_PENDING);
                record.setOperatorId(0L);
                record.setOperatorName("SYSTEM");
                record.setOperateTime(LocalDateTime.now());
                record.setOperateType(FundMatchRecord.OPERATE_TYPE_AUTO_MATCH);
                record.setCreateTime(LocalDateTime.now());
                record.setUpdateTime(LocalDateTime.now());
                
                return record;
            }
        }
        
        return null;
    }
    
    private FundMatchRecord matchByPartyName(FundTransaction transaction, String text, FundMatchRule rule) {
        // TODO: 根据当事人姓名匹配
        return null;
    }
    
    private FundMatchRecord matchByKeyword(FundTransaction transaction, String text, FundMatchRule rule) {
        String pattern = rule.getMatchPattern();
        if (pattern == null || pattern.isEmpty()) {
            return null;
        }
        
        boolean matched = text.contains(pattern);
        
        if (matched) {
            FundMatchRecord record = new FundMatchRecord();
            record.setFundTransactionId(transaction.getId());
            record.setMatchType(FundMatchRecord.MATCH_TYPE_KEYWORD);
            record.setMatchMethod(rule.getRuleName());
            record.setMatchFields(pattern);
            record.setMatchConfidence(rule.getWeight());
            record.setIsFinal(0);
            record.setStatus(FundMatchRecord.STATUS_PENDING);
            record.setOperatorId(0L);
            record.setOperatorName("SYSTEM");
            record.setOperateTime(LocalDateTime.now());
            record.setOperateType(FundMatchRecord.OPERATE_TYPE_AUTO_MATCH);
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            
            return record;
        }
        
        return null;
    }
    
    /**
     * 发送匹配通知
     */
    private void sendMatchNotification(FundTransaction transaction) {
        // TODO: 发送系统通知给承办人、案管部门、财务人员
        transaction.setPushStatus("PUSHED");
        transaction.setPushTime(LocalDateTime.now());
        fundTransactionMapper.updateById(transaction);
    }
    
    /**
     * 生成交易流水号
     */
    private String generateTransactionNo() {
        return "TXN" + System.currentTimeMillis();
    }
}
