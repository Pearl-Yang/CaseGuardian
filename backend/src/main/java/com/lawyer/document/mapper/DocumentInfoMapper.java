package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.DocumentInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文书主表Mapper
 */
@Mapper
public interface DocumentInfoMapper extends BaseMapper<DocumentInfo> {

    /**
     * 根据案件ID查询所有文书
     */
    @Select("SELECT * FROM document_info WHERE case_id = #{caseId} AND is_deleted = 0 ORDER BY create_time DESC")
    List<DocumentInfo> selectByCaseId(@Param("caseId") String caseId);

    /**
     * 根据案件ID和文书类型查询
     */
    @Select("SELECT * FROM document_info WHERE case_id = #{caseId} AND document_type = #{documentType} AND is_deleted = 0 ORDER BY create_time DESC")
    List<DocumentInfo> selectByCaseIdAndType(@Param("caseId") String caseId, @Param("documentType") String documentType);

    /**
     * 根据文书状态查询
     */
    @Select("SELECT * FROM document_info WHERE status = #{status} AND is_deleted = 0 ORDER BY create_time DESC")
    List<DocumentInfo> selectByStatus(@Param("status") String status);

    /**
     * 根据创建人ID查询
     */
    @Select("SELECT * FROM document_info WHERE creator_id = #{creatorId} AND is_deleted = 0 ORDER BY create_time DESC")
    List<DocumentInfo> selectByCreatorId(@Param("creatorId") String creatorId);

    /**
     * 查询最新版本的文书
     */
    @Select("SELECT * FROM document_info WHERE case_id = #{caseId} AND document_type = #{documentType} AND is_latest = 1 AND is_deleted = 0")
    DocumentInfo selectLatestByCaseIdAndType(@Param("caseId") String caseId, @Param("documentType") String documentType);

    /**
     * 统计各状态的文书数量
     */
    @Select("SELECT status, COUNT(*) as count FROM document_info WHERE is_deleted = 0 GROUP BY status")
    List<java.util.Map<String, Object>> countByStatus();

    /**
     * 统计各类型的文书数量
     */
    @Select("SELECT document_type, COUNT(*) as count FROM document_info WHERE is_deleted = 0 GROUP BY document_type")
    List<java.util.Map<String, Object>> countByType();

    /**
     * 关键词搜索
     */
    @Select("<script>" +
            "SELECT * FROM document_info " +
            "WHERE is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (document_name LIKE CONCAT('%', #{keyword}, '%') " +
            " OR document_content LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            "<if test='caseId != null'> AND case_id = #{caseId}</if>" +
            "<if test='documentType != null'> AND document_type = #{documentType}</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<DocumentInfo> search(@Param("keyword") String keyword,
                              @Param("caseId") String caseId,
                              @Param("documentType") String documentType,
                              @Param("status") String status);
}
