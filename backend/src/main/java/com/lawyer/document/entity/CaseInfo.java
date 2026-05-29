package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 案件信息实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("case_info")
public class CaseInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 案件ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 案件编号
     */
    private String caseNumber;

    /**
     * 案件类型
     */
    private String caseType;

    /**
     * 案件类型名称
     */
    private String caseTypeName;

    /**
     * 案件名称
     */
    private String caseName;

    /**
     * 案件状态
     */
    private String caseStatus;

    /**
     * 案件状态名称
     */
    private String caseStatusName;

    /**
     * 立案日期
     */
    private LocalDateTime filingDate;

    /**
     * 案发日期
     */
    private LocalDateTime occurredDate;

    /**
     * 结案日期
     */
    private LocalDateTime closedDate;

    /**
     * 承办人ID
     */
    private String handledBy;

    /**
     * 承办人姓名
     */
    private String handlerName;

    /**
     * 检察官ID
     */
    private String prosecutorId;

    /**
     * 检察官姓名
     */
    private String prosecutorName;

    /**
     * 法院ID
     */
    private String courtId;

    /**
     * 法院名称
     */
    private String courtName;

    /**
     * 涉案金额
     */
    private java.math.BigDecimal caseAmount;

    /**
     * 案件摘要
     */
    private String caseSummary;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 租户ID
     */
    private String tenantId;
}
