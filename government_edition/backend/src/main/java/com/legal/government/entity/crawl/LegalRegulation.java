package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

/**
 * Legal regulation entity
 */
@TableName("legal_regulation")
public class LegalRegulation {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("regulation_type")
    private String regulationType;

    @TableField("title")
    private String title;

    @TableField("document_no")
    private String documentNo;

    @TableField("issue_dept")
    private String issueDept;

    @TableField("issue_date")
    private Date issueDate;

    @TableField("effective_date")
    private Date effectiveDate;

    @TableField("content")
    private String content;

    @TableField("content_summary")
    private String contentSummary;

    @TableField("category")
    private String category;

    @TableField("keywords")
    private String keywords;

    @TableField("source_url")
    private String sourceUrl;

    @TableField("status")
    private String status;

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

    public String getRegulationType() {
        return regulationType;
    }

    public void setRegulationType(String regulationType) {
        this.regulationType = regulationType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDocumentNo() {
        return documentNo;
    }

    public void setDocumentNo(String documentNo) {
        this.documentNo = documentNo;
    }

    public String getIssueDept() {
        return issueDept;
    }

    public void setIssueDept(String issueDept) {
        this.issueDept = issueDept;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Date issueDate) {
        this.issueDate = issueDate;
    }

    public Date getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(Date effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentSummary() {
        return contentSummary;
    }

    public void setContentSummary(String contentSummary) {
        this.contentSummary = contentSummary;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
        return "LegalRegulation{" +
                "id=" + id +
                ", regulationType='" + regulationType + '\'' +
                ", title='" + title + '\'' +
                ", documentNo='" + documentNo + '\'' +
                ", issueDept='" + issueDept + '\'' +
                ", issueDate=" + issueDate +
                ", effectiveDate=" + effectiveDate +
                ", category='" + category + '\'' +
                ", keywords='" + keywords + '\'' +
                ", sourceUrl='" + sourceUrl + '\'' +
                ", status='" + status + '\'' +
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
        LegalRegulation that = (LegalRegulation) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
