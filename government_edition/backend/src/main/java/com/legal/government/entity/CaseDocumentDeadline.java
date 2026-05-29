package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 案件文书提交期限实体
 * 用于记录案件文书提交的法定/约定期限
 */
@TableName("case_document_deadline")
public class CaseDocumentDeadline {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_OVERDUE = "OVERDUE";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_name")
    private String caseName;

    @TableField("document_type")
    private String documentType;

    @TableField("document_name")
    private String documentName;

    @TableField("legal_deadline_days")
    private Integer legalDeadlineDays;

    @TableField("legal_deadline_start")
    private String legalDeadlineStart;

    @TableField("deadline_date")
    private LocalDate deadlineDate;

    @TableField("remind_ahead_days")
    private Integer remindAheadDays;

    @TableField("first_remind_sent")
    private Boolean firstRemindSent;

    @TableField("first_remind_time")
    private LocalDateTime firstRemindTime;

    @TableField("second_remind_sent")
    private Boolean secondRemindSent;

    @TableField("second_remind_time")
    private LocalDateTime secondRemindTime;

    @TableField("status")
    private String status;

    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_name")
    private String handlerName;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getter and Setter methods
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

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public Integer getLegalDeadlineDays() {
        return legalDeadlineDays;
    }

    public void setLegalDeadlineDays(Integer legalDeadlineDays) {
        this.legalDeadlineDays = legalDeadlineDays;
    }

    public String getLegalDeadlineStart() {
        return legalDeadlineStart;
    }

    public void setLegalDeadlineStart(String legalDeadlineStart) {
        this.legalDeadlineStart = legalDeadlineStart;
    }

    public LocalDate getDeadlineDate() {
        return deadlineDate;
    }

    public void setDeadlineDate(LocalDate deadlineDate) {
        this.deadlineDate = deadlineDate;
    }

    public Integer getRemindAheadDays() {
        return remindAheadDays;
    }

    public void setRemindAheadDays(Integer remindAheadDays) {
        this.remindAheadDays = remindAheadDays;
    }

    public Boolean getFirstRemindSent() {
        return firstRemindSent;
    }

    public void setFirstRemindSent(Boolean firstRemindSent) {
        this.firstRemindSent = firstRemindSent;
    }

    public LocalDateTime getFirstRemindTime() {
        return firstRemindTime;
    }

    public void setFirstRemindTime(LocalDateTime firstRemindTime) {
        this.firstRemindTime = firstRemindTime;
    }

    public Boolean getSecondRemindSent() {
        return secondRemindSent;
    }

    public void setSecondRemindSent(Boolean secondRemindSent) {
        this.secondRemindSent = secondRemindSent;
    }

    public LocalDateTime getSecondRemindTime() {
        return secondRemindTime;
    }

    public void setSecondRemindTime(LocalDateTime secondRemindTime) {
        this.secondRemindTime = secondRemindTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(LocalDateTime submitTime) {
        this.submitTime = submitTime;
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

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "CaseDocumentDeadline{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", documentType='" + documentType + '\'' +
                ", documentName='" + documentName + '\'' +
                ", deadlineDate=" + deadlineDate +
                ", status='" + status + '\'' +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseDocumentDeadline that = (CaseDocumentDeadline) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
