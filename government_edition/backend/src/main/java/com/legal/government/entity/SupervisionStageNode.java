package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 协同监督阶段节点实体
 */
@TableName("supervision_stage_node")
public class SupervisionStageNode {
    
    public static final String STAGE_TYPE_POLICE = "POLICE";
    public static final String STAGE_TYPE_PROSECUTION = "PROSECUTION";
    public static final String STAGE_TYPE_TRIAL = "TRIAL";
    public static final String STAGE_TYPE_EXECUTION = "EXECUTION";
    
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_OVERDUE = "OVERDUE";
    
    public static final String WARNING_GREEN = "GREEN";
    public static final String WARNING_YELLOW = "YELLOW";
    public static final String WARNING_ORANGE = "ORANGE";
    public static final String WARNING_RED = "RED";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 协同监督案件ID */
    private Long supervisionCaseId;
    
    /** 阶段类型 */
    private String stageType;
    
    /** 阶段名称 */
    private String stageName;
    
    /** 节点类型 */
    private String nodeType;
    
    /** 节点名称 */
    private String nodeName;
    
    /** 计划开始日期 */
    private LocalDate scheduledStartDate;
    
    /** 计划结束日期（截止日期） */
    private LocalDate scheduledEndDate;
    
    /** 实际开始日期 */
    private LocalDate actualStartDate;
    
    /** 实际结束日期 */
    private LocalDate actualEndDate;
    
    /** 法定期限（天） */
    private Integer deadlineDays;
    
    /** 已用天数 */
    private Integer elapsedDays;
    
    /** 剩余天数 */
    private Integer remainingDays;
    
    /** 状态 */
    private String status;
    
    /** 预警级别 */
    private String warningLevel;
    
    /** 是否里程碑节点 */
    private Integer isMilestone;
    
    /** 是否关键节点 */
    private Integer isCritical;
    
    /** 完成凭证 */
    private String completionCertificate;
    
    /** 备注 */
    private String notes;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSupervisionCaseId() { return supervisionCaseId; }
    public void setSupervisionCaseId(Long supervisionCaseId) { this.supervisionCaseId = supervisionCaseId; }

    public String getStageType() { return stageType; }
    public void setStageType(String stageType) { this.stageType = stageType; }

    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }

    public String getNodeType() { return nodeType; }
    public void setNodeType(String nodeType) { this.nodeType = nodeType; }

    public String getNodeName() { return nodeName; }
    public void setNodeName(String nodeName) { this.nodeName = nodeName; }

    public LocalDate getScheduledStartDate() { return scheduledStartDate; }
    public void setScheduledStartDate(LocalDate scheduledStartDate) { this.scheduledStartDate = scheduledStartDate; }

    public LocalDate getScheduledEndDate() { return scheduledEndDate; }
    public void setScheduledEndDate(LocalDate scheduledEndDate) { this.scheduledEndDate = scheduledEndDate; }

    public LocalDate getActualStartDate() { return actualStartDate; }
    public void setActualStartDate(LocalDate actualStartDate) { this.actualStartDate = actualStartDate; }

    public LocalDate getActualEndDate() { return actualEndDate; }
    public void setActualEndDate(LocalDate actualEndDate) { this.actualEndDate = actualEndDate; }

    public Integer getDeadlineDays() { return deadlineDays; }
    public void setDeadlineDays(Integer deadlineDays) { this.deadlineDays = deadlineDays; }

    public Integer getElapsedDays() { return elapsedDays; }
    public void setElapsedDays(Integer elapsedDays) { this.elapsedDays = elapsedDays; }

    public Integer getRemainingDays() { return remainingDays; }
    public void setRemainingDays(Integer remainingDays) { this.remainingDays = remainingDays; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getWarningLevel() { return warningLevel; }
    public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }

    public Integer getIsMilestone() { return isMilestone; }
    public void setIsMilestone(Integer isMilestone) { this.isMilestone = isMilestone; }

    public Integer getIsCritical() { return isCritical; }
    public void setIsCritical(Integer isCritical) { this.isCritical = isCritical; }

    public String getCompletionCertificate() { return completionCertificate; }
    public void setCompletionCertificate(String completionCertificate) { this.completionCertificate = completionCertificate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
