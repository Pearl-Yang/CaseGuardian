package com.lawyer.document.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 当事人信息实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("party_info")
public class PartyInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当事人ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 案件ID
     */
    private String caseId;

    /**
     * 当事人类型
     */
    private String partyType;

    /**
     * 当事人姓名/名称
     */
    private String partyName;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 地址
     */
    private String address;

    /**
     * 单位名称
     */
    private String companyName;

    /**
     * 单位地址
     */
    private String companyAddress;

    /**
     * 法定代表人
     */
    private String legalRepresent;

    /**
     * 角色类型
     */
    private String partyRole;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private LocalDateTime birthDate;

    /**
     * 国籍
     */
    private String nationality;

    /**
     * 学历
     */
    private String education;

    /**
     * 职业
     */
    private String occupation;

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
}
