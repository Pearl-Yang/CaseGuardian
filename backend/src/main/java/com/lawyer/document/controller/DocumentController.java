package com.lawyer.document.controller;

import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.entity.ValidationRecord;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.service.DocumentService;
import com.lawyer.document.service.ValidationRuleService;
import com.lawyer.document.validator.result.ValidationResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文书管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final ValidationRuleService validationRuleService;

    /**
     * 创建文书
     */
    @PostMapping
    public Result<DocumentInfo> createDocument(@RequestBody CreateDocumentRequest request,
                                                @RequestHeader("X-User-Id") String userId,
                                                @RequestHeader("X-User-Name") String userName) {
        log.info("创建文书请求: {}", request);

        DocumentInfo document = new DocumentInfo();
        document.setCaseId(request.getCaseId());
        document.setCaseNumber(request.getCaseNumber());
        document.setDocumentType(request.getDocumentType());
        document.setDocumentTypeName(request.getDocumentTypeName());
        document.setDocumentName(request.getDocumentName());
        document.setDocumentContent(request.getDocumentContent());

        DocumentInfo created = documentService.createDocument(document, userId, userName);
        return Result.success(created);
    }

    /**
     * 更新文书
     */
    @PutMapping("/{documentId}")
    public Result<DocumentInfo> updateDocument(@PathVariable String documentId,
                                                @RequestBody UpdateDocumentRequest request,
                                                @RequestHeader("X-User-Id") String userId,
                                                @RequestHeader("X-User-Name") String userName) {
        log.info("更新文书请求: {}, documentId: {}", request, documentId);

        DocumentInfo updates = new DocumentInfo();
        updates.setDocumentName(request.getDocumentName());
        updates.setDocumentContent(request.getDocumentContent());

        DocumentInfo updated = documentService.updateDocument(
                documentId, updates, userId, userName, request.getChangeSummary());
        return Result.success(updated);
    }

    /**
     * 获取文书详情
     */
    @GetMapping("/{documentId}")
    public Result<Map<String, Object>> getDocumentDetail(@PathVariable String documentId) {
        Map<String, Object> detail = documentService.getDocumentDetail(documentId);
        if (detail == null) {
            return Result.fail("文书不存在");
        }
        return Result.success(detail);
    }

    /**
     * 获取文书详情
     */
    @GetMapping("/{documentId}/info")
    public Result<DocumentInfo> getDocument(@PathVariable String documentId) {
        DocumentInfo document = documentService.getDocument(documentId);
        if (document == null) {
            return Result.fail("文书不存在");
        }
        return Result.success(document);
    }

    /**
     * 分页查询文书
     */
    @GetMapping
    public Result<IPage<DocumentInfo>> pageDocuments(
            @RequestParam(required = false) String caseId,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        IPage<DocumentInfo> page = documentService.pageDocuments(
                caseId, documentType, status, keyword, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取案件下的文书列表
     */
    @GetMapping("/case/{caseId}")
    public Result<List<DocumentInfo>> listByCase(@PathVariable String caseId) {
        List<DocumentInfo> documents = documentService.listByCase(caseId);
        return Result.success(documents);
    }

    /**
     * 删除文书
     */
    @DeleteMapping("/{documentId}")
    public Result<Void> deleteDocument(@PathVariable String documentId,
                                       @RequestHeader("X-User-Id") String userId) {
        try {
            documentService.deleteDocument(documentId, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 提交审批
     */
    @PostMapping("/{documentId}/submit")
    public Result<Void> submitForApproval(@PathVariable String documentId,
                                            @RequestBody SubmitApprovalRequest request,
                                            @RequestHeader("X-User-Id") String userId,
                                            @RequestHeader("X-User-Name") String userName) {
        try {
            documentService.submitForApproval(
                    documentId, userId, userName, 
                    request.getApprovalType(), request.getComment());
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 执行校验
     */
    @PostMapping("/{documentId}/validate")
    public Result<ValidationResult> validateDocument(
            @PathVariable String documentId,
            @RequestBody(required = false) ValidateDocumentRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Name") String userName) {
        
        try {
            List<String> validationTypes = request != null ? request.getValidationTypes() : null;
            ValidationResult result = documentService.validateDocument(
                    documentId, userId, userName, validationTypes);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取校验记录
     */
    @GetMapping("/{documentId}/validations")
    public Result<List<ValidationRecord>> getValidationRecords(
            @PathVariable String documentId,
            @RequestParam(required = false) String validationType,
            @RequestParam(required = false) Boolean unprocessedOnly) {
        
        List<ValidationRecord> records = documentService.getValidationRecords(
                documentId, validationType, unprocessedOnly);
        return Result.success(records);
    }

    /**
     * 处理校验提示（接受/拒绝）
     */
    @PostMapping("/{documentId}/validations/{issueId}/process")
    public Result<Void> processValidationIssue(
            @PathVariable String documentId,
            @PathVariable String issueId,
            @RequestBody ProcessIssueRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Name") String userName) {
        
        try {
            documentService.processValidationIssue(
                    documentId, issueId, 
                    request.isAccepted(), request.getReason(),
                    userId, userName);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取文书版本列表
     */
    @GetMapping("/{documentId}/versions")
    public Result<List<com.lawyer.document.entity.DocumentVersion>> getDocumentVersions(
            @PathVariable String documentId) {
        
        List<com.lawyer.document.entity.DocumentVersion> versions = 
                documentService.getDocumentVersions(documentId);
        return Result.success(versions);
    }

    /**
     * 获取特定版本
     */
    @GetMapping("/{documentId}/versions/{version}")
    public Result<com.lawyer.document.entity.DocumentVersion> getDocumentVersion(
            @PathVariable String documentId,
            @PathVariable Integer version) {
        
        com.lawyer.document.entity.DocumentVersion versionEntity = 
                documentService.getDocumentVersion(documentId, version);
        if (versionEntity == null) {
            return Result.fail("版本不存在");
        }
        return Result.success(versionEntity);
    }

    /**
     * 版本对比
     */
    @GetMapping("/{documentId}/compare")
    public Result<Map<String, Object>> compareVersions(
            @PathVariable String documentId,
            @RequestParam Integer versionA,
            @RequestParam Integer versionB) {
        
        try {
            Map<String, Object> result = documentService.compareVersions(
                    documentId, versionA, versionB);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取文书统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        Map<String, Object> stats = documentService.getStatistics(startDate, endDate);
        return Result.success(stats);
    }

    // ============ 内部类 ============

    @lombok.Data
    public static class CreateDocumentRequest {
        private String caseId;
        private String caseNumber;
        private String documentType;
        private String documentTypeName;
        private String documentName;
        private String documentContent;
    }

    @lombok.Data
    public static class UpdateDocumentRequest {
        private String documentName;
        private String documentContent;
        private String changeSummary;
    }

    @lombok.Data
    public static class SubmitApprovalRequest {
        private String approvalType;
        private String comment;
    }

    @lombok.Data
    public static class ValidateDocumentRequest {
        private List<String> validationTypes;
        private boolean validateNow = true;
    }

    @lombok.Data
    public static class ProcessIssueRequest {
        private boolean accepted;
        private String reason;
    }
}
