package com.legal.government.entity.crawl;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Case procedure spec entity
 */
@TableName("case_procedure_spec")
public class CaseProcedureSpec {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("procedure_code")
    private String procedureCode;

    @TableField("procedure_name")
    private String procedureName;

    @TableField("category")
    private String category;

    @TableField("stage")
    private String stage;

    @TableField("order_index")
    private Integer orderIndex;

    @TableField("description")
    private String description;

    @TableField("legal_basis")
    private String legalBasis;

    @TableField("required_documents")
    private String requiredDocuments;

    @TableField("time_limit_days")
    private Integer timeLimitDays;

    @TableField("time_limit_basis")
    private String timeLimitBasis;

    @TableField("responsible_role")
    private String responsibleRole;

    @TableField("key_points")
    private String keyPoints;

    @TableField("common_problems")
    private String commonProblems;

    @TableField("quality_requirements")
    private String qualityRequirements;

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

    public String getProcedureCode() {
        return procedureCode;
    }

    public void setProcedureCode(String procedureCode) {
        this.procedureCode = procedureCode;
    }

    public String getProcedureName() {
        return procedureName;
    }

    public void setProcedureName(String procedureName) {
        this.procedureName = procedureName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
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

    public String getRequiredDocuments() {
        return requiredDocuments;
    }

    public void setRequiredDocuments(String requiredDocuments) {
        this.requiredDocuments = requiredDocuments;
    }

    public Integer getTimeLimitDays() {
        return timeLimitDays;
    }

    public void setTimeLimitDays(Integer timeLimitDays) {
        this.timeLimitDays = timeLimitDays;
    }

    public String getTimeLimitBasis() {
        return timeLimitBasis;
    }

    public void setTimeLimitBasis(String timeLimitBasis) {
        this.timeLimitBasis = timeLimitBasis;
    }

    public String getResponsibleRole() {
        return responsibleRole;
    }

    public void setResponsibleRole(String responsibleRole) {
        this.responsibleRole = responsibleRole;
    }

    public String getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(String keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getCommonProblems() {
        return commonProblems;
    }

    public void setCommonProblems(String commonProblems) {
        this.commonProblems = commonProblems;
    }

    public String getQualityRequirements() {
        return qualityRequirements;
    }

    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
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
        return "CaseProcedureSpec{" +
                "id=" + id +
                ", procedureCode='" + procedureCode + '\'' +
                ", procedureName='" + procedureName + '\'' +
                ", category='" + category + '\'' +
                ", stage='" + stage + '\'' +
                ", orderIndex=" + orderIndex +
                ", description='" + description + '\'' +
                ", legalBasis='" + legalBasis + '\'' +
                ", timeLimitDays=" + timeLimitDays +
                ", timeLimitBasis='" + timeLimitBasis + '\'' +
                ", responsibleRole='" + responsibleRole + '\'' +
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
        CaseProcedureSpec that = (CaseProcedureSpec) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
