package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 疏导模板实体
 */
@Data
@TableName("ec_comfort_template")
public class ComfortTemplate {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Integer type;
    private String emotionType;
    private Integer riskLevel;
    private String title;
    private String content;
    private String tags;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}