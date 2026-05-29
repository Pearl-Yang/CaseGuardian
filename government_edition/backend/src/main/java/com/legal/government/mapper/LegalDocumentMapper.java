package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.LegalDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 文书Mapper
 */
@Mapper
public interface LegalDocumentMapper extends BaseMapper<LegalDocument> {

    /**
     * 根据案件ID查询文书列表
     */
    @Select("SELECT * FROM legal_document WHERE case_id = #{caseId} AND deleted = 0 ORDER BY uploaded_at DESC")
    List<LegalDocument> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 根据案件ID查询已解析的文书
     */
    @Select("SELECT * FROM legal_document WHERE case_id = #{caseId} AND parse_status = 'parsed' AND deleted = 0 ORDER BY uploaded_at DESC")
    List<LegalDocument> selectParsedByCaseId(@Param("caseId") String caseId);

    /**
     * 根据MD5查询是否存在相同文件
     */
    @Select("SELECT * FROM legal_document WHERE file_md5 = #{md5} AND deleted = 0 LIMIT 1")
    LegalDocument selectByMd5(@Param("md5") String md5);

    /**
     * 查询待解析的文书
     */
    @Select("SELECT * FROM legal_document WHERE parse_status = 'pending' AND deleted = 0 ORDER BY uploaded_at ASC LIMIT #{limit}")
    List<LegalDocument> selectPendingDocuments(@Param("limit") int limit);

    /**
     * 根据文书ID查询（用于版本对比）
     */
    @Select("SELECT * FROM legal_document WHERE id = #{documentId} AND deleted = 0 LIMIT 1")
    LegalDocument selectByDocumentId(@Param("documentId") Long documentId);
}
