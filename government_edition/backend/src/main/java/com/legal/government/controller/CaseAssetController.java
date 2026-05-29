package com.legal.government.controller;

import com.legal.government.entity.CaseAsset;
import com.legal.government.service.CaseAssetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 案件财物控制器
 */
@RestController
@RequestMapping("/asset")
@CrossOrigin
public class CaseAssetController {

    @Resource
    private CaseAssetService caseAssetService;

    /**
     * 获取案件财物列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAssetList(
            @RequestParam(required = false) Long caseId,
            @RequestParam(required = false) String assetType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String custodian) {

        List<CaseAsset> assets;
        if (caseId != null) {
            assets = caseAssetService.getAssetsByCaseId(caseId);
        } else if (assetType != null) {
            assets = caseAssetService.getAssetsByType(assetType);
        } else if (status != null) {
            assets = caseAssetService.getAssetsByStatus(status);
        } else if (custodian != null) {
            assets = caseAssetService.getAssetsByCustodian(custodian);
        } else {
            assets = caseAssetService.list();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", assets);
        result.put("total", assets.size());

        return ResponseEntity.ok(result);
    }

    /**
     * 根据ID获取财物
     */
    @GetMapping("/{id}")
    public ResponseEntity<CaseAsset> getAssetById(@PathVariable Long id) {
        CaseAsset asset = caseAssetService.getById(id);
        if (asset == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(asset);
    }

    /**
     * 创建财物
     */
    @PostMapping
    public ResponseEntity<CaseAsset> createAsset(@RequestBody CaseAsset asset) {
        caseAssetService.addAsset(asset);
        return ResponseEntity.ok(asset);
    }

    /**
     * 更新财物
     */
    @PutMapping("/{id}")
    public ResponseEntity<Boolean> updateAsset(@PathVariable Long id, @RequestBody CaseAsset asset) {
        asset.setId(id);
        boolean success = caseAssetService.updateAsset(asset);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除财物
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteAsset(@PathVariable Long id) {
        boolean success = caseAssetService.deleteAsset(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除财物
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> batchDeleteAssets(@RequestBody List<Long> ids) {
        boolean success = caseAssetService.batchDeleteAssets(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取案件财物统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAssetStatistics(@RequestParam Long caseId) {
        Map<String, Object> stats = caseAssetService.getAssetStatistics(caseId);
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取财物总价值
     */
    @GetMapping("/total-value")
    public ResponseEntity<BigDecimal> getTotalValue(@RequestParam Long caseId) {
        BigDecimal totalValue = caseAssetService.getTotalValue(caseId);
        return ResponseEntity.ok(totalValue);
    }

    /**
     * 获取即将到期财物
     */
    @GetMapping("/expiring")
    public ResponseEntity<List<CaseAsset>> getExpiringAssets(
            @RequestParam(defaultValue = "7") Integer daysBefore) {
        List<CaseAsset> assets = caseAssetService.getExpiringAssets(daysBefore);
        return ResponseEntity.ok(assets);
    }

    /**
     * 批量更新财物状态
     */
    @PostMapping("/batch-update-status")
    public ResponseEntity<Boolean> batchUpdateStatus(
            @RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        String status = (String) params.get("status");

        for (Long id : ids) {
            CaseAsset asset = caseAssetService.getById(id);
            if (asset != null) {
                asset.setStatus(status);
                caseAssetService.updateAsset(asset);
            }
        }
        return ResponseEntity.ok(true);
    }

    /**
     * 导出财物清单
     */
    @GetMapping("/export")
    public ResponseEntity<List<CaseAsset>> exportAssets(@RequestParam Long caseId) {
        List<CaseAsset> assets = caseAssetService.getAssetsByCaseId(caseId);
        return ResponseEntity.ok(assets);
    }
}
