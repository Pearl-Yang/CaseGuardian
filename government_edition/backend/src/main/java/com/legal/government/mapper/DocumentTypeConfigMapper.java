package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.DocumentTypeConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 文书类型配置Mapper
 */
@Mapper
public interface DocumentTypeConfigMapper extends BaseMapper<DocumentTypeConfig> {

    /**
     * 查询启用的文书类型配置
     */
    @Select("SELECT * FROM document_type_config WHERE is_active = 1 ORDER BY priority")
    List<DocumentTypeConfig> selectActiveConfigs();

    /**
     * 根据文书编码查询
     */
    @Select("SELECT * FROM document_type_config WHERE doc_code = #{docCode} AND is_active = 1")
    DocumentTypeConfig selectByDocCode(String docCode);

    /**
     * 根据文书分类查询
     */
    @Select("SELECT * FROM document_type_config WHERE doc_category = #{category} AND is_active = 1")
    List<DocumentTypeConfig> selectByCategory(String category);
}
