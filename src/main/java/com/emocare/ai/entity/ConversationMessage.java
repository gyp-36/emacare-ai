package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 对话消息实体
 */
@Data
@TableName("ec_conversation_message")
public class ConversationMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long conversationId;

    private Long userId;

    private Integer role;

    private Integer contentType;

    private String textContent;

    private String emotionType;

    private BigDecimal emotionConfidence;

    private Integer riskLevel;

    /**
     * 分析来源：KNOWLEDGE=知识库, AI=AI分析
     */
    private String analysisSource;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer isDeleted;
}
