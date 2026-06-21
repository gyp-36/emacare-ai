package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户会话实体
 */
@Data
@TableName("ec_user_session")
public class UserSession {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;
    private String token;
    private String refreshToken;
    private LocalDateTime expiresAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}