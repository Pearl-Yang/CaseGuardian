package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Card fill statistics entity
 */
@TableName("card_fill_statistics")
public class CardFillStatistics {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("stat_date")
    private LocalDate statDate;

    @TableField("stat_type")
    private String statType;

    @TableField("total_tasks")
    private Integer totalTasks;

    @TableField("successful_tasks")
    private Integer successfulTasks;

    @TableField("failed_tasks")
    private Integer failedTasks;

    @TableField("avg_auto_fill_rate")
    private BigDecimal avgAutoFillRate;

    @TableField("avg_confidence")
    private BigDecimal avgConfidence;

    @TableField("avg_processing_time_ms")
    private Integer avgProcessingTimeMs;

    @TableField("manual_review_rate")
    private BigDecimal manualReviewRate;

    @TableField("correction_rate")
    private BigDecimal correctionRate;

    @TableField("top_correction_fields")
    private String topCorrectionFields;

    @TableField("total_llm_cost")
    private BigDecimal totalLlmCost;

    @TableField("avg_cost_per_task")
    private BigDecimal avgCostPerTask;

    @TableField("document_type_distribution")
    private String documentTypeDistribution;

    @TableField("card_fill_distribution")
    private String cardFillDistribution;

    @TableField("created_at")
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getStatDate() {
        return statDate;
    }

    public void setStatDate(LocalDate statDate) {
        this.statDate = statDate;
    }

    public String getStatType() {
        return statType;
    }

    public void setStatType(String statType) {
        this.statType = statType;
    }

    public Integer getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Integer getSuccessfulTasks() {
        return successfulTasks;
    }

    public void setSuccessfulTasks(Integer successfulTasks) {
        this.successfulTasks = successfulTasks;
    }

    public Integer getFailedTasks() {
        return failedTasks;
    }

    public void setFailedTasks(Integer failedTasks) {
        this.failedTasks = failedTasks;
    }

    public BigDecimal getAvgAutoFillRate() {
        return avgAutoFillRate;
    }

    public void setAvgAutoFillRate(BigDecimal avgAutoFillRate) {
        this.avgAutoFillRate = avgAutoFillRate;
    }

    public BigDecimal getAvgConfidence() {
        return avgConfidence;
    }

    public void setAvgConfidence(BigDecimal avgConfidence) {
        this.avgConfidence = avgConfidence;
    }

    public Integer getAvgProcessingTimeMs() {
        return avgProcessingTimeMs;
    }

    public void setAvgProcessingTimeMs(Integer avgProcessingTimeMs) {
        this.avgProcessingTimeMs = avgProcessingTimeMs;
    }

    public BigDecimal getManualReviewRate() {
        return manualReviewRate;
    }

    public void setManualReviewRate(BigDecimal manualReviewRate) {
        this.manualReviewRate = manualReviewRate;
    }

    public BigDecimal getCorrectionRate() {
        return correctionRate;
    }

    public void setCorrectionRate(BigDecimal correctionRate) {
        this.correctionRate = correctionRate;
    }

    public String getTopCorrectionFields() {
        return topCorrectionFields;
    }

    public void setTopCorrectionFields(String topCorrectionFields) {
        this.topCorrectionFields = topCorrectionFields;
    }

    public BigDecimal getTotalLlmCost() {
        return totalLlmCost;
    }

    public void setTotalLlmCost(BigDecimal totalLlmCost) {
        this.totalLlmCost = totalLlmCost;
    }

    public BigDecimal getAvgCostPerTask() {
        return avgCostPerTask;
    }

    public void setAvgCostPerTask(BigDecimal avgCostPerTask) {
        this.avgCostPerTask = avgCostPerTask;
    }

    public String getDocumentTypeDistribution() {
        return documentTypeDistribution;
    }

    public void setDocumentTypeDistribution(String documentTypeDistribution) {
        this.documentTypeDistribution = documentTypeDistribution;
    }

    public String getCardFillDistribution() {
        return cardFillDistribution;
    }

    public void setCardFillDistribution(String cardFillDistribution) {
        this.cardFillDistribution = cardFillDistribution;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "CardFillStatistics{" +
                "id=" + id +
                ", statDate=" + statDate +
                ", statType='" + statType + '\'' +
                ", totalTasks=" + totalTasks +
                ", successfulTasks=" + successfulTasks +
                ", failedTasks=" + failedTasks +
                ", avgAutoFillRate=" + avgAutoFillRate +
                ", avgConfidence=" + avgConfidence +
                ", avgProcessingTimeMs=" + avgProcessingTimeMs +
                ", manualReviewRate=" + manualReviewRate +
                ", correctionRate=" + correctionRate +
                ", topCorrectionFields='" + topCorrectionFields + '\'' +
                ", totalLlmCost=" + totalLlmCost +
                ", avgCostPerTask=" + avgCostPerTask +
                ", documentTypeDistribution='" + documentTypeDistribution + '\'' +
                ", cardFillDistribution='" + cardFillDistribution + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CardFillStatistics that = (CardFillStatistics) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
