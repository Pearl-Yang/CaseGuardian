package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI评分记录实体类
 * 存储案件的三个维度AI评分及其计算过程
 */
@TableName("ai_score_record")
public class AiScoreRecord {

    // 评分等级常量
    public static final String LEVEL_EXCELLENT = "EXCELLENT";
    public static final String LEVEL_GOOD = "GOOD";
    public static final String LEVEL_QUALIFIED = "QUALIFIED";
    public static final String LEVEL_UNQUALIFIED = "UNQUALIFIED";

    // 等级文字常量
    public static final String LEVEL_TEXT_EXCELLENT = "优秀";
    public static final String LEVEL_TEXT_GOOD = "良好";
    public static final String LEVEL_TEXT_QUALIFIED = "合格";
    public static final String LEVEL_TEXT_UNQUALIFIED = "不合格";

    // 评查类型常量
    public static final String ASSESSMENT_TYPE_MANUAL = "MANUAL";
    public static final String ASSESSMENT_TYPE_AUTO = "AUTO";
    public static final String ASSESSMENT_TYPE_SCHEDULED = "SCHEDULED";

    // 状态常量
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    // 审核状态常量
    public static final String REVIEW_STATUS_PENDING = "PENDING";
    public static final String REVIEW_STATUS_APPROVED = "APPROVED";
    public static final String REVIEW_STATUS_REJECTED = "REJECTED";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_name")
    private String caseName;

    // ========== 实体维度评分 ==========
    @TableField("entity_score")
    private BigDecimal entityScore;

    @TableField("entity_max_score")
    private BigDecimal entityMaxScore;

    @TableField("entity_weight")
    private BigDecimal entityWeight;

    @TableField("entity_detail")
    private String entityDetail;

    // ========== 程序维度评分 ==========
    @TableField("procedure_score")
    private BigDecimal procedureScore;

    @TableField("procedure_max_score")
    private BigDecimal procedureMaxScore;

    @TableField("procedure_weight")
    private BigDecimal procedureWeight;

    @TableField("procedure_detail")
    private String procedureDetail;

    // ========== 文书维度评分 ==========
    @TableField("document_score")
    private BigDecimal documentScore;

    @TableField("document_max_score")
    private BigDecimal documentMaxScore;

    @TableField("document_weight")
    private BigDecimal documentWeight;

    @TableField("document_detail")
    private String documentDetail;

    // ========== 综合评分 ==========
    @TableField("total_score")
    private BigDecimal totalScore;

    @TableField("total_max_score")
    private BigDecimal totalMaxScore;

    // ========== 评分等级 ==========
    @TableField("score_level")
    private String scoreLevel;

    @TableField("level_text")
    private String levelText;

    // ========== 评分过程 ==========
    @TableField("calculation_process")
    private String calculationProcess;

    @TableField("scoring_criteria")
    private String scoringCriteria;

    @TableField("ai_analysis")
    private String aiAnalysis;

    @TableField("suggestions")
    private String suggestions;

    // ========== 问题清单 ==========
    @TableField("issues_found")
    private String issuesFound;

    @TableField("major_issues_count")
    private Integer majorIssuesCount;

    @TableField("general_issues_count")
    private Integer generalIssuesCount;

    @TableField("minor_issues_count")
    private Integer minorIssuesCount;

    // ========== 评查配置 ==========
    @TableField("assessment_type")
    private String assessmentType;

    @TableField("assessment_scope")
    private String assessmentScope;

    @TableField("assessment_intensity")
    private Integer assessmentIntensity;

    // ========== 审核信息 ==========
    @TableField("assessor_id")
    private Long assessorId;

    @TableField("assessor_name")
    private String assessorName;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("reviewer_name")
    private String reviewerName;

    @TableField("review_status")
    private String reviewStatus;

    @TableField("review_remark")
    private String reviewRemark;

    @TableField("review_time")
    private LocalDateTime reviewTime;

    // ========== 案件信息 ==========
    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_name")
    private String handlerName;

    @TableField("department_id")
    private Long departmentId;

    @TableField("department_name")
    private String departmentName;

    @TableField("case_category")
    private String caseCategory;

    @TableField("case_type")
    private String caseType;

    // ========== 状态 ==========
    @TableField("status")
    private String status;

