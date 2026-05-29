package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseTimeLimit;
import com.legal.government.entity.CaseInfo;
import com.legal.government.mapper.CaseTimeLimitMapper;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.CaseTimeLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 案件时效服务实现类
 */
@Service
public class CaseTimeLimitServiceImpl extends ServiceImpl<CaseTimeLimitMapper, CaseTimeLimit> 
        implements CaseTimeLimitService {
    
    @Autowired
    private CaseTimeLimitMapper timeLimitMapper;
    
    @Autowired
    private CaseInfoMapper caseInfoMapper;
    
    @Override
    public CaseTimeLimit createTimeLimit(CaseTimeLimit timeLimit) {
        // 计算合规性
        calculateCompliance(timeLimit);
        timeLimitMapper.insert(timeLimit);
        return timeLimit;
    }
    
    @Override
    @Transactional
    public void batchCreateTimeLimits(List<CaseTimeLimit> timeLimits) {
        for (CaseTimeLimit tl : timeLimits) {
            calculateCompliance(tl);
        }
        this.saveBatch(timeLimits);
    }
    
    @Override
    public CaseTimeLimit getByCaseId(Long caseId) {
        LambdaQueryWrapper<CaseTimeLimit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CaseTimeLimit::getCaseId, caseId);
        return timeLimitMapper.selectOne(wrapper);
    }
    
    @Override
    @Transactional
    public boolean updateTimeLimit(Long caseId, CaseTimeLimit timeLimit) {
        calculateCompliance(timeLimit);
        return timeLimitMapper.updateById(timeLimit) > 0;
    }
    
    @Override
    @Transactional
    public BigDecimal calculateAndUpdateComplianceScore(Long caseId) {
        CaseTimeLimit timeLimit = getByCaseId(caseId);
        if (timeLimit != null) {
            timeLimit.calculateComplianceScore();
            timeLimitMapper.updateById(timeLimit);
            return timeLimit.getComplianceScore();
        }
        return BigDecimal.valueOf(100);
    }
    
    @Override
    public Map<String, Object> getHandlerComplianceStats(Long handlerId, Integer year) {
        return timeLimitMapper.calculateComplianceStats(handlerId, year);
    }
    
    @Override
    public List<Map<String, Object>> getAllOverdueCases(Long handlerId, Integer year) {
        return timeLimitMapper.selectOverdueCasesByHandler(handlerId, year);
    }

    @Override
    public String generateTimeLimitReport(Long handlerId, Integer year) {
        List<Map<String, Object>> overdueCases = getAllOverdueCases(handlerId, year);
        Map<String, Object> stats = getHandlerComplianceStats(handlerId, year);

        StringBuilder report = new StringBuilder();
        report.append("时效合规报告\n");
        report.append("承办人ID: ").append(handlerId).append("\n");
        report.append("年份: ").append(year).append("\n\n");

        report.append("=== 统计概览 ===\n");
        report.append("总案件数: ").append(stats.get("total_cases")).append("\n");
        report.append("答辩按时: ").append(stats.get("defense_ontime")).append("\n");
        report.append("举证按时: ").append(stats.get("evidence_ontime")).append("\n");
        report.append("开庭通知按时: ").append(stats.get("hearing_ontime")).append("\n");
        report.append("判决送达按时: ").append(stats.get("judgment_ontime")).append("\n");
        report.append("归档按时: ").append(stats.get("archive_ontime")).append("\n\n");

        report.append("=== 超期案件列表 ===\n");
        for (Map<String, Object> caseMap : overdueCases) {
            report.append("案件ID: ").append(caseMap.get("case_id")).append("\n");
            report.append("案件编号: ").append(caseMap.get("case_no")).append("\n");
            report.append("案件名称: ").append(caseMap.get("case_name")).append("\n");

            // 检查哪些节点超期
            List<String> overdueNodes = new ArrayList<>();
            Boolean isDefenseOverdue = (Boolean) caseMap.get("is_defense_overdue");
            Boolean isEvidenceOverdue = (Boolean) caseMap.get("is_evidence_overdue");
            Boolean isHearingNoticeOverdue = (Boolean) caseMap.get("is_hearing_notice_overdue");
            Boolean isJudgmentDeliveryOverdue = (Boolean) caseMap.get("is_judgment_delivery_overdue");
            Boolean isArchiveOverdue = (Boolean) caseMap.get("is_archive_overdue");

            if (Boolean.TRUE.equals(isDefenseOverdue)) overdueNodes.add("答辩超期");
            if (Boolean.TRUE.equals(isEvidenceOverdue)) overdueNodes.add("举证超期");
            if (Boolean.TRUE.equals(isHearingNoticeOverdue)) overdueNodes.add("开庭通知超期");
            if (Boolean.TRUE.equals(isJudgmentDeliveryOverdue)) overdueNodes.add("判决送达超期");
            if (Boolean.TRUE.equals(isArchiveOverdue)) overdueNodes.add("归档超期");

            report.append("超期节点: ").append(String.join(", ", overdueNodes)).append("\n");
            report.append("---\n");
        }

        return report.toString();
    }
    
    /**
     * 计算时效合规性
     */
    private void calculateCompliance(CaseTimeLimit timeLimit) {
        // 答辩期合规性
        if (timeLimit.getActualDefenseDays() != null && timeLimit.getStatutoryDefenseDays() != null) {
            timeLimit.setIsDefenseOverdue(timeLimit.getActualDefenseDays() > timeLimit.getStatutoryDefenseDays());
        } else {
            timeLimit.setIsDefenseOverdue(false);
        }
        
        // 举证期合规性
        if (timeLimit.getActualEvidenceDays() != null && timeLimit.getStatutoryEvidenceDays() != null) {
            timeLimit.setIsEvidenceOverdue(timeLimit.getActualEvidenceDays() > timeLimit.getStatutoryEvidenceDays());
        } else {
            timeLimit.setIsEvidenceOverdue(false);
        }
        
        // 开庭通知合规性
        if (timeLimit.getActualHearingNoticeDays() != null && 
            timeLimit.getStatutoryHearingNoticeDays() != null) {
            timeLimit.setIsHearingNoticeOverdue(
                timeLimit.getActualHearingNoticeDays() > timeLimit.getStatutoryHearingNoticeDays());
        } else {
            timeLimit.setIsHearingNoticeOverdue(false);
        }
        
        // 判决送达合规性
        if (timeLimit.getActualJudgmentDeliveryDays() != null && 
            timeLimit.getStatutoryJudgmentDeliveryDays() != null) {
            timeLimit.setIsJudgmentDeliveryOverdue(
                timeLimit.getActualJudgmentDeliveryDays() > timeLimit.getStatutoryJudgmentDeliveryDays());
        } else {
            timeLimit.setIsJudgmentDeliveryOverdue(false);
        }
        
        // 归档合规性
        if (timeLimit.getActualArchiveDays() != null && timeLimit.getStatutoryArchiveDays() != null) {
            timeLimit.setIsArchiveOverdue(timeLimit.getActualArchiveDays() > timeLimit.getStatutoryArchiveDays());
        } else {
            timeLimit.setIsArchiveOverdue(false);
        }
        
        // 计算综合合规得分
        timeLimit.calculateComplianceScore();
    }
}
