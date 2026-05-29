package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文书校验记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("validation_record")
public class ValidationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 校验记录ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 文书ID
     */
    private String documentId;

    /**
     * 校验时的文书版本
     */
    private Integer documentVersion;

    /**
     * 校验类型
     */
    private String validationType;

    /**
     * 校验类型名称
     */
    private String validationTypeName;

    /**
     * 触发校验规则编码
     */
    private String validationRule;

    /**
     * 规则级别 MUST_FIX-强制校验 WARNING-提示校验
     */
    private String ruleLevel;

    /**
     * 是否通过 0-否 1-是
     */
    private Integer isPassed;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 错误位置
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
     * 校验人ID
     */
    private String validatedBy;

    /**
     * 校验人姓名
     */
    private String validatedByName;

    /**
     * 校验时间
     */
    private LocalDateTime validatedAt;

    /**
     * 是否已自动修复
     */
    private Integer isAutoFixed;

    /**
     * 是否接受提示 NULL-未处理 0-拒绝 1-接受
     */
    private Integer isAccepted;

    /**
     * 接受处理人ID
     */
    private String acceptUserId;

    /**
     * 接受处理人姓名
     */
    private String acceptUserName;

    /**
     * 接受/拒绝原因
     */
    private String acceptReason;

    /**
     * 处理时间
     */
    private LocalDateTime acceptTime;

    /**
     * 修复后的内容
     */
    private String fixedContent;

    /**
     * 修复时间
     */
    private LocalDateTime fixTime;
}
