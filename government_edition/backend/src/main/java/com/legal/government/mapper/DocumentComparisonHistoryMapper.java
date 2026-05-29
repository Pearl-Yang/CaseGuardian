package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.DocumentComparisonHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 文档对比历史Mapper接口
 */
@Mapper
public interface DocumentComparisonHistoryMapper extends BaseMapper<DocumentComparisonHistory> {
    
    /**
     * 查询案件的所有对比历史记录（按时间倒序）
     */
    List<DocumentComparisonHistory> selectByCaseId(@Param("caseId") Long caseId);
    
    /**
     * 查询用户的所有对比历史记录
     */
    List<DocumentComparisonHistory> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 查询文档的所有对比历史记录
     */
    List<DocumentComparisonHistory> selectByDocumentId(@Param("documentId") Long documentId);
}
