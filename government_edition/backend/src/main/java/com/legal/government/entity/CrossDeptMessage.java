package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 跨部门消息实体
 * 存储来自公安、法院的告知消息
 */
@TableName("cross_dept_message")
public class CrossDeptMessage {
    
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RECEIVED = "RECEIVED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_REPLIED = "REPLIED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";
    
    public static final String SOURCE_ORG_POLICE = "POLICE";
    public static final String SOURCE_ORG_COURT = "COURT";
    
    public static final String PRIORITY_URGENT = "URGENT";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_NORMAL = "NORMAL";
    public static final String PRIORITY_LOW = "LOW";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 消息编号（来源单位生成） */
    private String messageNo;
    
    /** 来源单位类型：POLICE-公安，COURT-法院 */
    private String sourceOrgType;
    
    /** 来源单位代码 */
    private String sourceOrgCode;
    
    /** 来源单位名称 */
    private String sourceOrgName;
    
    /** 消息类型 */
    private String messageType;
    
    /** 消息标题 */
    private String messageTitle;
    
    /** 消息内容（JSON格式存储完整消息体） */
    private String messageContent;
    
    /** 关联案件ID（本院案件） */
    private Long caseId;
    
    /** 关联案件编号 */
    private String caseNo;
    
    /** 关联案件名称 */
    private String caseName;
    
    /** 优先级 */
    private String priority;
    
    /** 状态 */
    private String status;
    
    /** 接收时间 */
    private LocalDateTime receiveTime;
    
    /** 确认时间 */
    private LocalDateTime confirmTime;
    
    /** 确认人ID */
    private Long confirmUserId;
    
    /** 确认人姓名 */
    private String confirmUserName;
    
    /** 回复内容 */
    private String replyContent;
    
    /** 回复时间 */
    private LocalDateTime replyTime;
    
    /** 回复人ID */
    private Long replyUserId;
    
    /** 回复人姓名 */
    private String replyUserName;
    
    /** 是否归档 */
    private Integer isArchived;
    
    /** 归档时间 */
    private LocalDateTime archiveTime;
    
    /** 消息校验和 */
    private String checksum;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMessageNo() { return messageNo; }
    public void setMessageNo(String messageNo) { this.messageNo = messageNo; }

    public String getSourceOrgType() { return sourceOrgType; }
    public void setSourceOrgType(String sourceOrgType) { this.sourceOrgType = sourceOrgType; }

    public String getSourceOrgCode() { return sourceOrgCode; }
    public void setSourceOrgCode(String sourceOrgCode) { this.sourceOrgCode = sourceOrgCode; }

    public String getSourceOrgName() { return sourceOrgName; }
    public void setSourceOrgName(String sourceOrgName) { this.sourceOrgName = sourceOrgName; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public String getMessageTitle() { return messageTitle; }
    public void setMessageTitle(String messageTitle) { this.messageTitle = messageTitle; }

    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }

    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(LocalDateTime receiveTime) { this.receiveTime = receiveTime; }

    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }

    public Long getConfirmUserId() { return confirmUserId; }
    public void setConfirmUserId(Long confirmUserId) { this.confirmUserId = confirmUserId; }

    public String getConfirmUserName() { return confirmUserName; }
    public void setConfirmUserName(String confirmUserName) { this.confirmUserName = confirmUserName; }

    public String getReplyContent() { return replyContent; }
    public void setReplyContent(String replyContent) { this.replyContent = replyContent; }

    public LocalDateTime getReplyTime() { return replyTime; }
    public void setReplyTime(LocalDateTime replyTime) { this.replyTime = replyTime; }

    public Long getReplyUserId() { return replyUserId; }
    public void setReplyUserId(Long replyUserId) { this.replyUserId = replyUserId; }

    public String getReplyUserName() { return replyUserName; }
    public void setReplyUserName(String replyUserName) { this.replyUserName = replyUserName; }

    public Integer getIsArchived() { return isArchived; }
    public void setIsArchived(Integer isArchived) { this.isArchived = isArchived; }

    public LocalDateTime getArchiveTime() { return archiveTime; }
    public void setArchiveTime(LocalDateTime archiveTime) { this.archiveTime = archiveTime; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
