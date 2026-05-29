package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 财物同步记录实体 - 记录财物变更同步到部门负责人和全院的过程
 */
@TableName("asset_sync_record")
public class AssetSyncRecord {

    // 同步状态
    public static final String STATUS_PENDING = "PENDING";        // 待同步
    public static final String STATUS_SYNCED = "SYNCED";        // 已同步
    public static final String STATUS_FAILED = "FAILED";         // 同步失败

    // 同步范围
    public static final String SCOPE_DEPT = "DEPT";              // 部门级
    public static final String SCOPE_COURT = "COURT";            // 全院级
    public static final String SCOPE_ALL = "ALL";                // 全部

    // 操作类型
    public static final String OP_CREATE = "CREATE";             // 创建
    public static final String OP_UPDATE = "UPDATE";            // 更新
    public static final String OP_DELETE = "DELETE";             // 删除
    public static final String OP_CONFIRM = "CONFIRM";           // 确认

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 关联的财物ID
    @TableField("asset_id")
    private Long assetId;

    // 关联的案件ID
    @TableField("case_id")
    private Long caseId;

    // 案件编号
    @TableField("case_no")
    private String caseNo;

    // 案件名称
    @TableField("case_name")
    private String caseName;

    // 部门ID（承办人所在部门）
    @TableField("department_id")
    private Long departmentId;

    // 部门名称
    @TableField("department_name")
    private String departmentName;

    // 承办人ID
    @TableField("handler_id")
    private Long handlerId;

    // 承办人姓名
    @TableField("handler_name")
    private String handlerName;

    // 同步范围：DEPT-部门级, COURT-全院级, ALL-全部
    @TableField("sync_scope")
    private String syncScope;

    // 同步状态：PENDING-待同步, SYNCED-已同步, FAILED-失败
    @TableField("sync_status")
    private String syncStatus;

    // 操作类型：CREATE, UPDATE, DELETE, CONFIRM
    @TableField("operation_type")
    private String operationType;

    // 操作人ID
    @TableField("operator_id")
    private Long operatorId;

    // 操作人姓名
    @TableField("operator_name")
    private String operatorName;

    // 同步时间
    @TableField("sync_time")
    private LocalDateTime syncTime;

    // 同步备注（记录变更详情）
    @TableField("sync_remarks")
    private String syncRemarks;

    // 财物名称（冗余存储便于查看）
    @TableField("asset_name")
    private String assetName;

    // 财物类型
    @TableField("asset_type")
    private String assetType;

    // 财物价值
    @TableField("asset_value")
    private BigDecimal assetValue;

    // 财物状态
    @TableField("asset_status")
    private String assetStatus;

    // 统计数据快照（JSON格式，记录同步时的统计值）
    @TableField("statistics_snapshot")
    private String statisticsSnapshot;

    // 同步版本号（用于评审时核对）
    @TableField("sync_version")
    private Integer syncVersion;

    // 创建时间
    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getters and Setters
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

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }

    public String getHandlerName() { return handlerName; }
    public void setHandlerName(String handlerName) { this.handlerName = handlerName; }

    public String getSyncScope() { return syncScope; }
    public void setSyncScope(String syncScope) { this.syncScope = syncScope; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }

    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public LocalDateTime getSyncTime() { return syncTime; }
    public void setSyncTime(LocalDateTime syncTime) { this.syncTime = syncTime; }

    public String getSyncRemarks() { return syncRemarks; }
    public void setSyncRemarks(String syncRemarks) { this.syncRemarks = syncRemarks; }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }

    public BigDecimal getAssetValue() { return assetValue; }
    public void setAssetValue(BigDecimal assetValue) { this.assetValue = assetValue; }

    public String getAssetStatus() { return assetStatus; }
    public void setAssetStatus(String assetStatus) { this.assetStatus = assetStatus; }

    public String getStatisticsSnapshot() { return statisticsSnapshot; }
    public void setStatisticsSnapshot(String statisticsSnapshot) { this.statisticsSnapshot = statisticsSnapshot; }

    public Integer getSyncVersion() { return syncVersion; }
    public void setSyncVersion(Integer syncVersion) { this.syncVersion = syncVersion; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }

    @Override
    public String toString() {
        return "AssetSyncRecord{" +
                "id=" + id +
                ", assetId=" + assetId +
                ", caseId=" + caseId +
                ", caseName='" + caseName + '\'' +
                ", departmentId=" + departmentId +
                ", handlerId=" + handlerId +
                ", syncScope='" + syncScope + '\'' +
                ", syncStatus='" + syncStatus + '\'' +
                ", operationType='" + operationType + '\'' +
                ", operatorName='" + operatorName + '\'' +
                ", syncTime=" + syncTime +
                '}';
    }
}
