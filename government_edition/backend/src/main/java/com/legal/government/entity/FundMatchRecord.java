package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 款项匹配记录实体
 */
@TableName("fund_match_record")
public class FundMatchRecord {
    
    public static final String MATCH_TYPE_CASE_NO = "CASE_NO";
    public static final String MATCH_TYPE_PARTY_NAME = "PARTY_NAME";
    public static final String MATCH_TYPE_KEYWORD = "KEYWORD";
    public static final String MATCH_TYPE_MANUAL = "MANUAL";
    public static final String MATCH_TYPE_AUTO = "AUTO";
    
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    
    public static final String OPERATE_TYPE_CREATE = "CREATE";
    public static final String OPERATE_TYPE_AUTO_MATCH = "AUTO_MATCH";
    public static final String OPERATE_TYPE_MANUAL_MATCH = "MANUAL_MATCH";
    public static final String OPERATE_TYPE_CONFIRM = "CONFIRM";
    public static final String OPERATE_TYPE_REJECT = "REJECT";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 款项ID */
    private Long fundTransactionId;
    
    /** 关联案件ID */
    private Long caseId;
    
    /** 关联案件编号 */
    private String caseNo;
    
    /** 关联案件名称 */
    private String caseName;
    
    /** 关联财物ID */
    private Long assetId;
    
    /** 匹配类型 */
    private String matchType;
    
    /** 匹配方式 */
    private String matchMethod;
    
    /** 匹配字段详情 */
    private String matchFields;
    
    /** 匹配置信度 */
    private BigDecimal matchConfidence;
    
    /** 是否最终匹配结果 */
    private Integer isFinal;
    
    /** 状态 */
    private String status;
    
    /** 确认时间 */
    private LocalDateTime confirmTime;
    
    /** 确认人ID */
    private Long confirmUserId;
    
    /** 确认人姓名 */
    private String confirmUserName;
    
    /** 拒绝原因 */
    private String rejectReason;
    
    /** 操作人ID */
    private Long operatorId;
    
    /** 操作人姓名 */
    private String operatorName;
    
    /** 操作时间 */
    private LocalDateTime operateTime;
    
    /** 操作类型 */
    private String operateType;
    
    /** 操作备注 */
    private String operateRemark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFundTransactionId() { return fundTransactionId; }
    public void setFundTransactionId(Long fundTransactionId) { this.fundTransactionId = fundTransactionId; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }

    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getMatchType() { return matchType; }
    public void setMatchType(String matchType) { this.matchType = matchType; }

    public String getMatchMethod() { return matchMethod; }
    public void setMatchMethod(String matchMethod) { this.matchMethod = matchMethod; }

    public String getMatchFields() { return matchFields; }
    public void setMatchFields(String matchFields) { this.matchFields = matchFields; }

    public BigDecimal getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(BigDecimal matchConfidence) { this.matchConfidence = matchConfidence; }

    public Integer getIsFinal() { return isFinal; }
    public void setIsFinal(Integer isFinal) { this.isFinal = isFinal; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }

    public Long getConfirmUserId() { return confirmUserId; }
    public void setConfirmUserId(Long confirmUserId) { this.confirmUserId = confirmUserId; }

    public String getConfirmUserName() { return confirmUserName; }
    public void setConfirmUserName(String confirmUserName) { this.confirmUserName = confirmUserName; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public LocalDateTime getOperateTime() { return operateTime; }
    public void setOperateTime(LocalDateTime operateTime) { this.operateTime = operateTime; }

    public String getOperateType() { return operateType; }
    public void setOperateType(String operateType) { this.operateType = operateType; }

    public String getOperateRemark() { return operateRemark; }
    public void setOperateRemark(String operateRemark) { this.operateRemark = operateRemark; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
