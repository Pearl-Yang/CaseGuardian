package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 银行账户配置实体
 */
@TableName("bank_account_config")
public class BankAccountConfig {
    
    public static final String ACCOUNT_TYPE_CORPORATE = "CORPORATE";
    public static final String ACCOUNT_TYPE_SPECIAL = "SPECIAL";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 银行账号 */
    private String accountNo;
    
    /** 账户名称 */
    private String accountName;
    
    /** 银行代码 */
    private String bankCode;
    
    /** 银行名称 */
    private String bankName;
    
    /** 支行名称 */
    private String branchBankName;
    
    /** 支行联行号 */
    private String branchBankCode;
    
    /** 账户类型 */
    private String accountType;
    
    /** 用途说明 */
    private String purpose;
    
    /** 银行API对接地址 */
    private String apiEndpoint;
    
    /** API密钥 */
    private String apiKey;
    
    /** 是否启用 */
    private Integer isActive;
    
    /** 是否主账户 */
    private Integer isMain;
    
    /** 当前余额 */
    private BigDecimal balance;
    
    /** 余额预警阈值 */
    private BigDecimal alertThreshold;
    
    /** 联系人 */
    private String contactPerson;
    
    /** 联系电话 */
    private String contactPhone;
    
    /** 备注 */
    private String remarks;
    
    /** 最后同步时间 */
    private LocalDateTime lastSyncTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getBranchBankName() { return branchBankName; }
    public void setBranchBankName(String branchBankName) { this.branchBankName = branchBankName; }

    public String getBranchBankCode() { return branchBankCode; }
    public void setBranchBankCode(String branchBankCode) { this.branchBankCode = branchBankCode; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getApiEndpoint() { return apiEndpoint; }
    public void setApiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public Integer getIsMain() { return isMain; }
    public void setIsMain(Integer isMain) { this.isMain = isMain; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public BigDecimal getAlertThreshold() { return alertThreshold; }
    public void setAlertThreshold(BigDecimal alertThreshold) { this.alertThreshold = alertThreshold; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getLastSyncTime() { return lastSyncTime; }
    public void setLastSyncTime(LocalDateTime lastSyncTime) { this.lastSyncTime = lastSyncTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
