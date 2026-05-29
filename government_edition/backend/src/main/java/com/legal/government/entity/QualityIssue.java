package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Quality issue entity
 */
@TableName("quality_issue")
public class QualityIssue {
    
    // 状态常量
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_IGNORED = "IGNORED";
    public static final String STATUS_CLOSED = "CLOSED";
    
    // 问题等级常量
    public static final String LEVEL_ERROR = "ERROR";
    public static final String LEVEL_WARNING = "WARNING";
    public static final String LEVEL_INFO = "INFO";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("case_id")
    private Long caseId;

    @TableField("rule_id")
    private Long ruleId;

    @TableField("issue_code")
    private String issueCode;

    @TableField("document_id")
    private Long documentId;

    @TableField("document_type")
    private String documentType;

    @TableField("issue_level")
    private String issueLevel;

    @TableField("issue_category")
    private String issueCategory;

    @TableField("issue_description")
    private String issueDescription;

    @TableField("document_position")
    private String documentPosition;

    @TableField("evidence_location")
    private String evidenceLocation;

    @TableField("suggestion")
    private String suggestion;

    @TableField("legal_basis")
    private String legalBasis;

    @TableField("rule_reference")
    private String ruleReference;

    @TableField("is_auto_detected")
    private Boolean isAutoDetected;

    @TableField("detection_method")
    private String detectionMethod;

    @TableField("confidence_score")
    private BigDecimal confidenceScore;

    @TableField("status")
    private String status;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_remark")
    private String handlerRemark;

    @TableField("resolve_time")
    private LocalDateTime resolveTime;

    @TableField("is_ignored")
    private Boolean isIgnored;

    @TableField("ignore_reason")
    private String ignoreReason;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Boolean deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }

    public String getIssueCode() { return issueCode; }
    public void setIssueCode(String issueCode) { this.issueCode = issueCode; }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public String getIssueLevel() { return issueLevel; }
    public void setIssueLevel(String issueLevel) { this.issueLevel = issueLevel; }

    public String getIssueCategory() { return issueCategory; }
    public void setIssueCategory(String issueCategory) { this.issueCategory = issueCategory; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }

    public String getDocumentPosition() { return documentPosition; }
    public void setDocumentPosition(String documentPosition) { this.documentPosition = documentPosition; }

    public String getEvidenceLocation() { return evidenceLocation; }
    public void setEvidenceLocation(String evidenceLocation) { this.evidenceLocation = evidenceLocation; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }

    public String getRuleReference() { return ruleReference; }
    public void setRuleReference(String ruleReference) { this.ruleReference = ruleReference; }

    public Boolean getIsAutoDetected() { return isAutoDetected; }
    public void setIsAutoDetected(Boolean isAutoDetected) { this.isAutoDetected = isAutoDetected; }

    public String getDetectionMethod() { return detectionMethod; }
    public void setDetectionMethod(String detectionMethod) { this.detectionMethod = detectionMethod; }

    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }

    public String getHandlerRemark() { return handlerRemark; }
    public void setHandlerRemark(String handlerRemark) { this.handlerRemark = handlerRemark; }

    public LocalDateTime getResolveTime() { return resolveTime; }
    public void setResolveTime(LocalDateTime resolveTime) { this.resolveTime = resolveTime; }

    public Boolean getIsIgnored() { return isIgnored; }
    public void setIsIgnored(Boolean isIgnored) { this.isIgnored = isIgnored; }

    public String getIgnoreReason() { return ignoreReason; }
    public void setIgnoreReason(String ignoreReason) { this.ignoreReason = ignoreReason; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }
}
