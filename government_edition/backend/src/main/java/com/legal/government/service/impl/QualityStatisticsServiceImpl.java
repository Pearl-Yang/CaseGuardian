package com.legal.government.service.impl;

import com.legal.government.mapper.QualityStatisticsMapper;
import com.legal.government.service.QualityStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 质量统计服务实现
 */
@Service
public class QualityStatisticsServiceImpl implements QualityStatisticsService {

    @Autowired
    private QualityStatisticsMapper qualityStatisticsMapper;

    @Override
    public Map<String, Object> getQualityScoreStats() {
        return qualityStatisticsMapper.getQualityScoreStats();
    }

    @Override
    public List<Map<String, Object>> getIssueCategoryDistribution() {
        return qualityStatisticsMapper.getIssueCategoryDistribution();
    }

    @Override
    public List<Map<String, Object>> getTopIssues() {
        return qualityStatisticsMapper.getTopIssues();
    }

    @Override
    public List<Map<String, Object>> getExcellentCases(int limit) {
        return qualityStatisticsMapper.getExcellentCases(limit);
    }

    @Override
    public List<Map<String, Object>> getSupervisionItems() {
        return qualityStatisticsMapper.getSupervisionItems();
    }

    @Override
    public List<Map<String, Object>> getQualityTrend() {
        return qualityStatisticsMapper.getQualityTrend();
    }
}
