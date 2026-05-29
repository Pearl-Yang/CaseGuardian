package com.legal.government.service;

import java.util.Map;

/**
 * AI助手服务接口
 * 提供智能问答、案例分析、文书生成等功能
 */
public interface AIAssistantService {

    /**
     * 智能问答
     */
    String chat(String message, Long userId, Long caseId);
    
    /**
     * 文档质量检查
     */
    Map<String, Object> checkDocumentQuality(Long documentId, Long caseId);
    
    /**
     * 获取相似案例
     */
    Map<String, Object> getSimilarCases(String caseDescription, String caseType, int limit);
    
    /**
     * 查询法律依据
     */
    Map<String, Object> queryLegalBasis(String query);
    
    /**
     * 生成法律文书
     */
    Map<String, Object> generateDocument(String documentType, Map<String, Object> params);
    
    /**
     * 分析案件
     */
    Map<String, Object> analyzeCase(Long caseId);
    
    /**
     * 生成学习路径
     */
    Map<String, Object> generateLearningPath(Long userId, String goal);
    
    /**
     * 预测案件结果
     */
    Map<String, Object> predictCaseOutcome(Long caseId);
}
