package com.legal.government.service.impl;

import com.legal.government.mapper.CaseStatisticsMapper;
import com.legal.government.service.CaseStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 案件统计服务实现
 */
@Service
public class CaseStatisticsServiceImpl implements CaseStatisticsService {

    @Autowired
    private CaseStatisticsMapper caseStatisticsMapper;

    @Override
    public Map<String, Object> getTotalCaseStats() {
        return caseStatisticsMapper.getTotalStats();
    }

    @Override
    public List<Map<String, Object>> getCaseTypeDistribution() {
        return caseStatisticsMapper.getCaseTypeDistribution();
    }

    @Override
    public List<Map<String, Object>> getStageDistribution() {
        return caseStatisticsMapper.getStageDistribution();
    }

    @Override
    public Map<String, Object> getProcessingTimeStats() {
        return caseStatisticsMapper.getProcessingTimeStats();
    }

    @Override
    public List<Map<String, Object>> getOverdueCases(int limit) {
        return caseStatisticsMapper.getOverdueCases(limit);
    }

    @Override
    public List<Map<String, Object>> getHandlerWorkload(String deptId) {
        return caseStatisticsMapper.getHandlerWorkload(deptId);
    }
}
