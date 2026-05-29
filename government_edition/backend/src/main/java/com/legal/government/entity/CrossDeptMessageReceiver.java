package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 跨部门消息接收记录实体
 */
@TableName("cross_dept_message_receiver")
public class CrossDeptMessageReceiver {
    
    public static final String STATUS_UNREAD = "UNREAD";
    public static final String STATUS_READ = "READ";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 消息ID */
    private Long messageId;
    
    /** 接收人ID */
    private Long receiverUserId;
    
    /** 接收人姓名 */
    private String receiverUserName;
    
    /** 接收人部门ID */
    private Long receiverDeptId;
    
    /** 接收人部门名称 */
    private String receiverDeptName;
    
    /** 接收人角色 */
    private String receiverRole;
    
    /** 状态 */
    private String status;
    
    /** 是否已推送 */
    private Integer isPush;
    
    /** 推送时间 */
    private LocalDateTime pushTime;
    
    /** 阅读时间 */
    private LocalDateTime readTime;
    
    /** 确认时间 */
    private LocalDateTime confirmTime;
    
    /** 阅读设备/IP */
    private String readDevice;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }

    public Long getReceiverUserId() { return receiverUserId; }
    public void setReceiverUserId(Long receiverUserId) { this.receiverUserId = receiverUserId; }

    public String getReceiverUserName() { return receiverUserName; }
    public void setReceiverUserName(String receiverUserName) { this.receiverUserName = receiverUserName; }

    public Long getReceiverDeptId() { return receiverDeptId; }
    public void setReceiverDeptId(Long receiverDeptId) { this.receiverDeptId = receiverDeptId; }

    public String getReceiverDeptName() { return receiverDeptName; }
    public void setReceiverDeptName(String receiverDeptName) { this.receiverDeptName = receiverDeptName; }

    public String getReceiverRole() { return receiverRole; }
    public void setReceiverRole(String receiverRole) { this.receiverRole = receiverRole; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getIsPush() { return isPush; }
    public void setIsPush(Integer isPush) { this.isPush = isPush; }

    public LocalDateTime getPushTime() { return pushTime; }
    public void setPushTime(LocalDateTime pushTime) { this.pushTime = pushTime; }

    public LocalDateTime getReadTime() { return readTime; }
    public void setReadTime(LocalDateTime readTime) { this.readTime = readTime; }

    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }

    public String getReadDevice() { return readDevice; }
    public void setReadDevice(String readDevice) { this.readDevice = readDevice; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
