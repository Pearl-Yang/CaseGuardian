package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 多发问题汇总实体
 * 用于统计和展示高频出现的问题，方便办案人员查阅借鉴
 */
@TableName("frequent_issue_summary")
public class FrequentIssue {

    // 问题等级
    public static final String LEVEL_CRITICAL = "critical";
    public static final String LEVEL_MAJOR = "major";
    public static final String LEVEL_MINOR = "minor";
    public static final String LEVEL_INFO = "info";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 问题编码（来自质量规则）
     */
    @TableField("issue_code")
    private String issueCode;

    /**
     * 问题描述
     */
    @TableField("issue_description")
    private String issueDescription;

    /**
     * 问题类别（程序违规、文书不规范、证据问题等）
     */
    @TableField("issue_category")
    private String issueCategory;

    /**
     * 问题等级
     */
    @TableField("issue_level")
    private String issueLevel;

    /**
     * 发生次数
     */
    @TableField("occurrence_count")
    private Integer occurrenceCount;

    /**
     * 涉及案件数
     */
    @TableField("case_count")
    private Integer caseCount;

    /**
     * 涉及部门ID
     */
    @TableField("dept_id")
    private Long deptId;

    /**
     * 涉及部门名称
     */
    @TableField("dept_name")
    private String deptName;

    /**
     * 案件类型
     */
    @TableField("case_type")
    private String caseType;

    /**
     * 法律依据
     */
    @TableField("legal_basis")
    private String legalBasis;

    /**
     * 整改建议
     */
    @TableField("suggestion")
    private String suggestion;

    /**
     * 典型案例ID（展示一个典型案例作为参考）
     */
    @TableField("typical_case_id")
    private Long typicalCaseId;

    /**
     * 典型案例名称
     */
    @TableField("typical_case_name")
    private String typicalCaseName;

    /**
     * 典型案例评分
     */
    @TableField("typical_case_score")
    private BigDecimal typicalCaseScore;

    /**
     * 最近发生时间
     */
    @TableField("last_occurrence_time")
    private LocalDateTime lastOccurrenceTime;

    /**
     * 首次发生时间
     */
    @TableField("first_occurrence_time")
    private LocalDateTime firstOccurrenceTime;

    /**
     * 统计周期开始时间
     */
    @TableField("period_start")
    private LocalDateTime periodStart;

    /**
     * 统计周期结束时间
     */
    @TableField("period_end")
    private LocalDateTime periodEnd;

    /**
     * 占比（百分比）
     */
    @TableField("percentage")
    private BigDecimal percentage;

    /**
     * 排序权重（综合考虑频率和严重程度）
     */
    @TableField("sort_weight")
    private BigDecimal sortWeight;

    /**
     * 状态（ACTIVE/ARCHIVED）
     */
    @TableField("status")
    private String status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Boolean deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIssueCode() { return issueCode; }
    public void setIssueCode(String issueCode) { this.issueCode = issueCode; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }

    public String getIssueCategory() { return issueCategory; }
    public void setIssueCategory(String issueCategory) { this.issueCategory = issueCategory; }

    public String getIssueLevel() { return issueLevel; }
    public void setIssueLevel(String issueLevel) { this.issueLevel = issueLevel; }

    public Integer getOccurrenceCount() { return occurrenceCount; }
    public void setOccurrenceCount(Integer occurrenceCount) { this.occurrenceCount = occurrenceCount; }

    public Integer getCaseCount() { return caseCount; }
    public void setCaseCount(Integer caseCount) { this.caseCount = caseCount; }

    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public Long getTypicalCaseId() { return typicalCaseId; }
    public void setTypicalCaseId(Long typicalCaseId) { this.typicalCaseId = typicalCaseId; }

    public String getTypicalCaseName() { return typicalCaseName; }
    public void setTypicalCaseName(String typicalCaseName) { this.typicalCaseName = typicalCaseName; }

    public BigDecimal getTypicalCaseScore() { return typicalCaseScore; }
    public void setTypicalCaseScore(BigDecimal typicalCaseScore) { this.typicalCaseScore = typicalCaseScore; }

    public LocalDateTime getLastOccurrenceTime() { return lastOccurrenceTime; }
    public void setLastOccurrenceTime(LocalDateTime lastOccurrenceTime) { this.lastOccurrenceTime = lastOccurrenceTime; }

    public LocalDateTime getFirstOccurrenceTime() { return firstOccurrenceTime; }
    public void setFirstOccurrenceTime(LocalDateTime firstOccurrenceTime) { this.firstOccurrenceTime = firstOccurrenceTime; }

    public LocalDateTime getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDateTime periodStart) { this.periodStart = periodStart; }

    public LocalDateTime getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDateTime periodEnd) { this.periodEnd = periodEnd; }

    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }

    public BigDecimal getSortWeight() { return sortWeight; }
    public void setSortWeight(BigDecimal sortWeight) { this.sortWeight = sortWeight; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }
}
