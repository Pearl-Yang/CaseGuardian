package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.ValueDictionary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 值域字典Mapper
 */
@Mapper
public interface ValueDictionaryMapper extends BaseMapper<ValueDictionary> {

    /**
     * 根据类型查询字典值列表
     */
    @Select("SELECT * FROM value_dictionary WHERE dict_type = #{dictType} AND is_active = 1 ORDER BY sort_order")
    List<ValueDictionary> selectByType(@Param("dictType") String dictType);

    /**
     * 根据类型和值查询字典项
     */
    @Select("SELECT * FROM value_dictionary WHERE dict_type = #{dictType} AND dict_value = #{dictValue} AND is_active = 1")
    ValueDictionary selectByTypeAndValue(@Param("dictType") String dictType, @Param("dictValue") String dictValue);
}
