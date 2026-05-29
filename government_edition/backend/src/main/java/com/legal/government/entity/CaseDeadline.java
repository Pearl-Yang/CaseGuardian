package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case deadline entity
 */
@TableName("case_deadline")
public class CaseDeadline {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_OVERDUE = "OVERDUE";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("stage_code")
    private String stageCode;

    @TableField("stage_name")
    private String stageName;

    @TableField("node_order")
    private Integer nodeOrder;

    @TableField("node_name")
    private String nodeName;

    @TableField("legal_deadline_days")
    private Integer legalDeadlineDays;

    @TableField("deadline_date")
    private LocalDate deadlineDate;

    @TableField("remind_ahead_days")
    private Integer remindAheadDays;

    @TableField("first_remind_time")
    private LocalDateTime firstRemindTime;

    @TableField("second_remind_time")
    private LocalDateTime secondRemindTime;

    @TableField("status")
    private String status;

    @TableField("completed_time")
    private LocalDateTime completedTime;

    @TableField("remark")
    private String remark;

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

    public Integer getNodeOrder() {
        return nodeOrder;
    }

    public void setNodeOrder(Integer nodeOrder) {
        this.nodeOrder = nodeOrder;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public Integer getLegalDeadlineDays() {
        return legalDeadlineDays;
    }

    public void setLegalDeadlineDays(Integer legalDeadlineDays) {
        this.legalDeadlineDays = legalDeadlineDays;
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

    public LocalDateTime getFirstRemindTime() {
        return firstRemindTime;
    }

    public void setFirstRemindTime(LocalDateTime firstRemindTime) {
        this.firstRemindTime = firstRemindTime;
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

    public LocalDateTime getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(LocalDateTime completedTime) {
        this.completedTime = completedTime;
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
        return "CaseDeadline{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", stageCode='" + stageCode + '\'' +
                ", stageName='" + stageName + '\'' +
                ", nodeOrder=" + nodeOrder +
                ", nodeName='" + nodeName + '\'' +
                ", legalDeadlineDays=" + legalDeadlineDays +
                ", deadlineDate=" + deadlineDate +
                ", remindAheadDays=" + remindAheadDays +
                ", firstRemindTime=" + firstRemindTime +
                ", secondRemindTime=" + secondRemindTime +
                ", status='" + status + '\'' +
                ", completedTime=" + completedTime +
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
        CaseDeadline that = (CaseDeadline) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
