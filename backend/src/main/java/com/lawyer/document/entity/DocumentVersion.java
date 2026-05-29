package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文书版本实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("document_version")
public class DocumentVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 版本ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 文书ID
     */
    private String documentId;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 文书内容快照
     */
    private String documentContent;

    /**
     * 内容哈希值
     */
    private String contentHash;

    /**
     * 变更摘要
     */
    private String changeSummary;

    /**
     * 操作人ID
     */
    private String operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作类型 create-创建 update-修改 approve-审批
     */
    private String operateType;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 操作IP
     */
    private String operateIp;

    /**
     * 操作设备
     */
    private String operateDevice;

    /**
     * 是否已归档
     */
    private Integer isArchived;
}
