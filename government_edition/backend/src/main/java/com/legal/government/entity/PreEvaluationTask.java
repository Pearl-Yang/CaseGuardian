package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pre-evaluation task entity
 */
@TableName("pre_evaluation_task")
public class PreEvaluationTask {
    
    // 状态常量
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    
    // 获取问题列表（从报告内容解析）
    public String getIssues() {
        if (totalIssues == null || totalIssues == 0) {
            return "无问题";
        }
        return String.format("共%d个问题（严重:%d, 主要:%d, 次要:%d）", 
                totalIssues, criticalIssues, majorIssues, minorIssues);
    }
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("task_no")
    private String taskNo;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_name")
    private String caseName;

    @TableField("case_type")
    private String caseType;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_name")
    private String handlerName;

    @TableField("status")
    private String status;

    @TableField("evaluation_type")
    private String evaluationType;

    @TableField("trigger_type")
    private String triggerType;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("duration_seconds")
    private Integer durationSeconds;

    @TableField("total_score")
    private BigDecimal totalScore;

    @TableField("procedure_score")
    private BigDecimal procedureScore;

    @TableField("document_score")
    private BigDecimal documentScore;

    @TableField("evidence_score")
    private BigDecimal evidenceScore;

    @TableField("law_score")
    private BigDecimal lawScore;

    @TableField("efficiency_score")
    private BigDecimal efficiencyScore;

    @TableField("total_issues")
    private Integer totalIssues;

    @TableField("critical_issues")
    private Integer criticalIssues;

    @TableField("major_issues")
    private Integer majorIssues;

    @TableField("minor_issues")
    private Integer minorIssues;

    @TableField("risk_level")
    private String riskLevel;

    @TableField("is_need_manual_review")
    private Boolean isNeedManualReview;

    @TableField("manual_review_remark")
    private String manualReviewRemark;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("review_time")
    private LocalDateTime reviewTime;

    @TableField("report_content")
    private String reportContent;

    @TableField("ai_model_version")
    private String aiModelVersion;

    @TableField("error_message")
    private String errorMessage;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getCaseNo() {
        return caseNo;
    }

    public void setCaseNo(String caseNo) {
        this.caseNo = caseNo;
    }

    public String getCaseName() {
        return caseName;
    }

    public void setCaseName(String caseName) {
        this.caseName = caseName;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public Long getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Long handlerId) {
        this.handlerId = handlerId;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEvaluationType() {
        return evaluationType;
    }

    public void setEvaluationType(String evaluationType) {
        this.evaluationType = evaluationType;
    }

    public String getTriggerType() {
        return triggerType;
    }

    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getProcedureScore() {
        return procedureScore;
    }

    public void setProcedureScore(BigDecimal procedureScore) {
        this.procedureScore = procedureScore;
    }

    public BigDecimal getDocumentScore() {
        return documentScore;
    }

    public void setDocumentScore(BigDecimal documentScore) {
        this.documentScore = documentScore;
    }

    public BigDecimal getEvidenceScore() {
        return evidenceScore;
    }

    public void setEvidenceScore(BigDecimal evidenceScore) {
        this.evidenceScore = evidenceScore;
    }

    public BigDecimal getLawScore() {
        return lawScore;
    }

    public void setLawScore(BigDecimal lawScore) {
        this.lawScore = lawScore;
    }

    public BigDecimal getEfficiencyScore() {
        return efficiencyScore;
    }

    public void setEfficiencyScore(BigDecimal efficiencyScore) {
        this.efficiencyScore = efficiencyScore;
    }

    public Integer getTotalIssues() {
        return totalIssues;
    }

    public void setTotalIssues(Integer totalIssues) {
        this.totalIssues = totalIssues;
    }

    public Integer getCriticalIssues() {
        return criticalIssues;
    }

    public void setCriticalIssues(Integer criticalIssues) {
        this.criticalIssues = criticalIssues;
    }

    public Integer getMajorIssues() {
        return majorIssues;
    }

    public void setMajorIssues(Integer majorIssues) {
        this.majorIssues = majorIssues;
    }

    public Integer getMinorIssues() {
        return minorIssues;
    }

    public void setMinorIssues(Integer minorIssues) {
        this.minorIssues = minorIssues;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Boolean getIsNeedManualReview() {
        return isNeedManualReview;
    }

    public void setIsNeedManualReview(Boolean isNeedManualReview) {
        this.isNeedManualReview = isNeedManualReview;
    }

    public String getManualReviewRemark() {
        return manualReviewRemark;
    }

    public void setManualReviewRemark(String manualReviewRemark) {
        this.manualReviewRemark = manualReviewRemark;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
    }

    public String getReportContent() {
        return reportContent;
    }

    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }

    public String getAiModelVersion() {
        return aiModelVersion;
    }

    public void setAiModelVersion(String aiModelVersion) {
        this.aiModelVersion = aiModelVersion;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "PreEvaluationTask{" +
                "id=" + id +
                ", taskNo='" + taskNo + '\'' +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", caseType='" + caseType + '\'' +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                ", status='" + status + '\'' +
                ", evaluationType='" + evaluationType + '\'' +
                ", triggerType='" + triggerType + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", durationSeconds=" + durationSeconds +
                ", totalScore=" + totalScore +
                ", procedureScore=" + procedureScore +
                ", documentScore=" + documentScore +
                ", evidenceScore=" + evidenceScore +
                ", lawScore=" + lawScore +
                ", efficiencyScore=" + efficiencyScore +
                ", totalIssues=" + totalIssues +
                ", criticalIssues=" + criticalIssues +
                ", majorIssues=" + majorIssues +
                ", minorIssues=" + minorIssues +
                ", riskLevel='" + riskLevel + '\'' +
                ", isNeedManualReview=" + isNeedManualReview +
                ", reviewerId=" + reviewerId +
                ", reviewTime=" + reviewTime +
                ", aiModelVersion='" + aiModelVersion + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PreEvaluationTask that = (PreEvaluationTask) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
