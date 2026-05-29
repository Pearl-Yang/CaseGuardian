package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case document version entity
 */
@TableName("case_document_version")
public class CaseDocumentVersion {
    // 变更类型常量
    public static final String CHANGE_CREATE = "create";
    public static final String CHANGE_AMEND = "amend";
    public static final String CHANGE_REVISION = "revision";
    
    // 审批状态常量
    public static final String APPROVE_PENDING = "pending";
    public static final String APPROVE_APPROVED = "approved";
    public static final String APPROVE_REJECTED = "rejected";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long caseId;

    private Long documentId;

    private Integer versionNumber;

    private String content;

    private String contentHash;

    private String changeSummary;

    private String changeType;

    private LocalDateTime submitTime;

    private Long submitUserId;

    private String submitUserName;

    private Long previousVersionId;

    private String approveStatus;

    private String approveComment;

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

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public String getChangeSummary() {
        return changeSummary;
    }

    public void setChangeSummary(String changeSummary) {
        this.changeSummary = changeSummary;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(LocalDateTime submitTime) {
        this.submitTime = submitTime;
    }

    public Long getSubmitUserId() {
        return submitUserId;
    }

    public void setSubmitUserId(Long submitUserId) {
        this.submitUserId = submitUserId;
    }

    public String getSubmitUserName() {
        return submitUserName;
    }

    public void setSubmitUserName(String submitUserName) {
        this.submitUserName = submitUserName;
    }

    public Long getPreviousVersionId() {
        return previousVersionId;
    }

    public void setPreviousVersionId(Long previousVersionId) {
        this.previousVersionId = previousVersionId;
    }

    public String getApproveStatus() {
        return approveStatus;
    }

    public void setApproveStatus(String approveStatus) {
        this.approveStatus = approveStatus;
    }

    public String getApproveComment() {
        return approveComment;
    }

    public void setApproveComment(String approveComment) {
        this.approveComment = approveComment;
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
        return "CaseDocumentVersion{" +
                "id=" + id +
                ", documentId=" + documentId +
                ", versionNumber=" + versionNumber +
                ", contentHash='" + contentHash + '\'' +
                ", changeSummary='" + changeSummary + '\'' +
                ", changeType='" + changeType + '\'' +
                ", submitTime=" + submitTime +
                ", submitUserId=" + submitUserId +
                ", submitUserName='" + submitUserName + '\'' +
                ", previousVersionId=" + previousVersionId +
                ", approveStatus='" + approveStatus + '\'' +
                ", approveComment='" + approveComment + '\'' +
                ", createTime=" + createTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseDocumentVersion that = (CaseDocumentVersion) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
