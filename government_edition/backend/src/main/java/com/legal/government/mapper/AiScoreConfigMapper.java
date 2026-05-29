package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AiScoreConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI评分配置Mapper接口
 */
@Mapper
public interface AiScoreConfigMapper extends BaseMapper<AiScoreConfig> {

    /**
     * 查询所有启用的配置
     */
    @Select("SELECT * FROM ai_score_config WHERE is_active = 1 ORDER BY sort_order")
    List<AiScoreConfig> selectActiveConfigs();

    /**
     * 根据配置类型查询
     */
    @Select("SELECT * FROM ai_score_config WHERE config_type = #{configType} AND is_active = 1 ORDER BY sort_order")
    List<AiScoreConfig> selectByConfigType(@Param("configType") String configType);

    /**
     * 根据维度查询
     */
    @Select("SELECT * FROM ai_score_config WHERE dimension = #{dimension} AND is_active = 1 ORDER BY sort_order")
    List<AiScoreConfig> selectByDimension(@Param("dimension") String dimension);

    /**
     * 根据父级代码查询
     */
    @Select("SELECT * FROM ai_score_config WHERE parent_code = #{parentCode} AND is_active = 1 ORDER BY sort_order")
    List<AiScoreConfig> selectByParentCode(@Param("parentCode") String parentCode);

    /**
     * 查询维度配置（带权重）
     */
    @Select("SELECT * FROM ai_score_config WHERE config_type = 'DIMENSION' AND is_active = 1 ORDER BY sort_order")
    List<AiScoreConfig> selectDimensionConfigs();

    /**
     * 根据配置代码查询
     */
    @Select("SELECT * FROM ai_score_config WHERE config_code = #{configCode}")
    AiScoreConfig selectByConfigCode(@Param("configCode") String configCode);
}
