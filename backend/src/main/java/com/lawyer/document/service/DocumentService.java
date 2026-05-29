package com.lawyer.document.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawyer.document.entity.*;
import com.lawyer.document.mapper.*;
import com.lawyer.document.validator.DocumentValidationEngine;
import com.lawyer.document.validator.DocumentValidator;
import com.lawyer.document.validator.result.ValidationIssue;
import com.lawyer.document.validator.result.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文书服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentInfoMapper documentInfoMapper;
    private final DocumentVersionMapper documentVersionMapper;
    private final ValidationRecordMapper validationRecordMapper;
    private final DocumentValidationEngine validationEngine;
    private final ApprovalProcessMapper approvalProcessMapper;

    /**
     * 创建文书
     */
    @Transactional
    public DocumentInfo createDocument(DocumentInfo document, String operatorId, String operatorName) {
        log.info("创建文书: {}, 类型: {}", document.getDocumentName(), document.getDocumentType());

        // 设置基本信息
        document.setId(UUID.randomUUID().toString());
        document.setCreatorId(operatorId);
        document.setCreatorName(operatorName);
        document.setCreateTime(LocalDateTime.now());
        document.setVersion(1);
        document.setStatus("DRAFT");
        document.setStatusName("草稿");
        document.setIsLatest(1);
        document.setIsDeleted(0);

        // 计算内容哈希
        if (StringUtils.hasText(document.getDocumentContent())) {
            document.setContentHash(calculateHash(document.getDocumentContent()));
        }

        // 保存文书
        documentInfoMapper.insert(document);

        // 创建初始版本
        createVersion(document, operatorId, operatorName, "create", "初始创建");

        return document;
    }

    /**
     * 更新文书
     */
    @Transactional
    public DocumentInfo updateDocument(String documentId, DocumentInfo updates, 
                                        String operatorId, String operatorName,
                                        String changeSummary) {
        log.info("更新文书: {}", documentId);

        DocumentInfo existing = documentInfoMapper.selectById(documentId);
        if (existing == null) {
            throw new RuntimeException("文书不存在: " + documentId);
        }

        // 只能编辑草稿状态的文书
        if (!"DRAFT".equals(existing.getStatus())) {
            throw new RuntimeException("只能编辑草稿状态的文书");
        }

        // 更新字段
        if (StringUtils.hasText(updates.getDocumentName())) {
            existing.setDocumentName(updates.getDocumentName());
        }
        if (StringUtils.hasText(updates.getDocumentContent())) {
            existing.setDocumentContent(updates.getDocumentContent());
            existing.setContentHash(calculateHash(updates.getDocumentContent()));
        }
        existing.setUpdateTime(LocalDateTime.now());

        // 如果内容有实质性变更，增加版本号
        if (StringUtils.hasText(updates.getDocumentContent())) {
            existing.setVersion(existing.getVersion() + 1);
            createVersion(existing, operatorId, operatorName, "update", 
                    StringUtils.hasText(changeSummary) ? changeSummary : "内容更新");
        }

        documentInfoMapper.updateById(existing);
        return existing;
    }

    /**
     * 获取文书详情
     */
    public DocumentInfo getDocument(String documentId) {
        return documentInfoMapper.selectById(documentId);
    }

    /**
     * 获取文书详情（含校验状态）
     */
    public Map<String, Object> getDocumentDetail(String documentId) {
        DocumentInfo document = documentInfoMapper.selectById(documentId);
        if (document == null) {
            return null;
        }

        Map<String, Object> detail = new HashMap<>();
        detail.put("document", document);

        // 获取校验状态
        List<ValidationRecord> records = validationRecordMapper.selectUnprocessedByDocumentId(documentId);
        long mustFixCount = records.stream().filter(r -> "MUST_FIX".equals(r.getRuleLevel())).count();
        long warningCount = records.stream().filter(r -> "WARNING".equals(r.getRuleLevel())).count();
        
        Map<String, Object> validationStatus = new HashMap<>();
        validationStatus.put("mustFixCount", mustFixCount);
        validationStatus.put("warningCount", warningCount);
        validationStatus.put("lastValidatedAt", records.isEmpty() ? null : records.get(0).getValidatedAt());
        detail.put("validationStatus", validationStatus);

        // 获取版本列表
        List<DocumentVersion> versions = documentVersionMapper.selectByDocumentId(documentId);
        detail.put("versions", versions);

        // 获取关联案件信息
        if (StringUtils.hasText(document.getCaseId())) {
            CaseInfo caseInfo = new CaseInfo();
            caseInfo.setId(document.getCaseId());
            detail.put("caseInfo", caseInfo);
        }

        return detail;
    }

    /**
     * 分页查询文书
     */
    public IPage<DocumentInfo> pageDocuments(
            String caseId,
            String documentType,
            String status,
            String keyword,
            int pageNum,
            int pageSize) {
        
        Page<DocumentInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DocumentInfo> queryWrapper = new LambdaQueryWrapper<>();
        
        queryWrapper.eq(DocumentInfo::getIsDeleted, 0);
        
        if (StringUtils.hasText(caseId)) {
            queryWrapper.eq(DocumentInfo::getCaseId, caseId);
        }
        if (StringUtils.hasText(documentType)) {
            queryWrapper.eq(DocumentInfo::getDocumentType, documentType);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(DocumentInfo::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(w -> w
                    .like(DocumentInfo::getDocumentName, keyword)
                    .or()
                    .like(DocumentInfo::getDocumentContent, keyword));
        }
        
        queryWrapper.orderByDesc(DocumentInfo::getCreateTime);
        
        return documentInfoMapper.selectPage(page, queryWrapper);
    }

    /**
     * 获取文书列表（根据案件）
     */
    public List<DocumentInfo> listByCase(String caseId) {
        return documentInfoMapper.selectByCaseId(caseId);
    }

    /**
     * 删除文书
     */
    @Transactional
    public void deleteDocument(String documentId, String operatorId) {
        log.info("删除文书: {}", documentId);
        
        DocumentInfo document = documentInfoMapper.selectById(documentId);
        if (document == null) {
            throw new RuntimeException("文书不存在");
        }

        // 只能删除草稿状态的文书
        if (!"DRAFT".equals(document.getStatus())) {
            throw new RuntimeException("只能删除草稿状态的文书");
        }

        document.setIsDeleted(1);
        documentInfoMapper.updateById(document);
    }

    /**
     * 提交文书进行审批
     */
    @Transactional
    public void submitForApproval(String documentId, String operatorId, String operatorName,
                                    String approvalType, String submitComment) {
        log.info("提交文书审批: {}", documentId);

        DocumentInfo document = documentInfoMapper.selectById(documentId);
        if (document == null) {
            throw new RuntimeException("文书不存在");
        }

        if (!"DRAFT".equals(document.getStatus())) {
            throw new RuntimeException("只有草稿状态的文书才能提交审批");
        }

        // 执行强制校验
        ValidationResult validationResult = validationEngine.validate(
                document, 
                new DocumentValidator.ValidationContext(operatorId, operatorName));

        // 保存校验结果
        saveValidationResults(document, validationResult, operatorId, operatorName);

        // 如果有必须修复的问题，不允许提交
        if (validationResult.hasMustFixIssues()) {
            throw new RuntimeException("存在 " + validationResult.getMustFixCount() + 
                    " 个必须修复的问题，请修复后再提交");
        }

        // 更新文书状态
        document.setStatus("PENDING_APPROVAL");
        document.setStatusName("待审批");
        document.setSubmitterId(operatorId);
        document.setSubmitTime(LocalDateTime.now());
        documentInfoMapper.updateById(document);

        // 创建审批流程
        createApprovalProcess(document, operatorId, operatorName, submitComment);
    }

    /**
     * 执行文书校验
     */
    @Transactional
    public ValidationResult validateDocument(String documentId, String operatorId, 
                                              String operatorName, List<String> validationTypes) {
        log.info("校验文书: {}, 类型: {}", documentId, validationTypes);

        DocumentInfo document = documentInfoMapper.selectById(documentId);
        if (document == null) {
            throw new RuntimeException("文书不存在");
        }

        ValidationResult result;
        if (validationTypes == null || validationTypes.isEmpty()) {
            result = validationEngine.validate(document, operatorId, operatorName);
        } else {
            result = validationEngine.validate(
                    document,
                    new DocumentValidator.ValidationContext(operatorId, operatorName),
                    validationTypes);
        }

        // 保存校验结果
        saveValidationResults(document, result, operatorId, operatorName);

        return result;
    }

    /**
     * 获取校验结果列表
     */
    public List<ValidationRecord> getValidationRecords(String documentId, String validationType,
                                                        Boolean unprocessedOnly) {
        List<ValidationRecord> records;
        
        if (StringUtils.hasText(validationType)) {
            records = validationRecordMapper.selectByDocumentIdAndType(documentId, validationType);
        } else {
            records = validationRecordMapper.selectByDocumentId(documentId);
        }

        if (unprocessedOnly != null && unprocessedOnly) {
            records = records.stream()
                    .filter(r -> r.getIsAccepted() == null)
                    .collect(Collectors.toList());
        }

        return records;
    }

    /**
     * 接受/拒绝校验提示
     */
    @Transactional
    public void processValidationIssue(String documentId, String issueId,
                                        boolean isAccepted, String reason,
                                        String operatorId, String operatorName) {
        log.info("处理校验提示: {}, 是否接受: {}", issueId, isAccepted);

        // 查找校验记录
        ValidationRecord record = validationRecordMapper.selectById(issueId);
        if (record == null) {
            throw new RuntimeException("校验记录不存在");
        }

        if (!record.getDocumentId().equals(documentId)) {
            throw new RuntimeException("文书ID不匹配");
        }

        // 只能处理未处理的记录
        if (record.getIsAccepted() != null) {
            throw new RuntimeException("该校验提示已处理");
        }

        // 更新记录
        record.setIsAccepted(isAccepted ? 1 : 0);
        record.setAcceptUserId(operatorId);
        record.setAcceptUserName(operatorName);
        record.setAcceptReason(reason);
        record.setAcceptTime(LocalDateTime.now());

        validationRecordMapper.updateById(record);
    }

    /**
     * 获取文书版本列表
     */
    public List<DocumentVersion> getDocumentVersions(String documentId) {
        return documentVersionMapper.selectByDocumentId(documentId);
    }

    /**
     * 获取特定版本内容
     */
    public DocumentVersion getDocumentVersion(String documentId, Integer version) {
        return documentVersionMapper.selectByDocumentIdAndVersion(documentId, version);
    }

    /**
     * 比较两个版本
     */
    public Map<String, Object> compareVersions(String documentId, Integer versionA, Integer versionB) {
        DocumentVersion vA = documentVersionMapper.selectByDocumentIdAndVersion(documentId, versionA);
        DocumentVersion vB = documentVersionMapper.selectByDocumentIdAndVersion(documentId, versionB);

        if (vA == null || vB == null) {
            throw new RuntimeException("版本不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("versionA", versionA);
        result.put("versionB", versionB);
        result.put("contentA", vA.getDocumentContent());
        result.put("contentB", vB.getDocumentContent());
        
        // 计算差异
        List<Map<String, Object>> diffs = computeDiff(
                vA.getDocumentContent(), 
                vB.getDocumentContent());
        result.put("diffs", diffs);

        return result;
    }

    /**
     * 获取文书统计
     */
    public Map<String, Object> getStatistics(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();

        // 统计总数
        LambdaQueryWrapper<DocumentInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentInfo::getIsDeleted, 0);
        
        Long total = documentInfoMapper.selectCount(queryWrapper);
        stats.put("totalCount", total);

        // 统计各状态数量
        List<Map<String, Object>> statusStats = documentInfoMapper.countByStatus();
        Map<String, Long> statusCountMap = new HashMap<>();
        statusStats.forEach(s -> statusCountMap.put(
                (String) s.get("status"), 
                (Long) s.get("count")));
        stats.put("byStatus", statusCountMap);

        // 统计各类型数量
        List<Map<String, Object>> typeStats = documentInfoMapper.countByType();
        Map<String, Long> typeCountMap = new HashMap<>();
        typeStats.forEach(s -> typeCountMap.put(
                (String) s.get("document_type"), 
                (Long) s.get("count")));
        stats.put("byType", typeCountMap);

        return stats;
    }

    /**
     * 创建版本记录
     */
    private void createVersion(DocumentInfo document, String operatorId, String operatorName,
                                String operateType, String changeSummary) {
        DocumentVersion version = new DocumentVersion();
        version.setId(UUID.randomUUID().toString());
        version.setDocumentId(document.getId());
        version.setVersion(document.getVersion());
        version.setDocumentContent(document.getDocumentContent());
        version.setContentHash(document.getContentHash());
        version.setOperatorId(operatorId);
        version.setOperatorName(operatorName);
        version.setOperateType(operateType);
        version.setChangeSummary(changeSummary);
        version.setOperateTime(LocalDateTime.now());

        documentVersionMapper.insert(version);
    }

    /**
     * 创建审批流程
     */
    private void createApprovalProcess(DocumentInfo document, String submitterId,
                                        String submitterName, String comment) {
        ApprovalProcess process = new ApprovalProcess();
        process.setId(UUID.randomUUID().toString());
        process.setDocumentId(document.getId());
        process.setCurrentNode("review");
        process.setCurrentNodeName("审核");
        process.setProcessStatus("APPROVING");
        process.setProcessStatusName("审批中");
        process.setSubmitterId(submitterId);
        process.setSubmitterName(submitterName);
        process.setSubmitTime(LocalDateTime.now());
        process.setSubmitComment(comment);

        approvalProcessMapper.insert(process);
    }

    /**
     * 保存校验结果
     */
    private void saveValidationResults(DocumentInfo document, ValidationResult result,
                                       String operatorId, String operatorName) {
        for (ValidationIssue issue : result.getIssues()) {
            ValidationRecord record = new ValidationRecord();
            record.setId(issue.getIssueId());
            record.setDocumentId(document.getId());
            record.setDocumentVersion(document.getVersion());
            record.setValidationType(issue.getValidationType());
            record.setValidationTypeName(issue.getValidationTypeName());
            record.setValidationRule(issue.getRuleCode());
            record.setRuleLevel(issue.getRuleLevel());
            record.setIsPassed(issue.isPassed() ? 1 : 0);
            record.setErrorCode(issue.getErrorCode());
            record.setErrorMessage(issue.getErrorMessage());
            record.setErrorLineStart(issue.getErrorLineStart());
            record.setErrorLineEnd(issue.getErrorLineEnd());
            record.setSuggestion(issue.getSuggestion());
            record.setOriginalText(issue.getOriginalText());
            record.setSuggestedText(issue.getSuggestedText());
            record.setValidatedBy(operatorId);
            record.setValidatedByName(operatorName);
            record.setValidatedAt(LocalDateTime.now());
            record.setIsAutoFixed(0);
            record.setIsAccepted(null);

            validationRecordMapper.insert(record);
        }
    }

    /**
     * 计算内容哈希
     */
    private String calculateHash(String content) {
        if (content == null) return null;
        return DigestUtils.md5DigestAsHex(content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 计算差异
     */
    private List<Map<String, Object>> computeDiff(String contentA, String contentB) {
        List<Map<String, Object>> diffs = new ArrayList<>();

        if (contentA == null) contentA = "";
        if (contentB == null) contentB = "";

        String[] linesA = contentA.split("\n");
        String[] linesB = contentB.split("\n");

        int maxLines = Math.max(linesA.length, linesB.length);
        
        for (int i = 0; i < maxLines; i++) {
            String lineA = i < linesA.length ? linesA[i] : null;
            String lineB = i < linesB.length ? linesB[i] : null;

            if (!Objects.equals(lineA, lineB)) {
                Map<String, Object> diff = new HashMap<>();
                diff.put("lineNumber", i + 1);
                
                if (lineA == null) {
                    diff.put("type", "ADD");
                    diff.put("contentB", lineB);
                } else if (lineB == null) {
                    diff.put("type", "DELETE");
                    diff.put("contentA", lineA);
                } else {
                    diff.put("type", "MODIFY");
                    diff.put("contentA", lineA);
                    diff.put("contentB", lineB);
                }
                
                diffs.add(diff);
            }
        }

        return diffs;
    }
}
