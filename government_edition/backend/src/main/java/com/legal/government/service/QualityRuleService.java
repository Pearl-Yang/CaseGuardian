package com.legal.government.service;

import com.legal.government.entity.QualityRule;
import java.util.List;

/**
 * 质量检查规则服务接口
 */
public interface QualityRuleService {

    /**
     * 查询所有启用的规则
     */
    List<QualityRule> getAllActiveRules();

    /**
     * 根据类别查询规则
     */
    List<QualityRule> getRulesByCategory(String category);

    /**
     * 根据检查对象查询规则
     */
    List<QualityRule> getRulesByTarget(String target);

    /**
     * 根据案件类型查询适用规则
     */
    List<QualityRule> getRulesByCaseType(String caseType);

    /**
     * 获取规则详情
     */
    QualityRule getRuleById(Long ruleId);

    /**
     * 新增规则
     */
    void addRule(QualityRule rule);

    /**
     * 更新规则
     */
    void updateRule(QualityRule rule);

    /**
     * 启用/禁用规则
     */
    void toggleRuleStatus(Long ruleId, Boolean isActive);

    /**
     * 批量导入规则
     */
    void batchImportRules(List<QualityRule> rules);

    /**
     * 获取规则统计
     */
    List<QualityRule> getRuleStatistics();
}
