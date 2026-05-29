package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CardFillRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 案卡回填记录Mapper
 */
@Mapper
public interface CardFillRecordMapper extends BaseMapper<CardFillRecord> {

    /**
     * 根据案件ID查询最新的回填记录
     */
    @Select("SELECT * FROM card_fill_record WHERE case_id = #{caseId} AND deleted = 0 ORDER BY version DESC LIMIT 1")
    CardFillRecord selectLatestByCaseId(@Param("caseId") String caseId);

    /**
     * 根据案件ID查询所有回填记录（版本历史）
     */
    @Select("SELECT * FROM card_fill_record WHERE case_id = #{caseId} AND deleted = 0 ORDER BY version DESC")
    List<CardFillRecord> selectAllVersionsByCaseId(@Param("caseId") String caseId);

    /**
     * 根据文书ID查询回填记录
     */
    @Select("SELECT * FROM card_fill_record WHERE document_id = #{documentId} AND deleted = 0 ORDER BY version DESC LIMIT 1")
    CardFillRecord selectByDocumentId(@Param("documentId") Long documentId);

    /**
     * 查询待审核记录
     */
    @Select("SELECT * FROM card_fill_record WHERE status IN ('auto_filled', 'reviewing') AND deleted = 0 ORDER BY created_at DESC")
    List<CardFillRecord> selectPendingReview();

    /**
     * 查询低置信度记录
     */
    @Select("SELECT * FROM card_fill_record WHERE has_low_confidence = 1 AND status != 'confirmed' AND deleted = 0 ORDER BY created_at DESC")
    List<CardFillRecord> selectLowConfidence();

    /**
     * 统计今日回填数量
     */
    @Select("SELECT COUNT(*) FROM card_fill_record WHERE DATE(created_at) = CURDATE() AND deleted = 0")
    int countTodayRecords();

    /**
     * 统计今日自动回填率
     */
    @Select("SELECT AVG(auto_fill_rate) FROM card_fill_record WHERE DATE(created_at) = CURDATE() AND deleted = 0")
    Double avgTodayFillRate();
}
