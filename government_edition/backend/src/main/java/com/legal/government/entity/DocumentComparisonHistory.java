package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Document comparison history entity
 */
@TableName("document_comparison_history")
public class DocumentComparisonHistory {
    public static final String TYPE_SEQUENTIAL = "sequential";
    public static final String TYPE_ARBITRARY = "arbitrary";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long caseId;

    private Long documentId;

    private Integer versionFrom;

    private Integer versionTo;

    private String comparisonType;

    private Long userId;

    private LocalDateTime createTime;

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

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Integer getVersionFrom() {
        return versionFrom;
    }

    public void setVersionFrom(Integer versionFrom) {
        this.versionFrom = versionFrom;
    }

    public Integer getVersionTo() {
        return versionTo;
    }

    public void setVersionTo(Integer versionTo) {
        this.versionTo = versionTo;
    }

    public String getComparisonType() {
        return comparisonType;
    }

    public void setComparisonType(String comparisonType) {
        this.comparisonType = comparisonType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "DocumentComparisonHistory{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", documentId=" + documentId +
                ", versionFrom=" + versionFrom +
                ", versionTo=" + versionTo +
                ", comparisonType='" + comparisonType + '\'' +
                ", userId=" + userId +
                ", createTime=" + createTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentComparisonHistory that = (DocumentComparisonHistory) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
