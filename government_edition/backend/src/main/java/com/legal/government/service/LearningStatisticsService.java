package com.legal.government.service;

import java.util.List;
import java.util.Map;

/**
 * 学习统计服务接口
 * 用于数据驾驶舱的学习管理维度
 */
public interface LearningStatisticsService {

    /**
     * 获取指定日期的学习统计数据
     */
    List<Map<String, Object>> getDailyStats(String startDate, String endDate);

    /**
     * 获取用户学习统计
     */
    Map<String, Object> getUserStatistics(Long userId);

    /**
     * 获取学院/班级排名
     */
    List<Map<String, Object>> getRankingList(String level, Long deptId, int limit);

    /**
     * 获取知识覆盖面分布
     */
    Map<String, Object> getKnowledgeCoverage();

    /**
     * 获取学习趋势
     */
    Map<String, Object> getLearningTrend(int days);
}
