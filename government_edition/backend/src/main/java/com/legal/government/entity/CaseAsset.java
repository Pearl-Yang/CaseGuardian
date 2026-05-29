package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Case asset entity - 涉案财物实体
 * 支持查封、扣押、冻结等涉案财物的管理
 */
@TableName("case_asset")
public class CaseAsset {
    
    /** 财物状态常量 */
    public static final String STATUS_FROZEN = "frozen";         // 冻结
    public static final String STATUS_SEIZED = "seized";         // 扣押
    public static final String STATUS_FORFEITED = "forfeited";   // 没收
    public static final String STATUS_RETURNED = "returned";      // 已返还
    public static final String STATUS_DESTROYED = "destroyed";   // 已销毁
    
    /** 财物类型常量 */
    public static final String TYPE_MONEY = "money";             // 资金
    public static final String TYPE_PROPERTY = "property";        // 房产
    public static final String TYPE_VEHICLE = "vehicle";          // 车辆
    public static final String TYPE_EVIDENCE = "evidence";        // 证据物品
    public static final String TYPE_OTHER = "other";              // 其他
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long caseId;

    private String assetName;

    private String assetType;

    private String description;

    private Integer quantity;

    private String unit;

    private BigDecimal estimatedValue;

    private BigDecimal actualValue;

    private String status;

    private String custodian;

    private String storageLocation;

    private LocalDateTime seizureDate;
    
    /** 冻结日期（冻结操作专用） */
    private LocalDateTime freezeDate;
    
    /** 解冻日期 */
    private LocalDateTime unfreezeDate;

    private LocalDateTime releaseDate;
    
    /** 流程阶段：SEIZURE-查封, DETAIN-扣押, FREEZE-冻结, FORFEIT-没收, RETURN-返还, DESTROY-销毁 */
    private String currentStage;
    
    /** 阶段开始日期 */
    private LocalDate stageStartDate;
    
    /** 阶段截止日期 */
    private LocalDate stageDeadlineDate;
    
    /** 法定时限天数 */
    private Integer legalDeadlineDays;
    
    /** 承办人自定义提前提醒天数 */
    private Integer customRemindDays;
    
    /** 下一步流程阶段 */
    private String nextStage;
    
    /** 下一步操作描述 */
    private String nextOperation;
    
    /** 是否已生成预警 */
    private Boolean hasWarning;
    
    /** 预警ID（关联预警表） */
    private Long warningId;

    private String remarks;

    private Long createUserId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    
    /** 案件编号（冗余字段，方便查询） */
    private String caseNo;

    @TableLogic
    private Integer deleted;

    // Getter/Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }

    public BigDecimal getActualValue() { return actualValue; }
    public void setActualValue(BigDecimal actualValue) { this.actualValue = actualValue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCustodian() { return custodian; }
    public void setCustodian(String custodian) { this.custodian = custodian; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public LocalDateTime getSeizureDate() { return seizureDate; }
    public void setSeizureDate(LocalDateTime seizureDate) { this.seizureDate = seizureDate; }

    public LocalDateTime getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDateTime releaseDate) { this.releaseDate = releaseDate; }
    
    public LocalDateTime getFreezeDate() { return freezeDate; }
    public void setFreezeDate(LocalDateTime freezeDate) { this.freezeDate = freezeDate; }
    
    public LocalDateTime getUnfreezeDate() { return unfreezeDate; }
    public void setUnfreezeDate(LocalDateTime unfreezeDate) { this.unfreezeDate = unfreezeDate; }
    
    public String getCurrentStage() { return currentStage; }
    public void setCurrentStage(String currentStage) { this.currentStage = currentStage; }
    
    public LocalDate getStageStartDate() { return stageStartDate; }
    public void setStageStartDate(LocalDate stageStartDate) { this.stageStartDate = stageStartDate; }
    
    public LocalDate getStageDeadlineDate() { return stageDeadlineDate; }
    public void setStageDeadlineDate(LocalDate stageDeadlineDate) { this.stageDeadlineDate = stageDeadlineDate; }
    
    public Integer getLegalDeadlineDays() { return legalDeadlineDays; }
    public void setLegalDeadlineDays(Integer legalDeadlineDays) { this.legalDeadlineDays = legalDeadlineDays; }
    
    public Integer getCustomRemindDays() { return customRemindDays; }
    public void setCustomRemindDays(Integer customRemindDays) { this.customRemindDays = customRemindDays; }
    
    public String getNextStage() { return nextStage; }
    public void setNextStage(String nextStage) { this.nextStage = nextStage; }
    
    public String getNextOperation() { return nextOperation; }
    public void setNextOperation(String nextOperation) { this.nextOperation = nextOperation; }
    
    public Boolean getHasWarning() { return hasWarning; }
    public void setHasWarning(Boolean hasWarning) { this.hasWarning = hasWarning; }
    
    public Long getWarningId() { return warningId; }
    public void setWarningId(Long warningId) { this.warningId = warningId; }
    
    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Long getCreateUserId() { return createUserId; }
    public void setCreateUserId(Long createUserId) { this.createUserId = createUserId; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }

    @Override
    public String toString() {
        return "CaseAsset{" +
                "id=" + id +
                ", caseId=" + caseId +
                ", assetName='" + assetName + '\'' +
                ", assetType='" + assetType + '\'' +
                ", description='" + description + '\'' +
                ", quantity=" + quantity +
                ", unit='" + unit + '\'' +
                ", estimatedValue=" + estimatedValue +
                ", actualValue=" + actualValue +
                ", status='" + status + '\'' +
                ", custodian='" + custodian + '\'' +
                ", storageLocation='" + storageLocation + '\'' +
                ", seizureDate=" + seizureDate +
                ", releaseDate=" + releaseDate +
                ", remarks='" + remarks + '\'' +
                ", createUserId=" + createUserId +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaseAsset caseAsset = (CaseAsset) o;
        return id != null && id.equals(caseAsset.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
