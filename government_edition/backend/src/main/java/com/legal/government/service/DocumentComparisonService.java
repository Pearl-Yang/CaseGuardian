package com.legal.government.service;

import com.legal.government.entity.CaseDocumentVersion;
import java.util.Map;

/**
 * 文档对比服务接口
 * 提供文档版本对比、差异分析、矛盾检测等功能
 */
public interface DocumentComparisonService {
    
    /**
     * 对比两个版本的差异，返回对比结果
     */
    Map<String, Object> compareVersions(Long documentId, 
                                        Integer versionFrom, 
                                        Integer versionTo);
    
    /**
     * 获取对比差异详情（字符级别或段落级别的差异）
     */
    Object getDiffDetails(String contentFrom, String contentTo);
    
    /**
     * 生成变更摘要（自动分析主要变更点）
     */
    String generateChangeSummary(CaseDocumentVersion oldVersion, 
                                 CaseDocumentVersion newVersion);
    
    /**
     * 检测文档间的内容矛盾（事实、金额、日期、当事人等）
     */
    Object detectContradictions(Long caseId);
    
    /**
     * 分析文档变更风险（识别重要字段的变更）
     */
    Object analyzeChangeRisk(Long documentId, Integer versionFrom, Integer versionTo);
}
