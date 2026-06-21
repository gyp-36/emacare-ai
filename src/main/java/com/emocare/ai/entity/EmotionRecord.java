package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 情绪记录实体
 */
@Data
@TableName("ec_emotion_record")
public class EmotionRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;
    private Integer inputType;
    private String inputContent;
    private String textEmotion;
    private Double textConfidence;
    private String voiceEmotion;
    private Double voiceConfidence;
    private String faceEmotion;
    private Double faceConfidence;
    private String fusedEmotion;
    private Integer riskLevel;
    private Double riskScore;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}