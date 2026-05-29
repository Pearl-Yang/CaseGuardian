package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.CaseDocument;
import com.legal.government.entity.CaseDocumentVersion;
import com.legal.government.entity.DocumentContradiction;
import com.legal.government.entity.DocumentComparisonHistory;
import com.legal.government.mapper.CaseDocumentMapper;
import com.legal.government.mapper.CaseDocumentVersionMapper;
import com.legal.government.mapper.DocumentContradictionMapper;
import com.legal.government.mapper.DocumentComparisonHistoryMapper;
import com.legal.government.service.CaseDocumentService;
import com.legal.government.util.TextDiffUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 案件文档服务实现类
 */
@Service
public class CaseDocumentServiceImpl extends ServiceImpl<CaseDocumentMapper, CaseDocument> 
        implements CaseDocumentService {

    @Autowired
    private CaseDocumentMapper documentMapper;

    @Autowired
    private CaseDocumentVersionMapper versionMapper;

    @Autowired
    private DocumentContradictionMapper contradictionMapper;

    @Autowired
    private DocumentComparisonHistoryMapper comparisonHistoryMapper;

    @Override
    @Transactional
    public CaseDocument createDocument(Long caseId, String documentType, String documentName,
                                      String content, Long userId, String userName) {
        // 创建文档主记录
        CaseDocument document = new CaseDocument();
        document.setCaseId(caseId);
        document.setDocumentType(documentType);
        document.setDocumentName(documentName);
        document.setCurrentVersion(1);
        document.setStatus(CaseDocument.STATUS_DRAFT);
        document.setCreateUserId(userId);
        document.setCreateTime(LocalDateTime.now());
        
        documentMapper.insert(document);

        // 创建第一个版本
        CaseDocumentVersion version = new CaseDocumentVersion();
        version.setDocumentId(document.getId());
        version.setVersionNumber(1);
        version.setContent(content);
        version.setContentHash(TextDiffUtil.computeHash(content));
        version.setChangeSummary("文档创建");
        version.setChangeType(CaseDocumentVersion.CHANGE_CREATE);
        version.setSubmitTime(LocalDateTime.now());
        version.setSubmitUserId(userId);
        version.setSubmitUserName(userName);
        version.setApproveStatus(CaseDocumentVersion.APPROVE_APPROVED);
        
        versionMapper.insert(version);

        return document;
    }

    @Override
    @Transactional
    public CaseDocumentVersion submitNewVersion(Long documentId, String content,
                                               String changeSummary, String changeType,
                                               Long userId, String userName) throws Exception {
        // 获取文档
        CaseDocument document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new Exception("文档不存在");
        }

        // 检查内容是否发生变化
        String newHash = TextDiffUtil.computeHash(content);
        CaseDocumentVersion latestVersion = versionMapper.selectLatestVersion(documentId);
        if (latestVersion != null && newHash.equals(latestVersion.getContentHash())) {
            throw new Exception("内容未发生变化，无需创建新版本");
        }

        // 创建新版本
        int newVersionNumber = document.getCurrentVersion() + 1;
        CaseDocumentVersion version = new CaseDocumentVersion();
        version.setDocumentId(documentId);
        version.setVersionNumber(newVersionNumber);
        version.setContent(content);
        version.setContentHash(newHash);
        version.setChangeSummary(changeSummary);
        version.setChangeType(changeType);
        version.setSubmitTime(LocalDateTime.now());
        version.setSubmitUserId(userId);
        version.setSubmitUserName(userName);
        version.setPreviousVersionId(latestVersion != null ? latestVersion.getId() : null);
        version.setApproveStatus(CaseDocumentVersion.APPROVE_APPROVED);

        versionMapper.insert(version);

        // 更新文档当前版本号
        document.setCurrentVersion(newVersionNumber);
        document.setStatus(CaseDocument.STATUS_DRAFT);
        documentMapper.updateById(document);

        return version;
    }

    @Override
    public List<CaseDocumentVersion> getVersionHistory(Long documentId) {
        return versionMapper.selectVersionHistory(documentId, true);
    }

    @Override
    public CaseDocumentVersion getVersion(Long documentId, Integer versionNumber) {
        return versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionNumber);
    }

    @Override
    public Object compareVersions(Long documentId, Integer versionFrom, Integer versionTo) {
        // 查询两个版本
        CaseDocumentVersion fromVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionFrom);
        CaseDocumentVersion toVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionTo);
        
        if (fromVersion == null || toVersion == null) {
            return null;
        }

        // 计算差异
        TextDiffUtil.DiffResult diffResult = TextDiffUtil.computeDiff(
                fromVersion.getContent(), 
                toVersion.getContent()
        );

        // 获取文档对应的案件ID
        CaseDocument document = documentMapper.selectById(documentId);
        Long caseId = (document != null) ? document.getCaseId() : null;

        // 记录对比历史
        DocumentComparisonHistory history = new DocumentComparisonHistory();
        history.setCaseId(caseId);
        history.setDocumentId(documentId);
        history.setVersionFrom(versionFrom);
        history.setVersionTo(versionTo);
        history.setComparisonType(versionTo - versionFrom == 1 ? 
                DocumentComparisonHistory.TYPE_SEQUENTIAL : 
                DocumentComparisonHistory.TYPE_ARBITRARY);
        history.setCreateTime(LocalDateTime.now());
        comparisonHistoryMapper.insert(history);

        return Map.of(
                "fromVersion", fromVersion,
                "toVersion", toVersion,
                "diffSegments", diffResult.getSegments(),
                "summary", Map.of(
                        "totalChanges", diffResult.getTotalChanges(),
                        "added", diffResult.getAdded(),
                        "removed", diffResult.getRemoved()
                )
        );
    }

    @Override
    public CaseDocumentVersion getCurrentVersion(Long documentId) {
        return versionMapper.selectLatestVersion(documentId);
    }

    @Override
    @Transactional
    public CaseDocumentVersion rollbackToVersion(Long documentId, Integer versionNumber,
                                                Long userId, String userName) throws Exception {
        // 获取目标版本
        CaseDocumentVersion targetVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionNumber);
        if (targetVersion == null) {
            throw new Exception("指定版本不存在");
        }

        // 创建新版本，内容为目标版本的内容
        return submitNewVersion(documentId, targetVersion.getContent(),
                "撤销到版本 " + versionNumber, CaseDocumentVersion.CHANGE_AMEND,
                userId, userName);
    }

    @Override
    public List<CaseDocument> getDocumentsByCaseId(Long caseId) {
        return getCaseDocuments(caseId);
    }

    @Override
    public List<CaseDocument> getCaseDocuments(Long caseId) {
        return documentMapper.selectByCaseId(caseId);
    }

    @Override
    @Transactional
    public void updateApproveStatus(Long versionId, String approveStatus, String comment) {
        CaseDocumentVersion version = versionMapper.selectById(versionId);
        if (version != null) {
            version.setApproveStatus(approveStatus);
            version.setApproveComment(comment);
            versionMapper.updateById(version);
            
            // 如果是驳回，更新文档状态
            if (CaseDocumentVersion.APPROVE_REJECTED.equals(approveStatus)) {
                CaseDocument document = documentMapper.selectById(version.getDocumentId());
                if (document != null) {
                    document.setStatus(CaseDocument.STATUS_DRAFT);
                    documentMapper.updateById(document);
                }
            }
        }
    }

    @Override
    public List<DocumentContradiction> getContradictions(Long caseId) {
        return contradictionMapper.selectByCaseId(caseId);
    }

    @Override
    @Transactional
    public void updateContradictionStatus(Long contradictionId, String status, String reviewComment) {
        DocumentContradiction contradiction = contradictionMapper.selectById(contradictionId);
        if (contradiction != null) {
            contradiction.setStatus(status);
            contradiction.setReviewComment(reviewComment);
            contradiction.setUpdateTime(LocalDateTime.now());
            contradictionMapper.updateById(contradiction);
        }
    }

    @Override
    @Transactional
    public void addManualContradiction(Long caseId, Long documentId1, Long versionId1,
                                       Long documentId2, Long versionId2,
                                       String contradictionType, String contradictionContent,
                                       String location1, String location2, String severity,
                                       Long userId) {
        DocumentContradiction contradiction = new DocumentContradiction();
        contradiction.setCaseId(caseId);
        contradiction.setDocumentId1(documentId1);
        contradiction.setVersionId1(versionId1);
        contradiction.setDocumentId2(documentId2);
        contradiction.setVersionId2(versionId2);
        contradiction.setContradictionType(contradictionType);
        contradiction.setContradictionContent(contradictionContent);
        contradiction.setContradictionLocation1(location1);
        contradiction.setContradictionLocation2(location2);
        contradiction.setSeverity(severity);
        contradiction.setStatus(DocumentContradiction.STATUS_DETECTED);
        contradiction.setDetectedBy(DocumentContradiction.DETECTED_MANUAL);
        contradiction.setCreateTime(LocalDateTime.now());
        
        contradictionMapper.insert(contradiction);
    }
}
