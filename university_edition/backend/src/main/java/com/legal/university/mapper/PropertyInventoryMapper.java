package com.legal.university.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.university.entity.PropertyInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 涉案财物清单Mapper接口
 */
@Mapper
public interface PropertyInventoryMapper extends BaseMapper<PropertyInventory> {

    /**
     * 根据清单ID查询所有明细
     */
    List<com.legal.university.entity.InventoryItem> selectItemsByInventoryId(@Param("inventoryId") Long inventoryId);

    /**
     * 批量插入明细
     */
    int insertBatchItems(@Param("items") List<com.legal.university.entity.InventoryItem> items);

    /**
     * 根据清单ID删除所有明细
     */
    int deleteItemsByInventoryId(@Param("inventoryId") Long inventoryId);
}
