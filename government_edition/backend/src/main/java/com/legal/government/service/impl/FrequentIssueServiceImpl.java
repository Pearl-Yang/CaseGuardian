package com.legal.government.service.impl;

import com.legal.government.mapper.FrequentIssueMapper;
import com.legal.government.service.FrequentIssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多发问题汇总服务实现类
 */
@Service
public class FrequentIssueServiceImpl implements FrequentIssueService {

    @Autowired
    private FrequentIssueMapper frequentIssueMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<Map<String, Object>> getFrequentIssues(
            Long deptId,
            String caseType,
            String startDate,
            String endDate,
            String issueLevel,
            int minOccurrence,
            int limit) {

        // 设置默认时间范围（近90天）
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }

        // 默认最低发生次数
        if (minOccurrence <= 0) {
            minOccurrence = 2;
        }

        // 默认限制
        if (limit <= 0) {
            limit = 20;
        }

        return frequentIssueMapper.getFrequentIssues(
                deptId, caseType, startDate, endDate, issueLevel, minOccurrence, limit);
    }

    @Override
    public List<Map<String, Object>> getIssuesByDept(String startDate, String endDate) {
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }
        return frequentIssueMapper.getIssuesByDept(startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getIssuesByCaseType(String startDate, String endDate) {
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }
        return frequentIssueMapper.getIssuesByCaseType(startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getTypicalCases(String issueCode, int limit) {
        if (issueCode == null || issueCode.isEmpty()) {
            return List.of();
        }
        if (limit <= 0) {
            limit = 5;
        }
        return frequentIssueMapper.getTypicalCases(issueCode, limit);
    }

    @Override
    public List<Map<String, Object>> getIssueTrend(int months) {
        if (months <= 0) {
            months = 6;
        }
        return frequentIssueMapper.getIssueTrend(months);
    }

    @Override
    public List<Map<String, Object>> getIssueLevelDistribution(String startDate, String endDate) {
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }
        return frequentIssueMapper.getIssueLevelDistribution(startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getIssueStatusDistribution(String startDate, String endDate) {
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }
        return frequentIssueMapper.getIssueStatusDistribution(startDate, endDate);
    }

    @Override
    public Map<String, Object> getSummaryStatistics(
            Long deptId,
            String caseType,
            String startDate,
            String endDate) {

        Map<String, Object> result = new HashMap<>();

        // 设置默认时间范围
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDateTime.now().minusDays(90).format(DATE_FORMATTER);
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDateTime.now().format(DATE_FORMATTER);
        }

        // 获取多发问题TOP20
        List<Map<String, Object>> frequentIssues = getFrequentIssues(
                deptId, caseType, startDate, endDate, null, 2, 20);
        result.put("frequentIssues", frequentIssues);

        // 获取问题等级分布
        List<Map<String, Object>> levelDistribution = getIssueLevelDistribution(startDate, endDate);
        result.put("levelDistribution", levelDistribution);

        // 获取问题处理情况
        List<Map<String, Object>> statusDistribution = getIssueStatusDistribution(startDate, endDate);
        result.put("statusDistribution", statusDistribution);

        // 获取按部门统计
        List<Map<String, Object>> deptStats = getIssuesByDept(startDate, endDate);
        result.put("deptStats", deptStats);

        // 获取按案件类型统计
        List<Map<String, Object>> caseTypeStats = getIssuesByCaseType(startDate, endDate);
        result.put("caseTypeStats", caseTypeStats);

        // 获取趋势数据
        List<Map<String, Object>> trend = getIssueTrend(6);
        result.put("trend", trend);

        return result;
    }
}
