package com.legal.university.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("question")
public class Question {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("type")
    private String type;

    @TableField("category")
    private String category;

    @TableField("content")
    private String content;

    @TableField("options")
    private String options;

    @TableField("correct_answer")
    private String correctAnswer;

    @TableField("explanation")
    private String explanation;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("score")
    private Integer score;

    @TableField("create_time")
    private LocalDateTime createTime;
}
