package com.legal.government.service;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 文档解析服务接口
 * 负责从法律文书中提取结构化信息
 */
public interface DocumentParseService {

    /**
     * 解析文档（异步）
     *
     * @param documentId 文书ID
     * @return 异步任务
     */
    CompletableFuture<Map<String, Object>> parseDocumentAsync(Long documentId);

    /**
     * 解析文档（同步）
     *
     * @param documentId 文书ID
     * @return 提取的数据
     */
    Map<String, Object> parseDocument(Long documentId);

    /**
     * 从文本中提取信息
     *
     * @param text 文书文本
     * @param documentType 文书类型
     * @return 提取的数据
     */
    Map<String, Object> extractFromText(String text, String documentType);

    /**
     * 识别文书类型
     *
     * @param text 文书文本
     * @return 文书类型
     */
    String classifyDocumentType(String text);

    /**
     * 更新解析状态
     *
     * @param documentId 文书ID
     * @param status 状态
     * @param error 错误信息
     */
    void updateParseStatus(Long documentId, String status, String error);
}
