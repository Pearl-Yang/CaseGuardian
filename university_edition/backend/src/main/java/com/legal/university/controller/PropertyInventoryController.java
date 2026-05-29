package com.legal.university.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.legal.university.entity.InventoryItem;
import com.legal.university.entity.PropertyInventory;
import com.legal.university.service.PropertyInventoryService;
import com.legal.university.service.SmartFillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 涉案财物清单控制器
 * 提供财物清单的增删改查、AI智能填写等接口
 */
@Slf4j
@RestController
@RequestMapping("/property-inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PropertyInventoryController {

    private final PropertyInventoryService inventoryService;
    private final SmartFillService smartFillService;

    /**
     * 获取清单模板信息
     */
    @GetMapping("/template/{type}")
    public ResponseEntity<Map<String, Object>> getTemplate(@PathVariable Integer type) {
        Map<String, Object> template = smartFillService.getTemplateInfo(type);
        return ResponseEntity.ok(template);
    }

    /**
     * 创建空白清单
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createEmptyInventory(
            @RequestParam Integer type,
            @RequestParam(required = false) String caseNo,
            @RequestParam(required = false) String caseType) {
        
        PropertyInventory inventory = inventoryService.createEmptyInventory(type, caseNo, caseType);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", inventory);
        response.put("message", "创建成功");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 分页查询清单
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> pageInventories(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String caseNo,
            @RequestParam(required = false) Integer status) {
        
        IPage<PropertyInventory> page = inventoryService.pageInventories(pageNum, pageSize, type, caseNo, status);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", page);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID查询清单（含明细）
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getInventoryById(@PathVariable Long id) {
        PropertyInventory inventory = inventoryService.getInventoryById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (inventory != null) {
            response.put("success", true);
            response.put("data", inventory);
        } else {
            response.put("success", false);
            response.put("message", "清单不存在");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 保存清单（新建或更新）
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveInventory(@RequestBody PropertyInventory inventory) {
        boolean result = inventoryService.saveInventoryWithItems(inventory);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "保存成功" : "保存失败");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 更新清单主信息
     */
    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updateInventory(@RequestBody PropertyInventory inventory) {
        boolean result = inventoryService.updateInventory(inventory);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "更新成功" : "更新失败");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 确认清单（草稿→已确认）
     */
    @PostMapping("/confirm/{id}")
    public ResponseEntity<Map<String, Object>> confirmInventory(@PathVariable Long id) {
        boolean result = inventoryService.confirmInventory(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "确认成功" : "确认失败（清单状态不正确）");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 归档清单（已确认→已归档）
     */
    @PostMapping("/archive/{id}")
    public ResponseEntity<Map<String, Object>> archiveInventory(@PathVariable Long id) {
        boolean result = inventoryService.archiveInventory(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "归档成功" : "归档失败（清单状态不正确）");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 作废清单
     */
    @PostMapping("/void/{id}")
    public ResponseEntity<Map<String, Object>> voidInventory(@PathVariable Long id) {
        boolean result = inventoryService.voidInventory(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "作废成功" : "作废失败（已归档的清单不能作废）");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 删除清单
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteInventory(@PathVariable Long id) {
        boolean result = inventoryService.deleteInventory(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "删除成功" : "删除失败");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 添加空白行
     */
    @PostMapping("/item/add")
    public ResponseEntity<Map<String, Object>> addBlankItem(@RequestParam Long inventoryId) {
        InventoryItem item = inventoryService.addBlankItem(inventoryId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", item);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 批量添加空白行
     */
    @PostMapping("/item/add-batch")
    public ResponseEntity<Map<String, Object>> addBlankItems(
            @RequestParam Long inventoryId,
            @RequestParam(defaultValue = "1") int count) {
        List<InventoryItem> items = inventoryService.addBlankItems(inventoryId, count);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", items);
        response.put("count", items.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 删除明细行
     */
    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long itemId) {
        boolean result = inventoryService.deleteItem(itemId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "删除成功" : "删除失败");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 更新明细行
     */
    @PutMapping("/item")
    public ResponseEntity<Map<String, Object>> updateItem(@RequestBody InventoryItem item) {
        boolean result = inventoryService.updateItem(item);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result);
        response.put("message", result ? "更新成功" : "更新失败");
        
        return ResponseEntity.ok(response);
    }

    /**
     * ========== AI智能填写接口 ==========
     */

    /**
     * AI智能识别（从案件文档中提取财物信息）
     */
    @PostMapping("/ai/recognize")
    public ResponseEntity<Map<String, Object>> smartRecognize(
            @RequestBody Map<String, Object> request) {
        
        String document = (String) request.get("document");
        String caseType = (String) request.get("caseType");
        
        if (document == null || document.trim().isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "请提供案件文档内容");
            return ResponseEntity.badRequest().body(response);
        }
        
        List<Map<String, Object>> recognizedItems = smartFillService.smartRecognize(document, caseType);
        
        // 验证识别结果
        Map<String, Object> validation = smartFillService.validateInventory(recognizedItems, null);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", recognizedItems);
        response.put("validation", validation);
        response.put("count", recognizedItems.size());
        response.put("message", "识别完成，共发现 " + recognizedItems.size() + " 件财物");
        
        return ResponseEntity.ok(response);
    }

    /**
     * AI智能补全（根据已有信息推断缺失字段）
     */
    @PostMapping("/ai/complete")
    public ResponseEntity<Map<String, Object>> smartComplete(
            @RequestBody List<Map<String, Object>> items,
            @RequestParam Integer inventoryType,
            @RequestParam(required = false) String caseType) {
        
        // 遍历每一项，补充缺失字段
        for (Map<String, Object> item : items) {
            String propertyName = (String) item.get("propertyName");
            
            // 推断取得方式
            if (item.get("acquireMethod") == null) {
                item.put("acquireMethod", smartFillService.inferAcquireMethod(propertyName, caseType));
            }
            
            // 推断单位
            if (item.get("unit") == null && propertyName != null) {
                if (propertyName.contains("现金") || propertyName.contains("存款")) {
                    item.put("unit", "元");
                } else if (propertyName.contains("车辆")) {
                    item.put("unit", "辆");
                } else if (propertyName.contains("房产") || propertyName.contains("不动产")) {
                    item.put("unit", "处");
                } else {
                    item.put("unit", "件");
                }
            }
            
            // 推断数量
            if (item.get("quantity") == null) {
                item.put("quantity", "1");
            }
            
            // 生成唯一识别码（如果没有）
            if (item.get("identifier") == null) {
                item.put("identifier", smartFillService.generateIdentifier(propertyName));
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", items);
        response.put("message", "智能补全完成");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 验证清单数据完整性
     */
    @PostMapping("/ai/validate")
    public ResponseEntity<Map<String, Object>> validateInventory(
            @RequestBody List<Map<String, Object>> items,
            @RequestParam(required = false) Integer type) {
        
        Map<String, Object> validation = smartFillService.validateInventory(items, type);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", validation);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Object statistics = inventoryService.getStatistics();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", statistics);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 导出清单数据（JSON格式，供前端打印使用）
     */
    @GetMapping("/export/{id}")
    public ResponseEntity<Map<String, Object>> exportInventory(@PathVariable Long id) {
        PropertyInventory inventory = inventoryService.getInventoryById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (inventory != null) {
            response.put("success", true);
            response.put("data", inventory);
            response.put("templateType", inventory.getType());
            response.put("templateTitle", smartFillService.getTemplateInfo(inventory.getType()).get("title"));
        } else {
            response.put("success", false);
            response.put("message", "清单不存在");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 批量导出（生成标准格式文档）
     */
    @PostMapping("/export/batch")
    public ResponseEntity<Map<String, Object>> batchExport(@RequestBody List<Long> ids) {
        List<PropertyInventory> inventories = ids.stream()
                .map(inventoryService::getInventoryById)
                .collect(java.util.stream.Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", inventories);
        response.put("count", inventories.size());
        response.put("message", "批量导出成功，共 " + inventories.size() + " 份清单");
        
        return ResponseEntity.ok(response);
    }
}
