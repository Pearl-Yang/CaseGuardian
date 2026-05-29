package com.legal.government.service.impl;

import com.legal.government.entity.QualityRule;
import com.legal.government.mapper.QualityRuleMapper;
import com.legal.government.service.QualityRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 质量检查规则服务实现
 */
@Service
public class QualityRuleServiceImpl implements QualityRuleService {

    @Autowired
    private QualityRuleMapper qualityRuleMapper;

    @Override
    public List<QualityRule> getAllActiveRules() {
        return qualityRuleMapper.selectAllActiveRules();
    }

    @Override
    public List<QualityRule> getRulesByCategory(String category) {
        return qualityRuleMapper.selectActiveByCategory(category);
    }

    @Override
    public List<QualityRule> getRulesByTarget(String target) {
        return qualityRuleMapper.selectActiveByTarget(target);
    }

    @Override
    public List<QualityRule> getRulesByCaseType(String caseType) {
        return qualityRuleMapper.selectActiveByCaseType(caseType);
    }

    @Override
    public QualityRule getRuleById(Long ruleId) {
        return qualityRuleMapper.selectById(ruleId);
    }

    @Override
    @Transactional
    public void addRule(QualityRule rule) {
        rule.setIsActive(true);
        rule.setIsSystem(false);
        rule.setCreateTime(LocalDateTime.now());
        qualityRuleMapper.insert(rule);
    }

    @Override
    @Transactional
    public void updateRule(QualityRule rule) {
        rule.setUpdateTime(LocalDateTime.now());
        qualityRuleMapper.updateById(rule);
    }

    @Override
    @Transactional
    public void toggleRuleStatus(Long ruleId, Boolean isActive) {
        QualityRule rule = qualityRuleMapper.selectById(ruleId);
        if (rule != null) {
            rule.setIsActive(isActive);
            rule.setUpdateTime(LocalDateTime.now());
            qualityRuleMapper.updateById(rule);
        }
    }

    @Override
    @Transactional
    public void batchImportRules(List<QualityRule> rules) {
        for (QualityRule rule : rules) {
            rule.setIsActive(true);
            rule.setIsSystem(false);
            rule.setCreateTime(LocalDateTime.now());
            qualityRuleMapper.insert(rule);
        }
    }

    @Override
    public List<QualityRule> getRuleStatistics() {
        return qualityRuleMapper.selectCategoryStatistics();
    }
}
