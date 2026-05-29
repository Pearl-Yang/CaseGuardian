package com.legal.government.service;

import com.legal.government.entity.DocumentTypeConfig;

import java.util.Map;

/**
 * NLP提取服务接口
 * 基于规则、模型、LLM的混合提取策略
 */
public interface NlpExtractionService {

    /**
     * 从文本中提取字段
     *
     * @param text 原始文本
     * @param documentType 文书类型
     * @param config 文书配置
     * @return 提取结果：字段码->值
     */
    Map<String, Object> extract(String text, String documentType, DocumentTypeConfig config);

    /**
     * 使用正则提取
     *
     * @param text 文本
     * @param pattern 正则表达式
     * @param fieldCode 字段编码
     * @return 提取结果
     */
    ExtractionResult extractByRegex(String text, String pattern, String fieldCode);

    /**
     * 使用NER提取实体
     *
     * @param text 文本
     * @param entityType 实体类型（PERSON/DATE/ADDRESS等）
     * @return 实体列表
     */
    java.util.List<String> extractByNER(String text, String entityType);

    /**
     * 使用LLM提取（最复杂字段）
     *
     * @param text 文本
     * @param prompt Template Prompt
     * @param fields 需要提取的字段
     * @return 提取结果及置信度
     */
    Map<String, Object> extractByLLM(String text, String prompt, java.util.List<String> fields);

    /**
     * 评估置信度
     *
     * @param extraction 提取结果
     * @param method 提取方法
     * @param text 原文
     * @return 置信度 0.0-1.0
     */
    double evaluateConfidence(Object extraction, String method, String text);

    /**
     * 提取结果封装
     */
    class ExtractionResult {
        private String fieldCode;
        private Object value;
        private double confidence;
        private String method; // regex/ner/llm
        private String sourceText; // 来源原文片段

        public ExtractionResult(String fieldCode, Object value, double confidence, String method) {
            this.fieldCode = fieldCode;
            this.value = value;
            this.confidence = confidence;
            this.method = method;
        }

        // Getters and Setters
        public String getFieldCode() { return fieldCode; }
        public void setFieldCode(String fieldCode) { this.fieldCode = fieldCode; }
        public Object getValue() { return value; }
        public void setValue(Object value) { this.value = value; }
        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getSourceText() { return sourceText; }
        public void setSourceText(String sourceText) { this.sourceText = sourceText; }
    }
}
