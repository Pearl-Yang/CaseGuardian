package com.legal.university.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.university.entity.InventoryItem;
import com.legal.university.entity.PropertyInventory;
import com.legal.university.mapper.InventoryItemMapper;
import com.legal.university.mapper.PropertyInventoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 涉案财物清单服务层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PropertyInventoryService {

    private final PropertyInventoryMapper inventoryMapper;
    private final InventoryItemMapper itemMapper;

    /**
     * 生成清单编号
     * 格式：QWCW-年份-月份-随机6位
     */
    public String generateInventoryNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "QWCW-" + timestamp + "-" + random;
    }

    /**
     * 创建空白清单
     */
    @Transactional
    public PropertyInventory createEmptyInventory(Integer type, String caseNo, String caseType) {
        PropertyInventory inventory = new PropertyInventory();
        inventory.setInventoryNo(generateInventoryNo());
        inventory.setType(type);
        inventory.setCaseNo(caseNo);
        inventory.setCaseType(caseType);
        inventory.setStatus(0); // 草稿
        inventory.setCreateTime(LocalDateTime.now());
        inventory.setDeleted(0);
        inventory.setVersion(1);
        
        inventoryMapper.insert(inventory);
        
        // 预生成5条空白明细
        List<InventoryItem> blankItems = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            InventoryItem item = new InventoryItem();
            item.setInventoryId(inventory.getId());
            item.setItemNo(i);
            item.setCreateTime(LocalDateTime.now());
            item.setDeleted(0);
            item.setVersion(1);
            blankItems.add(item);
        }
        itemMapper.insertBatch(blankItems);
        
        // 回显明细
        inventory.setItems(blankItems);
        return inventory;
    }

    /**
     * 根据ID查询清单（含明细）
     */
    public PropertyInventory getInventoryById(Long id) {
        PropertyInventory inventory = inventoryMapper.selectById(id);
        if (inventory != null) {
            List<InventoryItem> items = itemMapper.selectByInventoryIdOrderByNo(id);
            inventory.setItems(items);
        }
        return inventory;
    }

    /**
     * 分页查询清单
     */
    public IPage<PropertyInventory> pageInventories(int pageNum, int pageSize, Integer type, 
            String caseNo, Integer status) {
        Page<PropertyInventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PropertyInventory> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null) {
            wrapper.eq(PropertyInventory::getType, type);
        }
        if (caseNo != null && !caseNo.isEmpty()) {
            wrapper.like(PropertyInventory::getCaseNo, caseNo);
        }
        if (status != null) {
            wrapper.eq(PropertyInventory::getStatus, status);
        }
        
        wrapper.orderByDesc(PropertyInventory::getCreateTime);
        
        IPage<PropertyInventory> result = inventoryMapper.selectPage(page, wrapper);
        
        // 填充明细数量
        result.getRecords().forEach(inv -> {
            List<InventoryItem> items = itemMapper.selectByInventoryIdOrderByNo(inv.getId());
            inv.setItems(items);
        });
        
        return result;
    }

    /**
     * 更新清单主信息
     */
    @Transactional
    public boolean updateInventory(PropertyInventory inventory) {
        inventory.setUpdateTime(LocalDateTime.now());
        return inventoryMapper.updateById(inventory) > 0;
    }

    /**
     * 保存/更新清单及明细
     */
    @Transactional
    public boolean saveInventoryWithItems(PropertyInventory inventory) {
        inventory.setUpdateTime(LocalDateTime.now());
        
        if (inventory.getId() == null) {
            // 新增
            inventory.setInventoryNo(generateInventoryNo());
            inventory.setCreateTime(LocalDateTime.now());
            inventory.setDeleted(0);
            inventory.setVersion(1);
            inventoryMapper.insert(inventory);
        } else {
            // 更新主表
            inventoryMapper.updateById(inventory);
            // 删除旧的明细
            itemMapper.deleteByInventoryId(inventory.getId());
        }
        
        // 保存新的明细
        if (inventory.getItems() != null && !inventory.getItems().isEmpty()) {
            List<InventoryItem> validItems = new ArrayList<>();
            for (int i = 0; i < inventory.getItems().size(); i++) {
                InventoryItem item = inventory.getItems().get(i);
                // 只保存有财物名称的记录
                if (item.getPropertyName() != null && !item.getPropertyName().isEmpty()) {
                    item.setInventoryId(inventory.getId());
                    item.setItemNo(i + 1);
                    item.setCreateTime(LocalDateTime.now());
                    item.setDeleted(0);
                    item.setVersion(1);
                    validItems.add(item);
                }
            }
            
            if (!validItems.isEmpty()) {
                itemMapper.insertBatch(validItems);
            }
        }
        
        return true;
    }

    /**
     * 确认清单（草稿→已确认）
     */
    @Transactional
    public boolean confirmInventory(Long id) {
        PropertyInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || inventory.getStatus() != 0) {
            return false;
        }
        inventory.setStatus(1); // 已确认
        inventory.setUpdateTime(LocalDateTime.now());
        return inventoryMapper.updateById(inventory) > 0;
    }

    /**
     * 归档清单（已确认→已归档）
     */
    @Transactional
    public boolean archiveInventory(Long id) {
        PropertyInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || inventory.getStatus() != 1) {
            return false;
        }
        inventory.setStatus(2); // 已归档
        inventory.setUpdateTime(LocalDateTime.now());
        return inventoryMapper.updateById(inventory) > 0;
    }

    /**
     * 作废清单
     */
    @Transactional
    public boolean voidInventory(Long id) {
        PropertyInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || inventory.getStatus() == 2) {
            return false; // 已归档的不能作废
        }
        inventory.setStatus(3); // 已作废
        inventory.setUpdateTime(LocalDateTime.now());
        return inventoryMapper.updateById(inventory) > 0;
    }

    /**
     * 删除清单（逻辑删除）
     */
    @Transactional
    public boolean deleteInventory(Long id) {
        // 删除明细
        itemMapper.deleteByInventoryId(id);
        // 删除主表
        return inventoryMapper.deleteById(id) > 0;
    }

    /**
     * 添加空白行
     */
    @Transactional
    public InventoryItem addBlankItem(Long inventoryId) {
        List<InventoryItem> existingItems = itemMapper.selectByInventoryIdOrderByNo(inventoryId);
        int nextNo = existingItems.isEmpty() ? 1 : existingItems.get(existingItems.size() - 1).getItemNo() + 1;
        
        InventoryItem item = new InventoryItem();
        item.setInventoryId(inventoryId);
        item.setItemNo(nextNo);
        item.setCreateTime(LocalDateTime.now());
        item.setDeleted(0);
        item.setVersion(1);
        itemMapper.insert(item);
        
        return item;
    }

    /**
     * 批量添加空白行
     */
    @Transactional
    public List<InventoryItem> addBlankItems(Long inventoryId, int count) {
        List<InventoryItem> existingItems = itemMapper.selectByInventoryIdOrderByNo(inventoryId);
        int startNo = existingItems.isEmpty() ? 1 : existingItems.get(existingItems.size() - 1).getItemNo() + 1;
        
        List<InventoryItem> newItems = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            InventoryItem item = new InventoryItem();
            item.setInventoryId(inventoryId);
            item.setItemNo(startNo + i);
            item.setCreateTime(LocalDateTime.now());
            item.setDeleted(0);
            item.setVersion(1);
            newItems.add(item);
        }
        
        itemMapper.insertBatch(newItems);
        return newItems;
    }

    /**
     * 删除明细行
     */
    @Transactional
    public boolean deleteItem(Long itemId) {
        InventoryItem item = itemMapper.selectById(itemId);
        if (item != null) {
            item.setDeleted(1);
            return itemMapper.updateById(item) > 0;
        }
        return false;
    }

    /**
     * 更新单条明细
     */
    public boolean updateItem(InventoryItem item) {
        return itemMapper.updateById(item) > 0;
    }

    /**
     * 获取清单统计
     */
    public Object getStatistics() {
        // 统计各状态清单数量
        long draftCount = inventoryMapper.selectCount(
            new LambdaQueryWrapper<PropertyInventory>().eq(PropertyInventory::getStatus, 0));
        long confirmedCount = inventoryMapper.selectCount(
            new LambdaQueryWrapper<PropertyInventory>().eq(PropertyInventory::getStatus, 1));
        long archivedCount = inventoryMapper.selectCount(
            new LambdaQueryWrapper<PropertyInventory>().eq(PropertyInventory::getStatus, 2));
        long voidedCount = inventoryMapper.selectCount(
            new LambdaQueryWrapper<PropertyInventory>().eq(PropertyInventory::getStatus, 3));
        
        return new Object() {
            public final long draft = draftCount;
            public final long confirmed = confirmedCount;
            public final long archived = archivedCount;
            public final long voided = voidedCount;
            public final long total = draftCount + confirmedCount + archivedCount + voidedCount;
        };
    }
}
