package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Assessment detail entity
 */
@TableName("assessment_detail")
public class AssessmentDetail {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long assessmentId;

    private Long caseId;

    private String caseNo;

    private String caseName;

    private String caseType;

    private BigDecimal caseCountScore;

    private BigDecimal completionScore;

    private BigDecimal timeLimitScore;

    private BigDecimal documentScore;

    private BigDecimal processScore;

    private BigDecimal archiveScore;

    private BigDecimal totalScore;

    private LocalDate caseStartDate;

    private LocalDate caseEndDate;

    private Integer statutoryDeadlineDays;

    private Integer actualDeadlineDays;

    private Boolean isOverdue;

    private Boolean isArchived;

    private Integer archiveDays;

    private Boolean isArchiveOverdue;

    private String missingNodes;

    private Integer missingNodesCount;

    private Boolean allNodesComplete;

    private Integer documentCount;

    private BigDecimal documentQualityScore;

    private String remark;

    private LocalDateTime createdTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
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

    public BigDecimal getCaseCountScore() {
        return caseCountScore;
    }

    public void setCaseCountScore(BigDecimal caseCountScore) {
        this.caseCountScore = caseCountScore;
    }

    public BigDecimal getCompletionScore() {
        return completionScore;
    }

    public void setCompletionScore(BigDecimal completionScore) {
        this.completionScore = completionScore;
    }

    public BigDecimal getTimeLimitScore() {
        return timeLimitScore;
    }

    public void setTimeLimitScore(BigDecimal timeLimitScore) {
        this.timeLimitScore = timeLimitScore;
    }

    public BigDecimal getDocumentScore() {
        return documentScore;
    }

    public void setDocumentScore(BigDecimal documentScore) {
        this.documentScore = documentScore;
    }

    public BigDecimal getProcessScore() {
        return processScore;
    }

    public void setProcessScore(BigDecimal processScore) {
        this.processScore = processScore;
    }

    public BigDecimal getArchiveScore() {
        return archiveScore;
    }

    public void setArchiveScore(BigDecimal archiveScore) {
        this.archiveScore = archiveScore;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public LocalDate getCaseStartDate() {
        return caseStartDate;
    }

    public void setCaseStartDate(LocalDate caseStartDate) {
        this.caseStartDate = caseStartDate;
    }

    public LocalDate getCaseEndDate() {
        return caseEndDate;
    }

    public void setCaseEndDate(LocalDate caseEndDate) {
        this.caseEndDate = caseEndDate;
    }

    public Integer getStatutoryDeadlineDays() {
        return statutoryDeadlineDays;
    }

    public void setStatutoryDeadlineDays(Integer statutoryDeadlineDays) {
        this.statutoryDeadlineDays = statutoryDeadlineDays;
    }

    public Integer getActualDeadlineDays() {
        return actualDeadlineDays;
    }

    public void setActualDeadlineDays(Integer actualDeadlineDays) {
        this.actualDeadlineDays = actualDeadlineDays;
    }

    public Boolean getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Boolean getIsArchived() {
        return isArchived;
    }

    public void setIsArchived(Boolean isArchived) {
        this.isArchived = isArchived;
    }

    public Integer getArchiveDays() {
        return archiveDays;
    }

    public void setArchiveDays(Integer archiveDays) {
        this.archiveDays = archiveDays;
    }

    public Boolean getIsArchiveOverdue() {
        return isArchiveOverdue;
    }

    public void setIsArchiveOverdue(Boolean isArchiveOverdue) {
        this.isArchiveOverdue = isArchiveOverdue;
    }

    public String getMissingNodes() {
        return missingNodes;
    }

    public void setMissingNodes(String missingNodes) {
        this.missingNodes = missingNodes;
    }

    public Integer getMissingNodesCount() {
        return missingNodesCount;
    }

    public void setMissingNodesCount(Integer missingNodesCount) {
        this.missingNodesCount = missingNodesCount;
    }

    public Boolean getAllNodesComplete() {
        return allNodesComplete;
    }

    public void setAllNodesComplete(Boolean allNodesComplete) {
        this.allNodesComplete = allNodesComplete;
    }

    public Integer getDocumentCount() {
        return documentCount;
    }

    public void setDocumentCount(Integer documentCount) {
        this.documentCount = documentCount;
    }

    public BigDecimal getDocumentQualityScore() {
        return documentQualityScore;
    }

    public void setDocumentQualityScore(BigDecimal documentQualityScore) {
        this.documentQualityScore = documentQualityScore;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
    
    /**
     * 计算总分
     */
    public BigDecimal calculateTotalScore() {
        BigDecimal total = BigDecimal.ZERO;
        if (caseCountScore != null) total = total.add(caseCountScore);
        if (completionScore != null) total = total.add(completionScore);
        if (timeLimitScore != null) total = total.add(timeLimitScore);
        if (documentScore != null) total = total.add(documentScore);
        if (processScore != null) total = total.add(processScore);
        if (archiveScore != null) total = total.add(archiveScore);
        this.totalScore = total;
        return total;
    }

    @Override
    public String toString() {
        return "AssessmentDetail{" +
                "id=" + id +
                ", assessmentId=" + assessmentId +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", caseType='" + caseType + '\'' +
                ", caseCountScore=" + caseCountScore +
                ", completionScore=" + completionScore +
                ", timeLimitScore=" + timeLimitScore +
                ", documentScore=" + documentScore +
                ", processScore=" + processScore +
                ", archiveScore=" + archiveScore +
                ", caseStartDate=" + caseStartDate +
                ", caseEndDate=" + caseEndDate +
                ", statutoryDeadlineDays=" + statutoryDeadlineDays +
                ", actualDeadlineDays=" + actualDeadlineDays +
                ", isOverdue=" + isOverdue +
                ", isArchived=" + isArchived +
                ", archiveDays=" + archiveDays +
                ", isArchiveOverdue=" + isArchiveOverdue +
                ", missingNodes='" + missingNodes + '\'' +
                ", missingNodesCount=" + missingNodesCount +
                ", allNodesComplete=" + allNodesComplete +
                ", documentCount=" + documentCount +
                ", documentQualityScore=" + documentQualityScore +
                ", remark='" + remark + '\'' +
                ", createdTime=" + createdTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssessmentDetail that = (AssessmentDetail) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
