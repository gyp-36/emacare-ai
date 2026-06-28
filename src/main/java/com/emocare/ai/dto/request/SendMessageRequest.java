package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 发送消息请求
 */
@Data
public class SendMessageRequest {
    private Integer role;
    private Integer contentType;
    private String textContent;
    private String emotionType;
    private Double emotionConfidence;
    private Integer riskLevel;
}