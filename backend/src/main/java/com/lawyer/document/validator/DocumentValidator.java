package com.lawyer.document.validator;

import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.validator.result.ValidationResult;

import java.util.List;
import java.util.Map;

/**
 * 文书校验器接口
 */
public interface DocumentValidator {

    /**
     * 获取校验器编码
     */
    String getCode();

    /**
     * 获取校验器名称
     */
    String getName();

    /**
     * 获取校验类型
     */
    String getValidationType();

    /**
     * 获取优先级
     */
    default int getPriority() {
        return 100;
    }

    /**
     * 是否启用
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * 执行校验
     *
     * @param document 文书信息
     * @param context  校验上下文
     * @return 校验结果
     */
    ValidationResult validate(DocumentInfo document, ValidationContext context);

    /**
     * 批量校验
     *
     * @param documents 文书列表
     * @param context   校验上下文
     * @return 校验结果列表
     */
    default List<ValidationResult> batchValidate(List<DocumentInfo> documents, ValidationContext context) {
        return documents.stream()
                .map(doc -> validate(doc, context))
                .toList();
    }

    /**
     * 校验上下文
     */
    record ValidationContext(
            String operatorId,
            String operatorName,
            Map<String, Object> params,
            List<String> relatedDocumentIds,
            boolean skipAutoFix
    ) {
        public ValidationContext(String operatorId, String operatorName) {
            this(operatorId, operatorName, Map.of(), List.of(), false);
        }

        public ValidationContext(String operatorId, String operatorName, Map<String, Object> params) {
            this(operatorId, operatorName, params, List.of(), false);
        }

        public ValidationContext withParam(String key, Object value) {
            Map<String, Object> newParams = new java.util.HashMap<>(params);
            newParams.put(key, value);
            return new ValidationContext(operatorId, operatorName, newParams, relatedDocumentIds, skipAutoFix);
        }

        public ValidationContext withRelatedDocuments(List<String> docIds) {
            return new ValidationContext(operatorId, operatorName, params, docIds, skipAutoFix);
        }
    }
}
