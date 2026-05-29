package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AssessmentSummary;
import com.legal.government.entity.PerformanceAssessment;
import com.legal.government.entity.User;
import com.legal.government.mapper.AssessmentSummaryMapper;
import com.legal.government.mapper.PerformanceAssessmentMapper;
import com.legal.government.mapper.UserMapper;
import com.legal.government.service.AssessmentSummaryService;
import com.legal.government.service.PerformanceAssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 考核汇总服务实现类
 */
@Service
public class AssessmentSummaryServiceImpl extends ServiceImpl<AssessmentSummaryMapper, AssessmentSummary> 
        implements AssessmentSummaryService {
    
    @Autowired
    private AssessmentSummaryMapper summaryMapper;
    
    @Autowired
    private PerformanceAssessmentMapper assessmentMapper;
    
    @Autowired
    @Lazy
    private PerformanceAssessmentService assessmentService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    @Transactional
    public AssessmentSummary generateSummary(Long handlerId, String assessmentType, 
                                             Integer year, Integer quarter, Integer month) {
        // 查询该周期内的所有考核记录
        List<PerformanceAssessment> assessments = assessmentMapper.selectByHandlerAndYear(handlerId, year);
        // 筛选符合条件的考核
        assessments = assessments.stream()
                .filter(a -> assessmentType.equals(a.getAssessmentType()))
                .filter(a -> Objects.equals(a.getQuarter(), quarter))
                .filter(a -> Objects.equals(a.getMonth(), month))
                .filter(a -> PerformanceAssessment.STATUS_CONFIRMED.equals(a.getStatus()) || 
                            PerformanceAssessment.STATUS_ARCHIVED.equals(a.getStatus()))
                .collect(java.util.stream.Collectors.toList());
        
        if (assessments.isEmpty()) {
            return null;
        }
        
        // 获取承办人信息
        User handler = userMapper.selectById(handlerId);
        
        // 查找或创建汇总记录
        LambdaQueryWrapper<AssessmentSummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentSummary::getHandlerId, handlerId)
               .eq(AssessmentSummary::getAssessmentType, assessmentType)
               .eq(AssessmentSummary::getYear, year)
               .eq(AssessmentSummary::getQuarter, quarter)
               .eq(AssessmentSummary::getMonth, month);
        
        AssessmentSummary summary = summaryMapper.selectOne(wrapper);
        if (summary == null) {
            summary = new AssessmentSummary();
            summary.setHandlerId(handlerId);
            summary.setHandlerName(handler.getRealName());
            summary.setDepartmentId(handler.getDepartmentId());
            summary.setDepartmentName(handler.getDepartment());
            summary.setAssessmentType(assessmentType);
            summary.setYear(year);
            summary.setQuarter(quarter);
            summary.setMonth(month);
        }
        
        // 计算汇总数据
        int totalAssessments = assessments.size();
        BigDecimal avgScore = assessments.stream()
                .map(PerformanceAssessment::getTotalScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(totalAssessments), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal bestScore = assessments.stream()
                .map(PerformanceAssessment::getTotalScore)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal worstScore = assessments.stream()
                .map(PerformanceAssessment::getTotalScore)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal avgCases = assessments.stream()
                .map(a -> BigDecimal.valueOf(a.getTotalCases() != null ? a.getTotalCases() : 0))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(totalAssessments), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgCompletionRate = assessments.stream()
                .map(a -> BigDecimal.valueOf(
                    a.getTotalCases() != null && a.getTotalCases() > 0 ? 
                    (a.getCompletedCases() != null ? a.getCompletedCases() * 100.0 / a.getTotalCases() : 0) : 0))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(totalAssessments), 2, BigDecimal.ROUND_HALF_UP);
        
        long excellentCount = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_EXCELLENT.equals(a.getLevel()))
                .count();
        long goodCount = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_GOOD.equals(a.getLevel()))
                .count();
        long qualifiedCount = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_QUALIFIED.equals(a.getLevel()))
                .count();
        long needImproveCount = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_NEED_IMPROVEMENT.equals(a.getLevel()))
                .count();
        
        // 填充汇总数据
        summary.setTotalAssessments(totalAssessments);
        summary.setAvgTotalScore(avgScore);
        summary.setBestScore(bestScore);
        summary.setWorstScore(worstScore);
        summary.setAvgCaseCount(avgCases);
        summary.setAvgCompletionRate(avgCompletionRate);
        summary.setExcellentCount((int) excellentCount);
        summary.setGoodCount((int) goodCount);
        summary.setQualifiedCount((int) qualifiedCount);
        summary.setNeedImprovementCount((int) needImproveCount);
        
        // 保存或更新
        if (summary.getId() == null) {
            summary.setCreatedTime(LocalDateTime.now());
            summaryMapper.insert(summary);
        } else {
            summary.setUpdatedTime(LocalDateTime.now());
            summaryMapper.updateById(summary);
        }
        
        return summary;
    }
    
    @Override
    @Transactional
    public List<AssessmentSummary> batchGenerateSummaries(String assessmentType, 
                                                          Integer year, Integer quarter) {
        // 查询所有在指定周期内有考核记录的承办人
        List<PerformanceAssessment> allAssessments = assessmentMapper.selectByDepartmentAndPeriod(
            null, assessmentType, year, quarter);
        
        Set<Long> handlerIds = allAssessments.stream()
                .map(PerformanceAssessment::getHandlerId)
                .collect(java.util.stream.Collectors.toSet());
        
        List<AssessmentSummary> summaries = new ArrayList<>();
        for (Long handlerId : handlerIds) {
            AssessmentSummary summary = generateSummary(handlerId, assessmentType, year, quarter, null);
            if (summary != null) {
                summaries.add(summary);
            }
        }
        
        return summaries;
    }
    
    @Override
    public List<AssessmentSummary> getByHandlerAndPeriod(Long handlerId, String assessmentType,
                                                          Integer year, Integer quarter) {
        LambdaQueryWrapper<AssessmentSummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentSummary::getHandlerId, handlerId)
               .eq(AssessmentSummary::getAssessmentType, assessmentType)
               .eq(AssessmentSummary::getYear, year)
               .eq(AssessmentSummary::getQuarter, quarter)
               .orderByDesc(AssessmentSummary::getYear);
        return summaryMapper.selectList(wrapper);
    }
    
    @Override
    public List<AssessmentSummary> getDepartmentRanking(Long departmentId, String assessmentType,
                                                        Integer year, Integer quarter) {
        return summaryMapper.selectByDepartmentAndYear(departmentId, year);
    }
    
    @Override
    @Transactional
    public void refreshHistoricalSummaries(Integer year) {
        // 重新计算所有年份的汇总数据
        LambdaQueryWrapper<PerformanceAssessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceAssessment::getYear, year)
               .eq(PerformanceAssessment::getStatus, PerformanceAssessment.STATUS_CONFIRMED);
        
        List<PerformanceAssessment> assessments = assessmentMapper.selectList(wrapper);
        
        Set<Long> processedHandlers = new HashSet<>();
        for (PerformanceAssessment assessment : assessments) {
            Long handlerId = assessment.getHandlerId();
            if (!processedHandlers.contains(handlerId)) {
                generateSummary(handlerId, assessment.getAssessmentType(), 
                    year, assessment.getQuarter(), assessment.getMonth());
                processedHandlers.add(handlerId);
            }
        }
    }
    
    @Override
    public List<Map<String, Object>> getTrendAnalysis(Long handlerId, Integer startYear, Integer endYear) {
        List<Map<String, Object>> trends = new ArrayList<>();
        
        for (int year = startYear; year <= endYear; year++) {
            Map<String, Object> trend = new HashMap<>();
            trend.put("year", year);
            
            // 查询该年度的所有考核汇总
            LambdaQueryWrapper<AssessmentSummary> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AssessmentSummary::getHandlerId, handlerId)
                   .eq(AssessmentSummary::getYear, year)
                   .orderByAsc(AssessmentSummary::getQuarter);
            
            List<AssessmentSummary> summaries = summaryMapper.selectList(wrapper);
            
            if (!summaries.isEmpty()) {
                BigDecimal avgScore = summaries.stream()
                        .map(AssessmentSummary::getAvgTotalScore)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(summaries.size()), 2, BigDecimal.ROUND_HALF_UP);
                trend.put("avgScore", avgScore);
                trend.put("assessmentsCount", summaries.size());
            } else {
                trend.put("avgScore", BigDecimal.ZERO);
                trend.put("assessmentsCount", 0);
            }
            
            trends.add(trend);
        }
        
        return trends;
    }
    
    @Override
    public Map<String, Object> compareAssessments(Long handlerId1, Long handlerId2, 
                                                  String assessmentType, Integer year) {
        Map<String, Object> comparison = new HashMap<>();
        
        // 查询两人的最新考核
        AssessmentSummary summary1 = summaryMapper.selectLatestSummary(handlerId1, assessmentType);
        AssessmentSummary summary2 = summaryMapper.selectLatestSummary(handlerId2, assessmentType);
        
        comparison.put("handler1", summary1);
        comparison.put("handler2", summary2);
        
        if (summary1 != null && summary2 != null) {
            BigDecimal scoreDiff = summary1.getAvgTotalScore().subtract(summary2.getAvgTotalScore());
            comparison.put("scoreDifference", scoreDiff);
            comparison.put("betterHandler", scoreDiff.compareTo(BigDecimal.ZERO) >= 0 ? handlerId1 : handlerId2);
        }
        
        return comparison;
    }
    
    @Override
    public String exportSummaryReport(Long summaryId) {
        AssessmentSummary summary = summaryMapper.selectById(summaryId);
        if (summary == null) {
            return null;
        }
        
        StringBuilder report = new StringBuilder();
        report.append("考核汇总报告\n");
        report.append("承办人: ").append(summary.getHandlerName()).append("\n");
        report.append("部门: ").append(summary.getDepartmentName()).append("\n");
        report.append("考核类型: ").append(PerformanceAssessment.getAssessmentTypeDesc(summary.getAssessmentType())).append("\n");
        report.append("年份: ").append(summary.getYear()).append("\n");
        if (summary.getQuarter() != null) {
            report.append("季度: ").append(summary.getQuarter()).append("\n");
        }
        report.append("\n=== 考核统计 ===\n");
        report.append("考核次数: ").append(summary.getTotalAssessments()).append("\n");
        report.append("平均总分: ").append(summary.getAvgTotalScore()).append("\n");
        report.append("最高分: ").append(summary.getBestScore()).append("\n");
        report.append("最低分: ").append(summary.getWorstScore()).append("\n");
        report.append("平均案件数: ").append(summary.getAvgCaseCount()).append("\n");
        report.append("平均办结率: ").append(summary.getAvgCompletionRate()).append("%\n");
        report.append("\n=== 等级分布 ===\n");
        report.append("优秀: ").append(summary.getExcellentCount()).append("次\n");
        report.append("良好: ").append(summary.getGoodCount()).append("次\n");
        report.append("合格: ").append(summary.getQualifiedCount()).append("次\n");
        report.append("待改进: ").append(summary.getNeedImprovementCount()).append("次\n");
        
        return report.toString();
    }
}
