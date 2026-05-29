package com.legal.university.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("competition_record")
public class CompetitionRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("competition_id")
    private Long competitionId;

    @TableField("user_id")
    private Long userId;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("answers")
    private String answers;

    @TableField("score")
    private Integer score;

    @TableField("rank_num")
    private Integer rankNum;

    @TableField("status")
    private String status;

    @TableField("create_time")
    private LocalDateTime createTime;
}
