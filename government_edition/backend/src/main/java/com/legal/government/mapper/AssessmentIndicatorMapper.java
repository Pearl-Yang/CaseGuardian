package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.AssessmentIndicator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 考核指标Mapper接口
 */
@Mapper
public interface AssessmentIndicatorMapper extends BaseMapper<AssessmentIndicator> {
    
    /**
     * 查询所有启用的考核指标，按排序号排列
     */
    @Select("SELECT * FROM assessment_indicator WHERE is_active = 1 ORDER BY sort_order")
    List<AssessmentIndicator> selectActiveIndicators();
    
    /**
     * 根据指标代码查询指标
     */
    @Select("SELECT * FROM assessment_indicator WHERE indicator_code = #{code}")
    AssessmentIndicator selectByCode(@Param("code") String code);
    
    /**
     * 查询所有指标，按排序号排列
     */
    @Select("SELECT * FROM assessment_indicator ORDER BY sort_order")
    List<AssessmentIndicator> selectAllOrderBySort();
    
    /**
     * 批量插入指标
     */
    void batchInsert(@Param("indicators") List<AssessmentIndicator> indicators);
}
