package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseInfo;
import com.legal.government.entity.User;
import com.legal.government.entity.PerformanceAssessment;
import com.legal.government.entity.AssessmentDetail;
import com.legal.government.entity.AssessmentIndicator;
import com.legal.government.entity.CaseTimeLimit;
import com.legal.government.entity.AssessmentSummary;
import com.legal.government.mapper.PerformanceAssessmentMapper;
import com.legal.government.mapper.AssessmentDetailMapper;
import com.legal.government.mapper.CaseTimeLimitMapper;
import com.legal.government.mapper.AssessmentSummaryMapper;
import com.legal.government.mapper.UserMapper;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.PerformanceAssessmentService;
import com.legal.government.service.AssessmentDetailService;
import com.legal.government.service.CaseTimeLimitService;
import com.legal.government.service.AssessmentSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 考核主表服务实现类
 */
@Service
public class PerformanceAssessmentServiceImpl extends ServiceImpl<PerformanceAssessmentMapper, PerformanceAssessment> 
        implements PerformanceAssessmentService {
    
    @Autowired
    private PerformanceAssessmentMapper assessmentMapper;
    
    @Autowired
    private AssessmentDetailMapper detailMapper;
    
    @Autowired
    private AssessmentDetailService detailService;
    
    @Autowired
    private CaseTimeLimitMapper timeLimitMapper;
    
    @Autowired
    private CaseInfoMapper caseInfoMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AssessmentSummaryService summaryService;
    
    // 考核指标最大分数字段常量
    private static final BigDecimal MAX_CASE_COUNT_SCORE = new BigDecimal("20.00");
    private static final BigDecimal MAX_COMPLETION_SCORE = new BigDecimal("15.00");
    private static final BigDecimal MAX_TIME_SCORE = new BigDecimal("20.00");
    private static final BigDecimal MAX_DOC_SCORE = new BigDecimal("15.00");
    private static final BigDecimal MAX_PROCESS_SCORE = new BigDecimal("15.00");
    private static final BigDecimal MAX_ARCHIVE_SCORE = new BigDecimal("10.00");
    private static final BigDecimal MAX_TOTAL_SCORE = new BigDecimal("100.00");
    
    // 法定审限参考值（天）- 根据《法院办案全流程时间节点与法律文书.md》
    private static final Map<String, Integer> STATUTORY_DEADLINES = new HashMap<>();
    static {
        STATUTORY_DEADLINES.put("民事", 180);  // 普通程序6个月
        STATUTORY_DEADLINES.put("刑事", 90);   // 一审2个月
        STATUTORY_DEADLINES.put("行政", 180);  // 6个月
        STATUTORY_DEADLINES.put("执行", 180);  // 6个月
    }
    
    @Override
    @Transactional
    public PerformanceAssessment generateAssessment(Long handlerId, String assessmentType, 
                                                    Integer year, Integer quarter, Integer month) {
        // 1. 查询承办人信息
        User handler = userMapper.selectById(handlerId);
        if (handler == null || handler.getDeleted() == 1) {
            throw new RuntimeException("承办人不存在或已删除");
        }
        
        // 2. 确定考核时间段
        LocalDate startDate = calculateStartDate(assessmentType, year, quarter, month);
        LocalDate endDate = calculateEndDate(assessmentType, year, quarter, month);
        
        // 3. 创建考核记录
        PerformanceAssessment assessment = new PerformanceAssessment();
        assessment.setAssessorId(1L); // TODO: 从当前用户获取
        assessment.setAssessorName("系统管理员"); // TODO: 动态获取
        assessment.setHandlerId(handlerId);
        assessment.setHandlerName(handler.getRealName());
        assessment.setDepartmentId(handler.getDepartmentId());
        assessment.setDepartmentName(handler.getDepartment());
        assessment.setAssessmentType(assessmentType);
        assessment.setYear(year);
        assessment.setQuarter(quarter);
        assessment.setMonth(month);
        assessment.setStartDate(startDate);
        assessment.setEndDate(endDate);
        assessment.setStatus(PerformanceAssessment.STATUS_DRAFT);
        assessment.setCreatedBy(1L); // TODO: 从SecurityContext获取
        
        assessmentMapper.insert(assessment);
        
        // 4. 批量生成考核明细
        generateAssessmentDetails(assessment);
        
        // 5. 计算总分
        calculateTotalScore(assessment);
        
        // 6. 更新考核
        assessmentMapper.updateById(assessment);
        
        // 7. 异步生成汇总数据
        summaryService.generateSummary(handlerId, assessmentType, year, quarter, month);
        
        return assessment;
    }
    
    /**
     * 生成考核明细数据
     */
    private void generateAssessmentDetails(PerformanceAssessment assessment) {
        // 查询该承办人在考核时间段内的所有案件
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseInfo::getHandlerId, assessment.getHandlerId())
               .between(CaseInfo::getCreateTime, 
                        assessment.getStartDate().atStartOfDay(),
                        assessment.getEndDate().atTime(23, 59, 59))
               .eq(CaseInfo::getDeleted, 0)
               .orderByDesc(CaseInfo::getCreateTime);
        
        List<CaseInfo> cases = caseInfoMapper.selectList(wrapper);
        assessment.setTotalCases(cases.size());
        
        // 批量创建考核明细
        List<AssessmentDetail> details = new ArrayList<>();
        
        for (CaseInfo caseInfo : cases) {
            AssessmentDetail detail = createCaseDetail(assessment, caseInfo);
            details.add(detail);
        }
        
        // 批量插入明细
        if (!details.isEmpty()) {
            detailMapper.batchInsert(details);
        }
        
        // 更新已结案数量
        long completedCount = details.stream()
                .filter(d -> Boolean.TRUE.equals(d.getIsArchived()))
                .count();
        assessment.setCompletedCases((int) completedCount);
        assessment.setPendingCases(cases.size() - (int) completedCount);
    }
    
    /**
     * 创建单个案件的考核明细
     */
    private AssessmentDetail createCaseDetail(PerformanceAssessment assessment, CaseInfo caseInfo) {
        AssessmentDetail detail = new AssessmentDetail();
        detail.setAssessmentId(assessment.getId());
        detail.setCaseId(caseInfo.getId());
        detail.setCaseNo(caseInfo.getCaseNo());
        detail.setCaseName(caseInfo.getCaseName());
        detail.setCaseType(caseInfo.getCaseType());
        
        // 查询案件时效信息
        CaseTimeLimit timeLimit = timeLimitMapper.selectByCaseId(caseInfo.getId());
        
        // 1. 计算案件数量得分 (每个案件都获得满分)
        detail.setCaseCountScore(MAX_CASE_COUNT_SCORE);
        
        // 2. 计算办结率得分
        boolean isCompleted = "已结案".equals(caseInfo.getStatus()) || 
                             (timeLimit != null && timeLimit.getCaseClosureDate() != null);
        detail.setCompletionScore(isCompleted ? MAX_COMPLETION_SCORE : BigDecimal.ZERO);
        
        // 3. 计算审限合规得分
        calculateTimeLimitScore(detail, caseInfo, timeLimit);
        
        // 4. 计算文书质量得分 (TODO: 从文档系统获取)
        detail.setDocumentScore(MAX_DOC_SCORE); // 暂时给满分
        
        // 5. 计算流程合规得分 (TODO: 根据实际流程节点)
        detail.setProcessScore(MAX_PROCESS_SCORE); // 暂时给满分
        
        // 6. 计算归档及时性得分
        calculateArchiveScore(detail, timeLimit);
        
        // 设置案件统计信息
        detail.setCaseStartDate(caseInfo.getCreateTime().toLocalDate());
        if (timeLimit != null) {
            detail.setCaseEndDate(timeLimit.getCaseClosureDate());
            detail.setStatutoryDeadlineDays(STATUTORY_DEADLINES.getOrDefault(caseInfo.getCaseType(), 180));
            detail.setActualDeadlineDays(timeLimit.getActualDeadlineDays());
            detail.setIsOverdue(timeLimit.getIsDefenseOverdue() || timeLimit.getIsEvidenceOverdue() || 
                                timeLimit.getIsHearingNoticeOverdue() || timeLimit.getIsJudgmentDeliveryOverdue());
            detail.setIsArchived(timeLimit.getArchiveDate() != null);
            detail.setArchiveDays(timeLimit.getActualArchiveDays());
            detail.setIsArchiveOverdue(timeLimit.getIsArchiveOverdue());
            detail.setAllNodesComplete(timeLimit.isAllNodesOnTime());
            detail.setDocumentCount(0); // TODO: 从文档系统统计
        }
        
        return detail;
    }
    
    /**
     * 计算审限合规得分
     */
    private void calculateTimeLimitScore(AssessmentDetail detail, CaseInfo caseInfo, CaseTimeLimit timeLimit) {
        if (timeLimit == null || timeLimit.getCaseClosureDate() == null) {
            // 案件未结案，给部分分数或0
            detail.setTimeLimitScore(BigDecimal.ZERO);
            return;
        }
        
        // 如果有超期节点，则得分较低
        if (timeLimit.isAllNodesOnTime()) {
            detail.setTimeLimitScore(MAX_TIME_SCORE); // 满分
        } else {
            // 根据超期节点数扣分
            int overdueCount = 0;
            if (Boolean.TRUE.equals(timeLimit.getIsDefenseOverdue())) overdueCount++;
            if (Boolean.TRUE.equals(timeLimit.getIsEvidenceOverdue())) overdueCount++;
            if (Boolean.TRUE.equals(timeLimit.getIsHearingNoticeOverdue())) overdueCount++;
            if (Boolean.TRUE.equals(timeLimit.getIsJudgmentDeliveryOverdue())) overdueCount++;
            
            BigDecimal score = MAX_TIME_SCORE.subtract(
                BigDecimal.valueOf(overdueCount * 4)); // 每个超期节点扣4分
            detail.setTimeLimitScore(score.max(BigDecimal.ZERO));
        }
    }
    
    /**
     * 计算归档及时性得分
     */
    private void calculateArchiveScore(AssessmentDetail detail, CaseTimeLimit timeLimit) {
        if (timeLimit == null || timeLimit.getArchiveDate() == null) {
            detail.setArchiveScore(BigDecimal.ZERO);
            detail.setIsArchived(false);
            return;
        }
        
        detail.setIsArchived(true);
        
        if (Boolean.TRUE.equals(timeLimit.getIsArchiveOverdue())) {
            detail.setArchiveScore(MAX_ARCHIVE_SCORE.divide(BigDecimal.valueOf(2))); // 一半分
            detail.setIsArchiveOverdue(true);
        } else {
            detail.setArchiveScore(MAX_ARCHIVE_SCORE); // 满分
            detail.setIsArchiveOverdue(false);
        }
    }
    
    /**
     * 计算考核总分
     */
    private void calculateTotalScore(PerformanceAssessment assessment) {
        // 获取该考核的所有明细
        List<AssessmentDetail> details = detailMapper.selectByAssessmentId(assessment.getId());
        if (details.isEmpty()) {
            assessment.setTotalScore(BigDecimal.ZERO);
            assessment.setLevel(PerformanceAssessment.LEVEL_NEED_IMPROVEMENT);
            return;
        }
        
        // 计算各项平均分
        BigDecimal avgCaseCount = details.stream()
                .map(AssessmentDetail::getCaseCountScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgCompletion = details.stream()
                .map(AssessmentDetail::getCompletionScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgTime = details.stream()
                .map(AssessmentDetail::getTimeLimitScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgDoc = details.stream()
                .map(AssessmentDetail::getDocumentScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgProcess = details.stream()
                .map(AssessmentDetail::getProcessScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal avgArchive = details.stream()
                .map(AssessmentDetail::getArchiveScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(details.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        // 加权总分
        assessment.setAvgEfficiencyScore(avgTime);
        assessment.setAvgQualityScore(avgDoc);
        assessment.setAvgComplianceScore(avgArchive);
        
        BigDecimal totalScore = avgCaseCount.add(avgCompletion).add(avgTime)
                .add(avgDoc).add(avgProcess).add(avgArchive);
        
        assessment.setTotalScore(totalScore);
        assessment.setLevel(PerformanceAssessment.calculateLevel(totalScore));
    }
    
    /**
     * 计算考核周期开始日期
     */
    private LocalDate calculateStartDate(String assessmentType, Integer year, Integer quarter, Integer month) {
        switch (assessmentType) {
            case PerformanceAssessment.ASSESSMENT_ANNUAL:
                return LocalDate.of(year, 1, 1);
            case PerformanceAssessment.ASSESSMENT_QUARTERLY:
                return LocalDate.of(year, (quarter - 1) * 3 + 1, 1);
            case PerformanceAssessment.ASSESSMENT_MONTHLY:
                return LocalDate.of(year, month, 1);
            default:
                return LocalDate.of(year, 1, 1);
        }
    }
    
    /**
     * 计算考核周期结束日期
     */
    private LocalDate calculateEndDate(String assessmentType, Integer year, Integer quarter, Integer month) {
        switch (assessmentType) {
            case PerformanceAssessment.ASSESSMENT_ANNUAL:
                return LocalDate.of(year, 12, 31);
            case PerformanceAssessment.ASSESSMENT_QUARTERLY:
                return LocalDate.of(year, quarter * 3, 1).withDayOfMonth(
                    YearMonth.of(year, quarter * 3).lengthOfMonth());
            case PerformanceAssessment.ASSESSMENT_MONTHLY:
                return LocalDate.of(year, month, 1).withDayOfMonth(
                    YearMonth.of(year, month).lengthOfMonth());
            default:
                return LocalDate.of(year, 12, 31);
        }
    }
    
    // ==================== 其他方法实现 ====================
    
    @Override
    public PerformanceAssessment getById(Long id) {
        return assessmentMapper.selectById(id);
    }
    
    @Override
    public List<PerformanceAssessment> getByHandlerAndPeriod(Long handlerId, String assessmentType,
                                                             Integer year, Integer quarter, Integer month) {
        LambdaQueryWrapper<PerformanceAssessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceAssessment::getHandlerId, handlerId)
               .eq(assessmentType != null, PerformanceAssessment::getAssessmentType, assessmentType)
               .eq(PerformanceAssessment::getYear, year)
               .eq(quarter != null, PerformanceAssessment::getQuarter, quarter)
               .eq(month != null, PerformanceAssessment::getMonth, month)
               .eq(PerformanceAssessment::getDeleted, 0)
               .orderByDesc(PerformanceAssessment::getCreatedTime);
        
        return assessmentMapper.selectList(wrapper);
    }
    
    @Override
    public List<PerformanceAssessment> getByDepartmentAndPeriod(Long departmentId, String assessmentType,
                                                                Integer year, Integer quarter) {
        LambdaQueryWrapper<PerformanceAssessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceAssessment::getDepartmentId, departmentId)
               .eq(PerformanceAssessment::getAssessmentType, assessmentType)
               .eq(PerformanceAssessment::getYear, year)
               .eq(PerformanceAssessment::getQuarter, quarter)
               .eq(PerformanceAssessment::getDeleted, 0)
               .orderByDesc(PerformanceAssessment::getTotalScore);
        
        return assessmentMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional
    public boolean submitAssessment(Long assessmentId, String comment) {
        PerformanceAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return false;
        }
        
        assessment.setStatus(PerformanceAssessment.STATUS_SUBMITTED);
        assessment.setComment(comment);
        assessment.setUpdatedTime(LocalDateTime.now());
        
        return assessmentMapper.updateById(assessment) > 0;
    }
    
    @Override
    @Transactional
    public boolean confirmAssessment(Long assessmentId) {
        PerformanceAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return false;
        }
        
        assessment.setStatus(PerformanceAssessment.STATUS_CONFIRMED);
        assessment.setUpdatedTime(LocalDateTime.now());
        
        boolean success = assessmentMapper.updateById(assessment) > 0;
        
        // 确认后更新汇总
        if (success) {
            summaryService.generateSummary(assessment.getHandlerId(), 
                assessment.getAssessmentType(), assessment.getYear(), 
                assessment.getQuarter(), assessment.getMonth());
        }
        
        return success;
    }
    
    @Override
    @Transactional
    public boolean archiveAssessment(Long assessmentId) {
        PerformanceAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return false;
        }
        
        assessment.setStatus(PerformanceAssessment.STATUS_ARCHIVED);
        assessment.setUpdatedTime(LocalDateTime.now());
        
        return assessmentMapper.updateById(assessment) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteAssessment(Long assessmentId) {
        // 逻辑删除
        PerformanceAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return false;
        }
        
        assessment.setDeleted(1);
        assessment.setUpdatedTime(LocalDateTime.now());
        
        return assessmentMapper.updateById(assessment) > 0;
    }
    
    @Override
    public Map<String, Object> getHandlerStatistics(Long handlerId, Integer year) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询该承办人在指定年份的所有考核记录
        List<PerformanceAssessment> assessments = assessmentMapper.selectByHandlerAndYear(handlerId, year);
        
        // 统计
        long totalAssessments = assessments.size();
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
        
        // 计算平均分
        BigDecimal avgScore = assessments.stream()
                .map(PerformanceAssessment::getTotalScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, totalAssessments)), 2, BigDecimal.ROUND_HALF_UP);
        
        // 计算平均案件数
        BigDecimal avgCases = assessments.stream()
                .map(a -> BigDecimal.valueOf(a.getTotalCases() != null ? a.getTotalCases() : 0))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, totalAssessments)), 2, BigDecimal.ROUND_HALF_UP);
        
        stats.put("totalAssessments", totalAssessments);
        stats.put("avgScore", avgScore);
        stats.put("avgCases", avgCases);
        stats.put("excellentCount", excellentCount);
        stats.put("goodCount", goodCount);
        stats.put("qualifiedCount", qualifiedCount);
        stats.put("needImproveCount", needImproveCount);
        stats.put("excellentRate", totalAssessments > 0 ? 
            BigDecimal.valueOf(excellentCount * 100.0 / totalAssessments) : BigDecimal.ZERO);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getLevelDistribution(Long departmentId, String assessmentType,
                                                     Integer year, Integer quarter) {
        Map<String, Object> result = new HashMap<>();
        
        List<PerformanceAssessment> assessments = assessmentMapper.selectByDepartmentAndPeriod(
            departmentId, assessmentType, year, quarter);
        
        long excellent = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_EXCELLENT.equals(a.getLevel()))
                .count();
        long good = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_GOOD.equals(a.getLevel()))
                .count();
        long qualified = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_QUALIFIED.equals(a.getLevel()))
                .count();
        long needImprove = assessments.stream()
                .filter(a -> PerformanceAssessment.LEVEL_NEED_IMPROVEMENT.equals(a.getLevel()))
                .count();
        
        result.put("excellent", excellent);
        result.put("good", good);
        result.put("qualified", qualified);
        result.put("needImprove", needImprove);
        result.put("total", assessments.size());
        
        return result;
    }
    
    @Override
    @Transactional
    public List<PerformanceAssessment> batchGenerateAssessments(String assessmentType, 
                                                                Integer year, Integer quarter) {
        // 查询所有案件受理人
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getRole, User.ROLE_CASE_HANDLER)
                   .eq(User::getStatus, User.STATUS_ACTIVE)
                   .eq(User::getDeleted, 0);
        List<User> handlers = userMapper.selectList(userWrapper);
        
        List<PerformanceAssessment> assessments = new ArrayList<>();
        for (User handler : handlers) {
            PerformanceAssessment assessment = generateAssessment(
                handler.getId(), assessmentType, year, quarter, null);
            assessments.add(assessment);
        }
        
        return assessments;
    }
    
    @Override
    public String exportAssessmentReport(Long assessmentId) {
        PerformanceAssessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            return null;
        }
        
        List<AssessmentDetail> details = detailMapper.selectByAssessmentId(assessmentId);
        
        // 生成Excel报表
        StringBuilder report = new StringBuilder();
        report.append("考核报告\n");
        report.append("考核人: ").append(assessment.getHandlerName()).append("\n");
        report.append("考核周期: ").append(assessment.getStartDate())
              .append(" 至 ").append(assessment.getEndDate()).append("\n");
        report.append("总分: ").append(assessment.getTotalScore()).append("\n");
        report.append("等级: ").append(PerformanceAssessment.getLevelDesc(assessment.getLevel())).append("\n\n");
        
        report.append(String.format("%-20s%-15s%-15s%-15s%-15s\n", 
            "案件名称", "时效得分", "文书得分", "归档得分", "总分"));
        report.append("=".repeat(80)).append("\n");
        
        for (AssessmentDetail detail : details) {
            BigDecimal total = detail.calculateTotalScore();
            report.append(String.format("%-20s%-15s%-15s%-15s%-15s\n",
                detail.getCaseName() != null ? detail.getCaseName().substring(0, Math.min(18, detail.getCaseName().length())) : "",
                detail.getTimeLimitScore(),
                detail.getDocumentScore(),
                detail.getArchiveScore(),
                total));
        }
        
        return report.toString();
    }
}
