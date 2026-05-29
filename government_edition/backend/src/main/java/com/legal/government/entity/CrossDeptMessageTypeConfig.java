package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 跨部门消息类型配置实体
 */
@TableName("cross_dept_message_type")
public class CrossDeptMessageTypeConfig {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 类型代码 */
    private String typeCode;
    
    /** 类型名称 */
    private String typeName;
    
    /** 来源单位类型 */
    private String sourceOrgType;
    
    /** 类型描述 */
    private String description;
    
    /** 通知模板 */
    private String notificationTemplate;
    
    /** 处理时限（天） */
    private Integer handleDeadlineDays;
    
    /** 是否需要回复 */
    private Integer needReply;
    
    /** 回复模板 */
    private String replyTemplate;
    
    /** 自动转发角色 */
    private String autoForwardRoles;
    
    /** 是否启用 */
    private Integer isActive;
    
    /** 排序号 */
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public String getSourceOrgType() { return sourceOrgType; }
    public void setSourceOrgType(String sourceOrgType) { this.sourceOrgType = sourceOrgType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNotificationTemplate() { return notificationTemplate; }
    public void setNotificationTemplate(String notificationTemplate) { this.notificationTemplate = notificationTemplate; }

    public Integer getHandleDeadlineDays() { return handleDeadlineDays; }
    public void setHandleDeadlineDays(Integer handleDeadlineDays) { this.handleDeadlineDays = handleDeadlineDays; }

    public Integer getNeedReply() { return needReply; }
    public void setNeedReply(Integer needReply) { this.needReply = needReply; }

    public String getReplyTemplate() { return replyTemplate; }
    public void setReplyTemplate(String replyTemplate) { this.replyTemplate = replyTemplate; }

    public String getAutoForwardRoles() { return autoForwardRoles; }
    public void setAutoForwardRoles(String autoForwardRoles) { this.autoForwardRoles = autoForwardRoles; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
