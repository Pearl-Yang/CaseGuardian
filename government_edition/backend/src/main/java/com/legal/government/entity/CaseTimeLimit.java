package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Case time limit entity
 */
@TableName("case_time_limit")
public class CaseTimeLimit {
    
    public static final String STATUS_NORMAL = "NORMAL";
    public static final String STATUS_WARNING = "WARNING";
    public static final String STATUS_OVERDUE = "OVERDUE";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_no")
    private String caseNo;

    @TableField("filing_date")
    private LocalDate filingDate;

    @TableField("acceptance_notice_date")
    private LocalDate acceptanceNoticeDate;

    @TableField("defense_period_end")
    private LocalDate defensePeriodEnd;

    @TableField("evidence_deadline")
    private LocalDate evidenceDeadline;

    @TableField("pretrial_meeting_date")
    private LocalDate pretrialMeetingDate;

    @TableField("hearing_date")
    private LocalDate hearingDate;

    @TableField("judgment_date")
    private LocalDate judgmentDate;

    @TableField("judgment_delivery_date")
    private LocalDate judgmentDeliveryDate;

    @TableField("appeal_period_end")
    private LocalDate appealPeriodEnd;

    @TableField("case_closure_date")
    private LocalDate caseClosureDate;

    @TableField("archive_date")
    private LocalDate archiveDate;

    @TableField("statutory_defense_days")
    private Integer statutoryDefenseDays;

    @TableField("statutory_evidence_days")
    private Integer statutoryEvidenceDays;

    @TableField("statutory_hearing_notice_days")
    private Integer statutoryHearingNoticeDays;

    @TableField("statutory_judgment_delivery_days")
    private Integer statutoryJudgmentDeliveryDays;

    @TableField("statutory_appeal_days")
    private Integer statutoryAppealDays;

    @TableField("statutory_archive_days")
    private Integer statutoryArchiveDays;

    @TableField("actual_defense_days")
    private Integer actualDefenseDays;

    @TableField("actual_evidence_days")
    private Integer actualEvidenceDays;

    @TableField("actual_hearing_notice_days")
    private Integer actualHearingNoticeDays;

    @TableField("actual_judgment_delivery_days")
    private Integer actualJudgmentDeliveryDays;

    @TableField("actual_archive_days")
    private Integer actualArchiveDays;

    @TableField("is_defense_overdue")
    private Boolean isDefenseOverdue;

    @TableField("is_evidence_overdue")
    private Boolean isEvidenceOverdue;

    @TableField("is_hearing_notice_overdue")
    private Boolean isHearingNoticeOverdue;

    @TableField("is_judgment_delivery_overdue")
    private Boolean isJudgmentDeliveryOverdue;

    @TableField("is_archive_overdue")
    private Boolean isArchiveOverdue;

    @TableField("compliance_score")
    private BigDecimal complianceScore;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;

    // Getter/Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }

    public LocalDate getFilingDate() { return filingDate; }
    public void setFilingDate(LocalDate filingDate) { this.filingDate = filingDate; }

    public LocalDate getAcceptanceNoticeDate() { return acceptanceNoticeDate; }
    public void setAcceptanceNoticeDate(LocalDate acceptanceNoticeDate) { this.acceptanceNoticeDate = acceptanceNoticeDate; }

    public LocalDate getDefensePeriodEnd() { return defensePeriodEnd; }
    public void setDefensePeriodEnd(LocalDate defensePeriodEnd) { this.defensePeriodEnd = defensePeriodEnd; }

    public LocalDate getEvidenceDeadline() { return evidenceDeadline; }
    public void setEvidenceDeadline(LocalDate evidenceDeadline) { this.evidenceDeadline = evidenceDeadline; }

    public LocalDate getPretrialMeetingDate() { return pretrialMeetingDate; }
    public void setPretrialMeetingDate(LocalDate pretrialMeetingDate) { this.pretrialMeetingDate = pretrialMeetingDate; }

