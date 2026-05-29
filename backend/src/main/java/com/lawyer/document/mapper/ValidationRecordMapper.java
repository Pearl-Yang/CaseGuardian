package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.ValidationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文书校验记录Mapper
 */
@Mapper
public interface ValidationRecordMapper extends BaseMapper<ValidationRecord> {

    /**
     * 根据文书ID查询校验记录
     */
    @Select("SELECT * FROM validation_record WHERE document_id = #{documentId} ORDER BY validated_at DESC")
    List<ValidationRecord> selectByDocumentId(@Param("documentId") String documentId);

    /**
     * 根据文书ID和校验类型查询
     */
    @Select("SELECT * FROM validation_record WHERE document_id = #{documentId} AND validation_type = #{validationType} ORDER BY validated_at DESC")
    List<ValidationRecord> selectByDocumentIdAndType(@Param("documentId") String documentId, @Param("validationType") String validationType);

    /**
     * 查询未处理的校验问题
     */
    @Select("SELECT * FROM validation_record WHERE document_id = #{documentId} AND is_accepted IS NULL ORDER BY validated_at DESC")
    List<ValidationRecord> selectUnprocessedByDocumentId(@Param("documentId") String documentId);

    /**
     * 查询必须修复的问题
     */
    @Select("SELECT * FROM validation_record WHERE document_id = #{documentId} AND rule_level = 'MUST_FIX' AND is_accepted IS NULL")
    List<ValidationRecord> selectMustFixByDocumentId(@Param("documentId") String documentId);

    /**
     * 统计文书的问题数
     */
    @Select("SELECT rule_level, COUNT(*) as count FROM validation_record " +
            "WHERE document_id = #{documentId} AND is_accepted IS NULL GROUP BY rule_level")
    List<java.util.Map<String, Object>> countIssuesByDocumentId(@Param("documentId") String documentId);

    /**
     * 根据文书编号查询文书（用于编号唯一性校验）
     */
    @Select("<script>" +
            "SELECT d.* FROM document_info d " +
            "WHERE d.is_deleted = 0 AND d.is_latest = 1 " +
            "AND d.document_name LIKE CONCAT('%', #{docNumber}, '%')" +
            "</script>")
    List<com.lawyer.document.entity.DocumentInfo> selectDocumentsByDocNumber(@Param("docNumber") String docNumber);
}
