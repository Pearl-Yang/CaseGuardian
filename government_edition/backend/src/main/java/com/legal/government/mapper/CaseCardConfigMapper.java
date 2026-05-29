package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseCardConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 案卡配置Mapper
 */
@Mapper
public interface CaseCardConfigMapper extends BaseMapper<CaseCardConfig> {

    /**
     * 查询启用的案卡配置列表
     */
    @Select("SELECT * FROM case_card_config WHERE is_active = 1 ORDER BY card_type, priority")
    List<CaseCardConfig> selectActiveConfigs();

    /**
     * 根据案卡分类查询配置
     */
    @Select("SELECT * FROM case_card_config WHERE card_type = #{cardType} AND is_active = 1 ORDER BY priority")
    List<CaseCardConfig> selectByCardType(@Param("cardType") String cardType);

    /**
     * 根据文书类型查询相关案卡
     */
    @Select("SELECT * FROM case_card_config WHERE is_active = 1 AND extraction_source LIKE CONCAT('%', #{docType}, '%') ORDER BY priority")
    List<CaseCardConfig> selectByDocumentType(@Param("docType") String docType);

    /**
     * 查询必填案卡
     */
    @Select("SELECT * FROM case_card_config WHERE is_required = 1 AND is_active = 1 ORDER BY priority")
    List<CaseCardConfig> selectRequiredConfigs();
}