    public LocalDate getHearingDate() { return hearingDate; }
    public void setHearingDate(LocalDate hearingDate) { this.hearingDate = hearingDate; }

    public LocalDate getJudgmentDate() { return judgmentDate; }
    public void setJudgmentDate(LocalDate judgmentDate) { this.judgmentDate = judgmentDate; }

    public LocalDate getJudgmentDeliveryDate() { return judgmentDeliveryDate; }
    public void setJudgmentDeliveryDate(LocalDate judgmentDeliveryDate) { this.judgmentDeliveryDate = judgmentDeliveryDate; }

    public LocalDate getAppealPeriodEnd() { return appealPeriodEnd; }
    public void setAppealPeriodEnd(LocalDate appealPeriodEnd) { this.appealPeriodEnd = appealPeriodEnd; }

    public LocalDate getCaseClosureDate() { return caseClosureDate; }
    public void setCaseClosureDate(LocalDate caseClosureDate) { this.caseClosureDate = caseClosureDate; }

    public LocalDate getArchiveDate() { return archiveDate; }
    public void setArchiveDate(LocalDate archiveDate) { this.archiveDate = archiveDate; }

    public Integer getStatutoryDefenseDays() { return statutoryDefenseDays; }
    public void setStatutoryDefenseDays(Integer statutoryDefenseDays) { this.statutoryDefenseDays = statutoryDefenseDays; }

    public Integer getStatutoryEvidenceDays() { return statutoryEvidenceDays; }
    public void setStatutoryEvidenceDays(Integer statutoryEvidenceDays) { this.statutoryEvidenceDays = statutoryEvidenceDays; }

    public Integer getStatutoryHearingNoticeDays() { return statutoryHearingNoticeDays; }
    public void setStatutoryHearingNoticeDays(Integer statutoryHearingNoticeDays) { this.statutoryHearingNoticeDays = statutoryHearingNoticeDays; }

    public Integer getStatutoryJudgmentDeliveryDays() { return statutoryJudgmentDeliveryDays; }
    public void setStatutoryJudgmentDeliveryDays(Integer statutoryJudgmentDeliveryDays) { this.statutoryJudgmentDeliveryDays = statutoryJudgmentDeliveryDays; }

    public Integer getStatutoryAppealDays() { return statutoryAppealDays; }
    public void setStatutoryAppealDays(Integer statutoryAppealDays) { this.statutoryAppealDays = statutoryAppealDays; }

    public Integer getStatutoryArchiveDays() { return statutoryArchiveDays; }
    public void setStatutoryArchiveDays(Integer statutoryArchiveDays) { this.statutoryArchiveDays = statutoryArchiveDays; }

    public Integer getActualDefenseDays() { return actualDefenseDays; }
    public void setActualDefenseDays(Integer actualDefenseDays) { this.actualDefenseDays = actualDefenseDays; }

    public Integer getActualEvidenceDays() { return actualEvidenceDays; }
    public void setActualEvidenceDays(Integer actualEvidenceDays) { this.actualEvidenceDays = actualEvidenceDays; }

    public Integer getActualHearingNoticeDays() { return actualHearingNoticeDays; }
    public void setActualHearingNoticeDays(Integer actualHearingNoticeDays) { this.actualHearingNoticeDays = actualHearingNoticeDays; }

    public Integer getActualJudgmentDeliveryDays() { return actualJudgmentDeliveryDays; }
    public void setActualJudgmentDeliveryDays(Integer actualJudgmentDeliveryDays) { this.actualJudgmentDeliveryDays = actualJudgmentDeliveryDays; }

    public Integer getActualArchiveDays() { return actualArchiveDays; }
    public void setActualArchiveDays(Integer actualArchiveDays) { this.actualArchiveDays = actualArchiveDays; }

    public Boolean getIsDefenseOverdue() { return isDefenseOverdue; }
    public void setIsDefenseOverdue(Boolean isDefenseOverdue) { this.isDefenseOverdue = isDefenseOverdue; }

