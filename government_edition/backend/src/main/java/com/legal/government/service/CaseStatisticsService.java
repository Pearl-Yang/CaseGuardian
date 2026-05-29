package com.legal.government.service;

import java.util.List;
import java.util.Map;

/**
 * 案件统计服务接口
 * 用于数据驾驶舱的案件管理维度
 */
public interface CaseStatisticsService {

    /**
     * 获取案件总数统计
     */
    Map<String, Object> getTotalCaseStats();

    /**
     * 获取案件类型分布
     */
    List<Map<String, Object>> getCaseTypeDistribution();

    /**
     * 获取各阶段案件数量
     */
    List<Map<String, Object>> getStageDistribution();

    /**
     * 获取案件办理时限统计
     */
    Map<String, Object> getProcessingTimeStats();

    /**
     * 获取超期案件列表
     */
    List<Map<String, Object>> getOverdueCases(int limit);

    /**
     * 获取人员办理案件数量
     */
    List<Map<String, Object>> getHandlerWorkload(String deptId);
}
