package com.legal.government.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.PerformanceAssessment;
import com.legal.government.entity.AssessmentDetail;
import com.legal.government.entity.AssessmentIndicator;
import com.legal.government.entity.CaseTimeLimit;
import com.legal.government.entity.AssessmentSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 考核主表服务接口
 */
public interface PerformanceAssessmentService {
    
    /**
     * 生成考核
     */
    PerformanceAssessment generateAssessment(Long handlerId, String assessmentType, 
                                              Integer year, Integer quarter, Integer month);
    
    /**
     * 根据ID获取考核
     */
    PerformanceAssessment getById(Long id);
    
    /**
     * 查询承办人考核列表
     */
    List<PerformanceAssessment> getByHandlerAndPeriod(Long handlerId, String assessmentType, 
                                                       Integer year, Integer quarter, Integer month);
    
    /**
     * 查询部门考核列表
     */
    List<PerformanceAssessment> getByDepartmentAndPeriod(Long departmentId, String assessmentType,
                                                         Integer year, Integer quarter);
    
    /**
     * 提交考核
     */
    boolean submitAssessment(Long assessmentId, String comment);
    
    /**
     * 确认考核
     */
    boolean confirmAssessment(Long assessmentId);
    
    /**
     * 归档考核
     */
    boolean archiveAssessment(Long assessmentId);
    
    /**
     * 删除考核
     */
    boolean deleteAssessment(Long assessmentId);
    
    /**
     * 统计承办人考核数据
     */
    Map<String, Object> getHandlerStatistics(Long handlerId, Integer year);
    
    /**
     * 获取考核等级分布
     */
    Map<String, Object> getLevelDistribution(Long departmentId, String assessmentType,
                                              Integer year, Integer quarter);
    
    /**
     * 批量生成考核
     */
    List<PerformanceAssessment> batchGenerateAssessments(String assessmentType, 
                                                          Integer year, Integer quarter);
    
    /**
     * 导出考核报表
     */
    String exportAssessmentReport(Long assessmentId);
}
