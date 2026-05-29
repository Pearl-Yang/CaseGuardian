package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AssessmentIndicator;
import com.legal.government.mapper.AssessmentIndicatorMapper;
import com.legal.government.service.AssessmentIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考核指标服务实现类
 */
@Service
public class AssessmentIndicatorServiceImpl extends ServiceImpl<AssessmentIndicatorMapper, AssessmentIndicator> 
        implements AssessmentIndicatorService {
    
    @Autowired
    private AssessmentIndicatorMapper indicatorMapper;
    
    @Override
    public List<AssessmentIndicator> getActiveIndicators() {
        return indicatorMapper.selectActiveIndicators();
    }
    
    @Override
    public AssessmentIndicator getByCode(String code) {
        return indicatorMapper.selectByCode(code);
    }
    
    @Override
    @Transactional
    public boolean createIndicator(AssessmentIndicator indicator) {
        // 检查指标代码是否重复
        AssessmentIndicator existing = indicatorMapper.selectByCode(indicator.getIndicatorCode());
        if (existing != null) {
            throw new RuntimeException("指标代码已存在");
        }
        return indicatorMapper.insert(indicator) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateIndicator(AssessmentIndicator indicator) {
        // 检查是否有同代码的其他记录
        AssessmentIndicator existing = indicatorMapper.selectByCode(indicator.getIndicatorCode());
        if (existing != null && !existing.getId().equals(indicator.getId())) {
            throw new RuntimeException("指标代码已存在");
        }
        return indicatorMapper.updateById(indicator) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteIndicator(Long id) {
        AssessmentIndicator indicator = indicatorMapper.selectById(id);
        if (indicator == null) {
            return false;
        }
        
        // 系统内置指标不能删除
        if (indicator.getIndicatorCode().startsWith("CASE_") ||
            indicator.getIndicatorCode().startsWith("TIME_") ||
            indicator.getIndicatorCode().startsWith("DOCUMENT_") ||
            indicator.getIndicatorCode().startsWith("PROCESS_") ||
            indicator.getIndicatorCode().startsWith("ARCHIVE_") ||
            indicator.getIndicatorCode().startsWith("COMPREHENSIVE_")) {
            throw new RuntimeException("系统内置指标不能删除");
        }
        
        return indicatorMapper.deleteById(id) > 0;
    }
    
    @Override
    public Map<String, Double> getIndicatorWeights() {
        List<AssessmentIndicator> indicators = getActiveIndicators();
        Map<String, Double> weights = new HashMap<>();
        
        for (AssessmentIndicator indicator : indicators) {
            weights.put(indicator.getIndicatorCode(), indicator.getWeight().doubleValue());
        }
        
        return weights;
    }
    
    @Override
    @Transactional
    public boolean updateIndicatorWeight(String indicatorCode, BigDecimal weight) {
        AssessmentIndicator indicator = indicatorMapper.selectByCode(indicatorCode);
        if (indicator == null) {
            return false;
        }
        
        indicator.setWeight(weight);
        return indicatorMapper.updateById(indicator) > 0;
    }
    
    @Override
    @Transactional
    public boolean reorderIndicators(List<Long> idsInOrder) {
        for (int i = 0; i < idsInOrder.size(); i++) {
            AssessmentIndicator indicator = indicatorMapper.selectById(idsInOrder.get(i));
            if (indicator != null) {
                indicator.setSortOrder(i);
                indicatorMapper.updateById(indicator);
            }
        }
        return true;
    }
    
    @Override
    @Transactional
    public boolean toggleIndicator(Long id, Boolean isActive) {
        AssessmentIndicator indicator = indicatorMapper.selectById(id);
        if (indicator == null) {
            return false;
        }
        
        indicator.setIsActive(isActive);
        return indicatorMapper.updateById(indicator) > 0;
    }
}
