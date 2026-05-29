package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 文书模板实体
 * 用于存储可复用的文书模板，支持模板变量替换
 */
@TableName("document_template")
public class DocumentTemplate {

    // 模板类型常量
    public static final String TYPE_INDICTMENT = "INDICTMENT";           // 起诉书
    public static final String TYPE_DECISION = "DECISION";               // 不起诉决定书
    public static final String TYPE_OPINION = "OPINION";                 // 起诉意见书
    public static final String TYPE_RULING = "RULING";                   // 裁定书
    public static final String TYPE_APPEAL = "APPEAL";                   // 上诉状
    public static final String TYPE_RESPONSE = "RESPONSE";                // 答辩状
    public static final String TYPE_REVIEW = "REVIEW";                   // 审查报告
    public static final String TYPE_ARREST = "ARREST";                   // 批准逮捕决定书
    public static final String TYPE_OTHER = "OTHER";                     // 其他

    // 模板状态
    public static final String STATUS_ACTIVE = "ACTIVE";                 // 启用
    public static final String STATUS_INACTIVE = "INACTIVE";             // 停用
    public static final String STATUS_DRAFT = "DRAFT";                  // 草稿

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("template_code")
    private String templateCode;

    @TableField("template_name")
    private String templateName;

    @TableField("template_type")
    private String templateType;

    @TableField("description")
    private String description;

    @TableField("content")
    private String content;

    @TableField("variables")
    private String variables;

    @TableField("category")
    private String category;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("status")
    private String status;

    @TableField("version")
    private Integer version;

    @TableField("is_default")
    private Boolean isDefault;

    @TableField("create_user_id")
    private Long createUserId;

    @TableField("create_user_name")
    private String createUserName;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }

    public String getTemplateType() { return templateType; }
    public void setTemplateType(String templateType) { this.templateType = templateType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getVariables() { return variables; }
    public void setVariables(String variables) { this.variables = variables; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }

    public Long getCreateUserId() { return createUserId; }
    public void setCreateUserId(Long createUserId) { this.createUserId = createUserId; }

    public String getCreateUserName() { return createUserName; }
    public void setCreateUserName(String createUserName) { this.createUserName = createUserName; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
