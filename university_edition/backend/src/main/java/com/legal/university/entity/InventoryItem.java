package com.legal.university.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 涉案财物清单明细表
 * 记录每一件财物的详细信息
 */
@Data
@TableName("inventory_item")
public class InventoryItem {
    /**
     * 明细ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联的清单ID
     */
    @TableField("inventory_id")
    private Long inventoryId;

    /**
     * 序号（清单中的编号）
     */
    @TableField("item_no")
    private Integer itemNo;

    /**
     * 财物名称
     */
    @TableField("property_name")
    private String propertyName;

    /**
     * 规格型号/特征描述
     */
    @TableField("specification")
    private String specification;

    /**
     * 数量/数额
     */
    @TableField("quantity")
    private String quantity;

    /**
     * 单位
     */
    @TableField("unit")
    private String unit;

    /**
     * 权属人/所有人
     */
    @TableField("owner")
    private String owner;

    /**
     * 取得方式：查封/扣押/冻结/追缴/提交/代管
     */
    @TableField("acquire_method")
    private String acquireMethod;

    /**
     * 唯一识别码：SN/IMEI/证号/车架号/账号等
     */
    @TableField("identifier")
    private String identifier;

    /**
     * 状态/瑕疵/权利负担等备注
     */
    @TableField("status_remark")
    private String statusRemark;

    /**
     * === 以下字段为保管清单专用 ===
     */

    /**
     * 保管状态：扣押/封存/代管
     */
    @TableField("keep_status")
    private String keepStatus;

    /**
     * 取得时间
     */
    @TableField("acquire_time")
    private LocalDateTime acquireTime;

    /**
     * 保管地点
     */
    @TableField("storage_location")
    private String storageLocation;

    /**
     * === 以下字段为处置清单专用 ===
     */

    /**
     * 权属性质：赃款/赃物/合法财产
     */
    @TableField("ownership_nature")
    private String ownershipNature;

    /**
     * 处置状态：追缴/罚没/发还/扣押/拍卖
     */
    @TableField("disposal_status")
    private String disposalStatus;

    /**
     * 处置依据文书编号
     */
    @TableField("disposal_basis")
    private String disposalBasis;

    /**
     * 处置结果：金额/去向/返还对象
     */
    @TableField("disposal_result")
    private String disposalResult;

    /**
     * 处置金额
     */
    @TableField("disposal_amount")
    private BigDecimal disposalAmount;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 版本号
     */
    @Version
    @TableField("version")
    private Integer version;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
