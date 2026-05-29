package com.lawyer.document.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.mapper.ValidationRuleConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 校验规则服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationRuleService {

    private final ValidationRuleConfigMapper ruleConfigMapper;

    /**
     * 获取所有规则
     */
    public List<ValidationRuleConfig> getAllRules() {
        return ruleConfigMapper.selectList(null);
    }

    /**
     * 分页查询规则
     */
    public IPage<ValidationRuleConfig> pageRules(
            String validationType,
            String ruleLevel,
            Boolean enabled,
            int pageNum,
            int pageSize) {
        
        Page<ValidationRuleConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ValidationRuleConfig> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(validationType)) {
            queryWrapper.eq(ValidationRuleConfig::getValidationType, validationType);
        }
        if (StringUtils.hasText(ruleLevel)) {
            queryWrapper.eq(ValidationRuleConfig::getRuleLevel, ruleLevel);
        }
        if (enabled != null) {
            queryWrapper.eq(ValidationRuleConfig::getEnabled, enabled ? 1 : 0);
        }

        queryWrapper.orderByAsc(ValidationRuleConfig::getPriority);
        return ruleConfigMapper.selectPage(page, queryWrapper);
    }

    /**
     * 获取规则详情
     */
    public ValidationRuleConfig getRule(String ruleId) {
        return ruleConfigMapper.selectById(ruleId);
    }

    /**
     * 根据规则编码获取
     */
    public ValidationRuleConfig getByCode(String ruleCode) {
        return ruleConfigMapper.selectByRuleCode(ruleCode);
    }

    /**
     * 根据校验类型查询
     */
    public List<ValidationRuleConfig> getByType(String validationType) {
        return ruleConfigMapper.selectByTypeAndLevel(validationType, null, 1);
    }

    /**
     * 根据文书类型获取适用的规则
     */
    public List<ValidationRuleConfig> getRulesByDocumentType(String documentType) {
        return ruleConfigMapper.selectByDocumentType(documentType);
    }

    /**
     * 创建规则
     */
    @Transactional
    public ValidationRuleConfig createRule(ValidationRuleConfig rule, String operatorId) {
        log.info("创建校验规则: {}", rule.getRuleName());

        rule.setId(UUID.randomUUID().toString());
        rule.setCreateTime(LocalDateTime.now());
        rule.setCreateBy(operatorId);
        rule.setIsSystem(0);
        rule.setEnabled(1);

        if (rule.getPriority() == null) {
            rule.setPriority(100);
        }

        ruleConfigMapper.insert(rule);
        return rule;
    }

    /**
     * 更新规则
     */
    @Transactional
    public ValidationRuleConfig updateRule(String ruleId, ValidationRuleConfig updates, String operatorId) {
        log.info("更新校验规则: {}", ruleId);

        ValidationRuleConfig existing = ruleConfigMapper.selectById(ruleId);
        if (existing == null) {
            throw new RuntimeException("规则不存在");
        }

        // 系统内置规则不允许修改关键字段
        if (existing.getIsSystem() == 1) {
            if (!StringUtils.equals(updates.getRuleLevel(), existing.getRuleLevel()) ||
                !StringUtils.equals(updates.getValidationType(), existing.getValidationType())) {
                throw new RuntimeException("系统内置规则不允许修改关键字段");
            }
        }

        // 更新字段
        if (StringUtils.hasText(updates.getRuleName())) {
            existing.setRuleName(updates.getRuleName());
        }
        if (StringUtils.hasText(updates.getRuleDescription())) {
            existing.setRuleDescription(updates.getRuleDescription());
        }
        if (updates.getRuleExpression() != null) {
            existing.setRuleExpression(updates.getRuleExpression());
        }
        if (updates.getRuleScript() != null) {
            existing.setRuleScript(updates.getRuleScript());
        }
        if (updates.getRuleParams() != null) {
            existing.setRuleParams(updates.getRuleParams());
        }
        if (StringUtils.hasText(updates.getErrorTemplate())) {
            existing.setErrorTemplate(updates.getErrorTemplate());
        }
        if (StringUtils.hasText(updates.getSuggestionTemplate())) {
            existing.setSuggestionTemplate(updates.getSuggestionTemplate());
        }
        if (updates.getPriority() != null) {
            existing.setPriority(updates.getPriority());
        }
        if (updates.getEnabled() != null) {
            existing.setEnabled(updates.getEnabled());
        }
        if (updates.getApplyToTypes() != null) {
            existing.setApplyToTypes(updates.getApplyToTypes());
        }
        if (StringUtils.hasText(updates.getRemark())) {
            existing.setRemark(updates.getRemark());
        }

        existing.setUpdateTime(LocalDateTime.now());
        existing.setUpdateBy(operatorId);

        ruleConfigMapper.updateById(existing);
        return existing;
    }

    /**
     * 启用/禁用规则
     */
    @Transactional
    public void toggleRule(String ruleId, boolean enabled, String operatorId) {
        ValidationRuleConfig rule = ruleConfigMapper.selectById(ruleId);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }

        if (rule.getIsSystem() == 1) {
            throw new RuntimeException("系统内置规则不允许禁用");
        }

        rule.setEnabled(enabled ? 1 : 0);
        rule.setUpdateTime(LocalDateTime.now());
        rule.setUpdateBy(operatorId);

        ruleConfigMapper.updateById(rule);
        log.info("{}校验规则: {}", enabled ? "启用" : "禁用", rule.getRuleName());
    }

    /**
     * 删除规则
     */
    @Transactional
    public void deleteRule(String ruleId) {
        ValidationRuleConfig rule = ruleConfigMapper.selectById(ruleId);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }

        if (rule.getIsSystem() == 1) {
            throw new RuntimeException("系统内置规则不允许删除");
        }

        ruleConfigMapper.deleteById(ruleId);
        log.info("删除校验规则: {}", rule.getRuleName());
    }

    /**
     * 批量启用/禁用规则
     */
    @Transactional
    public void batchToggleRules(List<String> ruleIds, boolean enabled, String operatorId) {
        for (String ruleId : ruleIds) {
            toggleRule(ruleId, enabled, operatorId);
        }
    }

    /**
     * 重置为默认规则
     */
    @Transactional
    public void resetToDefault() {
        // 删除非系统内置规则
        LambdaQueryWrapper<ValidationRuleConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ValidationRuleConfig::getIsSystem, 0);
        ruleConfigMapper.delete(queryWrapper);

        log.info("已重置校验规则为默认配置");
    }
}
