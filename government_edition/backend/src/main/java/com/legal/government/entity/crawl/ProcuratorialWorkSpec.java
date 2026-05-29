package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Procuratorial work spec entity
 */
@TableName("procuratorial_work_spec")
public class ProcuratorialWorkSpec {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("spec_code")
    private String specCode;

    @TableField("spec_title")
    private String specTitle;

    @TableField("spec_type")
    private String specType;

    @TableField("category")
    private String category;

    @TableField("department")
    private String department;

    @TableField("content")
    private String content;

    @TableField("key_provisions")
    private String keyProvisions;

    @TableField("publish_dept")
    private String publishDept;

    @TableField("document_no")
    private String documentNo;

    @TableField("attachment_url")
    private String attachmentUrl;

    @TableField("source_url")
    private String sourceUrl;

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

    public String getSpecCode() {
        return specCode;
    }

    public void setSpecCode(String specCode) {
        this.specCode = specCode;
    }

    public String getSpecTitle() {
        return specTitle;
    }

    public void setSpecTitle(String specTitle) {
        this.specTitle = specTitle;
    }

    public String getSpecType() {
        return specType;
    }

    public void setSpecType(String specType) {
        this.specType = specType;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getKeyProvisions() {
        return keyProvisions;
    }

    public void setKeyProvisions(String keyProvisions) {
        this.keyProvisions = keyProvisions;
    }

    public String getPublishDept() {
        return publishDept;
    }

    public void setPublishDept(String publishDept) {
        this.publishDept = publishDept;
    }

    public String getDocumentNo() {
        return documentNo;
    }

    public void setDocumentNo(String documentNo) {
        this.documentNo = documentNo;
    }

    public String getAttachmentUrl() {
        return attachmentUrl;
    }

    public void setAttachmentUrl(String attachmentUrl) {
        this.attachmentUrl = attachmentUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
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
        return "ProcuratorialWorkSpec{" +
                "id=" + id +
                ", specCode='" + specCode + '\'' +
                ", specTitle='" + specTitle + '\'' +
                ", specType='" + specType + '\'' +
                ", category='" + category + '\'' +
                ", department='" + department + '\'' +
                ", publishDept='" + publishDept + '\'' +
                ", documentNo='" + documentNo + '\'' +
                ", sourceUrl='" + sourceUrl + '\'' +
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
        ProcuratorialWorkSpec that = (ProcuratorialWorkSpec) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
