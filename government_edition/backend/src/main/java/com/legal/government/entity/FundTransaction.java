package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 涉案款项实体
 */
@TableName("fund_transaction")
public class FundTransaction {
    
    public static final String MATCH_STATUS_UNMATCHED = "UNMATCHED";
    public static final String MATCH_STATUS_AUTO_MATCHED = "AUTO_MATCHED";
    public static final String MATCH_STATUS_MANUAL_MATCHED = "MANUAL_MATCHED";
    public static final String MATCH_STATUS_PENDING_CONFIRM = "PENDING_CONFIRM";
    public static final String MATCH_STATUS_CONFIRMED = "CONFIRMED";
    
    public static final String TRANSACTION_TYPE_INCOME = "INCOME";
    public static final String TRANSACTION_TYPE_EXPENSE = "EXPENSE";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 交易流水号 */
    private String transactionNo;
    
    /** 银行代码 */
    private String bankCode;
    
    /** 银行名称 */
    private String bankName;
    
    /** 收款账户 */
    private String accountNo;
    
    /** 账户名称 */
    private String accountName;
    
    /** 交易金额 */
    private BigDecimal amount;
    
    /** 币种 */
    private String currency;
    
    /** 交易类型 */
    private String transactionType;
    
    /** 交易日期时间 */
    private LocalDateTime transactionDate;
    
    /** 到账日期时间 */
    private LocalDateTime arrivalDate;
    
    /** 用途/附言 */
    private String purpose;
    
    /** 备注 */
    private String remark;
    
    /** 来源系统 */
    private String sourceSystem;
    
    /** 原始数据 */
    private String rawData;
    
    // 匹配状态
    private String matchStatus;
    private Long matchCaseId;
    private String matchCaseNo;
    private Long matchAssetId;
    private BigDecimal matchConfidence;
    private String matchKeywords;
    private LocalDateTime matchTime;
    private Long matchUserId;
    private String matchUserName;
    private LocalDateTime confirmTime;
    private Long confirmUserId;
    private String confirmUserName;
    
    // 推送状态
    private String pushStatus;
    private LocalDateTime pushTime;
    private LocalDateTime receiveTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTransactionNo() { return transactionNo; }
    public void setTransactionNo(String transactionNo) { this.transactionNo = transactionNo; }

    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }

    public LocalDateTime getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDateTime arrivalDate) { this.arrivalDate = arrivalDate; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }

    public String getRawData() { return rawData; }
    public void setRawData(String rawData) { this.rawData = rawData; }

    public String getMatchStatus() { return matchStatus; }
    public void setMatchStatus(String matchStatus) { this.matchStatus = matchStatus; }

    public Long getMatchCaseId() { return matchCaseId; }
    public void setMatchCaseId(Long matchCaseId) { this.matchCaseId = matchCaseId; }

    public String getMatchCaseNo() { return matchCaseNo; }
    public void setMatchCaseNo(String matchCaseNo) { this.matchCaseNo = matchCaseNo; }

    public Long getMatchAssetId() { return matchAssetId; }
    public void setMatchAssetId(Long matchAssetId) { this.matchAssetId = matchAssetId; }

    public BigDecimal getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(BigDecimal matchConfidence) { this.matchConfidence = matchConfidence; }

    public String getMatchKeywords() { return matchKeywords; }
    public void setMatchKeywords(String matchKeywords) { this.matchKeywords = matchKeywords; }

    public LocalDateTime getMatchTime() { return matchTime; }
    public void setMatchTime(LocalDateTime matchTime) { this.matchTime = matchTime; }

    public Long getMatchUserId() { return matchUserId; }
    public void setMatchUserId(Long matchUserId) { this.matchUserId = matchUserId; }

    public String getMatchUserName() { return matchUserName; }
    public void setMatchUserName(String matchUserName) { this.matchUserName = matchUserName; }

    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }

    public Long getConfirmUserId() { return confirmUserId; }
    public void setConfirmUserId(Long confirmUserId) { this.confirmUserId = confirmUserId; }

    public String getConfirmUserName() { return confirmUserName; }
    public void setConfirmUserName(String confirmUserName) { this.confirmUserName = confirmUserName; }

    public String getPushStatus() { return pushStatus; }
    public void setPushStatus(String pushStatus) { this.pushStatus = pushStatus; }

    public LocalDateTime getPushTime() { return pushTime; }
    public void setPushTime(LocalDateTime pushTime) { this.pushTime = pushTime; }

    public LocalDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(LocalDateTime receiveTime) { this.receiveTime = receiveTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
