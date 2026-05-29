package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Performance assessment entity
 */
@TableName("performance_assessment")
public class PerformanceAssessment {
    
    // 考核类型常量
    public static final String ASSESSMENT_ANNUAL = "ANNUAL";
    public static final String ASSESSMENT_QUARTERLY = "QUARTERLY";
    public static final String ASSESSMENT_MONTHLY = "MONTHLY";
    
    // 状态常量
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";
    
    // 等级常量
    public static final String LEVEL_EXCELLENT = "EXCELLENT";
    public static final String LEVEL_GOOD = "GOOD";
    public static final String LEVEL_QUALIFIED = "QUALIFIED";
    public static final String LEVEL_NEED_IMPROVEMENT = "NEED_IMPROVEMENT";
    
    // 计算等级
    public static String calculateLevel(BigDecimal score) {
        if (score == null) return LEVEL_QUALIFIED;
        if (score.compareTo(BigDecimal.valueOf(90)) >= 0) return LEVEL_EXCELLENT;
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) return LEVEL_GOOD;
        if (score.compareTo(BigDecimal.valueOf(60)) >= 0) return LEVEL_QUALIFIED;
        return LEVEL_NEED_IMPROVEMENT;
    }
    
    // 获取考核类型描述
    public static String getAssessmentTypeDesc(String type) {
        if (type == null) return "未知";
        switch (type) {
            case ASSESSMENT_ANNUAL: return "年度考核";
            case ASSESSMENT_QUARTERLY: return "季度考核";
            case ASSESSMENT_MONTHLY: return "月度考核";
            default: return type;
        }
    }
    
    // 获取等级描述
    public static String getLevelDesc(String level) {
        if (level == null) return "未知";
        switch (level) {
            case LEVEL_EXCELLENT: return "优秀";
            case LEVEL_GOOD: return "良好";
            case LEVEL_QUALIFIED: return "合格";
            case LEVEL_NEED_IMPROVEMENT: return "需改进";
            default: return level;
        }
    }
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long assessorId;

    private String assessorName;

    private Long handlerId;

    private String handlerName;

    private Long departmentId;

    private String departmentName;

    private String assessmentType;

    private Integer year;

    private Integer quarter;

    private Integer month;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal totalScore;

    private String level;

    private Integer ranking;

    private String comment;

    private Integer totalCases;

    private Integer completedCases;

    private Integer pendingCases;

    private BigDecimal avgEfficiencyScore;

    private BigDecimal avgQualityScore;

    private BigDecimal avgComplianceScore;

    private String status;

    private Long createdBy;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssessorId() {
        return assessorId;
    }

    public void setAssessorId(Long assessorId) {
        this.assessorId = assessorId;
    }

    public String getAssessorName() {
        return assessorName;
    }

    public void setAssessorName(String assessorName) {
        this.assessorName = assessorName;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Integer getRanking() {
        return ranking;
    }

    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Integer getTotalCases() {
        return totalCases;
    }

    public void setTotalCases(Integer totalCases) {
        this.totalCases = totalCases;
    }

    public Integer getCompletedCases() {
        return completedCases;
    }

    public void setCompletedCases(Integer completedCases) {
        this.completedCases = completedCases;
    }

    public Integer getPendingCases() {
        return pendingCases;
    }

    public void setPendingCases(Integer pendingCases) {
        this.pendingCases = pendingCases;
    }

    public BigDecimal getAvgEfficiencyScore() {
        return avgEfficiencyScore;
    }

    public void setAvgEfficiencyScore(BigDecimal avgEfficiencyScore) {
        this.avgEfficiencyScore = avgEfficiencyScore;
    }

    public BigDecimal getAvgQualityScore() {
        return avgQualityScore;
    }

    public void setAvgQualityScore(BigDecimal avgQualityScore) {
        this.avgQualityScore = avgQualityScore;
    }

    public BigDecimal getAvgComplianceScore() {
        return avgComplianceScore;
    }

    public void setAvgComplianceScore(BigDecimal avgComplianceScore) {
        this.avgComplianceScore = avgComplianceScore;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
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

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "PerformanceAssessment{" +
                "id=" + id +
                ", assessorId=" + assessorId +
                ", assessorName='" + assessorName + '\'' +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                ", departmentId=" + departmentId +
                ", departmentName='" + departmentName + '\'' +
                ", assessmentType='" + assessmentType + '\'' +
                ", year=" + year +
                ", quarter=" + quarter +
                ", month=" + month +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalScore=" + totalScore +
                ", level='" + level + '\'' +
                ", ranking=" + ranking +
                ", totalCases=" + totalCases +
                ", completedCases=" + completedCases +
                ", pendingCases=" + pendingCases +
                ", avgEfficiencyScore=" + avgEfficiencyScore +
                ", avgQualityScore=" + avgQualityScore +
                ", avgComplianceScore=" + avgComplianceScore +
                ", status='" + status + '\'' +
                ", createdBy=" + createdBy +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PerformanceAssessment that = (PerformanceAssessment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
