package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI评分明细实体类
 * 存储每个维度的详细评分项
 */
@TableName("ai_score_detail")
public class AiScoreDetail {

    // 维度常量
    public static final String DIMENSION_ENTITY = "ENTITY";
    public static final String DIMENSION_PROCEDURE = "PROCEDURE";
    public static final String DIMENSION_DOCUMENT = "DOCUMENT";

    // 维度名称常量
    public static final String DIMENSION_NAME_ENTITY = "实体维度";
    public static final String DIMENSION_NAME_PROCEDURE = "程序维度";
    public static final String DIMENSION_NAME_DOCUMENT = "文书维度";

    // 问题等级常量
    public static final String ISSUE_LEVEL_MINOR = "MINOR";
    public static final String ISSUE_LEVEL_GENERAL = "GENERAL";
    public static final String ISSUE_LEVEL_SERIOUS = "SERIOUS";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("score_record_id")
    private Long scoreRecordId;

    @TableField("case_id")
    private Long caseId;

    // ========== 评分维度 ==========
    @TableField("dimension")
    private String dimension;

    @TableField("dimension_name")
    private String dimensionName;

    // ========== 评分项信息 ==========
    @TableField("item_code")
    private String itemCode;

    @TableField("item_name")
    private String itemName;

    @TableField("item_description")
    private String itemDescription;

    // ========== 评分结果 ==========
    @TableField("score")
    private BigDecimal score;

    @TableField("max_score")
    private BigDecimal maxScore;

    @TableField("score_rate")
    private BigDecimal scoreRate;

    // ========== 评分依据 ==========
    @TableField("scoring_basis")
    private String scoringBasis;

    @TableField("evidence_references")
    private String evidenceReferences;

    @TableField("ai_reasoning")
    private String aiReasoning;

    // ========== 问题信息 ==========
    @TableField("has_issue")
    private Boolean hasIssue;

    @TableField("issue_level")
    private String issueLevel;

    @TableField("issue_description")
    private String issueDescription;

    @TableField("improvement_suggestion")
    private String improvementSuggestion;

    // ========== 排序 ==========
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

    public Long getScoreRecordId() {
        return scoreRecordId;
    }

    public void setScoreRecordId(Long scoreRecordId) {
        this.scoreRecordId = scoreRecordId;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public String getDimensionName() {
        return dimensionName;
    }

    public void setDimensionName(String dimensionName) {
        this.dimensionName = dimensionName;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getScoreRate() {
        return scoreRate;
    }

    public void setScoreRate(BigDecimal scoreRate) {
        this.scoreRate = scoreRate;
    }

    public String getScoringBasis() {
        return scoringBasis;
    }

    public void setScoringBasis(String scoringBasis) {
        this.scoringBasis = scoringBasis;
    }

    public String getEvidenceReferences() {
        return evidenceReferences;
    }

    public void setEvidenceReferences(String evidenceReferences) {
        this.evidenceReferences = evidenceReferences;
    }

    public String getAiReasoning() {
        return aiReasoning;
    }

    public void setAiReasoning(String aiReasoning) {
        this.aiReasoning = aiReasoning;
    }

    public Boolean getHasIssue() {
        return hasIssue;
    }

    public void setHasIssue(Boolean hasIssue) {
        this.hasIssue = hasIssue;
    }

    public String getIssueLevel() {
        return issueLevel;
    }

    public void setIssueLevel(String issueLevel) {
        this.issueLevel = issueLevel;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getImprovementSuggestion() {
        return improvementSuggestion;
    }

    public void setImprovementSuggestion(String improvementSuggestion) {
        this.improvementSuggestion = improvementSuggestion;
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
        return "AiScoreDetail{" +
                "id=" + id +
                ", scoreRecordId=" + scoreRecordId +
                ", caseId=" + caseId +
                ", dimension='" + dimension + '\'' +
                ", itemCode='" + itemCode + '\'' +
                ", itemName='" + itemName + '\'' +
                ", score=" + score +
                ", maxScore=" + maxScore +
                '}';
    }
}
