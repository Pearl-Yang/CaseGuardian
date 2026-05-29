package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.ValidationRuleConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 校验规则配置Mapper
 */
@Mapper
public interface ValidationRuleConfigMapper extends BaseMapper<ValidationRuleConfig> {

    /**
     * 根据校验类型和规则级别查询规则
     */
    @Select("<script>" +
            "SELECT * FROM validation_rule_config " +
            "WHERE enabled = #{enabled} " +
            "<if test='validationType != null'> AND validation_type = #{validationType}</if>" +
            "<if test='ruleLevel != null'> AND rule_level = #{ruleLevel}</if>" +
            " ORDER BY priority ASC" +
            "</script>")
    List<ValidationRuleConfig> selectByTypeAndLevel(
            @Param("validationType") String validationType,
            @Param("ruleLevel") String ruleLevel,
            @Param("enabled") Integer enabled);

    /**
     * 根据规则编码查询
     */
    @Select("SELECT * FROM validation_rule_config WHERE rule_code = #{ruleCode}")
    ValidationRuleConfig selectByRuleCode(@Param("ruleCode") String ruleCode);

    /**
     * 查询所有启用的规则
     */
    @Select("SELECT * FROM validation_rule_config WHERE enabled = 1 ORDER BY priority ASC")
    List<ValidationRuleConfig> selectAllEnabled();

    /**
     * 根据规则编码批量查询
     */
    @Select("<script>" +
            "SELECT * FROM validation_rule_config " +
            "WHERE rule_code IN " +
            "<foreach collection='ruleCodes' item='code' open='(' separator=',' close=')'>" +
            " #{code}" +
            "</foreach>" +
            " ORDER BY priority ASC" +
            "</script>")
    List<ValidationRuleConfig> selectByRuleCodes(@Param("ruleCodes") List<String> ruleCodes);

    /**
     * 根据文书类型查询适用的规则
     */
    @Select("<script>" +
            "SELECT * FROM validation_rule_config " +
            "WHERE enabled = 1 " +
            "AND (apply_to_types IS NULL OR apply_to_types = '' OR apply_to_types LIKE CONCAT('%', #{documentType}, '%')) " +
            "ORDER BY priority ASC" +
            "</script>")
    List<ValidationRuleConfig> selectByDocumentType(@Param("documentType") String documentType);
}
