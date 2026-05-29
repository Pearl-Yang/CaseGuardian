package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case document spec entity
 */
@TableName("case_document_spec")
public class CaseDocumentSpec {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("document_code")
    private String documentCode;

    @TableField("document_name")
    private String documentName;

    @TableField("category")
    private String category;

    @TableField("sub_category")
    private String subCategory;

    @TableField("order_index")
    private Integer orderIndex;

    @TableField("applicable_stage")
    private String applicableStage;

    @TableField("description")
    private String description;

    @TableField("legal_basis")
    private String legalBasis;

    @TableField("required_fields")
    private String requiredFields;

    @TableField("format_spec")
    private String formatSpec;

    @TableField("template_url")
    private String templateUrl;

    @TableField("sample_url")
    private String sampleUrl;

    @TableField("key_points")
    private String keyPoints;

    @TableField("common_errors")
    private String commonErrors;

    @TableField("quality_checklist")
    private String qualityChecklist;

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

    public String getDocumentCode() {
        return documentCode;
    }

    public void setDocumentCode(String documentCode) {
        this.documentCode = documentCode;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public String getApplicableStage() {
        return applicableStage;
    }

    public void setApplicableStage(String applicableStage) {
        this.applicableStage = applicableStage;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLegalBasis() {
        return legalBasis;
    }

    public void setLegalBasis(String legalBasis) {
        this.legalBasis = legalBasis;
    }

    public String getRequiredFields() {
        return requiredFields;
    }

    public void setRequiredFields(String requiredFields) {
        this.requiredFields = requiredFields;
    }

    public String getFormatSpec() {
        return formatSpec;
    }

    public void setFormatSpec(String formatSpec) {
        this.formatSpec = formatSpec;
    }

    public String getTemplateUrl() {
        return templateUrl;
    }

    public void setTemplateUrl(String templateUrl) {
        this.templateUrl = templateUrl;
    }

    public String getSampleUrl() {
        return sampleUrl;
    }

    public void setSampleUrl(String sampleUrl) {
        this.sampleUrl = sampleUrl;
    }

    public String getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(String keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getCommonErrors() {
        return commonErrors;
    }

    public void setCommonErrors(String commonErrors) {
        this.commonErrors = commonErrors;
    }

    public String getQualityChecklist() {
        return qualityChecklist;
    }

    public void setQualityChecklist(String qualityChecklist) {
        this.qualityChecklist = qualityChecklist;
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
        return "CaseDocumentSpec{" +
                "id=" + id +
                ", documentCode='" + documentCode + '\'' +
                ", documentName='" + documentName + '\'' +
                ", category='" + category + '\'' +
                ", subCategory='" + subCategory + '\'' +
                ", orderIndex=" + orderIndex +
                ", applicableStage='" + applicableStage + '\'' +
                ", description='" + description + '\'' +
                ", legalBasis='" + legalBasis + '\'' +
                ", formatSpec='" + formatSpec + '\'' +
                ", templateUrl='" + templateUrl + '\'' +
                ", sampleUrl='" + sampleUrl + '\'' +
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
        CaseDocumentSpec that = (CaseDocumentSpec) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
