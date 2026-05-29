package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批流程实例实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("approval_process")
public class ApprovalProcess implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 流程ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 文书ID
     */
    private String documentId;

    /**
     * 流程定义ID
     */
    private String flowDefId;

    /**
     * 流程实例ID
     */
    private String processInstance;

    /**
     * 当前节点
     */
    private String currentNode;

    /**
     * 当前节点名称
     */
    private String currentNodeName;

    /**
     * 当前审批人ID
     */
    private String currentApproverId;

    /**
     * 当前审批人姓名
     */
    private String currentApproverName;

    /**
     * 流程状态
     */
    private String processStatus;

    /**
     * 状态名称
     */
    private String processStatusName;

    /**
     * 提交人ID
     */
    private String submitterId;

    /**
     * 提交人姓名
     */
    private String submitterName;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 提交说明
     */
    private String submitComment;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 审批结果
     */
    private String approvalResult;

    /**
     * 结果名称
     */
    private String approvalResultName;

    /**
     * 是否终止
     */
    private Integer isTerminated;

    /**
     * 终止原因
     */
    private String terminateReason;

    /**
     * 终止时间
     */
    private LocalDateTime terminateTime;
}
