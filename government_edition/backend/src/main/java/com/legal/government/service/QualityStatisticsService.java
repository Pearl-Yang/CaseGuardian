package com.legal.government.service;

import java.util.List;
import java.util.Map;

/**
 * 质量统计服务接口
 * 用于数据驾驶舱的质量管理维度
 */
public interface QualityStatisticsService {

    /**
     * 获取质量评分统计
     */
    Map<String, Object> getQualityScoreStats();

    /**
     * 获取质量问题类别分布
     */
    List<Map<String, Object>> getIssueCategoryDistribution();

    /**
     * 获取严重问题TOP10
     */
    List<Map<String, Object>> getTopIssues();

    /**
     * 获取优秀案例推荐
     */
    List<Map<String, Object>> getExcellentCases(int limit);

    /**
     * 获取检务督察列表
     */
    List<Map<String, Object>> getSupervisionItems();

    /**
     * 获取质量趋势（近30天）
     */
    List<Map<String, Object>> getQualityTrend();
}
