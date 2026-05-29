package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

/**
 * Typical case entity
 */
@TableName("typical_case")
public class TypicalCase {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_no")
    private String caseNo;

    @TableField("case_title")
    private String caseTitle;

    @TableField("case_type")
    private String caseType;

    @TableField("case_category")
    private String caseCategory;

    @TableField("court")
    private String court;

    @TableField("trial_court")
    private String trialCourt;

    @TableField("judge_name")
    private String judgeName;

    @TableField("prosecutor_name")
    private String prosecutorName;

    @TableField("defendant")
    private String defendant;

    @TableField("accept_date")
    private Date acceptDate;

    @TableField("filing_date")
    private Date filingDate;

    @TableField("trial_date")
    private Date trialDate;

    @TableField("closed_date")
    private Date closedDate;

    @TableField("case_cause")
    private String caseCause;

    @TableField("facts")
    private String facts;

    @TableField("trial_process")
    private String trialProcess;

    @TableField("judgment_result")
    private String judgmentResult;

    @TableField("legal_basis")
    private String legalBasis;

    @TableField("case_highlight")
    private String caseHighlight;

    @TableField("case_significance")
    private String caseSignificance;

    @TableField("source_url")
    private String sourceUrl;

    @TableField("source_dept")
    private String sourceDept;

    @TableField("publish_date")
    private Date publishDate;

    @TableField("tags")
    private String tags;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    private LocalDateTime crawlTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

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

    public String getCaseTitle() {
        return caseTitle;
    }

    public void setCaseTitle(String caseTitle) {
        this.caseTitle = caseTitle;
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

    public String getJudgeName() {
        return judgeName;
    }

    public void setJudgeName(String judgeName) {
        this.judgeName = judgeName;
    }

    public String getProsecutorName() {
        return prosecutorName;
    }

    public void setProsecutorName(String prosecutorName) {
        this.prosecutorName = prosecutorName;
    }

    public String getDefendant() {
        return defendant;
    }

    public void setDefendant(String defendant) {
        this.defendant = defendant;
    }

    public Date getAcceptDate() {
        return acceptDate;
    }

    public void setAcceptDate(Date acceptDate) {
        this.acceptDate = acceptDate;
    }

    public Date getFilingDate() {
        return filingDate;
    }

    public void setFilingDate(Date filingDate) {
        this.filingDate = filingDate;
    }

    public Date getTrialDate() {
        return trialDate;
    }

    public void setTrialDate(Date trialDate) {
        this.trialDate = trialDate;
    }

    public Date getClosedDate() {
        return closedDate;
    }

    public void setClosedDate(Date closedDate) {
        this.closedDate = closedDate;
    }

    public String getCaseCause() {
        return caseCause;
    }

    public void setCaseCause(String caseCause) {
        this.caseCause = caseCause;
    }

    public String getFacts() {
        return facts;
    }

    public void setFacts(String facts) {
        this.facts = facts;
    }

    public String getTrialProcess() {
        return trialProcess;
    }

    public void setTrialProcess(String trialProcess) {
        this.trialProcess = trialProcess;
    }

    public String getJudgmentResult() {
        return judgmentResult;
    }

    public void setJudgmentResult(String judgmentResult) {
        this.judgmentResult = judgmentResult;
    }

    public String getLegalBasis() {
        return legalBasis;
    }

    public void setLegalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
    }

    public String getCaseHighlight() {
        return caseHighlight;
    }

    public void setCaseHighlight(String caseHighlight) {
        this.caseHighlight = caseHighlight;
    }

    public String getCaseSignificance() {
        return caseSignificance;
    }

    public void setCaseSignificance(String caseSignificance) {
        this.caseSignificance = caseSignificance;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getSourceDept() {
        return sourceDept;
    }

    public void setSourceDept(String sourceDept) {
        this.sourceDept = sourceDept;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public LocalDateTime getCrawlTime() {
        return crawlTime;
    }

    public void setCrawlTime(LocalDateTime crawlTime) {
        this.crawlTime = crawlTime;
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
        return "TypicalCase{" +
                "id=" + id +
                ", caseNo='" + caseNo + '\'' +
                ", caseTitle='" + caseTitle + '\'' +
                ", caseType='" + caseType + '\'' +
                ", caseCategory='" + caseCategory + '\'' +
                ", court='" + court + '\'' +
                ", trialCourt='" + trialCourt + '\'' +
                ", judgeName='" + judgeName + '\'' +
                ", prosecutorName='" + prosecutorName + '\'' +
                ", defendant='" + defendant + '\'' +
                ", acceptDate=" + acceptDate +
                ", filingDate=" + filingDate +
                ", trialDate=" + trialDate +
                ", closedDate=" + closedDate +
                ", caseCause='" + caseCause + '\'' +
                ", sourceUrl='" + sourceUrl + '\'' +
                ", sourceDept='" + sourceDept + '\'' +
                ", publishDate=" + publishDate +
                ", tags='" + tags + '\'' +
                ", deleted=" + deleted +
                ", crawlTime=" + crawlTime +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TypicalCase that = (TypicalCase) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
