package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.CardFillRecord;
import com.legal.government.service.CardFillService;
import com.legal.government.service.DocumentUploadService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 案卡回填控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/card-fill")
@CrossOrigin
public class CardFillController {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    private CardFillService cardFillService;

    @Resource
    private DocumentUploadService documentUploadService;

    /**
     * 上传文书并触发自动回填
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam String caseId,
            @RequestParam MultipartFile file,
            @RequestParam(required = false, defaultValue = "auto") String triggerMode) {

        try {
            // 1. 保存文件
            byte[] fileBytes = file.getBytes();
            String originalFilename = file.getOriginalFilename();
            String uploadedBy = "system"; // TODO: 从认证信息获取

            Long documentId = documentUploadService.uploadDocument(
                    caseId, originalFilename, fileBytes, uploadedBy);

            // 2. 异步回填
            if ("auto".equals(triggerMode)) {
                cardFillService.autoFillAsync(caseId, documentId);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("documentId", documentId);
            response.put("caseId", caseId);
            response.put("message", "文书上传成功，正在自动回填");
            response.put("triggerMode", triggerMode);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("文书上传失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 批量上传文书
     */
    @PostMapping("/upload/batch")
    public ResponseEntity<Map<String, Object>> batchUpload(
            @RequestParam String caseId,
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false) String triggerMode) {

        try {
            List<Long> documentIds = new java.util.ArrayList<>();
            for (MultipartFile file : files) {
                byte[] fileBytes = file.getBytes();
                String filename = file.getOriginalFilename();
                Long docId = documentUploadService.uploadDocument(
                        caseId, filename, fileBytes, "system");
                documentIds.add(docId);
            }

            // 批量触发回填
            if ("auto".equals(triggerMode)) {
                cardFillService.batchFill(caseId, documentIds);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", documentIds.size());
            response.put("documentIds", documentIds);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("批量上传失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 手动触发回填
     */
    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeFill(
            @RequestParam String caseId,
            @RequestParam Long documentId) {

        try {
            CardFillRecord record = cardFillService.autoFill(caseId, documentId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("recordId", record.getId());
            response.put("autoFillCount", record.getAutoFillCount());
            // Calculate auto fill rate from existing fields
            int total = record.getTotalCards() != null ? record.getTotalCards() : 0;
            int filled = record.getAutoFillCount() != null ? record.getAutoFillCount() : 0;
            double autoFillRate = total > 0 ? (double) filled / total * 100 : 0;
            response.put("autoFillRate", autoFillRate);
            response.put("hasLowConfidence", record.getHasLowConfidence());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("回填执行失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 查询回填结果
     */
    @GetMapping("/result/{recordId}")
    public ResponseEntity<CardFillRecord> getFillResult(@PathVariable Long recordId) {
        CardFillRecord record = cardFillService.getFillResult(recordId);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    /**
     * 查询案件的最新回填记录
     */
    @GetMapping("/result/case/{caseId}/latest")
    public ResponseEntity<CardFillRecord> getLatestFill(@PathVariable String caseId) {
        CardFillRecord record = cardFillService.getLatestFillRecord(caseId);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    /**
     * 查询案件的版本历史
     */
    @GetMapping("/history/{caseId}")
    public ResponseEntity<List<CardFillRecord>> getFillHistory(@PathVariable String caseId) {
        List<CardFillRecord> history = cardFillService.getFillHistory(caseId);
        return ResponseEntity.ok(history);
    }

    /**
     * 人工确认回填（批量审核通过）
     */
    @PostMapping("/confirm/batch")
    public ResponseEntity<Map<String, Object>> batchConfirm(
            @RequestBody ConfirmRequest request) {

        try {
            int confirmedCount = 0;
            for (Long recordId : request.getRecordIds()) {
                if (cardFillService.confirmFill(recordId, request.getReviewer(),
                        request.getCorrections(), request.getComment())) {
                    confirmedCount++;
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("confirmedCount", confirmedCount);
            response.put("total", request.getRecordIds().size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("批量确认失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 确认单个回填记录
     */
    @PostMapping("/confirm/{recordId}")
    public ResponseEntity<Map<String, Object>> confirmFill(
            @PathVariable Long recordId,
            @RequestParam String reviewer,
            @RequestParam(required = false) String comment,
            @RequestParam(required = false) Map<String, Object> corrections) {

        boolean success = cardFillService.confirmFill(recordId, reviewer, corrections, comment);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("recordId", recordId);

        return success ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    /**
     * 驳回回填
     */
    @PostMapping("/reject/{recordId}")
    public ResponseEntity<Map<String, Object>> rejectFill(
            @PathVariable Long recordId,
            @RequestParam String reviewer,
            @RequestParam String reason) {

        boolean success = cardFillService.rejectFill(recordId, reviewer, reason);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);

        return success ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    /**
     * 获取待审核列表
     */
    @GetMapping("/pending")
    public ResponseEntity<List<CardFillRecord>> getPendingReview(
            @RequestParam(required = false) String reviewer) {

        List<CardFillRecord> pendingList = cardFillService.getPendingReview(reviewer);
        return ResponseEntity.ok(pendingList);
    }

    /**
     * 获取低置信度任务
     */
    @GetMapping("/low-confidence")
    public ResponseEntity<List<CardFillRecord>> getLowConfidenceTasks() {
        List<CardFillRecord> list = cardFillService.getPendingReview(null);
        return ResponseEntity.ok(list);
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = cardFillService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * 比较两个版本的回填差异
     */
    @GetMapping("/compare")
    public ResponseEntity<Map<String, Object>> compareVersions(
            @RequestParam Long caseId,
            @RequestParam(required = false) Integer version1,
            @RequestParam(required = false) Integer version2) {

        List<CardFillRecord> history = cardFillService.getFillHistory(String.valueOf(caseId));
        if (history.size() < 2) {
            return ResponseEntity.badRequest().body(Map.of("error", "版本不足"));
        }

        CardFillRecord v1 = null;
        CardFillRecord v2 = null;

        if (version1 != null && version2 != null) {
            v1 = history.stream().filter(r -> r.getVersion() == version1).findFirst().orElse(null);
            v2 = history.stream().filter(r -> r.getVersion() == version2).findFirst().orElse(null);
        } else {
            // 默认比较最新两个版本
            v1 = history.get(0);
            v2 = history.get(1);
        }

        Map<String, Object> comparison = compareTwoRecords(v1, v2);
        return ResponseEntity.ok(comparison);
    }

    /**
     * 人工修正单个字段
     */
    @PostMapping("/correct/{recordId}")
    public ResponseEntity<Map<String, Object>> correctField(
            @PathVariable Long recordId,
            @RequestParam String fieldCode,
            @RequestParam String correctedValue,
            @RequestParam String reviewer,
            @RequestParam(required = false) String reason) {

        CardFillRecord record = cardFillService.getFillResult(recordId);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }

        // 构造修正数据
        Map<String, Object> corrections = new HashMap<>();
        corrections.put(fieldCode, correctedValue);

        boolean success = cardFillService.confirmFill(recordId, reviewer, corrections, reason);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("field", fieldCode);
        response.put("correctedValue", correctedValue);

        return ResponseEntity.ok(response);
    }

    // ==================== 私有方法 ====================

    private Map<String, Object> compareTwoRecords(CardFillRecord r1, CardFillRecord r2) {
        Map<String, Object> diff = new LinkedHashMap<>();

        // TODO: 实现详细对比逻辑
        diff.put("version1", r1.getVersion());
        diff.put("version2", r2.getVersion());
        diff.put("version1_time", r1.getCreatedAt());
        diff.put("version2_time", r2.getCreatedAt());

        return diff;
    }

    /**
     * 确认请求DTO
     */
    public static class ConfirmRequest {
        private List<Long> recordIds;
        private String reviewer;
        private Map<String, Object> corrections;
        private String comment;

        // Getters and Setters
        public List<Long> getRecordIds() { return recordIds; }
        public void setRecordIds(List<Long> recordIds) { this.recordIds = recordIds; }
        public String getReviewer() { return reviewer; }
        public void setReviewer(String reviewer) { this.reviewer = reviewer; }
        public Map<String, Object> getCorrections() { return corrections; }
        public void setCorrections(Map<String, Object> corrections) { this.corrections = corrections; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
