package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case summary entity
 */
@TableName("case_summary")
public class CaseSummary {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_name")
    private String caseName;

    @TableField("case_type")
    private String caseType;

    @TableField("overall_score")
    private Integer overallScore;

    @TableField("evaluation_level")
    private String evaluationLevel;

    @TableField("ai_summary")
    private String aiSummary;

    @TableField("procedure_score")
    private Integer procedureScore;

    @TableField("fact_score")
    private Integer factScore;

    @TableField("law_score")
    private Integer lawScore;

    @TableField("document_score")
    private Integer documentScore;

    @TableField("efficiency_days")
    private Integer efficiencyDays;

    @TableField("complexity")
    private String complexity;

    @TableField("dispute_focus")
    private String disputeFocus;

    @TableField("key_evidence")
    private String keyEvidence;

    @TableField("applicable_laws")
    private String applicableLaws;

    @TableField("risk_points")
    private String riskPoints;

    @TableField("highlights")
    private String highlights;

    @TableField("improvement_suggestions")
    private String improvementSuggestions;

    @TableField("comparison_with_peers")
    private String comparisonWithPeers;

    @TableField("time_statistics")
    private String timeStatistics;

    @TableField("ai_model_version")
    private String aiModelVersion;

    @TableField("generated_time")
    private LocalDateTime generatedTime;

    @TableField("status")
    private String status;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_name")
    private String handlerName;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore) {
        this.overallScore = overallScore;
    }

    public String getEvaluationLevel() {
        return evaluationLevel;
    }

    public void setEvaluationLevel(String evaluationLevel) {
        this.evaluationLevel = evaluationLevel;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public Integer getProcedureScore() {
        return procedureScore;
    }

    public void setProcedureScore(Integer procedureScore) {
        this.procedureScore = procedureScore;
    }

    public Integer getFactScore() {
        return factScore;
    }

    public void setFactScore(Integer factScore) {
        this.factScore = factScore;
    }

    public Integer getLawScore() {
        return lawScore;
    }

    public void setLawScore(Integer lawScore) {
        this.lawScore = lawScore;
    }

    public Integer getDocumentScore() {
        return documentScore;
    }

    public void setDocumentScore(Integer documentScore) {
        this.documentScore = documentScore;
    }

    public Integer getEfficiencyDays() {
        return efficiencyDays;
    }

    public void setEfficiencyDays(Integer efficiencyDays) {
        this.efficiencyDays = efficiencyDays;
    }

    public String getComplexity() {
        return complexity;
    }

    public void setComplexity(String complexity) {
        this.complexity = complexity;
    }

    public String getDisputeFocus() {
        return disputeFocus;
    }

    public void setDisputeFocus(String disputeFocus) {
        this.disputeFocus = disputeFocus;
    }

    public String getKeyEvidence() {
        return keyEvidence;
    }

    public void setKeyEvidence(String keyEvidence) {
        this.keyEvidence = keyEvidence;
    }

    public String getApplicableLaws() {
        return applicableLaws;
    }

    public void setApplicableLaws(String applicableLaws) {
        this.applicableLaws = applicableLaws;
    }

    public String getRiskPoints() {
        return riskPoints;
    }

    public void setRiskPoints(String riskPoints) {
        this.riskPoints = riskPoints;
    }

    public String getHighlights() {
        return highlights;
    }

    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }

    public String getImprovementSuggestions() {
        return improvementSuggestions;
    }

    public void setImprovementSuggestions(String improvementSuggestions) {
        this.improvementSuggestions = improvementSuggestions;
    }

    public String getComparisonWithPeers() {
        return comparisonWithPeers;
    }

    public void setComparisonWithPeers(String comparisonWithPeers) {
        this.comparisonWithPeers = comparisonWithPeers;
    }

    public String getTimeStatistics() {
        return timeStatistics;
    }

    public void setTimeStatistics(String timeStatistics) {
        this.timeStatistics = timeStatistics;
    }

    public String getAiModelVersion() {
        return aiModelVersion;
    }

    public void setAiModelVersion(String aiModelVersion) {
        this.aiModelVersion = aiModelVersion;
    }

    public LocalDateTime getGeneratedTime() {
        return generatedTime;
    }

    public void setGeneratedTime(LocalDateTime generatedTime) {
        this.generatedTime = generatedTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "CaseSummary{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", caseType='" + caseType + '\'' +
                ", overallScore=" + overallScore +
                ", evaluationLevel='" + evaluationLevel + '\'' +
                ", procedureScore=" + procedureScore +
                ", factScore=" + factScore +
                ", lawScore=" + lawScore +
                ", documentScore=" + documentScore +
                ", efficiencyDays=" + efficiencyDays +
                ", complexity='" + complexity + '\'' +
                ", disputeFocus='" + disputeFocus + '\'' +
                ", keyEvidence='" + keyEvidence + '\'' +
                ", applicableLaws='" + applicableLaws + '\'' +
                ", riskPoints='" + riskPoints + '\'' +
                ", highlights='" + highlights + '\'' +
                ", improvementSuggestions='" + improvementSuggestions + '\'' +
                ", comparisonWithPeers='" + comparisonWithPeers + '\'' +
                ", timeStatistics='" + timeStatistics + '\'' +
                ", aiModelVersion='" + aiModelVersion + '\'' +
                ", generatedTime=" + generatedTime +
                ", status='" + status + '\'' +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseSummary that = (CaseSummary) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
