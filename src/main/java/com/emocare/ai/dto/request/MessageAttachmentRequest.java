package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 消息附件请求
 */
@Data
public class MessageAttachmentRequest {
    private Integer fileType;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private Integer duration;
}