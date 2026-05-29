package com.legal.government.controller;

import com.legal.government.entity.AssetSyncRecord;
import com.legal.government.entity.CaseAsset;
import com.legal.government.service.AssetSyncService;
import com.legal.government.service.CaseAssetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 财物同步控制器 - 提供部门负责人和全院的财物查询接口
 */
@RestController
@RequestMapping("/api/asset-sync")
@CrossOrigin
public class AssetSyncController {

    @Resource
    private AssetSyncService assetSyncService;

    @Resource
    private CaseAssetService caseAssetService;

    /**
     * 获取部门财物统计（部门负责人视角）
     */
    @GetMapping("/department/{departmentId}/statistics")
    public ResponseEntity<Map<String, Object>> getDeptStatistics(@PathVariable Long departmentId) {
        Map<String, Object> stats = assetSyncService.getDeptAssetStatistics(departmentId);
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取全院财物统计（院领导视角）
     */
    @GetMapping("/court/statistics")
    public ResponseEntity<Map<String, Object>> getCourtStatistics() {
        Map<String, Object> stats = assetSyncService.getCourtAssetStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取部门同步概览
     */
    @GetMapping("/department/{departmentId}/overview")
    public ResponseEntity<Map<String, Object>> getDeptSyncOverview(@PathVariable Long departmentId) {
        Map<String, Object> overview = assetSyncService.getDeptSyncOverview(departmentId);
        return ResponseEntity.ok(overview);
    }

    /**
     * 获取评审用财物清单
     * @param departmentId 部门ID（可选，不传则查全院）
     * @param startDate 开始时间
     * @param endDate 结束时间
     */
    @GetMapping("/review/list")
    public ResponseEntity<List<AssetSyncRecord>> getReviewList(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate) {

        List<AssetSyncRecord> records = assetSyncService.getReviewAssets(departmentId, startDate, endDate);
        return ResponseEntity.ok(records);
    }

    /**
     * 核对评审 - 核对案件财物当前值与同步快照
     */
    @GetMapping("/verify/{caseId}")
    public ResponseEntity<Map<String, Object>> verifyForReview(@PathVariable Long caseId) {
        Map<String, Object> result = assetSyncService.verifyForReview(caseId);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取案件的同步记录历史
     */
    @GetMapping("/history/{caseId}")
    public ResponseEntity<List<AssetSyncRecord>> getSyncHistory(@PathVariable Long caseId) {
        List<AssetSyncRecord> history = assetSyncService.getSyncHistory(caseId);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取案件的最新同步快照
     */
    @GetMapping("/snapshot/{caseId}")
    public ResponseEntity<Map<String, Object>> getLatestSnapshot(@PathVariable Long caseId) {
        String snapshot = assetSyncService.getLatestSnapshot(caseId);
        Map<String, Object> result = new HashMap<>();
        result.put("caseId", caseId);
        result.put("snapshot", snapshot);
        result.put("snapshotTime", LocalDateTime.now().toString());
        return ResponseEntity.ok(result);
    }

    /**
     * 手动触发同步（当承办人完成财物操作后调用）
     */
    @PostMapping("/trigger")
    public ResponseEntity<Map<String, Object>> triggerSync(
            @RequestParam Long assetId,
            @RequestParam String operationType,
            @RequestParam(required = false, defaultValue = "system") String operatorName) {

        CaseAsset asset = caseAssetService.getById(assetId);
        if (asset == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "财物不存在");
            return ResponseEntity.badRequest().body(error);
        }

        AssetSyncRecord record;
        switch (operationType.toUpperCase()) {
            case "CREATE":
                record = assetSyncService.syncAssetCreate(asset, null, operatorName);
                break;
            case "UPDATE":
                record = assetSyncService.syncAssetUpdate(asset, null, operatorName, null);
                break;
            case "CONFIRM":
                record = assetSyncService.confirmAssetChange(asset, null, operatorName);
                break;
            default:
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "不支持的操作类型");
                return ResponseEntity.badRequest().body(error);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("syncRecordId", record.getId());
        result.put("syncVersion", record.getSyncVersion());
        result.put("syncTime", record.getSyncTime());

        return ResponseEntity.ok(result);
    }

    /**
     * 批量核对评审（用于月度、季度、年度评审）
     */
    @PostMapping("/batch-verify")
    public ResponseEntity<Map<String, Object>> batchVerify(
            @RequestParam Long departmentId,
            @RequestParam String reviewPeriod) {

        Map<String, Object> result = new HashMap<>();

        // 计算评审周期的时间范围
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate;
        LocalDateTime endDate = now;

        switch (reviewPeriod.toUpperCase()) {
            case "MONTHLY":
                startDate = now.minusMonths(1);
                break;
            case "QUARTERLY":
                startDate = now.minusMonths(3);
                break;
            case "YEARLY":
                startDate = now.minusYears(1);
                break;
            default:
                startDate = now.minusMonths(1);
        }

        // 获取评审期间的同步记录
        List<AssetSyncRecord> reviewRecords = assetSyncService.getReviewAssets(departmentId, startDate, endDate);

        // 统计核对结果
        int matchedCount = 0;
        int mismatchCount = 0;
        for (AssetSyncRecord record : reviewRecords) {
            Map<String, Object> verifyResult = assetSyncService.verifyForReview(record.getCaseId());
            if (Boolean.TRUE.equals(verifyResult.get("match"))) {
                matchedCount++;
            } else {
                mismatchCount++;
            }
        }

        result.put("departmentId", departmentId);
        result.put("reviewPeriod", reviewPeriod);
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("totalRecords", reviewRecords.size());
        result.put("matchedCount", matchedCount);
        result.put("mismatchCount", mismatchCount);
        result.put("reviewTime", LocalDateTime.now());

        return ResponseEntity.ok(result);
    }
}
