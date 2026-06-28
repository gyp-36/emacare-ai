package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 对话会话实体
 */
@Data
@TableName("ec_conversation")
public class Conversation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private Integer status;

    private String emotionType;

    private Integer riskLevel;

    private Integer messageCount;

    private LocalDateTime lastMessageTime;

    /**
     * 会话结束时间
     */
    private LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 会话滚动摘要,每 5 条用户消息更新一次
     */
    @TableField("rolling_summary")
    private String rollingSummary;

    /**
     * 最近一次滚动摘要生成时间
     */
    @TableField(value = "rolling_summary_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime rollingSummaryAt;

    /**
     * 距上次摘要的用户消息条数
     */
    @TableField("last_user_msg_count")
    private Integer lastUserMsgCount;

    @TableLogic
    private Integer isDeleted;
}
