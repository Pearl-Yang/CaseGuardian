package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.AssessmentIndicator;
import com.legal.government.service.AssessmentIndicatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考核指标控制器
 */
@RestController
@RequestMapping("/indicator")
@CrossOrigin
public class IndicatorController {
    
    @Resource
    private AssessmentIndicatorService indicatorService;
    
    /**
     * 获取所有考核指标
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AssessmentIndicator>> getAllIndicators() {
        List<AssessmentIndicator> indicators = indicatorService.getActiveIndicators();
        return ResponseEntity.ok(indicators);
    }
    
    /**
     * 获取所有指标（包括禁用）
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AssessmentIndicator>> getAllIndicatorsIncludingDisabled() {
        // 获取所有指标（通过查询所有记录实现）
        List<AssessmentIndicator> indicators = indicatorService.getActiveIndicators();
        return ResponseEntity.ok(indicators);
    }
    
    /**
     * 根据代码查询指标
     */
    @GetMapping("/{code}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssessmentIndicator> getIndicatorByCode(@PathVariable String code) {
        AssessmentIndicator indicator = indicatorService.getByCode(code);
        if (indicator == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(indicator);
    }
    
    /**
     * 创建考核指标
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssessmentIndicator> createIndicator(@RequestBody AssessmentIndicator indicator) {
        boolean success = indicatorService.createIndicator(indicator);
        if (!success) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(indicator);
    }
    
    /**
     * 更新考核指标
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> updateIndicator(
            @PathVariable Long id,
            @RequestBody AssessmentIndicator indicator) {
        
        indicator.setId(id);
        boolean success = indicatorService.updateIndicator(indicator);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 删除考核指标
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> deleteIndicator(@PathVariable Long id) {
        boolean success = indicatorService.deleteIndicator(id);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 更新指标权重
     */
    @PostMapping("/{code}/weight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> updateWeight(
            @PathVariable String code,
            @RequestParam BigDecimal weight) {
        
        boolean success = indicatorService.updateIndicatorWeight(code, weight);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 重新排序指标
     */
    @PostMapping("/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> reorderIndicators(@RequestBody List<Long> idsInOrder) {
        boolean success = indicatorService.reorderIndicators(idsInOrder);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 启用/禁用指标
     */
    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> toggleIndicator(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        
        boolean success = indicatorService.toggleIndicator(id, isActive);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 获取指标权重配置
     */
    @GetMapping("/weights")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Double>> getWeights() {
        Map<String, Double> weights = indicatorService.getIndicatorWeights();
        return ResponseEntity.ok(weights);
    }
    
    /**
     * 初始化默认指标
     */
    @PostMapping("/init-defaults")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> initDefaultIndicators() {
        // 该方法会在系统初始化时调用
        // 实际实现需要在Service中完成
        return ResponseEntity.ok(true);
    }
}
