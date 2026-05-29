package com.legal.university.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.university.entity.InventoryItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 涉案财物清单明细Mapper接口
 */
@Mapper
public interface InventoryItemMapper extends BaseMapper<InventoryItem> {

    /**
     * 批量插入明细（按序号排序）
     */
    int insertBatch(@Param("items") List<InventoryItem> items);

    /**
     * 根据清单ID查询所有明细（按序号排序）
     */
    List<InventoryItem> selectByInventoryIdOrderByNo(@Param("inventoryId") Long inventoryId);

    /**
     * 根据清单ID逻辑删除所有明细
     */
    int deleteByInventoryId(@Param("inventoryId") Long inventoryId);
}
