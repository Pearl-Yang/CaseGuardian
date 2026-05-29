package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.DocumentVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文书版本Mapper
 */
@Mapper
public interface DocumentVersionMapper extends BaseMapper<DocumentVersion> {

    /**
     * 根据文书ID查询所有版本
     */
    @Select("SELECT * FROM document_version WHERE document_id = #{documentId} ORDER BY version DESC")
    List<DocumentVersion> selectByDocumentId(@Param("documentId") String documentId);

    /**
     * 根据文书ID和版本号查询
     */
    @Select("SELECT * FROM document_version WHERE document_id = #{documentId} AND version = #{version}")
    DocumentVersion selectByDocumentIdAndVersion(@Param("documentId") String documentId, @Param("version") Integer version);

    /**
     * 获取最新版本号
     */
    @Select("SELECT MAX(version) FROM document_version WHERE document_id = #{documentId}")
    Integer selectMaxVersion(@Param("documentId") String documentId);

    /**
     * 获取版本对比数据
     */
    @Select("<script>" +
            "SELECT dv1.document_content as contentA, dv2.document_content as contentB " +
            "FROM document_version dv1, document_version dv2 " +
            "WHERE dv1.document_id = #{documentId} AND dv2.document_id = #{documentId} " +
            "AND dv1.version = #{versionA} AND dv2.version = #{versionB}" +
            "</script>")
    java.util.Map<String, String> selectVersionCompare(@Param("documentId") String documentId,
                                                        @Param("versionA") Integer versionA,
                                                        @Param("versionB") Integer versionB);
}
