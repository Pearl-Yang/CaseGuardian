package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.DocumentTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 文书模板Mapper
 */
@Mapper
public interface DocumentTemplateMapper extends BaseMapper<DocumentTemplate> {
    
    /**
     * 根据模板代码查询
     */
    @Select("SELECT * FROM document_template WHERE template_code = #{templateCode} AND status = 'ACTIVE' LIMIT 1")
    DocumentTemplate selectByTemplateCode(String templateCode);
}
