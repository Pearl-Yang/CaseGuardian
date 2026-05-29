package com.legal.government.controller;

import com.legal.government.entity.CaseDocument;
import com.legal.government.entity.CaseDocumentVersion;
import com.legal.government.entity.DocumentContradiction;
import com.legal.government.service.CaseDocumentService;
import com.legal.government.service.DocumentComparisonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 案件文档管理控制器
 * 提供文档版本管理、对比、矛盾检测等API接口
 */
@RestController
@RequestMapping("/api/case-document")
public class CaseDocumentController {
    
    @Autowired
    private CaseDocumentService documentService;
    
    @Autowired
    private DocumentComparisonService comparisonService;
    
    /**
     * 创建文档
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createDocument(
            @RequestBody CreateDocumentRequest request) {
        try {
            CaseDocument document = documentService.createDocument(
                    request.getCaseId(),
                    request.getDocumentType(),
                    request.getDocumentName(),
                    request.getContent(),
                    request.getUserId(),
                    request.getUserName()
            );
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", document,
                    "message", "文档创建成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    
    /**
     * 提交新版本
     */
    @PostMapping("/{documentId}/submit-version")
    public ResponseEntity<Map<String, Object>> submitNewVersion(
            @PathVariable Long documentId,
            @RequestBody SubmitVersionRequest request) {
        try {
            CaseDocumentVersion version = documentService.submitNewVersion(
                    documentId,
                    request.getContent(),
                    request.getChangeSummary(),
                    request.getChangeType(),
                    request.getUserId(),
                    request.getUserName()
            );
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", version,
                    "message", "新版本提交成功，当前版本号：" + version.getVersionNumber()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    
    /**
     * 获取版本历史
     */
    @GetMapping("/{documentId}/versions")
    public ResponseEntity<Map<String, Object>> getVersionHistory(@PathVariable Long documentId) {
        List<CaseDocumentVersion> history = documentService.getVersionHistory(documentId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", history,
                "total", history.size()
        ));
    }
    
    /**
     * 获取指定版本
     */
    @GetMapping("/{documentId}/version/{versionNumber}")
    public ResponseEntity<Map<String, Object>> getVersion(
            @PathVariable Long documentId,
            @PathVariable Integer versionNumber) {
        CaseDocumentVersion version = documentService.getVersion(documentId, versionNumber);
        if (version == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", version
        ));
    }
    
