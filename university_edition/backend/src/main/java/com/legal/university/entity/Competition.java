package com.legal.university.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("competition")
public class Competition {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("description")
    private String description;

    @TableField("type")
    private String type;

    @TableField("mode")
    private String mode;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("duration")
    private Integer duration;

    @TableField("total_score")
    private Integer totalScore;

    @TableField("passing_score")
    private Integer passingScore;

    @TableField("status")
    private String status;

    @TableField("create_time")
    private LocalDateTime createTime;
}
