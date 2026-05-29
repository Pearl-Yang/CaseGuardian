package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseDocumentVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 案件文档版本历史Mapper接口
 */
@Mapper
public interface CaseDocumentVersionMapper extends BaseMapper<CaseDocumentVersion> {
    
    /**
     * 查询文档的所有历史版本（按提交时间倒序）
     */
    List<CaseDocumentVersion> selectVersionHistory(
            @Param("documentId") Long documentId,
            @Param("orderByVersion") Boolean orderByVersion);
    
    /**
     * 查询文档的最新版本
     */
    CaseDocumentVersion selectLatestVersion(@Param("documentId") Long documentId);
    
    /**
     * 查询两个版本之间的所有版本
     */
    List<CaseDocumentVersion> selectVersionsBetween(
            @Param("documentId") Long documentId,
            @Param("versionFrom") Integer versionFrom,
            @Param("versionTo") Integer versionTo);
    
    /**
     * 查询案件的所有文档最新版本（用于批量对比）
     */
    List<CaseDocumentVersion> selectLatestVersionsByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询某时间段内提交的所有文档版本
     */
    List<CaseDocumentVersion> selectVersionsInTimeRange(
            @Param("caseId") Long caseId,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);
    
    /**
     * 根据文档ID和版本号查询指定版本
     */
    CaseDocumentVersion selectVersionByDocumentIdAndVersion(
            @Param("documentId") Long documentId,
            @Param("versionNumber") Integer versionNumber);
}
