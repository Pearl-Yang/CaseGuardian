package com.lawyer.document.validator.result;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 校验结果模型
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValidationResult {

    /**
     * 文书ID
     */
    private String documentId;

    /**
     * 文书版本
     */
    private Integer documentVersion;

    /**
     * 是否通过
     */
    private boolean passed;

    /**
     * 强制校验问题数
     */
    private int mustFixCount;

    /**
     * 提示校验问题数
     */
    private int warningCount;

    /**
     * 校验问题列表
     */
    private List<ValidationIssue> issues;

    /**
     * 校验类型汇总
     */
    private List<TypeSummary> typeSummaries;

    /**
     * 校验耗时(毫秒)
     */
    private long elapsedMs;

    /**
     * 校验时间
     */
    private LocalDateTime validatedAt;

    /**
     * 校验器名称
     */
    private String validatorName;

    /**
     * 获取问题总数
     */
    public int getTotalIssueCount() {
        return mustFixCount + warningCount;
    }

    /**
     * 是否有必须修复的问题
     */
    public boolean hasMustFixIssues() {
        return mustFixCount > 0;
    }

    /**
     * 校验类型汇总
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TypeSummary {
        private String validationType;
        private String validationTypeName;
        private int totalCount;
        private int mustFixCount;
        private int warningCount;
        private int passedCount;
    }
}
