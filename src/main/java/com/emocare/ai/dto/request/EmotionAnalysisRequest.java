package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 情绪分析请求
 */
@Data
public class EmotionAnalysisRequest {

    /**
     * 会话ID（可选）
     */
    private Long conversationId;

    /**
     * 文本内容
     */
    private String text;

    /**
     * 语音数据（Base64编码）
     */
    private String voice;

    /**
     * 表情数据（Base64编码）
     */
    private String face;
}
