package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.DocumentContradiction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 文档矛盾检测Mapper接口
 */
@Mapper
public interface DocumentContradictionMapper extends BaseMapper<DocumentContradiction> {
    
    /**
     * 查询案件的所有矛盾记录（按创建时间倒序）
     */
    List<DocumentContradiction> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 根据文档ID查询相关的矛盾记录
     */
    List<DocumentContradiction> selectByDocumentId(@Param("documentId") Long documentId);
    
    /**
     * 根据状态查询矛盾记录
     */
    List<DocumentContradiction> selectByStatus(@Param("status") String status);
    
    /**
     * 根据严重程度查询矛盾记录
     */
    List<DocumentContradiction> selectBySeverity(@Param("severity") String severity);
}
