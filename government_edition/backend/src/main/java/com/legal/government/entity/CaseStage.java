package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case stage entity
 */
@TableName("case_stage")
public class CaseStage {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_OVERDUE = "OVERDUE";

    public static final String STAGE_FILING = "FILING";
    public static final String STAGE_PRE_TRIAL = "PRE_TRIAL";
    public static final String STAGE_TRIAL = "TRIAL";
    public static final String STAGE_JUDGMENT = "JUDGMENT";
    public static final String STAGE_APPEAL = "APPEAL";
    public static final String STAGE_EXECUTION = "EXECUTION";
    public static final String STAGE_CLOSED = "CLOSED";

    public static final String CASE_TYPE_CIVIL = "CIVIL";
    public static final String CASE_TYPE_CRIMINAL = "CRIMINAL";
    public static final String CASE_TYPE_ADMINISTRATIVE = "ADMINISTRATIVE";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("stage_code")
    private String stageCode;

    @TableField("stage_name")
    private String stageName;

    @TableField("stage_order")
    private Integer stageOrder;

    @TableField("case_type")
    private String caseType;

    @TableField("legal_deadline_days")
    private Integer legalDeadlineDays;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;
    
    @TableField("start_time")
    private LocalDateTime startTime;
    
    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;

    @TableField("self_check_status")
    private String selfCheckStatus;

    @TableField("self_check_time")
    private LocalDateTime selfCheckTime;

    @TableField("self_checker_id")
    private Long selfCheckerId;

    @TableField("self_check_notes")
    private String selfCheckNotes;

    @TableField("is_warning")
    private Boolean isWarning;

    @TableField("warning_reason")
    private String warningReason;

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

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getStageCode() {
        return stageCode;
    }

    public void setStageCode(String stageCode) {
        this.stageCode = stageCode;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public Integer getStageOrder() {
        return stageOrder;
    }

    public void setStageOrder(Integer stageOrder) {
        this.stageOrder = stageOrder;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public Integer getLegalDeadlineDays() {
        return legalDeadlineDays;
    }

    public void setLegalDeadlineDays(Integer legalDeadlineDays) {
        this.legalDeadlineDays = legalDeadlineDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getSelfCheckStatus() {
        return selfCheckStatus;
    }

    public void setSelfCheckStatus(String selfCheckStatus) {
        this.selfCheckStatus = selfCheckStatus;
    }

    public LocalDateTime getSelfCheckTime() {
        return selfCheckTime;
    }

    public void setSelfCheckTime(LocalDateTime selfCheckTime) {
        this.selfCheckTime = selfCheckTime;
    }

    public Long getSelfCheckerId() {
        return selfCheckerId;
    }

    public void setSelfCheckerId(Long selfCheckerId) {
        this.selfCheckerId = selfCheckerId;
    }

    public String getSelfCheckNotes() {
        return selfCheckNotes;
    }

    public void setSelfCheckNotes(String selfCheckNotes) {
        this.selfCheckNotes = selfCheckNotes;
    }

    public Boolean getIsWarning() {
        return isWarning;
    }

    public void setIsWarning(Boolean isWarning) {
        this.isWarning = isWarning;
    }

    public String getWarningReason() {
        return warningReason;
    }

    public void setWarningReason(String warningReason) {
        this.warningReason = warningReason;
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
        return "CaseStage{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", stageCode='" + stageCode + '\'' +
                ", stageName='" + stageName + '\'' +
                ", stageOrder=" + stageOrder +
                ", caseType='" + caseType + '\'' +
                ", legalDeadlineDays=" + legalDeadlineDays +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status='" + status + '\'' +
                ", remark='" + remark + '\'' +
                ", selfCheckStatus='" + selfCheckStatus + '\'' +
                ", selfCheckTime=" + selfCheckTime +
                ", selfCheckerId=" + selfCheckerId +
                ", selfCheckNotes='" + selfCheckNotes + '\'' +
                ", isWarning=" + isWarning +
                ", warningReason='" + warningReason + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseStage caseStage = (CaseStage) o;
        return Objects.equals(id, caseStage.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
