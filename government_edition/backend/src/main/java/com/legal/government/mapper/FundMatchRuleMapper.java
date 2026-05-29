package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.FundMatchRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.util.List;

/**
 * 款项匹配规则Mapper
 */
@Mapper
public interface FundMatchRuleMapper extends BaseMapper<FundMatchRule> {
    
    /**
     * 根据规则类型查询启用的规则
     */
    @Select("SELECT * FROM fund_match_rule " +
            "WHERE rule_type = #{ruleType} AND is_active = 1 AND deleted = 0 " +
            "ORDER BY priority DESC")
    List<FundMatchRule> selectActiveByType(@Param("ruleType") String ruleType);
    
    /**
     * 查询所有启用的规则
     */
    @Select("SELECT * FROM fund_match_rule " +
            "WHERE is_active = 1 AND deleted = 0 " +
            "ORDER BY priority DESC, create_time DESC")
    List<FundMatchRule> selectAllActive();
    
    /**
     * 根据规则代码查询
     */
    @Select("SELECT * FROM fund_match_rule " +
            "WHERE rule_code = #{ruleCode} AND deleted = 0")
    FundMatchRule selectByCode(@Param("ruleCode") String ruleCode);
    
    /**
     * 按权重统计规则使用情况
     */
    @Select("SELECT rule_type, COUNT(*) as count, AVG(weight) as avg_weight, " +
            "SUM(match_count) as total_matches, SUM(success_count) as total_success " +
            "FROM fund_match_rule WHERE deleted = 0 " +
            "GROUP BY rule_type ORDER BY total_matches DESC")
    List<FundMatchRule> selectStatsByType();
    
    /**
     * 查询高权重规则
     */
    @Select("SELECT * FROM fund_match_rule " +
            "WHERE weight >= #{minWeight} AND is_active = 1 AND deleted = 0 " +
            "ORDER BY weight DESC, priority DESC")
    List<FundMatchRule> selectHighWeightRules(@Param("minWeight") BigDecimal minWeight);
    
    /**
     * 获取规则使用率统计
     */
    @Select("SELECT rule_code, rule_name, match_count, success_count, " +
            "CASE WHEN match_count > 0 THEN success_count * 1.0 / match_count ELSE 0 END as success_rate, " +
            "last_match_time " +
            "FROM fund_match_rule WHERE deleted = 0 ORDER BY match_count DESC")
    List<FundMatchRule> selectUsageStats();
}
