package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 涉案财物期限预警实体
 * 用于管理和跟踪涉案财物（查封、扣押、冻结）的期限信息和预警状态
 */
@TableName("asset_deadline_warning")
public class AssetDeadlineWarning {
    
    /** 预警状态常量 */
    public static final String STATUS_NORMAL = "NORMAL";           // 正常
    public static final String STATUS_WARNING = "WARNING";        // 预警中
    public static final String STATUS_URGENT = "URGENT";          // 紧急
    public static final String STATUS_OVERDUE = "OVERDUE";        // 已超期
    
    /** 风险等级常量 */
    public static final String LEVEL_LOW = "LOW";                 // 低风险
    public static final String LEVEL_MEDIUM = "MEDIUM";           // 中风险
    public static final String LEVEL_HIGH = "HIGH";               // 高风险
    
    /** 流程阶段常量 */
    public static final String STAGE_SEIZURE = "SEIZURE";         // 查封阶段
    public static final String STAGE_DETAIN = "DETAIN";           // 扣押阶段
    public static final String STAGE_FREEZE = "FREEZE";           // 冻结阶段
    public static final String STAGE_FORFEIT = "FORFEIT";         // 没收阶段
    public static final String STAGE_RETURN = "RETURN";           // 返还阶段
    public static final String STAGE_DESTROY = "DESTROY";         // 销毁阶段
    
    /** 预警类型常量 */
    public static final String TYPE_DEADLINE_REMINDER = "DEADLINE_REMINDER";     // 期限提醒
    public static final String TYPE_PROCEDURE_NEXT = "PROCEDURE_NEXT";          // 下一步操作提示
    public static final String TYPE_LEGAL_REQUIREMENT = "LEGAL_REQUIREMENT";    // 法律要求
    public static final String TYPE_CUSTODY_EXPIRE = "CUSTODY_EXPIRE";        // 保管期限届满
    public static final String TYPE_THIRD_PARTY_RIGHTS = "THIRD_PARTY_RIGHTS"; // 第三方权益保护
    
    /** 处理状态常量 */
    public static final String HANDLE_PENDING = "PENDING";       // 待处理
    public static final String HANDLE_PROCESSING = "PROCESSING"; // 处理中
    public static final String HANDLE_COMPLETED = "COMPLETED";   // 已处理
    public static final String HANDLE_DISMISSED = "DISMISSED";   // 已忽略
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 关联的涉案财物ID */
    private Long assetId;
    
    /** 关联案件ID */
    private Long caseId;
    
    /** 案件编号 */
    private String caseNo;
    
    /** 案件名称 */
    private String caseName;
    
    /** 财物名称 */
    private String assetName;
    
    /** 财物类型：money-资金, property-房产, vehicle-车辆, evidence-证据, other-其他 */
    private String assetType;
    
    /** 当前流程阶段 */
    private String currentStage;
    
    /** 阶段开始日期 */
    private LocalDate stageStartDate;
    
    /** 阶段截止日期 */
    private LocalDate stageDeadlineDate;
    
    /** 法定时限天数 */
    private Integer legalDeadlineDays;
    
    /** 提前提醒天数（承办人自定义） */
    private Integer customRemindDays;
    
    /** 下一步流程阶段 */
    private String nextStage;
    
    /** 下一步操作描述 */
    private String nextOperation;
    
    /** 下一步操作的法律依据 */
    private String legalBasis;
    
    /** 预警类型 */
    private String warningType;
    
    /** 预警描述 */
    private String warningDescription;
    
    /** 预警级别 */
    private String warningLevel;
    
    /** 预警状态 */
    private String warningStatus;
    
    /** 处理状态 */
    private String handleStatus;
    
    /** 处理时间 */
    private LocalDateTime handleTime;
    
    /** 处理人ID */
    private Long handlerId;
    
    /** 处理备注 */
    private String handleRemark;
    
    /** 首次提醒时间 */
    private LocalDateTime firstRemindTime;
    
