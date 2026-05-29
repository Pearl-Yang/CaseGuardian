package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Card fill record entity
 */
@TableName("card_fill_record")
public class CardFillRecord {
    
    // 状态常量
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_AUTO_FILLED = "AUTO_FILLED";
    public static final String STATUS_MANUAL_FILLED = "MANUAL_FILLED";
    public static final String STATUS_REVIEWING = "REVIEWING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_REJECTED = "REJECTED";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_name")
    private String caseName;

    @TableField("document_id")
    private Long documentId;

    @TableField("document_type")
    private String documentType;

    @TableField("filled_data")
    private String filledData;

    @TableField("filled_data_formatted")
    private String filledDataFormatted;

    @TableField("confidence_scores")
    private String confidenceScores;

    @TableField("total_cards")
    private Integer totalCards;

    @TableField("auto_fill_count")
    private Integer autoFillCount;

    @TableField("manual_fill_count")
    private Integer manualFillCount;

    @TableField("auto_fill_rate")
    private BigDecimal autoFillRate;

    @TableField("avg_confidence")
    private BigDecimal avgConfidence;

    @TableField("status")
    private String status;

    @TableField("status_remark")
    private String statusRemark;

    @TableField("reviewed_by")
    private String reviewedBy;

    @TableField("reviewed_at")
    private LocalDateTime reviewedAt;

    @TableField("review_comment")
    private String reviewComment;

    @TableField("version")
    private Integer version;

    @TableField("previous_version")
    private Integer previousVersion;

    @TableField("change_log")
    private String changeLog;

    @TableField("has_low_confidence")
    private Boolean hasLowConfidence;

    @TableField("low_confidence_fields")
    private String lowConfidenceFields;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public String getFilledData() { return filledData; }
    public void setFilledData(String filledData) { this.filledData = filledData; }

    public String getFilledDataFormatted() { return filledDataFormatted; }
    public void setFilledDataFormatted(String filledDataFormatted) { this.filledDataFormatted = filledDataFormatted; }

    public String getConfidenceScores() { return confidenceScores; }
    public void setConfidenceScores(String confidenceScores) { this.confidenceScores = confidenceScores; }

    public Integer getTotalCards() { return totalCards; }
    public void setTotalCards(Integer totalCards) { this.totalCards = totalCards; }

    public Integer getAutoFillCount() { return autoFillCount; }
    public void setAutoFillCount(Integer autoFillCount) { this.autoFillCount = autoFillCount; }

    public Integer getManualFillCount() { return manualFillCount; }
    public void setManualFillCount(Integer manualFillCount) { this.manualFillCount = manualFillCount; }

    public BigDecimal getAutoFillRate() { return autoFillRate; }
    public void setAutoFillRate(BigDecimal autoFillRate) { this.autoFillRate = autoFillRate; }

    public BigDecimal getAvgConfidence() { return avgConfidence; }
    public void setAvgConfidence(BigDecimal avgConfidence) { this.avgConfidence = avgConfidence; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusRemark() { return statusRemark; }
    public void setStatusRemark(String statusRemark) { this.statusRemark = statusRemark; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public Integer getPreviousVersion() { return previousVersion; }
    public void setPreviousVersion(Integer previousVersion) { this.previousVersion = previousVersion; }

    public String getChangeLog() { return changeLog; }
    public void setChangeLog(String changeLog) { this.changeLog = changeLog; }

    public Boolean getHasLowConfidence() { return hasLowConfidence; }
    public void setHasLowConfidence(Boolean hasLowConfidence) { this.hasLowConfidence = hasLowConfidence; }

    public String getLowConfidenceFields() { return lowConfidenceFields; }
    public void setLowConfidenceFields(String lowConfidenceFields) { this.lowConfidenceFields = lowConfidenceFields; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
