package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.QualityRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 质量检查规则Mapper接口
 */
@Mapper
public interface QualityRuleMapper extends BaseMapper<QualityRule> {

    /**
     * 根据类别查询启用的规则
     */
    @Select("SELECT * FROM quality_rule WHERE category = #{category} AND is_active = 1 AND deleted = 0")
    List<QualityRule> selectActiveByCategory(@Param("category") String category);

    /**
     * 查询所有启用的规则
     */
    @Select("SELECT * FROM quality_rule WHERE is_active = 1 AND deleted = 0 ORDER BY category, severity DESC")
    List<QualityRule> selectAllActiveRules();

    /**
     * 根据检查对象查询规则
     */
    @Select("SELECT * FROM quality_rule WHERE check_target = #{target} AND is_active = 1 AND deleted = 0")
    List<QualityRule> selectActiveByTarget(@Param("target") String target);

    /**
     * 根据案件类型查询适用规则
     */
    @Select("SELECT * FROM quality_rule WHERE is_active = 1 AND deleted = 0 AND (applicable_case_types IS NULL OR applicable_case_types LIKE CONCAT('%', #{caseType}, '%'))")
    List<QualityRule> selectActiveByCaseType(@Param("caseType") String caseType);

    /**
     * 统计各类别规则数量
     */
    @Select("SELECT category, COUNT(*) as count FROM quality_rule WHERE is_active = 1 AND deleted = 0 GROUP BY category")
    List<QualityRule> selectCategoryStatistics();
}
