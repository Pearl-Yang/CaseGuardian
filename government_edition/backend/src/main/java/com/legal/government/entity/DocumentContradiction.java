package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Document contradiction entity
 */
@TableName("document_contradiction")
public class DocumentContradiction {
    // 状态常量
    public static final String STATUS_DETECTED = "detected";
    public static final String STATUS_REVIEWING = "reviewing";
    public static final String STATUS_RESOLVED = "resolved";
    public static final String STATUS_IGNORED = "ignored";
    
    // 检测方式常量
    public static final String DETECTED_AUTO = "auto";
    public static final String DETECTED_MANUAL = "manual";
    
    // 严重性常量
    public static final String SEVERITY_ERROR = "error";
    public static final String SEVERITY_WARNING = "warning";
    public static final String SEVERITY_INFO = "info";
    
    // 矛盾类型常量
    public static final String TYPE_AMOUNT = "amount";
    public static final String TYPE_DATE = "date";
    public static final String TYPE_PARTY = "party";
    public static final String TYPE_LOCATION = "location";
    public static final String TYPE_CRIME = "crime";        // 罪名矛盾
    public static final String TYPE_EVIDENCE = "evidence";  // 证据矛盾
    public static final String TYPE_OTHER = "other";
    
    // 矛盾类型名称映射
    public static final Map<String, String> TYPE_NAMES = new java.util.HashMap<>();
    static {
        TYPE_NAMES.put(TYPE_AMOUNT, "金额矛盾");
        TYPE_NAMES.put(TYPE_DATE, "日期矛盾");
        TYPE_NAMES.put(TYPE_PARTY, "当事人矛盾");
        TYPE_NAMES.put(TYPE_LOCATION, "地点矛盾");
        TYPE_NAMES.put(TYPE_CRIME, "罪名矛盾");
        TYPE_NAMES.put(TYPE_EVIDENCE, "证据矛盾");
        TYPE_NAMES.put(TYPE_OTHER, "其他矛盾");
    }
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long caseId;

    @TableField("detail")
    private String detail;

    private Long documentId1;

    private Long versionId1;

    private Long documentId2;

    private Long versionId2;

    private String contradictionType;

    private String contradictionContent;

    private String contradictionLocation1;

    private String contradictionLocation2;

    private String severity;

    private String status;

    private String reviewComment;

    private String detectedBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public Long getDocumentId1() {
        return documentId1;
    }

    public void setDocumentId1(Long documentId1) {
        this.documentId1 = documentId1;
    }

    public Long getVersionId1() {
        return versionId1;
    }

    public void setVersionId1(Long versionId1) {
        this.versionId1 = versionId1;
    }

    public Long getDocumentId2() {
        return documentId2;
    }

    public void setDocumentId2(Long documentId2) {
        this.documentId2 = documentId2;
    }

    public Long getVersionId2() {
        return versionId2;
    }

    public void setVersionId2(Long versionId2) {
        this.versionId2 = versionId2;
    }

    public String getContradictionType() {
        return contradictionType;
    }

    public void setContradictionType(String contradictionType) {
        this.contradictionType = contradictionType;
    }

    public String getContradictionContent() {
        return contradictionContent;
    }

    public void setContradictionContent(String contradictionContent) {
        this.contradictionContent = contradictionContent;
    }

    public String getContradictionLocation1() {
        return contradictionLocation1;
    }

    public void setContradictionLocation1(String contradictionLocation1) {
        this.contradictionLocation1 = contradictionLocation1;
    }

    public String getContradictionLocation2() {
        return contradictionLocation2;
    }

    public void setContradictionLocation2(String contradictionLocation2) {
        this.contradictionLocation2 = contradictionLocation2;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }

    public String getDetectedBy() {
        return detectedBy;
    }

    public void setDetectedBy(String detectedBy) {
        this.detectedBy = detectedBy;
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
        return "DocumentContradiction{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", documentId1=" + documentId1 +
                ", versionId1=" + versionId1 +
                ", documentId2=" + documentId2 +
                ", versionId2=" + versionId2 +
                ", contradictionType='" + contradictionType + '\'' +
                ", contradictionContent='" + contradictionContent + '\'' +
                ", contradictionLocation1='" + contradictionLocation1 + '\'' +
                ", contradictionLocation2='" + contradictionLocation2 + '\'' +
                ", severity='" + severity + '\'' +
                ", status='" + status + '\'' +
                ", reviewComment='" + reviewComment + '\'' +
                ", detectedBy='" + detectedBy + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentContradiction that = (DocumentContradiction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
