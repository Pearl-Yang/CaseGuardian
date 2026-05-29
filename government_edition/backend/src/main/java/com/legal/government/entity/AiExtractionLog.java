package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * AI extraction log entity
 */
@TableName("ai_extraction_log")
public class AiExtractionLog {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private String taskId;

    @TableField("llm_model")
    private String llmModel;

    @TableField("llm_provider")
    private String llmProvider;

    @TableField("total_tokens")
    private Integer totalTokens;

    @TableField("extraction_mode")
    private String extractionMode;

    @TableField("extraction_details")
    private String extractionDetails;

    @TableField("total_duration_ms")
    private Integer totalDurationMs;

    @TableField("case_id")
    private Long caseId;

    @TableField("document_id")
    private Long documentId;

    @TableField("extraction_type")
    private String extractionType;

    @TableField("field_name")
    private String fieldName;

    @TableField("raw_value")
    private String rawValue;

    @TableField("normalized_value")
    private String normalizedValue;

    @TableField("extraction_method")
    private String extractionMethod;

    @TableField("confidence")
    private Double confidence;

    @TableField("is_verified")
    private Boolean isVerified;

    @TableField("verified_by")
    private String verifiedBy;

    @TableField("verified_at")
    private LocalDateTime verifiedAt;

    @TableField("remark")
    private String remark;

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

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getLlmModel() {
        return llmModel;
    }

    public void setLlmModel(String llmModel) {
        this.llmModel = llmModel;
    }

    public String getLlmProvider() {
        return llmProvider;
    }

    public void setLlmProvider(String llmProvider) {
        this.llmProvider = llmProvider;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(Integer totalTokens) {
        this.totalTokens = totalTokens;
    }

    public String getExtractionMode() {
        return extractionMode;
    }

    public void setExtractionMode(String extractionMode) {
        this.extractionMode = extractionMode;
    }

    public String getExtractionDetails() {
        return extractionDetails;
    }

    public void setExtractionDetails(String extractionDetails) {
        this.extractionDetails = extractionDetails;
    }

    public Integer getTotalDurationMs() {
        return totalDurationMs;
    }

    public void setTotalDurationMs(Integer totalDurationMs) {
        this.totalDurationMs = totalDurationMs;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getExtractionType() {
        return extractionType;
    }

    public void setExtractionType(String extractionType) {
        this.extractionType = extractionType;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public String getNormalizedValue() {
        return normalizedValue;
    }

    public void setNormalizedValue(String normalizedValue) {
        this.normalizedValue = normalizedValue;
    }

    public String getExtractionMethod() {
        return extractionMethod;
    }

    public void setExtractionMethod(String extractionMethod) {
        this.extractionMethod = extractionMethod;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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
        return "AiExtractionLog{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", documentId=" + documentId +
                ", extractionType='" + extractionType + '\'' +
                ", fieldName='" + fieldName + '\'' +
                ", rawValue='" + rawValue + '\'' +
                ", normalizedValue='" + normalizedValue + '\'' +
                ", extractionMethod='" + extractionMethod + '\'' +
                ", confidence=" + confidence +
                ", isVerified=" + isVerified +
                ", verifiedBy='" + verifiedBy + '\'' +
                ", verifiedAt=" + verifiedAt +
                ", remark='" + remark + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AiExtractionLog that = (AiExtractionLog) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
