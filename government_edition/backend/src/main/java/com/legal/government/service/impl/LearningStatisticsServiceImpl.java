package com.legal.government.service.impl;

import com.legal.government.mapper.LearningStatisticsMapper;
import com.legal.government.service.LearningStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 学习统计服务实现
 */
@Service
public class LearningStatisticsServiceImpl implements LearningStatisticsService {

    @Autowired
    private LearningStatisticsMapper learningStatisticsMapper;

    @Override
    public List<Map<String, Object>> getDailyStats(String startDate, String endDate) {
        return learningStatisticsMapper.getDailyStats(startDate, endDate);
    }

    @Override
    public Map<String, Object> getUserStatistics(Long userId) {
        return learningStatisticsMapper.getUserStatistics(userId);
    }

    @Override
    public List<Map<String, Object>> getRankingList(String level, Long deptId, int limit) {
        return learningStatisticsMapper.getRankingList(level, deptId, limit);
    }

    @Override
    public Map<String, Object> getKnowledgeCoverage() {
        return learningStatisticsMapper.getKnowledgeCoverage();
    }

    @Override
    public Map<String, Object> getLearningTrend(int days) {
        return learningStatisticsMapper.getLearningTrend(days);
    }
}
