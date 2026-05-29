package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case information entity
 */
@TableName("case_info")
public class CaseInfo {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_name")
    private String caseName;

    @TableField("case_type")
    private String caseType;

    @TableField("case_category")
    private String caseCategory;

    @TableField("court")
    private String court;

    @TableField("trial_court")
    private String trialCourt;

    @TableField("case_cause")
    private String caseCause;

    @TableField("parties")
    private String parties;

    @TableField("facts")
    private String facts;

    @TableField("status")
    private String status;

    @TableField("current_stage_code")
    private String currentStageCode;

    @TableField("current_stage_name")
    private String currentStageName;

    @TableField("accept_date")
    private LocalDate acceptDate;

    @TableField("filing_date")
    private LocalDate filingDate;

    @TableField("closed_date")
    private LocalDate closedDate;

    @TableField("archived_date")
    private LocalDate archivedDate;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("handler_name")
    private String handlerName;

    @TableField("department_id")
    private Long departmentId;

    @TableField("department_name")
    private String departmentName;

    @TableField("judge_name")
    private String judgeName;

    @TableField("clerk_name")
    private String clerkName;

    @TableField("judgment_result")
    private String judgmentResult;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getCaseCategory() {
        return caseCategory;
    }

    public void setCaseCategory(String caseCategory) {
        this.caseCategory = caseCategory;
    }

    public String getCourt() {
        return court;
    }

    public void setCourt(String court) {
        this.court = court;
    }

    public String getTrialCourt() {
        return trialCourt;
    }

    public void setTrialCourt(String trialCourt) {
        this.trialCourt = trialCourt;
    }

    public String getCaseCause() {
        return caseCause;
    }

    public void setCaseCause(String caseCause) {
        this.caseCause = caseCause;
    }

    public String getParties() {
        return parties;
    }

    public void setParties(String parties) {
        this.parties = parties;
    }

    public String getFacts() {
        return facts;
    }

    public void setFacts(String facts) {
        this.facts = facts;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCurrentStageCode() {
        return currentStageCode;
    }

    public void setCurrentStageCode(String currentStageCode) {
        this.currentStageCode = currentStageCode;
    }

    public String getCurrentStageName() {
        return currentStageName;
    }

    public void setCurrentStageName(String currentStageName) {
        this.currentStageName = currentStageName;
    }

    public LocalDate getAcceptDate() {
        return acceptDate;
    }

    public void setAcceptDate(LocalDate acceptDate) {
        this.acceptDate = acceptDate;
    }

    public LocalDate getFilingDate() {
        return filingDate;
    }

    public void setFilingDate(LocalDate filingDate) {
        this.filingDate = filingDate;
    }

    public LocalDate getClosedDate() {
        return closedDate;
    }

    public void setClosedDate(LocalDate closedDate) {
        this.closedDate = closedDate;
    }

    public LocalDate getArchivedDate() {
        return archivedDate;
    }

    public void setArchivedDate(LocalDate archivedDate) {
        this.archivedDate = archivedDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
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

    public String getJudgeName() {
        return judgeName;
    }

    public void setJudgeName(String judgeName) {
        this.judgeName = judgeName;
    }

    public String getClerkName() {
        return clerkName;
    }

    public void setClerkName(String clerkName) {
        this.clerkName = clerkName;
    }

    public String getJudgmentResult() {
        return judgmentResult;
    }

    public void setJudgmentResult(String judgmentResult) {
        this.judgmentResult = judgmentResult;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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
        return "CaseInfo{" +
                "id=" + id +
                ", caseNo='" + caseNo + '\'' +
                ", caseName='" + caseName + '\'' +
                ", caseType='" + caseType + '\'' +
                ", caseCategory='" + caseCategory + '\'' +
                ", court='" + court + '\'' +
                ", trialCourt='" + trialCourt + '\'' +
                ", caseCause='" + caseCause + '\'' +
                ", parties='" + parties + '\'' +
                ", facts='" + facts + '\'' +
                ", status='" + status + '\'' +
                ", currentStageCode='" + currentStageCode + '\'' +
                ", currentStageName='" + currentStageName + '\'' +
                ", acceptDate=" + acceptDate +
                ", filingDate=" + filingDate +
                ", closedDate=" + closedDate +
                ", archivedDate=" + archivedDate +
                ", amount=" + amount +
                ", handlerId=" + handlerId +
                ", handlerName='" + handlerName + '\'' +
                ", departmentId=" + departmentId +
                ", departmentName='" + departmentName + '\'' +
                ", judgeName='" + judgeName + '\'' +
                ", clerkName='" + clerkName + '\'' +
                ", judgmentResult='" + judgmentResult + '\'' +
                ", remark='" + remark + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseInfo caseInfo = (CaseInfo) o;
        return Objects.equals(id, caseInfo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