    // ========== 时间戳 ==========
    @TableField("assessment_time")
    private LocalDateTime assessmentTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // ==================== Getter and Setter ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getCaseNo() {
        return caseNo;
    }

    public void setCaseNo(String caseNo) {
        this.caseNo = caseNo;
    }

    public String getCaseName() {
        return caseName;
    }

    public void setCaseName(String caseName) {
        this.caseName = caseName;
    }

    public BigDecimal getEntityScore() {
        return entityScore;
    }

    public void setEntityScore(BigDecimal entityScore) {
        this.entityScore = entityScore;
    }

    public BigDecimal getEntityMaxScore() {
        return entityMaxScore;
    }

    public void setEntityMaxScore(BigDecimal entityMaxScore) {
        this.entityMaxScore = entityMaxScore;
    }

    public BigDecimal getEntityWeight() {
        return entityWeight;
    }

    public void setEntityWeight(BigDecimal entityWeight) {
        this.entityWeight = entityWeight;
    }

    public String getEntityDetail() {
        return entityDetail;
    }

    public void setEntityDetail(String entityDetail) {
        this.entityDetail = entityDetail;
    }

    public BigDecimal getProcedureScore() {
        return procedureScore;
    }

    public void setProcedureScore(BigDecimal procedureScore) {
        this.procedureScore = procedureScore;
    }

    public BigDecimal getProcedureMaxScore() {
        return procedureMaxScore;
    }

    public void setProcedureMaxScore(BigDecimal procedureMaxScore) {
        this.procedureMaxScore = procedureMaxScore;
    }

    public BigDecimal getProcedureWeight() {
        return procedureWeight;
    }

    public void setProcedureWeight(BigDecimal procedureWeight) {
        this.procedureWeight = procedureWeight;
    }

    public String getProcedureDetail() {
        return procedureDetail;
    }

    public void setProcedureDetail(String procedureDetail) {
        this.procedureDetail = procedureDetail;
    }

    public BigDecimal getDocumentScore() {
        return documentScore;
    }

    public void setDocumentScore(BigDecimal documentScore) {
        this.documentScore = documentScore;
    }

    public BigDecimal getDocumentMaxScore() {
        return documentMaxScore;
    }

    public void setDocumentMaxScore(BigDecimal documentMaxScore) {
        this.documentMaxScore = documentMaxScore;
    }

    public BigDecimal getDocumentWeight() {
        return documentWeight;
    }

    public void setDocumentWeight(BigDecimal documentWeight) {
        this.documentWeight = documentWeight;
    }

    public String getDocumentDetail() {
        return documentDetail;
    }

    public void setDocumentDetail(String documentDetail) {
        this.documentDetail = documentDetail;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getTotalMaxScore() {
        return totalMaxScore;
    }

    public void setTotalMaxScore(BigDecimal totalMaxScore) {
        this.totalMaxScore = totalMaxScore;
    }

    public String getScoreLevel() {
        return scoreLevel;
    }

    public void setScoreLevel(String scoreLevel) {
        this.scoreLevel = scoreLevel;
    }

    public String getLevelText() {
        return levelText;
    }

    public void setLevelText(String levelText) {
        this.levelText = levelText;
    }

    public String getCalculationProcess() {
        return calculationProcess;
    }

    public void setCalculationProcess(String calculationProcess) {
        this.calculationProcess = calculationProcess;
    }

    public String getScoringCriteria() {
        return scoringCriteria;
    }

    public void setScoringCriteria(String scoringCriteria) {
        this.scoringCriteria = scoringCriteria;
    }

    public String getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(String aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }

    public String getIssuesFound() {
        return issuesFound;
    }

    public void setIssuesFound(String issuesFound) {
        this.issuesFound = issuesFound;
    }

    public Integer getMajorIssuesCount() {
        return majorIssuesCount;
    }

    public void setMajorIssuesCount(Integer majorIssuesCount) {
        this.majorIssuesCount = majorIssuesCount;
    }

    public Integer getGeneralIssuesCount() {
        return generalIssuesCount;
    }

    public void setGeneralIssuesCount(Integer generalIssuesCount) {
        this.generalIssuesCount = generalIssuesCount;
    }

    public Integer getMinorIssuesCount() {
        return minorIssuesCount;
    }

    public void setMinorIssuesCount(Integer minorIssuesCount) {
        this.minorIssuesCount = minorIssuesCount;
    }

    public String getAssessmentType() {
        return assessmentType;
    }

    public void setAssessmentType(String assessmentType) {
        this.assessmentType = assessmentType;
    }

    public String getAssessmentScope() {
        return assessmentScope;
    }

    public void setAssessmentScope(String assessmentScope) {
        this.assessmentScope = assessmentScope;
    }

    public Integer getAssessmentIntensity() {
        return assessmentIntensity;
    }

    public void setAssessmentIntensity(Integer assessmentIntensity) {
        this.assessmentIntensity = assessmentIntensity;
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

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewRemark() {
        return reviewRemark;
    }

    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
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

    public String getCaseCategory() {
        return caseCategory;
    }

    public void setCaseCategory(String caseCategory) {
        this.caseCategory = caseCategory;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getAssessmentTime() {
        return assessmentTime;
    }

    public void setAssessmentTime(LocalDateTime assessmentTime) {
        this.assessmentTime = assessmentTime;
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

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "AiScoreRecord{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", entityScore=" + entityScore +
                ", procedureScore=" + procedureScore +
                ", documentScore=" + documentScore +
                ", totalScore=" + totalScore +
                ", scoreLevel='" + scoreLevel + '\'' +
                ", levelText='" + levelText + '\'' +
                '}';
    }
}
