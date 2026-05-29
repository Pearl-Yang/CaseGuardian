package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 款项匹配规则实体
 */
@TableName("fund_match_rule")
public class FundMatchRule {
    
    public static final String RULE_TYPE_CASE_NO = "CASE_NO";
    public static final String RULE_TYPE_PARTY_NAME = "PARTY_NAME";
    public static final String RULE_TYPE_AMOUNT = "AMOUNT";
    public static final String RULE_TYPE_KEYWORD = "KEYWORD";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 规则代码 */
    private String ruleCode;
    
    /** 规则名称 */
    private String ruleName;
    
    /** 规则类型 */
    private String ruleType;
    
    /** 匹配模式 */
    private String matchPattern;
    
    /** 案件字段 */
    private String caseField;
    
    /** 优先级 */
    private Integer priority;
    
    /** 权重 */
    private BigDecimal weight;
    
    /** 是否正则表达式 */
    private Integer isRegex;
    
    /** 是否区分大小写 */
    private Integer caseSensitive;
    
    /** 是否启用 */
    private Integer isActive;
    
    /** 规则描述 */
    private String description;
    
    /** 测试用例 */
    private String testCases;
    
    /** 累计匹配次数 */
    private Integer matchCount;
    
    /** 成功匹配次数 */
    private Integer successCount;
    
    /** 最后匹配时间 */
    private LocalDateTime lastMatchTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }

    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }

    public String getMatchPattern() { return matchPattern; }
    public void setMatchPattern(String matchPattern) { this.matchPattern = matchPattern; }

    public String getCaseField() { return caseField; }
    public void setCaseField(String caseField) { this.caseField = caseField; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public Integer getIsRegex() { return isRegex; }
    public void setIsRegex(Integer isRegex) { this.isRegex = isRegex; }

    public Integer getCaseSensitive() { return caseSensitive; }
    public void setCaseSensitive(Integer caseSensitive) { this.caseSensitive = caseSensitive; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTestCases() { return testCases; }
    public void setTestCases(String testCases) { this.testCases = testCases; }

    public Integer getMatchCount() { return matchCount; }
    public void setMatchCount(Integer matchCount) { this.matchCount = matchCount; }

    public Integer getSuccessCount() { return successCount; }
    public void setSuccessCount(Integer successCount) { this.successCount = successCount; }

    public LocalDateTime getLastMatchTime() { return lastMatchTime; }
    public void setLastMatchTime(LocalDateTime lastMatchTime) { this.lastMatchTime = lastMatchTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
