package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AiScoreDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI评分明细Mapper接口
 */
@Mapper
public interface AiScoreDetailMapper extends BaseMapper<AiScoreDetail> {

    /**
     * 根据评分记录ID查询所有明细
     */
    @Select("SELECT * FROM ai_score_detail WHERE score_record_id = #{scoreRecordId} ORDER BY dimension, sort_order")
    List<AiScoreDetail> selectByScoreRecordId(@Param("scoreRecordId") Long scoreRecordId);

    /**
     * 根据评分记录ID和维度查询明细
     */
    @Select("SELECT * FROM ai_score_detail WHERE score_record_id = #{scoreRecordId} AND dimension = #{dimension} ORDER BY sort_order")
    List<AiScoreDetail> selectByScoreRecordIdAndDimension(@Param("scoreRecordId") Long scoreRecordId, @Param("dimension") String dimension);

    /**
     * 根据案件ID查询所有明细
     */
    @Select("SELECT * FROM ai_score_detail WHERE case_id = #{caseId} ORDER BY dimension, sort_order")
    List<AiScoreDetail> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 查询存在问题的明细
     */
    @Select("SELECT * FROM ai_score_detail WHERE score_record_id = #{scoreRecordId} AND has_issue = 1 ORDER BY dimension, sort_order")
    List<AiScoreDetail> selectIssuesByScoreRecordId(@Param("scoreRecordId") Long scoreRecordId);

    /**
     * 批量插入评分明细
     */
    void batchInsert(@Param("details") List<AiScoreDetail> details);
}
