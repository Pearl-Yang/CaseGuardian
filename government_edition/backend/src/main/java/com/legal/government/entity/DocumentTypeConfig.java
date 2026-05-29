package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Document type config entity
 */
@TableName("document_type_config")
public class DocumentTypeConfig {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("doc_code")
    private String docCode;

    @TableField("doc_name")
    private String docName;

    @TableField("doc_category")
    private String docCategory;

    @TableField("structure_template")
    private String structureTemplate;

    @TableField("section_mapping")
    private String sectionMapping;

    @TableField("extraction_strategy")
    private String extractionStrategy;

    @TableField("nlp_prompt_template")
    private String nlpPromptTemplate;

    @TableField("priority")
    private Integer priority;

    @TableField("version")
    private String version;

    @TableField("is_active")
    private Boolean isActive;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDocCode() {
        return docCode;
    }

    public void setDocCode(String docCode) {
        this.docCode = docCode;
    }

    public String getDocName() {
        return docName;
    }

    public void setDocName(String docName) {
        this.docName = docName;
    }

    public String getDocCategory() {
        return docCategory;
    }

    public void setDocCategory(String docCategory) {
        this.docCategory = docCategory;
    }

    public String getStructureTemplate() {
        return structureTemplate;
    }

    public void setStructureTemplate(String structureTemplate) {
        this.structureTemplate = structureTemplate;
    }

    public String getSectionMapping() {
        return sectionMapping;
    }

    public void setSectionMapping(String sectionMapping) {
        this.sectionMapping = sectionMapping;
    }

    public String getExtractionStrategy() {
        return extractionStrategy;
    }

    public void setExtractionStrategy(String extractionStrategy) {
        this.extractionStrategy = extractionStrategy;
    }

    public String getNlpPromptTemplate() {
        return nlpPromptTemplate;
    }

    public void setNlpPromptTemplate(String nlpPromptTemplate) {
        this.nlpPromptTemplate = nlpPromptTemplate;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "DocumentTypeConfig{" +
                "id=" + id +
                ", docCode='" + docCode + '\'' +
                ", docName='" + docName + '\'' +
                ", docCategory='" + docCategory + '\'' +
                ", structureTemplate='" + structureTemplate + '\'' +
                ", sectionMapping='" + sectionMapping + '\'' +
                ", extractionStrategy='" + extractionStrategy + '\'' +
                ", nlpPromptTemplate='" + nlpPromptTemplate + '\'' +
                ", priority=" + priority +
                ", version='" + version + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentTypeConfig that = (DocumentTypeConfig) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
