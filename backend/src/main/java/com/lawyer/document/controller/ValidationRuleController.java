package com.lawyer.document.controller;

import com.lawyer.document.common.Result;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.service.ValidationRuleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 校验规则控制器
 */
@Slf4j
@RestController
@RequestMapping("/validation-rules")
@RequiredArgsConstructor
public class ValidationRuleController {

    private final ValidationRuleService validationRuleService;

    /**
     * 获取所有规则
     */
    @GetMapping
    public Result<List<ValidationRuleConfig>> getAllRules() {
        List<ValidationRuleConfig> rules = validationRuleService.getAllRules();
        return Result.success(rules);
    }

    /**
     * 分页查询规则
     */
    @GetMapping("/page")
    public Result<IPage<ValidationRuleConfig>> pageRules(
            @RequestParam(required = false) String validationType,
            @RequestParam(required = false) String ruleLevel,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        IPage<ValidationRuleConfig> page = validationRuleService.pageRules(
                validationType, ruleLevel, enabled, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取规则详情
     */
    @GetMapping("/{ruleId}")
    public Result<ValidationRuleConfig> getRule(@PathVariable String ruleId) {
        ValidationRuleConfig rule = validationRuleService.getRule(ruleId);
        if (rule == null) {
            return Result.fail("规则不存在");
        }
        return Result.success(rule);
    }

    /**
     * 根据规则编码获取
     */
    @GetMapping("/code/{ruleCode}")
    public Result<ValidationRuleConfig> getByCode(@PathVariable String ruleCode) {
        ValidationRuleConfig rule = validationRuleService.getByCode(ruleCode);
        if (rule == null) {
            return Result.fail("规则不存在");
        }
        return Result.success(rule);
    }

    /**
     * 根据校验类型获取
     */
    @GetMapping("/type/{validationType}")
    public Result<List<ValidationRuleConfig>> getByType(@PathVariable String validationType) {
        List<ValidationRuleConfig> rules = validationRuleService.getByType(validationType);
        return Result.success(rules);
    }

    /**
     * 根据文书类型获取适用的规则
     */
    @GetMapping("/document-type/{documentType}")
    public Result<List<ValidationRuleConfig>> getRulesByDocumentType(
            @PathVariable String documentType) {
        List<ValidationRuleConfig> rules = validationRuleService.getRulesByDocumentType(documentType);
        return Result.success(rules);
    }

    /**
     * 创建规则
     */
    @PostMapping
    public Result<ValidationRuleConfig> createRule(
            @RequestBody ValidationRuleConfig rule,
            @RequestHeader("X-User-Id") String userId) {
        
        ValidationRuleConfig created = validationRuleService.createRule(rule, userId);
        return Result.success(created);
    }

    /**
     * 更新规则
     */
    @PutMapping("/{ruleId}")
    public Result<ValidationRuleConfig> updateRule(
            @PathVariable String ruleId,
            @RequestBody ValidationRuleConfig updates,
            @RequestHeader("X-User-Id") String userId) {
        
        try {
            ValidationRuleConfig updated = validationRuleService.updateRule(ruleId, updates, userId);
            return Result.success(updated);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 启用规则
     */
    @PostMapping("/{ruleId}/enable")
    public Result<Void> enableRule(
            @PathVariable String ruleId,
            @RequestHeader("X-User-Id") String userId) {
        
        try {
            validationRuleService.toggleRule(ruleId, true, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 禁用规则
     */
    @PostMapping("/{ruleId}/disable")
    public Result<Void> disableRule(
            @PathVariable String ruleId,
            @RequestHeader("X-User-Id") String userId) {
        
        try {
            validationRuleService.toggleRule(ruleId, false, userId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{ruleId}")
    public Result<Void> deleteRule(@PathVariable String ruleId) {
        try {
            validationRuleService.deleteRule(ruleId);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 批量启用
     */
    @PostMapping("/batch/enable")
    public Result<Void> batchEnable(
            @RequestBody List<String> ruleIds,
            @RequestHeader("X-User-Id") String userId) {
        
        validationRuleService.batchToggleRules(ruleIds, true, userId);
        return Result.success(null);
    }

    /**
     * 批量禁用
     */
    @PostMapping("/batch/disable")
    public Result<Void> batchDisable(
            @RequestBody List<String> ruleIds,
            @RequestHeader("X-User-Id") String userId) {
        
        validationRuleService.batchToggleRules(ruleIds, false, userId);
        return Result.success(null);
    }

    /**
     * 重置为默认规则
     */
    @PostMapping("/reset")
    public Result<Void> resetToDefault() {
        validationRuleService.resetToDefault();
        return Result.success(null);
    }
}
