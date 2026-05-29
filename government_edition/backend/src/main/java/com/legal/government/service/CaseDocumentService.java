package com.legal.government.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.government.entity.CaseDocument;
import com.legal.government.entity.CaseDocumentVersion;
import com.legal.government.entity.DocumentContradiction;
import java.util.List;

/**
 * 案件文档服务接口
 * 提供文档的创建、更新、版本管理等功能
 */
public interface CaseDocumentService extends IService<CaseDocument> {
    
    /**
     * 创建文档（初始化版本为1）
     */
    CaseDocument createDocument(Long caseId, String documentType, String documentName, 
                               String content, Long userId, String userName);
    
    /**
     * 提交新版本
     */
    CaseDocumentVersion submitNewVersion(Long documentId, String content, 
                                         String changeSummary, String changeType, 
                                         Long userId, String userName) throws Exception;
    
    /**
     * 获取文档的版本历史
     */
    List<CaseDocumentVersion> getVersionHistory(Long documentId);
    
    /**
     * 获取指定版本的文档内容
     */
    CaseDocumentVersion getVersion(Long documentId, Integer versionNumber);
    
    /**
     * 对比两个版本的差异
     */
    Object compareVersions(Long documentId, Integer versionFrom, Integer versionTo);
    
    /**
     * 获取文档的当前版本内容
     */
    CaseDocumentVersion getCurrentVersion(Long documentId);
    
    /**
     * 撤销到指定版本（创建新版本回滚）
     */
    CaseDocumentVersion rollbackToVersion(Long documentId, Integer versionNumber, 
                                          Long userId, String userName) throws Exception;
    
    /**
     * 获取案件的所有文档（兼容方法名）
     */
    List<CaseDocument> getDocumentsByCaseId(Long caseId);
    
    /**
     * 获取案件的所有文档列表（包含最新版本）
     */
    List<CaseDocument> getCaseDocuments(Long caseId);
    
    /**
     * 更新文档审批状态
     */
    void updateApproveStatus(Long versionId, String approveStatus, String comment);
    
    /**
     * 获取文档对比历史记录
     */
    List<DocumentContradiction> getContradictions(Long caseId);
    
    /**
     * 标记矛盾状态（已解决/已忽略）
     */
    void updateContradictionStatus(Long contradictionId, String status, String reviewComment);
    
    /**
     * 手动添加矛盾记录
     */
    void addManualContradiction(Long caseId, Long documentId1, Long versionId1,
                                Long documentId2, Long versionId2,
                                String contradictionType, String contradictionContent,
                                String location1, String location2, String severity,
                                Long userId);
}