    /** 二次提醒时间 */
    private LocalDateTime secondRemindTime;
    
    /** 剩余天数（计算字段） */
    private Integer remainingDays;
    
    /** 预警生成时间 */
    private LocalDateTime warningTime;
    
    /** 预警原因 */
    private String warningReason;
    
    /** 处理建议 */
    private String suggestion;
    
    /** AI置信度 */
    private Integer confidence;
    
    /** 创建人ID */
    private Long createUserId;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    // ==================== 业务方法 ====================
    
    /**
     * 计算剩余天数
     */
    public void calculateRemainingDays() {
        if (stageDeadlineDate != null) {
            this.remainingDays = (int) java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.now(), stageDeadlineDate);
        }
    }
    
    /**
     * 判断是否已超期
     */
    public boolean isOverdue() {
        return remainingDays != null && remainingDays < 0;
    }
    
    /**
     * 判断是否需要预警
     */
    public boolean needsWarning() {
        if (remainingDays == null) return false;
        int remindDays = customRemindDays != null ? customRemindDays : 3;
        return remainingDays <= remindDays;
    }
    
    /**
     * 计算预警级别
     */
    public String calculateWarningLevel() {
        if (remainingDays == null) return LEVEL_LOW;
        if (remainingDays < 0) return LEVEL_HIGH;
        if (remainingDays <= 3) return LEVEL_HIGH;
        if (remainingDays <= 7) return LEVEL_MEDIUM;
        return LEVEL_LOW;
    }
    
    // ==================== Getter/Setter ====================
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }
    
    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }
    
    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }
    
    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }
    
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
    
    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }
    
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
    
    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }
    
    public String getWarningType() { return warningType; }
    public void setWarningType(String warningType) { this.warningType = warningType; }
    
    public String getWarningDescription() { return warningDescription; }
    public void setWarningDescription(String warningDescription) { this.warningDescription = warningDescription; }
    
    public String getWarningLevel() { return warningLevel; }
    public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }
    
    public String getWarningStatus() { return warningStatus; }
    public void setWarningStatus(String warningStatus) { this.warningStatus = warningStatus; }
    
    public String getHandleStatus() { return handleStatus; }
    public void setHandleStatus(String handleStatus) { this.handleStatus = handleStatus; }
    
    public LocalDateTime getHandleTime() { return handleTime; }
    public void setHandleTime(LocalDateTime handleTime) { this.handleTime = handleTime; }
    
    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }
    
    public String getHandleRemark() { return handleRemark; }
    public void setHandleRemark(String handleRemark) { this.handleRemark = handleRemark; }
    
    public LocalDateTime getFirstRemindTime() { return firstRemindTime; }
    public void setFirstRemindTime(LocalDateTime firstRemindTime) { this.firstRemindTime = firstRemindTime; }
    
    public LocalDateTime getSecondRemindTime() { return secondRemindTime; }
    public void setSecondRemindTime(LocalDateTime secondRemindTime) { this.secondRemindTime = secondRemindTime; }
    
    public Integer getRemainingDays() { return remainingDays; }
    public void setRemainingDays(Integer remainingDays) { this.remainingDays = remainingDays; }
    
    public LocalDateTime getWarningTime() { return warningTime; }
    public void setWarningTime(LocalDateTime warningTime) { this.warningTime = warningTime; }
    
    public String getWarningReason() { return warningReason; }
    public void setWarningReason(String warningReason) { this.warningReason = warningReason; }
    
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    
    public Integer getConfidence() { return confidence; }
    public void setConfidence(Integer confidence) { this.confidence = confidence; }
    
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
        return "AssetDeadlineWarning{" +
                "id=" + id +
                ", assetId=" + assetId +
                ", caseId=" + caseId +
                ", assetName='" + assetName + '\'' +
                ", currentStage='" + currentStage + '\'' +
                ", warningLevel='" + warningLevel + '\'' +
                ", warningStatus='" + warningStatus + '\'' +
                ", remainingDays=" + remainingDays +
                '}';
    }
}
