package com.legal.government.service;

import com.legal.government.entity.AssessmentIndicator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 考核指标服务接口
 */
public interface AssessmentIndicatorService {
    
    /**
     * 获取所有启用的考核指标
     */
    List<AssessmentIndicator> getActiveIndicators();
    
    /**
     * 根据代码查询指标
     */
    AssessmentIndicator getByCode(String code);
    
    /**
     * 创建考核指标
     */
    boolean createIndicator(AssessmentIndicator indicator);
    
    /**
     * 更新考核指标
     */
    boolean updateIndicator(AssessmentIndicator indicator);
    
    /**
     * 删除考核指标
     */
    boolean deleteIndicator(Long id);
    
    /**
     * 获取指标权重配置
     */
    Map<String, Double> getIndicatorWeights();
    
    /**
     * 更新指标权重
     */
    boolean updateIndicatorWeight(String indicatorCode, BigDecimal weight);
    
    /**
     * 重新排序指标
     */
    boolean reorderIndicators(List<Long> idsInOrder);
    
    /**
     * 启用/禁用指标
     */
    boolean toggleIndicator(Long id, Boolean isActive);
}
