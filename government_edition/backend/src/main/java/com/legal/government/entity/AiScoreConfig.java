package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI评分配置实体类
 * 存储评分维度、项目、权重等配置信息
 */
@TableName("ai_score_config")
public class AiScoreConfig {

    // 配置类型常量
    public static final String CONFIG_TYPE_DIMENSION = "DIMENSION";
    public static final String CONFIG_TYPE_WEIGHT = "WEIGHT";
    public static final String CONFIG_TYPE_ITEM = "ITEM";

    // 维度常量
    public static final String DIMENSION_ENTITY = "ENTITY";
    public static final String DIMENSION_PROCEDURE = "PROCEDURE";
    public static final String DIMENSION_DOCUMENT = "DOCUMENT";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("config_type")
    private String configType;

    @TableField("config_code")
    private String configCode;

    @TableField("config_name")
    private String configName;

    @TableField("parent_code")
    private String parentCode;

    // ========== 维度配置 ==========
    @TableField("dimension")
    private String dimension;

    @TableField("weight")
    private BigDecimal weight;

    @TableField("max_score")
    private BigDecimal maxScore;

    // ========== 评分规则 ==========
    @TableField("scoring_rule")
    private String scoringRule;

    @TableField("calculation_formula")
    private String calculationFormula;

    @TableField("scoring_criteria")
    private String scoringCriteria;

    // ========== 状态 ==========
    @TableField("is_active")
    private Boolean isActive;

    @TableField("sort_order")
    private Integer sortOrder;

    // ========== 时间戳 ==========
    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    // ==================== Getter and Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigType() {
        return configType;
    }

    public void setConfigType(String configType) {
        this.configType = configType;
    }

    public String getConfigCode() {
        return configCode;
    }

    public void setConfigCode(String configCode) {
        this.configCode = configCode;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getParentCode() {
        return parentCode;
    }

    public void setParentCode(String parentCode) {
        this.parentCode = parentCode;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public String getScoringRule() {
        return scoringRule;
    }

    public void setScoringRule(String scoringRule) {
        this.scoringRule = scoringRule;
    }

    public String getCalculationFormula() {
        return calculationFormula;
    }

    public void setCalculationFormula(String calculationFormula) {
        this.calculationFormula = calculationFormula;
    }

    public String getScoringCriteria() {
        return scoringCriteria;
    }

    public void setScoringCriteria(String scoringCriteria) {
        this.scoringCriteria = scoringCriteria;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    @Override
    public String toString() {
        return "AiScoreConfig{" +
                "id=" + id +
                ", configType='" + configType + '\'' +
                ", configCode='" + configCode + '\'' +
                ", configName='" + configName + '\'' +
                ", dimension='" + dimension + '\'' +
                ", weight=" + weight +
                ", isActive=" + isActive +
                '}';
    }
}
