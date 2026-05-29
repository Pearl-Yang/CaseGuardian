package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 校验规则配置实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("validation_rule_config")
public class ValidationRuleConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则描述
     */
    private String ruleDescription;

    /**
     * 校验类型
     */
    private String validationType;

    /**
     * 校验类型名称
     */
    private String validationTypeName;

    /**
     * 规则级别 MUST_FIX/WARNING
     */
    private String ruleLevel;

    /**
     * 规则分类
     */
    private String ruleCategory;

    /**
     * 规则表达式/正则表达式
     */
    private String ruleExpression;

    /**
     * 规则脚本(Groovy/JavaScript)
     */
    private String ruleScript;

    /**
     * 规则参数(JSON格式)
     */
    private String ruleParams;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 错误信息模板
     */
    private String errorTemplate;

    /**
     * 建议模板
     */
    private String suggestionTemplate;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 是否启用
     */
    private Integer enabled;

    /**
     * 适用的文书类型
     */
    private String applyToTypes;

    /**
     * 排除的文书类型
     */
    private String excludeTypes;

    /**
     * 是否系统内置
     */
    private Integer isSystem;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 备注
     */
    private String remark;
}
