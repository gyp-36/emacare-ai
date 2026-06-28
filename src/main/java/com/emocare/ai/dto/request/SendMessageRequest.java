package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 发送消息请求
 * contentType: 1=文本 2=语音 3=表情
 * voiceData / faceData 为 base64 字符串（避免直接 JSON byte[] 体积过大）
 */
@Data
public class SendMessageRequest {
    private Integer role;
    private Integer contentType;
    private String textContent;
    private String voiceData;
    private String faceData;
    private String emotionType;
    private Double emotionConfidence;
    private Integer riskLevel;
}