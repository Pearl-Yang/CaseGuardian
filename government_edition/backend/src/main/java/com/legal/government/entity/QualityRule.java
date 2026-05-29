package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Quality rule entity
 */
@TableName("quality_rule")
public class QualityRule {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("rule_code")
    private String ruleCode;

    @TableField("rule_version")
    private String ruleVersion;

    @TableField("category")
    private String category;

    @TableField("sub_category")
    private String subCategory;

    @TableField("check_item")
    private String checkItem;

    @TableField("check_type")
    private String checkType;

    @TableField("rule_expression")
    private String ruleExpression;

    @TableField("rule_description")
    private String ruleDescription;

    @TableField("legal_basis")
    private String legalBasis;

    @TableField("severity")
    private Integer severity;

    @TableField("check_target")
    private String checkTarget;

    @TableField("applicable_case_types")
    private String applicableCaseTypes;

    @TableField("example")
    private String example;

    @TableField("is_active")
    private Boolean isActive;

    @TableField("is_system")
    private Boolean isSystem;

    @TableField("created_by")
    private Long createdBy;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableLogic
    private Boolean deleted;

    // Getter/Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }

    public String getRuleVersion() { return ruleVersion; }
    public void setRuleVersion(String ruleVersion) { this.ruleVersion = ruleVersion; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getCheckItem() { return checkItem; }
    public void setCheckItem(String checkItem) { this.checkItem = checkItem; }

    public String getCheckType() { return checkType; }
    public void setCheckType(String checkType) { this.checkType = checkType; }

    public String getRuleExpression() { return ruleExpression; }
    public void setRuleExpression(String ruleExpression) { this.ruleExpression = ruleExpression; }

    public String getRuleDescription() { return ruleDescription; }
    public void setRuleDescription(String ruleDescription) { this.ruleDescription = ruleDescription; }

    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }

    public Integer getSeverity() { return severity; }
    public void setSeverity(Integer severity) { this.severity = severity; }

    public String getCheckTarget() { return checkTarget; }
    public void setCheckTarget(String checkTarget) { this.checkTarget = checkTarget; }

    public String getApplicableCaseTypes() { return applicableCaseTypes; }
    public void setApplicableCaseTypes(String applicableCaseTypes) { this.applicableCaseTypes = applicableCaseTypes; }

    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Boolean getIsSystem() { return isSystem; }
    public void setIsSystem(Boolean isSystem) { this.isSystem = isSystem; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }

    @Override
    public String toString() {
        return "QualityRule{" +
                "id=" + id +
                ", ruleCode='" + ruleCode + '\'' +
                ", ruleVersion='" + ruleVersion + '\'' +
                ", category='" + category + '\'' +
                ", subCategory='" + subCategory + '\'' +
                ", checkItem='" + checkItem + '\'' +
                ", checkType='" + checkType + '\'' +
                ", ruleExpression='" + ruleExpression + '\'' +
                ", ruleDescription='" + ruleDescription + '\'' +
                ", legalBasis='" + legalBasis + '\'' +
                ", severity=" + severity +
                ", checkTarget='" + checkTarget + '\'' +
                ", applicableCaseTypes='" + applicableCaseTypes + '\'' +
                ", example='" + example + '\'' +
                ", isActive=" + isActive +
                ", isSystem=" + isSystem +
                ", createdBy=" + createdBy +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QualityRule that = (QualityRule) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
