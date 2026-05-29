package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 案件文档Mapper接口
 */
@Mapper
public interface CaseDocumentMapper extends BaseMapper<CaseDocument> {
    
    /**
     * 根据案件ID查询所有文档
     */
    List<CaseDocument> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询文档的最新版本号
     */
    Integer selectMaxVersionByDocumentId(@Param("documentId") Long documentId);
    
    /**
     * 根据文档ID和版本号查询版本
     */
    com.legal.government.entity.CaseDocumentVersion selectVersionByDocumentIdAndVersion(
            @Param("documentId") Long documentId,
            @Param("versionNumber") Integer versionNumber);
    
    /**
     * 查询文档的所有版本（按版本号降序）
     */
    List<com.legal.government.entity.CaseDocumentVersion> selectVersionsByDocumentId(
            @Param("documentId") Long documentId);
}
