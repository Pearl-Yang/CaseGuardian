package com.legal.government.service;

import com.legal.government.entity.AiExtractionLog;
import java.util.List;
import java.util.Map;

/**
 * LLM服务接口
 * 支持多种大语言模型：OpenAI GPT、百度文心一言、本地模型
 */
public interface LlmService {

    /**
     * 提取法律文书字段
     *
     * @param text 文书文本
     * @param prompt Prompt模板
     * @param fields 需要提取的字段列表
     * @return 提取结果 {fieldCode: value}
     */
    Map<String, Object> extract(String text, String prompt, List<String> fields);

    /**
     * 提取法律文书字段（带上下文）
     *
     * @param text 文书文本
     * @param prompt Prompt模板
     * @param context 上下文信息
     * @return 提取结果
     */
    Map<String, Object> extract(String text, String prompt, Map<String, Object> context);

    /**
     * 分类文书类型
     *
     * @param text 文书文本
     * @return 文书类型
     */
    String classifyDocumentType(String text);

    /**
     * 提取实体（NER）
     *
     * @param text 文书文本
     * @param entityType 实体类型（PERSON/DATE/ORG等）
     * @return 实体列表
     */
    List<String> extractEntities(String text, String entityType);

    /**
     * 智能纠错（检测文书逻辑矛盾）
     *
     * @param text 文书文本
     * @return 潜在问题列表
     */
    List<String> detectLogicalErrors(String text);

    /**
     * 相似案例推荐
     *
     * @param caseDescription 案件描述
     * @param limit 返回数量
     * @return 相似案例列表
     */
    List<Map<String, Object>> recommendSimilarCases(String caseDescription, int limit);

    /**
     * 获取当前使用的模型
     */
    String getCurrentModel();

    /**
     * 切换模型
     *
     * @param model 模型名称
     */
    void switchModel(String model);

    /**
     * 获取API密钥状态
     */
    Map<String, Object> getApiKeyStatus();
}
