package com.legal.university.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 涉案财物清单主表
 * 对应三种清单类型：
 * 1. 查封(扣押、冻结)财产清单
 * 2. 证照(财物)保管清单
 * 3. 刑事涉案财物处置清单
 */
@Data
@TableName("property_inventory")
public class PropertyInventory {
    /**
     * 清单ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 清单编号（业务编号）
     */
    @TableField("inventory_no")
    private String inventoryNo;

    /**
     * 清单类型：1-查封扣押清单 2-保管清单 3-处置清单
     */
    @TableField("type")
    private Integer type;

    /**
     * 案件编号
     */
    @TableField("case_no")
    private String caseNo;

    /**
     * 案件类型：民事/刑事/行政/执行
     */
    @TableField("case_type")
    private String caseType;

    /**
     * 当事人/被告人/持有人
     */
    @TableField("party_name")
    private String partyName;

    /**
     * 权利人/被害人或权利承受人
     */
    @TableField("right_holder")
    private String rightHolder;

    /**
     * 案由
     */
    @TableField("case_cause")
    private String caseCause;

    /**
     * 清单状态：0-草稿 1-已确认 2-已归档 3-已作废
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建人
     */
    @TableField("create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记：0-未删除 1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    /**
     * 版本号（乐观锁）
     */
    @Version
    @TableField("version")
    private Integer version;

    /**
     * 财物明细列表（非数据库字段，仅用于传输）
     */
    @TableField(exist = false)
    private List<InventoryItem> items;
}
