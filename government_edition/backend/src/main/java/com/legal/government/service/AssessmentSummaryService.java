package com.legal.government.service;

import com.legal.government.entity.AssessmentSummary;

import java.util.List;
import java.util.Map;

/**
 * 考核汇总服务接口
 */
public interface AssessmentSummaryService {
    
    /**
     * 生��/更新考核汇总
     */
    AssessmentSummary generateSummary(Long handlerId, String assessmentType, 
                                       Integer year, Integer quarter, Integer month);
    
    /**
     * 批量生成汇总
     */
    List<AssessmentSummary> batchGenerateSummaries(String assessmentType, 
                                                    Integer year, Integer quarter);
    
    /**
     * 查询承办人汇总
     */
    List<AssessmentSummary> getByHandlerAndPeriod(Long handlerId, String assessmentType,
                                                   Integer year, Integer quarter);
    
    /**
     * 查询部门汇总排名
     */
    List<AssessmentSummary> getDepartmentRanking(Long departmentId, String assessmentType,
                                                 Integer year, Integer quarter);
    
    /**
     * 更新历史汇总
     */
    void refreshHistoricalSummaries(Integer year);
    
    /**
     * 获取考核趋势
     */
    List<Map<String, Object>> getTrendAnalysis(Long handlerId, Integer startYear, Integer endYear);
    
    /**
     * 对比分析
     */
    Map<String, Object> compareAssessments(Long handlerId1, Long handlerId2, 
                                           String assessmentType, Integer year);
    
    /**
     * 导出汇总报表
     */
    String exportSummaryReport(Long summaryId);

    /**
     * 获取最新的考核汇总
     */
    default AssessmentSummary selectLatestSummary(Long handlerId, String assessmentType) {
        List<AssessmentSummary> summaries = getByHandlerAndPeriod(handlerId, assessmentType, null, null);
        return summaries != null && !summaries.isEmpty() ? summaries.get(0) : null;
    }
}