    /**
     * 对比两个版本
     */
    @GetMapping("/{documentId}/compare")
    public ResponseEntity<Map<String, Object>> compareVersions(
            @PathVariable Long documentId,
            @RequestParam Integer versionFrom,
            @RequestParam Integer versionTo) {
        Object result = documentService.compareVersions(documentId, versionFrom, versionTo);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
        ));
    }
    
    /**
     * 获取当前版本
     */
    @GetMapping("/{documentId}/current-version")
    public ResponseEntity<Map<String, Object>> getCurrentVersion(@PathVariable Long documentId) {
        CaseDocumentVersion version = documentService.getCurrentVersion(documentId);
        if (version == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", version
        ));
    }
    
    /**
     * 撤销到指定版本
     */
    @PostMapping("/{documentId}/rollback/{versionNumber}")
    public ResponseEntity<Map<String, Object>> rollbackToVersion(
            @PathVariable Long documentId,
            @PathVariable Integer versionNumber,
            @RequestBody RollbackRequest request) {
        try {
            CaseDocumentVersion version = documentService.rollbackToVersion(
                    documentId,
                    versionNumber,
                    request.getUserId(),
                    request.getUserName()
            );
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", version,
                    "message", "已撤销到版本 " + versionNumber + "，当前版本号：" + version.getVersionNumber()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    
    /**
     * 获取案件的所有文档
     */
    @GetMapping("/case/{caseId}")
    public ResponseEntity<Map<String, Object>> getCaseDocuments(@PathVariable Long caseId) {
        List<CaseDocument> documents = documentService.getCaseDocuments(caseId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", documents,
                "total", documents.size()
        ));
    }
    
    /**
     * 更新审批状态
     */
    @PostMapping("/approve/{versionId}")
    public ResponseEntity<Map<String, Object>> updateApproveStatus(
            @PathVariable Long versionId,
            @RequestBody ApproveRequest request) {
        documentService.updateApproveStatus(versionId, request.getApproveStatus(), request.getComment());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "审批状态已更新"
        ));
    }
    
    /**
     * 获取矛盾检测记录
     */
    @GetMapping("/contradictions/{caseId}")
    public ResponseEntity<Map<String, Object>> getContradictions(@PathVariable Long caseId) {
        List<DocumentContradiction> contradictions = documentService.getContradictions(caseId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", contradictions,
                "total", contradictions.size()
        ));
    }
    
    /**
     * 标记矛盾状态
     */
    @PostMapping("/contradiction/{contradictionId}/status")
    public ResponseEntity<Map<String, Object>> updateContradictionStatus(
            @PathVariable Long contradictionId,
            @RequestBody UpdateContradictionRequest request) {
        documentService.updateContradictionStatus(
                contradictionId, 
                request.getStatus(), 
                request.getReviewComment()
        );
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "矛盾状态已更新"
        ));
    }
    
    /**
     * 手动添加矛盾记录
     */
    @PostMapping("/contradiction/manual")
    public ResponseEntity<Map<String, Object>> addManualContradiction(
            @RequestBody ManualContradictionRequest request) {
        documentService.addManualContradiction(
                request.getCaseId(),
                request.getDocumentId1(),
                request.getVersionId1(),
                request.getDocumentId2(),
                request.getVersionId2(),
                request.getContradictionType(),
                request.getContradictionContent(),
                request.getLocation1(),
                request.getLocation2(),
                request.getSeverity(),
                request.getUserId()
        );
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "矛盾记录已添加"
        ));
    }
    
    /**
     * 对比分析（对比两个版本的差异并返回详细信息）
     */
    @GetMapping("/compare/analysis")
    public ResponseEntity<Map<String, Object>> compareAnalysis(
            @RequestParam Long documentId,
            @RequestParam Integer versionFrom,
            @RequestParam Integer versionTo) {
        Object result = comparisonService.compareVersions(documentId, versionFrom, versionTo);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
        ));
    }
    
    /**
     * 检测案件中的所有矛盾
     */
    @GetMapping("/detect-contradictions/{caseId}")
    public ResponseEntity<Map<String, Object>> detectContradictions(@PathVariable Long caseId) {
        Object result = comparisonService.detectContradictions(caseId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
        ));
    }
    
    /**
     * 风险分析
     */
    @GetMapping("/risk-analysis")
    public ResponseEntity<Map<String, Object>> analyzeRisk(
            @RequestParam Long documentId,
            @RequestParam Integer versionFrom,
            @RequestParam Integer versionTo) {
        Object result = comparisonService.analyzeChangeRisk(documentId, versionFrom, versionTo);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
        ));
    }
}

/**
 * 请求参数类
 */
class CreateDocumentRequest {
    private Long caseId;
    private String documentType;
    private String documentName;
    private String content;
    private Long userId;
    private String userName;

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}

class SubmitVersionRequest {
    private String content;
    private String changeSummary;
    private String changeType;
    private Long userId;
    private String userName;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getChangeSummary() { return changeSummary; }
    public void setChangeSummary(String changeSummary) { this.changeSummary = changeSummary; }
    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}

class RollbackRequest {
    private Long userId;
    private String userName;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}

class ApproveRequest {
    private String approveStatus;
    private String comment;

    public String getApproveStatus() { return approveStatus; }
    public void setApproveStatus(String approveStatus) { this.approveStatus = approveStatus; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}

class UpdateContradictionRequest {
    private String status;
    private String reviewComment;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}

class ManualContradictionRequest {
    private Long caseId;
    private Long documentId1;
    private Long versionId1;
    private Long documentId2;
    private Long versionId2;
    private String contradictionType;
    private String contradictionContent;
    private String location1;
    private String location2;
    private String severity;
    private Long userId;

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }
    public Long getDocumentId1() { return documentId1; }
    public void setDocumentId1(Long documentId1) { this.documentId1 = documentId1; }
    public Long getVersionId1() { return versionId1; }
    public void setVersionId1(Long versionId1) { this.versionId1 = versionId1; }
    public Long getDocumentId2() { return documentId2; }
    public void setDocumentId2(Long documentId2) { this.documentId2 = documentId2; }
    public Long getVersionId2() { return versionId2; }
    public void setVersionId2(Long versionId2) { this.versionId2 = versionId2; }
    public String getContradictionType() { return contradictionType; }
    public void setContradictionType(String contradictionType) { this.contradictionType = contradictionType; }
    public String getContradictionContent() { return contradictionContent; }
    public void setContradictionContent(String contradictionContent) { this.contradictionContent = contradictionContent; }
    public String getLocation1() { return location1; }
    public void setLocation1(String location1) { this.location1 = location1; }
    public String getLocation2() { return location2; }
    public void setLocation2(String location2) { this.location2 = location2; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
