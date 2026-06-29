package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 发送消息请求
 * contentType: 1=文本 2=语音 3=表情
 * voiceAttachmentId / faceAttachmentId：上传后返回的附件ID（用于存储）
 * voiceData / faceData：base64 数据（用于 AI 分析）
 */
@Data
public class SendMessageRequest {
    private Integer role;
    private Integer contentType;
    private String textContent;
    private Long voiceAttachmentId;
    private Long faceAttachmentId;
    private String voiceData;
    private String faceData;
    private String emotionType;
    private Double emotionConfidence;
    private Integer riskLevel;
}