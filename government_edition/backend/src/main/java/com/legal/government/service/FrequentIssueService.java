package com.legal.government.service;

import java.util.List;
import java.util.Map;

/**
 * 多发问题汇总服务接口
 */
public interface FrequentIssueService {

    /**
     * 获取多发问题列表
     * @param deptId 部门ID（可选）
     * @param caseType 案件类型（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param issueLevel 问题等级（可选）
     * @param minOccurrence 最低发生次数
     * @param limit 返回数量限制
     * @return 多发问题列表
     */
    List<Map<String, Object>> getFrequentIssues(
            Long deptId,
            String caseType,
            String startDate,
            String endDate,
            String issueLevel,
            int minOccurrence,
            int limit
    );

    /**
     * 按部门统计多发问题
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 部门问题统计列表
     */
    List<Map<String, Object>> getIssuesByDept(String startDate, String endDate);

    /**
     * 按案件类型统计多发问题
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 案件类型问题统计列表
     */
    List<Map<String, Object>> getIssuesByCaseType(String startDate, String endDate);

    /**
     * 获取某个问题的典型案例列表
     * @param issueCode 问题编码
     * @param limit 返回数量限制
     * @return 典型案例列表
     */
    List<Map<String, Object>> getTypicalCases(String issueCode, int limit);

    /**
     * 获取多发问题趋势分析
     * @param months 统计月数
     * @return 趋势数据列表
     */
    List<Map<String, Object>> getIssueTrend(int months);

    /**
     * 获取问题等级分布
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 问题等级分布统计
     */
    List<Map<String, Object>> getIssueLevelDistribution(String startDate, String endDate);

    /**
     * 获取问题处理情况统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 问题处理情况统计
     */
    List<Map<String, Object>> getIssueStatusDistribution(String startDate, String endDate);

    /**
     * 获取多发问题汇总统计数据（综合视图）
     * @param deptId 部门ID（可选）
     * @param caseType 案件类型（可选）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 综合统计数据
     */
    Map<String, Object> getSummaryStatistics(
            Long deptId,
            String caseType,
            String startDate,
            String endDate
    );
}
