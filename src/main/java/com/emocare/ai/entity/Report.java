package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 心理健康报告实体
 */
@Data
@TableName("ec_report")
public class Report {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;
    private Integer type;
    private LocalDate periodStart;
    private LocalDate periodEnd;

    private String emotionSummary;

    private String trendAnalysis;
    private String advice;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}