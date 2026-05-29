package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文书主表实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("document_info")
public class DocumentInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文书ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 案件ID
     */
    private String caseId;

    /**
     * 案件编号
     */
    private String caseNumber;

    /**
     * 文书类型编码
     */
    private String documentType;

    /**
     * 文书类型名称
     */
    private String documentTypeName;

    /**
     * 文书名称
     */
    private String documentName;

    /**
     * 文书内容(富文本/HTML)
     */
    private String documentContent;

    /**
     * 内容哈希值
     */
    private String contentHash;

    /**
     * 当前版本号
     */
    private Integer version;

    /**
     * 文书状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 创建人ID
     */
    private String creatorId;

    /**
     * 创建人姓名
     */
    private String creatorName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 提交人ID
     */
    private String submitterId;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 审批人ID
     */
    private String approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批结果
     */
    private String approveStatus;

    /**
     * 审批意见
     */
    private String approveComment;

    /**
     * 驳回原因
     */
    private String rejectionReason;

    /**
     * 生效日期
     */
    private LocalDateTime effectiveDate;

    /**
     * 是否最新版本
     */
    private Integer isLatest;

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
