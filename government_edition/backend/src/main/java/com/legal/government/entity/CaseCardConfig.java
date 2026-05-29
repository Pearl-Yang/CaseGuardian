package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case card config entity
 */
@TableName("case_card_config")
public class CaseCardConfig {
    
    // 提取策略常量
    public static final String STRATEGY_DIRECT = "DIRECT";
    public static final String STRATEGY_TRANSFORM = "TRANSFORM";
    public static final String STRATEGY_INFERENCE = "INFERENCE";
    public static final String STRATEGY_COMPOSITE = "COMPOSITE";
    
    // 卡片类型常量
    public static final String CARD_TYPE_BASIC = "BASIC";
    public static final String CARD_TYPE_PARTY = "PARTY";
    public static final String CARD_TYPE_FACT = "FACT";
    public static final String CARD_TYPE_EVIDENCE = "EVIDENCE";
    public static final String CARD_TYPE_LEGAL = "LEGAL";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("card_code")
    private String cardCode;

    @TableField("card_name")
    private String cardName;

    @TableField("card_type")
    private String cardType;

    @TableField("extraction_source")
    private String extractionSource;

    @TableField("extraction_rule")
    private String extractionRule;

    @TableField("data_type")
    private String dataType;

    @TableField("max_length")
    private Integer maxLength;

    @TableField("is_required")
    private Boolean isRequired;

    @TableField("value_range")
    private String valueRange;

    @TableField("reference_table")
    private String referenceTable;

    @TableField("mapping_strategy")
    private String mappingStrategy;

    @TableField("transform_rule")
    private String transformRule;

    @TableField("priority")
    private Integer priority;

    @TableField("conflict_strategy")
    private String conflictStrategy;

    @TableField("version")
    private String version;

    @TableField("is_active")
    private Boolean isActive;

    @TableField("created_by")
    private String createdBy;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardCode() {
        return cardCode;
    }

    public void setCardCode(String cardCode) {
        this.cardCode = cardCode;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getExtractionSource() {
        return extractionSource;
    }

    public void setExtractionSource(String extractionSource) {
        this.extractionSource = extractionSource;
    }

    public String getExtractionRule() {
        return extractionRule;
    }

    public void setExtractionRule(String extractionRule) {
        this.extractionRule = extractionRule;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public Integer getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }

    public Boolean getIsRequired() {
        return isRequired;
    }

    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }

    public String getValueRange() {
        return valueRange;
    }

    public void setValueRange(String valueRange) {
        this.valueRange = valueRange;
    }

    public String getReferenceTable() {
        return referenceTable;
    }

    public void setReferenceTable(String referenceTable) {
        this.referenceTable = referenceTable;
    }

    public String getMappingStrategy() {
        return mappingStrategy;
    }

    public void setMappingStrategy(String mappingStrategy) {
        this.mappingStrategy = mappingStrategy;
    }

    public String getTransformRule() {
        return transformRule;
    }

    public void setTransformRule(String transformRule) {
        this.transformRule = transformRule;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getConflictStrategy() {
        return conflictStrategy;
    }

    public void setConflictStrategy(String conflictStrategy) {
        this.conflictStrategy = conflictStrategy;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "CaseCardConfig{" +
                "id=" + id +
                ", cardCode='" + cardCode + '\'' +
                ", cardName='" + cardName + '\'' +
                ", cardType='" + cardType + '\'' +
                ", extractionSource='" + extractionSource + '\'' +
                ", extractionRule='" + extractionRule + '\'' +
                ", dataType='" + dataType + '\'' +
                ", maxLength=" + maxLength +
                ", isRequired=" + isRequired +
                ", valueRange='" + valueRange + '\'' +
                ", referenceTable='" + referenceTable + '\'' +
                ", mappingStrategy='" + mappingStrategy + '\'' +
                ", transformRule='" + transformRule + '\'' +
                ", priority=" + priority +
                ", conflictStrategy='" + conflictStrategy + '\'' +
                ", version='" + version + '\'' +
                ", isActive=" + isActive +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseCardConfig that = (CaseCardConfig) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
