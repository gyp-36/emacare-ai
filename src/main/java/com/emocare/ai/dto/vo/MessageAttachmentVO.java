package com.emocare.ai.dto.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 消息附件 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageAttachmentVO {
    private Long id;
    private Long messageId;
    private Long userId;
    private Integer fileType;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private Integer duration;
    private LocalDateTime createTime;
}
