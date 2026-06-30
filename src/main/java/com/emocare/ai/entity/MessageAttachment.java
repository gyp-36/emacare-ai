package com.emocare.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.emocare.ai.enums.FileType;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息附件实体
 */
@Data
@TableName("ec_message_attachment")
public class MessageAttachment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long messageId;

    private Long userId;

    private Integer fileType;

    private String fileUrl;

    private String fileName;

    private Long fileSize;

    private Integer duration;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer isDeleted;
}
