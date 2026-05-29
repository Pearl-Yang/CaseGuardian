package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CardCorrectionFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 案卡修正反馈Mapper
 */
@Mapper
public interface CardCorrectionFeedbackMapper extends BaseMapper<CardCorrectionFeedback> {

    /**
     * 查询待训练的反馈数据
     */
    @Select("SELECT * FROM card_correction_feedback WHERE is_used_for_training = 0 AND deleted = 0 ORDER BY corrected_at ASC")
    List<CardCorrectionFeedback> selectPendingTraining();

    /**
     * 根据回填记录ID查询反馈
     */
    @Select("SELECT * FROM card_correction_feedback WHERE fill_record_id = #{fillRecordId} AND deleted = 0")
    List<CardCorrectionFeedback> selectByFillRecordId(@Param("fillRecordId") Long fillRecordId);

    /**
     * 统计各修正类型的数量
     */
    @Select("SELECT correction_type, COUNT(*) as cnt FROM card_correction_feedback WHERE deleted = 0 GROUP BY correction_type")
    List<CardCorrectionFeedback> selectCorrectionTypeStats();

    /**
     * 查询高频错误字段
     */
    @Select("SELECT card_code, COUNT(*) as error_count FROM card_correction_feedback WHERE correction_type = 'wrong_extraction' AND deleted = 0 GROUP BY card_code ORDER BY error_count DESC LIMIT 10")
    List<CardCorrectionFeedback> selectTopErrorFields();
}