    public Boolean getIsEvidenceOverdue() { return isEvidenceOverdue; }
    public void setIsEvidenceOverdue(Boolean isEvidenceOverdue) { this.isEvidenceOverdue = isEvidenceOverdue; }

    public Boolean getIsHearingNoticeOverdue() { return isHearingNoticeOverdue; }
    public void setIsHearingNoticeOverdue(Boolean isHearingNoticeOverdue) { this.isHearingNoticeOverdue = isHearingNoticeOverdue; }

    public Boolean getIsJudgmentDeliveryOverdue() { return isJudgmentDeliveryOverdue; }
    public void setIsJudgmentDeliveryOverdue(Boolean isJudgmentDeliveryOverdue) { this.isJudgmentDeliveryOverdue = isJudgmentDeliveryOverdue; }

    public Boolean getIsArchiveOverdue() { return isArchiveOverdue; }
    public void setIsArchiveOverdue(Boolean isArchiveOverdue) { this.isArchiveOverdue = isArchiveOverdue; }

    public BigDecimal getComplianceScore() { return complianceScore; }
    public void setComplianceScore(BigDecimal complianceScore) { this.complianceScore = complianceScore; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }

    @Override
    public String toString() {
        return "CaseTimeLimit{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", filingDate=" + filingDate +
                ", complianceScore=" + complianceScore +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseTimeLimit that = (CaseTimeLimit) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    /**
     * 计算合规评分
     */
    public void calculateComplianceScore() {
        int totalItems = 0;
        int overdueItems = 0;
        
        // 检查辩护期限
        if (isDefenseOverdue != null && isDefenseOverdue) overdueItems++;
        if (statutoryDefenseDays != null && actualDefenseDays != null) totalItems++;
        
        // 检查证据期限
        if (isEvidenceOverdue != null && isEvidenceOverdue) overdueItems++;
        if (statutoryEvidenceDays != null && actualEvidenceDays != null) totalItems++;
        
        // 检查庭审通知
        if (isHearingNoticeOverdue != null && isHearingNoticeOverdue) overdueItems++;
        if (statutoryHearingNoticeDays != null && actualHearingNoticeDays != null) totalItems++;
        
        // 检查判决书送达
        if (isJudgmentDeliveryOverdue != null && isJudgmentDeliveryOverdue) overdueItems++;
        if (statutoryJudgmentDeliveryDays != null && actualJudgmentDeliveryDays != null) totalItems++;
        
        // 检查归档
        if (isArchiveOverdue != null && isArchiveOverdue) overdueItems++;
        if (statutoryArchiveDays != null && actualArchiveDays != null) totalItems++;
        
        if (totalItems == 0) {
            this.complianceScore = BigDecimal.valueOf(100);
            return;
        }
        
        // 计算得分：100 - (逾期数量 * 20)
        double score = 100.0 - (overdueItems * 20.0);
        score = Math.max(0, score); // 最低0分
        this.complianceScore = BigDecimal.valueOf(score);
    }
    
    /**
     * 获取实际截止天数（从立案到归档的总天数）
     */
    public Integer getActualDeadlineDays() {
        if (filingDate == null || archiveDate == null) {
            return null;
        }
        return (int) java.time.temporal.ChronoUnit.DAYS.between(filingDate, archiveDate);
    }
    
    /**
     * 判断是否所有节点都按时完成
     */
    public boolean isAllNodesOnTime() {
        // 如果所有逾期标志都为false，则所有节点都按时完成
        if (isDefenseOverdue != null && isDefenseOverdue) return false;
        if (isEvidenceOverdue != null && isEvidenceOverdue) return false;
        if (isHearingNoticeOverdue != null && isHearingNoticeOverdue) return false;
        if (isJudgmentDeliveryOverdue != null && isJudgmentDeliveryOverdue) return false;
        if (isArchiveOverdue != null && isArchiveOverdue) return false;
        return true;
    }
}
