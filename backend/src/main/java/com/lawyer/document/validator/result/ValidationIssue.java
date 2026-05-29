package com.lawyer.document.validator.result;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 校验问题模型
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValidationIssue {

    /**
     * 问题ID
     */
    private String issueId;

    /**
     * 规则编码
     */
    private String ruleCode;

    /**
     * 规则名称
     */
    private String ruleName;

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
     * 是否通过
     */
    private boolean passed;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 错误位置描述
     */
    private String errorLocation;

    /**
     * 错误起始行
     */
    private Integer errorLineStart;

    /**
     * 错误结束行
     */
    private Integer errorLineEnd;

    /**
     * 错误起始列
     */
    private Integer errorColumnStart;

    /**
     * 错误结束列
     */
    private Integer errorColumnEnd;

    /**
     * 上下文内容
     */
    private String contextContent;

    /**
     * 修正建议
     */
    private String suggestion;

    /**
     * 原文
     */
    private String originalText;

    /**
     * 建议修改文本
     */
    private String suggestedText;

    /**
     * 是否支持自动修复
     */
    private boolean autoFixable;

    /**
     * 优先级
     */
    private int priority;

    /**
     * 是否已处理
     */
    private Boolean processed;

    /**
     * 处理结果 0-拒绝 1-接受
     */
    private Integer processedResult;

    /**
     * 处理人
     */
    private String processedBy;

    /**
     * 处理时间
     */
    private LocalDateTime processedTime;

    /**
     * 处理原因
     */
    private String processedReason;

    /**
     * 获取位置坐标
     */
    public String getPosition() {
        if (errorLineStart == null) {
            return errorLocation;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("第").append(errorLineStart).append("行");
        if (errorColumnStart != null) {
            sb.append("第").append(errorColumnStart).append("列");
        }
        if (errorLineEnd != null && !errorLineEnd.equals(errorLineStart)) {
            sb.append("-").append("第").append(errorLineEnd).append("行");
            if (errorColumnEnd != null) {
                sb.append("第").append(errorColumnEnd).append("列");
            }
        }
        return sb.toString();
    }
}
