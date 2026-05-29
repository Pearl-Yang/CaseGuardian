package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Assessment summary entity
 */
@TableName("assessment_summary")
public class AssessmentSummary {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long handlerId;

    private String handlerName;

    private Long departmentId;

    private String departmentName;

    private String assessmentType;

    private Integer year;

    private Integer quarter;

    private Integer month;

    private Integer totalAssessments;

    private BigDecimal avgTotalScore;

    private BigDecimal bestScore;

    private BigDecimal worstScore;

    private BigDecimal avgCaseCount;

    private BigDecimal avgCompletionRate;

    private BigDecimal avgComplianceRate;

    private Integer excellentCount;

    private Integer goodCount;

    private Integer qualifiedCount;

    private Integer needImprovementCount;

    private String scoreTrend;

    private String caseCountTrend;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Long handlerId) {
        this.handlerId = handlerId;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getAssessmentType() {
        return assessmentType;
    }

    public void setAssessmentType(String assessmentType) {
        this.assessmentType = assessmentType;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getQuarter() {
        return quarter;
    }

    public void setQuarter(Integer quarter) {
        this.quarter = quarter;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getTotalAssessments() {
        return totalAssessments;
    }

    public void setTotalAssessments(Integer totalAssessments) {
        this.totalAssessments = totalAssessments;
    }

    public BigDecimal getAvgTotalScore() {
        return avgTotalScore;
    }

    public void setAvgTotalScore(BigDecimal avgTotalScore) {
        this.avgTotalScore = avgTotalScore;
    }

    public BigDecimal getBestScore() {
        return bestScore;
    }

    public void setBestScore(BigDecimal bestScore) {
        this.bestScore = bestScore;
    }

    public BigDecimal getWorstScore() {
        return worstScore;
    }

    public void setWorstScore(BigDecimal worstScore) {
        this.worstScore = worstScore;
    }

    public BigDecimal getAvgCaseCount() {
        return avgCaseCount;
    }

    public void setAvgCaseCount(BigDecimal avgCaseCount) {
        this.avgCaseCount = avgCaseCount;
    }

    public BigDecimal getAvgCompletionRate() {
        return avgCompletionRate;
    }

    public void setAvgCompletionRate(BigDecimal avgCompletionRate) {
        this.avgCompletionRate = avgCompletionRate;
    }

    public BigDecimal getAvgComplianceRate() {
        return avgComplianceRate;
    }

    public void setAvgComplianceRate(BigDecimal avgComplianceRate) {
        this.avgComplianceRate = avgComplianceRate;
    }

    public Integer getExcellentCount() {
        return excellentCount;
    }

    public void setExcellentCount(Integer excellentCount) {
        this.excellentCount = excellentCount;
    }

    public Integer getGoodCount() {
        return goodCount;
    }

    public void setGoodCount(Integer goodCount) {
        this.goodCount = goodCount;
    }

    public Integer getQualifiedCount() {
        return qualifiedCount;
    }

    public void setQualifiedCount(Integer qualifiedCount) {
        this.qualifiedCount = qualifiedCount;
    }

    public Integer getNeedImprovementCount() {
        return needImprovementCount;
    }

    public void setNeedImprovementCount(Integer needImprovementCount) {
        this.needImprovementCount = needImprovementCount;
    }

    public String getScoreTrend() {
        return scoreTrend;
    }

    public void setScoreTrend(String scoreTrend) {
        this.scoreTrend = scoreTrend;
    }

    public String getCaseCountTrend() {
        return caseCountTrend;
    }

    public void setCaseCountTrend(String caseCountTrend) {
        this.caseCountTrend = caseCountTrend;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Override
    public String toString() {
        return "AssessmentSummary{" +
                "id=" + id +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                ", departmentId=" + departmentId +
                ", departmentName='" + departmentName + '\'' +
                ", assessmentType='" + assessmentType + '\'' +
                ", year=" + year +
                ", quarter=" + quarter +
                ", month=" + month +
                ", totalAssessments=" + totalAssessments +
                ", avgTotalScore=" + avgTotalScore +
                ", bestScore=" + bestScore +
                ", worstScore=" + worstScore +
                ", avgCaseCount=" + avgCaseCount +
                ", avgCompletionRate=" + avgCompletionRate +
                ", avgComplianceRate=" + avgComplianceRate +
                ", excellentCount=" + excellentCount +
                ", goodCount=" + goodCount +
                ", qualifiedCount=" + qualifiedCount +
                ", needImprovementCount=" + needImprovementCount +
                ", scoreTrend='" + scoreTrend + '\'' +
                ", caseCountTrend='" + caseCountTrend + '\'' +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssessmentSummary that = (AssessmentSummary) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
